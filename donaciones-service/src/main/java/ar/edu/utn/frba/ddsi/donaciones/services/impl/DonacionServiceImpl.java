package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.*;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.cargarDonacion.CargaDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.observers.ObservadorRegistroDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionSpecs;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.SegmentadorDonacionesService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Service
public class DonacionServiceImpl implements DonacionService {

    // Largos máximos de la referencia a una foto (el id lo asigna el SSR: UUID + extensión)
    private static final int MAX_ARCHIVO_ID = 100;
    private static final int MAX_NOMBRE_FOTO = 255;

    private final DonanteRepository donanteRepository;
    private final DonacionRepository donacionRepository;
    private final SegmentadorDonacionesService segmentadorService;
    private final List<ObservadorRegistroDonacion> observadoresRegistro;
    private final List<ObservadorDonaciones> observadoresDonaciones;

    // Inyección por constructor
    public DonacionServiceImpl(
            DonanteRepository donanteRepository,
            SegmentadorDonacionesService segmentadorService,
            DonacionRepository donacionRepository,
            List<ObservadorRegistroDonacion> observadoresRegistro,
            List<ObservadorDonaciones> observadoresDonaciones
    ) {
        this.donanteRepository = donanteRepository;
        this.segmentadorService = segmentadorService;
        this.donacionRepository = donacionRepository;
        this.observadoresRegistro = observadoresRegistro;
        this.observadoresDonaciones = observadoresDonaciones;
    }

    private PersonaDonante getDonanteOrThrow( Long donanteId ){
        return  donanteRepository.findById(donanteId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró donante con id " + donanteId));
    }

    @Override
    public DonacionResumidaDTO actualizarParcial(Long id, PatchDonacionDTO patchData) {
        DonacionIndependiente d = donacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La donación independiente con ID " + id + " no existe."));

        // 1. VALIDACIÓN Y TRANSICIÓN DE ESTADO (Auditoría)
        if (patchData.estado() != null) {
            // El usuario responsable siempre es obligatorio para cualquier transición de estado
            if (patchData.usuarioResponsable() == null || patchData.usuarioResponsable().isBlank()) {
                throw new BusinessException("Debe proporcionar el 'usuarioResponsable' para registrar la auditoría del cambio de estado.");
            }

            // REGLA: Si el nuevo estado es CANCELADA, el motivo es estrictamente obligatorio
            if (patchData.estado() == EstadoDonacion.CANCELADA && (patchData.motivo() == null || patchData.motivo().isBlank())) {
                throw new BusinessException("Para cancelar una donación es estrictamente obligatorio proporcionar un 'motivo' de cancelación.");
            }

            // Ejecutamos la lógica encapsulada en tu entidad (esto actualiza el estado y añade al historial)
            d.cambiarEstado(patchData.estado(), patchData.motivo(), patchData.usuarioResponsable());
            notificarSegunEstado(d, patchData);
        }

        // 2. ACTUALIZACIÓN DE OTROS CAMPOS MUTABLES (si vienen en el JSON)
        if (patchData.cantidadTotal() != null && patchData.cantidadTotal() > 0.0) {
            d.setCantidadTotal(patchData.cantidadTotal());
        }
        if (patchData.unidad() != null) {
            d.setUnidad(patchData.unidad());
        }
        if (patchData.fechaVencimiento() != null) {
            d.setFechaVencimiento(patchData.fechaVencimiento());
        }
        if (patchData.esNuevo() != null) {
            d.setEsNuevo(patchData.esNuevo());
        }

        DonacionIndependiente guardada = donacionRepository.save(d);
        return this.mapToResumidaDTO(guardada);
    }


    @Override
    @Transactional // lo llaman los listeners de RabbitMQ, sin sesión abierta: el historial es lazy
    public void marcarListaParaEntregar(Long donacionId) {
        DonacionIndependiente d = donacionRepository.findParaActualizar(donacionId)
                .orElseThrow(() -> new ResourceNotFoundException("La donación independiente con ID " + donacionId + " no existe."));
        if (d.getEstado() != EstadoDonacion.ASIGNADA) {
            return; // evento repetido, o ya avanzó porque el inicio de ruta llegó antes (ver registrarListaSiFalta)
        }
        d.cambiarEstado(EstadoDonacion.LISTA_PARA_ENTREGAR, "Incluida en ruta de entrega", "Servicio de Logística");
        donacionRepository.save(d);
    }

    @Override
    @Transactional // lo llaman los listeners de RabbitMQ, sin sesión abierta: el historial es lazy
    public void marcarEnTraslado(Long donacionId, String linkSeguimiento) {
        DonacionIndependiente d = donacionRepository.findParaActualizar(donacionId)
                .orElseThrow(() -> new ResourceNotFoundException("La donación independiente con ID " + donacionId + " no existe."));
        registrarListaSiFalta(d);
        if (d.getEstado() != EstadoDonacion.LISTA_PARA_ENTREGAR) {
            return; // evento repetido, o la entrega ya se registró (ver registrarTrasladoSiFalta)
        }
        d.cambiarEstado(EstadoDonacion.EN_TRASLADO, "El camión inició el recorrido"
                + (linkSeguimiento == null || linkSeguimiento.isBlank() ? "" : ". Seguimiento: " + linkSeguimiento), "Servicio de Logística");
        donacionRepository.save(d);
    }

    /**
     * Los eventos de inicio de ruta y de entrega viajan por colas distintas: si el de la entrega llega primero, la
     * donación todavía está LISTA_PARA_ENTREGAR. Que se entregó (o se intentó) prueba que salió en el camión, así que
     * se registra el traslado antes, sin saltear ningún estado de la máquina.
     */
    private void registrarTrasladoSiFalta(DonacionIndependiente d) {
        registrarListaSiFalta(d);
        if (d.getEstado() == EstadoDonacion.LISTA_PARA_ENTREGAR) {
            d.cambiarEstado(EstadoDonacion.EN_TRASLADO, "El camión inició el recorrido", "Servicio de Logística");
        }
    }

    /**
     * Lo mismo un paso antes: si el evento de ruta planificada todavía no se procesó (por ejemplo, donaciones estuvo
     * caído y los eventos se atienden en otro orden), que la ruta ya arrancó prueba que la donación estaba en una
     * ruta. Se registra LISTA_PARA_ENTREGAR primero, sin saltear estados.
     */
    private void registrarListaSiFalta(DonacionIndependiente d) {
        if (d.getEstado() == EstadoDonacion.ASIGNADA) {
            d.cambiarEstado(EstadoDonacion.LISTA_PARA_ENTREGAR, "Incluida en ruta de entrega", "Servicio de Logística");
        }
    }

    @Override
    @Transactional // lo llaman los listeners de RabbitMQ, sin sesión abierta: el historial es lazy
    public void marcarEntregada(Long donacionId, String patenteCamion, LocalDateTime fechaEntrega) {
        DonacionIndependiente d = donacionRepository.findParaActualizar(donacionId)
                .orElseThrow(() -> new ResourceNotFoundException("La donación independiente con ID " + donacionId + " no existe."));
        if (d.getEstado() == EstadoDonacion.ENTREGADA) {
            return; // evento repetido
        }
        registrarTrasladoSiFalta(d);
        String motivo = "Recepción confirmada. Vehículo: " + patenteCamion + " | Fecha: " + fechaEntrega;
        d.cambiarEstado(EstadoDonacion.ENTREGADA, motivo, "Servicio de Logística");

        // Lo entregado cubre la necesidad a la que se asignó (grado de cobertura). La necesidad está en esta misma
        // transacción, así que el cambio se guarda al confirmarla.
        Necesidad necesidad = d.getNecesidadConfirmada();
        if (necesidad != null && d.getCantidadTotal() > 0) {
            necesidad.Satisfacer(new Cantidad(BigDecimal.valueOf(d.getCantidadTotal()),
                    necesidad.getCantidadRequerida().getUnidad()));
        }

        donacionRepository.save(d);
    }

    @Override
    @Transactional // lo llaman los listeners de RabbitMQ, sin sesión abierta: el historial es lazy
    public void marcarEntregaFallida(Long donacionId, String motivo) {
        DonacionIndependiente d = donacionRepository.findParaActualizar(donacionId)
                .orElseThrow(() -> new ResourceNotFoundException("La donación independiente con ID " + donacionId + " no existe."));
        if (d.getEstado() == EstadoDonacion.ENTREGA_FALLIDA) {
            return; // evento repetido
        }
        registrarTrasladoSiFalta(d);
        d.cambiarEstado(EstadoDonacion.ENTREGA_FALLIDA, motivo, "Servicio de Logística");

        donacionRepository.save(d);
    }

    @Override
    public List<DonacionResumidaDTO> obtenerPorEstados(List<EstadoDonacion> estados) {
        return donacionRepository.findByEstadoIn(estados).stream()
                .map(this::mapToResumidaDTO)
                .toList();
    }

    @Override
    public DonacionResumidaDTO darDeBaja(Long id, String motivo, String usuarioResponsable) {
        DonacionIndependiente d = donacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La donación independiente con ID " + id + " no existe."));

        if (d.getEstado() != EstadoDonacion.EN_DEPOSITO) {
            throw new BusinessException("Solo se pueden dar de baja donaciones en depósito sin asignar. Estado actual: " + d.getEstado() + ".");
        }

        boolean vencida = d.getFechaVencimiento() != null && d.getFechaVencimiento().isBefore(LocalDate.now());
        EstadoDonacion nuevoEstado = vencida ? EstadoDonacion.VENCIDA : EstadoDonacion.CANCELADA;
        String motivoFinal = vencida ? "Fecha de vencimiento superada" : motivo;

        return actualizarParcial(id, new PatchDonacionDTO(
                null, null, null, null,
                nuevoEstado, motivoFinal, usuarioResponsable,
                null, null, null));
    }

    @Override
    public List<DonacionResumidaDTO> buscar(Long donanteId, Long entidadId, List<EstadoDonacion> estados,
                                            Long categoriaId, List<Long> subcategoriaIds) {
        return donacionRepository
                .findAll(DonacionSpecs.conFiltros(donanteId, entidadId, estados, categoriaId, subcategoriaIds),
                        Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .map(this::mapToResumidaDTO)
                .toList();
    }

    @Override
    public List<DonacionResumidaDTO> obtenerTodas() {
        List<DonacionIndependiente> donaciones = donacionRepository.findAll();

        // Mapeamos la lista usando la expresión Lambda clásica
        return donaciones.stream()
                .map(this::mapToResumidaDTO) //funcion lambda
                .toList();
    }

    @Override
    public DonacionResumidaDTO obtenerPorId(Long id) {
        // Si no existe la donación, lanzamos tu excepción para que el Handler devuelva un 404
        DonacionIndependiente d = donacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La donación independiente con ID " + id + " no existe."));

        return mapToResumidaDTO(d);
    }

    @Override
    @Transactional // toda la carga (carga_donacion + sus donaciones) se persiste o no se persiste nada
    public DonacionesResponse registrarDonacion(DatosRecibidosDonaciones request) {
        // 0. Datos obligatorios de la carga (400 con un mensaje claro, en lugar de un 500)
        validarCarga(request);

        // 1. Verificar si existe el donante (si no existe, lanza 404 de forma automática)
        PersonaDonante personaDonante = getDonanteOrThrow(request.donanteId());
        personaDonante.setUltimaActividad(LocalDateTime.now());
        donanteRepository.save(personaDonante);

        List<DonacionIndependiente> donacionesSegmentadas = segmentadorService.segmentar(request.bienes(), personaDonante);

        // 2. La carga física que trajo el donante agrupa a todas las donaciones segmentadas
        CargaDonacion carga = new CargaDonacion();
        carga.setDonante(personaDonante);

        for (DonacionIndependiente donacionIndependiente : donacionesSegmentadas) {
            donacionIndependiente.setCarga(carga);
            carga.getDonacionesSegmentadas().add(donacionIndependiente);
            donacionRepository.save(donacionIndependiente); // la carga se persiste en cascada con la primera donación
            // Avisar a los observadores (incentivos recibe la donación por RabbitMQ, después del commit)
            observadoresRegistro.forEach(o -> o.donacionRegistrada(personaDonante, donacionIndependiente));
        }

        // 4. El director construye y retorna la respuesta final
        return construirRespuesta(donacionesSegmentadas);
    }

    /**
     * Valida lo que no depende de la base: donante, al menos un bien y, por cada bien, descripción, subcategoría,
     * cantidad mayor a 0 y unidad. El vencimiento y el nuevo/usado dependen de la categoría y los valida el segmentador.
     * Los bienes se numeran desde 1 en el mensaje, como los ve quien completa el formulario.
     */
    private static void validarCarga(DatosRecibidosDonaciones request) {
        if (request == null || request.donanteId() == null) {
            throw new BusinessException("Indicá el donante que entrega la donación.");
        }
        if (request.bienes() == null || request.bienes().isEmpty()) {
            throw new BusinessException("La donación tiene que tener al menos un bien.");
        }
        for (int i = 0; i < request.bienes().size(); i++) {
            BienInputDTO bien = request.bienes().get(i);
            String fila = "Bien " + (i + 1) + ": ";
            if (bien == null) {
                throw new BusinessException(fila + "no tiene datos.");
            }
            if (bien.descripcion() == null || bien.descripcion().isBlank()) {
                throw new BusinessException(fila + "falta la descripción.");
            }
            if (bien.subcategoriaId() == null) {
                throw new BusinessException(fila + "elegí la subcategoría.");
            }
            if (bien.cantidad() <= 0) {
                throw new BusinessException(fila + "la cantidad tiene que ser mayor a 0.");
            }
            if (bien.unidad() == null) {
                throw new BusinessException(fila + "elegí la unidad.");
            }
            if (bien.foto() != null) {
                String archivoId = bien.foto().archivoId();
                if (archivoId == null || archivoId.isBlank() || archivoId.length() > MAX_ARCHIVO_ID) {
                    throw new BusinessException(fila + "la referencia de la foto no es válida.");
                }
                if (bien.foto().nombre() != null && bien.foto().nombre().length() > MAX_NOMBRE_FOTO) {
                    throw new BusinessException(fila + "el nombre de la foto es demasiado largo.");
                }
            }
        }
    }

    @Override
    public DonacionResumidaDTO actualizar(Long id, DonacionIndependiente actualizacion) {
        // Buscamos la donación (lanza 404 si no existe)
        DonacionIndependiente d = donacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La donación independiente con ID " + id + " no existe."));

        // Actualizamos los atributos mutables principales
        d.setCantidadTotal(actualizacion.getCantidadTotal());
        d.setUnidad(actualizacion.getUnidad());
        d.setFechaVencimiento(actualizacion.getFechaVencimiento());
        d.setEsNuevo(actualizacion.getEsNuevo());

        // Guardamos los cambios
        DonacionIndependiente guardada = donacionRepository.save(d);

        // Mapeamos a DTO con nuestra lambda clásica
        return this.mapToResumidaDTO(guardada);
    }

    private void notificarSegunEstado(DonacionIndependiente d, PatchDonacionDTO patchData) {
        switch (patchData.estado()) {
            case EN_TRASLADO -> observadoresDonaciones.forEach(o -> o.rutaIniciada(d, patchData.linkSeguimiento()));
            case ENTREGADA -> observadoresDonaciones.forEach(o -> o.entregaExitosa(d, patchData.camionPatente(), patchData.fechaHoraEvento()));
            case ENTREGA_FALLIDA -> observadoresDonaciones.forEach(o -> o.entregaFallida(d, patchData.motivo()));
            default -> { }
        }
    }

    private DonacionResumidaDTO mapToResumidaDTO(DonacionIndependiente d) {
        return new DonacionResumidaDTO(
                d.getId(),
                d.getCantidadTotal(),
                d.getUnidad(),
                d.getSubcategoria().getNombre(),
                d.getFechaVencimiento(),
                d.getEsNuevo(),
                d.getEstado(),
                // Mapeo de la lista de bienes físicos asociados
                d.getBienesAsociados().stream()
                        .map(b -> new BienResumidoDTO(b.getDescripcion(), b.getCantidad(), b.getUnidad()))
                        .toList(),
                // Mapeo del historial de transiciones de estado
                d.getHistorial().stream()
                        .map(h -> new HistorialDonacionResumidoDTO(
                                h.getFecha(),
                                h.getEstadoAnterior(),
                                h.getEstadoNuevo(),
                                h.getMotivo(),
                                h.getUsuarioResponsable()
                        ))
                        .toList(),
                d.getFotos().stream()
                        .map(f -> new FotoDTO(f.getArchivoId(), f.getNombre()))
                        .toList(),
                d.getDonante() == null ? null : d.getDonante().getId(),
                d.getNecesidadConfirmada() == null || d.getNecesidadConfirmada().getEntidad() == null
                        ? null : d.getNecesidadConfirmada().getEntidad().getId(),
                d.getNecesidadConfirmada() == null || d.getNecesidadConfirmada().getEntidad() == null
                        ? null : d.getNecesidadConfirmada().getEntidad().getRazonSocial(),
                // Las donaciones anteriores al campo toman la fecha del primer cambio de estado
                d.getFechaRegistro() != null ? d.getFechaRegistro() : d.getHistorial().stream()
                        .map(h -> h.getFecha()).filter(java.util.Objects::nonNull)
                        .min(java.util.Comparator.naturalOrder()).orElse(null)
        );
    }

    private DonacionesResponse construirRespuesta(List<DonacionIndependiente> donaciones) {
        List<DonacionResumidaDTO> detalles = donaciones.stream()
                .map(this::mapToResumidaDTO) //funcion lambda
                .toList();

        String mensaje = String.format("Se registraron exitosamente %d donaciones de forma independiente.", donaciones.size());
        return new DonacionesResponse(mensaje, detalles);
    }

}
