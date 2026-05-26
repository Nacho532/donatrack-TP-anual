package ar.edu.utn.frba.ddsi.donaciones.models.services.asignacion;

import ar.edu.utn.frba.ddsi.donaciones.dto.ResultadoAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Enums.TipoNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepositoryMock;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepositoryMock;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PropuestaAsignacionRepositoryMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida.UNIDADES;
import static org.junit.jupiter.api.Assertions.*;

class AsignacionServiceTest {

    private AsignacionService asignacionService;
    private List<AlgoritmoAsignacion> algoritmos;

    @BeforeEach
    void setUp() {

        CompatibilidadSemantica compatibilidadSemantica = new CompatibilidadSemantica();

        ReflectionTestUtils.setField(compatibilidadSemantica, "pesoTextual", 0.40);
        ReflectionTestUtils.setField(compatibilidadSemantica, "pesoVolumen", 0.40);
        ReflectionTestUtils.setField(compatibilidadSemantica, "pesoTipo", 0.20);

        PrioridadSubAtendidos prioridadSubAtendidos = new PrioridadSubAtendidos(new DonacionRepositoryMock());
        ReflectionTestUtils.setField(prioridadSubAtendidos, "factorSuavizado", 0.1);

        this.algoritmos = List.of(compatibilidadSemantica, prioridadSubAtendidos);

        asignacionService = new AsignacionService(
                new NecesidadRepositoryMock(),
                this.algoritmos,
                new PropuestaAsignacionRepositoryMock()
        );
    }

    @Test
    void ejecutarAsignacion_conSubcategoriaCoincidente_deberiaGenerarInterseccion() {
        Donacion donacion = new Donacion();
        donacion.setId(1L);
        donacion.setDescripcion("Paquete de Fideos Matarazzo");
        donacion.setSubcategoria(new Subcategoria("Fideos", "Paquete de fideos de tipo Tallarin"));
        donacion.setCantidad(new Cantidad(new BigDecimal("50.0"), UNIDADES));

        ResultadoAsignacion resultado = asignacionService.ejecutar(donacion);

        assertTrue(resultado.isHuboInterseccion(), "Tiene que haber una interrsecion xq esta en los dos algoritmos");
        assertFalse(resultado.getInterseccion().isEmpty(), "La lista de intersección no debe estar vacía");
        assertEquals(1, resultado.getInterseccion().size(), "Tiene que encntrar 1 necesidad (Comedor Bueno)");
        assertEquals("Comedor Bueno", resultado.getInterseccion().get(0).getEntidad().getRazonSocial());
    }

    @Test
    void ejecutarAsignacion_conSubcategoriaInexistente_noDeberiaGenerarInterseccion() {
        Donacion donacion = new Donacion();
        donacion.setId(2L);
        donacion.setDescripcion("Remera");
        donacion.setSubcategoria(new Subcategoria("Ropa", "Remera talle L"));
        donacion.setCantidad(new Cantidad(new BigDecimal("1.0"), UNIDADES));


        ResultadoAsignacion resultado = asignacionService.ejecutar(donacion);


        assertFalse(resultado.isHuboInterseccion(), "No debería haber intersección");
        assertTrue(resultado.getInterseccion().isEmpty(), "La lista de intersección debe estar completamente vacía");
    }

    @Test
    void ejecutarAsignacion_conMasDe10Necesidades_deberiaRetornarSoloElTop10() {

        NecesidadRepositoryMock repoMockCargado = new NecesidadRepositoryMock();
        Subcategoria fideos = new Subcategoria("Fideos", "Paquete de fideos de tipo Tallarin");
        Cantidad cantRequerida = new Cantidad(new BigDecimal("10.0"), UNIDADES);
        Cantidad cantRecibida = new Cantidad(new BigDecimal("0.0"), UNIDADES);


        for (long i = 3; i <= 14; i++) {
            EntidadBeneficiaria comedorExtra = new EntidadBeneficiaria(i, "Comedor " + i, "Calle 123", "111", List.of(), List.of(), List.of());
            Necesidad necesidadExtra = new Necesidad(i, comedorExtra, fideos, "Necesitamos fideos urgentes", cantRequerida, cantRecibida, null, null, null, null);
            repoMockCargado.guardar(necesidadExtra);
        }

        AsignacionService asignacionService1 = new AsignacionService(
                repoMockCargado,
                this.algoritmos,
                new PropuestaAsignacionRepositoryMock()
        );

        Donacion donacionFideos = new Donacion();
        donacionFideos.setId(100L);
        donacionFideos.setDescripcion("Cargamento de Fideos");
        donacionFideos.setSubcategoria(fideos);
        donacionFideos.setCantidad(new Cantidad(new BigDecimal("500.0"), UNIDADES));


        ResultadoAsignacion resultado = asignacionService1.ejecutar(donacionFideos);

        assertFalse(resultado.getResultadosPorAlgoritmo().isEmpty(), "Debería haber resultados de los algoritmos");

        for (List<Necesidad> rankingAlgoritmo : resultado.getResultadosPorAlgoritmo()) {
            assertEquals(10, rankingAlgoritmo.size(), "El algoritmo debería cortar el ranking en 10 elementos, aunque haya más de 10 en la base de datos");
        }
    }
    @Test
    void ejecutarAsignacion_comprobarOrdenamientoYFiltroDeInterseccion() {
        NecesidadRepositoryMock repoNecesidades = new NecesidadRepositoryMock();
        Subcategoria fideos = new Subcategoria("Fideos", "Paquete");

        for (long i = 1; i <= 11; i++) {
            EntidadBeneficiaria entidad = new EntidadBeneficiaria(i, "Comedor " + i, "", "", List.of(), List.of(), List.of());
            Necesidad n = new Necesidad(i, entidad, fideos, "Fideos variados", new Cantidad(new BigDecimal("10.0"), UNIDADES), new Cantidad(new BigDecimal("0.0"), UNIDADES), TipoNecesidad.RECURRENTE, null, null, null);
            repoNecesidades.guardar(n);
        }

        EntidadBeneficiaria entidad2 = new EntidadBeneficiaria(99L, "Hogar", "", "", List.of(), List.of(), List.of());
        Necesidad n2 = new Necesidad(99L, entidad2, fideos, "Fideos Tallarines", new Cantidad(new BigDecimal("50.0"), UNIDADES), new Cantidad(new BigDecimal("0.0"), UNIDADES), TipoNecesidad.EXTRAORDINARIA, null, null, null);
        repoNecesidades.guardar(n2);

        DonacionRepository mock = new DonacionRepository() {
            @Override
            public Map<Long, Long> countDonacionesEntregadasPorEntidadDesde(LocalDateTime desde) {
                return Map.of(99L, 500L);
            }
            @Override public List<Donacion> findByEstado(EstadoDonacion estado) { return List.of(); }
            @Override public Optional<Donacion> findById(Long id) { return Optional.empty(); }
        };

        PrioridadSubAtendidos subAtendidos = new PrioridadSubAtendidos(mock);
        ReflectionTestUtils.setField(subAtendidos, "factorSuavizado", 0.1);

        List<AlgoritmoAsignacion> algoritmosParaEsteTest = List.of(this.algoritmos.get(0), subAtendidos);

        AsignacionService servicioPrueba = new AsignacionService(
                repoNecesidades,
                algoritmosParaEsteTest,
                new PropuestaAsignacionRepositoryMock()
        );

        Donacion donacion = new Donacion();
        donacion.setId(100L);
        donacion.setDescripcion("Fideos Tallarines");
        donacion.setSubcategoria(fideos);
        donacion.setCantidad(new Cantidad(new BigDecimal("50.0"), UNIDADES));

        ResultadoAsignacion resultado = servicioPrueba.ejecutar(donacion);

        List<Necesidad> topSemantico = resultado.getResultadosPorAlgoritmo().get(0);
        List<Necesidad> topSubAtendidos = resultado.getResultadosPorAlgoritmo().get(1);

        assertEquals(99L, topSemantico.get(0).getId(), "Ordenamiento fallido: La Infiltrada debería estar en el Puesto 1 de Semántica");

        boolean existeEnSubAtendidos = topSubAtendidos.stream().anyMatch(n -> n.getId().equals(99L));
        assertFalse(existeEnSubAtendidos, "Filtro fallido: La Infiltrada se coló en el Top 10 de Subatendidos y no debería");

        boolean sobrevivioInterseccion = resultado.getInterseccion().stream().anyMatch(n -> n.getId().equals(99L));
        assertFalse(sobrevivioInterseccion, "Intersección fallida: La Infiltrada llegó al resultado final");
    }
}