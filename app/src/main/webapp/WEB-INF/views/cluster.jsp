<%@ include file="_header.jspf" %>

<main class="tableau" data-base="${pageContext.request.contextPath}">

    <section class="terrain" aria-label="État du cluster">
        <ol class="chemin" aria-label="Chemin d'une requête">
            <li><b>Navigateur</b><span>http://localhost</span></li>
            <li><b>Nginx Ingress</b><span id="c-ingress">nœud de contrôle</span></li>
            <li><b>Service jee-app</b><span id="c-service">—</span></li>
            <li><b>Pods WildFly</b><span id="c-pods">—</span></li>
            <li><b>PostgreSQL</b><span id="c-bdd">—</span></li>
        </ol>

        <section class="controle" id="controle" aria-label="Nœud de contrôle">
            <h2><span id="ctl-nom">Nœud de contrôle</span><span class="n-etat" id="ctl-etat">—</span></h2>
            <ul class="composants">
                <li>API server</li><li>Scheduler</li><li>Controller manager</li><li>etcd</li><li>Nginx Ingress</li>
            </ul>
            <p class="decision" id="ctl-decision" aria-live="polite">Aucun pod d'application : il décide où les placer.</p>
        </section>

        <div class="noeuds" id="noeuds">
            <p class="message-vide">Lecture du cluster…</p>
        </div>

        <section class="ruban" aria-label="Dernières requêtes">
            <div class="ruban-zone">
                <div class="ruban-tete">
                    <h2>120 dernières requêtes</h2>
                    <div class="legende">
                        <span><i style="background:var(--v1)"></i>v1.0</span>
                        <span><i style="background:var(--v2)"></i>v2.0</span>
                        <span><i style="background:var(--echec)"></i>échec</span>
                    </div>
                </div>
                <div class="barres" id="barres" aria-hidden="true"></div>
            </div>
            <p class="echecs" id="echecs" aria-live="polite"><b id="t-ko">0</b><span>requêtes<br>en échec</span></p>
        </section>
    </section>

    <aside class="banc">
        <section class="panneau" aria-label="Trafic">
            <div class="panneau-tete">
                <h2>Trafic</h2>
                <label class="inter"><input type="checkbox" id="trafic" checked> 4 requêtes / s</label>
            </div>
            <dl class="compteurs">
                <div><dt>Req / s</dt><dd id="t-debit">0</dd></div>
                <div><dt>Réussies</dt><dd id="t-ok">0</dd></div>
            </dl>
        </section>

        <section class="panneau" aria-label="Démonstrations">
            <div class="panneau-tete"><h2>Démonstrations</h2></div>
            <div class="actions">
                <div class="replicas">
                    <button class="btn" data-action="moins" aria-label="Retirer un réplica">
                        <svg viewBox="0 0 20 20" aria-hidden="true"><rect x="3" y="8.5" width="14" height="3" fill="currentColor"/></svg>
                    </button>
                    <output id="replicas"><b>—</b><span>réplicas</span></output>
                    <button class="btn" data-action="plus" aria-label="Ajouter un réplica">
                        <svg viewBox="0 0 20 20" aria-hidden="true"><rect x="3" y="8.5" width="14" height="3" fill="currentColor"/><rect x="8.5" y="3" width="3" height="14" fill="currentColor"/></svg>
                    </button>
                </div>
                <button class="btn" data-action="kill-pod">Supprimer un pod<small>Auto-réparation</small></button>
                <button class="btn" data-action="deploy" id="btn-deploy">Déployer la v2.0<small>Mise à jour sans coupure</small></button>
                <button class="btn" data-action="kill-db">Supprimer le pod PostgreSQL<small>Persistance des données</small></button>
            </div>
            <p class="commande" id="commande" aria-live="polite"></p>
        </section>

        <section class="panneau evenements" aria-label="Événements Kubernetes">
            <div class="panneau-tete"><h2>Événements Kubernetes</h2></div>
            <ol id="evenements"></ol>
        </section>
    </aside>
</main>

<script src="${pageContext.request.contextPath}/js/cluster.js?v=${version}-r2"></script>
<%@ include file="_footer.jspf" %>
