package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.CategoriasClient;
import ar.edu.utn.frba.ddsi.ssr.dto.request.CategoriaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.SubcategoriaForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CategoriaRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.function.Supplier;

/**
 * Categorías y subcategorías (pantalla P33). Solo ADMIN (RolInterceptor en el SSR y TokenInterceptor en donaciones).
 *
 * <p>Una sola vista con dos paneles: la lista de categorías y el detalle de la elegida (?categoria=id) con sus
 * subcategorías. Cada acción es un POST que vuelve a la vista con un aviso (Post/Redirect/Get).</p>
 */
@Controller
@RequestMapping("/admin/categorias")
public class AdminCategoriaController {

    private static final String VISTA = "admin/categorias";
    private static final String EXITO = "exito";
    private static final String ERROR = "error";

    private final CategoriasClient categoriasClient;

    public AdminCategoriaController(CategoriasClient categoriasClient) {
        this.categoriasClient = categoriasClient;
    }

    @GetMapping
    public String listado(@RequestParam(name = "categoria", required = false) Long categoriaId, Model model) {
        // Los formularios de alta pueden volver con lo que se escribió si hubo un error
        if (!model.containsAttribute("nuevaCategoria")) model.addAttribute("nuevaCategoria", new CategoriaForm());
        if (!model.containsAttribute("nuevaSubcategoria")) model.addAttribute("nuevaSubcategoria", new SubcategoriaForm());

        try {
            List<CategoriaRespuesta> categorias = categoriasClient.listarCategorias();
            model.addAttribute("categorias", categorias);

            // Sin categoría elegida se muestra la primera, así el panel derecho nunca queda vacío
            CategoriaRespuesta seleccionada = categorias.stream()
                    .filter(c -> c.id().equals(categoriaId))
                    .findFirst()
                    .orElse(categoriaId == null && !categorias.isEmpty() ? categorias.getFirst() : null);
            model.addAttribute("seleccionada", seleccionada);
            model.addAttribute("subcategorias",
                    seleccionada == null ? List.of() : categoriasClient.listarSubcategorias(seleccionada.id()));
        } catch (OperacionRechazadaException e) {
            model.addAttribute(ERROR, e.getMessage());
            vaciar(model);
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute(ERROR, "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.");
            vaciar(model);
        }
        return VISTA;
    }

    // ------------------------------------------------------------------ categorías

    @PostMapping
    public String crearCategoria(@Valid @ModelAttribute("nuevaCategoria") CategoriaForm form, BindingResult validacion,
                                 RedirectAttributes redirect) {
        if (invalido(validacion, redirect, "nuevaCategoria", form)) {
            return "redirect:/admin/categorias";
        }
        Long id = ejecutar(redirect, "Categoría \"" + form.getNombre().trim() + "\" creada.",
                () -> categoriasClient.crearCategoria(form.aRequest()).id());
        if (id == null) {
            redirect.addFlashAttribute("nuevaCategoria", form);
        }
        return volverA(id);
    }

    @PostMapping("/{id}")
    public String actualizarCategoria(@PathVariable Long id, @Valid @ModelAttribute CategoriaForm form,
                                      BindingResult validacion, RedirectAttributes redirect) {
        if (!invalido(validacion, redirect, null, null)) {
            ejecutar(redirect, "Categoría actualizada.", () -> {
                categoriasClient.actualizarCategoria(id, form.aRequest());
                return id;
            });
        }
        return volverA(id);
    }

    @PostMapping("/{id}/eliminar")
    public String eliminarCategoria(@PathVariable Long id, RedirectAttributes redirect) {
        Long eliminada = ejecutar(redirect, "Categoría eliminada.", () -> {
            categoriasClient.eliminarCategoria(id);
            return id;
        });
        // Si no se pudo (por ejemplo, tiene subcategorías) se vuelve a la misma categoría para ver el motivo
        return eliminada == null ? volverA(id) : "redirect:/admin/categorias";
    }

    // ------------------------------------------------------------------ subcategorías

    @PostMapping("/{id}/subcategorias")
    public String crearSubcategoria(@PathVariable Long id,
                                    @Valid @ModelAttribute("nuevaSubcategoria") SubcategoriaForm form,
                                    BindingResult validacion, RedirectAttributes redirect) {
        if (invalido(validacion, redirect, "nuevaSubcategoria", form)) {
            return volverA(id);
        }
        Long creada = ejecutar(redirect, "Subcategoría \"" + form.getNombre().trim() + "\" creada.", () -> {
            categoriasClient.crearSubcategoria(id, form.aRequest());
            return id;
        });
        if (creada == null) {
            redirect.addFlashAttribute("nuevaSubcategoria", form);
        }
        return volverA(id);
    }

    @PostMapping("/{id}/subcategorias/{subId}")
    public String actualizarSubcategoria(@PathVariable Long id, @PathVariable Long subId,
                                         @Valid @ModelAttribute SubcategoriaForm form, BindingResult validacion,
                                         RedirectAttributes redirect) {
        if (!invalido(validacion, redirect, null, null)) {
            ejecutar(redirect, "Subcategoría actualizada.", () -> {
                categoriasClient.actualizarSubcategoria(id, subId, form.aRequest());
                return subId;
            });
        }
        return volverA(id);
    }

    @PostMapping("/{id}/subcategorias/{subId}/eliminar")
    public String eliminarSubcategoria(@PathVariable Long id, @PathVariable Long subId, RedirectAttributes redirect) {
        ejecutar(redirect, "Subcategoría eliminada.", () -> {
            categoriasClient.eliminarSubcategoria(id, subId);
            return subId;
        });
        return volverA(id);
    }

    // ------------------------------------------------------------------ apoyo

    /**
     * Si el formulario tiene errores, deja el primero como aviso (y el formulario completo, para no perder
     * lo escrito) y devuelve true.
     */
    private static boolean invalido(BindingResult validacion, RedirectAttributes redirect, String nombreForm, Object form) {
        if (!validacion.hasErrors()) {
            return false;
        }
        redirect.addFlashAttribute(ERROR, validacion.getAllErrors().getFirst().getDefaultMessage());
        if (nombreForm != null) {
            redirect.addFlashAttribute(nombreForm, form);
        }
        return true;
    }

    /** Ejecuta la llamada y deja el aviso de éxito o de error. Devuelve el resultado, o null si falló. */
    private static <T> T ejecutar(RedirectAttributes redirect, String mensajeExito, Supplier<T> llamada) {
        try {
            T resultado = llamada.get();
            redirect.addFlashAttribute(EXITO, mensajeExito);
            return resultado;
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute(ERROR, e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute(ERROR, "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.");
        }
        return null;
    }

    private static String volverA(Long categoriaId) {
        return categoriaId == null ? "redirect:/admin/categorias" : "redirect:/admin/categorias?categoria=" + categoriaId;
    }

    private static void vaciar(Model model) {
        model.addAttribute("categorias", List.of());
        model.addAttribute("seleccionada", null);
        model.addAttribute("subcategorias", List.of());
    }
}
