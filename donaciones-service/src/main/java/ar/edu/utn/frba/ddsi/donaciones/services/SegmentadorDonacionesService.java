package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.BienInputDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

import java.util.List;

public interface SegmentadorDonacionesService {
    List<Donacion> segmentar(List<BienInputDTO> bienes, PersonaDonante donante);
}
