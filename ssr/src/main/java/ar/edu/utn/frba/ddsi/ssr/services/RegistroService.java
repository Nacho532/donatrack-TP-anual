package ar.edu.utn.frba.ddsi.ssr.services;

import ar.edu.utn.frba.ddsi.ssr.clients.AuthClient;
import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.request.LoginForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroCuentaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroEntidadForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroOrganizacionForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroPersonaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.RegistroUsuarioRequest;
import ar.edu.utn.frba.ddsi.ssr.dto.response.LoginRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.CredencialesInvalidasException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.EmailYaRegistradoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.RegistroIncompletoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.RegistroRechazadoException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.Function;

/**
 * Orquesta el flujo de registro entre servicios: primero crea la cuenta en authentication-service
 * y con su id crea el perfil en donaciones-service.
 *
 * <ul>
 *   <li>Si donaciones <b>rechaza</b> el perfil (4xx), seguro no guardó nada: se borra la cuenta
 *       (compensación) para que la persona pueda reintentar con el mismo email.</li>
 *   <li>Si el resultado es <b>incierto</b> (timeout, 5xx, sin red), el perfil pudo haberse guardado:
 *       no se compensa. La cuenta queda y el próximo intento la retoma.</li>
 *   <li>Si el email ya tiene cuenta y la contraseña y el rol coinciden, es la misma persona que no
 *       terminó un registro anterior: se retoma con esa cuenta. El alta del perfil es idempotente por
 *       usuarioId, así que si ya existía, donaciones lo devuelve (200) en lugar de rechazarlo.</li>
 * </ul>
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

    /**
     * Pasos comunes: lo único que cambia entre los tres registros es el rol y cómo se crea el perfil.
     * crearPerfil devuelve true si el perfil se creó en esta llamada y false si ya existía.
     */
    private void registrar(RegistroCuentaForm cuenta, String rol, Function<UUID, Boolean> crearPerfil) {
        UUID usuarioId = obtenerCuenta(cuenta, rol);
        try {
            if (!crearPerfil.apply(usuarioId)) {
                log.info("La cuenta {} ya tenía perfil (registro retomado o perfil importado vinculado)", usuarioId);
            }
        } catch (RegistroRechazadoException e) {
            compensar(usuarioId);
            throw e;
        } catch (ServicioNoDisponibleException e) {
            log.warn("Resultado incierto al crear el perfil de la cuenta {}: queda para retomar", usuarioId, e);
            throw new RegistroIncompletoException(e);
        }
    }

    /** Crea la cuenta o, si el email ya existe, intenta retomar un registro que quedó a medias. */
    private UUID obtenerCuenta(RegistroCuentaForm cuenta, String rol) {
        try {
            return authClient.registrar(
                    new RegistroUsuarioRequest(cuenta.emailNormalizado(), cuenta.getPassword(), rol)).id();
        } catch (EmailYaRegistradoException yaRegistrado) {
            return retomarCuenta(cuenta, rol, yaRegistrado);
        }
    }

    /**
     * Solo se retoma si quien registra demuestra ser el dueño de la cuenta (la contraseña es correcta)
     * y la cuenta es del mismo tipo. Si no, se informa que el email ya está registrado, como antes.
     */
    private UUID retomarCuenta(RegistroCuentaForm cuenta, String rol, EmailYaRegistradoException yaRegistrado) {
        LoginRespuesta login;
        try {
            login = authClient.login(new LoginForm(cuenta.emailNormalizado(), cuenta.getPassword()));
        } catch (CredencialesInvalidasException e) {
            throw yaRegistrado;
        }
        if (!rol.equals(login.rol())) {
            throw yaRegistrado;
        }
        log.info("Se retoma el registro de la cuenta {}", login.id());
        return login.id();
    }

    /** Si la compensación también falla, el error original es el que importa: se informa ese. */
    private void compensar(UUID usuarioId) {
        try {
            authClient.eliminarUsuario(usuarioId);
        } catch (RuntimeException e) {
            log.error("No se pudo borrar el usuario {} después de que se rechazara el perfil", usuarioId, e);
        }
    }
}
