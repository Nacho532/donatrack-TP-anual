package ar.edu.utn.frba.ddsi.incentivos.models.categorias;

import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;

import java.util.List;

public class Categoria {
    private int id;
    private int orden;
    private String nombre;
    private List<Mision> misiones;
}
