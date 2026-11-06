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
import ar.edu.utn.frba.ddsi.ssr.services.DonanteEnSesion;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Mis donaciones, con filtros (pantalla P11, req. UI 5). Solo DONANTE; donaciones-service además fuerza que sean las
 * del donante de la cuenta.
 *
 * <p>Los filtros son un formulario GET sin JavaScript: estados (varios), una categoría y subcategorías (varias), tal
 * como los recibe {@code GET /donaciones}. La URL guarda el filtro. Las más recientes primero.</p>
 */
@Controller
public class DonanteDonacionController {

    private static final String VISTA = "donante/donaciones";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";

    /** Subcategorías de una categoría, para los casilleros del filtro. */
    public record GrupoSubcategorias(CategoriaRespuesta categoria, List<SubcategoriaRespuesta> subcategorias) {}

    private final DonanteEnSesion donanteEnSesion;
    private final DonacionesClient donacionesClient;
    private final CategoriasClient categoriasClient;

    public DonanteDonacionController(DonanteEnSesion donanteEnSesion, DonacionesClient donacionesClient,
                                     CategoriasClient categoriasClient) {
        this.donanteEnSesion = donanteEnSesion;
        this.donacionesClient = donacionesClient;
        this.categoriasClient = categoriasClient;
    }

    @GetMapping("/donante/donaciones")
    public String listado(@RequestParam(name = "estado", required = false) List<String> estados,
                          @RequestParam(name = "categoria", required = false) Long categoriaId,
                          @RequestParam(name = "subcategoria", required = false) List<Long> subcategoriaIds,
                          HttpSession sesion, Model model) {
        List<EstadoDonacion> filtroEstados = estados == null ? List.of() : Arrays.stream(EstadoDonacion.values())
                .filter(e -> estados.contains(e.name())).toList();
        List<Long> filtroSubcategorias = subcategoriaIds == null ? List.of() : List.copyOf(subcategoriaIds);

        model.addAttribute("estados", Arrays.stream(EstadoDonacion.values()).filter(e -> e != EstadoDonacion.REGISTRADA).toList());
        model.addAttribute("estadosElegidos", filtroEstados);
        model.addAttribute("categoriaElegida", categoriaId);
        model.addAttribute("subcategoriasElegidas", filtroSubcategorias);
        model.addAttribute("hayFiltros", !filtroEstados.isEmpty() || categoriaId != null || !filtroSubcategorias.isEmpty());
        model.addAttribute("donaciones", List.of());
        model.addAttribute("grupos", List.of());
        try {
            DonanteResumen donante = donanteEnSesion.donante(sesion).orElse(null);
            if (donante == null) {
                return "redirect:/donante";
            }
            model.addAttribute("grupos", grupos());
            model.addAttribute("donaciones", donacionesClient
                    .listarDonaciones(filtroEstados, donante.id(), categoriaId, filtroSubcategorias).stream()
                    .sorted(Comparator.comparing(DonacionEnDeposito::id, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList());
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return VISTA;
    }

    private List<GrupoSubcategorias> grupos() {
        List<GrupoSubcategorias> grupos = new ArrayList<>();
        for (CategoriaRespuesta c : categoriasClient.listarCategorias()) {
            grupos.add(new GrupoSubcategorias(c, categoriasClient.listarSubcategorias(c.id())));
        }
        return grupos;
    }
}
