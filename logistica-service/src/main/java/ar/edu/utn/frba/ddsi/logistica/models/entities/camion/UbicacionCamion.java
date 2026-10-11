package ar.edu.utn.frba.ddsi.logistica.models.entities.camion;

import ar.edu.utn.frba.ddsi.logistica.exception.UbicacionInvalidaException;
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


    public UbicacionCamion() {
    }

    private static final double VELOCIDAD_MAXIMA_KMH = 200;

    public UbicacionCamion(double latitud, double longitud, double velocidad) {
        validar(latitud, longitud, velocidad);
        this.latitud = latitud;
        this.longitud = longitud;
        this.velocidad = velocidad;
        this.fechaHora = LocalDateTime.now();
    }

    private static void validar(double latitud, double longitud, double velocidad) {
        if (Double.isNaN(latitud) || latitud < -90 || latitud > 90) {
            throw new UbicacionInvalidaException("La latitud debe estar entre -90 y 90.");
        }
        if (Double.isNaN(longitud) || longitud < -180 || longitud > 180) {
            throw new UbicacionInvalidaException("La longitud debe estar entre -180 y 180.");
        }
        if (Double.isNaN(velocidad) || velocidad < 0 || velocidad > VELOCIDAD_MAXIMA_KMH) {
            throw new UbicacionInvalidaException("La velocidad debe estar entre 0 y " + (int) VELOCIDAD_MAXIMA_KMH + " km/h.");
        }
    }
}