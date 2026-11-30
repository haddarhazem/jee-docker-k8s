# Déploie toute l'application : on décrit l'état voulu (fichiers YAML)
# et Kubernetes fait le nécessaire pour l'atteindre.
. "$PSScriptRoot\_commun.ps1"
Set-Location $Racine
Utiliser-Contexte

Titre 'Déploiement sur Kubernetes'

Etape 'Application de tous les manifestes du dossier k8s/'
Lancer 'kubectl apply -f k8s/'

Etape 'Attente de PostgreSQL'
Lancer "kubectl -n $Ns rollout status statefulset/postgres --timeout=180s"

Etape 'Attente des 3 pods WildFly'
Lancer "kubectl -n $Ns rollout status deployment/jee-app --timeout=300s"

Etape 'État du déploiement'
Lancer "kubectl -n $Ns get pods,svc,ingress,pvc -o wide"

Write-Host "`n  Application disponible sur $Url" -ForegroundColor Green
