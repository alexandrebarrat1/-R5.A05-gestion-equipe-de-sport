package Barrat.R5_A05_gestion_equipe_de_sport.vue;


import org.springframework.security.access.AccessDeniedException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import Barrat.R5_A05_gestion_equipe_de_sport.exception.RessourceConflictException;
import Barrat.R5_A05_gestion_equipe_de_sport.exception.RessourceIntrouvableException;
import Barrat.R5_A05_gestion_equipe_de_sport.model.Joueur;
import Barrat.R5_A05_gestion_equipe_de_sport.model.MotDePasse;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.JoueurRepository;
import Barrat.R5_A05_gestion_equipe_de_sport.security.UserJoueur;
import jakarta.validation.Valid;
import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.JoueurCreeAvecMdp;


@RestController
public class ApiJoueur {
	
	@Autowired
	private JoueurRepository joueurRepository;
	
	public static RessourceIntrouvableException getThrowIdIntrouvable() {
		return new RessourceIntrouvableException("Joueur introuvable");
	}
	
	public static RessourceConflictException getThrowConflictLicence() {
		return new RessourceConflictException("Numéro de licence déjà utilisé");
	}
	
	public static void verifierAccesJoueur(Long id, Authentication auth) {
		boolean estProf = auth.getAuthorities().stream()
		        .anyMatch(a -> a.getAuthority().equals("ROLE_entraineur"));

		boolean estMoi = auth.getPrincipal() instanceof UserJoueur j && id.equals(j.getId());

		if (!estProf && !estMoi) {
		    throw new AccessDeniedException("Vous ne pouvez regarder que votre fiche personnelle");
		}
	}

	@GetMapping("/joueur")
    public List<Joueur> getAll() {
		
        return joueurRepository.findAll();
    }
	
	@GetMapping("/joueur/{id}")
	public Joueur getOne(@PathVariable Long id, Authentication auth) throws AccessDeniedException {

		ApiJoueur.verifierAccesJoueur(id, auth);
	    
	    Joueur joueur = joueurRepository.findById(id)
	            .orElseThrow(() -> ApiJoueur.getThrowIdIntrouvable());
	    
	    return joueur;
	}

	
	@PostMapping("/joueur")
	public JoueurCreeAvecMdp postJoueur(@Valid @RequestBody Joueur joueur) {
		joueur.setIdJoueur(null);
		this.assertConflitNumLicence(joueur);
		String mdp = MotDePasse.generer(12);
		joueur.setMdp(new BCryptPasswordEncoder().encode(mdp));
	    return new JoueurCreeAvecMdp(joueurRepository.save(joueur), mdp);
	}

	@PutMapping("/joueur")
	public Joueur putJoueur(@Valid @RequestBody Joueur joueur) {
		this.assertJoueurExiste(joueur.getIdJoueur());
		Joueur existant = joueurRepository.findById(joueur.getIdJoueur()).orElseThrow(() -> ApiJoueur.getThrowIdIntrouvable()); 

	    if (!existant.getNumeroLicence().equals(joueur.getNumeroLicence())) {
	        assertConflitNumLicence(joueur);
	    }
	    joueur.setCommentaires(existant.getCommentaires());
	    return joueurRepository.save(joueur);
	}
	
	@DeleteMapping("/joueur/{id}")
	public String deleteJoueur(@PathVariable Long id) {
		this.assertJoueurExiste(id);
	    joueurRepository.deleteById(id);
	    return "Joueur d'id " + id + " a été supprimé avec succès";
	}

	private void assertJoueurExiste(Long id) {
		if ( id ==  null || !joueurRepository.existsById(id)) {
	        throw ApiJoueur.getThrowIdIntrouvable();
	    }
	}
	
	private void assertConflitNumLicence(Joueur joueur) {
		if (joueurRepository.existsByNumeroLicence(joueur.getNumeroLicence())) {
		    throw ApiJoueur.getThrowConflictLicence();
		}
	}
	
	

}
