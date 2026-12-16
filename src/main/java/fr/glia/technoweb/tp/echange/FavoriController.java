package fr.glia.technoweb.tp.echange;

import java.security.Principal;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/favoris")
@RequiredArgsConstructor
class FavoriController {

    private final FavoriService favoriService;

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    String lister(@RequestParam(defaultValue = "0") int page, Principal utilisateur, Model model) {
        model.addAttribute("annonces", favoriService.favoris(utilisateur.getName(), page).map(Favori::getAnnonce));
        return "favori/liste";
    }

    @PostMapping("/{annonceId}")
    String ajouter(@PathVariable Long annonceId, Principal utilisateur) {
        favoriService.ajouter(utilisateur.getName(), annonceId);
        return "redirect:/annonces/" + annonceId;
    }

    @PostMapping("/{annonceId}/retrait")
    String retirer(@PathVariable Long annonceId, Principal utilisateur) {
        favoriService.retirer(utilisateur.getName(), annonceId);
        return "redirect:/annonces/" + annonceId;
    }
}
