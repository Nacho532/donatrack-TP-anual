package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Ruta {
    private Long id;
    private Camion camion;
    private LocalDate fecha;

    @Setter(AccessLevel.NONE)
    private EstadoRuta estado;
    private List<Entrega> entregas;

    public Ruta(Camion camion, LocalDate fecha) {
        this.camion = camion;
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

    public void finalizar() {
        this.estado = EstadoRuta.FINALIZADA;
        this.camion.finalizarViaje();
    }

    public double calcularAvance() {
        if (entregas.isEmpty()) {
            return 0.0;
        }
        long entregadas = entregas.stream()
                .filter(e -> e.getEstado() == EstadoEntrega.ENTREGADA)
                .count();
        return (double) entregadas / entregas.size();
    }
}
