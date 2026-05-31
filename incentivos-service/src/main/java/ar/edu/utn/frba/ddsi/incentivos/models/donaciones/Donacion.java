package ar.edu.utn.frba.ddsi.incentivos.models.donaciones;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Donacion {
    private Long id;
    private Long donanteId;
    private int cantidadBienes;
    private String categoria;
    private LocalDate feecha;
}
