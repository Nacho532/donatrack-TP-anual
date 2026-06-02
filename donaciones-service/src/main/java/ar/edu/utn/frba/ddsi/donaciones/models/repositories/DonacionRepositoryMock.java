package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

/*
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionIndependiente;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.repositories.DonacionRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida.UNIDADES;


@Repository
@Primary
public class DonacionRepositoryMock implements DonacionRepository {

    private final Map<Long, Donacion> tablaDonaciones = new HashMap<>();

    public DonacionRepositoryMock() {
        Donacion fideos = new Donacion();
        fideos.setId(1L);
        fideos.setDescripcion("Paquete de Fideos Matarazzo");
        fideos.setSubcategoria(new Subcategoria("Fideos", "Paquete de fideos de tipo Tallarin"));
        fideos.setCantidad(new Cantidad(new BigDecimal("50.0"), UNIDADES));
        fideos.setEstado(EstadoDonacion.EN_DEPOSITO);

        tablaDonaciones.put(fideos.getId(), fideos);
        Donacion sillas = new Donacion();
        sillas.setId(2L);
        sillas.setDescripcion("Sillas de pino");
        sillas.setSubcategoria(new Subcategoria("Sillas de Madera", ""));
        sillas.setCantidad(new Cantidad(new BigDecimal("10.0"), UNIDADES));
        sillas.setEstado(EstadoDonacion.EN_DEPOSITO);
        tablaDonaciones.put(sillas.getId(), sillas);
    }

    @Override
    public Map<Long, Long> countDonacionesEntregadasPorEntidadDesde(LocalDateTime desde) {
        return Map.of(1L, 2L);
    }

    @Override
    public List<DonacionIndependiente> findByEstado(EstadoDonacion estado) {
        return List.of();
    }



    @Override
    public Optional<DonacionIndependiente> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public DonacionIndependiente save(DonacionIndependiente donacionIndependiente) {
        return null;
    }

    @Override
    public void delete(DonacionIndependiente donacionIndependiente) {

    }

    @Override
    public List<DonacionIndependiente> findAll() {
        return List.of();
    }
}
*/