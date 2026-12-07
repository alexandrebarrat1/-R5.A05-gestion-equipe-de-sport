package Barrat.R5_A05_gestion_equipe_de_sport.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import Barrat.R5_A05_gestion_equipe_de_sport.model.Match;
import Barrat.R5_A05_gestion_equipe_de_sport.model.dto.StatsMatchs;

public interface StatsMatchsRepository extends JpaRepository<Match, Integer> {

    @Query("""
        SELECT new Barrat.R5_A05_gestion_equipe_de_sport.model.dto.StatsMatchs(
            COALESCE(SUM(CASE WHEN m.resultat = 'Victoire' THEN 1 ELSE 0 END), 0),
            COALESCE(SUM(CASE WHEN m.resultat = 'Nul' THEN 1 ELSE 0 END), 0),
            COALESCE(SUM(CASE WHEN m.resultat = 'Défaite' THEN 1 ELSE 0 END), 0)
        )
        FROM Match m
    """)
    StatsMatchs getStatsMatchs();
}
