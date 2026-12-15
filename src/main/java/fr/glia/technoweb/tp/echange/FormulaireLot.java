package fr.glia.technoweb.tp.echange;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FormulaireLot {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 255, message = "Le titre est trop long")
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
    private String description;

    private Set<Long> annonceIds = new HashSet<>();

    static FormulaireLot depuis(Lot lot) {
        FormulaireLot formulaire = new FormulaireLot();
        formulaire.titre = lot.getTitre();
        formulaire.description = lot.getDescription();
        lot.getAnnonces().forEach(a -> formulaire.annonceIds.add(a.getId()));
        return formulaire;
    }
}
