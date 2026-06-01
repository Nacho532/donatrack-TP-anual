package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Mision {
    private int id;
    private String nombre;
    private CondicionMision condicionMision;
}
