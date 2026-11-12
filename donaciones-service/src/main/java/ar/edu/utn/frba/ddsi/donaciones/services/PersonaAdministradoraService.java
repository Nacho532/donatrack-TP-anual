package ar.edu.utn.frba.ddsi.donaciones.services;
import java.util.UUID;

import ar.edu.utn.frba.ddsi.donaciones.dto.AdministradorResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosAdministrador;

import java.util.List;

public interface PersonaAdministradoraService {
    AdministradorResponse create(DatosRecibidosAdministrador datos);
    List<AdministradorResponse> getAll();
    void deleteById(Long id);

    /** Vincula la cuenta ADMIN creada en auth: reusa la administradora con ese email o crea una. Idempotente. */
    void vincularCuenta(UUID usuarioId, String email, String nombre);

    /** Baja de la cuenta ADMIN en auth: se quita su administradora. Idempotente. */
    void quitarCuenta(UUID usuarioId);
}
