package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados.EstadoDonacionState;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados.EstadoDonacionStates;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
public class DonacionIndependiente {
    private Long id;
    private double cantidadTotal;
    private UnidadMedida unidad;
    private Subcategoria subcategoria;
    private LocalDate fechaVencimiento;
    private Boolean esNuevo;

    // Patrón State: el estado actual es un objeto que sabe a qué otros
    // estados puede pasar (ver paquete donacion.estados). Se excluye del
    // @Getter/@Setter de Lombok a propósito: el ÚNICO camino para cambiar
    // de estado es cambiarEstado(...), nunca un setter directo que se
    // salte la validación de la transición.
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private EstadoDonacionState estadoActual;

    private List<HistorialDonacion> historial;
    private List<Bien> bienesAsociados = new ArrayList<>();
    private PersonaDonante donante;
    private Necesidad necesidadConfirmada;
    private LocalDateTime fechaAsignacion;
    private double volumenM3;

    public DonacionIndependiente() {
        this.estadoActual = EstadoDonacionStates.of(EstadoDonacion.EN_DEPOSITO);
        this.cantidadTotal = 0.0;
        this.historial = new ArrayList<>();
        this.historial.add(
                new HistorialDonacion(
                        EstadoDonacion.REGISTRADA,
                        EstadoDonacion.EN_DEPOSITO,
                        null,
                        "Admin" //harcodeado, aqui debera ir un usuario en un futuro
                )
        );
    }

    /** Etiqueta del estado actual (lo que siguen usando DTOs, repositorios y comparaciones). */
    public EstadoDonacion getEstado() {
        return estadoActual.getTipo();
    }

    public void agregarBien(Bien bien) {
        this.bienesAsociados.add(bien);
        this.cantidadTotal += bien.getCantidad();
    }

    public void cambiarEstado(EstadoDonacion nuevoEstado, String motivo, String usuarioResponsable) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado no puede ser nulo.");
        }
        if (usuarioResponsable == null || usuarioResponsable.isEmpty()) {
            throw new IllegalArgumentException("El usuario responsable debe ser proporcionado.");
        }

        EstadoDonacion estadoAnterior = this.getEstado();

        // La validación de si la transición es legal (Figura 2 del enunciado)
        // queda delegada al propio objeto-estado: patrón State.
        this.estadoActual = this.estadoActual.transicionar(nuevoEstado);

        this.historial.add(new HistorialDonacion(estadoAnterior, nuevoEstado, motivo, usuarioResponsable));
    }
}