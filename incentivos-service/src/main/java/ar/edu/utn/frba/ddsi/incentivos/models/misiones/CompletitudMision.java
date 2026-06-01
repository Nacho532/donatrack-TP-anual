package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;
import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@AllArgsConstructor
public class CompletitudMision implements CondicionMision{
    private int categoriasRequeridas;

    @Override
    public void actualizarProgreso(ProgresoMision progreso, ContextoDonacion contexto) {
        System.out.println("Historial size: " + contexto.getHistorialDonante().size());
        System.out.println("Categorias distintas: " + getCategoriasRequeridas(contexto));
        System.out.println("Categoria actual: " + contexto.getDonacionActual().getCategoria());
        System.out.println("Ya esta: " + categoriaYaEsta(contexto));
        if(!categoriaYaEsta(contexto)){
            progreso.sumarProgreso();
        }
    }

    @Override
    public boolean seCumplio(ProgresoMision progreso) {
        return progreso.getAcumulado()>= categoriasRequeridas;
    }

    private boolean categoriaYaEsta(ContextoDonacion contexto){
        return getCategoriasRequeridas(contexto).
                contains(contexto.getDonacionActual().getCategoria());
    }

    private List<String> getCategoriasRequeridas(ContextoDonacion contexto){
        return contexto.getHistorialDonante()
                .stream()
                .filter(d->!d.getId().equals(contexto.getDonacionActual().getId()))
                .map(Donacion::getCategoria)
                .distinct()
                .toList();
    }
}
