package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dtos.RankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.dtos.RankingResumenResponse;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Ranking mensual de donantes más activos (lo genera el proceso de cierre de mes y queda guardado). */
@RestController
@RequestMapping("/incentives-service/rankings")
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    /** Historial: meses con ranking guardado, del más reciente al más viejo. */
    @GetMapping
    public List<RankingResumenResponse> historial() {
        return rankingService.historial();
    }

    /** Ranking guardado de un mes (404 si no se generó). */
    @GetMapping("/{anio}/{mes}")
    public RankingResponse obtener(@PathVariable int anio, @PathVariable int mes) {
        return rankingService.obtener(anio, mes);
    }

    /** Genera (o vuelve a generar) a demanda el ranking de un mes que ya cerró. */
    @PostMapping("/{anio}/{mes}")
    public RankingResponse generar(@PathVariable int anio, @PathVariable int mes) {
        return rankingService.generar(anio, mes);
    }

    /** Público: los tres primeros del último ranking, para la sección destacada (landing). */
    @GetMapping("/destacados")
    public RankingResponse destacados() {
        return rankingService.destacados();
    }
}
