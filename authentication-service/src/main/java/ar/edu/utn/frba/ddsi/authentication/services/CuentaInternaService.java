package ar.edu.utn.frba.ddsi.authentication.services;

import ar.edu.utn.frba.ddsi.authentication.dto.request.CuentaInternaRequest;
import ar.edu.utn.frba.ddsi.authentication.dto.response.CuentaInternaResponse;
import ar.edu.utn.frba.ddsi.authentication.models.enums.Rol;

import java.util.List;
import java.util.UUID;

/** Cuentas que no se auto-registran (ADMIN y CHOFER): las administra una persona administradora (P35). */
public interface CuentaInternaService {

    /** Todas las cuentas internas, o solo las del rol pedido (por ejemplo, los choferes para asignar a una ruta). */
    List<CuentaInternaResponse> listar(Rol rol);

    CuentaInternaResponse crear(CuentaInternaRequest request);

    void eliminar(UUID id, UUID solicitante);
}
