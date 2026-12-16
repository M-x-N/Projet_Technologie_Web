package fr.glia.technoweb.tp.recherche;

import java.security.Principal;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;

// pages HTML des recherches sauvegardées ; /recherches n'est pas public dans la configuration de sécurité
@Controller
@RequestMapping("/recherches")
@RequiredArgsConstructor
public class RechercheController {

    private final RechercheService rechercheService;

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    public String lister(Principal utilisateur, Model model) {
        model.addAttribute("recherches", rechercheService.lister(utilisateur.getName()).stream()
                .map(recherche -> new LigneRecherche(recherche, UrlAnnonces.pour(recherche.criteresRecherche())))
                .toList());
        return "recherche/liste";
    }

    // un formulaire HTML n'envoie que GET ou POST : la bascule est une sous-ressource
    @PostMapping("/{id}/notifications")
    public String basculerNotifications(@PathVariable Long id, Principal utilisateur, RedirectAttributes redirection) {
        RechercheSauvegardee recherche = rechercheService.basculerNotifications(utilisateur.getName(), id);
        redirection.addFlashAttribute("message",
                recherche.isNotificationsActives() ? "Notifications activées." : "Notifications désactivées.");
        return "redirect:/recherches";
    }

    @PostMapping("/{id}/suppression")
    public String supprimer(@PathVariable Long id, Principal utilisateur, RedirectAttributes redirection) {
        rechercheService.supprimer(utilisateur.getName(), id);
        redirection.addFlashAttribute("message", "Votre recherche a été supprimée.");
        return "redirect:/recherches";
    }

    // une recherche et le lien qui la relance sur la liste des annonces
    public record LigneRecherche(RechercheSauvegardee recherche, String urlAnnonces) {
    }
}
