package ar.edu.utn.frba.ddsi.authentication.services;

import ar.edu.utn.frba.ddsi.authentication.dto.eventos.DonanteImportadoEvent;

/** Crea las cuentas de los donantes importados por CSV (req. UI 20: "otorgarles un usuario"). */
public interface AltaImportadaService {

    void crearCuenta(DonanteImportadoEvent evento);
}
