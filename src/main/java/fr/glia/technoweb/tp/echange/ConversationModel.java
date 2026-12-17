package fr.glia.technoweb.tp.echange;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import com.fasterxml.jackson.annotation.JsonInclude;

import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import lombok.Getter;

// représentation HAL d'une conversation ; les messages ne figurent que sur le détail
@Getter
@Relation(collectionRelation = "conversations", itemRelation = "conversation")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConversationModel extends RepresentationModel<ConversationModel> {

    private final LocalDateTime dateCreation;
    private final String interesse;
    private final String donneur;
    private final StatutAnnonce statutDon;
    private final List<MessageModel> messages;

    // pas private : methodOn() doit pouvoir créer un proxy de cette classe
    ConversationModel(Conversation conversation, boolean complet) {
        this.dateCreation = conversation.getDateCreation();
        this.interesse = conversation.getInteresse().getUsername();
        this.donneur = conversation.getDonneur().getUsername();
        // le statut du don n'est chargé que sur le détail
        this.statutDon = complet ? conversation.statutDuDon() : null;
        this.messages = complet ? conversation.getMessages().stream().map(MessageModel::new).toList() : null;
    }

    public record MessageModel(String expediteur, String contenu, LocalDateTime dateEnvoi, boolean lu) {

        MessageModel(Message message) {
            this(message.getExpediteur().getUsername(), message.getContenu(), message.getDateEnvoi(),
                    message.isLu());
        }
    }
}
