package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.CategoriasClient;
import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.dto.enums.UnidadMedida;
import ar.edu.utn.frba.ddsi.ssr.dto.request.BienForm;
import ar.edu.utn.frba.ddsi.ssr.dto.request.DonacionForm;
import ar.edu.utn.frba.ddsi.ssr.dto.response.CategoriaRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionRegistrada;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonanteResumen;
import ar.edu.utn.frba.ddsi.ssr.dto.response.SubcategoriaRespuesta;
import ar.edu.utn.frba.ddsi.ssr.exceptions.FotoInvalidaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.storage.AlmacenFotos;
import ar.edu.utn.frba.ddsi.ssr.storage.FotoGuardada;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registrar una donación recibida en el depósito (pantalla P26, req. UI 15). Solo ADMIN.
 *
 * <p>Paso 1: elegir el donante (buscador o ?donante=id desde P25). Paso 2: cargar los bienes. Sin JavaScript:
 * las subcategorías van agrupadas por categoría en un solo select y "Agregar otro bien" es un submit que vuelve
 * a mostrar el formulario con una fila más.</p>
 *
 * <p>Cada bien puede llevar una foto. El SSR la guarda ({@link AlmacenFotos}) apenas llega, en cualquier envío, y a
 * donaciones le manda solo el id: donaciones decide a qué donación independiente pertenece.</p>
 */
@Controller
@RequestMapping("/admin/donaciones")
public class AdminDonacionController {

    private static final String VISTA = "admin/donacion-nueva";
    private static final String VISTA_RESULTADO = "admin/donacion-registrada";
    private static final String NUEVA = "redirect:/admin/donaciones/nueva";
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.";

    /** Subcategorías de una categoría, para armar los optgroup del select. */
    public record GrupoSubcategorias(CategoriaRespuesta categoria, List<SubcategoriaRespuesta> subcategorias) {
    }

    private static final Logger log = LoggerFactory.getLogger(AdminDonacionController.class);

    private final DonacionesClient donacionesClient;
    private final CategoriasClient categoriasClient;
    private final AlmacenFotos almacenFotos;

    public AdminDonacionController(DonacionesClient donacionesClient, CategoriasClient categoriasClient,
                                   AlmacenFotos almacenFotos) {
        this.donacionesClient = donacionesClient;
        this.categoriasClient = categoriasClient;
        this.almacenFotos = almacenFotos;
    }

    /** Sin donante muestra el buscador; con ?donante=id, el formulario de bienes. */
    @GetMapping("/nueva")
    public String nueva(@RequestParam(name = "donante", required = false) Long donanteId,
                        @RequestParam(name = "q", required = false) String termino, Model model) {
        if (donanteId != null) {
            try {
                model.addAttribute("donante", donacionesClient.obtenerDonante(donanteId));
                return mostrarFormulario(model, DonacionForm.nueva(donanteId));
            } catch (OperacionRechazadaException e) {
                model.addAttribute("error", e.getMessage());
            } catch (ServicioNoDisponibleException e) {
                model.addAttribute("error", SIN_SERVICIO);
            }
        }
        String q = termino == null ? "" : termino.trim();
        model.addAttribute("q", q);
        if (!q.isEmpty()) {
            try {
                model.addAttribute("resultados", donacionesClient.buscarDonantes(q));
            } catch (OperacionRechazadaException e) {
                model.addAttribute("error", e.getMessage());
            } catch (ServicioNoDisponibleException e) {
                model.addAttribute("error", SIN_SERVICIO);
            }
        }
        return VISTA;
    }

    /** accion=agregar suma una fila; accion=guardar valida y registra. */
    @PostMapping("/nueva")
    public String guardar(@ModelAttribute("form") DonacionForm form, BindingResult validacion,
                          @RequestParam(name = "accion", defaultValue = "guardar") String accion,
                          Model model, RedirectAttributes redirect) {
        if (form.getDonanteId() == null) {
            return NUEVA;
        }
        DonanteResumen donante;
        try {
            donante = donacionesClient.obtenerDonante(form.getDonanteId());
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", e instanceof OperacionRechazadaException ? e.getMessage() : SIN_SERVICIO);
            return NUEVA;
        }
        model.addAttribute("donante", donante);

        // En cualquier envío: se guardan las fotos nuevas, así no se pierden si hay que volver a mostrar el form
        procesarFotos(form, validacion);

        if ("agregar".equals(accion)) {
            form.agregarFila();
            return mostrarFormulario(model, form);
        }

        // Una foto rechazada se marca en su fila antes de descartar filas vacías (si no, el error quedaría en otra fila)
        if (validacion.hasErrors()) {
            return mostrarFormulario(model, form);
        }

        form.quitarFilasVacias();
        if (form.getBienes().isEmpty()) {
            form.agregarFila();
            model.addAttribute("error", "Cargá al menos un bien.");
            return mostrarFormulario(model, form);
        }

        String vista = mostrarFormulario(model, form);
        @SuppressWarnings("unchecked")
        Map<Long, CategoriaRespuesta> categoriaDe = (Map<Long, CategoriaRespuesta>) model.getAttribute("categoriaDeSubcategoria");
        validar(form, validacion, categoriaDe == null ? Map.of() : categoriaDe);
        if (validacion.hasErrors() || model.containsAttribute("error")) {
            return vista;
        }

        try {
            DonacionRegistrada registrada = donacionesClient.registrarDonacion(form.aRequest());
            redirect.addFlashAttribute("resultado", registrada);
            redirect.addFlashAttribute("donante", donante);
            return "redirect:/admin/donaciones/registrada";
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return vista;
    }

    /** Resultado de la segmentación (llega por flash; si se recarga, vuelve al inicio). */
    @GetMapping("/registrada")
    public String registrada(Model model) {
        return model.containsAttribute("resultado") ? VISTA_RESULTADO : NUEVA;
    }

    /**
     * Por cada fila: quita la foto si se pidió, guarda la nueva si se eligió un archivo (reemplaza a la anterior)
     * y verifica que la que viaja en los campos ocultos siga existiendo. Un error queda en el campo de esa fila.
     */
    private void procesarFotos(DonacionForm form, BindingResult validacion) {
        for (int i = 0; i < form.getBienes().size(); i++) {
            BienForm bien = form.getBienes().get(i);
            String campo = "bienes[" + i + "].archivo";
            if (bien.isQuitarFoto()) {
                bien.sacarFoto();
                bien.setQuitarFoto(false);
            }
            if (bien.traeArchivo()) {
                try {
                    FotoGuardada foto = almacenFotos.guardar(bien.getArchivo());
                    bien.setFotoId(foto.id());
                    bien.setFotoNombre(foto.nombre());
                } catch (FotoInvalidaException e) {
                    validacion.rejectValue(campo, "foto", e.getMessage());
                } catch (UncheckedIOException e) {
                    log.error("No se pudo guardar una foto", e);
                    validacion.rejectValue(campo, "foto", "No pudimos guardar la foto. Probá de nuevo.");
                }
            } else if (bien.tieneFoto() && almacenFotos.leer(bien.getFotoId()).isEmpty()) {
                // El id llega de un campo oculto: solo se acepta si es una foto que existe
                bien.sacarFoto();
                validacion.rejectValue(campo, "foto", "La foto ya no está disponible. Subila de nuevo.");
            }
            bien.setArchivo(null);
        }
    }

    /**
     * Mismas reglas que donaciones-service, para marcar el error en el campo: descripción, subcategoría,
     * cantidad mayor a 0 y unidad; vencimiento si la categoría es perecedera y nuevo/usado si lo requiere.
     */
    private static void validar(DonacionForm form, BindingResult validacion, Map<Long, CategoriaRespuesta> categoriaDe) {
        for (int i = 0; i < form.getBienes().size(); i++) {
            BienForm bien = form.getBienes().get(i);
            String fila = "bienes[" + i + "].";
            if (bien.getDescripcion() == null || bien.getDescripcion().isBlank()) {
                validacion.rejectValue(fila + "descripcion", "requerido", "Escribí qué es.");
            }
            if (bien.getSubcategoriaId() == null) {
                validacion.rejectValue(fila + "subcategoriaId", "requerido", "Elegí la subcategoría.");
            }
            if (bien.getCantidad() == null || bien.getCantidad() <= 0) {
                validacion.rejectValue(fila + "cantidad", "requerido", "Ingresá una cantidad mayor a 0.");
            }
            if (bien.getUnidad() == null) {
                validacion.rejectValue(fila + "unidad", "requerido", "Elegí la unidad.");
            }
            CategoriaRespuesta categoria = categoriaDe.get(bien.getSubcategoriaId());
            if (categoria != null && categoria.esPerecedero() && bien.getFechaVencimiento() == null) {
                validacion.rejectValue(fila + "fechaVencimiento", "requerido", "Es un alimento: ingresá la fecha de vencimiento.");
            }
            if (bien.getFechaVencimiento() != null
                    && bien.getFechaVencimiento().isBefore(java.time.LocalDate.now(java.time.ZoneId.of("America/Argentina/Buenos_Aires")))) {
                validacion.rejectValue(fila + "fechaVencimiento", "pasada", "La fecha de vencimiento ya pasó: no se puede recibir un bien vencido.");
            }
            if (categoria != null && categoria.requiereEstado() && bien.getEsNuevo() == null) {
                validacion.rejectValue(fila + "esNuevo", "requerido", "Indicá si es nuevo o usado.");
            }
        }
    }

    /** Arma las opciones (subcategorías agrupadas por categoría y unidades) y devuelve la vista del formulario. */
    private String mostrarFormulario(Model model, DonacionForm form) {
        model.addAttribute("form", form);
        model.addAttribute("unidades", UnidadMedida.values());
        try {
            List<GrupoSubcategorias> grupos = categoriasClient.listarCategorias().stream()
                    .map(c -> new GrupoSubcategorias(c, categoriasClient.listarSubcategorias(c.id())))
                    .filter(g -> !g.subcategorias().isEmpty())
                    .toList();
            Map<Long, CategoriaRespuesta> categoriaDe = new HashMap<>();
            grupos.forEach(g -> g.subcategorias().forEach(s -> categoriaDe.put(s.id(), g.categoria())));
            model.addAttribute("grupos", grupos);
            model.addAttribute("categoriaDeSubcategoria", categoriaDe);
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
        }
        return VISTA;
    }
}
