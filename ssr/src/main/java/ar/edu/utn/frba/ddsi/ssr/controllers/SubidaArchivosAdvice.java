package ar.edu.utn.frba.ddsi.ssr.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Archivo o envío más grande que spring.servlet.multipart.max-file-size / max-request-size. Spring lo rechaza
 * antes de llegar al controller, por eso se maneja acá y se distingue la pantalla por la ruta.
 * Como el envío no se llega a leer, no hay datos para volver a mostrar el formulario.
 */
@ControllerAdvice
public class SubidaArchivosAdvice {

    private final SesionAdvice sesionAdvice;

    public SubidaArchivosAdvice(SesionAdvice sesionAdvice) {
        this.sesionAdvice = sesionAdvice;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String archivoDemasiadoGrande(HttpServletRequest request, Model model) {
        if (request.getRequestURI().startsWith(request.getContextPath() + "/admin/donaciones")) {
            // Fotos de una donación: vuelve a empezar la carga con el aviso (el redirect guarda el flash)
            RequestContextUtils.getOutputFlashMap(request).put("error",
                    "Las fotos son demasiado pesadas: cada una puede tener hasta 5 MB. Volvé a cargar la donación.");
            return "redirect:/admin/donaciones/nueva";
        }
        // El modelo de un @ExceptionHandler llega vacío: se agrega el usuario para que el encabezado lo muestre
        model.addAttribute("usuario", sesionAdvice.usuario(request));
        model.addAttribute("error", "El archivo supera el tamaño máximo de 10 MB.");
        return AdminImportacionController.VISTA;
    }
}
