package fr.glia.technoweb.tp.compte;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import lombok.Getter;

// profil public : jamais d'e-mail, de hash ni de préférences
@Getter
@Relation(collectionRelation = "utilisateurs", itemRelation = "utilisateur")
public class UtilisateurModel extends RepresentationModel<UtilisateurModel> {

    private final String username;

    // pas private : methodOn() doit pouvoir créer un proxy de cette classe
    UtilisateurModel(Utilisateur utilisateur) {
        this.username = utilisateur.getUsername();
    }
}
