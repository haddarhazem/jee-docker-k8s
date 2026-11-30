# DÉMO 2 : auto-réparation (self-healing).
# On supprime un pod WildFly : Kubernetes en recrée un pour revenir à 3.
. "$PSScriptRoot\_commun.ps1"
Utiliser-Contexte

Titre 'Démo 2 : auto-réparation'
Lancer "kubectl -n $Ns get pods -l app=jee-app"

$victime = kubectl -n $Ns get pods -l app=jee-app -o jsonpath='{.items[0].metadata.name}'
Etape "On « tue » le pod $victime"
Lancer "kubectl -n $Ns delete pod $victime --wait=false"

Etape 'Kubernetes détecte qu''il manque un pod et en crée un nouveau'
for ($i = 0; $i -lt 6; $i++) {
    Start-Sleep -Seconds 2
    Write-Host "  --- après $(2 * ($i + 1)) s ---" -ForegroundColor DarkGray
    kubectl -n $Ns get pods -l app=jee-app --no-headers
}

Etape 'Pendant ce temps, l''application répond toujours (les 2 autres pods servent les requêtes)'
1..5 | ForEach-Object {
    $info = Lire-Info
    if ($info) { Write-Host "  OK -> $($info.pod)" -ForegroundColor Green } else { Write-Host '  ERREUR' -ForegroundColor Red }
}

Etape 'Attente du retour à 3 pods prêts'
Lancer "kubectl -n $Ns rollout status deployment/jee-app --timeout=180s"
Lancer "kubectl -n $Ns get pods -l app=jee-app"
