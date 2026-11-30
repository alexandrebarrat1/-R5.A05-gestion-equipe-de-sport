package Barrat.R5_A05_gestion_equipe_de_sport;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import Barrat.R5_A05_gestion_equipe_de_sport.model.Prof;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.ProfRepository;

@SpringBootApplication
public class R5A05GestionEquipeDeSportApplication {

    public static void main(String[] args) {
        SpringApplication.run(R5A05GestionEquipeDeSportApplication.class, args);
    }

    @Bean
    CommandLineRunner initProf(ProfRepository profRepository,
                               PasswordEncoder passwordEncoder,
                               @Value("${prof.login}") String login,
                               @Value("${prof.mdp}") String mdp) {
        return args -> {
            if (!profRepository.existsByLogin(login)) {
                Prof prof = new Prof();
                prof.setLogin(login);
                prof.setMdp(passwordEncoder.encode(mdp));
                profRepository.save(prof);
            }
        };
    }
}
