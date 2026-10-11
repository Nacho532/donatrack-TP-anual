package ar.edu.utn.frba.ddsi.logistica.dto.planificador;

import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;

public record DonacionAEntregarDTO(
        Long donacionId,
        Long entidadBeneficiariaId,
        String direccionDestino,
        String subcategoria,
        double cantidad
) {
    public DonacionAEntregarDTO(DonacionAEntregar d) {
        this(d.getDonacionId(), d.getEntidadBeneficiariaId(), d.getDireccionDestino(),
                d.getSubcategoria(), d.getCantidad());
    }
}
