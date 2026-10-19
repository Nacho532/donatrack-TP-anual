package ar.edu.utn.frba.ddsi.ssr.dto.request;

/** Cuerpo de POST /auth/registro. rol: DONANTE o ENTIDAD. */
public record RegistroUsuarioRequest(String email, String password, String rol) {
}
