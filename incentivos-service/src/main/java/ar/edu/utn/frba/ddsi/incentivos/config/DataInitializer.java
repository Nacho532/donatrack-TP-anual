package ar.edu.utn.frba.ddsi.incentivos.config;

import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.CompletitudMision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.DonacionesExitosasMision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.HabilDonadorMision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.RachaMision;
import ar.edu.utn.frba.ddsi.incentivos.repositories.CategoriaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Carga las tres categorías del TP con sus misiones la primera vez que arranca el servicio (con la base
 * vacía). Si ya hay categorías no toca nada: los donantes apuntan a ellas.
 *
 * <p>Corre apenas se crean los beans y antes de que arranquen los listeners de RabbitMQ: si había
 * eventos esperando en la cola, cuando se procesan las categorías ya existen.</p>
 */
@Component
public class DataInitializer implements SmartInitializingSingleton {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoriaRepository categoriaRepository;

    public DataInitializer(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public void afterSingletonsInstantiated() {
        if (categoriaRepository.count() > 0) {
            return;
        }
        categoriaRepository.saveAll(List.of(
                new Categoria(1, "Colaborador", List.of(
                        new Mision("Hábil Donador", new HabilDonadorMision(5)),
                        new Mision("Completitud Básica", new CompletitudMision(2)))),
                new Categoria(2, "Sostenedor", List.of(
                        new Mision("Racha Sostenida", new RachaMision(3)),
                        new Mision("Donaciones Exitosas", new DonacionesExitosasMision(3)),
                        new Mision("Completitud Avanzada", new CompletitudMision(4)))),
                new Categoria(3, "Transformador", List.of(
                        new Mision("Gran Donador", new HabilDonadorMision(20)),
                        new Mision("Impacto Comprobado", new DonacionesExitosasMision(10)),
                        new Mision("Racha Élite", new RachaMision(6))))));
        log.info("Categorías y misiones iniciales cargadas");
    }
}
