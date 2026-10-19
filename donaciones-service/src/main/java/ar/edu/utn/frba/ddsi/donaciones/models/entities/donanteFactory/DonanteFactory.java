package ar.edu.utn.frba.ddsi.donaciones.models.entities.donanteFactory;

import ar.edu.utn.frba.ddsi.common.contacto.MedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;

import java.time.LocalDateTime;

public class DonanteFactory {

    public static PersonaDonante crearNuevoDonante(DatosRecibidosDonante dto) {
        PersonaDonante donante;

        if (dto.tipoPersona() == TipoPersona.HUMANA) {
            donante = new PersonaDonante(
                    dto.nombre(),
                    dto.fechaDeNacimiento(),
                    dto.tipoDocumento(),
                    dto.documento(),
                    dto.direccion(),
                    dto.genero(),
                    null,
                    TipoPersona.HUMANA,
                    null,
                    null,
                    dto.medioPredeterminado()
            );
            donante.setApellido(dto.apellido());
        } else {
            donante = new PersonaDonante(
                    null,
                    null,
                    dto.tipoDocumento(),
                    dto.documento(),
                    dto.direccion(),
                    null,
                    dto.razonSocial(),
                    TipoPersona.JURIDICA,
                    dto.tipoEntidad(),
                    dto.rubro(),
                    dto.medioPredeterminado()
            );

            if (dto.representantes() != null) {
                for (Representante rep : dto.representantes()) {
                    donante.agregarRepresentante(rep);
                }
            }
        }

        if (dto.mediosDeContacto() != null) {
            for (MedioDeContacto medio : dto.mediosDeContacto()) {
                if (!medio.equals(dto.medioPredeterminado())) {
                    donante.agregarMedio(medio);
                }
            }
        }
        donante.setUsuarioId(dto.usuarioId());
        donante.setUltimaActividad(LocalDateTime.now());
        return donante;
    }
}
