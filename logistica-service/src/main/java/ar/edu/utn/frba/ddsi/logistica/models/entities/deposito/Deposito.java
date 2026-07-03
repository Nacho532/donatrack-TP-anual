package ar.edu.utn.frba.ddsi.logistica.models.entities.deposito;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Deposito {
    private Long id;
    private String direccion;
    private double latitud;
    private double longitud;

    public Deposito(Long id, String direccion, double latitud, double longitud) {
        this.id = id;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
    }
}
