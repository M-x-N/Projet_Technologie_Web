package fr.glia.technoweb.tp.echange;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Check;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.compte.Utilisateur;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
// une conversation porte soit sur une annonce, soit sur un lot (xor)
// au plus une conversation par couple (intéressé, annonce ou lot)
@Check(constraints = "(annonce_id IS NULL AND lot_id IS NOT NULL) OR (annonce_id IS NOT NULL AND lot_id IS NULL)")
@Table(name = "conversation", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "interesse_id", "annonce_id" }),
        @UniqueConstraint(columnNames = { "interesse_id", "lot_id" }) })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // verrouillage optimiste, sert aussi pour l'ETag
    @Version
    private Long version;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "interesse_id", nullable = false)
    private Utilisateur interesse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "annonce_id")
    private Annonce annonce;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lot_id")
    private Lot lot;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "conversation_id", nullable = false)
    @OrderBy("dateEnvoi, id")
    private List<Message> messages = new ArrayList<>();

    public static Conversation surAnnonce(Utilisateur interesse, Annonce annonce) {
        Conversation conversation = new Conversation(interesse);
        conversation.annonce = annonce;
        return conversation;
    }

    public static Conversation surLot(Utilisateur interesse, Lot lot) {
        Conversation conversation = new Conversation(interesse);
        conversation.lot = lot;
        return conversation;
    }

    private Conversation(Utilisateur interesse) {
        this.interesse = interesse;
        this.dateCreation = LocalDateTime.now();
    }

    public Message ajouterMessage(Utilisateur expediteur, String contenu) {
        Message message = new Message(expediteur, contenu);
        messages.add(message);
        return message;
    }

    public Utilisateur getDonneur() {
        return annonce != null ? annonce.getAuteur() : lot.getDonneur();
    }

    // statut de l'objet ou du lot dont on discute
    public StatutAnnonce statutDuDon() {
        return annonce != null ? annonce.getStatut() : lot.statut();
    }

    public boolean participe(String username) {
        return interesse.getUsername().equals(username) || getDonneur().getUsername().equals(username);
    }

    public long nonLusPour(String username) {
        return messages.stream()
                .filter(m -> !m.isLu() && !m.getExpediteur().getUsername().equals(username))
                .count();
    }

    public void marquerLusPour(String username) {
        messages.stream()
                .filter(m -> !m.getExpediteur().getUsername().equals(username))
                .forEach(Message::marquerLu);
    }
}
