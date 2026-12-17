package fr.glia.technoweb.tp.echange;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/conversations")
@RequiredArgsConstructor
class ConversationController {

    private final ConversationService conversationService;

    @GetMapping
    String lister(@RequestParam(defaultValue = "0") int page, Principal utilisateur, Model model) {
        model.addAttribute("moi", utilisateur.getName());
        model.addAttribute("conversations", conversationService.listerAvecMessages(utilisateur.getName(), page));
        return "conversation/liste";
    }

    @GetMapping("/{id}")
    String fil(@PathVariable Long id, Principal utilisateur, Model model) {
        model.addAttribute("moi", utilisateur.getName());
        model.addAttribute("conversation", conversationService.consulter(utilisateur.getName(), id));
        return "conversation/fil";
    }

    @PostMapping("/{id}/messages")
    String repondre(@PathVariable Long id, @RequestParam String contenu, Principal utilisateur,
            RedirectAttributes redirection) {
        try {
            conversationService.envoyer(utilisateur.getName(), id, contenu);
        } catch (ConversationInvalideException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/conversations/" + id;
    }

    @PostMapping("/{id}/statut")
    String changerStatut(@PathVariable Long id, @Valid @ModelAttribute FormulaireStatut formulaireStatut,
            Principal utilisateur) {
        conversationService.changerStatutDuDon(utilisateur.getName(), id, formulaireStatut.getStatut());
        return "redirect:/conversations/" + id;
    }

    @PostMapping("/annonces/{annonceId}")
    String contacterSurAnnonce(@PathVariable Long annonceId, @RequestParam String contenu,
            Principal utilisateur, RedirectAttributes redirection) {
        try {
            Conversation conversation = conversationService.ouvrirSurAnnonce(utilisateur.getName(), annonceId, contenu);
            return "redirect:/conversations/" + conversation.getId();
        } catch (ConversationInvalideException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/annonces/" + annonceId;
        }
    }

    @PostMapping("/lots/{lotId}")
    String contacterSurLot(@PathVariable Long lotId, @RequestParam String contenu,
            Principal utilisateur, RedirectAttributes redirection) {
        try {
            Conversation conversation = conversationService.ouvrirSurLot(utilisateur.getName(), lotId, contenu);
            return "redirect:/conversations/" + conversation.getId();
        } catch (ConversationInvalideException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/lots/" + lotId;
        }
    }
}
