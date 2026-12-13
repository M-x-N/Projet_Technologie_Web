package fr.glia.technoweb.tp.compte;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// lecture publique, toute écriture exige une connexion par formulaire
@Configuration
class SecurityConfig {

    @Bean
    SecurityFilterChain filtresDeSecurite(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(requetes -> requetes
                        .requestMatchers(HttpMethod.GET, "/annonces/**", "/lots/**", "/error").permitAll()
                        .requestMatchers("/login", "/inscription").permitAll()
                        .anyRequest().authenticated())
                .formLogin(formulaire -> formulaire.loginPage("/login"))
                .logout(Customizer.withDefaults());
        return http.build();
    }

    // préfixe {id} : accepte BCrypt (défaut) et {noop} pour les données de démo
    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
