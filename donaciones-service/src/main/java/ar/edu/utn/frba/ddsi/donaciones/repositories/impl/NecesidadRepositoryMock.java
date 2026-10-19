package ar.edu.utn.frba.ddsi.donaciones.repositories.impl;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.EstadoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import ar.edu.utn.frba.ddsi.donaciones.repositories.NecesidadRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida.UNIDADES;
/*
@Repository
public class NecesidadRepositoryMock implements NecesidadRepository {
    private final List<Necesidad> tablaNecesidades = new ArrayList<>();

    public NecesidadRepositoryMock() {
        EntidadBeneficiaria comedor = new EntidadBeneficiaria(1L, "Comedor Bueno", "Av. Corrientes 1232", "1122334455", List.of(), List.of(), List.of());
        EntidadBeneficiaria hogar = new EntidadBeneficiaria(2L, "Hogar de Niños", "Av. Rivadavia 2000", "1199668855", List.of(), List.of(), List.of());

        Subcategoria fideos = new Subcategoria("Fideos", "Paquete de fideos de tipo Tallarin");
        Subcategoria sillas = new Subcategoria("Sillas de Madera", "Sillas de madera para aulas");

        Cantidad cantRequeridaFideos = new Cantidad(new BigDecimal("100.0"), UNIDADES);
        Cantidad cantRecibidaFideos = new Cantidad(new BigDecimal("0.0"), UNIDADES);

        Cantidad cantRequeridaSillas = new Cantidad(new BigDecimal("30.0"), UNIDADES);
        Cantidad cantRecibidaSillas = new Cantidad(new BigDecimal("5.0"), UNIDADES);

        tablaNecesidades.add(new Necesidad(
                1l,
                comedor,
                fideos,
                "Necesitamos fideos para guiso",
                cantRequeridaFideos,
                cantRecibidaFideos,
                TipoNecesidad.RECURRENTE,
                LocalDateTime.now(),
                LocalDateTime.now().plusMonths(1),
                EstadoNecesidad.PENDIENTE
        ));
        tablaNecesidades.add(new Necesidad(
                2L,
                hogar,
                sillas,
                "Reponer mobiliario roto tras la inundación del aula",
                cantRequeridaSillas,
                cantRecibidaSillas,
                TipoNecesidad.EXTRAORDINARIA,
                LocalDateTime.now(),
                null,
                EstadoNecesidad.PENDIENTE
        ));

    }

    @Override
    public List<Necesidad> findAll() {
        return this.tablaNecesidades;
    }

    @Override
    public Optional<Necesidad> findById(Long id) {
        return this.tablaNecesidades.stream()
                .filter(n -> n.getId().equals(id))
                .findFirst();
    }
    @Override
    public void guardar(Necesidad necesidad) {
        this.tablaNecesidades.add(necesidad);
    }

    @Override
    public List<Necesidad> findBySubcategoriaNombre(String nombreSubcategoria) {
        return this.tablaNecesidades.stream()
                .filter(n -> n.getSubcategoria().getNombre().equalsIgnoreCase(nombreSubcategoria))
                .toList();
    }

}
*/