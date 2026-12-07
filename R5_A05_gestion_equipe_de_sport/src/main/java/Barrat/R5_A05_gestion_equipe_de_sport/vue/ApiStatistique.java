package Barrat.R5_A05_gestion_equipe_de_sport.vue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.StatJoueur;
import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.StatJoueurDto;
import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.StatsMatchs;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.JoueurRepository;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.StatJoueurRepository;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.StatsMatchsRepository;

@RestController
public class ApiStatistique {
	
	@Autowired
	private StatsMatchsRepository statsMatchsRepository;
	
	@Autowired
	private StatJoueurRepository statJoueurRepository;
	
	@Autowired
	private JoueurRepository joueurRepository;

	@GetMapping("/stats/match")
	public StatsMatchs getStatsMatchs() {
		return statsMatchsRepository.getStatsMatchs();
	}
	
	@GetMapping("/stats/joueur/{id}")
	public StatJoueurDto getStatJoueur(@PathVariable Long id, Authentication auth) {
		ApiJoueur.verifierAccesJoueur(id, auth);
		if ( id ==  null || !joueurRepository.existsById(id)) {
	        throw ApiJoueur.getThrowIdIntrouvable();
	    }
		return statJoueurRepository.getStatJoueur(id)
		        .map(StatJoueur::toDto)
		        .orElseGet(() -> StatJoueurDto.vide(id));
	}
}
