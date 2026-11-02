package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dtos.EstadoMision;
import ar.edu.utn.frba.ddsi.incentivos.dtos.InsigniaPublicaResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.InsigniaResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.MisionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.MisionesDonanteResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.PerfilPublicoResponse;
import ar.edu.utn.frba.ddsi.incentivos.eventos.DonacionRegistradaEvent;
import ar.edu.utn.frba.ddsi.incentivos.eventos.EntregaExitosaEvent;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.DatoInvalidoException;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frba.ddsi.incentivos.models.actividad.DonacionRegistrada;
import ar.edu.utn.frba.ddsi.incentivos.models.actividad.EntregaRecibida;
import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.donantes.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.ActividadDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.CondicionMision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import ar.edu.utn.frba.ddsi.incentivos.observers.CambioDeCategoria;
import ar.edu.utn.frba.ddsi.incentivos.observers.MisionCumplida;
import ar.edu.utn.frba.ddsi.incentivos.observers.ObservadorIncentivos;
import ar.edu.utn.frba.ddsi.incentivos.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonacionRegistradaRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.repositories.EntregaRecibidaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Misiones, insignias y categorías de los donantes.
 *
 * <p>Cada donación registrada y cada entrega exitosa (eventos de donaciones y logística) se guarda y
 * después se evalúa la misión actual del donante. Si se cumple, gana la insignia; si con eso completó
 * su categoría, sube a la siguiente. Los avisos (notificaciones y n8n) salen después del commit.</p>
 */
@Service
public class IncentivosService {

    private static final Logger log = LoggerFactory.getLogger(IncentivosService.class);

    private final CategoriaRepository categoriaRepository;
    private final DonanteRepository donanteRepository;
    private final DonacionRegistradaRepository donacionRepository;
    private final EntregaRecibidaRepository entregaRepository;
    private final List<ObservadorIncentivos> observadores;
    private final Clock reloj;

    public IncentivosService(CategoriaRepository categoriaRepository,
                             DonanteRepository donanteRepository,
                             DonacionRegistradaRepository donacionRepository,
                             EntregaRecibidaRepository entregaRepository,
                             List<ObservadorIncentivos> observadores,
                             Clock reloj) {
        this.categoriaRepository = categoriaRepository;
        this.donanteRepository = donanteRepository;
        this.donacionRepository = donacionRepository;
        this.entregaRepository = entregaRepository;
        this.observadores = observadores;
        this.reloj = reloj;
    }

    // ------------------------------------------------------------------ actividad (eventos)

    /**
     * Registra una donación y evalúa la misión actual del donante. Un evento repetido (misma
     * donación) se ignora, así un reintento de RabbitMQ no cuenta dos veces.
     */
    @Transactional
    public void registrarDonacion(DonacionRegistradaEvent evento) {
        if (evento.donacionId() == null || evento.donanteId() == null) {
            log.warn("Donación sin id o sin donante, se descarta: {}", evento);
            return;
        }
        if (donacionRepository.existsById(evento.donacionId())) {
            log.info("Donación {} ya registrada, se ignora el evento repetido", evento.donacionId());
            return;
        }
        LocalDateTime fecha = fechaDe(evento.fechaHora());
        String categoria = evento.categoria() != null && !evento.categoria().isBlank()
                ? evento.categoria().trim() : "Sin categoría";
        int bienes = evento.cantidadBienes() == null ? 0 : evento.cantidadBienes();

        Donante donante = donanteOCrear(evento.donanteId(), evento.nombreDonante());
        donante.actualizarNombre(evento.nombreDonante());
        donacionRepository.save(new DonacionRegistrada(
                evento.donacionId(), evento.donanteId(), categoria, evento.subcategoria(), bienes, fecha));

        evaluarMisionActual(donante, fecha);
    }

    /** Registra una entrega exitosa (cuenta para "Donaciones Exitosas") y evalúa la misión actual. */
    @Transactional
    public void registrarEntrega(EntregaExitosaEvent evento) {
        if (evento.donacionId() == null || evento.donanteId() == null) {
            log.warn("Entrega sin donación o sin donante, se descarta: {}", evento);
            return;
        }
        if (entregaRepository.existsById(evento.donacionId())) {
            log.info("Entrega de la donación {} ya registrada, se ignora el evento repetido", evento.donacionId());
            return;
        }
        LocalDateTime fecha = fechaDe(evento.fechaYHora());
        Donante donante = donanteOCrear(evento.donanteId(), null);
        entregaRepository.save(new EntregaRecibida(
                evento.donacionId(), evento.donanteId(), evento.entidadBeneficiariaId(), fecha));

        evaluarMisionActual(donante, fecha);
    }

    /**
     * Si la actividad desde que empezó la misión actual alcanza el objetivo, la completa (insignia) y,
     * si era la última de la categoría, sube al donante a la siguiente. La siguiente misión arranca
     * en {@code cuando}, así lo que cumplió esta no cuenta para la próxima.
     */
    private void evaluarMisionActual(Donante donante, LocalDateTime cuando) {
        Optional<Mision> actual = donante.misionActual();
        if (actual.isEmpty()) {
            return; // completó todas las misiones de la última categoría
        }
        Mision mision = actual.get();
        CondicionMision condicion = mision.getCondicion();
        int progreso = condicion.progreso(actividadDesde(donante), cuando.toLocalDate());
        if (!condicion.seCumple(progreso)) {
            return;
        }

        Categoria categoria = donante.getCategoria();
        donante.completarMisionActual(cuando);
        List<Runnable> avisos = new ArrayList<>();
        MisionCumplida cumplida = new MisionCumplida(donante.getId(), donante.nombreParaMostrar(),
                mision.getNombre(), mision.descripcion(), categoria.getNombre(), cuando);
        avisos.add(() -> observadores.forEach(o -> o.misionCumplida(cumplida)));
        log.info("Donante {} cumplió la misión '{}'", donante.getId(), mision.getNombre());

        if (donante.completoSuCategoria()) {
            Optional<Categoria> siguiente = categoriaRepository.findFirstByOrdenGreaterThanOrderByOrdenAsc(categoria.getOrden());
            if (siguiente.isPresent()) {
                donante.subirA(siguiente.get(), cuando);
                CambioDeCategoria cambio = new CambioDeCategoria(donante.getId(), donante.nombreParaMostrar(),
                        categoria.getNombre(), siguiente.get().getNombre(), cuando);
                avisos.add(() -> observadores.forEach(o -> o.categoriaCambiada(cambio)));
                log.info("Donante {} subió de {} a {}", donante.getId(), categoria.getNombre(), siguiente.get().getNombre());
            }
        }
        despuesDelCommit(avisos);
    }

    // ------------------------------------------------------------------ consultas

    /** Misiones de la categoría actual del donante, en orden, con su progreso. */
    @Transactional(readOnly = true)
    public MisionesDonanteResponse misiones(Long donanteId) {
        Donante donante = donanteOVacio(donanteId);
        Categoria categoria = donante.getCategoria();
        LocalDate hoy = LocalDate.now(reloj);
        ActividadDonante actividad = donante.completoSuCategoria() ? ActividadDonante.vacia() : actividadDesde(donante);

        List<Mision> misiones = categoria.getMisiones();
        List<MisionResponse> respuesta = new ArrayList<>();
        for (int i = 0; i < misiones.size(); i++) {
            Mision mision = misiones.get(i);
            CondicionMision condicion = mision.getCondicion();
            int objetivo = condicion.getObjetivo();
            if (i < donante.getMisionesCompletadasEnCategoria()) {
                respuesta.add(misionResponse(mision, EstadoMision.COMPLETADA, objetivo, false));
            } else if (i == donante.getMisionesCompletadasEnCategoria()) {
                int progreso = Math.min(condicion.progreso(actividad, hoy), objetivo);
                respuesta.add(misionResponse(mision, EstadoMision.EN_CURSO, progreso,
                        condicion.perdioProgreso(actividad, hoy)));
            } else {
                respuesta.add(misionResponse(mision, EstadoMision.BLOQUEADA, 0, false));
            }
        }
        String siguiente = categoriaRepository.findFirstByOrdenGreaterThanOrderByOrdenAsc(categoria.getOrden())
                .map(Categoria::getNombre).orElse(null);
        boolean todasCompletadas = siguiente == null && donante.completoSuCategoria();
        return new MisionesDonanteResponse(donanteId, categoria.getNombre(), siguiente, todasCompletadas, respuesta);
    }

    @Transactional(readOnly = true)
    public List<InsigniaResponse> insignias(Long donanteId) {
        return donanteRepository.findById(donanteId)
                .map(d -> d.getInsignias().stream().map(IncentivosService::insigniaResponse).toList())
                .orElse(List.of());
    }

    /** Muestra u oculta una insignia en el perfil público del donante. */
    @Transactional
    public InsigniaResponse cambiarVisibilidad(Long donanteId, Long insigniaId, Boolean visible) {
        if (visible == null) {
            throw new DatoInvalidoException("Indicá si la insignia es visible: {\"visible\": true} o {\"visible\": false}.");
        }
        Insignia insignia = donanteRepository.findById(donanteId)
                .flatMap(d -> d.insignia(insigniaId))
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El donante " + donanteId + " no tiene la insignia " + insigniaId + "."));
        insignia.cambiarVisibilidad(visible);
        return insigniaResponse(insignia);
    }

    /** Categoría e insignias visibles: lo que se muestra públicamente junto al nombre. */
    @Transactional(readOnly = true)
    public PerfilPublicoResponse perfilPublico(Long donanteId) {
        Donante donante = donanteOVacio(donanteId);
        List<InsigniaPublicaResponse> visibles = donante.getInsignias().stream()
                .filter(Insignia::isVisible)
                .map(i -> new InsigniaPublicaResponse(i.getMision().getNombre(), i.getMision().descripcion(), i.getObtenidaEn()))
                .toList();
        return new PerfilPublicoResponse(donanteId, donante.getNombre(), donante.getCategoria().getNombre(), visibles);
    }

    // ------------------------------------------------------------------ privados

    private Donante donanteOCrear(Long donanteId, String nombre) {
        return donanteRepository.findById(donanteId)
                .orElseGet(() -> donanteRepository.save(Donante.nuevo(donanteId, nombre, primeraCategoria())));
    }

    /**
     * Un donante que todavía no donó no está en la base, pero igual tiene categoría (la primera) y una
     * misión por hacer: se devuelve sin guardarlo.
     */
    private Donante donanteOVacio(Long donanteId) {
        return donanteRepository.findById(donanteId)
                .orElseGet(() -> Donante.nuevo(donanteId, null, primeraCategoria()));
    }

    private Categoria primeraCategoria() {
        return categoriaRepository.findFirstByOrderByOrdenAsc()
                .orElseThrow(() -> new IllegalStateException("No hay categorías de donante cargadas."));
    }

    /** Donaciones y entregas posteriores al inicio de la misión actual (todas, si nunca completó una). */
    private ActividadDonante actividadDesde(Donante donante) {
        LocalDateTime desde = donante.getInicioMisionActual();
        if (desde == null) {
            return new ActividadDonante(donacionRepository.findByDonanteId(donante.getId()),
                    entregaRepository.findByDonanteId(donante.getId()));
        }
        return new ActividadDonante(donacionRepository.findByDonanteIdAndFechaAfter(donante.getId(), desde),
                entregaRepository.findByDonanteIdAndFechaAfter(donante.getId(), desde));
    }

    private LocalDateTime fechaDe(String texto) {
        if (texto != null && !texto.isBlank()) {
            try {
                return LocalDateTime.parse(texto);
            } catch (DateTimeParseException e) {
                log.warn("Fecha '{}' inválida en el evento, se usa la fecha actual", texto);
            }
        }
        return LocalDateTime.now(reloj);
    }

    /** Los observadores se enteran recién cuando la transacción se confirmó. */
    private static void despuesDelCommit(List<Runnable> avisos) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    avisos.forEach(Runnable::run);
                }
            });
        } else {
            avisos.forEach(Runnable::run);
        }
    }

    private static MisionResponse misionResponse(Mision mision, EstadoMision estado, int progreso, boolean rachaPerdida) {
        int objetivo = mision.objetivo();
        return new MisionResponse(mision.getId(), mision.getNombre(), mision.getCondicion().tipo(), mision.descripcion(),
                estado, progreso, objetivo, Math.max(objetivo - progreso, 0), rachaPerdida);
    }

    private static InsigniaResponse insigniaResponse(Insignia insignia) {
        Mision mision = insignia.getMision();
        return new InsigniaResponse(insignia.getId(), mision.getId(), mision.getNombre(), mision.descripcion(),
                insignia.getObtenidaEn(), insignia.isVisible());
    }
}
