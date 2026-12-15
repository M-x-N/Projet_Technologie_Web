package fr.glia.technoweb.tp.compte;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

// lecture publique, toute écriture exige une connexion par formulaire
// @PreAuthorize actif sur les services : le propriétaire seul modifie ses ressources
@Configuration
@EnableMethodSecurity
class SecurityConfig {

    @Bean
    SecurityFilterChain filtresDeSecurite(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(requetes -> requetes
                        .requestMatchers(HttpMethod.GET, "/lots/nouveau", "/lots/*/edition").authenticated()
                        .requestMatchers(HttpMethod.GET, "/annonces/**", "/lots/**").permitAll()
                        // page d'accueil (redirige vers les annonces) et feuilles de style, sans connexion
                        .requestMatchers(HttpMethod.GET, "/", "/css/**").permitAll()
                        // /error reçoit aussi les erreurs des écritures (méthode d'origine conservée)
                        .requestMatchers("/login", "/inscription", "/error").permitAll()
                        .anyRequest().authenticated())
                // les clients de l'API reçoivent un 401, pas une redirection vers le formulaire
                .exceptionHandling(erreurs -> erreurs
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), clientsApi())
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"), AnyRequestMatcher.INSTANCE))
                .formLogin(formulaire -> formulaire.loginPage("/login"))
                .logout(Customizer.withDefaults());
        return http.build();
    }

    // vrai si le client demande explicitement du JSON (absent ou "*/*" : navigateur ou inconnu)
    private static RequestMatcher clientsApi() {
        return requete -> {
            String accept = requete.getHeader(HttpHeaders.ACCEPT);
            return accept != null && accept.contains("json");
        };
    }

    // préfixe {id} dans le hash : BCrypt par défaut, le format reste évolutif
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
