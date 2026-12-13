package fr.glia.technoweb.tp.annonce;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * URL de la requête en cours avec tous ses paramètres. Sert de base aux liens de
 * pagination (HTML et HAL) pour que les critères de recherche soient conservés.
 */
final class UrlRecherche {

    private UrlRecherche() {
    }

    static UriComponentsBuilder courante() {
        UriComponentsBuilder url = ServletUriComponentsBuilder.fromCurrentRequestUri();
        // on repart des paramètres reçus plutôt que de la query string brute
        var requete = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        requete.getParameterMap().forEach((nom, valeurs) -> url.queryParam(nom, (Object[]) valeurs));
        return url;
    }
}
