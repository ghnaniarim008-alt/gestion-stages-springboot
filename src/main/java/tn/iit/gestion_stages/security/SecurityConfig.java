package tn.iit.gestion_stages.security;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import tools.jackson.databind.json.JsonMapper;
import tn.iit.gestion_stages.dto.ErreurDTO;

// Une seule connexion (session) pour les deux interfaces, SSR et CSR
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securite(HttpSecurity http, ReglesAcces regles, JsonMapper json) throws Exception {
        // Après la connexion, on revient seulement vers l'interface CSR ; sinon vers « / »
        HttpSessionRequestCache pageDemandee = new HttpSessionRequestCache();
        pageDemandee.setRequestMatcher(requete -> requete.getRequestURI().startsWith("/app/"));

        // La première règle qui correspond à l'adresse est appliquée : l'ordre compte
        http.authorizeHttpRequests(acces -> acces
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers("/connexion", "/css/**").permitAll()

                // Pages SSR
                .requestMatchers("/entreprises/**", "/encadrants/**", "/stagiaires/**", "/stages/**").hasRole("ADMIN")
                .requestMatchers("/espace-encadrant/{id}/**").access(regles.encadrantLuiMeme())
                .requestMatchers("/espace-stagiaire/{id}/**").access(regles.stagiaireLuiMeme())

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
                .requestMatchers("/api/**").hasRole("ADMIN")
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
        http.requestCache(cache -> cache.requestCache(pageDemandee));

        // Protection CSRF : Thymeleaf ajoute le jeton aux formulaires,
        // le JavaScript le lit dans le cookie XSRF-TOKEN
        http.csrf(csrf -> csrf.spa());

        http.exceptionHandling(erreurs -> erreurs
                .authenticationEntryPoint(nonConnecte(json))
                .accessDeniedHandler(accesRefuse(json)));
        return http.build();
    }

    // Pas connecté : 401 en JSON pour l'API, page de connexion pour le reste
    private AuthenticationEntryPoint nonConnecte(JsonMapper json) {
        AuthenticationEntryPoint versConnexion = new LoginUrlAuthenticationEntryPoint("/connexion");
        return (requete, reponse, erreur) -> {
            if (estApi(requete)) {
                ecrire(reponse, json, HttpStatus.UNAUTHORIZED, "Vous devez vous connecter");
            } else {
                versConnexion.commence(requete, reponse, erreur);
            }
        };
    }

    // Connecté mais pas autorisé : 403
    private AccessDeniedHandler accesRefuse(JsonMapper json) {
        return (requete, reponse, erreur) -> {
            if (estApi(requete)) {
                ecrire(reponse, json, HttpStatus.FORBIDDEN, "Vous n'avez pas accès à cette page");
            } else {
                reponse.setStatus(HttpStatus.FORBIDDEN.value());
                requete.getRequestDispatcher("/acces-refuse").forward(requete, reponse);
            }
        };
    }

    private static boolean estApi(HttpServletRequest requete) {
        return requete.getRequestURI().startsWith("/api/");
    }

    private static void ecrire(HttpServletResponse reponse, JsonMapper json, HttpStatus statut, String message)
            throws IOException {
        reponse.setStatus(statut.value());
        reponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        reponse.setCharacterEncoding("UTF-8");
        reponse.getWriter().write(json.writeValueAsString(new ErreurDTO(statut.value(), message, Map.of())));
    }
}
