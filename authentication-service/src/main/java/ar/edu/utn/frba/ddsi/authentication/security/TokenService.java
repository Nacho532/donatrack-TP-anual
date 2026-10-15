package ar.edu.utn.frba.ddsi.authentication.security;

import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;

/** Emite los tokens de autorización. Desacopla el login de la librería y del algoritmo de firma. */
public interface TokenService {

    String generar(Usuario usuario);
}
