package ar.edu.utn.frba.ddsi.logistica.dto;

/**
 * Chofer de una ruta (PUT /rutas/{id}/chofer). choferId es la cuenta CHOFER de authentication-service; el nombre se
 * copia para mostrarlo sin consultar a auth. Con choferId null se desasigna.
 */
public record AsignarChoferRequest(String choferId, String choferNombre) {}
