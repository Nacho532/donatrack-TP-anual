package ar.edu.utn.frba.ddsi.incentivos.infrastructure;

import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MonthlyRankingJob {

    private final RankingService rankingService;

    public MonthlyRankingJob(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @Scheduled(cron = "59 59 23 L * ?")
    public void generateRanking(){
        rankingService.generateRanking();
    }
}
