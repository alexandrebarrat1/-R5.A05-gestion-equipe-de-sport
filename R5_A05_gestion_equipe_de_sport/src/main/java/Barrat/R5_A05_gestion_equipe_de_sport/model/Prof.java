package Barrat.R5_A05_gestion_equipe_de_sport.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Prof {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProf = null;
	
	@Column(unique = true)
	@NotBlank(message = "Le login est obligatoire <login>")
	private String login;
	
	@NotBlank(message = "Le mot de passe est obligatoire <mdp>")
	private String mdp;
	
	public String getLogin() {
		return login;
	}
	
	public void setLogin(String login) {
		this.login = login;
	}
	
	public String getMdp() {
		return mdp;
	}
	
	public void setMdp(String mdp) {
		this.mdp = mdp;
	}
	
}
