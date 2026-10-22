package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonanteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAlta;

import java.util.List;
import java.util.UUID;

public interface DonanteService {

    DonanteResponse getById(Long id);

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
}
