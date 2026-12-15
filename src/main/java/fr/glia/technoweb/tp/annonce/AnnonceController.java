package fr.glia.technoweb.tp.annonce;

import java.security.Principal;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// pages HTML des annonces, la version HAL est dans AnnonceApiController
@Controller
@RequestMapping("/annonces")
@RequiredArgsConstructor
public class AnnonceController {

    private static final String VUE_FORMULAIRE = "annonce/formulaire";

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

    // GET /annonces/** est public dans la configuration de sécurité : on protège ici
    @GetMapping(value = "/miennes", produces = MediaType.TEXT_HTML_VALUE)
    @PreAuthorize("isAuthenticated()")
    public String miennes(@RequestParam(defaultValue = "0") int page, Principal utilisateur, Model model) {
        Page<Annonce> annonces = annonceService.mesAnnonces(utilisateur.getName(), page);
        model.addAttribute("annonces", annonces);
        model.addAttribute("urlPrecedente", annonces.hasPrevious() ? urlPage(annonces.getNumber() - 1) : null);
        model.addAttribute("urlSuivante", annonces.hasNext() ? urlPage(annonces.getNumber() + 1) : null);
        return "annonce/miennes";
    }

    @GetMapping(value = "/nouvelle", produces = MediaType.TEXT_HTML_VALUE)
    @PreAuthorize("isAuthenticated()")
    public String nouvelle(Model model) {
        model.addAttribute("formulaire", new FormulaireAnnonce());
        return afficherFormulaire(model);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public String publier(@Valid @ModelAttribute("formulaire") FormulaireAnnonce formulaire, BindingResult erreurs,
            Principal utilisateur, Model model, RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            return afficherFormulaire(model);
        }
        Annonce annonce = annonceService.publier(utilisateur.getName(), formulaire);
        // message affiché une seule fois, sur la page de l'annonce
        redirection.addFlashAttribute("message", "Votre annonce a été publiée.");
        return "redirect:/annonces/" + annonce.getId();
    }

    private String afficherFormulaire(Model model) {
        model.addAttribute("etats", Etat.values());
        model.addAttribute("modesRemise", ModeRemise.values());
        return VUE_FORMULAIRE;
    }
}
