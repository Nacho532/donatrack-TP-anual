package ar.edu.utn.frba.ddsi.logistica.models.entities.camion;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Camion {
    private Long id;
    private String patente;
    private double capacidadVolumen;
    private double altura;
    private double capacidadCarga;

    @Setter(AccessLevel.NONE)
    private EstadoCamion estado;
    private UbicacionCamion ubicacionActual;
    private List<UbicacionCamion> historialUbicaciones;

    public Camion(String patente, double capacidadVolumen, double altura, double capacidadCarga) {
        this.patente = patente;
        this.capacidadVolumen = capacidadVolumen;
        this.altura = altura;
        this.capacidadCarga = capacidadCarga;
        this.estado = EstadoCamion.DISPONIBLE;
        this.historialUbicaciones = new ArrayList<>();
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
        this.ubicacionActual = nuevaUbicacion;
        this.historialUbicaciones.add(nuevaUbicacion);
    }
}
