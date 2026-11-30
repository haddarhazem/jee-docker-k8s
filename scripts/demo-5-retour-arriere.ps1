# DÉMO 5 : retour arrière (rollback).
# La v2 pose problème ? Une commande suffit pour revenir à la version précédente.
. "$PSScriptRoot\_commun.ps1"
Utiliser-Contexte

Titre 'Démo 5 : retour arrière vers la version précédente'
Lancer "kubectl -n $Ns rollout history deployment/jee-app"

Etape 'Annulation de la dernière mise à jour'
Lancer "kubectl -n $Ns rollout undo deployment/jee-app"

Etape 'Requêtes en continu pendant le retour arrière'
Observer-Rollout

Lancer "kubectl -n $Ns get deployment jee-app -o wide"
Write-Host "`n  Rafraîchissez $Url : le bandeau est redevenu bleu (v1.0)." -ForegroundColor Green
