package fr.glia.technoweb.tp.echange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// corps JSON d'un message à envoyer
public record MessageRequete(
        @NotBlank(message = "Le message est obligatoire")
        @Size(max = 2000, message = "Le message ne doit pas dépasser 2000 caractères")
        String contenu) {
}
