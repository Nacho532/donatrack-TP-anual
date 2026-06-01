package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.models.rankings.RankingPersona;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RankingController {

    private RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @PostMapping("/incentives-service/rankings")
    public List<RankingPersona> generarRanking(@RequestParam int year, @RequestParam int month) {
        return rankingService.generarRanking(year, month);
    }

    @GetMapping("/incentives-service/rankings")
    public List<RankingPersona> obtenerRanking(@RequestParam int year, @RequestParam int month) {
        return rankingService.generarRanking(year, month);
    }


}
