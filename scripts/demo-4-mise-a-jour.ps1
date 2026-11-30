# DÉMO 4 : mise à jour sans coupure (rolling update) de v1.0 vers v2.0.
# Les pods sont remplacés un par un ; on interroge l'application en continu
# pour montrer qu'aucune requête n'échoue.
. "$PSScriptRoot\_commun.ps1"
Utiliser-Contexte

Titre 'Démo 4 : mise à jour progressive v1.0 -> v2.0'
Lancer "kubectl -n $Ns get deployment jee-app -o wide"

Etape 'Nouvelle image : jee-app:2.0 (bandeau vert)'
Lancer "kubectl -n $Ns set image deployment/jee-app wildfly=jee-app:2.0"
Lancer "kubectl -n $Ns annotate deployment/jee-app kubernetes.io/change-cause='Passage en version 2.0' --overwrite"

Etape 'Requêtes en continu pendant la mise à jour (bleu = v1, vert = v2)'
Observer-Rollout

Lancer "kubectl -n $Ns rollout history deployment/jee-app"
Write-Host "`n  Rafraîchissez $Url : le bandeau est maintenant vert (v2.0)." -ForegroundColor Green
