package ar.edu.utn.frba.ddsi.ssr.storage;

import ar.edu.utn.frba.ddsi.ssr.exceptions.FotoInvalidaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Guarda las fotos en una carpeta del disco ({@code ssr.fotos.directorio}). En producción esa carpeta es un
 * volumen persistente; en la entrega 6 se puede reemplazar por almacenamiento en la nube implementando
 * {@link AlmacenFotos}.
 *
 * <p>Al guardar, en este orden: controla el tamaño, detecta el tipo real por los primeros bytes (solo JPG y PNG),
 * controla las dimensiones antes de abrir la imagen, la endereza según la orientación de la cámara y la vuelve a
 * codificar. Recodificarla elimina los metadatos (entre ellos la ubicación GPS) y cualquier contenido escondido
 * en el archivo. El nombre en disco es un UUID que genera el servidor.</p>
 */
@Component
public class AlmacenFotosEnDisco implements AlmacenFotos {

    /** Formato de los ids que genera este almacenamiento: UUID + extensión. Nada más se puede leer. */
    private static final Pattern ID_VALIDO =
            Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png)$");
    private static final float CALIDAD_JPEG = 0.9f;
    private static final int MAX_NOMBRE = 255;

    private enum Formato {
        JPEG("jpg", "jpeg", MediaType.IMAGE_JPEG),
        PNG("png", "png", MediaType.IMAGE_PNG);

        final String extension;
        final String nombreImageIO;
        final MediaType tipo;

        Formato(String extension, String nombreImageIO, MediaType tipo) {
            this.extension = extension;
            this.nombreImageIO = nombreImageIO;
            this.tipo = tipo;
        }
    }

    private final Path directorio;
    private final long maxBytes;
    private final long maxPixeles;

    public AlmacenFotosEnDisco(@Value("${ssr.fotos.directorio}") String directorio,
                               @Value("${ssr.fotos.max-bytes}") long maxBytes,
                               @Value("${ssr.fotos.max-pixeles}") long maxPixeles) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
        this.maxBytes = maxBytes;
        this.maxPixeles = maxPixeles;
    }

    @Override
    public FotoGuardada guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new FotoInvalidaException("Elegí una foto.");
        }
        if (archivo.getSize() > maxBytes) {
            throw new FotoInvalidaException("La foto pesa más de " + megas(maxBytes) + " MB. Subí una más liviana.");
        }

        byte[] datos;
        try {
            datos = archivo.getBytes();
        } catch (IOException e) {
            throw new FotoInvalidaException("No pudimos leer la foto. Probá de nuevo.", e);
        }

        Formato formato = detectarFormato(datos);
        BufferedImage imagen = leerImagen(datos);
        if (formato == Formato.JPEG) {
            imagen = enderezar(imagen, orientacionExif(datos));
        }
        byte[] limpia = codificar(imagen, formato);

        String id = UUID.randomUUID() + "." + formato.extension;
        try {
            Files.createDirectories(directorio);
            Files.write(directorio.resolve(id), limpia, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la foto en " + directorio, e);
        }
        return new FotoGuardada(id, nombreParaMostrar(archivo.getOriginalFilename(), formato));
    }

    @Override
    public Optional<FotoAlmacenada> leer(String id) {
        if (id == null || !ID_VALIDO.matcher(id).matches()) {
            return Optional.empty();
        }
        Path archivo = directorio.resolve(id);
        if (!Files.isRegularFile(archivo)) {
            return Optional.empty();
        }
        MediaType tipo = id.endsWith(".png") ? Formato.PNG.tipo : Formato.JPEG.tipo;
        return Optional.of(new FotoAlmacenada(new FileSystemResource(archivo), tipo));
    }

    // ---------------------------------------------------------------- validación

    /** Tipo real por la "firma" del archivo; la extensión y el Content-Type los manda el navegador y no se usan. */
    private static Formato detectarFormato(byte[] d) {
        if (d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF) {
            return Formato.JPEG;
        }
        if (d.length > 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G'
                && d[4] == 0x0D && d[5] == 0x0A && d[6] == 0x1A && d[7] == 0x0A) {
            return Formato.PNG;
        }
        throw new FotoInvalidaException("La foto tiene que ser JPG o PNG.");
    }

    /** Lee ancho y alto del encabezado y recién si están dentro del límite decodifica la imagen. */
    private BufferedImage leerImagen(byte[] datos) {
        try (ImageInputStream entrada = ImageIO.createImageInputStream(new ByteArrayInputStream(datos))) {
            Iterator<ImageReader> lectores = ImageIO.getImageReaders(entrada);
            if (!lectores.hasNext()) {
                throw new FotoInvalidaException("No pudimos leer la foto. Probá con otra.");
            }
            ImageReader lector = lectores.next();
            try {
                lector.setInput(entrada, true, true);
                long pixeles = (long) lector.getWidth(0) * lector.getHeight(0);
                if (pixeles > maxPixeles) {
                    throw new FotoInvalidaException("La foto es demasiado grande (más de "
                            + (maxPixeles / 1_000_000) + " megapíxeles). Achicala y probá de nuevo.");
                }
                return lector.read(0);
            } finally {
                lector.dispose();
            }
        } catch (IOException | RuntimeException e) {
            if (e instanceof FotoInvalidaException invalida) {
                throw invalida;
            }
            // Archivo dañado o variante que Java no sabe leer (por ejemplo, JPEG en CMYK)
            throw new FotoInvalidaException("No pudimos leer la foto. Probá con otra o guardala de nuevo como JPG.", e);
        }
    }

    // ---------------------------------------------------------------- orientación

    /**
     * Orientación de la cámara (etiqueta EXIF 0x0112, valores 1 a 8). Las fotos de celular suelen guardarse
     * "acostadas" con esta etiqueta; como al recodificar se pierde, hay que aplicarla antes. Devuelve 1 (normal)
     * si no la encuentra o el EXIF está mal formado.
     */
    static int orientacionExif(byte[] d) {
        try {
            int i = 2; // después de FF D8
            while (i + 4 <= d.length && (d[i] & 0xFF) == 0xFF) {
                int marcador = d[i + 1] & 0xFF;
                if (marcador == 0xDA || marcador == 0xD9) {
                    return 1; // empieza la imagen: no hay más metadatos
                }
                int largo = ((d[i + 2] & 0xFF) << 8) | (d[i + 3] & 0xFF);
                int inicio = i + 4;
                if (marcador == 0xE1 && largo >= 8 && inicio + 6 <= d.length
                        && d[inicio] == 'E' && d[inicio + 1] == 'x' && d[inicio + 2] == 'i' && d[inicio + 3] == 'f') {
                    return orientacionTiff(d, inicio + 6, Math.min(d.length, i + 2 + largo));
                }
                i += 2 + largo;
            }
        } catch (RuntimeException e) {
            // EXIF mal formado: se deja como está
        }
        return 1;
    }

    private static int orientacionTiff(byte[] d, int tiff, int fin) {
        boolean intel = d[tiff] == 'I' && d[tiff + 1] == 'I';
        int ifd = tiff + leer32(d, tiff + 4, intel);
        int entradas = leer16(d, ifd, intel);
        for (int k = 0; k < entradas; k++) {
            int entrada = ifd + 2 + k * 12;
            if (entrada + 12 > fin) {
                break;
            }
            if (leer16(d, entrada, intel) == 0x0112) {
                int valor = leer16(d, entrada + 8, intel);
                return valor >= 1 && valor <= 8 ? valor : 1;
            }
        }
        return 1;
    }

    private static int leer16(byte[] d, int p, boolean intel) {
        return intel ? (d[p] & 0xFF) | ((d[p + 1] & 0xFF) << 8)
                : ((d[p] & 0xFF) << 8) | (d[p + 1] & 0xFF);
    }

    private static int leer32(byte[] d, int p, boolean intel) {
        return intel ? leer16(d, p, true) | (leer16(d, p + 2, true) << 16)
                : (leer16(d, p, false) << 16) | leer16(d, p + 2, false);
    }

    /** Aplica la orientación: espejos y giros de 90°, 180° y 270°. */
    private static BufferedImage enderezar(BufferedImage img, int orientacion) {
        if (orientacion < 2 || orientacion > 8) {
            return img;
        }
        int w = img.getWidth();
        int h = img.getHeight();
        // x' = m00·x + m01·y + m02 ; y' = m10·x + m11·y + m12  (constructor: m00, m10, m01, m11, m02, m12)
        AffineTransform t = switch (orientacion) {
            case 2 -> new AffineTransform(-1, 0, 0, 1, w, 0);  // espejo horizontal
            case 3 -> new AffineTransform(-1, 0, 0, -1, w, h); // 180°
            case 4 -> new AffineTransform(1, 0, 0, -1, 0, h);  // espejo vertical
            case 5 -> new AffineTransform(0, 1, 1, 0, 0, 0);   // transpuesta
            case 6 -> new AffineTransform(0, 1, -1, 0, h, 0);  // 90° horario
            case 7 -> new AffineTransform(0, -1, -1, 0, h, w); // transpuesta inversa
            default -> new AffineTransform(0, -1, 1, 0, 0, w); // 8: 90° antihorario
        };
        boolean giraEjes = orientacion >= 5;
        BufferedImage destino = new BufferedImage(giraEjes ? h : w, giraEjes ? w : h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = destino.createGraphics();
        try {
            g.drawImage(img, t, null);
        } finally {
            g.dispose();
        }
        return destino;
    }

    // ---------------------------------------------------------------- recodificación

    /** Vuelve a codificar la imagen sin metadatos: solo quedan los píxeles. */
    private static byte[] codificar(BufferedImage imagen, Formato formato) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            if (formato == Formato.PNG) {
                ImageIO.write(imagen, formato.nombreImageIO, salida);
                return salida.toByteArray();
            }
            BufferedImage rgb = sinTransparencia(imagen);
            ImageWriter escritor = ImageIO.getImageWritersByFormatName(formato.nombreImageIO).next();
            try (ImageOutputStream out = ImageIO.createImageOutputStream(salida)) {
                ImageWriteParam parametros = escritor.getDefaultWriteParam();
                parametros.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                parametros.setCompressionQuality(CALIDAD_JPEG);
                escritor.setOutput(out);
                escritor.write(null, new IIOImage(rgb, null, null), parametros); // metadatos null: sin EXIF
            } finally {
                escritor.dispose();
            }
            return salida.toByteArray();
        } catch (IOException e) {
            throw new FotoInvalidaException("No pudimos procesar la foto. Probá con otra.", e);
        }
    }

    /** JPEG no admite transparencia: se pasa a RGB. */
    private static BufferedImage sinTransparencia(BufferedImage img) {
        if (!img.getColorModel().hasAlpha()) {
            return img;
        }
        BufferedImage rgb = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        try {
            g.drawImage(img, 0, 0, java.awt.Color.WHITE, null);
        } finally {
            g.dispose();
        }
        return rgb;
    }

    // ---------------------------------------------------------------- auxiliares

    /** Nombre original sin carpetas ni caracteres de control, solo para mostrarlo. */
    private static String nombreParaMostrar(String original, Formato formato) {
        String nombre = StringUtils.getFilename(original == null ? "" : original.replace('\\', '/'));
        nombre = nombre == null ? "" : nombre.replaceAll("\\p{Cntrl}", "").strip();
        if (nombre.isEmpty()) {
            return "foto." + formato.extension;
        }
        return nombre.length() > MAX_NOMBRE ? nombre.substring(0, MAX_NOMBRE) : nombre;
    }

    private static long megas(long bytes) {
        return bytes / (1024 * 1024);
    }
}
