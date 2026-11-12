package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.deposito.Deposito;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity("rutas")
@Getter @Setter
public class Ruta {

    @Id
    @JsonIgnore
    private ObjectId id;

    @Reference
    private Camion camion;

    private LocalDate fecha;

    @Reference
    private Deposito depositoOrigen;

    @Setter(AccessLevel.NONE)
    private EstadoRuta estado;

    @Reference
    private List<Entrega> entregas;

    /** Cuenta CHOFER de authentication-service (sub del token) y su nombre, copiado para mostrarlo (F11). */
    @Setter(AccessLevel.NONE)
    private String choferId;
    @Setter(AccessLevel.NONE)
    private String choferNombre;

    public Ruta() {
    }

    public Ruta(Camion camion, Deposito depositoOrigen, LocalDate fecha) {
        this.camion = camion;
        this.depositoOrigen = depositoOrigen;
        this.fecha = fecha;
        this.estado = EstadoRuta.PLANIFICADA;
        this.entregas = new ArrayList<>();
    }

    public void agregarEntrega(Entrega entrega) {
        this.entregas.add(entrega);
    }

    public void iniciar(String chofer) {
        if (this.estado != EstadoRuta.PLANIFICADA) {
            throw new IllegalStateException("La ruta " + id + " no puede iniciarse porque su estado es " + estado);
        }
        this.estado = EstadoRuta.INICIADA;
        this.camion.iniciarViaje();
        entregas.forEach(e -> e.marcarEnTraslado(chofer));
    }

    /** El chofer se asigna (o se cambia, o se quita con null) mientras la ruta no empezó. */
    public void asignarChofer(String choferId, String choferNombre) {
        if (this.estado != EstadoRuta.PLANIFICADA) {
            throw new IllegalStateException("El chofer solo se puede cambiar antes de que la ruta empiece.");
        }
        boolean sinChofer = choferId == null || choferId.isBlank();
        this.choferId = sinChofer ? null : choferId;
        this.choferNombre = sinChofer ? null : choferNombre;
    }

    public boolean esDelChofer(String usuarioId) {
        return choferId != null && choferId.equals(usuarioId);
    }

    public void finalizar() {
        if (this.estado != EstadoRuta.INICIADA) {
            throw new IllegalStateException("La ruta " + id + " no puede finalizarse porque su estado es " + estado);
        }
        this.estado = EstadoRuta.FINALIZADA;
        this.camion.finalizarViaje();
    }

    public double calcularAvance() {
        if (entregas.isEmpty()) {
            return 0.0;
        }
        long visitadas  = entregas.stream()
                .filter(e -> e.getEstado() != EstadoEntrega.EN_TRASLADO && e.getEstado() != EstadoEntrega.PENDIENTE)
                .count();
        return (double) visitadas  / entregas.size();
    }
    @JsonProperty("id")
    public String getIdAsString() {
        return id != null ? id.toHexString() : null;
    }
}
