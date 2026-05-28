package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donanteFactory.DonanteFactory;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import org.springframework.stereotype.Service;

@Service
public class DonanteServiceImpl implements DonanteService {

    private final DonanteRepository donanteRepository;

    public DonanteServiceImpl(DonanteRepository donanteRepository) {
        this.donanteRepository = donanteRepository;
    }

    private void validateCreateRequest(DatosRecibidosDonante donante) {
        if (donante == null) throw new BusinessException("El body del registrante es obligatorio");
        /*
        if (request.comercioId() == null) throw new BusinessException("El comercioId es obligatorio");
        if (request.tipoProductoId() == null) throw new BusinessException("El tipoProductoId es obligatorio");
        validateCommonFields(request.precioBase(), request.descripcion());
        */
    }

    @Override
    public DonanteResponse getById(Long donanteId) {
        PersonaDonante donanteObtenido = getDonanteOrThrow(donanteId);
        return mapToResponse(donanteObtenido);
    }

    private PersonaDonante getDonanteOrThrow(Long donanteId) {
        return donanteRepository.findById(donanteId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró donante con id " + donanteId));
    }

    private DonanteResponse mapToResponse(PersonaDonante donante) {
        String nombreAMostrar;
        if (donante.getTipoPersona() == TipoPersona.HUMANA) {
            nombreAMostrar = donante.getNombre();
        } else {
            nombreAMostrar = donante.getRazonSocial();
        }
        return new DonanteResponse(
                donante.getId(),
                nombreAMostrar,
                donante.getDocumento(),
                donante.getDireccion(),
                donante.getTipoPersona()
        );
    }

    @Override
    public void deleteById(Long donanteId) {
        PersonaDonante donante = getDonanteOrThrow(donanteId);
        donanteRepository.delete(donante);
    }

    @Override
    public DonanteResponse create(DatosRecibidosDonante donanteDto) {
        validateCreateRequest(donanteDto);
        PersonaDonante nuevoDonante = DonanteFactory.crearNuevoDonante(donanteDto);
        PersonaDonante donanteGuardado = donanteRepository.save(nuevoDonante);
        return mapToResponse(donanteGuardado);
    }
}
