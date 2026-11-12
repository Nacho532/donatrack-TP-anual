package ar.edu.utn.frba.ddsi.donaciones.services.impl;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

import ar.edu.utn.frba.ddsi.donaciones.dto.AdministradorResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosAdministrador;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaAdministradora.PersonaAdministradora;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroAdministrador;
import ar.edu.utn.frba.ddsi.donaciones.repositories.PersonaAdministradoraRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaAdministradoraService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonaAdministradoraServiceImpl implements PersonaAdministradoraService {

    private final PersonaAdministradoraRepository repository;
    private final List<ObservadorRegistroAdministrador> observadoresRegistro;

    public PersonaAdministradoraServiceImpl(PersonaAdministradoraRepository repository,
                                             List<ObservadorRegistroAdministrador> observadoresRegistro) {
        this.repository = repository;
        this.observadoresRegistro = observadoresRegistro;
    }

    @Override
    public AdministradorResponse create(DatosRecibidosAdministrador datos) {
        if (datos == null || datos.email() == null || datos.email().isBlank()) {
            throw new BusinessException("El email de la persona administradora es obligatorio");
        }
        PersonaAdministradora administrador = new PersonaAdministradora(null, datos.nombre(), datos.email());
        PersonaAdministradora guardado = repository.save(administrador);
        observadoresRegistro.forEach(o -> o.administradorRegistrado(guardado));
        return mapToResponse(guardado);
    }

    @Override
    public List<AdministradorResponse> getAll() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        PersonaAdministradora administrador = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la persona administradora con id " + id));
        repository.delete(administrador);
    }

    @Override
    @Transactional
    public void vincularCuenta(UUID usuarioId, String email, String nombre) {
        if (repository.findByUsuarioId(usuarioId).isPresent()) {
            return; // evento repetido
        }
        repository.findFirstByEmailIgnoreCaseAndUsuarioIdIsNull(email).ifPresentOrElse(existente -> {
            existente.setUsuarioId(usuarioId);
            if (existente.getNombre() == null || existente.getNombre().isBlank()) {
                existente.setNombre(nombre);
            }
        }, () -> {
            PersonaAdministradora nueva = new PersonaAdministradora(null, nombre, email);
            nueva.setUsuarioId(usuarioId);
            PersonaAdministradora guardada = repository.save(nueva);
            observadoresRegistro.forEach(o -> o.administradorRegistrado(guardada));
        });
    }

    @Override
    @Transactional
    public void quitarCuenta(UUID usuarioId) {
        repository.findByUsuarioId(usuarioId).ifPresent(repository::delete);
    }

    private AdministradorResponse mapToResponse(PersonaAdministradora administrador) {
        return new AdministradorResponse(administrador.getId(), administrador.getNombre(), administrador.getEmail());
    }
}
