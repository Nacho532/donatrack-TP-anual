package ar.edu.utn.frba.ddsi.donaciones.dto;

/**
 * Fila del CSV que no se pudo importar.
 *
 * @param fila   número de línea en el archivo (el encabezado es la fila 1), como lo muestra Excel
 * @param motivo por qué se omitió, en palabras de la persona que carga el archivo
 */
public record FilaOmitida(long fila, String motivo) {}
