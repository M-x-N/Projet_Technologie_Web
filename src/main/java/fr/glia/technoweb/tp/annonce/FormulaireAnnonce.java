package fr.glia.technoweb.tp.annonce;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import fr.glia.technoweb.tp.compte.Utilisateur;
import lombok.Getter;
import lombok.Setter;

/**
 * Données saisies dans le formulaire de publication. L'auteur n'en fait pas partie :
 * c'est toujours l'utilisateur connecté.
 */
@Getter
@Setter
public class FormulaireAnnonce {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 100, message = "Le titre ne doit pas dépasser 100 caractères")
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
    private String description;

    @NotNull(message = "L'état est obligatoire")
    private Etat etat;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 100, message = "La ville ne doit pas dépasser 100 caractères")
    private String ville;

    @NotBlank(message = "La région est obligatoire")
    @Size(max = 100, message = "La région ne doit pas dépasser 100 caractères")
    private String region;

    @NotBlank(message = "Le pays est obligatoire")
    @Size(max = 100, message = "Le pays ne doit pas dépasser 100 caractères")
    private String pays = "France";

    @NotEmpty(message = "Choisissez au moins un mode de remise")
    private Set<ModeRemise> modesRemise = new HashSet<>();

    // mots-clés séparés par des virgules, facultatifs
    @Size(max = 500, message = "Les mots-clés ne doivent pas dépasser 500 caractères")
    private String motsCles;

    // formulaire prérempli pour la modification
    static FormulaireAnnonce depuis(Annonce annonce) {
        FormulaireAnnonce formulaire = new FormulaireAnnonce();
        formulaire.titre = annonce.getTitre();
        formulaire.description = annonce.getDescription();
        formulaire.etat = annonce.getEtat();
        formulaire.ville = annonce.getZone().getVille();
        formulaire.region = annonce.getZone().getRegion();
        formulaire.pays = annonce.getZone().getPays();
        formulaire.modesRemise = new HashSet<>(annonce.getModesRemise());
        formulaire.motsCles = String.join(", ", annonce.getMotsCles());
        return formulaire;
    }

    Annonce versAnnonce(Utilisateur auteur) {
        return new Annonce(auteur, titre.strip(), description.strip(), etat, zone(),
                MotsCles.depuisSaisie(motsCles), modesRemise);
    }

    void appliquerA(Annonce annonce) {
        annonce.modifier(titre.strip(), description.strip(), etat, zone(), MotsCles.depuisSaisie(motsCles),
                modesRemise);
    }

    private ZoneGeo zone() {
        return new ZoneGeo(ville.strip(), region.strip(), pays.strip());
    }
}
