package com.demo.etudiants.web;

import com.demo.etudiants.service.EtudiantService;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * GET /info : petit JSON utilise par les scripts de demo
 * (repartition de charge, mise a jour, persistance).
 * Exemple : {"pod":"jee-app-7f9c-abc12","noeud":"jee-demo-worker","version":"1.0","etudiants":5}
 */
@WebServlet("/info")
public class InfoServlet extends HttpServlet {

    @EJB
    private EtudiantService service;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().write(String.format(
                "{\"pod\":\"%s\",\"noeud\":\"%s\",\"version\":\"%s\",\"etudiants\":%d}",
                json(InfosConteneur.pod()), json(InfosConteneur.noeud()),
                json(InfosConteneur.version()), service.compter()));
    }

    private static String json(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
