package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

import ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes.DonacionAEntregar;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity("entregas")
@Getter @Setter
public class Entrega {
    @Id
    @JsonIgnore
    private ObjectId id;


    private DonacionAEntregar donacion;
    private Long entidadBeneficiariaId;
    private Long donanteId;
    private String direccionDestino;
    private int orden;
    private String patenteCamion;

    @Setter(AccessLevel.NONE)
    private EstadoEntrega estado;
    private LocalDateTime fechaEntrega;
    private List<Foto> fotosRecepcion;
    private String justificacionFallo;
    private List<HistorialEntrega> historial;

    public Entrega() {
    }

    public Entrega(DonacionAEntregar donacion, Long entidadBeneficiariaId, Long donanteId, String direccionDestino, int orden, String patenteCamion) {
        this.donacion = donacion;
        this.entidadBeneficiariaId = entidadBeneficiariaId;
        this.donanteId = donanteId;
        this.direccionDestino = direccionDestino;
        this.orden = orden;
        this.estado = EstadoEntrega.PENDIENTE;
        this.fotosRecepcion = new ArrayList<>();
        this.historial = new ArrayList<>();
        this.patenteCamion = patenteCamion;
    }

    public void marcarEnTraslado(String usuarioResponsable) {
        cambiarEstado(EstadoEntrega.EN_TRASLADO, null, usuarioResponsable);
    }

    public void confirmarRecepcion(List<Foto> fotos, String usuarioResponsable) {
        validarQueEsteEnTraslado();
        this.fotosRecepcion.addAll(fotos);
        this.fechaEntrega = LocalDateTime.now();
        cambiarEstado(EstadoEntrega.ENTREGADA, null, usuarioResponsable);
    }

    public void registrarNoRecibida(String motivo, String usuarioResponsable) {
        validarQueEsteEnTraslado();
        this.justificacionFallo = motivo;
        cambiarEstado(EstadoEntrega.NO_RECIBIDA, motivo, usuarioResponsable);
    }

    private void validarQueEsteEnTraslado() {
        if (this.estado != EstadoEntrega.EN_TRASLADO) {
            throw new IllegalStateException("La entrega " + id + " no puede confirmarse porque su estado es " + estado);
        }
    }

    private void cambiarEstado(EstadoEntrega nuevoEstado, String motivo, String usuarioResponsable) {
        EstadoEntrega estadoAnterior = this.estado;
        this.estado = nuevoEstado;
        this.historial.add(new HistorialEntrega(estadoAnterior, nuevoEstado, motivo, usuarioResponsable));
    }
    @JsonProperty("id")
    public String getIdAsString() {
        return id != null ? id.toHexString() : null;
    }

}
