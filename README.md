# pkm-connect
Cloud-Based PKM Collaboration and Management Platform for coordinating student ideas, lecturer approvals, and PKM team activities.

## Prerequisites
- Docker Desktop (running)
- Git, `kubectl`, `k3d`, `curl`, PowerShell 7

## Quick Start (Local Lab)
1. Verify required tools:
   ```powershell
   .\scripts\doctor.ps1
   ```
2. Start infrastructure, build Quarkus backend, and deploy to `k3d`:
   ```powershell
   .\scripts\setup-demo.ps1
   ```
   *(If local port `5432` is already in use on your machine, update `POSTGRES_PORT` in `infrastructure/.env` after `.env` is generated.)*

3. Verify deployment & endpoints:
   ```powershell
   kubectl get pods -n campus-cloud
   curl.exe -s -H "Host: campus-cloud.localhost" http://localhost:8088/q/health/live
   curl.exe -s -H "Host: campus-cloud.localhost" http://localhost:8088/q/health/ready
   curl.exe -s -H "Host: campus-cloud.localhost" http://localhost:8088/api/ideas
   ```

## Local Service URLs
- **Gitea:** `http://127.0.0.1:3001`
- **Keycloak:** `http://localhost:8081`
- **Container Registry:** `http://localhost:5001/v2/_catalog`
- **Prometheus:** `http://localhost:9090`
- **Grafana:** `http://localhost:3000`
