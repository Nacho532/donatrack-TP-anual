package ar.edu.utn.frba.ddsi.incentivos.models.donantes;


import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.ProgresoMision;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Donante {

    private String nombreDonante;
    private long idDonante;
    private ProgresoMision progresoActual;
    private Categoria categoriaActual;
    private List<Insignia> insignias;
    private int misionesCompletadasEnCategoria;

    private Donante(Long idDonante,String nombreDonante, Categoria categoriaActual,
                    int misionesCompletadasEnCategoria,
                    ProgresoMision progresoActual,
                    List<Insignia> insignias) {
        this.idDonante = idDonante;
        this.nombreDonante = nombreDonante;
        this.categoriaActual = categoriaActual;
        this.misionesCompletadasEnCategoria = misionesCompletadasEnCategoria;
        this.progresoActual = progresoActual;
        this.insignias = insignias;
    }

    public static Donante nuevo(Long id, String nombreDonante, Categoria primerCategoria) {
        return new Donante(id,nombreDonante, primerCategoria, 0, new ProgresoMision(), new ArrayList<>());
    }

    public Mision getMisionActual(){
        return categoriaActual.getMisiones().get(misionesCompletadasEnCategoria);
    }

    public void completarMisionActual(){
        insignias.add(new Insignia(getMisionActual()));
        misionesCompletadasEnCategoria++;
        progresoActual = new ProgresoMision();
    }

    public void subirCategoria(Categoria nuevaCategoria){
        categoriaActual = nuevaCategoria;
        misionesCompletadasEnCategoria = 0;
    }

    public Boolean completoTodasLasMisiones() {
        return misionesCompletadasEnCategoria >= categoriaActual.getMisiones().size();
    }
}
