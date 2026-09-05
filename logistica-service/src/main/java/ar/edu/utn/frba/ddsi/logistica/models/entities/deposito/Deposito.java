package ar.edu.utn.frba.ddsi.logistica.models.entities.deposito;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;

@Entity("depositos")
@Getter @Setter
public class Deposito {
    @Id
    private ObjectId id;
    private String direccion;
    private double latitud;
    private double longitud;

    public Deposito() {}

    public Deposito(ObjectId id, String direccion, double latitud, double longitud) {
        this.id = id;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
    }
}
