# Construit les images Docker v1 (bandeau bleu) et v2 (bandeau vert),
# puis les charge dans les noeuds du cluster kind.
. "$PSScriptRoot\_commun.ps1"
Set-Location $Racine

Titre 'Construction des images Docker'

Etape 'Image v1.0 (bleu)'
Lancer 'docker build -f docker/Dockerfile -t jee-app:1.0 --build-arg APP_VERSION=1.0 --build-arg APP_COLOR=#2563eb .'

Etape 'Image v2.0 (vert) : même code, autre version et autre couleur'
Lancer 'docker build -f docker/Dockerfile -t jee-app:2.0 --build-arg APP_VERSION=2.0 --build-arg APP_COLOR=#15803d .'

Lancer 'docker images jee-app'

Etape 'Chargement des images dans les noeuds Kubernetes'
Lancer "kind load docker-image jee-app:1.0 jee-app:2.0 --name $Cluster"

Write-Host "`n  Images prêtes." -ForegroundColor Green
