package ar.edu.utn.frba.ddsi.logistica.models.entities.pendientes;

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

@Entity("donaciones_pendientes")
@Getter @Setter
public class DonacionAEntregar {

    @Id
    @JsonIgnore
    private ObjectId id;

    private static final int MAX_INTENTOS_FALLIDOS = 3;
    private Long donacionId;
    private Long entidadBeneficiariaId;
    private Long donanteId;
    private String direccionDestino;
    private String subcategoria;
    private double cantidad;
    private double volumenM3;
    private Double latitud;
    private Double longitud;

    @Setter(AccessLevel.NONE)
    private int intentosFallidos;

    @Setter(AccessLevel.NONE)
    private String ultimoMotivoFallo;

    @Setter(AccessLevel.NONE)
    private boolean requiereRevisionManual;
    /**
     * true si la revisión es por una entrega que la entidad no recibió (en donaciones queda ENTREGA_FALLIDA);
     * false si es porque el planificador no pudo asignarla varias veces (en donaciones sigue ASIGNADA).
     */
    @Setter(AccessLevel.NONE)
    private boolean entregaNoRecibida;

    public DonacionAEntregar() {
    }

    public DonacionAEntregar(Long donacionId, Long entidadBeneficiariaId, Long donanteId, String direccionDestino, String subcategoria, double cantidad, double volumenM3) {
        this.donacionId = donacionId;
        this.entidadBeneficiariaId = entidadBeneficiariaId;
        this.donanteId= donanteId;
        this.direccionDestino = direccionDestino;
        this.subcategoria = subcategoria;
        this.cantidad = cantidad;
        this.volumenM3 = volumenM3;
    }

    /**
     * La entidad informó que no recibió la entrega: el caso lo revisa una persona administradora (Entrega 3)
     * y no se replanifica sola. En donaciones queda ENTREGA_FALLIDA, cuya única salida es volver al depósito.
     */
    public void registrarEntregaNoRecibida(String motivo) {
        this.intentosFallidos++;
        this.ultimoMotivoFallo = motivo;
        this.requiereRevisionManual = true;
        this.entregaNoRecibida = true;
    }

    /** Revisión de una que el planificador no pudo asignar: vuelve a entrar en la próxima planificación. */
    public void volverAPlanificar() {
        this.requiereRevisionManual = false;
        this.entregaNoRecibida = false;
        this.intentosFallidos = 0;
    }

    /** Fallo del planificador (no pudo asignarla): se reintenta sola hasta {@value #MAX_INTENTOS_FALLIDOS} veces. */
    public void registrarFallo(String motivo) {
        this.intentosFallidos++;
        this.ultimoMotivoFallo = motivo;
        if (this.intentosFallidos >= MAX_INTENTOS_FALLIDOS) {
            this.requiereRevisionManual = true;
        }
    }
}
