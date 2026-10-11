package ar.edu.utn.frba.ddsi.logistica.models.entities.camion;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

@Entity("camiones")
@Getter @Setter
public class Camion {
    @Id
    @JsonIgnore
    private ObjectId id;

    private String patente;
    private double capacidadVolumen;
    private double altura;
    private double capacidadCarga;
    private EstadoCamion estado;

    private UbicacionCamion ubicacionActual;


    public Camion() {}

    public Camion(String patente, double capacidadVolumen, double altura, double capacidadCarga) {
        this.patente = patente;
        this.capacidadVolumen = capacidadVolumen;
        this.altura = altura;
        this.capacidadCarga = capacidadCarga;
        this.estado = EstadoCamion.DISPONIBLE;
    }
    @JsonProperty("id")
    public String getIdAsString() {
        return id != null ? id.toHexString() : null;
    }

    public boolean estaDisponible() {
        return estado == EstadoCamion.DISPONIBLE;
    }

    public void iniciarViaje() {
        this.estado = EstadoCamion.EN_RUTA;
    }

    public void finalizarViaje() {
        this.estado = EstadoCamion.DISPONIBLE;
    }

    public void actualizarUbicacion(UbicacionCamion nuevaUbicacion) {
        if (this.estado != EstadoCamion.EN_RUTA) {
            throw new IllegalStateException("El camión " + patente + " no está en ruta; se ignora el reporte de ubicación.");
        }
        this.ubicacionActual = nuevaUbicacion;
    }
    public void ponerFueraDeServicio() {
        if (estado == EstadoCamion.EN_RUTA) {
            throw new IllegalStateException("El camión " + patente + " está en ruta; no puede retirarse de servicio.");
        }
        this.estado = EstadoCamion.FUERA_DE_SERVICIO;
    }

    public void reactivar() {
        if (estado != EstadoCamion.FUERA_DE_SERVICIO) {
            throw new IllegalStateException("El camión " + patente + " no está fuera de servicio.");
        }
        this.estado = EstadoCamion.DISPONIBLE;
    }

}
