package fr.glia.technoweb.tp.echange;

import java.time.LocalDateTime;

import fr.glia.technoweb.tp.compte.Utilisateur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "message")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // verrouillage optimiste, sert aussi pour l'ETag
    @Version
    private Long version;

    @Column(nullable = false, length = 2000)
    private String contenu;

    @Column(nullable = false)
    private LocalDateTime dateEnvoi;

    @Column(nullable = false)
    private boolean lu = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expediteur_id", nullable = false)
    private Utilisateur expediteur;

    // créé uniquement par Conversation.ajouterMessage
    Message(Utilisateur expediteur, String contenu) {
        this.expediteur = expediteur;
        this.contenu = contenu;
        this.dateEnvoi = LocalDateTime.now();
    }

    void marquerLu() {
        this.lu = true;
    }
}
