package ar.edu.utn.frba.ddsi.logistica.models.entities.camion;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.Getter;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;

@Entity("ubicaciones_camion")
@Getter
public class RegistroUbicacion {

    @Id
    private ObjectId id;

    private ObjectId camionId;
    private double latitud;
    private double longitud;
    private double velocidad;
    private LocalDateTime fechaHora;

    public RegistroUbicacion() {
    }

    public RegistroUbicacion(ObjectId camionId, UbicacionCamion ubicacion) {
        this.camionId = camionId;
        this.latitud = ubicacion.getLatitud();
        this.longitud = ubicacion.getLongitud();
        this.velocidad = ubicacion.getVelocidad();
        this.fechaHora = ubicacion.getFechaHora();
    }
}