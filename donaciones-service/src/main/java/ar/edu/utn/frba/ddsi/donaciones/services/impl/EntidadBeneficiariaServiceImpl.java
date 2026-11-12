package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosEntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.dto.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.EntidadEliminadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAlta;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroEntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {

    private final EntidadBeneficiariaRepository repository;
    private final DonacionRepository donacionRepository;
    private final List<ObservadorRegistroEntidadBeneficiaria> observadoresRegistro;
    private final ar.edu.utn.frba.ddsi.donaciones.repositories.NecesidadRepository necesidadRepository;

    /** Una necesidad sigue abierta mientras no se cubrió ni se cerró. */
    private static final java.util.Set<ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad> ABIERTAS =
            java.util.EnumSet.of(
                    ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad.ABIERTA,
                    ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad.PARCIALMENTE_SATISFECHA,
                    ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad.PENDIENTE);

    public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepository repository,
                                           DonacionRepository donacionRepository,
                                           List<ObservadorRegistroEntidadBeneficiaria> observadoresRegistro,
                                           ar.edu.utn.frba.ddsi.donaciones.repositories.NecesidadRepository necesidadRepository) {
        this.repository = repository;
        this.donacionRepository = donacionRepository;
        this.observadoresRegistro = observadoresRegistro;
        this.necesidadRepository = necesidadRepository;
    }

    @Override
    public List<ar.edu.utn.frba.ddsi.donaciones.dto.EntidadResumenResponse> resumen(String q) {
        String texto = q == null ? "" : q.strip();
        List<EntidadBeneficiaria> entidades = texto.isEmpty()
                ? repository.findAllByOrderByRazonSocialAsc()
                : repository.findByRazonSocialContainingIgnoreCaseOrderByRazonSocialAsc(texto);
        java.util.Map<Long, Long> abiertas = new java.util.HashMap<>();
        for (Object[] fila : necesidadRepository.contarPorEntidad(ABIERTAS)) {
            abiertas.put((Long) fila[0], (Long) fila[1]);
        }
        return entidades.stream()
                .map(e -> new ar.edu.utn.frba.ddsi.donaciones.dto.EntidadResumenResponse(
                        e.getId(), e.getRazonSocial(), e.getDireccion(), abiertas.getOrDefault(e.getId(), 0L)))
                .toList();
    }

    @Override
    public EntidadBeneficiariaResponse getById(Long id) {
        EntidadBeneficiaria entidad = getEntidadOrThrow(id);
        return mapToResponse(entidad);
    }

    @Override
    public EntidadBeneficiariaResponse getByUsuarioId(java.util.UUID usuarioId) {
        return repository.findByUsuarioId(usuarioId)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("La cuenta no tiene una entidad beneficiaria registrada."));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public EntidadBeneficiariaResponse actualizarPropia(java.util.UUID usuarioId,
                                                        ar.edu.utn.frba.ddsi.donaciones.dto.ActualizarPerfilEntidadRequest datos) {
        EntidadBeneficiaria entidad = repository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("La cuenta no tiene una entidad beneficiaria registrada."));
        if (datos == null) throw new BusinessException("Faltan los datos del perfil.");
        if (datos.razonSocial() == null || datos.razonSocial().isBlank())
            throw new BusinessException("La razón social es obligatoria.");
        if (datos.direccion() == null || datos.direccion().isBlank())
            throw new BusinessException("La dirección es obligatoria.");
        String razonSocial = datos.razonSocial().trim();
        repository.findByRazonSocial(razonSocial)
                .filter(otra -> !otra.getId().equals(entidad.getId()))
                .ifPresent(otra -> {
                    throw new BusinessException("Ya existe otra entidad beneficiaria con la razón social: " + razonSocial);
                });
        List<ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante> representantes = datos.representantes() == null ? List.of()
                : datos.representantes().stream()
                .filter(r -> r != null && r.getNombre() != null && !r.getNombre().isBlank())
                .map(r -> new ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante(
                        r.getNombre().trim(), r.getCorreoElectronico() == null ? null : r.getCorreoElectronico().trim().toLowerCase()))
                .toList();
        if (representantes.isEmpty() || representantes.stream().anyMatch(r -> r.getCorreoElectronico() == null || !r.getCorreoElectronico().contains("@"))) {
            throw new BusinessException("Indicá al menos un representante, cada uno con nombre y email.");
        }

        String direccion = datos.direccion().trim();
        if (!direccion.equalsIgnoreCase(entidad.getDireccion() == null ? "" : entidad.getDireccion().trim())) {
            entidad.ubicarEn(null, null); // la ubicación anterior ya no corresponde: la administración la vuelve a cargar
        }
        entidad.setRazonSocial(razonSocial);
        entidad.setDireccion(direccion);
        entidad.setTelefono(datos.telefono() == null || datos.telefono().isBlank() ? null : datos.telefono().trim());
        entidad.getRepresentantes().clear();
        entidad.getRepresentantes().addAll(representantes);
        EntidadBeneficiaria guardada = repository.save(entidad);
        observadoresRegistro.forEach(o -> o.entidadRegistrada(guardada)); // notificaciones recibe los representantes nuevos
        return mapToResponse(guardada);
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
        // Misma regla que el alta: la razón social no se repite (puede conservar la suya)
        repository.findByRazonSocial(datos.razonSocial())
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> {
                    throw new BusinessException("Ya existe otra entidad beneficiaria con la razón social: " + datos.razonSocial());
                });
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
    public EntidadEliminadaResponse deleteById(Long id) {
        EntidadBeneficiaria entidad = getEntidadOrThrow(id);
        // Sus necesidades se borran con ella; si alguna ya recibió una donación asignada, se conserva el historial
        if (donacionRepository.existsByNecesidadConfirmada_Entidad_Id(id)) {
            throw new IllegalStateException("La entidad \"" + entidad.getRazonSocial()
                    + "\" tiene donaciones asignadas y no puede darse de baja: se conserva su historial.");
        }
        repository.delete(entidad);
        return new EntidadEliminadaResponse(entidad.getId(), entidad.getUsuarioId());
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
                entidad.getRepresentantes(),
                entidad.getLatitud(),
                entidad.getLongitud(),
                entidad.getUsuarioId() != null
        );
    }
}
