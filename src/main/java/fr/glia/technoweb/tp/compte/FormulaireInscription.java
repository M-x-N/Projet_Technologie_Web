package fr.glia.technoweb.tp.compte;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FormulaireInscription {

    @NotBlank(message = "Le pseudo est obligatoire")
    @Size(max = 50, message = "Le pseudo ne doit pas dépasser 50 caractères")
    private String username;

    @NotBlank(message = "L'e-mail est obligatoire")
    @Email(message = "L'e-mail n'est pas valide")
    @Size(max = 254, message = "L'e-mail est trop long")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
    private String motDePasse;

    private String confirmation;

    boolean confirmationCorrecte() {
        return motDePasse != null && motDePasse.equals(confirmation);
    }
}
