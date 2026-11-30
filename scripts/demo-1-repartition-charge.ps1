# DÉMO 1 : répartition de charge.
# 12 requêtes vers la même URL : Nginx Ingress les répartit entre les pods WildFly.
. "$PSScriptRoot\_commun.ps1"
Utiliser-Contexte

Titre 'Démo 1 : répartition de charge par Nginx Ingress'
Lancer "kubectl -n $Ns get pods -l app=jee-app -o wide"

Etape "12 requêtes vers $Url/info"
$compteur = @{}
1..12 | ForEach-Object {
    $info = Lire-Info
    if ($info) {
        Write-Host ("  Requête {0,2} -> pod {1}  (noeud {2})" -f $_, $info.pod, $info.noeud)
        $compteur[$info.pod] = 1 + [int]$compteur[$info.pod]
    } else {
        Write-Host ("  Requête {0,2} -> ERREUR" -f $_) -ForegroundColor Red
    }
}

Etape 'Bilan : nombre de requêtes traitées par chaque pod'
$compteur.GetEnumerator() | Sort-Object Name | ForEach-Object {
    Write-Host ("  {0}  {1}" -f $_.Name, ('#' * $_.Value)) -ForegroundColor Cyan
}
