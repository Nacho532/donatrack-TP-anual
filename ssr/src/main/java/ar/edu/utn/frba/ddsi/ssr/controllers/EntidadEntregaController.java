package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaDetalle;
import ar.edu.utn.frba.ddsi.ssr.exceptions.FotoInvalidaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.services.EntidadEnSesion;
import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import ar.edu.utn.frba.ddsi.ssr.storage.AlmacenFotos;
import ar.edu.utn.frba.ddsi.ssr.storage.FotoGuardada;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Confirmar la recepción de una entrega con fotos, o informar que no llegó (pantalla P22, req. UI 12). Solo ENTIDAD
 * (RolInterceptor en el SSR; en logística, la regla del token y el chequeo de que la entrega sea de su entidad).
 *
 * <p>Las fotos las guarda el SSR ({@link AlmacenFotos}, igual que en P26) y a logística viaja solo su id. Logística
 * publica el evento de entrega exitosa o no satisfactoria: donaciones actualiza el estado, notificaciones avisa
 * (comprobante con fecha, hora y camión) e incentivos cuenta la entrega. El SSR no llama a ninguno de ellos.</p>
 */
@Controller
@RequestMapping("/entidad/entregas/{id}")
public class EntidadEntregaController {

    private static final Logger log = LoggerFactory.getLogger(EntidadEntregaController.class);

    static final int MAX_FOTOS = 5;
    static final int MAX_MOTIVO = 500;
    private static final String VISTA = "entidad/entrega";
    private static final String DETALLE = "redirect:/entidad/entregas/{id}";
    private static final String LISTADO = "redirect:/entidad/donaciones";
    private static final String NO_ENCONTRADA = "No encontramos esa entrega entre las de tu entidad.";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de logística. Probá de nuevo en unos minutos.";

    private final EntidadEnSesion entidadEnSesion;
    private final LogisticaClient logisticaClient;
    private final AlmacenFotos almacenFotos;

    public EntidadEntregaController(EntidadEnSesion entidadEnSesion, LogisticaClient logisticaClient,
                                    AlmacenFotos almacenFotos) {
        this.entidadEnSesion = entidadEnSesion;
        this.logisticaClient = logisticaClient;
        this.almacenFotos = almacenFotos;
    }

    @GetMapping
    public String detalle(@PathVariable String id, HttpSession sesion, Model model, RedirectAttributes redirect) {
        try {
            EntregaDetalle entrega = entregaPropia(id, sesion);
            if (entrega != null) {
                return mostrar(model, entrega);
            }
            redirect.addFlashAttribute("error", NO_ENCONTRADA);
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    /** Confirmar la recepción: al menos una foto y hasta {@value #MAX_FOTOS}. */
    @PostMapping("/recepcion")
    public String confirmar(@PathVariable String id, @RequestParam(name = "fotos", required = false) List<MultipartFile> fotos,
                            HttpSession sesion, Model model, RedirectAttributes redirect) {
        List<MultipartFile> elegidas = fotos == null ? List.of()
                : fotos.stream().filter(f -> f != null && !f.isEmpty()).toList();
        try {
            EntregaDetalle entrega = entregaPropia(id, sesion);
            if (entrega == null) {
                redirect.addFlashAttribute("error", NO_ENCONTRADA);
                return LISTADO;
            }
            if (elegidas.isEmpty()) {
                return mostrarConError(model, entrega, "errorFotos", "Subí al menos una foto de lo que recibieron.");
            }
            if (elegidas.size() > MAX_FOTOS) {
                return mostrarConError(model, entrega, "errorFotos", "Podés subir hasta " + MAX_FOTOS + " fotos.");
            }
            List<FotoGuardada> guardadas = new ArrayList<>();
            for (MultipartFile archivo : elegidas) {
                try {
                    guardadas.add(almacenFotos.guardar(archivo));
                } catch (FotoInvalidaException e) {
                    return mostrarConError(model, entrega, "errorFotos", nombre(archivo) + ": " + e.getMessage());
                } catch (UncheckedIOException e) {
                    log.error("No se pudo guardar una foto de recepción", e);
                    return mostrarConError(model, entrega, "errorFotos", "No pudimos guardar las fotos. Probá de nuevo.");
                }
            }
            logisticaClient.confirmarRecepcion(id, guardadas, responsable(sesion));
            redirect.addFlashAttribute("exito", "Recepción confirmada. Le avisamos a quien donó y la donación queda como entregada.");
            return DETALLE;
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return DETALLE;
    }

    /** Informar que no llegó: el motivo es obligatorio. La administración revisa el caso (P30). */
    @PostMapping("/no-recibida")
    public String noRecibida(@PathVariable String id, @RequestParam(name = "motivo", required = false) String motivo,
                             HttpSession sesion, Model model, RedirectAttributes redirect) {
        String texto = motivo == null ? "" : motivo.strip();
        try {
            EntregaDetalle entrega = entregaPropia(id, sesion);
            if (entrega == null) {
                redirect.addFlashAttribute("error", NO_ENCONTRADA);
                return LISTADO;
            }
            if (texto.isEmpty() || texto.length() > MAX_MOTIVO) {
                model.addAttribute("motivo", texto);
                return mostrarConError(model, entrega, "errorMotivo", texto.isEmpty()
                        ? "Contanos por qué no la recibieron." : "El motivo puede tener hasta " + MAX_MOTIVO + " caracteres.");
            }
            logisticaClient.informarNoRecibida(id, texto, responsable(sesion));
            redirect.addFlashAttribute("exito", "Registramos que la entrega no llegó. La administración va a revisar el caso.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return DETALLE;
    }

    // ------------------------------------------------------------------ auxiliares

    /** La entrega, solo si es de la entidad de la sesión (logística también lo controla). */
    private EntregaDetalle entregaPropia(String id, HttpSession sesion) {
        EntidadRespuesta entidad = entidadEnSesion.entidad(sesion).orElse(null);
        if (entidad == null) {
            return null;
        }
        EntregaDetalle entrega = logisticaClient.obtenerEntrega(id);
        return entrega != null && entidad.id().equals(entrega.entidadBeneficiariaId()) ? entrega : null;
    }

    private String mostrar(Model model, EntregaDetalle entrega) {
        model.addAttribute("entrega", entrega);
        model.addAttribute("maxFotos", MAX_FOTOS);
        model.addAttribute("maxMotivo", MAX_MOTIVO);
        return VISTA;
    }

    private String mostrarConError(Model model, EntregaDetalle entrega, String campo, String mensaje) {
        model.addAttribute(campo, mensaje);
        return mostrar(model, entrega);
    }

    private static String nombre(MultipartFile archivo) {
        String nombre = archivo.getOriginalFilename();
        return nombre == null || nombre.isBlank() ? "Una foto" : nombre;
    }

    private static String responsable(HttpSession sesion) {
        SesionUsuario usuario = (SesionUsuario) sesion.getAttribute(SesionUsuario.ATRIBUTO);
        return usuario == null ? "Entidad beneficiaria" : usuario.descripcion();
    }
}
