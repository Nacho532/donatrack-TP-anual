package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.ImportacionDonantesDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.DonanteClientService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/importar-csv")
public class AdminImportacionController {

    private final DonanteClientService donanteClientService;

    public AdminImportacionController(DonanteClientService donanteClientService) {
        this.donanteClientService = donanteClientService;
    }

    @GetMapping
    public String pagina() {
        return "admin/importar-csv";
    }

    @PostMapping
    public String importar(@RequestParam(name = "archivo", required = false) MultipartFile archivo,
                           RedirectAttributes redirectAttributes) {
        if (archivo == null || archivo.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensajeError", "Elegí un archivo CSV para importar.");
            return "redirect:/admin/importar-csv";
        }
        String nombre = archivo.getOriginalFilename();
        if (nombre == null || !nombre.toLowerCase().endsWith(".csv")) {
            redirectAttributes.addFlashAttribute("mensajeError", "El archivo tiene que tener extensión .csv.");
            return "redirect:/admin/importar-csv";
        }

        try {
            ImportacionDonantesDTO resultado = donanteClientService.importarDonantes(archivo);
            redirectAttributes.addFlashAttribute("resultado", resultado);
            redirectAttributes.addFlashAttribute("nombreArchivo", nombre);
        } catch (RestClientException e) {
            System.err.println("Error al importar donantes: " + e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError",
                    "No se pudo procesar el archivo. Revisá que tenga el formato esperado e intentá nuevamente.");
        }
        return "redirect:/admin/importar-csv";
    }
}
