package ar.edu.utn.frba.ddsi.incentivos.observers;

import java.util.List;

/**
 * Ranking mensual recién generado: el mes y los primeros puestos, los mismos que se destacan en la
 * aplicación. {@code parcial} es verdadero cuando se generó a demanda el mes en curso, que todavía no cerró.
 */
public record RankingGenerado(int anio, int mes, boolean parcial, List<Puesto> podio) {

    /** Un puesto del podio. */
    public record Puesto(int posicion, Long donanteId, String nombre, int misionesCumplidas) {}
}
