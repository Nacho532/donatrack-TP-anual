package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.storage.AlmacenFotos;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Sirve las fotos guardadas: {@code GET /fotos/{id}}. Es público y el id es un UUID no adivinable.
 *
 * <p>Los servicios guardan solo el id; esta es la única ruta que sabe convertirlo en una imagen. No hay un
 * endpoint de subida: las fotos se guardan desde los formularios de las pantallas con rol.</p>
 */
@Controller
public class FotosController {

    /** Un id nunca cambia de contenido: el navegador puede guardarla un año sin volver a pedirla. */
    private static final String CACHE_UN_ANIO = "public, max-age=31536000, immutable";

    private final AlmacenFotos almacenFotos;

    public FotosController(AlmacenFotos almacenFotos) {
        this.almacenFotos = almacenFotos;
    }

    @GetMapping("/fotos/{id}")
    public ResponseEntity<Resource> ver(@PathVariable String id) {
        return almacenFotos.leer(id)
                .map(foto -> ResponseEntity.ok()
                        // El tipo es el que detectó el almacenamiento al guardarla, nunca el que mandó el navegador
                        .contentType(foto.tipo())
                        .header(HttpHeaders.CACHE_CONTROL, CACHE_UN_ANIO)
                        // El navegador no puede "adivinar" otro tipo (por ejemplo, tratarla como HTML)
                        .header("X-Content-Type-Options", "nosniff")
                        .body(foto.contenido()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
