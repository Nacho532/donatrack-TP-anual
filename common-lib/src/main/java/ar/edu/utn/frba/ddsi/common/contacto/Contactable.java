package ar.edu.utn.frba.ddsi.common.contacto;

import java.util.List;

public interface Contactable {
    List<MedioDeContacto> obtenerMediosContacto();
    List<MedioDeContacto> obtenerTodosMedioPorTipo(TipoMedioDeContacto tipo);
}
