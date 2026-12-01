package com.demo.etudiants.k8s;

import com.demo.etudiants.web.InfosConteneur;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Lit l'etat reel du cluster (noeuds, pods, deploiement, volume, evenements)
 * et execute les actions de demonstration. Rien n'est simule : chaque etat
 * affiche par le tableau de bord vient de l'API Kubernetes.
 */
@ApplicationScoped
public class ClusterService {

    public static final String DEPLOIEMENT = "jee-app";
    public static final String IMAGE = "jee-app";
    public static final String POD_BDD = "postgres-0";
    public static final String PVC_BDD = "data-postgres-0";

    @Inject
    private KubernetesClient k8s;

    public boolean disponible() {
        return k8s.disponible();
    }

    public boolean actionsAutorisees() {
        return k8s.disponible() && "true".equalsIgnoreCase(System.getenv("DEMO_ACTIONS"));
    }

    // ------------------------------------------------------------------ lecture

    public JsonObject instantane() throws IOException {
        String ns = k8s.namespace();
        JsonObjectBuilder r = Json.createObjectBuilder()
                .add("kubernetes", true)
                .add("namespace", ns)
                .add("servedBy", InfosConteneur.pod())
                .add("actions", actionsAutorisees())
                .add("time", Instant.now().toString());

        r.add("deployment", deploiement(k8s.get("/apis/apps/v1/namespaces/" + ns + "/deployments/" + DEPLOIEMENT)));
        r.add("nodes", noeuds(k8s.get("/api/v1/nodes")));
        r.add("pods", pods(k8s.get("/api/v1/namespaces/" + ns + "/pods")));
        r.add("volume", volume(ns));
        r.add("events", evenements(k8s.get("/api/v1/namespaces/" + ns + "/events")));
        return r.build();
    }

    private JsonObject deploiement(JsonObject d) {
        JsonObject spec = d.getJsonObject("spec");
        JsonObject st = d.getJsonObject("status");
        JsonObject annotations = d.getJsonObject("metadata").getJsonObject("annotations");
        String image = spec.getJsonObject("template").getJsonObject("spec")
                .getJsonArray("containers").getJsonObject(0).getString("image", "");
        return Json.createObjectBuilder()
                .add("name", DEPLOIEMENT)
                .add("replicas", spec.getInt("replicas", 0))
                .add("ready", st.getInt("readyReplicas", 0))
                .add("updated", st.getInt("updatedReplicas", 0))
                .add("available", st.getInt("availableReplicas", 0))
                .add("image", image)
                .add("version", versionDe(image))
                .add("revision", texte(annotations, "deployment.kubernetes.io/revision", "?"))
                .add("changeCause", texte(annotations, "kubernetes.io/change-cause", ""))
                .build();
    }

    private JsonArray noeuds(JsonObject liste) {
        List<JsonObject> res = new ArrayList<>();
        for (JsonValue v : liste.getJsonArray("items")) {
            JsonObject n = v.asJsonObject();
            JsonObject labels = n.getJsonObject("metadata").getJsonObject("labels");
            boolean controle = labels != null && labels.containsKey("node-role.kubernetes.io/control-plane");
            boolean pret = false;
            for (JsonValue c : n.getJsonObject("status").getJsonArray("conditions")) {
                if ("Ready".equals(c.asJsonObject().getString("type"))) {
                    pret = "True".equals(c.asJsonObject().getString("status"));
                }
            }
            res.add(Json.createObjectBuilder()
                    .add("name", n.getJsonObject("metadata").getString("name"))
                    .add("role", controle ? "control-plane" : "worker")
                    .add("ready", pret)
                    .build());
        }
        res.sort(Comparator.comparing((JsonObject o) -> o.getString("role").equals("worker") ? 1 : 0)
                .thenComparing(o -> o.getString("name")));
        JsonArrayBuilder a = Json.createArrayBuilder();
        res.forEach(a::add);
        return a.build();
    }

    private JsonArray pods(JsonObject liste) {
        List<JsonObject> res = new ArrayList<>();
        Instant maintenant = Instant.now();
        for (JsonValue v : liste.getJsonArray("items")) {
            JsonObject p = v.asJsonObject();
            JsonObject meta = p.getJsonObject("metadata");
            JsonObject spec = p.getJsonObject("spec");
            JsonObject st = p.getJsonObject("status");
            JsonObject labels = meta.getJsonObject("labels");
            String app = texte(labels, "app", "");
            if (!app.equals("jee-app") && !app.equals("postgres")) {
                continue;
            }
            String nom = meta.getString("name");
            String image = spec.getJsonArray("containers").getJsonObject(0).getString("image", "");
            int redemarrages = 0;
            JsonArray cs = st.getJsonArray("containerStatuses");
            if (cs != null && !cs.isEmpty()) {
                redemarrages = cs.getJsonObject(0).getInt("restartCount", 0);
            }
            String debut = meta.getString("creationTimestamp", null);
            long age = debut == null ? 0 : Duration.between(Instant.parse(debut), maintenant).getSeconds();

            res.add(Json.createObjectBuilder()
                    .add("name", nom)
                    .add("code", code(nom))
                    .add("app", app)
                    .add("node", texte(spec, "nodeName", ""))
                    .add("state", etat(meta, st))
                    .add("version", app.equals("jee-app") ? versionDe(image) : "16")
                    .add("restarts", redemarrages)
                    .add("age", age)
                    .build());
        }
        res.sort(Comparator.comparing((JsonObject o) -> o.getString("name")));
        JsonArrayBuilder a = Json.createArrayBuilder();
        res.forEach(a::add);
        return a.build();
    }

    /**
     * Traduit l'etat brut d'un pod en un des etats montres a l'ecran :
     * pending (pas encore place), creating (image / conteneur en creation),
     * starting (conteneur lance, sonde readiness pas encore OK), ready,
     * terminating, failed.
     */
    private static String etat(JsonObject meta, JsonObject st) {
        if (meta.containsKey("deletionTimestamp")) {
            return "terminating";
        }
        String phase = st.getString("phase", "Pending");
        String attente = "";
        JsonArray cs = st.getJsonArray("containerStatuses");
        if (cs != null && !cs.isEmpty()) {
            JsonObject state = cs.getJsonObject(0).getJsonObject("state");
            if (state != null && state.containsKey("waiting")) {
                attente = state.getJsonObject("waiting").getString("reason", "");
            }
        }
        if (attente.contains("BackOff") || attente.startsWith("Err") || phase.equals("Failed")) {
            return "failed";
        }
        if (phase.equals("Pending")) {
            return st.containsKey("hostIP") || !attente.isEmpty() ? "creating" : "pending";
        }
        if (phase.equals("Running")) {
            JsonArray conditions = st.getJsonArray("conditions");
            if (conditions != null) {
                for (JsonValue c : conditions) {
                    JsonObject o = c.asJsonObject();
                    if ("Ready".equals(o.getString("type")) && "True".equals(o.getString("status"))) {
                        return "ready";
                    }
                }
            }
            return "starting";
        }
        return "terminating";
    }

    private JsonObject volume(String ns) {
        try {
            JsonObject pvc = k8s.get("/api/v1/namespaces/" + ns + "/persistentvolumeclaims/" + PVC_BDD);
            JsonObject st = pvc.getJsonObject("status");
            String capacite = st.containsKey("capacity") ? st.getJsonObject("capacity").getString("storage", "") : "";
            return Json.createObjectBuilder()
                    .add("name", PVC_BDD)
                    .add("phase", st.getString("phase", "?"))
                    .add("capacity", capacite)
                    .build();
        } catch (IOException e) {
            return Json.createObjectBuilder().add("name", PVC_BDD).add("phase", "absent").add("capacity", "").build();
        }
    }

    private JsonArray evenements(JsonObject liste) {
        List<JsonObject> res = new ArrayList<>();
        for (JsonValue v : liste.getJsonArray("items")) {
            JsonObject e = v.asJsonObject();
            String quand = texte(e, "lastTimestamp", null);
            if (quand == null) quand = texte(e, "eventTime", null);
            if (quand == null) quand = e.getJsonObject("metadata").getString("creationTimestamp", "");
            JsonObject objet = e.getJsonObject("involvedObject");
            res.add(Json.createObjectBuilder()
                    .add("time", quand)
                    .add("type", texte(e, "type", "Normal"))
                    .add("reason", texte(e, "reason", ""))
                    .add("kind", texte(objet, "kind", ""))
                    .add("object", texte(objet, "name", ""))
                    .add("message", texte(e, "message", ""))
                    .build());
        }
        res.sort(Comparator.comparing((JsonObject o) -> o.getString("time")).reversed());
        JsonArrayBuilder a = Json.createArrayBuilder();
        res.stream().limit(12).forEach(a::add);
        return a.build();
    }

    // ------------------------------------------------------------------ actions

    public String mettreAEchelle(int replicas) throws IOException {
        if (replicas < 1 || replicas > 6) {
            throw new IllegalArgumentException("Nombre de réplicas entre 1 et 6.");
        }
        k8s.patch("/apis/apps/v1/namespaces/" + k8s.namespace() + "/deployments/" + DEPLOIEMENT + "/scale",
                "{\"spec\":{\"replicas\":" + replicas + "}}", "application/merge-patch+json");
        return "kubectl scale deployment/" + DEPLOIEMENT + " --replicas=" + replicas;
    }

    /** Supprime le pod indique, ou un pod WildFly pret au hasard. */
    public String supprimerPod(String nom) throws IOException {
        String ns = k8s.namespace();
        List<String> candidats = new ArrayList<>();
        for (JsonValue v : pods(k8s.get("/api/v1/namespaces/" + ns + "/pods"))) {
            JsonObject p = v.asJsonObject();
            if (p.getString("app").equals("jee-app") && !p.getString("state").equals("terminating")) {
                candidats.add(p.getString("name"));
            }
        }
        if (nom == null || nom.isBlank()) {
            if (candidats.isEmpty()) {
                throw new IllegalArgumentException("Aucun pod à supprimer.");
            }
            nom = candidats.get(ThreadLocalRandom.current().nextInt(candidats.size()));
        } else if (!candidats.contains(nom)) {
            throw new IllegalArgumentException("Pod inconnu : " + nom);
        }
        k8s.delete("/api/v1/namespaces/" + ns + "/pods/" + nom);
        return "kubectl delete pod " + nom;
    }

    public String supprimerBaseDeDonnees() throws IOException {
        k8s.delete("/api/v1/namespaces/" + k8s.namespace() + "/pods/" + POD_BDD);
        return "kubectl delete pod " + POD_BDD;
    }

    /** Mise a jour progressive (rolling update) vers la version demandee. */
    public String deployer(String version) throws IOException {
        if (!version.equals("1.0") && !version.equals("2.0")) {
            throw new IllegalArgumentException("Version inconnue : " + version);
        }
        String corps = "{\"metadata\":{\"annotations\":{\"kubernetes.io/change-cause\":\"Passage en version " + version + "\"}},"
                + "\"spec\":{\"template\":{\"spec\":{\"containers\":[{\"name\":\"wildfly\",\"image\":\"" + IMAGE + ":" + version + "\"}]}}}}";
        k8s.patch("/apis/apps/v1/namespaces/" + k8s.namespace() + "/deployments/" + DEPLOIEMENT,
                corps, "application/strategic-merge-patch+json");
        return "kubectl set image deployment/" + DEPLOIEMENT + " wildfly=" + IMAGE + ":" + version;
    }

    // ------------------------------------------------------------------ outils

    /** jee-app-58979b45c5-x2k9z -> x2k9z ; postgres-0 -> postgres-0 */
    private static String code(String nomPod) {
        if (nomPod.startsWith("jee-app-")) {
            int i = nomPod.lastIndexOf('-');
            return nomPod.substring(i + 1);
        }
        return nomPod;
    }

    private static String versionDe(String image) {
        int i = image.lastIndexOf(':');
        return i < 0 ? "latest" : image.substring(i + 1);
    }

    private static String texte(JsonObject o, String cle, String defaut) {
        if (o == null || !o.containsKey(cle) || o.isNull(cle)) {
            return defaut;
        }
        JsonValue v = o.get(cle);
        return v.getValueType() == JsonValue.ValueType.STRING ? o.getString(cle) : v.toString();
    }
}
