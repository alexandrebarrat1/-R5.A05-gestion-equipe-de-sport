package Barrat.R5_A05_gestion_equipe_de_sport.vue;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import Barrat.R5_A05_gestion_equipe_de_sport.exception.RequeteInvalideException;
import Barrat.R5_A05_gestion_equipe_de_sport.exception.RessourceIntrouvableException;
import Barrat.R5_A05_gestion_equipe_de_sport.model.Joueur;
import Barrat.R5_A05_gestion_equipe_de_sport.model.Prof;
import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.ConnexionDto;
import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.UpdateMDP;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.JoueurRepository;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.ProfRepository;
import Barrat.R5_A05_gestion_equipe_de_sport.security.JwtDTO;
import Barrat.R5_A05_gestion_equipe_de_sport.security.TokenGenerator;
import Barrat.R5_A05_gestion_equipe_de_sport.security.UserJoueur;
import jakarta.validation.Valid;

@RestController
public class ApiAuth {

    private final AuthenticationManager authenticationManager;
    private final TokenGenerator tokenGenerator;
    
    @Autowired
	private JoueurRepository joueurRepository;
    
    @Autowired
	private ProfRepository profRepository;
    
    BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ApiAuth(AuthenticationManager authenticationManager, TokenGenerator tokenGenerator) {
        this.authenticationManager = authenticationManager;
        this.tokenGenerator = tokenGenerator;
    }

    @PostMapping("/auth/login")
    public JwtDTO postJwtDTO(@Valid @RequestBody ConnexionDto connexion) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(connexion.login(), connexion.mdp()));

        String token = tokenGenerator.generateJwtToken(auth);

        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        
        if (auth.getPrincipal() instanceof UserJoueur joueur) {
        	return new JwtDTO(token, connexion.login(), roles, joueur.getId());
        }
        return new JwtDTO(token, connexion.login(), roles);
    }
    
    @PatchMapping("/auth/mdp")
    public String updateMdp(@Valid @RequestBody UpdateMDP dto, Authentication auth) {

		if (auth.getPrincipal() instanceof UserJoueur userJoueur) {
            Joueur joueur = this.joueurRepository.findById(userJoueur.getId())
                    .orElseThrow(() -> new RessourceIntrouvableException("Joueur introuvable"));

            verifierAncienMdp(dto.oldMdp(), joueur.getMdp());
            joueur.setMdp(this.passwordEncoder.encode(dto.newMdp()));
            this.joueurRepository.save(joueur);
        } else {
            Prof prof = this.profRepository.findByLogin(auth.getName())
                    .orElseThrow(() -> new RessourceIntrouvableException("Entraîneur introuvable"));

            verifierAncienMdp(dto.oldMdp(), prof.getMdp());
            prof.setMdp(this.passwordEncoder.encode(dto.newMdp()));
            this.profRepository.save(prof);
        }
        return "Le mot de passe a été modifié";
    }

    private void verifierAncienMdp(String saisi, String hashStocke) {
        if (!this.passwordEncoder.matches(saisi, hashStocke)) {
            throw new RequeteInvalideException("L'ancien mot de passe est incorrect");
        }
    }
}
