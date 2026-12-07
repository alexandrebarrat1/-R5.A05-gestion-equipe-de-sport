package Barrat.R5_A05_gestion_equipe_de_sport.model.dto;

public interface StatJoueur {
    Long getIdJoueur();
    String getPostePrefere();
    Long getTitularisations();
    Long getRemplacements();
    Double getMoyenneEvaluation();
    Double getPourcentageVictoires();
    Long getSelectionsConsecutives();
    
    public default StatJoueurDto toDto() {
	    return new StatJoueurDto(
	            this.getIdJoueur(),
	            this.getPostePrefere(),
	            this.getTitularisations() != null ? this.getTitularisations() : 0L,
	            this.getRemplacements() != null ? this.getRemplacements() : 0L,
	            this.getMoyenneEvaluation() != null ? this.getMoyenneEvaluation() : 0.0,
	            this.getPourcentageVictoires() != null ? this.getPourcentageVictoires() : 0.0,
	            this.getSelectionsConsecutives() != null ? this.getSelectionsConsecutives() : 0L);
	}
}
