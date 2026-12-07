package Barrat.R5_A05_gestion_equipe_de_sport.vue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.StatsMatchs;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.StatsMatchsRepository;

@RestController
public class ApiStatistique {
	
	@Autowired
	private StatsMatchsRepository statsMatchsRepository;

	@GetMapping("/stats/match")
	public StatsMatchs getParticipation() {
		return statsMatchsRepository.getStatsMatchs();
	}
}
