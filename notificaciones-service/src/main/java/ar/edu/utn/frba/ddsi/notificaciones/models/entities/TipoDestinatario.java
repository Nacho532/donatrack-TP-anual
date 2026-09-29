package ar.edu.utn.frba.ddsi.notificaciones.models.entities;

/**
 * Qué clase de persona u organización es el destinatario. Junto con el id que le asigna
 * el servicio dueño de ese dato (donaciones), identifica unívocamente a quién notificar.
 *
 * <p>Antes el destinatario se identificaba solo con un Long, y los ids de donantes,
 * administradores y entidades beneficiarias se pisaban entre sí.</p>
 */
public enum TipoDestinatario {
  DONANTE,
  ENTIDAD_BENEFICIARIA,
  ADMINISTRADOR
}
