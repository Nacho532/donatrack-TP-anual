package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;

import java.util.List;

/**
 * Lo que la entidad beneficiaria puede cambiar de su perfil (PUT /entidades-beneficiarias/mi-entidad). La ubicación
 * en el mapa no: la carga la persona administradora (P34).
 */
public record ActualizarPerfilEntidadRequest(
        String razonSocial,
        String direccion,
        String telefono,
        List<Representante> representantes
) {}
