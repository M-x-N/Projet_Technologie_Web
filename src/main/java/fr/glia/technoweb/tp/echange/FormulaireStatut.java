package fr.glia.technoweb.tp.echange;

import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

// corps de la requête de changement de statut, partagé par le web (paramètre) et HAL (JSON)
@Getter
@Setter
public class FormulaireStatut {

    @NotNull(message = "Le statut est obligatoire")
    private StatutAnnonce statut;
}
