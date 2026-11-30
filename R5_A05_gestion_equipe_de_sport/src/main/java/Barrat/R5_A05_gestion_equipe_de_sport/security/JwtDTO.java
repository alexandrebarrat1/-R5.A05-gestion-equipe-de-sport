package Barrat.R5_A05_gestion_equipe_de_sport.security;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JwtDTO {
    private final String token;
	private final String type = "Bearer";
    private final String username;
    private final List<String> roles;
    private final Long idJoueur;

    public JwtDTO(String token, String username, List<String> roles) {
        this(token, username, roles, null);
    }

    public JwtDTO(String token, String username, List<String> roles, Long idJoueur) {
        this.token = token;
        this.username = username;
        this.roles = roles;
        this.idJoueur = idJoueur;
    }
    
    public String getToken() {
		return token;
	}

	public String getType() {
		return type;
	}

	public String getUsername() {
		return username;
	}

	public List<String> getRoles() {
		return roles;
	}

	public Long getIdJoueur() {
		return idJoueur;
	}
}
