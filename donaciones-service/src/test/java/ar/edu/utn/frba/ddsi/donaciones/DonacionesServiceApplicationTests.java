package ar.edu.utn.frba.ddsi.donaciones;

import ar.edu.utn.frba.ddsi.common.domain.MedioDeContacto;
import ar.edu.utn.frba.ddsi.common.domain.TipoMedioDeContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoEntidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.Enums.TipoPersona;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.services.ProcesadorCVService;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.utils.Representante;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class DonacionesServiceApplicationTests {
    @Test
    void testPersonaJuridica(){
        PersonaDonante personaJuridica = new PersonaDonante(
                1,
                "juan@gmail.com",
                null,
                null,
                null,
                null,
                "Cuchuflito SA",
                TipoPersona.JURIDICA,
                TipoEntidad.ONG,
                "Hoteleria",
                "30-12345678-9"
        );

        // Validar que se creó correctamente
        assertNotNull(personaJuridica);
        assertEquals("Cuchuflito SA", personaJuridica.getRazonSocial());
        assertEquals(TipoPersona.JURIDICA, personaJuridica.getTipoPersona());

        assertTrue(personaJuridica.getRepresentantes().isEmpty());

        //System.out.println(personaJuridica.getRepresentantes());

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

        MedioDeContacto medio = new MedioDeContacto(
            TipoMedioDeContacto.EMAIL,
            "lampone@gmail.com"
        );

        assertTrue(personaJuridica.getMediosDeContacto().isEmpty());
        personaJuridica.agregarMedio(medio);

        assertEquals(1, personaJuridica.getMediosDeContacto().size());


    }

    @Test
    void testPersonaHumana(){
        PersonaDonante personaHumana = new PersonaDonante(
                1,
                "juan@gmail.com",
                "Antonio Ramirez",
                LocalDate.of(1990, 5, 15),
                "San Martin 2563",
                Genero.INDEFINIDO,
                null,
                TipoPersona.HUMANA,
                null,
                null,
                "12345678"
        );

        // Validar que se creó correctamente
        assertNotNull(personaHumana);
        assertEquals("Antonio Ramirez",personaHumana.getNombre());
        assertEquals(TipoPersona.HUMANA, personaHumana.getTipoPersona());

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
        assertNotNull(primero.getCorreoElectronico());
        assertEquals("Ana Navarro", primero.getNombre());
        assertEquals("28456905", primero.getDocumento());
        assertEquals("ananavarro3658@yahoo.com", primero.getCorreoElectronico());
        List<MedioDeContacto> contacto = primero.getMediosDeContacto();
        assertEquals("+54 11 5181-9600", contacto.getFirst().getContacto());
        assertEquals(TipoMedioDeContacto.TELEFONO, contacto.getFirst().getMedio());
        assertEquals(20000, resultado.size());
    }
}


