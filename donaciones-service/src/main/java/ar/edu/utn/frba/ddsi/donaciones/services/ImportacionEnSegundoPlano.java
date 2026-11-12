package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.ImportacionEstadoResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

/** Importación de donantes por CSV que no hace esperar a quien sube el archivo (F06). */
public interface ImportacionEnSegundoPlano {

    /** Copia el archivo, lo encola y devuelve el estado inicial (EN_PROCESO) con el id para consultarlo. */
    ImportacionEstadoResponse iniciar(MultipartFile archivo);

    Optional<ImportacionEstadoResponse> estado(UUID id);
}
