package com.demo.etudiants.web;

/**
 * Informations sur le conteneur qui traite la requete.
 * C'est ce qui permet de "voir" Kubernetes pendant la demo :
 *  - POD_NAME / NODE_NAME : injectes par Kubernetes (Downward API)
 *  - HOSTNAME             : nom du conteneur (= nom du pod dans Kubernetes)
 *  - APP_VERSION / APP_COLOR : figes dans l'image Docker au moment du build
 */
public final class InfosConteneur {

    private InfosConteneur() {
    }

    public static String pod() {
        return env("POD_NAME", env("HOSTNAME", "local"));
    }

    public static String noeud() {
        return env("NODE_NAME", "docker");
    }

    public static String version() {
        return env("APP_VERSION", "dev");
    }

    public static String couleur() {
        String c = env("APP_COLOR", "#2563eb");
        // N'accepte qu'une couleur hexadecimale (la valeur est inseree dans le CSS)
        return c.matches("#[0-9a-fA-F]{6}") ? c : "#2563eb";
    }

    private static String env(String nom, String defaut) {
        String v = System.getenv(nom);
        return (v == null || v.isBlank()) ? defaut : v;
    }
}
