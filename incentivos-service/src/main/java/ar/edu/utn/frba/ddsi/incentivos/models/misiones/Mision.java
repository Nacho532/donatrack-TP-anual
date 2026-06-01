package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Mision {
    private long id;
    private String nombre;
    private CondicionMision condicionMision;
}
