package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dtos.DonorRankingReponse;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("incentives-service/ranking")
public class RankingController {

    private final RankingService rankingService;


    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @PostMapping
    public void generateRanking(){
        rankingService.generateRanking();
    }

    @GetMapping
    public List<DonorRankingReponse> getRanking(){
        return new ArrayList<DonorRankingReponse>();
    }
}
