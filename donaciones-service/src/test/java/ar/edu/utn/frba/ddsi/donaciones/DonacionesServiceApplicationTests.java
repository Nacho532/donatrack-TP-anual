package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.MedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.EstadoBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacionesIndependientes.DonacionesIndependientes;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoEntidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Cantidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.UnidadMedida;
import ar.edu.utn.frba.ddsi.donaciones.models.services.ProcesadorCVService;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.services.SegmentadorDonacionesService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class DonacionesServiceApplicationTests {

    @Test
    void testPersonaJuridica() {
        MedioDeContacto medioPredeterminado = new MedioDeContacto(
            TipoMedioDeContacto.EMAIL, "contacto@cuchuflito.com"
        );

        PersonaDonante personaJuridica = new PersonaDonante(
            1,
            null,                          // nombre (no aplica para jurídica)
            null,                          // fechaDeNacimiento
            "30-12345678-9",
            null,                          // direccion
            null,                          // genero
            "Cuchuflito SA",               // razonSocial
            TipoPersona.JURIDICA,
            TipoEntidad.ONG,
            "Hoteleria",
            medioPredeterminado
        );

        assertNotNull(personaJuridica);
        assertEquals("Cuchuflito SA", personaJuridica.getRazonSocial());
        assertEquals(TipoPersona.JURIDICA, personaJuridica.getTipoPersona());
        assertEquals("30-12345678-9", personaJuridica.getDocumento());

        assertTrue(personaJuridica.getRepresentantes().isEmpty());

        Representante representante1 = new Representante(
            "Aberto Gutierrez",
            "juancho@gmail.com"
        );

        Representante representante2 = new Representante(
            "Mariela Arroz",
            "mariela@gmail.com"
        );

        personaJuridica.agregarRepresentante(representante1);
        personaJuridica.agregarRepresentante(representante2);

        assertEquals(2, personaJuridica.getRepresentantes().size());

        // El medioPredeterminado ya está en la lista de medios
        assertEquals(1, personaJuridica.getMediosDeContacto().size());

        // Agregar un medio adicional
        MedioDeContacto medioAdicional = new MedioDeContacto(
            TipoMedioDeContacto.TELEFONO, "+5411555555"
        );
        personaJuridica.agregarMedio(medioAdicional);

        assertEquals(2, personaJuridica.getMediosDeContacto().size());

        // El predeterminado sigue siendo el email original
        assertEquals("contacto@cuchuflito.com",
            personaJuridica.getMedioPredeterminado().getContacto());
    }

    @Test
    void testPersonaHumana() {
        MedioDeContacto medioPredeterminado = new MedioDeContacto(
            TipoMedioDeContacto.EMAIL, "juan@gmail.com"
        );

        PersonaDonante personaHumana = new PersonaDonante(
            1,
            "Antonio Ramirez",
            LocalDate.of(1990, 5, 15),
            "12345678",
            "San Martin 2563",
            Genero.INDEFINIDO,
            null,                          // razonSocial (no aplica para humana)
            TipoPersona.HUMANA,
            null,                          // tipoEntidad (no aplica para humana)
            null,                          // rubro (no aplica para humana)
            medioPredeterminado
        );

        assertNotNull(personaHumana);
        assertEquals("Antonio Ramirez", personaHumana.getNombre());
        assertEquals(TipoPersona.HUMANA, personaHumana.getTipoPersona());
        assertEquals("12345678", personaHumana.getDocumento());
        assertEquals("juan@gmail.com", personaHumana.getMedioPredeterminado().getContacto());
    }

    @Test
    void deberiaProcesarCSVDesdeArchivo() {
        InputStream input = getClass()
            .getClassLoader()
            .getResourceAsStream("donantes.csv");
        assertNotNull(input, "No se pudo cargar el archivo CSV");

        ProcesadorCVService service = new ProcesadorCVService();
        List<PersonaDonante> resultado = service.procesar(input);

        assertFalse(resultado.isEmpty());

        PersonaDonante primero = resultado.getFirst();
        assertNotNull(primero.getTipoPersona());
        assertEquals("Ana Navarro", primero.getNombre());
        assertEquals("28456905", primero.getDocumento());

        // El correo ahora es el medioPredeterminado
        assertEquals("ananavarro3658@yahoo.com",
            primero.getMedioPredeterminado().getContacto());

        // El teléfono sigue como medio adicional en la lista
        List<MedioDeContacto> todosLosMedios = primero.getMediosDeContacto();
        List<MedioDeContacto> telefonos = primero.obtenerTodosMedioPorTipo(TipoMedioDeContacto.TELEFONO);
        assertFalse(telefonos.isEmpty());
        assertEquals("+54 11 5181-9600", telefonos.getFirst().getContacto());
        assertEquals(TipoMedioDeContacto.TELEFONO, telefonos.getFirst().getMedio());

        assertEquals(20000, resultado.size());
    }

    @Test
    void agregarDonacion() {
        MedioDeContacto medioPredeterminado = new MedioDeContacto(
            TipoMedioDeContacto.EMAIL, "juan@gmail.com"
        );

        PersonaDonante juan = new PersonaDonante(
            1,
            "Antonio Ramirez",
            LocalDate.of(1990, 5, 15),
            "12345678",
            "San Martin 2563",
            Genero.INDEFINIDO,
            null,
            TipoPersona.HUMANA,
            null,
            null,
            medioPredeterminado
        );

        Categoria categoriaAlimentos = new Categoria(
            "Alimentos",
            "Bienes alimenticios",
            false
        );

        Subcategoria arroz = new Subcategoria("Arroz", "");
        Subcategoria mani = new Subcategoria("Mani", "");
        categoriaAlimentos.agregarSubcategoria(arroz);
        categoriaAlimentos.agregarSubcategoria(mani);

        Bien bien1 = new Bien(
            "Arroz integral",
            new Cantidad(new BigDecimal("10"), UnidadMedida.KILOGRAMOS),
            arroz,
            false,
            LocalDate.of(2027, 12, 31),
            null
        );

        Bien bien2 = new Bien(
            "Arroz blanco",
            new Cantidad(new BigDecimal("10"), UnidadMedida.KILOGRAMOS),
            mani,
            false,
            LocalDate.of(2027, 12, 31),
            null
        );

        List<Bien> bienes = Arrays.asList(bien1, bien2);

        SegmentadorDonacionesService segmentador = new SegmentadorDonacionesService();
        List<Donacion> donaciones = segmentador.segmentar(bienes);

        for (int i = 0; i < donaciones.size(); i++) {
            Donacion don = donaciones.get(i);
            System.out.println("=== Donación " + (i + 1) + " ===");
            System.out.println("Subcategoría: " + don.getSubcategoria().getNombre());
            System.out.println("Estado: " + don.getEstado());
            System.out.println("Fecha Registro: " + don.getFechaRegistro());
            System.out.println();
        }

        DonacionesIndependientes donacionesIndep = new DonacionesIndependientes();
        donacionesIndep.setPersonaDonante(juan);
        donacionesIndep.setDescripcionGeneral("Donación de alimentos");
        donacionesIndep.setFechaRegistro(LocalDateTime.now());
    }

    @Test
    void agregarDonacionExtensa() {
        MedioDeContacto medioPredeterminado = new MedioDeContacto(
            TipoMedioDeContacto.EMAIL, "juan@gmail.com"
        );

        PersonaDonante juan = new PersonaDonante(
            1,
            "Antonio Ramirez",
            LocalDate.of(1990, 5, 15),
            "12345678",
            "San Martin 2563",
            Genero.INDEFINIDO,
            null,
            TipoPersona.HUMANA,
            null,
            null,
            medioPredeterminado
        );

        // Categoría Alimentos
        Categoria categoriaAlimentos = new Categoria(
            "Alimentos",
            "Bienes alimenticios",
            false
        );
        Subcategoria arroz = new Subcategoria("Arroz", "Arroz blanco e integral");
        Subcategoria mani = new Subcategoria("Maní", "Maní tostado");
        Subcategoria fideos = new Subcategoria("Fideos", "Fideos secos");
        categoriaAlimentos.agregarSubcategoria(arroz);
        categoriaAlimentos.agregarSubcategoria(mani);
        categoriaAlimentos.agregarSubcategoria(fideos);

        // Categoría Mobiliario
        Categoria categoriaMobiliario = new Categoria(
            "Mobiliario",
            "Muebles y mobiliario",
            true
        );
        Subcategoria sillas = new Subcategoria("Sillas", "Sillas de madera");
        Subcategoria mesas = new Subcategoria("Mesas", "Mesas rectangulares");
        categoriaMobiliario.agregarSubcategoria(sillas);
        categoriaMobiliario.agregarSubcategoria(mesas);

        // Categoría Vestimenta
        Categoria categoriaVestimenta = new Categoria(
            "Vestimenta",
            "Ropa y abrigos",
            true
        );
        Subcategoria camisetas = new Subcategoria("Camisetas", "Camisetas de algodón");
        Subcategoria abrigos = new Subcategoria("Abrigos", "Abrigos de invierno");
        categoriaVestimenta.agregarSubcategoria(camisetas);
        categoriaVestimenta.agregarSubcategoria(abrigos);

        // Bienes - Alimentos
        Bien bien1 = new Bien(
            "Arroz integral 5kg",
            new Cantidad(new BigDecimal("10"), UnidadMedida.KILOGRAMOS),
            arroz, true, LocalDate.of(2027, 12, 31), null
        );

        Bien bien2 = new Bien(
            "Arroz blanco 5kg",
            new Cantidad(new BigDecimal("10"), UnidadMedida.KILOGRAMOS),
            arroz, true, LocalDate.of(2027, 12, 31), null
        );

        Bien bien3 = new Bien(
            "Maní tostado",
            new Cantidad(new BigDecimal("5"), UnidadMedida.KILOGRAMOS),
            mani, false, null, null
        );

        Bien bien4 = new Bien(
            "Fideos finos",
            new Cantidad(new BigDecimal("15"), UnidadMedida.KILOGRAMOS),
            fideos, false, null, null
        );

        // Bienes - Mobiliario
        Bien bien5 = new Bien(
            "Sillas de madera nuevas",
            new Cantidad(new BigDecimal("5"), UnidadMedida.UNIDADES),
            sillas, false, null, EstadoBien.NUEVO
        );

        Bien bien6 = new Bien(
            "Sillas de madera usadas",
            new Cantidad(new BigDecimal("3"), UnidadMedida.UNIDADES),
            sillas, false, null, EstadoBien.USADO
        );

        Bien bien7 = new Bien(
            "Mesas rectangulares",
            new Cantidad(new BigDecimal("2"), UnidadMedida.UNIDADES),
            mesas, false, null, EstadoBien.NUEVO
        );

        // Bienes - Vestimenta
        Bien bien8 = new Bien(
            "Camisetas nuevas talla M",
            new Cantidad(new BigDecimal("20"), UnidadMedida.UNIDADES),
            camisetas, false, null, EstadoBien.NUEVO
        );

        Bien bien9 = new Bien(
            "Abrigos usados",
            new Cantidad(new BigDecimal("10"), UnidadMedida.UNIDADES),
            abrigos, false, null, EstadoBien.USADO
        );

        List<Bien> bienes = Arrays.asList(bien1, bien2, bien3, bien4, bien5, bien6, bien7, bien8, bien9);

        SegmentadorDonacionesService segmentador = new SegmentadorDonacionesService();
        List<Donacion> donaciones = segmentador.segmentar(bienes);

        for (int i = 0; i < donaciones.size(); i++) {
            Donacion don = donaciones.get(i);
            System.out.println("=== Donación " + (i + 1) + " ===");
            System.out.println("Subcategoría: " + don.getSubcategoria().getNombre());
            System.out.println("Cantidad: " + don.getCantidad().getValor() + " " + don.getCantidad().getUnidad());
            System.out.println("Estado: " + don.getEstado());
            System.out.println("Fecha Registro: " + don.getFechaRegistro());
            if (don.getFechaVencimiento() != null) {
                System.out.println("Fecha Vencimiento: " + don.getFechaVencimiento());
            }
            System.out.println();
        }

        DonacionesIndependientes donacionesIndep = new DonacionesIndependientes();
        donacionesIndep.setPersonaDonante(juan);
        donacionesIndep.setDescripcionGeneral("Donación completa: alimentos, mobiliario y vestimenta");
        donacionesIndep.setFechaRegistro(LocalDateTime.now());

        for (Donacion donacion : donaciones) {
            donacionesIndep.agregarDonacion(donacion);
        }

        System.out.println("\n=== DONACIONESINDEPENDIENTES ===");
        System.out.println("Donante: " + donacionesIndep.getPersonaDonante().getNombre());
        System.out.println("Descripción: " + donacionesIndep.getDescripcionGeneral());
        System.out.println("Total donaciones: " + donacionesIndep.obtenerConteo());

        assertEquals(8, donaciones.size());
    }
}