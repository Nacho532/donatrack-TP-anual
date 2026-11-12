package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.ImportacionDonantesResponse;
import org.springframework.web.multipart.MultipartFile;

public interface DonanteImportService {
    ImportacionDonantesResponse importarDonantes(MultipartFile file);

    /** Mismo proceso a partir del contenido del archivo (lo usa la importación en segundo plano). */
    ImportacionDonantesResponse importarDonantes(java.io.InputStream contenido);
}
