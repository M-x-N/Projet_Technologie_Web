package fr.glia.technoweb.tp.annonce;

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
    public String lister(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("annonces", annonceService.lister(page));
        return "annonce/liste";
    }

    @GetMapping(value = "/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String afficher(@PathVariable Long id, Model model) {
        model.addAttribute("annonce", annonceService.trouver(id));
        return "annonce/detail";
    }
}
