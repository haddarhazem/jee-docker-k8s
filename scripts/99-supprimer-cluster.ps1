# Supprime le cluster kind du projet (libère la mémoire). Les images Docker sont conservées.
. "$PSScriptRoot\_commun.ps1"

Titre "Suppression du cluster '$Cluster'"
Lancer "kind delete cluster --name $Cluster"
Write-Host "`n  Pour recommencer : scripts\01-creer-cluster.ps1 puis 02 et 03." -ForegroundColor Green
