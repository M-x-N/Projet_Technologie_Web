package fr.glia.technoweb.tp.annonce;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

// pages HTML des annonces, la version HAL est dans AnnonceApiController
@Controller
@RequestMapping("/annonces")
@RequiredArgsConstructor
public class AnnonceController {

    private final AnnonceService annonceService;

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    public String lister(@RequestParam(defaultValue = "0") int page, CriteresRecherche criteres, Model model) {
        Page<Annonce> annonces = annonceService.rechercher(criteres, page);
        model.addAttribute("annonces", annonces);
        // pour préremplir le formulaire et choisir le message quand la liste est vide
        model.addAttribute("criteres", criteres);
        model.addAttribute("etats", Etat.values());
        model.addAttribute("modesRemise", ModeRemise.values());
        // liens de pagination qui gardent les critères (null s'il n'y a pas de page)
        model.addAttribute("urlPrecedente", annonces.hasPrevious() ? urlPage(annonces.getNumber() - 1) : null);
        model.addAttribute("urlSuivante", annonces.hasNext() ? urlPage(annonces.getNumber() + 1) : null);
        return "annonce/liste";
    }

    private static String urlPage(int page) {
        return UrlRecherche.courante().replaceQueryParam("page", page).toUriString();
    }

    @GetMapping(value = "/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String afficher(@PathVariable Long id, Model model) {
        model.addAttribute("annonce", annonceService.trouver(id));
        return "annonce/detail";
    }
}
