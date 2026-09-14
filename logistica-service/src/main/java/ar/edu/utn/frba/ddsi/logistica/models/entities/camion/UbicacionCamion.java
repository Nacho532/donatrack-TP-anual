package ar.edu.utn.frba.ddsi.logistica.models.entities.camion;

import dev.morphia.annotations.Entity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter @Setter
public class UbicacionCamion {
    private double latitud;
    private double longitud;
    private double velocidad;
    private LocalDateTime fechaHora;


    public UbicacionCamion() {}

    public UbicacionCamion(double latitud, double longitud, double velocidad) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.velocidad = velocidad;
        this.fechaHora = LocalDateTime.now();
    }
}
