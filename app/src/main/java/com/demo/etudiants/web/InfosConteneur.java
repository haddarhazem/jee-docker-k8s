package com.demo.etudiants.web;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Informations sur le conteneur qui traite la requete.
 * C'est ce qui permet de "voir" Kubernetes pendant la demo :
 *  - POD_NAME / NODE_NAME / POD_NAMESPACE : injectes par Kubernetes (Downward API)
 *  - HOSTNAME             : nom du conteneur (= nom du pod dans Kubernetes)
 *  - APP_VERSION          : figee dans l'image Docker au moment du build
 */
public final class InfosConteneur {

    private InfosConteneur() {
    }

    public static String pod() {
        return env("POD_NAME", env("HOSTNAME", "local"));
    }

    /** Code court du pod, comme un numero de maillot : jee-app-58979b45c5-x2k9z -> x2k9z */
    public static String code() {
        String p = pod();
        if (p.startsWith("jee-app-")) {
            return p.substring(p.lastIndexOf('-') + 1);
        }
        return p.length() > 12 ? p.substring(0, 12) : p;
    }

    public static String noeud() {
        return env("NODE_NAME", "docker");
    }

    public static String namespace() {
        return env("POD_NAMESPACE", "docker compose");
    }

    public static String version() {
        return env("APP_VERSION", "dev");
    }

    /** Attributs communs a toutes les vues (en-tete). */
    public static void preparerVue(HttpServletRequest req, String titre, String onglet, String classePage) {
        req.setAttribute("titre", titre);
        req.setAttribute("onglet", onglet);
        req.setAttribute("classePage", classePage);
        req.setAttribute("pod", pod());
        req.setAttribute("code", code());
        req.setAttribute("noeud", noeud());
        req.setAttribute("namespace", namespace());
        req.setAttribute("version", version());
    }

    private static String env(String nom, String defaut) {
        String v = System.getenv(nom);
        return (v == null || v.isBlank()) ? defaut : v;
    }
}
