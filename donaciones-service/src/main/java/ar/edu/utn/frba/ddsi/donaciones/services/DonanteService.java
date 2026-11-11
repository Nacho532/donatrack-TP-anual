package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAlta;

import java.util.List;
import java.util.UUID;

public interface DonanteService {

    DonanteResponse getById(Long id);

    /** El donante vinculado a la cuenta de authentication-service (404 si la cuenta no tiene perfil de donante). */
    DonanteResponse getByUsuarioId(UUID usuarioId);

    /** Todos los datos del perfil de la cuenta, para editarlo (Mi perfil, P18). 404 si no tiene perfil. */
    ar.edu.utn.frba.ddsi.donaciones.dto.DonantePerfilResponse perfilPropio(UUID usuarioId);

    /**
     * El donante cambia su perfil. Se conservan el tipo de persona, el documento, el email de la cuenta, la cuenta
     * vinculada y la última actividad; 400 si falta un dato obligatorio.
     */
    ar.edu.utn.frba.ddsi.donaciones.dto.DonantePerfilResponse actualizarPerfilPropio(
            UUID usuarioId, ar.edu.utn.frba.ddsi.donaciones.dto.ActualizarPerfilDonanteRequest datos);

    /**
     * Id del donante que puede ver quien llama: con rol DONANTE, el suyo (403 si pide otro); con otro rol, el pedido.
     */
    Long donanteVisible(Long donanteIdPedido, String usuarioId, String rol);

    /**
     * Alta de un donante. Con usuarioId es idempotente: si la cuenta ya tiene perfil lo devuelve,
     * y si hay un perfil importado sin cuenta con el mismo documento y email lo vincula.
     */
    ResultadoAlta<DonanteResponse> create(DatosRecibidosDonante donante);

    void deleteById(Long id);

    public DonanteResponse update(Long donanteId, DatosRecibidosDonante donanteDto);

    List<DonanteResponse> buscar(String termino);

    /**
     * Vincula el perfil con la cuenta creada en authentication-service (donantes importados).
     * Idempotente: si ya tiene esa cuenta no hace nada; si tiene otra, no la pisa.
     */
    void vincularCuenta(Long donanteId, UUID usuarioId);

    /**
     * Alta que hace la persona administradora en el depósito (req. UI 15): crea el perfil sin cuenta y pide
     * que se la creen; el donante recibe por email su usuario y una contraseña temporal (correo de bienvenida).
     */
    DonanteResponse crearEnDeposito(DatosRecibidosDonante donante);
}
