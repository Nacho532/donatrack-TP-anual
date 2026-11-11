package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;

import java.time.LocalDate;
import java.util.List;

/**
 * Todos los datos del perfil del donante, para que lo edite él mismo (Mi perfil, P18). Los enums van como texto.
 * El email es el usuario de la cuenta: se muestra, pero no se cambia desde el perfil.
 */
public record DonantePerfilResponse(
        Long id,
        String tipoPersona,
        String nombre,
        String apellido,
        LocalDate fechaDeNacimiento,
        String genero,
        String tipoDocumento,
        String documento,
        String direccion,
        String razonSocial,
        String tipoEntidad,
        String rubro,
        String email,
        String telefono,
        String whatsapp,
        String medioPredeterminado,
        List<Representante> representantes
) {}
