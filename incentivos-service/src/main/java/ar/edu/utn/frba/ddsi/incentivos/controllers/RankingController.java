package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("incentives-service/ranking")
public class RankingController {

    private final RankingService rankingService;


    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }


}
