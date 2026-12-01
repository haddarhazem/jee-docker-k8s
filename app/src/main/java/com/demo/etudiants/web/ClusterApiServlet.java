package com.demo.etudiants.web;

import com.demo.etudiants.k8s.ClusterService;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * GET  /api/cluster : etat du cluster en JSON (lu par le tableau de bord chaque seconde).
 * POST /api/cluster : action de demonstration (scale, kill-pod, deploy, kill-db).
 *
 * Les actions exigent DEMO_ACTIONS=true (ConfigMap) et l'en-tete X-Demo-Action,
 * qu'un autre site ne peut pas envoyer sans autorisation CORS.
 */
@WebServlet("/api/cluster")
public class ClusterApiServlet extends HttpServlet {

    @Inject
    private ClusterService cluster;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        preparer(resp);
        if (!cluster.disponible()) {
            // Docker Compose : pas d'API Kubernetes, le tableau de bord montre seulement le trafic
            resp.getWriter().write(Json.createObjectBuilder()
                    .add("kubernetes", false)
                    .add("servedBy", InfosConteneur.pod())
                    .add("version", InfosConteneur.version())
                    .build().toString());
            return;
        }
        try {
            resp.getWriter().write(cluster.instantane().toString());
        } catch (IOException e) {
            log("Lecture du cluster impossible", e);
            erreur(resp, HttpServletResponse.SC_BAD_GATEWAY, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        preparer(resp);
        if (!cluster.actionsAutorisees()) {
            erreur(resp, HttpServletResponse.SC_FORBIDDEN, "Actions de démonstration désactivées (DEMO_ACTIONS).");
            return;
        }
        if (req.getHeader("X-Demo-Action") == null) {
            erreur(resp, HttpServletResponse.SC_FORBIDDEN, "En-tête X-Demo-Action manquant.");
            return;
        }
        String action = String.valueOf(req.getParameter("action"));
        try {
            String commande = switch (action) {
                case "scale" -> cluster.mettreAEchelle(Integer.parseInt(req.getParameter("replicas")));
                case "kill-pod" -> cluster.supprimerPod(req.getParameter("pod"));
                case "kill-db" -> cluster.supprimerBaseDeDonnees();
                case "deploy" -> cluster.deployer(String.valueOf(req.getParameter("version")));
                default -> throw new IllegalArgumentException("Action inconnue : " + action);
            };
            log("Action de demo : " + commande);
            resp.getWriter().write(Json.createObjectBuilder()
                    .add("ok", true)
                    .add("command", commande)
                    .build().toString());
        } catch (IllegalArgumentException e) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (IOException e) {
            log("Action " + action + " refusee", e);
            erreur(resp, HttpServletResponse.SC_BAD_GATEWAY, e.getMessage());
        }
    }

    private static void preparer(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
    }

    private static void erreur(HttpServletResponse resp, int statut, String message) throws IOException {
        resp.setStatus(statut);
        resp.getWriter().write(Json.createObjectBuilder()
                .add("ok", false)
                .add("error", message == null ? "Erreur" : message)
                .build().toString());
    }
}
