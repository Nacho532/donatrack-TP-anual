package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.estados;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.enums.EstadoDonacion;

/**
 * Patrón State: cada estado del ciclo de vida de una {@code DonacionIndependiente}
 * es una implementación de esta interfaz y es quien decide a qué otros estados
 * puede pasar (Figura 2 del enunciado - Diagrama de Estados de una donación).
 * <p>
 * {@code DonacionIndependiente} nunca decide por sí misma si una transición es
 * válida: le delega esa responsabilidad al objeto-estado actual
 * ({@link #transicionar(EstadoDonacion)}), que es quien conoce las reglas.
 */
public interface EstadoDonacionState {

    /** Etiqueta persistente/serializable de este estado (la usan DTOs, repositorios, filtros, etc.). */
    EstadoDonacion getTipo();

    /**
     * Intenta avanzar hacia {@code destino}.
     *
     * @return el objeto-estado correspondiente a {@code destino} si la transición es válida.
     * @throws ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException si la transición no está permitida desde este estado.
     */
    EstadoDonacionState transicionar(EstadoDonacion destino);
}
