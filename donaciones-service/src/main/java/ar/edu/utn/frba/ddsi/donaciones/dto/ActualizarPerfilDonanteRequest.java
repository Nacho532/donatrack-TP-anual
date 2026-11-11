package ar.edu.utn.frba.ddsi.donaciones.dto;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;

import java.time.LocalDate;
import java.util.List;

/**
 * Lo que el donante puede cambiar de su perfil (PUT /donantes/mi-perfil). No incluye el tipo de persona, el documento
 * ni el email de la cuenta: identifican al donante y a su cuenta. Los campos que no aplican al tipo de persona se
 * ignoran (por ejemplo, la razón social de una persona humana).
 *
 * @param medioPredeterminado EMAIL, TELEFONO o WHATSAPP (tiene que estar cargado)
 */
public record ActualizarPerfilDonanteRequest(
        String nombre,
        String apellido,
        LocalDate fechaDeNacimiento,
        String genero,
        String direccion,
        String razonSocial,
        String tipoEntidad,
        String rubro,
        String telefono,
        String whatsapp,
        String medioPredeterminado,
        List<Representante> representantes
) {}
