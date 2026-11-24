package ar.edu.utn.frba.ddsi.ssr.controllers;

import ar.edu.utn.frba.ddsi.ssr.clients.IncentivosClient;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RankingMensual;
import ar.edu.utn.frba.ddsi.ssr.dto.response.RankingResumen;
import ar.edu.utn.frba.ddsi.ssr.exceptions.OperacionRechazadaException;
import ar.edu.utn.frba.ddsi.ssr.exceptions.ServicioNoDisponibleException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Month;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Ranking mensual de donantes más activos e historial (pantalla P31, req. UI 19). Solo ADMIN (RolInterceptor en el
 * SSR y TokenInterceptor en incentivos).
 *
 * <p>Solo lee: el ranking lo genera y lo guarda incentivos-service al cierre de cada mes. Por defecto se muestra el
 * último mes cerrado (el anterior). El mes se elige con un formulario GET y con el historial de meses guardados:
 * la URL guarda la selección.</p>
 */
@Controller
@RequestMapping("/admin/ranking")
public class AdminRankingController {

    private static final String VISTA = "admin/ranking";
    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final Locale ES = Locale.forLanguageTag("es-AR");
    private static final int PRIMER_ANIO = 2000;
    private static final String SIN_SERVICIO = "No pudimos conectarnos con el servicio de incentivos. Probá de nuevo en unos minutos.";

    /** Opción del selector de mes. */
    public record OpcionMes(int numero, String nombre) {}

    /** Un mes del historial, con su nombre para mostrar. */
    public record MesHistorial(int anio, int mes, String nombre, int participantes) {}

    private final IncentivosClient incentivosClient;

    public AdminRankingController(IncentivosClient incentivosClient) {
        this.incentivosClient = incentivosClient;
    }

    @GetMapping
    public String ranking(@RequestParam(name = "anio", required = false) Integer anio,
                          @RequestParam(name = "mes", required = false) Integer mes,
                          Model model) {
        YearMonth actual = YearMonth.now(ARGENTINA);
        YearMonth elegido = actual.minusMonths(1);
        if (anio != null || mes != null) {
            if (anio == null || mes == null || mes < 1 || mes > 12 || anio < PRIMER_ANIO || anio > actual.getYear()) {
                model.addAttribute("error", "Elegí un mes y un año válidos. Se muestra el último mes cerrado.");
            } else {
                elegido = YearMonth.of(anio, mes);
            }
        }

        model.addAttribute("anio", elegido.getYear());
        model.addAttribute("mes", elegido.getMonthValue());
        model.addAttribute("periodo", nombre(elegido));
        model.addAttribute("mesAbierto", !elegido.isBefore(actual));
        model.addAttribute("meses", Arrays.stream(Month.values())
                .map(m -> new OpcionMes(m.getValue(), capitalizar(m.getDisplayName(TextStyle.FULL_STANDALONE, ES))))
                .toList());
        model.addAttribute("primerAnio", PRIMER_ANIO);
        model.addAttribute("anioActual", actual.getYear());

        try {
            Optional<RankingMensual> ranking = incentivosClient.obtenerRanking(elegido.getYear(), elegido.getMonthValue());
            model.addAttribute("ranking", ranking.orElse(null));
            List<RankingResumen> historial = incentivosClient.historial();
            model.addAttribute("historial", historial.stream()
                    .map(r -> new MesHistorial(r.anio(), r.mes(), nombre(YearMonth.of(r.anio(), r.mes())), r.participantes()))
                    .toList());
        } catch (OperacionRechazadaException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("historial", List.of());
        } catch (ServicioNoDisponibleException e) {
            model.addAttribute("error", SIN_SERVICIO);
            model.addAttribute("historial", List.of());
        }
        return VISTA;
    }

    /** "Octubre de 2026". */
    /**
     * Calcula el ranking del mes elegido en el momento, sin esperar el proceso del día 1 (la consigna pide poder
     * dispararlo a demanda). Del mes en curso queda parcial y se recalcula al cierre.
     */
    @PostMapping("/generar")
    public String generar(@RequestParam(name = "anio") int anio, @RequestParam(name = "mes") int mes,
                          RedirectAttributes redirect) {
        try {
            incentivosClient.generarRanking(anio, mes);
            redirect.addFlashAttribute("exito", "Ranking de " + nombre(YearMonth.of(anio, mes)) + " generado.");
        } catch (OperacionRechazadaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (ServicioNoDisponibleException e) {
            redirect.addFlashAttribute("error", SIN_SERVICIO);
        } catch (java.time.DateTimeException e) {
            redirect.addFlashAttribute("error", "Elegí un mes y un año válidos.");
        }
        return "redirect:/admin/ranking?anio=" + anio + "&mes=" + mes;
    }

    private static String nombre(YearMonth mes) {
        return capitalizar(mes.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, ES)) + " de " + mes.getYear();
    }

    private static String capitalizar(String texto) {
        return texto.isEmpty() ? texto : texto.substring(0, 1).toUpperCase(ES) + texto.substring(1);
    }
}
