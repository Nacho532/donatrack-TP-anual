package ar.edu.utn.frba.ddsi.clienteliviano.dto;

public record AuthLoginResponse(String token, String mail, String rol, Long usuarioId) {
}
