package ar.edu.utn.frba.ddsi.clienteliviano.services;


import ar.edu.utn.frba.ddsi.clienteliviano.dto.Rol;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.SesionUsuario;
import ar.edu.utn.frba.ddsi.clienteliviano.exceptions.AutenticacionNoDisponibleException;
import org.springframework.stereotype.Service;

@Service
public class AutenticacionServicePendiente implements AutenticacionService {


    @Override
    public SesionUsuario iniciarSesion(String email, String password, boolean recordar) {
        throw new AutenticacionNoDisponibleException("El servicio de autenticación todavía no está integrado.");
    }

    @Override
    public void registrarUsuario(String email, String password, Rol rol, Long usuarioId) {
        throw new AutenticacionNoDisponibleException("El servicio de autenticación todavía no está integrado.");
    }
}
