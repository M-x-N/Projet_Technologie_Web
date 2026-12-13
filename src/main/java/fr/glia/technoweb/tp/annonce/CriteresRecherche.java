package fr.glia.technoweb.tp.annonce;

import java.util.Locale;

/**
 * Filtres de recherche des annonces, tous facultatifs. Construits par Spring à
 * partir des paramètres de la requête (?texte=velo&etat=BON_ETAT...).
 * Les champs vides du formulaire arrivent en "" : on les ramène à null.
 */
public record CriteresRecherche(
        String texte,
        String motCle,
        String ville,
        String region,
        Etat etat,
        ModeRemise modeRemise) {

    public CriteresRecherche {
        texte = nettoyer(texte);
        // les mots-clés sont stockés en minuscules
        motCle = nettoyer(motCle) == null ? null : motCle.strip().toLowerCase(Locale.ROOT);
        ville = nettoyer(ville);
        region = nettoyer(region);
    }

    public static CriteresRecherche aucun() {
        return new CriteresRecherche(null, null, null, null, null, null);
    }

    public boolean estVide() {
        return texte == null && motCle == null && ville == null && region == null
                && etat == null && modeRemise == null;
    }

    private static String nettoyer(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.strip();
    }
}
