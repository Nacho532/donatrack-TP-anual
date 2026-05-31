package ar.edu.utn.frba.ddsi.incentivos.models.donantes;


import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.ProgresoMision;

public class Donante {

    private String nombreDonante;
    private long idDonante;

    private int cantidadDonacionesHistoricas = 0;

    private ProgresoMision progresoActual;
    private Categoria categoriaActual;

    public void agregarDonacion(){
        cantidadDonacionesHistoricas++;
    }
}
