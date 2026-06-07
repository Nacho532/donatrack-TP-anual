package ar.edu.utn.frba.ddsi.notificaciones.infrastructure.adapters;

public interface MensajeriaCliente {
  void enviar(String destino, String asunto, String mensaje);
}
