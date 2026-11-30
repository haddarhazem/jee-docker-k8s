package com.demo.etudiants.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entite JPA : une ligne de la table "etudiant" dans PostgreSQL.
 * La table est creee par le script SQL d'initialisation de PostgreSQL
 * (et non par Hibernate) pour que plusieurs pods puissent demarrer en meme temps.
 */
@Entity
@Table(name = "etudiant")
@NamedQueries({
        @NamedQuery(name = "Etudiant.findAll", query = "SELECT e FROM Etudiant e ORDER BY e.id DESC"),
        @NamedQuery(name = "Etudiant.count", query = "SELECT COUNT(e) FROM Etudiant e"),
        @NamedQuery(name = "Etudiant.countByEmail",
                query = "SELECT COUNT(e) FROM Etudiant e WHERE LOWER(e.email) = LOWER(:email) AND (:id IS NULL OR e.id <> :id)")
})
public class Etudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 100)
    private String filiere;

    @Column(name = "date_inscription", nullable = false, updatable = false)
    private LocalDateTime dateInscription;

    @PrePersist
    void avantInsertion() {
        if (dateInscription == null) {
            dateInscription = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }

    public LocalDateTime getDateInscription() { return dateInscription; }
}
