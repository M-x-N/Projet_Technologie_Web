package fr.glia.technoweb.tp.echange;

import java.time.LocalDateTime;

import fr.glia.technoweb.tp.annonce.Annonce;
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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
// au plus un favori par couple (utilisateur, annonce)
@Table(name = "favori", uniqueConstraints = @UniqueConstraint(columnNames = { "utilisateur_id", "annonce_id" }))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Favori {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // verrouillage optimiste, sert aussi pour l'ETag
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "annonce_id", nullable = false)
    private Annonce annonce;

    @Column(nullable = false)
    private LocalDateTime dateAjout;

    public Favori(Utilisateur utilisateur, Annonce annonce) {
        this.utilisateur = utilisateur;
        this.annonce = annonce;
        this.dateAjout = LocalDateTime.now();
    }
}
