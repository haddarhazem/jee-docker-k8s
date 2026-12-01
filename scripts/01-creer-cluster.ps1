# Crée le cluster Kubernetes local (kind : 1 noeud de contrôle + 2 noeuds de travail)
# et installe le Nginx Ingress Controller.
. "$PSScriptRoot\_commun.ps1"
Set-Location $Racine

Titre 'Création du cluster Kubernetes "jee-demo"'

if ((kind get clusters) -contains $Cluster) {
    Write-Host "  Le cluster '$Cluster' existe déjà." -ForegroundColor DarkYellow
} else {
    Etape 'Création des noeuds (chaque noeud est un conteneur Docker)'
    Lancer 'kind create cluster --config cluster/kind-config.yaml'
}
Utiliser-Contexte
Lancer 'kubectl get nodes -o wide'

Etape 'Installation du Nginx Ingress Controller (point d''entrée HTTP du cluster)'
Lancer 'kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.15.1/deploy/static/provider/kind/deploy.yaml'

Etape 'Attente du démarrage du contrôleur Ingress (le premier téléchargement de l''image peut être long)'
Lancer 'kubectl -n ingress-nginx rollout status deployment/ingress-nginx-controller --timeout=600s'

Write-Host "`n  Cluster prêt." -ForegroundColor Green
