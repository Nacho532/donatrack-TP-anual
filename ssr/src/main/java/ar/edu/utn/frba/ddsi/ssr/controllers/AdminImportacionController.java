package ar.edu.utn.frba.ddsi.ssr.controllers;

import org.springframework.web.bind.annotation.PathVariable;
import ar.edu.utn.frba.ddsi.ssr.dto.response.ImportacionEstado;
import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ImportacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Importación masiva de donantes desde un CSV (req. UI 20). Solo ADMIN, controlado por RolInterceptor. */
@Controller
@RequestMapping("/admin/importaciones")
public class AdminImportacionController {

    static final String VISTA = "admin/importaciones";

    private final DonacionesClient donacionesClient;
    private final boolean ejemplosHabilitados;

    public AdminImportacionController(DonacionesClient donacionesClient,
                                      @Value("${ssr.ejemplos.habilitados:false}") boolean ejemplosHabilitados) {
        this.donacionesClient = donacionesClient;
        this.ejemplosHabilitados = ejemplosHabilitados;
    }

    /** La vista muestra el botón del CSV de ejemplo solo si está habilitado (ssr.ejemplos.habilitados). */
    @ModelAttribute("mostrarEjemplo")
    public boolean mostrarEjemplo() {
        return ejemplosHabilitados;
    }

    /**
     * CSV de ejemplo para probar la importación. Con la opción deshabilitada (producción) responde 404:
     * no alcanza con ocultar el botón, porque la dirección se podría escribir a mano.
     */
    @GetMapping("/ejemplo")
    public ResponseEntity<Resource> ejemplo() {
        if (!ejemplosHabilitados) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("donantes-ejemplo.csv").build().toString())
                .body(new ClassPathResource("ejemplos/donantes.csv"));
    }

    @GetMapping
    public String formulario() {
        return VISTA;
    }

    /**
     * Valida el archivo, lo reenvía a donaciones y vuelve al formulario con el resultado.
     * Post/Redirect/Get: si se recarga la página no se importa el archivo otra vez.
     */
    @PostMapping
    public String importar(@RequestParam(name = "archivo", required = false) MultipartFile archivo,
                           Model model, RedirectAttributes redirect) {
        String error = validar(archivo);
        if (error != null) {
            model.addAttribute("error", error);
            return VISTA;
        }
        try {
            // En segundo plano (F06): la página de la importación se actualiza sola hasta que termina
            ImportacionEstado estado = donacionesClient.iniciarImportacion(archivo);
            return "redirect:/admin/importaciones/" + estado.id();
        } catch (ImportacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos conectarnos con el servicio de donaciones o tardó demasiado. Probá de nuevo en unos minutos.");
        }
        return VISTA;
    }

    /**
     * Estado de una importación. Mientras está en proceso, la página se recarga sola cada 3 segundos con un
     * meta refresh (sin JavaScript); cuando termina muestra el mismo resumen de siempre.
     */
    @GetMapping("/{id}")
    public String estado(@PathVariable java.util.UUID id, Model model) {
        model.addAttribute("importacionId", id);
        try {
            donacionesClient.estadoImportacion(id).ifPresentOrElse(estado -> {
                model.addAttribute("nombreArchivo", estado.nombreArchivo());
                if (estado.enProceso()) {
                    model.addAttribute("enProceso", true);
                } else if (estado.fallida()) {
                    model.addAttribute("error", "La importación no se pudo completar: " + estado.mensaje());
                } else {
                    model.addAttribute("resultado", estado.resultado());
                }
            }, () -> model.addAttribute("error", "No encontramos esa importación. Si el servicio se reinició, volvé a subir el archivo: los donantes ya importados no se duplican."));
        } catch (ImportacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos consultar la importación. Recargá la página en unos segundos.");
        }
        return VISTA;
    }

    private String validar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            return "Elegí un archivo CSV para importar.";
        }
        String nombre = archivo.getOriginalFilename();
        if (nombre == null || !nombre.toLowerCase().endsWith(".csv")) {
            return "El archivo tiene que ser .csv. Si lo tenés en Excel, guardalo como \"CSV (delimitado por comas)\".";
        }
        return null;
    }
}
