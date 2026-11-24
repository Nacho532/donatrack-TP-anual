package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.Periodicidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Getter
@Setter
@EqualsAndHashCode(of = "id")
@Entity
@NoArgsConstructor
@Table(name = "necesidad")
public class Necesidad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "entidad_id")
    private EntidadBeneficiaria entidad;

    @ManyToOne
    @JoinColumn(name = "subcategoria_id")
    private Subcategoria subcategoria;

    @Column(name = "descripcion")
    private String descripcion;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "valor", column = @Column(name = "cant_requerida_valor")),
            @AttributeOverride(name = "unidad", column = @Column(name = "cant_requerida_unidad"))
    })
    private Cantidad cantidadRequerida;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "valor", column = @Column(name = "cant_recibida_valor")),
            @AttributeOverride(name = "unidad", column = @Column(name = "cant_recibida_unidad"))
    })
    private Cantidad cantidadRecibida;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo")
    private TipoNecesidad tipo;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_vencimiento")
    private LocalDateTime fechaVencimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoNecesidad estado;

    /** Solo las recurrentes: semanal o mensual. En ellas, fechaVencimiento es el fin del período en curso. */
    @Enumerated(EnumType.STRING)
    @Column(name = "periodicidad")
    private Periodicidad periodicidad;

    public Necesidad(Long id, EntidadBeneficiaria entidad, Subcategoria subcategoria, String descripcion, Cantidad cantidadRequerida, Cantidad cantidadRecibida, TipoNecesidad tipo, LocalDateTime fechaCreacion, LocalDateTime fechaVencimiento, EstadoNecesidad estado) {
        this.id = id;
        this.entidad = entidad;
        this.subcategoria = subcategoria;
        this.descripcion = descripcion;
        this.cantidadRequerida = cantidadRequerida;
        this.cantidadRecibida = cantidadRecibida;
        this.tipo = tipo;
        this.fechaCreacion = fechaCreacion;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
    }

    public void Satisfacer(Cantidad cantidad){
        BigDecimal valorTotalRecibido = this.cantidadRecibida.getValor().add(cantidad.getValor());
        this.cantidadRecibida = new Cantidad(valorTotalRecibido, this.cantidadRecibida.getUnidad());

        if (valorTotalRecibido.compareTo(this.cantidadRequerida.getValor()) >= 0) {
            this.estado = EstadoNecesidad.SATISFECHA;
        }
    }

    /**
     * Recurrente cuyo período ya terminó: reinicia el cupo (lo recibido vuelve a 0, vuelve a estar abierta) y pasa al
     * período siguiente. Si estuvo varios períodos sin renovarse (por ejemplo, el servicio apagado), salta hasta el
     * período vigente. Las extraordinarias y las cerradas no se renuevan.
     *
     * @return true si se renovó
     */
    public boolean renovarSiTerminoElPeriodo(LocalDateTime ahora) {
        if (tipo != TipoNecesidad.RECURRENTE || periodicidad == null || fechaVencimiento == null
                || estado == EstadoNecesidad.CERRADA || ahora.isBefore(fechaVencimiento)) {
            return false;
        }
        while (!ahora.isBefore(fechaVencimiento)) {
            fechaVencimiento = periodicidad.finDelPeriodo(fechaVencimiento);
        }
        cantidadRecibida = new Cantidad(BigDecimal.ZERO, cantidadRequerida.getUnidad());
        estado = EstadoNecesidad.ABIERTA;
        return true;
    }
}
