package fr.glia.technoweb.tp.recherche;

import org.springframework.web.util.UriComponentsBuilder;

import fr.glia.technoweb.tp.annonce.CriteresRecherche;

/**
 * Lien vers la liste des annonces filtrée par des critères : relance une recherche
 * sauvegardée avec les mêmes paramètres que le formulaire de recherche.
 */
final class UrlAnnonces {

    private UrlAnnonces() {
    }

    // seuls les critères renseignés apparaissent dans l'URL
    static String pour(CriteresRecherche criteres) {
        UriComponentsBuilder url = UriComponentsBuilder.fromPath("/annonces");
        ajouter(url, "texte", criteres.texte());
        ajouter(url, "motCle", criteres.motCle());
        ajouter(url, "ville", criteres.ville());
        ajouter(url, "region", criteres.region());
        ajouter(url, "etat", criteres.etat());
        ajouter(url, "modeRemise", criteres.modeRemise());
        return url.encode().build().toUriString();
    }

    private static void ajouter(UriComponentsBuilder url, String nom, Object valeur) {
        if (valeur != null) {
            url.queryParam(nom, valeur);
        }
    }
}
