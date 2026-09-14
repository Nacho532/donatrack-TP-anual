package ar.edu.utn.frba.ddsi.incentivos.models.misiones;

import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.ContextoDonacion;
import ar.edu.utn.frba.ddsi.incentivos.models.donaciones.Donacion;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@DiscriminatorValue("COMPLETITUD")
public class CompletitudMision extends CondicionMision{

    @Column(name = "categorias_requeridas")
    private int categoriasRequeridas;

    @Override
    public void actualizarProgreso(ProgresoMision progreso, ContextoDonacion contexto) {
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
