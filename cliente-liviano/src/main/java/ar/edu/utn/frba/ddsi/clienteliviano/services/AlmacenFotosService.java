package ar.edu.utn.frba.ddsi.clienteliviano.services;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.FotoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

// logistica-service sólo guarda {rutaArchivo, nombre}: el archivo en sí queda en el cliente
// y se sirve en /uploads/** (ver WebConfig)
@Service
public class AlmacenFotosService {

    public static final String URL_BASE = "/uploads/";
    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png");

    private final Path directorio;

    public AlmacenFotosService(@Value("${cliente.uploads-dir}") String directorio) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
    }

    public Path getDirectorio() {
        return directorio;
    }

    public boolean esImagenValida(MultipartFile archivo) {
        return archivo != null && !archivo.isEmpty() && TIPOS_PERMITIDOS.contains(archivo.getContentType());
    }

    public FotoDTO guardar(MultipartFile archivo) throws IOException {
        String extension = "image/png".equals(archivo.getContentType()) ? ".png" : ".jpg";
        String nombreGuardado = UUID.randomUUID() + extension;

        Files.createDirectories(directorio);
        try (InputStream in = archivo.getInputStream()) {
            Files.copy(in, directorio.resolve(nombreGuardado), StandardCopyOption.REPLACE_EXISTING);
        }
        return new FotoDTO(URL_BASE + nombreGuardado, archivo.getOriginalFilename());
    }
}
