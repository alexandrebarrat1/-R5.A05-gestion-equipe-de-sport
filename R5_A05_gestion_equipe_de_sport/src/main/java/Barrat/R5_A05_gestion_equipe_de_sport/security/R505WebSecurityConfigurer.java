package Barrat.R5_A05_gestion_equipe_de_sport.security;

import java.time.Instant;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import io.jsonwebtoken.io.IOException;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableMethodSecurity
public class R505WebSecurityConfigurer {

    @Bean
    public R505OncePerRequestFilter authenticationJwtTokenFilter() {
        return new R505OncePerRequestFilter();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, DaoAuthenticationProvider provider, JwtAuthEntryPoint unauthorizedHandler) throws Exception {
        http.cors(cors -> cors.disable()).csrf(csrf -> csrf.disable())
                .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                	    .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                	    .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                	    .requestMatchers(HttpMethod.PATCH, "/auth/mdp").hasAnyRole("entraineur", "joueur")
                	    .requestMatchers(HttpMethod.GET, "/joueur").hasRole("entraineur")
                        .requestMatchers(HttpMethod.GET, "/joueur/*").hasAnyRole("entraineur", "joueur")
                        .requestMatchers(HttpMethod.GET, "/commentaire/*").hasAnyRole("entraineur", "joueur")
                        .requestMatchers(HttpMethod.GET, "/joueur/*/commentaire").hasAnyRole("entraineur", "joueur")
                        .requestMatchers(HttpMethod.GET, "/match").hasAnyRole("entraineur", "joueur")
                        .requestMatchers(HttpMethod.GET, "/match/*").hasAnyRole("entraineur", "joueur")
                        .requestMatchers(HttpMethod.GET, "/match/*/participations/*").hasAnyRole("entraineur", "joueur")
                        .requestMatchers(HttpMethod.GET, "/match/*/participations").hasAnyRole("entraineur", "joueur")
                        .requestMatchers(HttpMethod.GET, "/joueur/*/participations").hasAnyRole("entraineur", "joueur")
                        .requestMatchers(HttpMethod.GET, "/stats/match").hasAnyRole("entraineur", "joueur")
                        .requestMatchers(HttpMethod.GET, "/stats/joueur/*").hasAnyRole("entraineur", "joueur")
                        .anyRequest().hasRole("entraineur"))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                            ecrireErreur(res, HttpStatus.UNAUTHORIZED, "Authentification requise ou token invalide"))
                        .accessDeniedHandler((req, res, ex) ->
                            ecrireErreur(res, HttpStatus.FORBIDDEN, "Vous n'avez pas les droits pour cette action")));;

        http.authenticationProvider(provider);
        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    
    private static void ecrireErreur(HttpServletResponse res, HttpStatus status, String message) throws IOException, java.io.IOException {
        res.setStatus(status.value());
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write(String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\"}",
                Instant.now(), status.value(), status.getReasonPhrase(), message));
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(R505UserDetailsService userDetailsService) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
