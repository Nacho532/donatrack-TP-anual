package ar.edu.utn.frba.ddsi.authentication.models.factories;

import ar.edu.utn.frba.ddsi.authentication.models.entities.Usuario;

/**
 * Usuario creado con una contraseña temporal. La contraseña en claro existe solo en memoria,
 * para enviársela a la persona; en la base se guarda únicamente el hash.
 */
public record CuentaNueva(Usuario usuario, String passwordTemporal) {}
