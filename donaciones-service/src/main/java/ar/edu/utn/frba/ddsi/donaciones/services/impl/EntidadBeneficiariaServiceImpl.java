package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosEntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.dto.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAlta;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroEntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {

    private final EntidadBeneficiariaRepository repository;
    private final List<ObservadorRegistroEntidadBeneficiaria> observadoresRegistro;

    public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepository repository,
                                           List<ObservadorRegistroEntidadBeneficiaria> observadoresRegistro) {
        this.repository = repository;
        this.observadoresRegistro = observadoresRegistro;
    }

    @Override
    public EntidadBeneficiariaResponse getById(Long id) {
        EntidadBeneficiaria entidad = getEntidadOrThrow(id);
        return mapToResponse(entidad);
    }

    @Override
    public List<EntidadBeneficiariaResponse> getAll() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ResultadoAlta<EntidadBeneficiariaResponse> create(DatosRecibidosEntidadBeneficiaria datos) {
        // Idempotencia: si el SSR reintenta (o reanuda un registro cortado) con la misma cuenta,
        // se devuelve el perfil que ya existe en lugar de rechazarlo por razón social repetida.
        // Va antes de validar: un 400 acá haría que el SSR borre una cuenta que sí tiene perfil.
        if (datos != null && datos.usuarioId() != null) {
            var existente = repository.findByUsuarioId(datos.usuarioId());
            if (existente.isPresent()) {
                return ResultadoAlta.existente(mapToResponse(existente.get()));
            }
        }
        validarDatos(datos);
        if (repository.findByRazonSocial(datos.razonSocial()).isPresent()) {
            throw new BusinessException("Ya existe una entidad beneficiaria con la razón social: " + datos.razonSocial());
        }
        EntidadBeneficiaria nueva = new EntidadBeneficiaria(
                null,
                datos.razonSocial(),
                datos.direccion(),
                datos.telefono(),
                datos.representantes() != null ? new ArrayList<>(datos.representantes()) : new ArrayList<>(),
                new ArrayList<>()
        );
        nueva.ubicarEn(datos.latitud(), datos.longitud());
        nueva.setUsuarioId(datos.usuarioId());
        EntidadBeneficiaria guardada = repository.save(nueva);
        observadoresRegistro.forEach(o -> o.entidadRegistrada(guardada));
        return ResultadoAlta.nuevo(mapToResponse(guardada));
    }

    @Override
    public EntidadBeneficiariaResponse update(Long id, DatosRecibidosEntidadBeneficiaria datos) {
        EntidadBeneficiaria existente = getEntidadOrThrow(id);
        validarDatos(datos);
        // Se actualiza la entidad gestionada por JPA en lugar de reemplazarla por una copia
        existente.setRazonSocial(datos.razonSocial());
        existente.setDireccion(datos.direccion());
        existente.setTelefono(datos.telefono());
        existente.getRepresentantes().clear();
        if (datos.representantes() != null) {
            existente.getRepresentantes().addAll(datos.representantes());
        }
        existente.ubicarEn(datos.latitud(), datos.longitud());
        EntidadBeneficiaria guardada = repository.save(existente);
        observadoresRegistro.forEach(o -> o.entidadRegistrada(guardada));
        return mapToResponse(guardada);
    }

    @Override
    public void deleteById(Long id) {
        EntidadBeneficiaria entidad = getEntidadOrThrow(id);
        repository.delete(entidad);
    }

    private EntidadBeneficiaria getEntidadOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró entidad beneficiaria con id " + id));
    }

    private void validarDatos(DatosRecibidosEntidadBeneficiaria datos) {
        if (datos == null) throw new BusinessException("Los datos de la entidad beneficiaria son obligatorios");
        if (datos.razonSocial() == null || datos.razonSocial().isBlank())
            throw new BusinessException("La razón social es obligatoria");
        if (datos.direccion() == null || datos.direccion().isBlank())
            throw new BusinessException("La dirección es obligatoria");
        if ((datos.latitud() == null) != (datos.longitud() == null))
            throw new BusinessException("La ubicación debe incluir latitud y longitud");
        if (datos.latitud() != null && (datos.latitud() < -90 || datos.latitud() > 90
                || datos.longitud() < -180 || datos.longitud() > 180))
            throw new BusinessException("La ubicación no es válida");
    }

    private EntidadBeneficiariaResponse mapToResponse(EntidadBeneficiaria entidad) {
        return new EntidadBeneficiariaResponse(
                entidad.getId(),
                entidad.getRazonSocial(),
                entidad.getDireccion(),
                entidad.getTelefono(),
                entidad.getRepresentantes()
        );
    }
}
