package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionEnDeposito;
import ar.edu.utn.frba.ddsi.ssr.dto.response.PropuestaAsignacion;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.session.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Asignación de donaciones (pantalla P28, req. UI 17). Solo ADMIN (RolInterceptor en el SSR y TokenInterceptor en
 * donaciones).
 *
 * <p>Listado de las donaciones en depósito sin asignar. Al elegir una se muestra el resultado de los algoritmos:
 * las necesidades en las que coincidieron o, si no hubo coincidencias, el ranking de cada uno. La persona
 * administradora elige la necesidad final, indica el volumen (lo necesita logística para armar las rutas) y
 * confirma. La asignación masiva corre sola a las 3 AM; se puede pedir a demanda.</p>
 */
@Controller
@RequestMapping("/admin/asignaciones")
public class AdminAsignacionController {

    private static final String LISTADO = "redirect:/admin/asignaciones";
    private static final BigDecimal VOLUMEN_MAXIMO = new BigDecimal("1000");
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";

    private final DonacionesClient donacionesClient;

    public AdminAsignacionController(DonacionesClient donacionesClient) {
        this.donacionesClient = donacionesClient;
    }

    /** Donaciones en depósito sin vencer, primero las que vencen antes. Las vencidas se dan de baja en P27. */
    @GetMapping
    public String listado(Model model) {
        model.addAttribute("donaciones", List.of());
        try {
            List<DonacionEnDeposito> enDeposito = donacionesClient.listarDonaciones(EstadoDonacion.EN_DEPOSITO, null, null, null);
            model.addAttribute("vencidas", enDeposito.stream().filter(DonacionEnDeposito::vencida).count());
            model.addAttribute("donaciones", enDeposito.stream()
                    .filter(d -> !d.vencida())
                    .sorted(Comparator.comparing(DonacionEnDeposito::fechaVencimiento, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(DonacionEnDeposito::id))
                    .toList());
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return "admin/asignaciones";
    }

    /** Resultado de los algoritmos para una donación: el guardado o, si no hay, se calcula en el momento. */
    @GetMapping("/{donacionId}")
    public String propuesta(@PathVariable Long donacionId, Model model, RedirectAttributes redirect) {
        try {
            DonacionEnDeposito donacion = donacionesClient.obtenerDonacion(donacionId);
            if (!donacion.enDeposito()) {
                redirect.addFlashAttribute("error", "La donación N° " + donacionId + " ya no está en depósito ("
                        + (donacion.estado() == null ? "sin estado" : donacion.estado().getEtiqueta()) + ").");
                return LISTADO;
            }
            model.addAttribute("donacion", donacion);
            model.addAttribute("propuesta", donacionesClient.propuestaDeAsignacion(donacionId));
            return "admin/asignacion";
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    /** Vuelve a correr los algoritmos (por ejemplo, si se cargaron necesidades nuevas). */
    @PostMapping("/{donacionId}/recalcular")
    public String recalcular(@PathVariable Long donacionId, RedirectAttributes redirect) {
        try {
            donacionesClient.calcularAsignacion(donacionId);
            redirect.addFlashAttribute("exito", "Se volvieron a calcular las entidades propuestas.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return "redirect:/admin/asignaciones/" + donacionId;
    }

    /** Confirma la entidad final: la donación pasa a Asignada y logística la incluye en la próxima planificación. */
    @PostMapping("/{donacionId}")
    public String confirmar(@PathVariable Long donacionId,
                            @RequestParam(name = "necesidadId", required = false) Long necesidadId,
                            @RequestParam(name = "volumen", required = false) String volumen,
                            HttpServletRequest request, RedirectAttributes redirect) {
        String volver = "redirect:/admin/asignaciones/" + donacionId;
        if (necesidadId == null) {
            redirect.addFlashAttribute("error", "Elegí la necesidad a la que se asigna la donación.");
            return volver;
        }
        BigDecimal volumenM3 = volumen(volumen);
        if (volumenM3 == null) {
            redirect.addFlashAttribute("error", "Indicá el volumen en m³: un número mayor a 0 y hasta " + VOLUMEN_MAXIMO + ".");
            redirect.addFlashAttribute("necesidadElegida", necesidadId);
            return volver;
        }
        try {
            String entidad = nombreDeEntidad(donacionId, necesidadId);
            donacionesClient.confirmarAsignacion(donacionId, necesidadId, volumenM3.doubleValue(), responsable(request));
            redirect.addFlashAttribute("exito", "Donación N° " + donacionId + " asignada"
                    + (entidad == null || entidad.isBlank() ? "" : " a " + entidad)
                    + ". Logística la incluye en la próxima planificación de rutas.");
            return LISTADO;
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return volver;
    }

    /** Corre los algoritmos para todas las donaciones en depósito (normalmente lo hace el proceso de las 3 AM). */
    @PostMapping("/ejecutar")
    public String ejecutar(RedirectAttributes redirect) {
        try {
            int procesadas = donacionesClient.ejecutarAsignacionMasiva();
            redirect.addFlashAttribute("exito", procesadas == 1
                    ? "Se calcularon las entidades propuestas para 1 donación."
                    : "Se calcularon las entidades propuestas para " + procesadas + " donaciones.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    // ------------------------------------------------------------------ auxiliares

    /** Acepta "0,5" o "0.5"; null si no es un número mayor a 0 y razonable. */
    private static BigDecimal volumen(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(',', '.'));
            return valor.signum() > 0 && valor.compareTo(VOLUMEN_MAXIMO) <= 0 ? valor : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Nombre de la entidad elegida, para el aviso (sale del ranking guardado; si no se puede, se omite). */
    private String nombreDeEntidad(Long donacionId, Long necesidadId) {
        try {
            PropuestaAsignacion.Candidata elegida = donacionesClient.propuestaDeAsignacion(donacionId).candidata(necesidadId);
            return elegida == null ? null : elegida.razonSocial();
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            return null;
        }
    }

    private static String responsable(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        SesionUsuario usuario = sesion == null ? null : (SesionUsuario) sesion.getAttribute(SesionUsuario.ATRIBUTO);
        return usuario == null ? "administrador" : usuario.descripcion();
    }
}
