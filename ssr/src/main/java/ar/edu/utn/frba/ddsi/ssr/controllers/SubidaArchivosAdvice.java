package ar.edu.utn.frba.ddsi.ssr.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * Archivo más grande que spring.servlet.multipart.max-file-size. Spring lo rechaza antes de llegar
 * al controller, por eso se maneja acá y no en AdminImportacionController.
 * Hoy la única pantalla con subida es la importación; si se suman otras (fotos), se distingue por la ruta.
 */
@ControllerAdvice
public class SubidaArchivosAdvice {

    private final SesionAdvice sesionAdvice;

    public SubidaArchivosAdvice(SesionAdvice sesionAdvice) {
        this.sesionAdvice = sesionAdvice;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String archivoDemasiadoGrande(HttpServletRequest request, Model model) {
        // El modelo de un @ExceptionHandler llega vacío: se agrega el usuario para que el encabezado lo muestre
        model.addAttribute("usuario", sesionAdvice.usuario(request));
        model.addAttribute("error", "El archivo supera el tamaño máximo de 10 MB.");
        return AdminImportacionController.VISTA;
    }
}
