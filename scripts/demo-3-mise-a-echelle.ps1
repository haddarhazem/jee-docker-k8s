# DÉMO 3 : mise à l'échelle (scaling).
# On passe de 3 à 5 serveurs WildFly avec une seule commande, puis on revient à 3.
param([int]$Replicas = 5, [switch]$SansPause)
. "$PSScriptRoot\_commun.ps1"
Utiliser-Contexte

Titre "Démo 3 : mise à l'échelle (3 -> $Replicas pods)"
Lancer "kubectl -n $Ns get pods -l app=jee-app -o wide"

Etape "Passage à $Replicas réplicas"
Lancer "kubectl -n $Ns scale deployment/jee-app --replicas=$Replicas"
Lancer "kubectl -n $Ns rollout status deployment/jee-app --timeout=300s"
Lancer "kubectl -n $Ns get pods -l app=jee-app -o wide"

Etape 'Les nouveaux pods reçoivent du trafic'
$pods = @{}
1..30 | ForEach-Object { $i = Lire-Info; if ($i) { $pods[$i.pod] = 1 } }
Write-Host "  Pods différents ayant répondu : $($pods.Count)" -ForegroundColor Cyan
$pods.Keys | Sort-Object | ForEach-Object { Write-Host "   - $_" }

if (-not $SansPause) { Read-Host "`nAppuyez sur Entrée pour revenir à 3 réplicas" | Out-Null }
Etape 'Retour à 3 réplicas'
Lancer "kubectl -n $Ns scale deployment/jee-app --replicas=3"
Lancer "kubectl -n $Ns rollout status deployment/jee-app --timeout=120s"
Lancer "kubectl -n $Ns get pods -l app=jee-app"
