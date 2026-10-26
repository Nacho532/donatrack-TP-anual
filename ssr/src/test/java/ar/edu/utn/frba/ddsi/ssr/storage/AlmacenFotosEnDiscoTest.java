package ar.edu.utn.frba.ddsi.ssr.storage;

import ar.edu.utn.frba.ddsi.ssr.exceptions.FotoInvalidaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Validación, limpieza de metadatos y lectura segura de las fotos guardadas en disco. */
class AlmacenFotosEnDiscoTest {

    private static final long CINCO_MB = 5L * 1024 * 1024;

    @TempDir
    Path directorio;

    private AlmacenFotosEnDisco almacen;

    @BeforeEach
    void crearAlmacen() {
        almacen = new AlmacenFotosEnDisco(directorio.toString(), CINCO_MB, 40_000_000);
    }

    // ------------------------------------------------------------ guardar y leer

    @Test
    void guardaUnJpgConIdUuidYNombreOriginalSinCarpetas() throws Exception {
        FotoGuardada foto = almacen.guardar(archivo(imagen("jpg", 300, 200), "C:\\fotos\\leche.jpg"));

        assertTrue(foto.id().matches("[0-9a-f-]{36}\\.jpg"));
        assertEquals("leche.jpg", foto.nombre());
        assertTrue(Files.exists(directorio.resolve(foto.id())));
        assertEquals(MediaType.IMAGE_JPEG, almacen.leer(foto.id()).orElseThrow().tipo());
    }

    @Test
    void guardaUnPng() throws Exception {
        FotoGuardada foto = almacen.guardar(archivo(imagen("png", 50, 40), "caja.png"));

        assertTrue(foto.id().endsWith(".png"));
        assertEquals(MediaType.IMAGE_PNG, almacen.leer(foto.id()).orElseThrow().tipo());
    }

    // ------------------------------------------------------------ rechazos

    @Test
    void rechazaUnTextoRenombradoAJpg() {
        assertThrows(FotoInvalidaException.class,
                () -> almacen.guardar(archivo("hola mundo".getBytes(StandardCharsets.UTF_8), "foto.jpg")));
    }

    @Test
    void rechazaSvgPorquePuedeTraerJavaScript() {
        byte[] svg = "<svg xmlns='http://www.w3.org/2000/svg'><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8);
        assertThrows(FotoInvalidaException.class, () -> almacen.guardar(archivo(svg, "dibujo.svg")));
    }

    @Test
    void rechazaUnArchivoVacio() {
        assertThrows(FotoInvalidaException.class, () -> almacen.guardar(archivo(new byte[0], "vacia.jpg")));
    }

    @Test
    void rechazaUnaFotoMasPesadaQueElLimite() throws Exception {
        AlmacenFotosEnDisco chico = new AlmacenFotosEnDisco(directorio.toString(), 1000, 40_000_000);
        assertThrows(FotoInvalidaException.class, () -> chico.guardar(archivo(imagen("jpg", 300, 200), "grande.jpg")));
    }

    @Test
    void rechazaUnaFotoConDemasiadosPixelesAntesDeAbrirla() throws Exception {
        AlmacenFotosEnDisco pocosPixeles = new AlmacenFotosEnDisco(directorio.toString(), CINCO_MB, 10_000);
        assertThrows(FotoInvalidaException.class, () -> pocosPixeles.guardar(archivo(imagen("png", 300, 200), "enorme.png")));
    }

    @Test
    void rechazaUnJpgDanado() throws Exception {
        byte[] cortado = Arrays.copyOf(imagen("jpg", 100, 100), 40);
        assertThrows(FotoInvalidaException.class, () -> almacen.guardar(archivo(cortado, "rota.jpg")));
    }

    // ------------------------------------------------------------ lectura segura

    @Test
    void noLeeIdsConOtroFormatoNiInexistentes() {
        assertTrue(almacen.leer("../application.properties").isEmpty());
        assertTrue(almacen.leer("..%2Fapplication.properties").isEmpty());
        assertTrue(almacen.leer("00000000-0000-0000-0000-000000000000.jpg").isEmpty());
        assertTrue(almacen.leer(null).isEmpty());
    }

    // ------------------------------------------------------------ metadatos y orientación

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 6, 8})
    void quitaElExifConUbicacionYEnderezaLaFoto(int orientacion) throws Exception {
        // Imagen de 300x200 con la mitad izquierda roja, más un EXIF con orientación y un texto "GPS" de marca
        byte[] original = conExif(imagen("jpg", 300, 200), orientacion);
        assertTrue(texto(original).contains("GPSLAT"));

        FotoGuardada foto = almacen.guardar(archivo(original, "celular.jpg"));
        byte[] guardada = Files.readAllBytes(directorio.resolve(foto.id()));

        assertFalse(texto(guardada).contains("Exif"));
        assertFalse(texto(guardada).contains("GPSLAT"));

        BufferedImage resultado = ImageIO.read(new ByteArrayInputStream(guardada));
        boolean girada = orientacion == 6 || orientacion == 8;
        assertEquals(girada ? 200 : 300, resultado.getWidth());
        assertEquals(girada ? 300 : 200, resultado.getHeight());
        switch (orientacion) {
            case 1 -> assertTrue(esRojo(resultado, 10, 100) && !esRojo(resultado, 290, 100));  // izquierda
            case 3 -> assertTrue(esRojo(resultado, 290, 100) && !esRojo(resultado, 10, 100));  // 180°: derecha
            case 6 -> assertTrue(esRojo(resultado, 100, 10) && !esRojo(resultado, 100, 290));  // 90° horario: arriba
            default -> assertTrue(esRojo(resultado, 100, 290) && !esRojo(resultado, 100, 10)); // 90° antihorario: abajo
        }
    }

    // ------------------------------------------------------------ auxiliares

    private static MockMultipartFile archivo(byte[] contenido, String nombre) {
        return new MockMultipartFile("archivo", nombre, "image/jpeg", contenido);
    }

    /** Imagen con la mitad izquierda roja. */
    private static byte[] imagen(String formato, int ancho, int alto) throws Exception {
        int tipo = "png".equals(formato) ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage imagen = new BufferedImage(ancho, alto, tipo);
        Graphics2D g = imagen.createGraphics();
        g.setColor(Color.RED);
        g.fillRect(0, 0, ancho / 2, alto);
        g.dispose();
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ImageIO.write(imagen, formato, salida);
        return salida.toByteArray();
    }

    /** Inserta un segmento APP1 "Exif" (TIFF big-endian) con la orientación dada y un texto que simula el GPS. */
    private static byte[] conExif(byte[] jpeg, int orientacion) {
        byte[] tiff = {'M', 'M', 0, 42, 0, 0, 0, 8,
                0, 1,                                        // 1 entrada
                0x01, 0x12, 0, 3, 0, 0, 0, 1, 0, (byte) orientacion, 0, 0,
                0, 0, 0, 0};                                 // sin más directorios
        byte[] marca = "GPSLAT-34.6".getBytes(StandardCharsets.US_ASCII);
        int largo = 2 + 6 + tiff.length + marca.length;
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        salida.write(0xFF);
        salida.write(0xD8);
        salida.write(0xFF);
        salida.write(0xE1);
        salida.write(largo >> 8);
        salida.write(largo & 0xFF);
        salida.writeBytes("Exif\0\0".getBytes(StandardCharsets.US_ASCII));
        salida.writeBytes(tiff);
        salida.writeBytes(marca);
        salida.write(jpeg, 2, jpeg.length - 2);
        return salida.toByteArray();
    }

    private static boolean esRojo(BufferedImage imagen, int x, int y) {
        int color = imagen.getRGB(x, y);
        return ((color >> 16) & 0xFF) > 200 && ((color >> 8) & 0xFF) < 60;
    }

    private static String texto(byte[] bytes) {
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }
}
