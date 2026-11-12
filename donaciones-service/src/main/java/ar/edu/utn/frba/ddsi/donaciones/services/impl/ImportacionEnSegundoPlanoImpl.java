package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.ImportacionEstadoResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.services.DonanteImportService;
import ar.edu.utn.frba.ddsi.donaciones.services.ImportacionEnSegundoPlano;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Corre las importaciones en un único hilo propio, una detrás de otra: dos archivos a la vez con el mismo donante
 * podrían crearlo dos veces. El archivo se copia a memoria antes de responder, porque el temporal del multipart se
 * borra al terminar la request (el límite de subida es 10 MB).
 *
 * <p>El estado vive en memoria y se guardan las últimas {@value #MAX_ESTADOS}: alcanza para que el SSR consulte cómo
 * va. Si el servicio se reinicia en medio de una importación, esa se pierde y hay que volver a subir el archivo (las
 * filas ya guardadas no se duplican: la importación actualiza por documento).</p>
 */
@Service
public class ImportacionEnSegundoPlanoImpl implements ImportacionEnSegundoPlano {

    private static final Logger log = LoggerFactory.getLogger(ImportacionEnSegundoPlanoImpl.class);
    private static final int MAX_ESTADOS = 20;

    private final DonanteImportService importService;
    private final ExecutorService hilo = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "importacion-donantes");
        t.setDaemon(true);
        return t;
    });
    private final Map<UUID, ImportacionEstadoResponse> estados = Collections.synchronizedMap(
            new LinkedHashMap<>() {
                @Override
                protected boolean removeEldestEntry(Map.Entry<UUID, ImportacionEstadoResponse> mayor) {
                    return size() > MAX_ESTADOS;
                }
            });

    public ImportacionEnSegundoPlanoImpl(DonanteImportService importService) {
        this.importService = importService;
    }

    @Override
    public ImportacionEstadoResponse iniciar(MultipartFile archivo) {
        byte[] contenido;
        try {
            contenido = archivo.getBytes();
        } catch (IOException e) {
            throw new BusinessException("No se pudo leer el archivo.");
        }
        ImportacionEstadoResponse inicial = ImportacionEstadoResponse.enProceso(UUID.randomUUID(), archivo.getOriginalFilename());
        estados.put(inicial.id(), inicial);
        hilo.submit(() -> {
            try {
                estados.put(inicial.id(), inicial.terminada(importService.importarDonantes(new ByteArrayInputStream(contenido))));
            } catch (RuntimeException e) {
                log.error("Falló la importación {}", inicial.id(), e);
                estados.put(inicial.id(), inicial.fallida(e.getMessage() == null ? "Error inesperado al importar." : e.getMessage()));
            }
        });
        return inicial;
    }

    @Override
    public Optional<ImportacionEstadoResponse> estado(UUID id) {
        return Optional.ofNullable(estados.get(id));
    }

    @PreDestroy
    void detener() {
        hilo.shutdown();
    }
}
