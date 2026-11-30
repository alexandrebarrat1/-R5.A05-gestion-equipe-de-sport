package Barrat.R5_A05_gestion_equipe_de_sport.security;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.JoueurRepository;
import Barrat.R5_A05_gestion_equipe_de_sport.model.repository.ProfRepository;

@Service
public class R505UserDetailsService implements UserDetailsService {


    
    @Autowired
    private final ProfRepository profRepository;
    
    @Autowired
    private final JoueurRepository joueurRepository;

    public R505UserDetailsService(PasswordEncoder encoder, JoueurRepository joueurRepository, ProfRepository profRepository) {
		this.profRepository = profRepository;
		this.joueurRepository = joueurRepository;
    }
    
    @Override
    public UserDetails loadUserByUsername(String login) {
        return profRepository.findByLogin(login)
                .<UserDetails>map(p -> User.withUsername(p.getLogin())
                        .password(p.getMdp())          
                        .roles("entraineur")
                        .build())
                .or(() -> joueurRepository.findByNumeroLicence(login)
                        .map(j -> User.withUsername(j.getNumeroLicence())
                                .password(j.getMdp())
                                .roles("joueur")
                                .build()))
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
    }

}

