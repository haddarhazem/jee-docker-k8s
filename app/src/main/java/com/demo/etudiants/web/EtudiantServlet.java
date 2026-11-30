package com.demo.etudiants.web;

import com.demo.etudiants.model.Etudiant;
import com.demo.etudiants.service.EtudiantService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controleur (MVC) : liste, ajout, modification et suppression des etudiants.
 *   GET  /etudiants                   -> liste
 *   GET  /etudiants?action=nouveau    -> formulaire vide
 *   GET  /etudiants?action=modifier&id=X -> formulaire pre-rempli
 *   POST /etudiants (action=enregistrer | supprimer)
 */
@WebServlet("/etudiants")
public class EtudiantServlet extends HttpServlet {

    @EJB
    private EtudiantService service;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ajouterInfosConteneur(req);
        String action = req.getParameter("action");

        if ("nouveau".equals(action)) {
            req.setAttribute("etudiant", new Etudiant());
            afficher("form", req, resp);
            return;
        }
        if ("modifier".equals(action)) {
            Long id = lireId(req);
            Etudiant e = id == null ? null : service.trouver(id).orElse(null);
            if (e == null) {
                resp.sendRedirect(req.getContextPath() + "/etudiants");
                return;
            }
            req.setAttribute("etudiant", e);
            afficher("form", req, resp);
            return;
        }

        req.setAttribute("etudiants", service.lister());
        req.setAttribute("message", req.getParameter("message"));
        afficher("list", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("supprimer".equals(action)) {
            Long id = lireId(req);
            if (id != null) {
                service.supprimer(id);
            }
            resp.sendRedirect(req.getContextPath() + "/etudiants?message=supprime");
            return;
        }

        // action = enregistrer (ajout ou modification)
        Etudiant e = new Etudiant();
        e.setId(lireId(req));
        e.setNom(nettoyer(req.getParameter("nom")));
        e.setPrenom(nettoyer(req.getParameter("prenom")));
        e.setEmail(nettoyer(req.getParameter("email")));
        e.setFiliere(nettoyer(req.getParameter("filiere")));

        List<String> erreurs = valider(e);
        if (!erreurs.isEmpty()) {
            ajouterInfosConteneur(req);
            req.setAttribute("etudiant", e);
            req.setAttribute("erreurs", erreurs);
            afficher("form", req, resp);
            return;
        }

        boolean ajout = e.getId() == null;
        service.enregistrer(e);
        // Post/Redirect/Get : evite la double soumission en cas de rafraichissement
        resp.sendRedirect(req.getContextPath() + "/etudiants?message=" + (ajout ? "ajoute" : "modifie"));
    }

    private List<String> valider(Etudiant e) {
        List<String> erreurs = new ArrayList<>();
        if (e.getNom().isEmpty()) erreurs.add("Le nom est obligatoire.");
        if (e.getPrenom().isEmpty()) erreurs.add("Le prénom est obligatoire.");
        if (e.getEmail().isEmpty()) {
            erreurs.add("L'email est obligatoire.");
        } else if (!e.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            erreurs.add("L'email n'est pas valide.");
        } else if (service.emailDejaUtilise(e.getEmail(), e.getId())) {
            erreurs.add("Cet email est déjà utilisé par un autre étudiant.");
        }
        if (e.getNom().length() > 100 || e.getPrenom().length() > 100 || e.getFiliere().length() > 100
                || e.getEmail().length() > 150) {
            erreurs.add("Un des champs est trop long.");
        }
        return erreurs;
    }

    private void ajouterInfosConteneur(HttpServletRequest req) {
        req.setAttribute("pod", InfosConteneur.pod());
        req.setAttribute("noeud", InfosConteneur.noeud());
        req.setAttribute("version", InfosConteneur.version());
        req.setAttribute("couleur", InfosConteneur.couleur());
        req.setAttribute("total", service.compter());
    }

    private void afficher(String vue, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + vue + ".jsp").forward(req, resp);
    }

    private static Long lireId(HttpServletRequest req) {
        try {
            String id = req.getParameter("id");
            return (id == null || id.isBlank()) ? null : Long.valueOf(id);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String nettoyer(String s) {
        return s == null ? "" : s.trim();
    }
}
