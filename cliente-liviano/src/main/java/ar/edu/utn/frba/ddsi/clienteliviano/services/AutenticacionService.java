package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.Rol;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.SesionUsuario;

public interface AutenticacionService {
    SesionUsuario iniciarSesion(String email, String password, boolean recordar);
    void registrarUsuario(String email, String password, Rol rol, Long usuarioId);
}