package ar.edu.utn.frba.ddsi.clienteliviano.controllers;

import ar.edu.utn.frba.ddsi.clienteliviano.dto.MesRankingDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.dto.RankingPersonaDTO;
import ar.edu.utn.frba.ddsi.clienteliviano.services.IncentivosClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/admin/ranking")
public class AdminRankingController {

    private static final int MESES_EN_HISTORIAL = 12;
    private static final DateTimeFormatter FORMATO_ETIQUETA =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-AR"));

    private final IncentivosClientService incentivosClientService;

    public AdminRankingController(IncentivosClientService incentivosClientService) {
        this.incentivosClientService = incentivosClientService;
    }

    @GetMapping
    public String ranking(@RequestParam(required = false) String mes, Model model) {
        YearMonth actual = YearMonth.now();
        YearMonth elegido = parsearMes(mes, actual);

        model.addAttribute("meses", ultimosMeses(actual));
        model.addAttribute("mesElegido", elegido.toString());
        model.addAttribute("etiquetaMes", etiqueta(elegido));
        model.addAttribute("mesEnCurso", elegido.equals(actual));

        try {
            List<RankingPersonaDTO> ranking = incentivosClientService.obtenerRanking(elegido.getYear(), elegido.getMonthValue())
                    .stream()
                    .sorted(Comparator.comparingInt(RankingPersonaDTO::misionesCompletadas).reversed())
                    .toList();
            model.addAttribute("ranking", ranking);
        } catch (RestClientException e) {
            System.err.println("Error al obtener el ranking: " + e.getMessage());
            model.addAttribute("ranking", List.of());
            model.addAttribute("mensajeError", "No se pudo obtener el ranking. El servicio de incentivos no respondió.");
        }
        return "admin/ranking";
    }

    // Un mes inválido o futuro cae en el mes actual
    private YearMonth parsearMes(String mes, YearMonth actual) {
        if (mes == null) {
            return actual;
        }
        try {
            YearMonth parseado = YearMonth.parse(mes);
            return parseado.isAfter(actual) ? actual : parseado;
        } catch (DateTimeParseException e) {
            return actual;
        }
    }

    private List<MesRankingDTO> ultimosMeses(YearMonth actual) {
        return IntStream.range(0, MESES_EN_HISTORIAL)
                .mapToObj(actual::minusMonths)
                .map(m -> new MesRankingDTO(m.toString(), etiqueta(m)))
                .toList();
    }

    // "octubre 2026" -> "Octubre 2026"
    private String etiqueta(YearMonth mes) {
        String texto = mes.format(FORMATO_ETIQUETA);
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
