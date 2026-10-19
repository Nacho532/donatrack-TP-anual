package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.contacto.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donanteFactory.DonanteFactory;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroDonante;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonanteServiceImpl implements DonanteService {

    private final DonanteRepository donanteRepository;
    private final List<ObservadorRegistroDonante> observadoresRegistro;

    public DonanteServiceImpl(DonanteRepository donanteRepository, List<ObservadorRegistroDonante> observadoresRegistro) {
        this.donanteRepository = donanteRepository;
        this.observadoresRegistro = observadoresRegistro;
    }

    private void validateCreateRequest(DatosRecibidosDonante donante) {
        if (donante == null) throw new BusinessException("El body del registrante es obligatorio");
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

        // El documento se guarda y se compara sin puntos, guiones ni espacios, igual que en la búsqueda
        String documento = donanteDto.documento() == null
                ? null
                : donanteDto.documento().replaceAll("[.\\-\\s]", "");
        if (documento != null && !documento.isBlank() && !donanteRepository.findByDocumento(documento).isEmpty()) {
            throw new BusinessException("Ya existe un donante con el documento " + documento + ".");
        }

        // El email no se puede repetir: va a ser el usuario de inicio de sesión
        String email = donanteDto.mediosDeContacto() == null ? null : donanteDto.mediosDeContacto().stream()
                .filter(m -> m.getMedio() == TipoMedioDeContacto.EMAIL)
                .map(MedioDeContacto::getContacto)
                .findFirst()
                .orElse(null);
        if (email != null && !donanteRepository.findByContacto(TipoMedioDeContacto.EMAIL, email).isEmpty()) {
            throw new BusinessException("Ya existe un donante con el email " + email + ".");
        }

        PersonaDonante nuevoDonante = DonanteFactory.crearNuevoDonante(donanteDto);
        nuevoDonante.setDocumento(documento);
        PersonaDonante donanteGuardado = donanteRepository.save(nuevoDonante);
        observadoresRegistro.forEach(o -> o.donanteRegistrado(donanteGuardado));
        return mapToResponse(donanteGuardado);
    }

    @Override
    public DonanteResponse update(Long donanteId, DatosRecibidosDonante donanteDto) {
        PersonaDonante existente = getDonanteOrThrow(donanteId);
        validateCreateRequest(donanteDto);
        PersonaDonante donanteActualizado = DonanteFactory.crearNuevoDonante(donanteDto);
        donanteActualizado.setId(donanteId);
        // La cuenta vinculada no se cambia desde una edición del perfil
        donanteActualizado.setUsuarioId(existente.getUsuarioId());
        PersonaDonante guardado = donanteRepository.save(donanteActualizado);
        observadoresRegistro.forEach(o -> o.donanteRegistrado(guardado));
        return mapToResponse(guardado);
    }

    @Override
    public List<DonanteResponse> buscar(String termino) {
        if (termino == null || termino.isBlank()) {
            return List.of();
        }
        String limpio = termino.trim();

        List<PersonaDonante> encontrados = limpio.contains("@")
                ? donanteRepository.findByContacto(TipoMedioDeContacto.EMAIL, limpio)
                // "30.111.222" o "20-30111222-3" -> solo dígitos, como se guardan en el CSV
                : donanteRepository.findByDocumento(limpio.replaceAll("[.\\-\\s]", ""));

        return encontrados.stream()
                .map(d -> getById(d.getId()))
                .toList();
    }
}
