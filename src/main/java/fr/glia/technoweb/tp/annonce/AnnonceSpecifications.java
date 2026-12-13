package fr.glia.technoweb.tp.annonce;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

/**
 * Traduit les critères de recherche en requête JPA. Chaque critère renseigné
 * ajoute une condition, et toutes les conditions doivent être vraies (ET).
 */
final class AnnonceSpecifications {

    private AnnonceSpecifications() {
    }

    static Specification<Annonce> depuis(CriteresRecherche criteres) {
        List<Specification<Annonce>> conditions = new ArrayList<>();
        if (criteres.texte() != null) {
            conditions.add(texteContient(criteres.texte()));
        }
        if (criteres.motCle() != null) {
            conditions.add(aLeMotCle(criteres.motCle()));
        }
        if (criteres.ville() != null) {
            conditions.add(champZoneEgal("ville", criteres.ville()));
        }
        if (criteres.region() != null) {
            conditions.add(champZoneEgal("region", criteres.region()));
        }
        if (criteres.etat() != null) {
            conditions.add((annonce, requete, cb) -> cb.equal(annonce.get("etat"), criteres.etat()));
        }
        if (criteres.modeRemise() != null) {
            conditions.add((annonce, requete, cb) -> cb.isMember(criteres.modeRemise(), annonce.get("modesRemise")));
        }
        // sans condition, allOf renvoie une spécification qui accepte tout
        return Specification.allOf(conditions);
    }

    // recherche dans le titre ou la description, sans tenir compte de la casse
    static Specification<Annonce> texteContient(String texte) {
        String motif = "%" + texte.toLowerCase(Locale.ROOT) + "%";
        return (annonce, requete, cb) -> cb.or(
                cb.like(cb.lower(annonce.get("titre")), motif),
                cb.like(cb.lower(annonce.get("description")), motif));
    }

    static Specification<Annonce> aLeMotCle(String motCle) {
        return (annonce, requete, cb) -> cb.isMember(motCle, annonce.get("motsCles"));
    }

    private static Specification<Annonce> champZoneEgal(String champ, String valeur) {
        return (annonce, requete, cb) -> cb.equal(
                cb.lower(annonce.get("zone").get(champ)), valeur.toLowerCase(Locale.ROOT));
    }
}
