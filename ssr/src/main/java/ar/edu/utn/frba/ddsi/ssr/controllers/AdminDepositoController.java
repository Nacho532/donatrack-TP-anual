package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.CategoriasClient;
import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CategoriaRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionEnDeposito;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonanteResumen;
import ar.edu.utn.frba.ddsi.ssr.dto.response.SubcategoriaRespuesta;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Donaciones en depósito: consulta y cambio de estado (pantalla P27, req. UI 16). Solo ADMIN (RolInterceptor en el
 * SSR y TokenInterceptor en donaciones).
 *
 * <p>Listado con filtros por estado (por defecto, En depósito), categoría o subcategoría y donante (email o
 * documento). Las vencidas y por vencer se resaltan. La única acción es la baja de una donación en depósito:
 * si ya venció, donaciones la pasa a VENCIDA; si no, a CANCELADA con el motivo que se indique. Queda en el
 * historial con la persona administradora como responsable.</p>
 */
@Controller
@RequestMapping("/admin/donaciones")
public class AdminDepositoController {

    private static final String VISTA = "admin/donaciones";
    private static final String LISTADO = "redirect:/admin/donaciones";
    private static final String TODOS = "TODOS";
    private static final int MAX_MOTIVO = 255;
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";

    /** Opción del filtro de categoría: "c:3" es toda la categoría 3 y "s:8", la subcategoría 8. */
    public record OpcionFiltro(String valor, String texto, boolean esCategoria) {}

    private final DonacionesClient donacionesClient;
    private final CategoriasClient categoriasClient;

    public AdminDepositoController(DonacionesClient donacionesClient, CategoriasClient categoriasClient) {
        this.donacionesClient = donacionesClient;
        this.categoriasClient = categoriasClient;
    }

    @GetMapping
    public String listado(@RequestParam(name = "estado", required = false) String estado,
                          @RequestParam(name = "categoria", required = false) String categoria,
                          @RequestParam(name = "donante", required = false) String donante,
                          Model model) {
        EstadoDonacion filtroEstado = estado == null ? EstadoDonacion.EN_DEPOSITO
                : Arrays.stream(EstadoDonacion.values()).filter(e -> e.name().equals(estado)).findFirst().orElse(null);
        String donanteBuscado = donante == null ? "" : donante.trim();

        model.addAttribute("estados", Arrays.stream(EstadoDonacion.values()).filter(e -> e != EstadoDonacion.REGISTRADA).toList());
        model.addAttribute("estado", filtroEstado == null ? TODOS : filtroEstado.name());
        model.addAttribute("categoria", categoria == null ? "" : categoria);
        model.addAttribute("donante", donanteBuscado);
        model.addAttribute("diasPorVencer", DonacionEnDeposito.DIAS_POR_VENCER);
        model.addAttribute("donaciones", List.of());

        try {
            model.addAttribute("opcionesCategoria", opcionesCategoria());

            Long donanteId = null;
            if (!donanteBuscado.isEmpty()) {
                List<DonanteResumen> encontrados = donacionesClient.buscarDonantes(donanteBuscado);
                if (encontrados.isEmpty()) {
                    model.addAttribute("aviso", "No encontramos un donante con el email o documento \"" + donanteBuscado + "\".");
                    return VISTA;
                }
                DonanteResumen elegido = encontrados.getFirst();
                donanteId = elegido.id();
                model.addAttribute("donanteEncontrado", elegido);
            }

            Long categoriaId = idDe(categoria, "c:");
            Long subcategoriaId = idDe(categoria, "s:");
            List<DonacionEnDeposito> donaciones = donacionesClient.listarDonaciones(
                    filtroEstado, donanteId, categoriaId, subcategoriaId).stream()
                    // Primero lo que vence antes: así las vencidas y por vencer quedan arriba
                    .sorted(Comparator.comparing(DonacionEnDeposito::fechaVencimiento, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(DonacionEnDeposito::id, Comparator.reverseOrder()))
                    .toList();
            model.addAttribute("donaciones", donaciones);
            model.addAttribute("vencidas", donaciones.stream().filter(d -> d.enDeposito() && d.vencida()).count());
            model.addAttribute("porVencer", donaciones.stream().filter(d -> d.enDeposito() && d.porVencer()).count());
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return VISTA;
    }

    /**
     * Baja de una donación en depósito. El motivo es obligatorio salvo que esté vencida (donaciones registra
     * "Fecha de vencimiento superada"). Vuelve al listado con los mismos filtros.
     */
    @PostMapping("/{id}/baja")
    public String darDeBaja(@PathVariable Long id,
                            @RequestParam(name = "motivo", required = false) String motivo,
                            @RequestParam(name = "vencida", defaultValue = "false") boolean vencida,
                            @RequestParam(name = "estado", required = false) String estado,
                            @RequestParam(name = "categoria", required = false) String categoria,
                            @RequestParam(name = "donante", required = false) String donante,
                            HttpServletRequest request, RedirectAttributes redirect) {
        conservarFiltros(redirect, estado, categoria, donante);
        String motivoLimpio = motivo == null ? "" : motivo.trim();
        if (!vencida && motivoLimpio.isEmpty()) {
            redirect.addFlashAttribute("error", "Indicá el motivo de la baja de la donación N° " + id + ".");
            return LISTADO;
        }
        if (motivoLimpio.length() > MAX_MOTIVO) {
            redirect.addFlashAttribute("error", "El motivo puede tener hasta " + MAX_MOTIVO + " caracteres.");
            return LISTADO;
        }
        try {
            DonacionEnDeposito resultado = donacionesClient.darDeBaja(id,
                    motivoLimpio.isEmpty() ? "Fecha de vencimiento superada" : motivoLimpio, responsable(request));
            redirect.addFlashAttribute("exito", resultado.estado() == EstadoDonacion.VENCIDA
                    ? "Donación N° " + id + " marcada como vencida."
                    : "Donación N° " + id + " dada de baja (cancelada).");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        }
        return LISTADO;
    }

    // ------------------------------------------------------------------ auxiliares

    /** Categorías con sus subcategorías, para un solo selector agrupado. */
    private List<OpcionFiltro> opcionesCategoria() {
        List<OpcionFiltro> opciones = new ArrayList<>();
        for (CategoriaRespuesta c : categoriasClient.listarCategorias()) {
            opciones.add(new OpcionFiltro("c:" + c.id(), c.nombre() + " (toda la categoría)", true));
            for (SubcategoriaRespuesta s : categoriasClient.listarSubcategorias(c.id())) {
                opciones.add(new OpcionFiltro("s:" + s.id(), c.nombre() + " › " + s.nombre(), false));
            }
        }
        return opciones;
    }

    private static Long idDe(String valor, String prefijo) {
        if (valor == null || !valor.startsWith(prefijo)) {
            return null;
        }
        try {
            return Long.valueOf(valor.substring(prefijo.length()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** El email de la persona administradora en sesión: queda como responsable en el historial. */
    private static String responsable(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        SesionUsuario usuario = sesion == null ? null : (SesionUsuario) sesion.getAttribute(SesionUsuario.ATRIBUTO);
        return usuario == null ? "administrador" : usuario.descripcion();
    }

    private static void conservarFiltros(RedirectAttributes redirect, String estado, String categoria, String donante) {
        if (estado != null && !estado.isBlank()) redirect.addAttribute("estado", estado);
        if (categoria != null && !categoria.isBlank()) redirect.addAttribute("categoria", categoria);
        if (donante != null && !donante.isBlank()) redirect.addAttribute("donante", donante.trim());
    }

}
