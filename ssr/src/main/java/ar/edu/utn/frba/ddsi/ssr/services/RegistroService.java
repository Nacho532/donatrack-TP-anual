package ar.edu.utn.frba.ddsi.ssr.services;

import ar.edu.utn.frba.ddsi.ssr.clients.AuthClient;
import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroCuentaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroEntidadForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroOrganizacionForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroPersonaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroUsuarioRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * Orquesta el registro entre servicios (saga): primero crea la cuenta en authentication-service
 * y con su id crea el perfil en donaciones-service. Si el perfil falla, borra la cuenta
 * (compensación) para que la persona pueda volver a intentarlo con el mismo email.
 */
@Service
public class RegistroService {

    private static final Logger log = LoggerFactory.getLogger(RegistroService.class);

    private static final String ROL_DONANTE = "DONANTE";
    private static final String ROL_ENTIDAD = "ENTIDAD";

    private final AuthClient authClient;
    private final DonacionesClient donacionesClient;

    public RegistroService(AuthClient authClient, DonacionesClient donacionesClient) {
        this.authClient = authClient;
        this.donacionesClient = donacionesClient;
    }

    public void registrarPersona(RegistroPersonaForm form) {
        registrar(form, ROL_DONANTE, usuarioId -> donacionesClient.crearDonante(form.aDonanteRequest(usuarioId)));
    }

    public void registrarOrganizacion(RegistroOrganizacionForm form) {
        registrar(form, ROL_DONANTE, usuarioId -> donacionesClient.crearDonante(form.aDonanteRequest(usuarioId)));
    }

    public void registrarEntidad(RegistroEntidadForm form) {
        registrar(form, ROL_ENTIDAD, usuarioId -> donacionesClient.crearEntidad(form.aEntidadRequest(usuarioId)));
    }

    /** Pasos comunes: lo único que cambia entre los tres registros es el rol y cómo se crea el perfil. */
    private void registrar(RegistroCuentaForm cuenta, String rol, Consumer<UUID> crearPerfil) {
        UUID usuarioId = authClient.registrar(
                new RegistroUsuarioRequest(cuenta.emailNormalizado(), cuenta.getPassword(), rol)).id();
        try {
            crearPerfil.accept(usuarioId);
        } catch (RuntimeException e) {
            compensar(usuarioId);
            throw e;
        }
    }

    /** Si la compensación también falla, el error original es el que importa: se informa ese. */
    private void compensar(UUID usuarioId) {
        try {
            authClient.eliminarUsuario(usuarioId);
        } catch (RuntimeException e) {
            log.error("No se pudo borrar el usuario {} después de fallar el alta del perfil", usuarioId, e);
        }
    }
}
