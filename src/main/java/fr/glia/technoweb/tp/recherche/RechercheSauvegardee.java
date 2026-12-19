package fr.glia.technoweb.tp.recherche;

import java.time.LocalDateTime;

import fr.glia.technoweb.tp.annonce.CriteresRecherche;
import fr.glia.technoweb.tp.compte.Utilisateur;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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
@Table(name = "recherche_sauvegardee")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RechercheSauvegardee {

    static final int NOM_MAX = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // verrouillage optimiste, sert aussi pour l'ETag
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proprietaire_id", nullable = false)
    private Utilisateur proprietaire;

    @Column(nullable = false, length = NOM_MAX)
    private String nom;

    @Embedded
    private CriteresSauvegardes criteres;

    // actives à la création, le propriétaire peut les couper
    @Column(nullable = false)
    private boolean notificationsActives = true;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    public RechercheSauvegardee(Utilisateur proprietaire, String nom, CriteresRecherche criteres) {
        this.proprietaire = proprietaire;
        this.nom = nom.strip();
        this.criteres = new CriteresSauvegardes(criteres);
        this.dateCreation = LocalDateTime.now();
    }

    public CriteresRecherche criteresRecherche() {
        return criteres.versCriteres();
    }

    void basculerNotifications() {
        notificationsActives = !notificationsActives;
    }

    void activerNotifications(boolean actives) {
        notificationsActives = actives;
    }
}
