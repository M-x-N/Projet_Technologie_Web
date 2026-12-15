package fr.glia.technoweb.tp.echange;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import fr.glia.technoweb.tp.annonce.Annonce;
import fr.glia.technoweb.tp.annonce.StatutAnnonce;
import fr.glia.technoweb.tp.compte.Utilisateur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lot")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Lot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // verrouillage optimiste, sert aussi pour l'ETag
    @Version
    private Long version;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "donneur_id", nullable = false)
    private Utilisateur donneur;

    // relation portée côté Lot : Annonce reste inchangée
    // une annonce appartient à au plus un lot (unicité sur annonce_id)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "lot_annonce",
            joinColumns = @JoinColumn(name = "lot_id"),
            inverseJoinColumns = @JoinColumn(name = "annonce_id", nullable = false),
            uniqueConstraints = @UniqueConstraint(columnNames = "annonce_id"))
    private Set<Annonce> annonces = new HashSet<>();

    public Lot(String titre, String description, Utilisateur donneur, Set<Annonce> annonces) {
        this.titre = titre;
        this.description = description;
        this.donneur = donneur;
        this.annonces = new HashSet<>(annonces);
        this.dateCreation = LocalDateTime.now();
    }

    public void modifier(String titre, String description, Set<Annonce> annonces) {
        this.titre = titre;
        this.description = description;
        this.annonces.clear();
        this.annonces.addAll(annonces);
    }

    // dérivé des annonces : donné si toutes le sont, réservé dès qu'une est réservée ou donnée
    public StatutAnnonce statut() {
        if (annonces.stream().allMatch(a -> a.getStatut() == StatutAnnonce.DONNEE)) {
            return StatutAnnonce.DONNEE;
        }
        if (annonces.stream().allMatch(a -> a.getStatut() == StatutAnnonce.DISPONIBLE)) {
            return StatutAnnonce.DISPONIBLE;
        }
        return StatutAnnonce.RESERVEE;
    }
}
