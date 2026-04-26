package ar.edu.utn.frba.ddsi.common.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public interface Contactable {
  public Optional<MedioDeContacto> obtenerMedioPorTipo(TipoMedioDeContacto tipo);
  public ArrayList<MedioDeContacto> obtenerMediosContacto();

  // no obliga a las clases existentes a implementarlo, devuelve lista de medios de contacto por tipo
  default List<MedioDeContacto> obtenerTodosMedioPorTipo(TipoMedioDeContacto tipo) {
    return obtenerMediosContacto().stream()
        .filter(m -> m.getMedio() == tipo)
        .toList();
  }
}