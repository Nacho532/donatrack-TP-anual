package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dtos.PosicionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.RankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.RankingResumenResponse;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.rankings.PosicionRanking;
import ar.edu.utn.frba.ddsi.incentivos.models.rankings.RankingMensual;
import ar.edu.utn.frba.ddsi.incentivos.observers.ObservadorIncentivos;
import ar.edu.utn.frba.ddsi.incentivos.observers.RankingGenerado;
import ar.edu.utn.frba.ddsi.incentivos.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.RankingMensualRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Ranking mensual de donantes más activos: misiones cumplidas en el mes, sin importar la categoría.
 *
 * <p>Al cierre de cada mes {@link RankingProgramado} lo calcula y lo guarda; las consultas leen lo
 * guardado. Empates: queda primero quien llegó antes a su última misión del mes.</p>
 *
 * <p>Cada vez que se genera un ranking con donantes, los observadores reciben el podio después del commit:
 * así la difusión en redes (n8n) publica los tres primeros.</p>
 */
@Service
public class RankingService {

    private static final Logger log = LoggerFactory.getLogger(RankingService.class);

    private final InsigniaRepository insigniaRepository;
    private final RankingMensualRepository rankingRepository;
    private final List<ObservadorIncentivos> observadores;
    private final Clock reloj;

    public RankingService(InsigniaRepository insigniaRepository, RankingMensualRepository rankingRepository,
                          List<ObservadorIncentivos> observadores, Clock reloj) {
        this.insigniaRepository = insigniaRepository;
        this.rankingRepository = rankingRepository;
        this.observadores = observadores;
        this.reloj = reloj;
    }

    /** Si ya hay ranking guardado para ese mes. */
    @Transactional(readOnly = true)
    public boolean existe(int anio, int mes) {
        return rankingRepository.existsByAnioAndMes(anio, mes);
    }

    /** Calcula y guarda el ranking de un mes cerrado. Si ya existía, lo reemplaza. */
    @Transactional
    public RankingResponse generar(int anio, int mes) {
        YearMonth periodo = mesHastaElActual(anio, mes);
        LocalDateTime desde = periodo.atDay(1).atStartOfDay();
        LocalDateTime hasta = periodo.plusMonths(1).atDay(1).atStartOfDay();

        Map<Donante, List<Insignia>> porDonante = insigniaRepository.obtenidasEntre(desde, hasta).stream()
                .collect(Collectors.groupingBy(Insignia::getDonante));

        List<Map.Entry<Donante, List<Insignia>>> ordenados = porDonante.entrySet().stream()
                .sorted(Comparator
                        .comparingInt((Map.Entry<Donante, List<Insignia>> e) -> e.getValue().size()).reversed()
                        .thenComparing(e -> ultimaObtenida(e.getValue()))
                        .thenComparing(e -> e.getKey().getId()))
                .toList();

        List<PosicionRanking> posiciones = new ArrayList<>();
        for (int i = 0; i < ordenados.size(); i++) {
            Donante donante = ordenados.get(i).getKey();
            posiciones.add(new PosicionRanking(i + 1, donante.getId(), donante.nombreParaMostrar(),
                    ordenados.get(i).getValue().size()));
        }

        RankingMensual ranking = rankingRepository.findByAnioAndMes(anio, mes)
                .orElseGet(() -> new RankingMensual(anio, mes));
        ranking.actualizar(posiciones, LocalDateTime.now(reloj));
        ranking = rankingRepository.save(ranking);
        log.info("Ranking de {}/{} generado con {} donantes", mes, anio, posiciones.size());
        avisarPodio(ranking, periodo.equals(YearMonth.now(reloj)));
        return respuesta(ranking, ranking.getPosiciones());
    }

    @Transactional(readOnly = true)
    public RankingResponse obtener(int anio, int mes) {
        validarMes(anio, mes);
        RankingMensual ranking = rankingRepository.findByAnioAndMes(anio, mes)
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay ranking generado para " + mes + "/" + anio + "."));
        return respuesta(ranking, ranking.getPosiciones());
    }

    /** Historial: los meses con ranking, del más reciente al más viejo. */
    @Transactional(readOnly = true)
    public List<RankingResumenResponse> historial() {
        return rankingRepository.findAllByOrderByAnioDescMesDesc().stream()
                .map(r -> new RankingResumenResponse(r.getAnio(), r.getMes(), r.getGeneradoEn(), r.getPosiciones().size()))
                .toList();
    }

    /** Los tres primeros del último ranking: la sección destacada de la aplicación. */
    @Transactional(readOnly = true)
    public RankingResponse destacados() {
        RankingMensual ranking = rankingRepository.findFirstByOrderByAnioDescMesDesc()
                .orElseThrow(() -> new RecursoNoEncontradoException("Todavía no hay rankings generados."));
        return respuesta(ranking, ranking.destacados());
    }

    // ------------------------------------------------------------------ privados

    /** Los observadores reciben los primeros puestos cuando se confirma la transacción. Sin donantes no hay nada que difundir. */
    private void avisarPodio(RankingMensual ranking, boolean parcial) {
        List<RankingGenerado.Puesto> podio = ranking.destacados().stream()
                .map(p -> new RankingGenerado.Puesto(p.getPosicion(), p.getDonanteId(), p.getNombre(), p.getMisionesCumplidas()))
                .toList();
        if (podio.isEmpty()) {
            return;
        }
        RankingGenerado generado = new RankingGenerado(ranking.getAnio(), ranking.getMes(), parcial, podio);
        DespuesDelCommit.ejecutar(() -> observadores.forEach(o -> o.rankingGenerado(generado)));
    }

    private static LocalDateTime ultimaObtenida(List<Insignia> insignias) {
        return insignias.stream().map(Insignia::getObtenidaEn).max(Comparator.naturalOrder()).orElse(LocalDateTime.MAX);
    }

    /**
     * A demanda se puede generar un mes cerrado o el mes en curso (parcial: se vuelve a generar al cierre). Un mes
     * futuro no tiene datos.
     */
    private YearMonth mesHastaElActual(int anio, int mes) {
        YearMonth periodo = validarMes(anio, mes);
        if (periodo.isAfter(YearMonth.now(reloj))) {
            throw new DatoInvalidoException("No se puede generar el ranking de un mes futuro: " + mes + "/" + anio + ".");
        }
        return periodo;
    }

    /** Solo se generan meses que ya terminaron: el mes en curso todavía puede cambiar. */
    private YearMonth mesCerrado(int anio, int mes) {
        YearMonth periodo = validarMes(anio, mes);
        if (!periodo.isBefore(YearMonth.now(reloj))) {
            throw new DatoInvalidoException("El ranking se genera al cierre del mes: " + mes + "/" + anio + " todavía no terminó.");
        }
        return periodo;
    }

    private static YearMonth validarMes(int anio, int mes) {
        if (mes < 1 || mes > 12 || anio < 2000 || anio > 9999) {
            throw new DatoInvalidoException("Mes o año inválido: " + mes + "/" + anio + ".");
        }
        return YearMonth.of(anio, mes);
    }

    private static RankingResponse respuesta(RankingMensual ranking, List<PosicionRanking> posiciones) {
        return new RankingResponse(ranking.getAnio(), ranking.getMes(), ranking.getGeneradoEn(),
                posiciones.stream()
                        .map(p -> new PosicionResponse(p.getPosicion(), p.getDonanteId(), p.getNombre(), p.getMisionesCumplidas()))
                        .toList());
    }
}
