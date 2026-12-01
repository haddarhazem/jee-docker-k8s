package com.demo.etudiants.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** GET /cluster : le tableau de bord en direct (les donnees arrivent ensuite par /api/cluster et /info). */
@WebServlet("/cluster")
public class ClusterPageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        InfosConteneur.preparerVue(req, "Cluster", "cluster", "page-cluster");
        req.getRequestDispatcher("/WEB-INF/views/cluster.jsp").forward(req, resp);
    }
}
