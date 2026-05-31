package ar.edu.utn.frba.ddsi.incentivos.models.donantes;


import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.ProgresoMision;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class Donante {

    private String nombreDonante;
    private long idDonante;
    private int cantidadDonacionesHistoricas = 0;
    private ProgresoMision progresoActual;
    private Categoria categoriaActual;
    private List<Insignia> insignias;
    private int misionesCompletadasEnCategoria = 0;

    public void agregarDonacionHistorica(){
        cantidadDonacionesHistoricas++;
    }

    public Mision getMisionActual(){
        return categoriaActual.getMisiones().get(misionesCompletadasEnCategoria);
    }

    public void subirCategoria(Categoria nuevaCategoria){
        categoriaActual = nuevaCategoria;
        misionesCompletadasEnCategoria = 0;
    }
}
