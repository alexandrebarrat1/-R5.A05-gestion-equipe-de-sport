package Barrat.R5_A05_gestion_equipe_de_sport.model.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import Barrat.R5_A05_gestion_equipe_de_sport.model.Prof;

public interface ProfRepository extends JpaRepository<Prof, Long> {
	boolean existsByLogin(String login);
	Optional<Prof> findByLogin(String login);
}
