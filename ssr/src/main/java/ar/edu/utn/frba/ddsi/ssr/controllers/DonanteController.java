package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.DonacionesClient;
import ar.edu.utn.frba.ddsi.ssr.clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.ssr.clients.LogisticaClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonacionEnDeposito;
import ar.edu.utn.frba.ddsi.ssr.dto.response.DonanteResumen;
import ar.edu.utn.frba.ddsi.ssr.dto.response.EntregaEnCamino;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import ar.edu.utn.frba.ddsi.ssr.services.DonanteEnSesion;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Panel del donante (pantalla P10, req. UI 5–9). Solo DONANTE (RolInterceptor en el SSR; en los servicios, la regla
 * del token y el chequeo de que el donante sea el de la cuenta).
 *
 * <p>Junta lo de tres servicios: las últimas donaciones (donaciones), la categoría y la misión en curso (incentivos,
 * solo persona humana) y las entregas en camino (logística). Cada parte se pide por separado: si un servicio no
 * responde, solo esa sección muestra el aviso.</p>
 */
@Controller
public class DonanteController {

    /** Cuántas donaciones recientes se muestran en el panel. */
    static final int ULTIMAS = 5;

    private final DonanteEnSesion donanteEnSesion;
    private final DonacionesClient donacionesClient;
    private final IncentivosClient incentivosClient;
    private final LogisticaClient logisticaClient;

    public DonanteController(DonanteEnSesion donanteEnSesion, DonacionesClient donacionesClient,
                             IncentivosClient incentivosClient, LogisticaClient logisticaClient) {
        this.donanteEnSesion = donanteEnSesion;
        this.donacionesClient = donacionesClient;
        this.incentivosClient = incentivosClient;
        this.logisticaClient = logisticaClient;
    }

    @GetMapping("/donante")
    public String inicio(HttpSession sesion, Model model) {
        Optional<DonanteResumen> donante;
        try {
            donante = donanteEnSesion.donante(sesion);
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("error", "No pudimos cargar tus datos. Probá de nuevo en unos minutos.");
            return "donante/inicio";
        }
        if (donante.isEmpty()) {
            model.addAttribute("sinPerfil", true);
            return "donante/inicio";
        }
        Long id = donante.get().id();
        model.addAttribute("donante", donante.get());

        try {
            List<DonacionEnDeposito> donaciones = donacionesClient.listarDonaciones(List.of(), id, null, List.of());
            model.addAttribute("totalDonaciones", donaciones.size());
            model.addAttribute("ultimas", donaciones.stream()
                    .sorted(Comparator.comparing(DonacionEnDeposito::id, Comparator.nullsLast(Comparator.reverseOrder())))
                    .limit(ULTIMAS).toList());
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("sinDonaciones", true);
        }
        if (donante.get().esPersona()) {
            // Sin respuesta de incentivos (o sin actividad todavía) la sección muestra un aviso
            model.addAttribute("misiones", incentivosClient.misiones(id).orElse(null));
        }
        try {
            List<EntregaEnCamino> enCamino = logisticaClient.enCaminoDelDonante(id);
            model.addAttribute("enCamino", enCamino);
        } catch (OperacionRechazadaException | ServicioNoDisponibleException e) {
            model.addAttribute("sinLogistica", true);
        }
        return "donante/inicio";
    }
}
