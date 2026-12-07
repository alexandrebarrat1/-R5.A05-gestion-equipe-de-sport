package Barrat.R5_A05_gestion_equipe_de_sport.model.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import Barrat.R5_A05_gestion_equipe_de_sport.model.Participation;
import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.StatJoueur;
import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.StatJoueurDto;

public interface StatJoueurRepository extends JpaRepository<Participation, Integer> {

	@Query(value = """
		    SELECT
			    p.joueur_id AS idJoueur,
			    (
			        SELECT p2.poste
			        FROM participation p2
			        WHERE p2.joueur_id = p.joueur_id
			        GROUP BY p2.poste
			        ORDER BY COUNT(*) DESC
			        LIMIT 1
			    ) AS postePrefere,
			    SUM(CASE WHEN p.poste = 'Remplaçant' THEN 0 ELSE 1 END) AS titularisations,
			    SUM(CASE WHEN p.poste = 'Remplaçant' THEN 1 ELSE 0 END) AS remplacements,
			    ROUND(AVG(CAST(p.evaluation AS DECIMAL(4,2))), 2) AS moyenneEvaluation,
			    ROUND(SUM(CASE WHEN m.resultat = 'Victoire' THEN 1 ELSE 0 END)
			          / NULLIF(COUNT(p.match_id), 0) * 100, 2) AS pourcentageVictoires,
			    (
			        SELECT COUNT(*)
			        FROM matchs m3
			        WHERE m3.date_match <= NOW()
			          AND m3.date_match > COALESCE((
			                SELECT MAX(m4.date_match)
			                FROM matchs m4
			                WHERE m4.date_match <= NOW()
			                  AND NOT EXISTS (
			                      SELECT 1
			                      FROM participation p3
			                      WHERE p3.match_id = m4.id_match
			                        AND p3.joueur_id = :idJoueur
			                  )
			              ), '1000-01-01')
			    ) AS selectionsConsecutives
			FROM participation p
			JOIN matchs m ON p.match_id = m.id_match
			WHERE p.joueur_id = :idJoueur
			  AND m.date_match <= NOW()
			GROUP BY p.joueur_id
		    """, nativeQuery = true)
	Optional<StatJoueur> getStatJoueur(@Param("idJoueur") long idJoueur);
		
}