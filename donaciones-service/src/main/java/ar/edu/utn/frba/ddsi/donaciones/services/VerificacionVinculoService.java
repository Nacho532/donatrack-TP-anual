package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

import java.util.UUID;

/** Verificación por email antes de vincular una cuenta nueva con un perfil existente sin cuenta (F21). */
public interface VerificacionVinculoService {

    /** Genera el código y lo manda por email (por evento). Si ya había uno para ese perfil, lo reemplaza. */
    void iniciar(PersonaDonante perfil, UUID usuarioId, String email);

    /** Si el código es correcto, vincula la cuenta con el perfil y devuelve el id del donante. */
    Long verificar(UUID usuarioId, String codigo);

    /** Manda un código nuevo para la verificación pendiente de la cuenta. */
    void reenviar(UUID usuarioId);
}
