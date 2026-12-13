package fr.glia.technoweb.tp.echange;

import java.security.Principal;
import java.util.Set;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import fr.glia.technoweb.tp.annonce.AnnonceController;
import lombok.RequiredArgsConstructor;

// fournit aux pages d'annonces l'état « en favori » sans modifier leurs contrôleurs
@ControllerAdvice(assignableTypes = { AnnonceController.class, FavoriController.class })
@RequiredArgsConstructor
class FavorisAdvice {

    private final FavoriService favoriService;

    // null pour un visiteur anonyme : les pages n'affichent alors aucune action sur les favoris
    @ModelAttribute("idsFavoris")
    Set<Long> idsFavoris(Principal utilisateur) {
        return utilisateur == null ? null : favoriService.idsDesAnnonces(utilisateur.getName());
    }
}
