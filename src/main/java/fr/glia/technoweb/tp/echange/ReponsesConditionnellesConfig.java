package fr.glia.technoweb.tp.echange;

import java.io.IOException;
import java.time.Duration;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// réponses conditionnelles (ETag / If-None-Match) et Cache-Control des lectures HAL
// seules les lectures JSON sont concernées : les pages HTML dépendent de la session (CSRF, navigation)
@Configuration
class ReponsesConditionnellesConfig {

    // ressources lisibles sans connexion : cache partagé autorisé (CDN, reverse proxy)
    static final String[] PUBLIQUES = { "/lots", "/lots/*", "/annonces", "/annonces/*" };
    // ressources réservées aux connectés : jamais dans un cache partagé
    static final String[] PRIVEES = { "/utilisateurs/*", "/favoris", "/favoris/*", "/conversations",
            "/conversations/*", "/recherches", "/recherches/*", "/notifications", "/notifications/*" };

    @Bean
    FilterRegistrationBean<ShallowEtagHeaderFilter> filtreEtag() {
        // calcule l'ETag du corps (hash) et répond 304 si If-None-Match correspond ; s'exécute après le
        // filtre de cache pour voir son Cache-Control
        ShallowEtagHeaderFilter filtre = new ShallowEtagHeaderFilter() {
            @Override
            protected boolean shouldNotFilter(HttpServletRequest requete) {
                return !lectureJson(requete);
            }
        };
        return enregistrer(filtre, 1, PUBLIQUES, PRIVEES);
    }

    @Bean
    FilterRegistrationBean<OncePerRequestFilter> filtreCache() {
        OncePerRequestFilter filtre = new OncePerRequestFilter() {
            @Override
            protected boolean shouldNotFilter(HttpServletRequest requete) {
                return !lectureJson(requete);
            }

            @Override
            protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse,
                    FilterChain chaine) throws ServletException, IOException {
                chaine.doFilter(requete, reponse);
                // seules les réponses 200 sont mises en cache (pas d'erreur 404 ou 401)
                if (reponse.getStatus() == HttpServletResponse.SC_OK) {
                    reponse.setHeader(HttpHeaders.CACHE_CONTROL, politique(requete).getHeaderValue());
                    // même URL, représentations différentes selon Accept (HTML ou HAL)
                    reponse.addHeader(HttpHeaders.VARY, HttpHeaders.ACCEPT);
                }
            }
        };
        return enregistrer(filtre, 2, PUBLIQUES, PRIVEES);
    }

    private static CacheControl politique(HttpServletRequest requete) {
        String chemin = requete.getRequestURI().substring(requete.getContextPath().length());
        // une personne connectée reçoit des liens qui lui sont propres (favori, contacter...) : jamais partagé
        if (estPublique(chemin) && requete.getUserPrincipal() == null) {
            // le client peut réutiliser 1 minute, puis revalide par ETag
            return CacheControl.maxAge(Duration.ofMinutes(1)).cachePublic();
        }
        // toujours revalidé : le contenu dépend de l'utilisateur connecté
        return CacheControl.noCache().cachePrivate();
    }

    // "/lots" et "/lots/*" couvrent la liste et le détail : même découpage que les motifs du filtre
    private static boolean estPublique(String chemin) {
        for (String motif : PUBLIQUES) {
            String racine = motif.replace("/*", "");
            if (chemin.equals(racine) || chemin.startsWith(racine + "/")) {
                return true;
            }
        }
        return false;
    }

    private static boolean lectureJson(HttpServletRequest requete) {
        String accept = requete.getHeader(HttpHeaders.ACCEPT);
        return HttpMethod.GET.matches(requete.getMethod()) && accept != null && accept.contains("json");
    }

    @SafeVarargs
    private static <F extends jakarta.servlet.Filter> FilterRegistrationBean<F> enregistrer(F filtre, int ordre,
            String[]... motifs) {
        FilterRegistrationBean<F> inscription = new FilterRegistrationBean<>(filtre);
        for (String[] groupe : motifs) {
            inscription.addUrlPatterns(groupe);
        }
        inscription.setOrder(ordre);
        return inscription;
    }
}
