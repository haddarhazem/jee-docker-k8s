package com.demo.etudiants.web;

import jakarta.annotation.Resource;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import javax.sql.DataSource;

/**
 * Sondes de sante utilisees par Kubernetes :
 *  - /health/live  (liveness)  : "le serveur WildFly repond-il ?"
 *                                Si non -> Kubernetes REDEMARRE le conteneur.
 *  - /health/ready (readiness) : "le pod peut-il servir des requetes ?" (base joignable)
 *                                Si non -> Kubernetes RETIRE le pod du Service
 *                                (plus de trafic), sans le redemarrer.
 */
@WebServlet(urlPatterns = {"/health/live", "/health/ready"})
public class HealthServlet extends HttpServlet {

    @Resource(lookup = "java:jboss/datasources/EtudiantsDS")
    private DataSource dataSource;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");

        if (req.getServletPath().endsWith("/live")) {
            resp.getWriter().write("{\"status\":\"UP\",\"check\":\"live\"}");
            return;
        }

        try (Connection c = dataSource.getConnection()) {
            if (c.isValid(2)) {
                resp.getWriter().write("{\"status\":\"UP\",\"check\":\"ready\",\"database\":\"UP\"}");
                return;
            }
        } catch (Exception e) {
            log("Readiness : base de donnees injoignable : " + e.getMessage());
        }
        resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        resp.getWriter().write("{\"status\":\"DOWN\",\"check\":\"ready\",\"database\":\"DOWN\"}");
    }
}
