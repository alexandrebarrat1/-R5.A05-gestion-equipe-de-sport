package Barrat.R5_A05_gestion_equipe_de_sport.security;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

public class UserJoueur extends User {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private final Long id;

    public UserJoueur(String login, String mdp, String role, Long id) {
        super(login, mdp, AuthorityUtils.createAuthorityList("ROLE_" + role));
        this.id = id;
    }

    public Long getId() {
        return id;
    }
    
    public void idJoueur() {
    	
    }
}
