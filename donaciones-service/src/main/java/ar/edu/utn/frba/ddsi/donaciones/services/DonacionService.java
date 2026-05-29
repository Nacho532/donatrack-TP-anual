package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DatosRecibidosDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.dto.DonacionesResponse;

public interface DonacionService {
    public DonacionesResponse registrarDonacion(DatosRecibidosDonaciones request);
}
