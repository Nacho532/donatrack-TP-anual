package ar.edu.utn.frba.ddsi.logistica.models.entities.camion;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class UbicacionCamion {
    private double latitud;
    private double longitud;
    private double velocidad;
    private LocalDateTime fechaHora;

    public UbicacionCamion(double latitud, double longitud, double velocidad) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.velocidad = velocidad;
        this.fechaHora = LocalDateTime.now();
    }
}
