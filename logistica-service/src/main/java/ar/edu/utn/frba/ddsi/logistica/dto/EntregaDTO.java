package ar.edu.utn.frba.ddsi.logistica.dto;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;

import java.time.LocalDateTime;
import java.util.List;

public record EntregaDTO(
        String id,
        DonacionDTO donacion,
        Long entidadBeneficiariaId,
        String direccionDestino,
        int orden,
        String patenteCamion,
        String estado,
        LocalDateTime fechaEntrega,
        List<FotoDTO> fotosRecepcion,
        String justificacionFallo
) {
    public record DonacionDTO(Long donacionId, Long entidadBeneficiariaId,
                              String direccionDestino, String subcategoria, double cantidad) {}

    public record FotoDTO(String rutaArchivo, String nombre) {}

    public EntregaDTO(Entrega e) {
        this(
                e.getIdAsString(),
                e.getDonacion() == null ? null : new DonacionDTO(
                        e.getDonacion().getDonacionId(),
                        e.getDonacion().getEntidadBeneficiariaId(),
                        e.getDonacion().getDireccionDestino(),
                        e.getDonacion().getSubcategoria(),
                        e.getDonacion().getCantidad()),
                e.getEntidadBeneficiariaId(),
                e.getDireccionDestino(),
                e.getOrden(),
                e.getPatenteCamion(),
                e.getEstado() == null ? null : e.getEstado().name(),
                e.getFechaEntrega(),
                e.getFotosRecepcion() == null ? List.of()
                        : e.getFotosRecepcion().stream()
                        .map(f -> new FotoDTO(f.getRutaArchivo(), f.getNombre())).toList(),
                e.getJustificacionFallo()
        );
    }
}