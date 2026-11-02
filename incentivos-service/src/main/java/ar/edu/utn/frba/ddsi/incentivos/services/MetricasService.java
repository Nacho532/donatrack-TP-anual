package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dtos.DonantesPorCategoria;
import ar.edu.utn.frba.ddsi.incentivos.dtos.MetricaMensual;
import ar.edu.utn.frba.ddsi.incentivos.dtos.MetricaMensualGeneral;
import ar.edu.utn.frba.ddsi.incentivos.dtos.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.MetricasGeneralesResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.PosicionDonante;
import ar.edu.utn.frba.ddsi.incentivos.dtos.TotalesActividad;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.incentivos.models.actividad.DonacionRegistrada;
import ar.edu.utn.frba.ddsi.incentivos.models.actividad.EntregaRecibida;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonacionRegistradaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.EntregaRecibidaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.InsigniaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.RankingMensualRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Analítica de donantes: métricas de actividad de cada donante (período actual y acumulado) e
 * información agregada del sistema para las personas administradoras.
 *
 * <p>El período es el mes calendario. Se calcula en memoria con la actividad que ya guarda incentivos
 * (donaciones, entregas e insignias): para el volumen del TP alcanza y evita consultas por cada mes.</p>
 */
@Service
public class MetricasService {

    /** Meses de evolución si no se pide otra cantidad, y el máximo permitido. */
    public static final int MESES_POR_DEFECTO = 6;
    public static final int MESES_MAXIMO = 24;

    private final DonanteRepository donanteRepository;
    private final CategoriaRepository categoriaRepository;
    private final DonacionRegistradaRepository donacionRepository;
    private final EntregaRecibidaRepository entregaRepository;
    private final InsigniaRepository insigniaRepository;
    private final RankingMensualRepository rankingRepository;
    private final Clock reloj;

    public MetricasService(DonanteRepository donanteRepository, CategoriaRepository categoriaRepository,
                           DonacionRegistradaRepository donacionRepository, EntregaRecibidaRepository entregaRepository,
                           InsigniaRepository insigniaRepository, RankingMensualRepository rankingRepository,
                           Clock reloj) {
        this.donanteRepository = donanteRepository;
        this.categoriaRepository = categoriaRepository;
        this.donacionRepository = donacionRepository;
        this.entregaRepository = entregaRepository;
        this.insigniaRepository = insigniaRepository;
        this.rankingRepository = rankingRepository;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public MetricasDonanteResponse delDonante(Long donanteId, Integer meses) {
        int cantidadMeses = validarMeses(meses);
        List<DonacionRegistrada> donaciones = donacionRepository.findByDonanteId(donanteId);
        List<EntregaRecibida> entregas = entregaRepository.findByDonanteId(donanteId);
        List<Insignia> insignias = donanteRepository.findById(donanteId).map(Donante::getInsignias).orElse(List.of());

        YearMonth actual = YearMonth.now(reloj);
        TotalesActividad acumulado = totales(donaciones, entregas, insignias, d -> true);
        TotalesActividad periodoActual = totales(donaciones, entregas, insignias, f -> YearMonth.from(f).equals(actual));
        TotalesActividad mesAnterior = totales(donaciones, entregas, insignias,
                f -> YearMonth.from(f).equals(actual.minusMonths(1)));

        List<MetricaMensual> evolucion = new ArrayList<>();
        for (YearMonth mes : ultimosMeses(actual, cantidadMeses)) {
            evolucion.add(new MetricaMensual(mes.getYear(), mes.getMonthValue(),
                    donaciones.stream().filter(d -> YearMonth.from(d.getFecha()).equals(mes)).count(),
                    donaciones.stream().filter(d -> YearMonth.from(d.getFecha()).equals(mes))
                            .mapToLong(DonacionRegistrada::getCantidadBienes).sum(),
                    entregas.stream().filter(e -> YearMonth.from(e.getFecha()).equals(mes)).count()));
        }

        PosicionDonante ranking = rankingRepository.findFirstByOrderByAnioDescMesDesc()
                .flatMap(r -> r.posicionDe(donanteId).map(p -> new PosicionDonante(r.getAnio(), r.getMes(),
                        p.getPosicion(), p.getMisionesCumplidas(), r.getPosiciones().size())))
                .orElse(null);

        return new MetricasDonanteResponse(donanteId, acumulado, periodoActual, mesAnterior, evolucion, ranking);
    }

    @Transactional(readOnly = true)
    public MetricasGeneralesResponse generales(Integer meses) {
        int cantidadMeses = validarMeses(meses);
        YearMonth actual = YearMonth.now(reloj);
        List<YearMonth> periodo = ultimosMeses(actual, cantidadMeses);
        LocalDateTime desde = periodo.getFirst().atDay(1).atStartOfDay();

        List<DonacionRegistrada> donaciones = donacionRepository.findByFechaGreaterThanEqual(desde);
        List<EntregaRecibida> entregas = entregaRepository.findByFechaGreaterThanEqual(desde);
        List<Insignia> insignias = insigniaRepository.findByObtenidaEnGreaterThanEqual(desde);

        List<MetricaMensualGeneral> evolucion = new ArrayList<>();
        for (YearMonth mes : periodo) {
            List<DonacionRegistrada> delMes = donaciones.stream().filter(d -> YearMonth.from(d.getFecha()).equals(mes)).toList();
            evolucion.add(new MetricaMensualGeneral(mes.getYear(), mes.getMonthValue(),
                    delMes.size(),
                    delMes.stream().mapToLong(DonacionRegistrada::getCantidadBienes).sum(),
                    delMes.stream().map(DonacionRegistrada::getDonanteId).distinct().count(),
                    entregas.stream().filter(e -> YearMonth.from(e.getFecha()).equals(mes)).count(),
                    insignias.stream().filter(i -> YearMonth.from(i.getObtenidaEn()).equals(mes)).count()));
        }

        List<DonantesPorCategoria> porCategoria = categoriaRepository.findAllByOrderByOrdenAsc().stream()
                .map(c -> new DonantesPorCategoria(c.getNombre(), donanteRepository.countByCategoria(c)))
                .toList();

        return new MetricasGeneralesResponse(
                donanteRepository.count(),
                donacionRepository.count(),
                donacionRepository.totalDeBienes(),
                entregaRepository.count(),
                entregaRepository.cantidadDeOrganizacionesAyudadas(),
                insigniaRepository.count(),
                porCategoria,
                evolucion);
    }

    // ------------------------------------------------------------------ privados

    private static TotalesActividad totales(List<DonacionRegistrada> donaciones, List<EntregaRecibida> entregas,
                                            List<Insignia> insignias, Predicate<LocalDateTime> enPeriodo) {
        List<DonacionRegistrada> d = donaciones.stream().filter(x -> enPeriodo.test(x.getFecha())).toList();
        List<EntregaRecibida> e = entregas.stream().filter(x -> enPeriodo.test(x.getFecha())).toList();
        return new TotalesActividad(
                d.size(),
                d.stream().mapToLong(DonacionRegistrada::getCantidadBienes).sum(),
                e.size(),
                e.stream().map(EntregaRecibida::getEntidadBeneficiariaId).filter(Objects::nonNull).distinct().count(),
                insignias.stream().filter(i -> enPeriodo.test(i.getObtenidaEn())).count());
    }

    /** Los últimos {@code cantidad} meses, del más viejo al actual. */
    private static List<YearMonth> ultimosMeses(YearMonth actual, int cantidad) {
        List<YearMonth> meses = new ArrayList<>();
        for (int i = cantidad - 1; i >= 0; i--) {
            meses.add(actual.minusMonths(i));
        }
        return meses;
    }

    private static int validarMeses(Integer meses) {
        if (meses == null) {
            return MESES_POR_DEFECTO;
        }
        if (meses < 1 || meses > MESES_MAXIMO) {
            throw new DatoInvalidoException("La cantidad de meses tiene que estar entre 1 y " + MESES_MAXIMO + ".");
        }
        return meses;
    }
}
