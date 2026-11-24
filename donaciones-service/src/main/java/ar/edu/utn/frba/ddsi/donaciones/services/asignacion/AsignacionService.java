package ar.edu.utn.frba.ddsi.donaciones.services.asignacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.PropuestaAsignacionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AsignacionService {

    private final NecesidadRepository necesidadRepo;
    private final List<AlgoritmoAsignacion> algoritmos;
    private final PropuestaAsignacionRepository propuestaRepo;
    private final DonacionRepository donacionRepo;
    private final List<ObservadorDonaciones> observadores;

    public AsignacionService(NecesidadRepository necesidadRepo, List<AlgoritmoAsignacion> algoritmos, PropuestaAsignacionRepository propuestaRepo, DonacionRepository donacionRepo, List<ObservadorDonaciones> observadores) {
        this.necesidadRepo = necesidadRepo;
        this.algoritmos = algoritmos;
        this.propuestaRepo = propuestaRepo;
        this.donacionRepo = donacionRepo;
        this.observadores = observadores;
    }

    public ResultadoAsignacion ejecutar(DonacionIndependiente donacion){

        Long subId = donacion.getSubcategoria().getId();

        // Solo las que todavía pueden recibir: una extraordinaria cubierta o vencida no vuelve a pedir bienes
        LocalDateTime ahora = LocalDateTime.now();
        List<Necesidad> necesidadesFiltradas = necesidadRepo.findBySubcategoriaId(subId).stream()
                .filter(n -> n.aceptaDonaciones(ahora))
                .toList();

        List<List<Necesidad>> rankingsPorAlgoritmo = algoritmos.stream()
                .map(algoritmo -> generarRanking(algoritmo, donacion ,necesidadesFiltradas, 10))
                .toList();

        List<Necesidad> interseccion = rankingsPorAlgoritmo.stream()
                .reduce((lista1, lista2) -> lista1.stream()
                        .filter(lista2::contains)
                        .toList())
                .orElse(List.of());

        ResultadoAsignacion resultado = new ResultadoAsignacion(interseccion, rankingsPorAlgoritmo);
        propuestaRepo.guardar(donacion.getId(), resultado);

        return resultado;
    }

    private List<Necesidad> generarRanking(AlgoritmoAsignacion algoritmo, DonacionIndependiente donacion, List<Necesidad> necesidadesFiltradas, int limite) {
        return necesidadesFiltradas.stream()
                .collect(Collectors.toMap(
                        necesidad -> necesidad,
                        necesidad -> algoritmo.puntuar(donacion, necesidad)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<Necesidad, Double>comparingByValue().reversed())
                .limit(limite)
                .map(Map.Entry::getKey)
                .toList();
    }

    /** Nombres de los algoritmos, en el mismo orden que sus rankings en ResultadoAsignacion. */
    public List<String> nombresDeAlgoritmos() {
        return algoritmos.stream().map(AlgoritmoAsignacion::nombre).toList();
    }

    public ResultadoAsignacion obtenerRankingGuardado(Long donacionId) {
        return propuestaRepo.buscarPorDonacionId(donacionId);
    }

    @Transactional
    public void confirmarAsignacion(Long donacionId, long necesidadId, double volumenM3, String usuarioResponsable){

        if (volumenM3 <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El volumen (m3) de la donación es obligatorio y debe ser mayor a 0.");
        }

        DonacionIndependiente donacionFinal = donacionRepo.findById(donacionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la donación especificada."));

        // Solo se asigna lo que está en depósito sin asignar: evita reasignar
        // una donación ya asignada y que logística la reciba dos veces
        if (donacionFinal.getEstado() != EstadoDonacion.EN_DEPOSITO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La donación ya no está en depósito (estado actual: " + donacionFinal.getEstado() + ").");
        }

        Necesidad necesidadFinal = necesidadRepo.findById(necesidadId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la necesidad especificada."));
        if (!necesidadFinal.aceptaDonaciones(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Esa necesidad ya está cubierta o cerrada: elegí otra o volvé a calcular las propuestas.");
        }

        donacionFinal.setVolumenM3(volumenM3);
        donacionFinal.setNecesidadConfirmada(necesidadFinal);
        donacionFinal.setFechaAsignacion(LocalDateTime.now());

        donacionFinal.cambiarEstado(
                EstadoDonacion.ASIGNADA,
                "Asignación confirmada a: " + necesidadFinal.getEntidad().getRazonSocial(),
                usuarioResponsable == null || usuarioResponsable.isBlank() ? "Administrador" : usuarioResponsable
        );
        donacionRepo.save(donacionFinal);

        // Notificacion
        observadores.forEach(o -> o.donacionAsignada(donacionFinal, necesidadFinal));
    }

    public int procesarLoteDonacionesMasivo(){
        //CUANDO SE PONGA UNA BASE DE DATOS, MODIFICAR PARA QUE TRABAJE CON LOTES.
        List<DonacionIndependiente> donaciones = donacionRepo.findByEstado(EstadoDonacion.EN_DEPOSITO);
        int donacionesProcesadas = 0;
        for(DonacionIndependiente donacion : donaciones){
            this.ejecutar(donacion);
            donacionesProcesadas++;
        }
        return donacionesProcesadas;
    }
}