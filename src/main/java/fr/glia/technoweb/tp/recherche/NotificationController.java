package fr.glia.technoweb.tp.recherche;

import java.security.Principal;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

// pages HTML des notifications ; /notifications n'est pas public dans la configuration de sécurité
@Controller
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    public String lister(Principal utilisateur, Model model) {
        model.addAttribute("notifications", notificationService.lister(utilisateur.getName()));
        return "notification/liste";
    }

    // un formulaire HTML n'envoie que GET ou POST : le marquage est une sous-ressource
    @PostMapping("/{id}/lue")
    public String marquerLue(@PathVariable Long id, Principal utilisateur) {
        notificationService.marquerLue(utilisateur.getName(), id);
        return "redirect:/notifications";
    }
}
