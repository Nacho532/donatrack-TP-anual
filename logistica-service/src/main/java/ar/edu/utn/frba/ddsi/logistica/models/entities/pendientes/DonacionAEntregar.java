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

@Entity("donaciones_a_entregar")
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

    public void registrarFallo(String motivo) {
        this.intentosFallidos++;
        this.ultimoMotivoFallo = motivo;
        if (this.intentosFallidos >= MAX_INTENTOS_FALLIDOS) {
            this.requiereRevisionManual = true;
        }
    }
    @JsonProperty("id")
    public String getIdAsString() {
        return id != null ? id.toHexString() : null;
    }
}
