package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.EntidadesClient;
import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntidadRespuesta;
import ar.edu.utn.frba.ddsi.ssr.dto.response.FotoDeEntrega;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Galería pública de fotos de donaciones entregadas (pantalla P02, req. UI 1.i). Sin sesión.
 *
 * <p>Las fotos las cargan las entidades al confirmar una recepción (P22); logística guarda el id de cada foto y el
 * SSR la sirve en GET /fotos/{id}. Esta página junta las entregas con fotos (logística) con el nombre de la entidad
 * (donaciones) y muestra una tarjeta por foto, de la más reciente a la más vieja. El TP no pide filtros: solo
 * hay paginación fija en el SSR (enlaces Anterior/Siguiente), para no cargar todas las fotos juntas.</p>
 */
@Controller
public class GaleriaController {

    /** Tope de entregas con fotos que se piden a logística (las más recientes). */
    private static final int MAX_ENTREGAS = 500;
    private static final int FOTOS_POR_PAGINA = 24;

    private final LogisticaClient logisticaClient;
    private final EntidadesClient entidadesClient;

    public GaleriaController(LogisticaClient logisticaClient, EntidadesClient entidadesClient) {
        this.logisticaClient = logisticaClient;
        this.entidadesClient = entidadesClient;
    }

    @GetMapping("/fotos")
    public String galeria(@RequestParam(name = "pagina", defaultValue = "1") int pagina, Model model) {
        try {
            Map<Long, String> entidades = entidadesClient.listarEntidades().stream()
                    .collect(Collectors.toMap(EntidadRespuesta::id, EntidadRespuesta::razonSocial, (a, b) -> a));
            // Una tarjeta por foto, de la entrega más reciente a la más vieja
            List<FotoDeEntrega> fotos = logisticaClient.listarEntregasRealizadas(true, null, MAX_ENTREGAS).stream()
                    .flatMap(e -> e.fotosVisibles().stream().map(f -> new FotoDeEntrega(f.rutaArchivo(), e.subcategoria(),
                            e.cantidadTexto(), entidades.getOrDefault(e.entidadBeneficiariaId(), "Entidad beneficiaria"),
                            e.fechaEntrega())))
                    .toList();

            int paginas = Math.max(1, (fotos.size() + FOTOS_POR_PAGINA - 1) / FOTOS_POR_PAGINA);
            int actual = Math.min(Math.max(pagina, 1), paginas);
            model.addAttribute("fotos", fotos.subList((actual - 1) * FOTOS_POR_PAGINA, Math.min(actual * FOTOS_POR_PAGINA, fotos.size())));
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
