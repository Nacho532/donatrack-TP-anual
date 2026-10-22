package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ImportacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Importación masiva de donantes desde un CSV (req. UI 20). Solo ADMIN, controlado por RolInterceptor. */
@Controller
@RequestMapping("/admin/importaciones")
public class AdminImportacionController {

    static final String VISTA = "admin/importaciones";

    private final DonacionesClient donacionesClient;

    public AdminImportacionController(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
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
            redirect.addFlashAttribute("resultado", donacionesClient.importarDonantes(archivo));
            redirect.addFlashAttribute("nombreArchivo", archivo.getOriginalFilename());
            return "redirect:/admin/importaciones";
        } catch (ImportacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos conectarnos con el servicio de donaciones o tardó demasiado. Probá de nuevo en unos minutos.");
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
