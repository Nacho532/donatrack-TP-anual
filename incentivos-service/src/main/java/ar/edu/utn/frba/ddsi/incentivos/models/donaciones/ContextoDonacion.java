package ar.edu.utn.frba.ddsi.incentivos.models.donaciones;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class ContextoDonacion {
    private Donacion donacionActual;
    List<Donacion> historialDonante;

}
