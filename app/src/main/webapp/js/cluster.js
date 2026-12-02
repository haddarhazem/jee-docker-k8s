/*
 * Tableau de bord du cluster.
 *  - Toutes les secondes : GET /api/cluster (etat reel lu dans l'API Kubernetes).
 *  - 4 fois par seconde  : GET /info en passant par Nginx Ingress ; la reponse dit
 *    quel pod l'a servie, et ce pod marque un point sur sa plaque.
 *  - Boutons : POST /api/cluster (scale, kill-pod, deploy, kill-db).
 */
(function () {
    "use strict";

    var base = document.querySelector("main.tableau").dataset.base || "";
    var $ = function (id) { return document.getElementById(id); };

    var ETATS = {
        pending: "En attente d'un nœud",
        creating: "Création du conteneur",
        starting: "Démarrage de WildFly",
        ready: "Prêt",
        terminating: "Arrêt en cours",
        failed: "En échec"
    };
    var GLOSES = {
        Scheduled: "placé sur un nœud",
        Pulling: "récupération de l'image",
        Pulled: "image disponible",
        Created: "conteneur créé",
        Started: "conteneur démarré",
        Killing: "arrêt du conteneur",
        Unhealthy: "sonde de santé en échec",
        ScalingReplicaSet: "nombre de pods modifié",
        SuccessfulCreate: "pod créé",
        SuccessfulDelete: "pod supprimé",
        BackOff: "redémarrage différé",
        FailedScheduling: "aucun nœud disponible",
        ProvisioningSucceeded: "volume créé",
        SuccessfulAttachVolume: "volume attaché"
    };
    var NB_BARRES = 120;
    // Ce que le public doit observer apres chaque action
    var EXPLICATIONS = {
        scale: "Le Deployment crée ou supprime des pods pour atteindre le nombre demandé. Les nouveaux reçoivent du trafic dès qu'ils sont prêts.",
        "kill-pod": "Le ReplicaSet voit qu'il manque un pod et en recrée un aussitôt. Les autres pods continuent de répondre.",
        deploy: "Mise à jour progressive : un nouveau pod démarre, puis un ancien s'arrête, un par un. Aucune barre rouge attendue.",
        "kill-db": "Le StatefulSet recrée postgres-0 sur le même volume. Pendant ce temps les pods ne sont plus prêts (leur sonde vérifie la base) : barres rouges, puis retour. Le nombre d'étudiants ne change pas."
    };

    var etat = {
        cluster: null,
        points: {},          // nom du pod -> requetes servies depuis l'ouverture de la page
        barres: [],          // "v1" | "v2" | "ko"
        ok: 0,
        ko: 0,
        instants: [],        // horodatage des reponses (debit)
        etudiants: null,
        dernierNoeudBdd: null,
        occupe: false
    };

    // ------------------------------------------------------------ utilitaires
    function code(nomPod) {
        if (nomPod.indexOf("jee-app-") === 0) return nomPod.substring(nomPod.lastIndexOf("-") + 1);
        return nomPod;
    }
    function el(tag, classe, texte) {
        var e = document.createElement(tag);
        if (classe) e.className = classe;
        if (texte !== undefined) e.textContent = texte;
        return e;
    }
    function depuis(iso) {
        var s = Math.max(0, Math.round((Date.now() - Date.parse(iso)) / 1000));
        if (s < 60) return "il y a " + s + " s";
        var m = Math.round(s / 60);
        return m < 60 ? "il y a " + m + " min" : "il y a " + Math.round(m / 60) + " h";
    }
    function duree(sec) {
        if (sec < 60) return sec + " s";
        if (sec < 3600) return Math.floor(sec / 60) + " min";
        return Math.floor(sec / 3600) + " h";
    }

    // ------------------------------------------------------------ trafic (/info)
    function envoyerTrafic() {
        if (!$("trafic").checked) { setTimeout(envoyerTrafic, 300); return; }
        var ctrl = new AbortController();
        var minuterie = setTimeout(function () { ctrl.abort(); }, 2500);
        fetch(base + "/info", { cache: "no-store", signal: ctrl.signal })
            .then(function (r) { if (!r.ok) throw new Error("HTTP " + r.status); return r.json(); })
            .then(function (info) {
                etat.ok++;
                etat.points[info.pod] = (etat.points[info.pod] || 0) + 1;
                etat.etudiants = info.etudiants;
                ajouterBarre(info.version === "2.0" ? "v2" : "v1");
                marquerPoint(info.pod);
            })
            .catch(function () {
                etat.ko++;
                ajouterBarre("ko");
            })
            .finally(function () {
                clearTimeout(minuterie);
                etat.instants.push(Date.now());
                afficherCompteurs();
                setTimeout(envoyerTrafic, 250);
            });
    }

    function ajouterBarre(type) {
        etat.barres.push(type);
        if (etat.barres.length > NB_BARRES) etat.barres.shift();
        var conteneur = $("barres");
        var i = el("i", type);
        conteneur.appendChild(i);
        while (conteneur.children.length > NB_BARRES) conteneur.removeChild(conteneur.firstChild);
    }

    function afficherCompteurs() {
        var maintenant = Date.now();
        etat.instants = etat.instants.filter(function (t) { return maintenant - t < 5000; });
        $("t-debit").textContent = (etat.instants.length / 5).toFixed(1).replace(".", ",");
        $("t-ok").textContent = etat.ok;
        $("t-ko").textContent = etat.ko;
        $("echecs").classList.toggle("alerte", etat.ko > 0);
        var bdd = document.querySelector("[data-bdd] .score span");
        if (bdd && etat.etudiants !== null) bdd.textContent = etat.etudiants;
    }

    // La plaque du pod qui vient de repondre marque un point : les chiffres montent.
    function marquerPoint(nomPod) {
        var plaque = document.querySelector('.plaque[data-pod="' + nomPod + '"]');
        if (!plaque) return;
        plaque.querySelector(".score span").textContent = etat.points[nomPod];
        plaque.classList.remove("touche");
        void plaque.offsetWidth; // relance l'animation
        plaque.classList.add("touche");
        clearTimeout(plaque._t);
        plaque._t = setTimeout(function () { plaque.classList.remove("touche"); }, 350);
    }

    // ------------------------------------------------------------ etat du cluster (/api/cluster)
    function lireCluster() {
        fetch(base + "/api/cluster", { cache: "no-store" })
            .then(function (r) { return r.json(); })
            .then(function (c) { etat.cluster = c; afficherCluster(c); })
            .catch(function () { /* page servie pendant un redemarrage : on reessaie */ })
            .finally(function () { setTimeout(lireCluster, 1000); });
    }

    function afficherCluster(c) {
        if (!c.kubernetes) { afficherModeCompose(c); return; }

        var d = c.deployment;
        $("r-ns").textContent = c.namespace;
        $("r-rev").textContent = d.revision;
        $("r-image").textContent = d.image;
        $("c-service").textContent = d.ready + " / " + d.replicas + " pods prêts";
        $("replicas").querySelector("b").textContent = d.replicas;

        var bdd = c.pods.filter(function (p) { return p.app === "postgres"; })[0];
        $("c-bdd").textContent = bdd ? ETATS[bdd.state].toLowerCase() : "pod absent, recréation…";

        var deploy = $("btn-deploy");
        var cible = d.version === "2.0" ? "1.0" : "2.0";
        deploy.dataset.version = cible;
        deploy.firstChild.nodeValue = cible === "2.0" ? "Déployer la v2.0" : "Revenir à la v1.0";
        deploy.querySelector("small").textContent = cible === "2.0" ? "Mise à jour sans coupure" : "Retour arrière";

        document.querySelectorAll(".actions .btn").forEach(function (b) { b.disabled = !c.actions || etat.occupe; });

        var workers = c.nodes.filter(function (n) { return n.role === "worker"; });
        var app = c.pods.filter(function (p) { return p.app === "jee-app"; });
        $("c-pods").textContent = app.length + " pod(s) sur " + workers.length + " nœuds";
        afficherNoeuds(workers, app, bdd, c.volume);
        afficherControle(c.nodes, c.events);
        afficherEvenements(c.events);
    }

    // Noeud de controle : aucun pod d'application, mais c'est lui qui decide ou les placer
    function afficherControle(noeuds, evs) {
        var ctl = noeuds.filter(function (n) { return n.role === "control-plane"; })[0];
        var bande = $("controle");
        bande.hidden = !ctl;
        if (!ctl) return;
        $("ctl-nom").textContent = "Nœud de contrôle · " + ctl.name.replace("jee-demo-", "");
        $("ctl-etat").textContent = ctl.ready ? "Ready" : "NotReady";
        bande.classList.toggle("hs", !ctl.ready);

        // Derniere decision du scheduler : "Successfully assigned ns/pod to noeud"
        var dec = evs.filter(function (e) { return e.reason === "Scheduled"; })[0];
        if (!dec) return;
        var m = /assigned [^\/]+\/(\S+) to (\S+)/.exec(dec.message);
        if (!m) return;
        var cle = dec.time + m[1];
        var ligne = $("ctl-decision");
        if (ligne.dataset.cle === cle) return;
        var nouvelle = !!ligne.dataset.cle;
        ligne.dataset.cle = cle;
        ligne.textContent = "";
        ligne.appendChild(document.createTextNode("Dernière décision du scheduler : pod "));
        ligne.appendChild(el("b", "", m[1] === "postgres-0" ? "postgres-0" : "#" + code(m[1])));
        ligne.appendChild(document.createTextNode(" → nœud "));
        ligne.appendChild(el("b", "", m[2].replace("jee-demo-", "")));
        if (nouvelle) {
            ligne.classList.remove("flash");
            void ligne.offsetWidth;
            ligne.classList.add("flash");
        }
    }

    function afficherNoeuds(workers, pods, bdd, volume) {
        var zone = $("noeuds");
        var vide = zone.querySelector(".message-vide");
        if (vide) vide.remove();

        // Une colonne par noeud de travail
        var colonnes = {};
        workers.forEach(function (n) {
            var col = zone.querySelector('.noeud[data-noeud="' + n.name + '"]');
            if (!col) {
                col = el("section", "noeud");
                col.dataset.noeud = n.name;
                var h = el("h2");
                h.appendChild(el("span", "", "Nœud " + n.name.replace("jee-demo-", "")));
                h.appendChild(el("span", "n-etat"));
                col.appendChild(h);
                col.appendChild(el("div", "plaques"));
                zone.appendChild(col);
            }
            col.classList.toggle("hs", !n.ready);
            col.querySelector(".n-etat").textContent = n.ready ? "Ready" : "NotReady";
            colonnes[n.name] = col.querySelector(".plaques");
        });
        zone.querySelectorAll(".noeud").forEach(function (col) {
            if (!colonnes[col.dataset.noeud]) col.remove();
        });

        // Plaques des pods WildFly (cle = nom du pod, pour garder les animations)
        var vus = {};
        pods.forEach(function (p) {
            vus[p.name] = true;
            var cible = colonnes[p.node] || colonnes[Object.keys(colonnes)[0]];
            if (!cible) return;
            var plaque = document.querySelector('.plaque[data-pod="' + p.name + '"]');
            if (!plaque) {
                plaque = creerPlaque(p.name);
            }
            if (plaque.parentNode !== cible) cible.appendChild(plaque);
            plaque.dataset.state = p.state;
            plaque.dataset.version = p.version;
            plaque.querySelector(".etat").textContent = ETATS[p.state] || p.state;
            plaque.querySelector(".p-version").textContent = "v" + p.version;
            plaque.querySelector(".p-age").textContent = (p.restarts ? p.restarts + " redém. · " : "") + duree(p.age);
            var score = plaque.querySelector(".score span");
            if (p.state === "pending" || p.state === "creating") score.textContent = "—";
            else score.textContent = etat.points[p.name] || 0;
        });
        tailleCommuneDesScores();
        document.querySelectorAll(".plaque[data-pod]").forEach(function (plaque) {
            if (!vus[plaque.dataset.pod] && !plaque.classList.contains("sortie")) {
                plaque.classList.add("sortie");
                setTimeout(function () { plaque.remove(); }, 420);
            }
        });

        // Base de donnees : la plaque du pod et, dessous, le volume qui lui survit
        var noeudBdd = bdd && bdd.node ? bdd.node : etat.dernierNoeudBdd;
        if (bdd && bdd.node) etat.dernierNoeudBdd = bdd.node;
        var cibleBdd = colonnes[noeudBdd] || colonnes[Object.keys(colonnes)[0]];
        var bloc = document.querySelector(".base-bloc");
        if (!bloc) {
            bloc = el("div", "base-bloc");
            var pb = el("article", "plaque base");
            pb.setAttribute("data-bdd", "");
            var tete = el("div", "tete");
            tete.appendChild(el("span", "maillot", "postgres-0"));
            tete.appendChild(el("span", "etat"));
            pb.appendChild(tete);
            var sc = el("div", "score");
            sc.appendChild(el("span", "", "—"));
            sc.appendChild(el("small", "", "étudiants enregistrés"));
            pb.appendChild(sc);
            bloc.appendChild(pb);
            var vol = el("div", "volume");
            vol.appendChild(el("span", "v-nom"));
            vol.appendChild(el("b", "v-etat"));
            bloc.appendChild(vol);
        }
        // Le bloc base de donnees se place sous la grille des plaques de son noeud
        var colonneBdd = cibleBdd ? cibleBdd.parentNode : null;
        if (colonneBdd && bloc.parentNode !== colonneBdd) colonneBdd.appendChild(bloc);
        var plaqueBdd = bloc.querySelector(".plaque");
        plaqueBdd.dataset.state = bdd ? bdd.state : "pending";
        plaqueBdd.querySelector(".etat").textContent = bdd ? "PostgreSQL · " + ETATS[bdd.state] : "Pod absent";
        if (etat.etudiants !== null) plaqueBdd.querySelector(".score span").textContent = etat.etudiants;
        bloc.querySelector(".v-nom").textContent = "Volume persistant " + volume.name;
        bloc.querySelector(".v-etat").textContent = (volume.capacity ? volume.capacity + " · " : "") + volume.phase;
    }

    /*
     * Une seule taille de chiffres pour toutes les plaques, calculee sur la plus petite :
     * sur un tableau de score, deux scores egaux doivent avoir la meme taille.
     * Les chiffres Barlow Condensed font environ 0,5 em de large ; on prevoit 4 chiffres.
     */
    function tailleCommuneDesScores() {
        var plaques = document.querySelectorAll(".plaques > .plaque");
        if (!plaques.length) return;
        var minL = Infinity, minH = Infinity;
        plaques.forEach(function (p) {
            var s = p.querySelector(".score");
            minL = Math.min(minL, s.clientWidth);
            minH = Math.min(minH, s.clientHeight);
        });
        var rem = parseFloat(getComputedStyle(document.documentElement).fontSize);
        var taille = Math.max(3 * rem, Math.min(minH * 0.9, minL / 2.1, 16 * rem));
        $("noeuds").style.setProperty("--taille-score", Math.floor(taille) + "px");
    }
    window.addEventListener("resize", tailleCommuneDesScores);

    function creerPlaque(nom) {
        var p = el("article", "plaque");
        p.dataset.pod = nom;
        p.title = nom;
        var tete = el("div", "tete");
        tete.appendChild(el("span", "maillot", "#" + code(nom)));
        tete.appendChild(el("span", "etat"));
        p.appendChild(tete);
        var sc = el("div", "score");
        sc.appendChild(el("span", "", "0"));
        p.appendChild(sc);
        var pied = el("div", "pied");
        pied.appendChild(el("span", "p-version"));
        pied.appendChild(el("span", "p-age"));
        p.appendChild(pied);
        return p;
    }

    function afficherEvenements(evs) {
        var liste = $("evenements");
        var cle = evs.map(function (e) { return e.time + e.reason + e.object; }).join("|");
        if (liste.dataset.cle === cle) {
            liste.querySelectorAll(".quand").forEach(function (q) { q.textContent = depuis(q.dataset.t); });
            return;
        }
        var dejaVus = {};
        (liste.dataset.cle || "").split("|").forEach(function (k) { dejaVus[k] = true; });
        var premiereFois = !liste.dataset.cle;
        liste.dataset.cle = cle;
        liste.textContent = "";
        evs.forEach(function (e) {
            var li = el("li", e.type === "Warning" ? "warning" : "");
            // Seuls les evenements arrives depuis le dernier affichage s'animent
            if (!premiereFois && !dejaVus[e.time + e.reason + e.object]) li.classList.add("nouveau");
            li.title = e.message;
            var quoi = el("b", "", e.reason);
            li.appendChild(quoi);
            var q = el("span", "quand", depuis(e.time));
            q.dataset.t = e.time;
            li.appendChild(q);
            var objet = e.kind === "Pod" ? "#" + code(e.object) : e.object;
            li.appendChild(el("span", "quoi", (GLOSES[e.reason] || e.message) + " · " + objet));
            liste.appendChild(li);
        });
        couperLignes(liste);
    }

    // N'affiche que les evenements qui tiennent entierement dans le panneau
    function couperLignes(liste) {
        var bas = liste.clientHeight;
        Array.prototype.forEach.call(liste.children, function (li) { li.hidden = false; });
        Array.prototype.forEach.call(liste.children, function (li) {
            if (li.offsetTop - liste.offsetTop + li.offsetHeight > bas) li.hidden = true;
        });
    }
    window.addEventListener("resize", function () { couperLignes($("evenements")); });

    // Docker Compose : pas d'API Kubernetes, les plaques naissent des reponses recues
    function afficherModeCompose(c) {
        $("r-rev").textContent = "—";
        $("c-ingress").textContent = "conteneur nginx (Compose)";
        $("c-service").textContent = "réseau Docker";
        $("c-pods").textContent = Object.keys(etat.points).length + " conteneur(s) vus";
        $("c-bdd").textContent = "conteneur postgres";
        $("commande").textContent = "";
        document.querySelectorAll(".actions .btn").forEach(function (b) { b.disabled = true; });
        $("evenements").innerHTML = "";
        var li = el("li", "", "Pas d'API Kubernetes en mode Docker Compose.");
        $("evenements").appendChild(li);

        var zone = $("noeuds");
        var col = zone.querySelector('.noeud[data-noeud="docker"]');
        if (!col) {
            zone.textContent = "";
            col = el("section", "noeud");
            col.dataset.noeud = "docker";
            var h = el("h2");
            h.appendChild(el("span", "", "Hôte Docker"));
            col.appendChild(h);
            col.appendChild(el("div", "plaques"));
            zone.appendChild(col);
        }
        var plaques = col.querySelector(".plaques");
        Object.keys(etat.points).forEach(function (nom) {
            var p = document.querySelector('.plaque[data-pod="' + nom + '"]');
            if (!p) {
                p = creerPlaque(nom);
                p.dataset.state = "ready";
                p.dataset.version = c.version;
                p.querySelector(".etat").textContent = "Conteneur";
                p.querySelector(".p-version").textContent = "v" + c.version;
                p.querySelector(".score span").textContent = etat.points[nom];
                plaques.appendChild(p);
            }
        });
    }

    // ------------------------------------------------------------ actions
    function agir(params) {
        etat.occupe = true;
        document.querySelectorAll(".actions .btn").forEach(function (b) { b.disabled = true; });
        var sortie = $("commande");
        sortie.classList.remove("erreur");
        fetch(base + "/api/cluster", {
            method: "POST",
            headers: { "X-Demo-Action": "1", "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams(params)
        })
            .then(function (r) { return r.json(); })
            .then(function (res) {
                if (res.ok) {
                    sortie.textContent = "$ " + res.command;
                    sortie.appendChild(el("span", "explication", EXPLICATIONS[params.action] || ""));
                } else {
                    sortie.textContent = res.error;
                    sortie.classList.add("erreur");
                }
            })
            .catch(function () {
                sortie.textContent = "Le serveur n'a pas répondu. Réessayez dans un instant.";
                sortie.classList.add("erreur");
            })
            .finally(function () {
                setTimeout(function () { etat.occupe = false; if (etat.cluster) afficherCluster(etat.cluster); }, 1200);
            });
    }

    document.querySelector(".actions").addEventListener("click", function (ev) {
        var b = ev.target.closest("button[data-action]");
        if (!b || b.disabled || !etat.cluster || !etat.cluster.deployment) return;
        var n = etat.cluster.deployment.replicas;
        switch (b.dataset.action) {
            case "moins": if (n > 1) agir({ action: "scale", replicas: n - 1 }); break;
            case "plus": if (n < 6) agir({ action: "scale", replicas: n + 1 }); break;
            case "kill-pod": agir({ action: "kill-pod" }); break;
            case "deploy": agir({ action: "deploy", version: b.dataset.version }); break;
            case "kill-db": agir({ action: "kill-db" }); break;
        }
    });

    // Plaques vides de la barre au demarrage
    for (var i = 0; i < NB_BARRES; i++) $("barres").appendChild(el("i"));

    lireCluster();
    envoyerTrafic();
})();
