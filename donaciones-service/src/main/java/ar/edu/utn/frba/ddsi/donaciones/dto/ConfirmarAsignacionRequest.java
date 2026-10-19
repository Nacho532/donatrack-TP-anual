package ar.edu.utn.frba.ddsi.donaciones.dto;

/**
 * Body del PUT que confirma la asignación de una donación a una necesidad.
 * volumenM3 es obligatorio (debe ser mayor a 0): es el dato que Logística
 * necesita para planificar rutas (capacidad volumétrica de los camiones) y
 * hasta ahora no se pedía en ningún punto del flujo.
 */
public record ConfirmarAsignacionRequest(double volumenM3) {}
