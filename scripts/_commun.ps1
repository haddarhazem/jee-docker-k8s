# Fonctions partagées par les scripts (chargé avec ". $PSScriptRoot\_commun.ps1")

$ErrorActionPreference = 'Stop'
$Racine   = Split-Path -Parent $PSScriptRoot
$Cluster  = 'jee-demo'
$Contexte = "kind-$Cluster"
$Ns       = 'jee-demo'
$Url      = 'http://localhost'

function Titre($texte) {
    Write-Host ''
    Write-Host ('=' * 70) -ForegroundColor DarkGray
    Write-Host "  $texte" -ForegroundColor Cyan
    Write-Host ('=' * 70) -ForegroundColor DarkGray
}

function Etape($texte) { Write-Host "`n> $texte" -ForegroundColor Yellow }

# Exécute une commande en l'affichant (pour que le public voie la commande)
function Lancer([string]$commande) {
    Write-Host "  PS> $commande" -ForegroundColor Green
    Invoke-Expression $commande
    if ($LASTEXITCODE -ne 0) { throw "Échec de la commande : $commande" }
}

# S'assure que kubectl parle bien au cluster du projet (et pas à un autre)
function Utiliser-Contexte {
    kubectl config use-context $Contexte | Out-Null
    if ($LASTEXITCODE -ne 0) { throw "Cluster '$Cluster' introuvable : lancez d'abord scripts\01-creer-cluster.ps1" }
}

# Appelle /info et renvoie l'objet (pod, noeud, version, etudiants), ou $null si erreur
function Lire-Info {
    try { return Invoke-RestMethod -Uri "$Url/info" -TimeoutSec 3 -DisableKeepAlive }
    catch { return $null }
}

# Interroge l'application en boucle pendant qu'un rollout se déroule
# et prouve qu'il n'y a aucune coupure (compte les erreurs).
function Observer-Rollout([int]$timeoutSec = 240) {
    $ok = 0; $erreurs = 0; $debut = Get-Date
    while (((Get-Date) - $debut).TotalSeconds -lt $timeoutSec) {
        $info = Lire-Info
        $t = '{0,5:N1}s' -f ((Get-Date) - $debut).TotalSeconds
        if ($info) {
            $ok++
            $couleur = if ($info.version -eq '2.0') { 'Green' } else { 'Blue' }
            Write-Host ("  $t  v{0}  servi par {1}" -f $info.version, $info.pod) -ForegroundColor $couleur
        } else {
            $erreurs++
            Write-Host "  $t  ERREUR (pas de réponse)" -ForegroundColor Red
        }
        $s = kubectl -n $Ns get deploy jee-app -o jsonpath='{.metadata.generation} {.status.observedGeneration} {.spec.replicas} {.status.updatedReplicas} {.status.availableReplicas} {.status.replicas}'
        $g, $og, $voulu, $maj, $dispo, $total = $s -split ' '
        if ($g -eq $og -and $maj -eq $voulu -and $dispo -eq $voulu -and $total -eq $voulu) { break }
        Start-Sleep -Milliseconds 400
    }
    Write-Host ''
    Write-Host "  Requêtes réussies : $ok   |   Requêtes en erreur : $erreurs" -ForegroundColor Cyan
}
