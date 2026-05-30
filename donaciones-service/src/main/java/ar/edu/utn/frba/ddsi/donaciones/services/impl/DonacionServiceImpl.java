package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.*;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.SegmentadorDonacionesService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class DonacionServiceImpl implements DonacionService {

    private final DonanteRepository donanteRepository;
    private final DonacionRepository donacionRepository;
    private final SegmentadorDonacionesService segmentadorService;

    // Inyección por constructor
    public DonacionServiceImpl(
            DonanteRepository donanteRepository,
            SegmentadorDonacionesService segmentadorService,
            DonacionRepository donacionRepository
    ) {
        this.donanteRepository = donanteRepository;
        this.segmentadorService = segmentadorService;
        this.donacionRepository = donacionRepository;
    }

    private PersonaDonante getDonanteOrThrow( Long donanteId ){
        return  donanteRepository.findById(donanteId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró donante con id " + donanteId));
    }

    @Override
    public DonacionesResponse registrarDonacion(DatosRecibidosDonaciones request) {
        // 1. Verificar si existe el donante (si no existe, lanza 404 de forma automática)
        PersonaDonante personaDonante = getDonanteOrThrow(request.donanteId());

        List<DonacionIndependiente> donacionesSegmentadas = segmentadorService.segmentar(request.bienes(), personaDonante);

        for (DonacionIndependiente donacionIndependiente : donacionesSegmentadas) {
            donacionRepository.save(donacionIndependiente);
        }

        // 4. El director construye y retorna la respuesta final
        return construirRespuesta(donacionesSegmentadas);
    }

    private DonacionesResponse construirRespuesta(List<DonacionIndependiente> donaciones) {
        List<DonacionResumidaDTO> detalles = donaciones.stream()
                .map(d -> new DonacionResumidaDTO(
                        d.getId(),
                        d.getCantidadTotal(),
                        d.getUnidad(),
                        d.getSubcategoria().getNombre(),
                        d.getFechaVencimiento(),
                        d.getEsNuevo(),
                        d.getEstado().toString(),
                        d.getBienesAsociados().stream()
                                .map(b -> new BienResumidoDTO(b.getDescripcion(), b.getCantidad(), b.getUnidad()))
                                .toList()
                ))
                .toList();

        String mensaje = String.format("Se registraron exitosamente %d donaciones de forma independiente.", donaciones.size());

        return new DonacionesResponse(mensaje, detalles);
    }
}
