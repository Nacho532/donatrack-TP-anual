package ar.edu.utn.frba.ddsi.donaciones.models.entities.utils;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.MedioDeContacto;
import java.util.ArrayList;
import java.util.Optional;

public interface Contactable {
  public Optional<MedioDeContacto> obtenerMedioPorTipo(TipoMedioDeContacto tipo);
  public ArrayList<MedioDeContacto> obtenerMediosContacto();
}