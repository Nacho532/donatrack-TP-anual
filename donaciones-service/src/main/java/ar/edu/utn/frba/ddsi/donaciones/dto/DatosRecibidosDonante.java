package ar.edu.utn.frba.ddsi.donaciones.dto;

import java.util.UUID;
import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoEntidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;

import java.time.LocalDate;
import java.util.List;

public record DatosRecibidosDonante(
        String nombre,
        LocalDate fechaDeNacimiento,
        String documento,
        String direccion,
        TipoDocumento tipoDocumento,
        Genero genero,
        String razonSocial,
        TipoPersona tipoPersona,
        String rubro,
        List<MedioDeContacto> mediosDeContacto,
        MedioDeContacto medioPredeterminado,
        List<Representante> representantes,
        TipoEntidad tipoEntidad,
        String apellido,
        UUID usuarioId
) {

}