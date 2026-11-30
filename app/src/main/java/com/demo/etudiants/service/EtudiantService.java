package com.demo.etudiants.service;

import com.demo.etudiants.model.Etudiant;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

/**
 * Couche metier (EJB sans etat) : chaque methode s'execute dans une transaction JTA
 * geree par WildFly. La connexion a PostgreSQL passe par la datasource
 * "java:jboss/datasources/EtudiantsDS" configuree dans l'image Docker.
 */
@Stateless
public class EtudiantService {

    @PersistenceContext(unitName = "etudiantsPU")
    private EntityManager em;

    public List<Etudiant> lister() {
        return em.createNamedQuery("Etudiant.findAll", Etudiant.class).getResultList();
    }

    public long compter() {
        return em.createNamedQuery("Etudiant.count", Long.class).getSingleResult();
    }

    public Optional<Etudiant> trouver(Long id) {
        return Optional.ofNullable(em.find(Etudiant.class, id));
    }

    /** Vrai si un autre etudiant (id different) utilise deja cet email. */
    public boolean emailDejaUtilise(String email, Long idExclu) {
        return em.createNamedQuery("Etudiant.countByEmail", Long.class)
                .setParameter("email", email)
                .setParameter("id", idExclu)
                .getSingleResult() > 0;
    }

    public void enregistrer(Etudiant etudiant) {
        if (etudiant.getId() == null) {
            em.persist(etudiant);
        } else {
            Etudiant existant = em.find(Etudiant.class, etudiant.getId());
            if (existant != null) {
                existant.setNom(etudiant.getNom());
                existant.setPrenom(etudiant.getPrenom());
                existant.setEmail(etudiant.getEmail());
                existant.setFiliere(etudiant.getFiliere());
            }
        }
    }

    public void supprimer(Long id) {
        Etudiant e = em.find(Etudiant.class, id);
        if (e != null) {
            em.remove(e);
        }
    }
}
