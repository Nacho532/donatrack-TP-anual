package ar.edu.utn.frba.ddsi.incentivos.models.categorias;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class Categoria {
    private long id;
    private int orden;
    private String nombre;
    private List<Mision> misiones;
}
