package ar.edu.utn.frba.ddsi.incentivos.config;

import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.CompletitudMision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.HabilDonadorMision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.RachaMision;
import ar.edu.utn.frba.ddsi.incentivos.repositories.CategoriaRepository;
import lombok.AllArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class DataInitializer implements ApplicationListener<ApplicationReadyEvent> {
    private CategoriaRepository categoriaRepository;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        // Misiones Colaborador
        Mision mision1 = new Mision(1L, "Hábil Donador", new HabilDonadorMision(5));
        Mision mision2 = new Mision(2L, "Completitud Básica", new CompletitudMision(2));

        // Misiones Sostenedor
        Mision mision3 = new Mision(3L, "Racha Sostenida", new RachaMision(3));
        Mision mision4 = new Mision(4L, "Completitud Avanzada", new CompletitudMision(4));

        // Misiones Transformador
        Mision mision5 = new Mision(5L, "Gran Donador", new HabilDonadorMision(20));
        Mision mision6 = new Mision(6L, "Racha Élite", new RachaMision(6));

        Categoria colaborador = new Categoria(1L, 1,"Colaborador", List.of(mision1, mision2));
        Categoria sostenedor = new Categoria(2L, 2, "Sostenedor", List.of(mision3, mision4));
        Categoria transformador = new Categoria(3L, 3,"Transformador", List.of(mision5, mision6));

        categoriaRepository.guardar(colaborador);
        categoriaRepository.guardar(sostenedor);
        categoriaRepository.guardar(transformador);
    }
}