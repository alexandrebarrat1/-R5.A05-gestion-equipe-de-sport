package Barrat.R5_A05_gestion_equipe_de_sport.vue;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import Barrat.R5_A05_gestion_equipe_de_sport.exception.RessourceConflictException;
import Barrat.R5_A05_gestion_equipe_de_sport.model.Commentaire;
import Barrat.R5_A05_gestion_equipe_de_sport.model.Joueur;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.CommentaireRepository;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.JoueurRepository;
import jakarta.validation.Valid;

@RestController
public class ApiCommentaire {
	
	public static RessourceConflictException getThrowIdIntrouvable() {
		return new RessourceConflictException("Commentaire introuvable");
	}


	@Autowired
	private CommentaireRepository commentaireRepository;
	
	@Autowired
	private JoueurRepository joueurRepository;
	
	@PostMapping("/joueur/{idJoueur}/commentaire")
	public Commentaire postCommentaire(@PathVariable Long idJoueur,
	                                   @Valid @RequestBody Commentaire commentaire) {
	    Joueur joueur = joueurRepository.findById(idJoueur)
	            .orElseThrow(() -> ApiJoueur.getThrowIdIntrouvable());

	    commentaire.setIdCommentaire(null);
	    commentaire.setDateAvis(Date.valueOf(LocalDate.now()));
	    commentaire.setJoueur(joueur);

	    return commentaireRepository.save(commentaire);
	}
	
	@GetMapping("/commentaire")
    public List<Commentaire> getAll() {
        return commentaireRepository.findAll();
    }
	
	@GetMapping("/commentaire/{id}")
    public Commentaire getOne(@PathVariable Long id, Authentication auth) {
		Commentaire commentaire = commentaireRepository.findById(id).orElseThrow(() -> ApiCommentaire.getThrowIdIntrouvable());
		ApiJoueur.verifierAccesJoueur(commentaire.getJoueur().getIdJoueur(), auth);
        return commentaire;
    }
	
	@GetMapping("/joueur/{id}/commentaire")
    public List<Commentaire> getCommentByJoueur(@PathVariable Long id, Authentication auth) {
		ApiJoueur.verifierAccesJoueur(id, auth);
		List<Commentaire> commentaires = commentaireRepository.findByJoueur_IdJoueur(id);
        return commentaires;
    }
	
	@DeleteMapping("/commentaire/{id}")
	public String deleteCommentaire(@PathVariable Long id) {
		this.assertCommentaireExiste(id);
		commentaireRepository.deleteById(id);
	    return "Commentaire d'id " + id + " a été supprimé avec succès";
	}
	
	private void assertCommentaireExiste(Long id) {
		if ( id ==  null || !commentaireRepository.existsById(id)) {
	        throw ApiCommentaire.getThrowIdIntrouvable();
	    }
	}
	
}
