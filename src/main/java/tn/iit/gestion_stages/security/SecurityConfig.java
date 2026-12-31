package tn.iit.gestion_stages.security;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tn.iit.gestion_stages.dto.ErreurDTO;
import tools.jackson.databind.json.JsonMapper;

// Deux entrées, l'API et les pages SSR, mais une seule connexion (session)
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // L'API : le navigateur l'appelle depuis l'interface CSR, servie par un autre serveur (Node).
    // Elle ne renvoie jamais de page HTML ni de redirection, seulement des codes HTTP et du JSON
    @Bean
    @Order(1)
    public SecurityFilterChain securiteApi(HttpSecurity http, ReglesAcces regles, JsonMapper json,
                                           CorsConfigurationSource corsApi) throws Exception {
        http.securityMatcher("/api/**");
        http.cors(cors -> cors.configurationSource(corsApi));

        // La première règle qui correspond à l'adresse est appliquée : l'ordre compte
        http.authorizeHttpRequests(acces -> acces
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()

                // API : espace de l'encadrant
                .requestMatchers("/api/encadrants/{id}/stagiaires/**", "/api/encadrants/{id}/stages/**",
                        "/api/encadrants/{id}/etapes/**", "/api/encadrants/{id}/reunions/**")
                .access(regles.encadrantLuiMeme())
                .requestMatchers(HttpMethod.GET, "/api/encadrants/{id}").access(regles.adminOuEncadrantLuiMeme())

                // API : espace de l'étudiant
                .requestMatchers(HttpMethod.GET, "/api/stagiaires/{id}/livrables").access(regles.stagiaireOuSonEncadrant())
                .requestMatchers("/api/stagiaires/{id}/livrables", "/api/stagiaires/{id}/stage",
                        "/api/stagiaires/{id}/avancement").access(regles.stagiaireLuiMeme())
                .requestMatchers(HttpMethod.GET, "/api/stagiaires/{id}").access(regles.adminOuStagiaireLuiMeme())

                // API : lecture d'un stage et de son suivi
                .requestMatchers("/api/stages/statistiques").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/stages/{id}", "/api/stages/{id}/etapes",
                        "/api/stages/{id}/reunions", "/api/stages/{id}/observations").access(regles.participantAuStage())

                // Le reste de l'API est réservé à l'administrateur
                .requestMatchers("/api/moi").authenticated()
                .anyRequest().hasRole("ADMIN"));

        http.formLogin(connexion -> connexion
                .loginProcessingUrl("/api/connexion")
                .usernameParameter("email")
                .passwordParameter("motDePasse")
                .successHandler((requete, reponse, compte) -> reponse.setStatus(HttpStatus.NO_CONTENT.value()))
                .failureHandler(connexionRefusee(json)));
        http.logout(deconnexion -> deconnexion
                .logoutUrl("/api/deconnexion")
                .logoutSuccessHandler((requete, reponse, compte) -> reponse.setStatus(HttpStatus.NO_CONTENT.value())));
        http.requestCache(cache -> cache.disable());

        // Protection CSRF : le JavaScript lit le jeton dans le cookie XSRF-TOKEN
        http.csrf(csrf -> csrf.spa());

        http.exceptionHandling(erreurs -> erreurs
                .authenticationEntryPoint((requete, reponse, erreur) ->
                        ecrire(reponse, json, HttpStatus.UNAUTHORIZED, "Vous devez vous connecter"))
                .accessDeniedHandler((requete, reponse, erreur) ->
                        ecrire(reponse, json, HttpStatus.FORBIDDEN, "Vous n'avez pas accès à cette page")));
        return http.build();
    }

    // Les pages SSR (Thymeleaf)
    @Bean
    @Order(2)
    public SecurityFilterChain securitePages(HttpSecurity http, ReglesAcces regles) throws Exception {
        http.authorizeHttpRequests(acces -> acces
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers("/connexion", "/css/**").permitAll()
                .requestMatchers("/entreprises/**", "/encadrants/**", "/stagiaires/**", "/stages/**").hasRole("ADMIN")
                .requestMatchers("/espace-encadrant/{id}/**").access(regles.encadrantLuiMeme())
                .requestMatchers("/espace-stagiaire/{id}/**").access(regles.stagiaireLuiMeme())
                .anyRequest().authenticated());

        http.formLogin(connexion -> connexion
                .loginPage("/connexion")
                .usernameParameter("email")
                .passwordParameter("motDePasse")
                .defaultSuccessUrl("/")
                .failureUrl("/connexion?erreur"));
        http.logout(deconnexion -> deconnexion
                .logoutUrl("/deconnexion")
                .logoutSuccessUrl("/connexion?deconnexion"));
        http.requestCache(cache -> cache.disable()); // après la connexion, toujours « / »

        // Protection CSRF : Thymeleaf ajoute le jeton aux formulaires.
        // Même réglage que l'API, car le jeton et la session sont partagés
        http.csrf(csrf -> csrf.spa());

        http.exceptionHandling(erreurs -> erreurs.accessDeniedHandler((requete, reponse, erreur) -> {
            reponse.setStatus(HttpStatus.FORBIDDEN.value());
            requete.getRequestDispatcher("/acces-refuse").forward(requete, reponse);
        }));
        return http.build();
    }

    // CORS : par défaut, le navigateur interdit à une page de localhost:3000 de lire
    // les réponses de localhost:8080. On autorise seulement l'adresse de notre interface
    @Bean
    public CorsConfigurationSource corsApi(@Value("${app.front.url}") String adresseFront) {
        CorsConfiguration regles = new CorsConfiguration();
        regles.setAllowedOrigins(List.of(adresseFront));
        regles.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        regles.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
        regles.setAllowCredentials(true); // pour recevoir le cookie de session
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", regles);
        return source;
    }

    // Mauvais mot de passe : 401. Base arrêtée : 503, car ce n'est pas la faute de l'utilisateur
    private AuthenticationFailureHandler connexionRefusee(JsonMapper json) {
        return (requete, reponse, erreur) -> {
            if (erreur instanceof AuthenticationServiceException) {
                ecrire(reponse, json, HttpStatus.SERVICE_UNAVAILABLE, "La base de données ne répond pas");
            } else {
                ecrire(reponse, json, HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect");
            }
        };
    }

    private static void ecrire(HttpServletResponse reponse, JsonMapper json, HttpStatus statut, String message)
            throws IOException {
        reponse.setStatus(statut.value());
        reponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        reponse.setCharacterEncoding("UTF-8");
        reponse.getWriter().write(json.writeValueAsString(new ErreurDTO(statut.value(), message, Map.of())));
    }
}
