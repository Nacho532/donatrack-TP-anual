package ar.edu.utn.frba.ddsi.clienteliviano.dto;

public record SesionUsuario(String token, Rol rol, Long usuarioId, String nombre) {}
