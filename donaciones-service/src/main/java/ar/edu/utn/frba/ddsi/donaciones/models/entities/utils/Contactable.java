package ar.edu.utn.frba.ddsi.donaciones.models.entities.utils;

import java.util.List;

public interface Contactable {
  List<MedioDeContacto> obtenerMediosContacto();
  List<MedioDeContacto> obtenerTodosMedioPorTipo(TipoMedioDeContacto tipo);
}