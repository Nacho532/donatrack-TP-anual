package ar.edu.utn.frba.ddsi.incentivos.models.donaciones;

import lombok.Getter;

import java.util.List;

@Getter
public class ContextoDonacion {
    private Donacion donacionActual;
    List<Donacion> historialDonante;
}
