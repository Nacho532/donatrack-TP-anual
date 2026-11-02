package ar.edu.utn.frba.ddsi.incentivos.dtos;

/** Las misiones de una categoría se hacen en orden: las anteriores a la actual están completadas y las siguientes, bloqueadas. */
public enum EstadoMision {
    COMPLETADA,
    EN_CURSO,
    BLOQUEADA
}
