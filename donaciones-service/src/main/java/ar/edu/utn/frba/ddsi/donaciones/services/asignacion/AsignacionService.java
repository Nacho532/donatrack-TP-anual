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
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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

        String sub = donacion.getSubcategoria().getNombre();

        List<Necesidad> necesidadesFiltradas = necesidadRepo.findBySubcategoriaNombre(sub);

        List<List<Necesidad>> rankingsPorAlgoritmo = algoritmos.stream()
                .map(algoritmo -> {
                    Map<Necesidad, Double> puntajes = algoritmo.puntuar(donacion, necesidadesFiltradas);

                    return puntajes.entrySet().stream()
                            .sorted(Map.Entry.<Necesidad, Double>comparingByValue().reversed())
                            .limit(10)
                            .map(Map.Entry::getKey)
                            .toList();
                })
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

    public ResultadoAsignacion obtenerRankingGuardado(Long donacionId) {
        return propuestaRepo.buscarPorDonacionId(donacionId);
    }
    public void confirmarAsignacion(Long donacionId, long necesidadId){
        Optional<DonacionIndependiente> donacionAChequear = donacionRepo.findById(donacionId);
        Optional<Necesidad> necesidadAChequear = necesidadRepo.findById(necesidadId);

        if (donacionAChequear.isEmpty() || necesidadAChequear.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la donación o la necesidad especificada.");
        }
        DonacionIndependiente donacionFinal = donacionAChequear.get();
        Necesidad necesidadFinal = necesidadAChequear.get();
        donacionFinal.cambiarEstado(
                EstadoDonacion.ASIGNADA,
                "Asignación confirmada a: " + necesidadFinal.getEntidad().getRazonSocial(),
                "Administrador"
        );
        donacionRepo.save(donacionFinal);

        // Notificacion
        observadores.forEach(o -> o.donacionAsignada(donacionFinal, necesidadFinal));
    }
}