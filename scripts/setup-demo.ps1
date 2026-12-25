$ErrorActionPreference = 'Stop'

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$RootDir = Split-Path -Parent $ScriptDir
$InfraDir = Join-Path $RootDir 'infrastructure'
$EnvFile = Join-Path $InfraDir '.env'
$EnvExample = Join-Path $InfraDir '.env.example'

Write-Host '== 1. Cek .env =='
if (-not (Test-Path $EnvFile)) {
  if (Test-Path $EnvExample) {
    Copy-Item $EnvExample $EnvFile
    Write-Host 'Created infrastructure/.env from .env.example'
  } else {
    throw "Missing $EnvExample"
  }
}

Write-Host '== 2. Start Core Services (Gitea, Postgres, Keycloak, Registry) =='
& (Join-Path $ScriptDir 'up-core.ps1')

Write-Host '== 3. Create/Check k3d Cluster =='
& (Join-Path $ScriptDir 'create-cluster.ps1')

$argocdNs = kubectl get ns argocd -o name 2>$null
if (-not $argocdNs) {
  Write-Host '== 3b. Bootstrap Gitea, ArgoCD & Project =='
  & (Join-Path $ScriptDir 'bootstrap-gitea.ps1')
  & (Join-Path $ScriptDir 'install-argocd.ps1')
  & (Join-Path $ScriptDir 'bootstrap-project.ps1')
}

Write-Host '== 4. Start Observability (Prometheus, Grafana) =='
& (Join-Path $ScriptDir 'up-observability.ps1')

Write-Host '== 5. Build Quarkus PKM Connect (Java 21 container) =='
docker run --rm -v "${RootDir}:/workspace" -w /workspace maven:3.9-eclipse-temurin-21 mvn package -DskipTests
if ($LASTEXITCODE -ne 0) { throw 'Maven build failed' }

Write-Host '== 6. Build & Push Docker Image to Local Registry =='
docker build -f (Join-Path $RootDir 'src\main\docker\Dockerfile.jvm') -t localhost:5001/student/campus-cloud-app:v1 $RootDir
if ($LASTEXITCODE -ne 0) { throw 'Docker build failed' }
docker push localhost:5001/student/campus-cloud-app:v1
if ($LASTEXITCODE -ne 0) { throw 'Docker push failed' }

Write-Host '== 7. Deploy campus-cloud-app to Kubernetes =='
kubectl apply -f (Join-Path $InfraDir 'k8s\campus-cloud-app.yaml')
kubectl -n campus-cloud create secret generic campus-cloud-app-secret --from-literal=DB_PASSWORD=capstone --dry-run=client -o yaml | kubectl apply -f -
kubectl -n campus-cloud rollout status deployment/campus-cloud-app --timeout=120s

$hpaFile = Join-Path $RootDir 'evidence\08-reliability-recovery\hpa.yaml'
if (Test-Path $hpaFile) {
  Write-Host '== 8. Apply HPA (Evidence 08) =='
  kubectl apply -f $hpaFile 2>$null
}

Write-Host ''
Write-Host '== READY FOR DEMO =='
Write-Host 'Health Live : curl.exe -H "Host: campus-cloud.localhost" http://localhost:8088/q/health/live'
Write-Host 'Health Ready: curl.exe -H "Host: campus-cloud.localhost" http://localhost:8088/q/health/ready'
Write-Host 'API Ideas   : curl.exe -H "Host: campus-cloud.localhost" http://localhost:8088/api/ideas'
Write-Host 'Gitea       : http://127.0.0.1:3001'
Write-Host 'Keycloak    : http://localhost:8081'
Write-Host 'Prometheus  : http://localhost:9090'
Write-Host 'Grafana     : http://localhost:3000'
