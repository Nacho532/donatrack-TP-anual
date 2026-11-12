package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosEntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.dto.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.EntidadEliminadaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAlta;

import java.util.List;

public interface EntidadBeneficiariaService {

    EntidadBeneficiariaResponse getById(Long id);

    /** La entidad vinculada a la cuenta de authentication-service; 404 si la cuenta no tiene entidad. */
    EntidadBeneficiariaResponse getByUsuarioId(java.util.UUID usuarioId);

    /**
     * La entidad cambia su perfil (Mi perfil, P18): razón social, dirección, teléfono y representantes. Si cambia la
     * dirección, se borra la ubicación para que la persona administradora la vuelva a ubicar.
     */
    EntidadBeneficiariaResponse actualizarPropia(java.util.UUID usuarioId,
                                                 ar.edu.utn.frba.ddsi.donaciones.dto.ActualizarPerfilEntidadRequest datos);

    List<EntidadBeneficiariaResponse> getAll();

    /** Listado para donantes: datos públicos y necesidades abiertas, filtrado por nombre (q vacío: todas). */
    List<ar.edu.utn.frba.ddsi.donaciones.dto.EntidadResumenResponse> resumen(String q);

    /** Alta de una entidad. Con usuarioId es idempotente: si la cuenta ya tiene perfil lo devuelve. */
    ResultadoAlta<EntidadBeneficiariaResponse> create(DatosRecibidosEntidadBeneficiaria datos);

    EntidadBeneficiariaResponse update(Long id, DatosRecibidosEntidadBeneficiaria datos);

    /** Da de baja la entidad (y sus necesidades). 409 si tiene donaciones asignadas. */
    EntidadEliminadaResponse deleteById(Long id);
}
