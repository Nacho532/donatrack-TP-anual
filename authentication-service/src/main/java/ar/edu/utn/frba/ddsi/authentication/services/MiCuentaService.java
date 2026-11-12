package ar.edu.utn.frba.ddsi.authentication.services;

import ar.edu.utn.frba.ddsi.authentication.dto.request.CambioPasswordRequest;

import java.util.UUID;

/** Operaciones de una persona sobre su propia cuenta. */
public interface MiCuentaService {

    void cambiarPassword(UUID usuarioId, CambioPasswordRequest request);
}
