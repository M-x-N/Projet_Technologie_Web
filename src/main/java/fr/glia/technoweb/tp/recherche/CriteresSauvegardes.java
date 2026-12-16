package fr.glia.technoweb.tp.recherche;

import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.annonce.Etat;
import fr.glia.technoweb.tp.annonce.ModeRemise;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Critères d'une recherche sauvegardée, stockés dans la table de la recherche.
 * On passe toujours par CriteresRecherche, qui normalise les valeurs.
 */
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CriteresSauvegardes {

    private String texte;
    private String motCle;
    private String ville;
    private String region;

    @Enumerated(EnumType.STRING)
    private Etat etat;

    @Enumerated(EnumType.STRING)
    private ModeRemise modeRemise;

    CriteresSauvegardes(CriteresRecherche criteres) {
        this.texte = criteres.texte();
        this.motCle = criteres.motCle();
        this.ville = criteres.ville();
        this.region = criteres.region();
        this.etat = criteres.etat();
        this.modeRemise = criteres.modeRemise();
    }

    public CriteresRecherche versCriteres() {
        return new CriteresRecherche(texte, motCle, ville, region, etat, modeRemise);
    }
}
