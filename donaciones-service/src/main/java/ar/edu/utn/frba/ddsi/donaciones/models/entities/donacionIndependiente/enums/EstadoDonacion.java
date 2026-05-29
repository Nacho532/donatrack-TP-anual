package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacionIndependiente.enums;

public enum EstadoDonacion {
    EN_DEPOSITO,        // Estado inicial (UML: REGISTRADA)
    REGISTRADA,
    ASIGNADA,
    EN_ENTREGA,
    ENTREGADA,
    RECHAZADA,
    ENTREGA_FALLIDA     // Requerido por el texto para poder asociar la justificación
}