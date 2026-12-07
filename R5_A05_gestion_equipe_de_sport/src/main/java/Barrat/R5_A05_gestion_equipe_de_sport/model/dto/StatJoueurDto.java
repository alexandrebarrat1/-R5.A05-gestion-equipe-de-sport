package Barrat.R5_A05_gestion_equipe_de_sport.model.dto;

public record StatJoueurDto(
		long idJoueur, 
		String postePrefere, 
		Long titularisations,
		Long remplacements,
		Double moyenneEvaluation,
		Double pourcentageVictoires,
		Long selectionsConsecutives) {
	

	public static StatJoueurDto vide(long idJoueur) {
	    return new StatJoueurDto(idJoueur, null, 0L, 0L, 0.0, 0.0, 0L);
	}

}
