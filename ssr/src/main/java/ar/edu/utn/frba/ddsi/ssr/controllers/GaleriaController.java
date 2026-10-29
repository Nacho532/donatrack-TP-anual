package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.FotoDeEntrega;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Galería pública de fotos de donaciones entregadas (pantalla P02, req. UI 1.i). Sin sesión.
 *
 * <p>Las fotos las cargan las entidades al confirmar una recepción (P22); logística guarda el id de cada foto y el
 * SSR la sirve en GET /fotos/{id}. Esta página junta las entregas con fotos (logística) con el nombre de la entidad
 * (donaciones) y muestra una tarjeta por foto. Filtro por fecha y paginación en el SSR, sin JavaScript.</p>
 */
@Controller
public class GaleriaController {

    /** Tope de entregas con fotos que se piden a logística (las más recientes). */
    private static final int MAX_ENTREGAS = 500;
    private static final Set<Integer> TAMANIOS = Set.of(12, 24, 48);
    private static final int TAMANIO_POR_DEFECTO = 24;

    private final LogisticaClient logisticaClient;
    private final EntidadesClient entidadesClient;

    public GaleriaController(LogisticaClient logisticaClient, EntidadesClient entidadesClient) {
        this.logisticaClient = logisticaClient;
        this.entidadesClient = entidadesClient;
    }

    @GetMapping("/fotos")
    public String galeria(@RequestParam(name = "desde", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                          @RequestParam(name = "porPagina", defaultValue = "24") int porPagina,
                          @RequestParam(name = "pagina", defaultValue = "1") int pagina,
                          Model model) {
        int tamanio = TAMANIOS.contains(porPagina) ? porPagina : TAMANIO_POR_DEFECTO;
        model.addAttribute("desde", desde);
        model.addAttribute("porPagina", tamanio);
        model.addAttribute("tamanios", List.of(12, 24, 48));
        try {
            Map<Long, String> entidades = entidadesClient.listarEntidades().stream()
                    .collect(Collectors.toMap(EntidadRespuesta::id, EntidadRespuesta::razonSocial, (a, b) -> a));
            // Una tarjeta por foto, de la entrega más reciente a la más vieja
            List<FotoDeEntrega> fotos = logisticaClient.listarEntregasRealizadas(true, desde, MAX_ENTREGAS).stream()
                    .flatMap(e -> e.fotosVisibles().stream().map(f -> new FotoDeEntrega(f.rutaArchivo(), e.subcategoria(),
                            e.cantidadTexto(), entidades.getOrDefault(e.entidadBeneficiariaId(), "Entidad beneficiaria"),
                            e.fechaEntrega())))
                    .toList();

            int paginas = Math.max(1, (fotos.size() + tamanio - 1) / tamanio);
            int actual = Math.min(Math.max(pagina, 1), paginas);
            model.addAttribute("fotos", fotos.subList((actual - 1) * tamanio, Math.min(actual * tamanio, fotos.size())));
            model.addAttribute("total", fotos.size());
            model.addAttribute("pagina", actual);
            model.addAttribute("paginas", paginas);
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos cargar las fotos. Probá de nuevo en unos minutos.");
            model.addAttribute("fotos", List.of());
            model.addAttribute("total", 0);
            model.addAttribute("pagina", 1);
            model.addAttribute("paginas", 1);
        }
        return "publico/fotos";
    }
}
