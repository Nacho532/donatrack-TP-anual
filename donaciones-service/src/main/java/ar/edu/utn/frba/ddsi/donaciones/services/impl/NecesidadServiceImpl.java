package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.dto.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NecesidadServiceImpl implements NecesidadService {

    private final NecesidadRepository necesidadRepository;
    private final EntidadBeneficiariaRepository entidadRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final DonacionRepository donacionRepository;

    public NecesidadServiceImpl(NecesidadRepository necesidadRepository,
                                EntidadBeneficiariaRepository entidadRepository,
                                SubcategoriaRepository subcategoriaRepository,
                                DonacionRepository donacionRepository) {
        this.necesidadRepository = necesidadRepository;
        this.entidadRepository = entidadRepository;
        this.subcategoriaRepository = subcategoriaRepository;
        this.donacionRepository = donacionRepository;
    }

    @Override
    public void verificarAcceso(Long entidadId, String usuarioId, String rol) {
        if (!"ENTIDAD".equals(rol)) {
            return; // la regla del TokenInterceptor ya exige ENTIDAD o ADMIN
        }
        EntidadBeneficiaria entidad = validarExisteEntidad(entidadId);
        if (entidad.getUsuarioId() == null || usuarioId == null || !entidad.getUsuarioId().toString().equals(usuarioId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo podés cambiar las necesidades de tu entidad.");
        }
    }

    @Override
    public NecesidadResponse getById(Long entidadId, Long necesidadId) {
        Necesidad necesidad = getNecesidadYValidarPertenencia(entidadId, necesidadId);
        return mapToResponse(necesidad);
    }

    @Override
    public List<NecesidadResponse> getByEntidadId(Long entidadId) {
        validarExisteEntidad(entidadId);
        return necesidadRepository.findByEntidadId(entidadId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public NecesidadResponse create(Long entidadId, DatosRecibidosNecesidad datos) {
        EntidadBeneficiaria entidad = validarExisteEntidad(entidadId);
        validarDatos(datos);
        Subcategoria subcategoria = subcategoriaRepository.findById(datos.subcategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró subcategoría con id " + datos.subcategoriaId()));

        Cantidad cantidadRequerida = new Cantidad(BigDecimal.valueOf(datos.cantidad()), datos.unidad());
        Cantidad cantidadRecibida = new Cantidad(BigDecimal.ZERO, datos.unidad());

        Necesidad nueva = new Necesidad(
                null,
                entidad,
                subcategoria,
                datos.descripcion(),
                cantidadRequerida,
                new Cantidad(BigDecimal.ZERO, datos.unidad()),
                datos.tipo(),
                LocalDateTime.now(),
                datos.fechaVencimiento(),
                EstadoNecesidad.ABIERTA
        );

        aplicarPeriodo(nueva, datos, true);
        Necesidad guardada = necesidadRepository.save(nueva);
        return mapToResponse(guardada);
    }

    @Override
    public NecesidadResponse update(Long entidadId, Long necesidadId, DatosRecibidosNecesidad datos) {
        Necesidad existente = getNecesidadYValidarPertenencia(entidadId, necesidadId);
        validarDatos(datos);
        Subcategoria subcategoria = subcategoriaRepository.findById(datos.subcategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró subcategoría con id " + datos.subcategoriaId()));

        existente.setSubcategoria(subcategoria);
        existente.setDescripcion(datos.descripcion());
        existente.setCantidadRequerida(new Cantidad(BigDecimal.valueOf(datos.cantidad()), datos.unidad()));
        boolean periodoNuevo = existente.getTipo() != TipoNecesidad.RECURRENTE
                || existente.getPeriodicidad() != datos.periodicidad()
                || existente.getFechaVencimiento() == null;
        existente.setTipo(datos.tipo());
        // En una recurrente la fecha es el fin del período en curso (la calcula aplicarPeriodo), no la del formulario
        if (datos.tipo() != TipoNecesidad.RECURRENTE) {
            existente.setFechaVencimiento(datos.fechaVencimiento());
        }
        aplicarPeriodo(existente, datos, periodoNuevo);

        Necesidad guardada = necesidadRepository.save(existente);
        return mapToResponse(guardada);
    }

    @Override
    public void deleteById(Long entidadId, Long necesidadId) {
        Necesidad necesidad = getNecesidadYValidarPertenencia(entidadId, necesidadId);
        // Una necesidad con donaciones asignadas queda en su historial: no se puede borrar
        if (donacionRepository.existsByNecesidadConfirmada_Id(necesidadId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La necesidad ya tiene donaciones asignadas y no se puede eliminar.");
        }
        necesidadRepository.delete(necesidad);
    }

    private Necesidad getNecesidadYValidarPertenencia(Long entidadId, Long necesidadId) {
        validarExisteEntidad(entidadId);
        Necesidad necesidad = necesidadRepository.findById(necesidadId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró necesidad con id " + necesidadId));

        if (!necesidad.getEntidad().getId().equals(entidadId)) {
            throw new BusinessException("La necesidad con id " + necesidadId + " no pertenece a la entidad beneficiaria con id " + entidadId);
        }
        return necesidad;
    }

    private EntidadBeneficiaria validarExisteEntidad(Long entidadId) {
        return entidadRepository.findById(entidadId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró entidad beneficiaria con id " + entidadId));
    }

    private void validarDatos(DatosRecibidosNecesidad datos) {
        if (datos == null) throw new BusinessException("Los datos de la necesidad son obligatorios");
        if (datos.subcategoriaId() == null) throw new BusinessException("La subcategoría es obligatoria");
        if (datos.descripcion() == null || datos.descripcion().isBlank())
            throw new BusinessException("La descripción es obligatoria");
        if (datos.cantidad() <= 0) throw new BusinessException("La cantidad debe ser mayor a cero");
        if (datos.unidad() == null) throw new BusinessException("La unidad de medida es obligatoria");
        if (datos.tipo() == null) throw new BusinessException("El tipo de necesidad es obligatorio");
        if (datos.tipo() == TipoNecesidad.RECURRENTE && datos.periodicidad() == null)
            throw new BusinessException("Indicá si la necesidad recurrente es semanal o mensual");
    }

    private NecesidadResponse mapToResponse(Necesidad necesidad) {
        return new NecesidadResponse(
                necesidad.getId(),
                necesidad.getEntidad().getId(),
                necesidad.getEntidad().getRazonSocial(),
                necesidad.getSubcategoria().getId(),
                necesidad.getSubcategoria().getNombre(),
                necesidad.getDescripcion(),
                necesidad.getCantidadRequerida().getValor().doubleValue(),
                necesidad.getCantidadRecibida().getValor().doubleValue(),
                necesidad.getCantidadRequerida().getUnidad(),
                necesidad.getTipo(),
                necesidad.getFechaCreacion(),
                necesidad.getFechaVencimiento(),
                necesidad.getEstado(),
                necesidad.getPeriodicidad()
        );
    }

    /**
     * Recurrente: guarda la periodicidad y, si empieza un período (alta, cambio de tipo o de periodicidad), su fin
     * queda como fecha de vencimiento; al llegar, la tarea de renovación reinicia el cupo. Si sigue igual, conserva el
     * período en curso. Extraordinaria: sin periodicidad, con la fecha límite que indicó la entidad.
     */
    private void aplicarPeriodo(Necesidad necesidad, DatosRecibidosNecesidad datos, boolean empiezaPeriodo) {
        if (datos.tipo() != TipoNecesidad.RECURRENTE) {
            necesidad.setPeriodicidad(null);
            return;
        }
        LocalDateTime finActual = necesidad.getFechaVencimiento();
        necesidad.setPeriodicidad(datos.periodicidad());
        necesidad.setFechaVencimiento(empiezaPeriodo || finActual == null
                ? datos.periodicidad().finDelPeriodo(LocalDateTime.now())
                : finActual);
    }
}