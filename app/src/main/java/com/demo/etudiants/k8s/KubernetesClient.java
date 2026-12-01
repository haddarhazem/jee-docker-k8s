package com.demo.etudiants.k8s;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.time.Duration;
import java.util.Collection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

/**
 * Petit client de l'API Kubernetes, sans bibliotheque externe.
 *
 * Dans un pod, Kubernetes monte automatiquement l'identite du ServiceAccount :
 *   /var/run/secrets/kubernetes.io/serviceaccount/token      (jeton d'acces)
 *   /var/run/secrets/kubernetes.io/serviceaccount/ca.crt     (certificat du cluster)
 *   /var/run/secrets/kubernetes.io/serviceaccount/namespace  (namespace du pod)
 * et l'adresse de l'API dans KUBERNETES_SERVICE_HOST / KUBERNETES_SERVICE_PORT.
 * Les droits de ce jeton sont limites par le Role defini dans k8s/03-rbac.yaml.
 */
@ApplicationScoped
public class KubernetesClient {

    private static final Path SA = Path.of("/var/run/secrets/kubernetes.io/serviceaccount");

    private volatile HttpClient http;

    /** Vrai quand l'application tourne dans un pod Kubernetes (faux avec Docker Compose). */
    public boolean disponible() {
        return System.getenv("KUBERNETES_SERVICE_HOST") != null && Files.exists(SA.resolve("token"));
    }

    public String namespace() {
        try {
            return Files.readString(SA.resolve("namespace")).trim();
        } catch (IOException e) {
            return "default";
        }
    }

    public JsonObject get(String chemin) throws IOException {
        return envoyer(requete(chemin).GET().build());
    }

    public JsonObject patch(String chemin, String corps, String typeContenu) throws IOException {
        return envoyer(requete(chemin)
                .header("Content-Type", typeContenu)
                .method("PATCH", HttpRequest.BodyPublishers.ofString(corps))
                .build());
    }

    public JsonObject delete(String chemin) throws IOException {
        return envoyer(requete(chemin).DELETE().build());
    }

    private HttpRequest.Builder requete(String chemin) throws IOException {
        String hote = System.getenv("KUBERNETES_SERVICE_HOST");
        String port = System.getenv().getOrDefault("KUBERNETES_SERVICE_PORT", "443");
        if (hote.contains(":")) {
            hote = "[" + hote + "]"; // adresse IPv6
        }
        // Le jeton est relu a chaque appel : Kubernetes le renouvelle regulierement.
        String jeton = Files.readString(SA.resolve("token")).trim();
        return HttpRequest.newBuilder(URI.create("https://" + hote + ":" + port + chemin))
                .timeout(Duration.ofSeconds(4))
                .header("Authorization", "Bearer " + jeton)
                .header("Accept", "application/json");
    }

    private JsonObject envoyer(HttpRequest requete) throws IOException {
        try {
            HttpResponse<String> reponse = client().send(requete, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (reponse.statusCode() >= 300) {
                throw new KubernetesException(reponse.statusCode(), reponse.body());
            }
            try (JsonReader lecteur = Json.createReader(new StringReader(reponse.body()))) {
                return lecteur.readObject();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Appel a l'API Kubernetes interrompu", e);
        }
    }

    private HttpClient client() throws IOException {
        HttpClient c = http;
        if (c == null) {
            synchronized (this) {
                if (http == null) {
                    http = HttpClient.newBuilder()
                            .sslContext(contexteTls())
                            .connectTimeout(Duration.ofSeconds(3))
                            .build();
                }
                c = http;
            }
        }
        return c;
    }

    /** Fait confiance uniquement a l'autorite de certification du cluster (ca.crt). */
    private static SSLContext contexteTls() throws IOException {
        try (InputStream in = Files.newInputStream(SA.resolve("ca.crt"))) {
            Collection<? extends Certificate> certificats = CertificateFactory.getInstance("X.509").generateCertificates(in);
            KeyStore magasin = KeyStore.getInstance(KeyStore.getDefaultType());
            magasin.load(null, null);
            int i = 0;
            for (Certificate cert : certificats) {
                magasin.setCertificateEntry("ca-" + i++, cert);
            }
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(magasin);
            SSLContext ssl = SSLContext.getInstance("TLS");
            ssl.init(null, tmf.getTrustManagers(), null);
            return ssl;
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Configuration TLS impossible", e);
        }
    }

    /** Erreur renvoyee par l'API (ex. 403 si le Role n'autorise pas l'action). */
    public static class KubernetesException extends IOException {
        private final int statut;

        public KubernetesException(int statut, String corps) {
            super("API Kubernetes : HTTP " + statut + " " + (corps.length() > 300 ? corps.substring(0, 300) : corps));
            this.statut = statut;
        }

        public int statut() {
            return statut;
        }
    }
}
