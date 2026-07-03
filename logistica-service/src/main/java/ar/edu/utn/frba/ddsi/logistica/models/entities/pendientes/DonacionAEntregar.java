package ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonacionAEntregar {
    private Long donacionId;
    private Long entidadBeneficiariaId;
    private String direccionDestino;
    private String subcategoria;
    private double cantidad;
    private Double latitud;
    private Double longitud;

    public DonacionAEntregar(Long donacionId, Long entidadBeneficiariaId, String direccionDestino, String subcategoria, double cantidad) {
        this.donacionId = donacionId;
        this.entidadBeneficiariaId = entidadBeneficiariaId;
        this.direccionDestino = direccionDestino;
        this.subcategoria = subcategoria;
        this.cantidad = cantidad;
    }
}
