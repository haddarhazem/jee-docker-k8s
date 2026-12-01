# Conteneurisation d'une application JEE avec Docker et Kubernetes

Application **« Gestion des étudiants »** (Jakarta EE 10) déployée avec trois serveurs :

| Serveur | Rôle | Dans Docker Compose | Dans Kubernetes |
|---|---|---|---|
| **Nginx** | Point d'entrée HTTP, répartition de charge | conteneur `nginx` | **Nginx Ingress Controller** + ressource `Ingress` |
| **WildFly 42** | Serveur d'application JEE (servlets, JSP, EJB, JPA) | service `app` | `Deployment` de 3 pods |
| **PostgreSQL 16** | Base de données | service `postgres` + volume | `StatefulSet` + `PersistentVolumeClaim` |

```
Navigateur ──► Nginx Ingress ──► Service jee-app ──► WildFly (pod 1 | pod 2 | pod 3) ──► Service postgres ──► PostgreSQL (postgres-0) ──► Volume persistant
```

## Prérequis

- Docker Desktop (en cours d'exécution)
- `kubectl` et [`kind`](https://kind.sigs.k8s.io/) (`winget install Kubernetes.kind`)
- Le port **80** libre (Kubernetes) et le port **8080** libre (Docker Compose)

Java et Maven ne sont **pas** nécessaires : la compilation se fait dans Docker (build multi-stage).

## Structure du projet

```
app/                      Application JEE (Maven, packaging ROOT.war)
  src/main/java/.../model      Entité JPA Etudiant
  src/main/java/.../service    EJB EtudiantService (transactions JTA)
  src/main/java/.../web        Servlets : /cluster, /api/cluster, CRUD, /info, /health/live, /health/ready
  src/main/java/.../k8s        Client de l'API Kubernetes + lecture de l'état du cluster
  src/main/webapp/WEB-INF      Vues JSP (tableau de bord, étudiants) + jboss-web.xml
  src/main/webapp/js, css, fonts  Script du tableau de bord, feuille de style, polices Barlow
docker/
  Dockerfile              Build multi-stage : Maven -> WildFly
  wildfly/configure.cli   Datasource PostgreSQL configurée par variables d'environnement
  wildfly/module.xml      Module WildFly du pilote JDBC PostgreSQL
  postgres/init.sql       Création de la table + données de départ
  nginx/nginx.conf        Reverse proxy (version Compose)
  docker-compose.yml      Les 3 serveurs sur une machine
cluster/kind-config.yaml  Cluster local : 1 nœud de contrôle + 2 nœuds de travail
k8s/                      Manifestes Kubernetes (appliqués dans l'ordre des numéros)
  00-namespace  01-configmap  02-secret  03-rbac  04-postgres
  05-app-deployment  06-app-service  07-ingress
scripts/                  Scripts PowerShell de mise en place et de démo
```

## Partie 1 : Docker (Docker Compose)

```powershell
docker compose -f docker/docker-compose.yml up --build -d
```

Ouvrir http://localhost:8080. Pour lancer 3 serveurs WildFly derrière Nginx :

```powershell
docker compose -f docker/docker-compose.yml up -d --scale app=3
```

Arrêter (ajouter `-v` pour effacer aussi les données) :

```powershell
docker compose -f docker/docker-compose.yml down
```

## Partie 2 : Kubernetes

Exécuter depuis la racine du projet :

```powershell
.\scripts\01-creer-cluster.ps1      # cluster kind + Nginx Ingress Controller
.\scripts\02-construire-images.ps1  # images jee-app:1.0 (bleu) et jee-app:2.0 (vert)
.\scripts\03-deployer.ps1           # kubectl apply -f k8s/
```

Ouvrir http://localhost : c'est le **tableau de bord du cluster** (voir ci-dessous). L'onglet **Étudiants** contient l'application CRUD.

## Le tableau de bord du cluster (`/cluster`)

Le cluster est affiché comme un tableau de score de stade, lisible sur un écran projeté :

- **Une colonne par nœud**, et dans chaque colonne **une plaque par pod**. Le grand nombre est le score du pod : les requêtes qu'il a servies depuis l'ouverture de la page. Il monte à chaque réponse, ce qui montre la répartition de charge en direct.
- **La bande en haut de chaque plaque donne la version** : bleu pour v1.0, vert pour v2.0, rouge si le pod est en échec.
- **États d'un pod** : contour en pointillés (création du conteneur), hachures animées (démarrage de WildFly, sonde readiness pas encore OK), plaque blanche (prêt), plaque grisée et barrée (arrêt en cours).
- **PostgreSQL** a sa propre plaque, avec le nombre d'étudiants et, dessous, son **volume persistant**, qui reste quand le pod disparaît.
- **Ruban des 120 dernières requêtes** : une barre par requête, rouge si elle a échoué. Pendant une mise à jour, le ruban passe du bleu au vert sans aucune barre rouge.
- **Boutons jaunes** : mise à l'échelle (−/+), supprimer un pod, déployer la v2.0 ou revenir à la v1.0, supprimer le pod PostgreSQL. Après chaque clic, la **commande `kubectl` équivalente** s'affiche avec une phrase qui explique ce qu'il faut observer.
- **Événements Kubernetes** : le fil des événements du namespace (Scheduled, Pulled, Started, Killing, Unhealthy…), avec une traduction courte.

Rien n'est simulé : l'application lit l'**API Kubernetes** avec l'identité de son pod (`ServiceAccount jee-app`). Ses droits, définis dans [`k8s/03-rbac.yaml`](k8s/03-rbac.yaml), sont limités au namespace `jee-demo` : lire les pods, les événements et le volume, supprimer un pod, modifier l'image et le nombre de réplicas du Deployment `jee-app`. Seule la liste des nœuds est lue au niveau du cluster, en lecture seule.

Pour un tableau de bord en lecture seule, mettre `DEMO_ACTIONS: "false"` dans [`k8s/01-configmap.yaml`](k8s/01-configmap.yaml), puis relancer les pods (`kubectl -n jee-demo rollout restart deployment/jee-app`). Avec Docker Compose, il n'y a pas d'API Kubernetes : le tableau de bord n'affiche que le trafic et les conteneurs qui répondent.

> `01-creer-cluster.ps1` bascule `kubectl` sur le contexte `kind-jee-demo`. Pour revenir à un autre cluster : `kubectl config use-context <nom>`.

Si PowerShell refuse d'exécuter les scripts, autoriser les scripts pour la session en cours :

```powershell
Set-ExecutionPolicy -Scope Process Bypass
```

## Scénarios de démo

Les démonstrations se lancent depuis les boutons du tableau de bord. Les mêmes scénarios existent aussi en scripts PowerShell, pour les montrer dans un terminal :

| Script | Démontre | Commande clé |
|---|---|---|
| `demo-1-repartition-charge.ps1` | Les requêtes sont réparties entre les pods | (Ingress + Service) |
| `demo-2-auto-reparation.ps1` | Un pod supprimé est recréé automatiquement | `kubectl delete pod` |
| `demo-3-mise-a-echelle.ps1` | Passage de 3 à 5 serveurs WildFly | `kubectl scale --replicas=5` |
| `demo-4-mise-a-jour.ps1` | v1 → v2 sans aucune requête en erreur | `kubectl set image` |
| `demo-5-retour-arriere.ps1` | Retour à la version précédente | `kubectl rollout undo` |
| `demo-6-persistance.ps1` | Les données survivent à la suppression de PostgreSQL | `kubectl delete pod postgres-0` |

`demo-3` attend que vous appuyiez sur Entrée avant de revenir à 3 réplicas (ajoutez `-SansPause` pour enchaîner).

Nettoyage : `.\scripts\99-supprimer-cluster.ps1`

### Résultats obtenus lors des tests

| Démo | Résultat |
|---|---|
| 1. Répartition | 12 requêtes réparties sur les 3 pods (3 / 4 / 5) |
| 2. Auto-réparation | Pod recréé et prêt en ~11 s ; l'application a répondu pendant ce temps |
| 3. Mise à l'échelle | 5 pods prêts en ~20 s, puis retour à 3 |
| 4. Mise à jour v1 → v2 | 52 requêtes réussies, 0 en erreur |
| 5. Retour arrière | 52 requêtes réussies, 0 en erreur |
| 6. Persistance | 6 étudiants avant la suppression de `postgres-0`, 6 après |

## Points techniques à retenir

- **Une seule image, plusieurs environnements** : la datasource WildFly lit `DB_HOST`, `DB_USER`, `DB_PASSWORD`… au démarrage (`${env.DB_HOST}`). Compose les fournit directement ; Kubernetes les fournit via une `ConfigMap` et un `Secret`.
- **Build multi-stage** : l'image finale ne contient ni Maven ni le code source, seulement WildFly et `ROOT.war`.
- **Sondes de santé** : `startupProbe` (WildFly démarre lentement), `readinessProbe` sur `/health/ready` (la base répond-elle ?) et `livenessProbe` sur `/health/live`.
- **Mise à jour sans coupure** : `maxUnavailable: 0` et `maxSurge: 1`. Un ancien pod n'est supprimé que lorsque le nouveau est prêt.
- **Arrêt propre (`preStop`)** : un pod supprimé attend 10 s avant d'arrêter WildFly, le temps que Nginx Ingress le retire de sa liste. Sans ce délai, environ 2 requêtes sur 40 échouaient pendant une mise à jour ; avec, 0 sur 52.
- **Schéma créé par PostgreSQL** (`init.sql`), pas par Hibernate : plusieurs pods WildFly peuvent démarrer en même temps sans conflit.
- **Application sans état** (pas de session HTTP) : n'importe quel pod peut traiter n'importe quelle requête.
- **La base de données est un point unique de défaillance** : en supprimant `postgres-0`, les sondes readiness de WildFly échouent, donc Kubernetes retire tous les pods du Service pendant ~10 s (barres rouges dans le ruban). Les données, elles, survivent grâce au volume. En production, on utiliserait une base répliquée.

> Remarque : le projet communautaire **ingress-nginx** a été mis à la retraite en mars 2026 (plus de nouvelles versions). Il reste parfait pour apprendre et pour cette démo ; en production, on se tournerait vers la **Gateway API** ou un autre contrôleur.
