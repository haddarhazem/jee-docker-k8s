# DÉMO 6 : persistance des données.
# On ajoute un étudiant, on supprime le pod PostgreSQL, et les données sont toujours là
# grâce au volume persistant (PVC).
. "$PSScriptRoot\_commun.ps1"
Utiliser-Contexte

Titre 'Démo 6 : persistance des données (PVC)'
Lancer "kubectl -n $Ns get pvc"

$avant = (Lire-Info).etudiants
Etape "Nombre d'étudiants actuellement : $avant"

$suffixe = Get-Date -Format 'HHmmss'
Etape "Ajout de l'étudiant « Demo $suffixe » via le formulaire de l'application"
$corps = @{ action = 'enregistrer'; nom = 'Demo'; prenom = "Persistance $suffixe"; email = "demo.$suffixe@etu.example.com"; filiere = 'Test Kubernetes' }
Invoke-WebRequest -Uri "$Url/etudiants" -Method Post -Body $corps -UseBasicParsing | Out-Null
$apres = (Lire-Info).etudiants
Write-Host "  Nombre d'étudiants : $apres" -ForegroundColor Cyan

Etape 'Suppression du pod PostgreSQL (le conteneur et son système de fichiers disparaissent)'
Lancer "kubectl -n $Ns delete pod postgres-0"

Etape 'Kubernetes recrée postgres-0 et lui rattache le MÊME volume'
Lancer "kubectl -n $Ns wait --for=condition=ready pod/postgres-0 --timeout=180s"
Lancer "kubectl -n $Ns get pods"

Etape 'Attente que WildFly se reconnecte à la base'
$final = $null
for ($i = 0; $i -lt 30 -and -not $final; $i++) {
    $info = Lire-Info
    if ($info) { $final = $info.etudiants } else { Start-Sleep -Seconds 2 }
}
Write-Host "`n  Avant suppression : $apres étudiant(s)   |   Après recréation : $final étudiant(s)" -ForegroundColor Green
if ($final -eq $apres) { Write-Host '  Les données ont survécu à la suppression du pod.' -ForegroundColor Green }
