package fr.glia.technoweb.tp.compte;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/inscription")
@RequiredArgsConstructor
class InscriptionController {

    private static final String VUE = "compte/inscription";

    private final InscriptionService inscriptionService;

    @GetMapping
    String afficher(Model model) {
        model.addAttribute("formulaire", new FormulaireInscription());
        return VUE;
    }

    @PostMapping
    String inscrire(@Valid @ModelAttribute("formulaire") FormulaireInscription formulaire,
            BindingResult erreurs) {
        if (!erreurs.hasFieldErrors("motDePasse") && !formulaire.confirmationCorrecte()) {
            erreurs.rejectValue("confirmation", "different", "La confirmation ne correspond pas au mot de passe");
        }
        if (erreurs.hasErrors()) {
            return VUE;
        }
        try {
            inscriptionService.inscrire(formulaire);
        } catch (CompteDejaExistantException e) {
            erreurs.rejectValue(e.getChamp(), "existant", e.getMessage());
            return VUE;
        }
        return "redirect:/login?inscrit";
    }
}
