# Evidence 3 – Health Check Aplikasi & Status Kubernetes Cluster

Dokumen ini berisi bukti bahwa aplikasi **Campus Cloud** berjalan sehat (health check dan metrics) serta bahwa cluster Kubernetes beserta Argo CD dan pod aplikasi dalam kondisi berjalan.

## Daftar Isi

1. [Ringkasan](#ringkasan)
2. [Evidence 3a – Health Check dan Metrics Endpoint](#evidence-3a--health-check-dan-metrics-endpoint)
3. [Evidence 3b – Status Kubernetes Cluster](#evidence-3b--status-kubernetes-cluster)
4. [Cara Reproduksi](#cara-reproduksi)
5. [Kesimpulan](#kesimpulan)

## Ringkasan

| Evidence | Fokus | Hasil |
|---|---|---|
| 3a | Endpoint `/q/health/live`, `/q/health/ready`, `/q/metrics` | Semua berstatus **UP** / HTTP **200** |
| 3b | Node, pod Argo CD, dan pod `campus-cloud` | Node **Ready**, pod aplikasi **Running** |

## Evidence 3a – Health Check dan Metrics Endpoint

**File:** `Evidence_3a.png`
**Alat:** PowerShell (`Invoke-RestMethod`, `Invoke-WebRequest`)
**Base URL:** `http://localhost:8082`

![Evidence 3a](Evidence_3a.png)

### Hasil

| Endpoint | Perintah | Hasil |
|---|---|---|
| Liveness | `Invoke-RestMethod "http://localhost:8082/q/health/live"` | `status: UP`, check `alive` = **UP** |
| Readiness | `Invoke-RestMethod "http://localhost:8082/q/health/ready"` | `status: UP`, check `Database connections health check` = **UP** |
| Metrics | `Invoke-WebRequest "http://localhost:8082/q/metrics" -UseBasicParsing` | HTTP Status **200**, Content-Type `application/openmetrics-text; version=1.0.0; charset=utf-8` |

### Penjelasan

- **Liveness (`/q/health/live`)** menunjukkan proses aplikasi hidup dan merespons.
- **Readiness (`/q/health/ready`)** menunjukkan aplikasi siap menerima trafik. Check koneksi database berstatus UP, artinya aplikasi berhasil terhubung ke database.
- **Metrics (`/q/metrics`)** merespons dengan HTTP 200 dalam format OpenMetrics, sehingga dapat di-scrape oleh Prometheus.

## Evidence 3b – Status Kubernetes Cluster

**File:** `Evidence_3b.png`
**Namespace aplikasi:** `campus-cloud`
**Namespace Argo CD:** `argocd`

![Evidence 3b](Evidence_3b.png)

### Langkah yang Terlihat

1. Pod uji koneksi database dihapus agar tidak tersisa di cluster:

   ```powershell
   kubectl delete pod db-connect-test -n campus-cloud
   ```

   Hasil: `pod "db-connect-test" deleted from campus-cloud namespace`.

2. Status cluster diperiksa:

   ```powershell
   kubectl get nodes
   kubectl get pods -n argocd
   kubectl get pods -n campus-cloud
   ```

### Kubernetes Nodes

| Node | Status | Role | Age | Versi |
|---|---|---|---|---|
| `k3d-campus-cloud-agent-0` | Ready | `<none>` (worker) | 44d | v1.35.5+k3s1 |
| `k3d-campus-cloud-server-0` | Ready | control-plane | 44d | v1.35.5+k3s1 |

### Argo CD Pods (namespace `argocd`)

| Pod | Ready | Status | Restarts | Age |
|---|---|---|---|---|
| `argocd-application-controller-0` | 1/1 | Running | 2 (48m ago) | 23d |
| `argocd-applicationset-controller-7f95b9cd7c-sdv8s` | 1/1 | Running | 2 (48m ago) | 23d |
| `argocd-dex-server-8666767789-v2c5b` | 1/1 | Running | 2 (48m ago) | 23d |
| `argocd-notifications-controller-797f48b4-98kr9` | 1/1 | Running | 2 (48m ago) | 23d |
| `argocd-redis-6fd5864464-b9b5x` | 1/1 | Running | 2 (48m ago) | 23d |
| `argocd-repo-server-c4977564f-jcxhq` | 1/1 | Running | 2 (48m ago) | 23d |
| `argocd-server-59bd8b5c4-rvnrd` | 1/1 | Running | 2 (48m ago) | 23d |

### Campus Cloud Pods (namespace `campus-cloud`)

| Pod | Ready | Status | Restarts | Age |
|---|---|---|---|---|
| `campus-cloud-app-5d58dcb5c4-5mqm2` | 1/1 | **Running** | 0 | 2m43s |
| `db-test` | 0/1 | Completed | 0 | 23d |
| `dns-test` | 0/1 | Completed | 0 | 23d |

### Penjelasan

- Kedua node (control-plane dan worker) berstatus **Ready**, jadi cluster k3d dalam kondisi sehat.
- Semua pod Argo CD berstatus **Running** dengan **1/1 Ready**. Angka restart yang sama (2, terakhir 48 menit lalu) pada semua pod menunjukkan restart terjadi bersamaan, kemungkinan karena cluster atau node dijalankan ulang.
- Pod `campus-cloud-app` berstatus **Running** dengan 0 restart. Umurnya baru 2 menit 43 detik, yang menandakan pod baru dibuat ulang (misalnya setelah deployment atau sinkronisasi Argo CD).
- Pod `db-test` dan `dns-test` berstatus **Completed**. Keduanya adalah pod uji sekali jalan (koneksi database dan DNS) yang sudah selesai dengan sukses, bukan error.

## Cara Reproduksi

```powershell
# Health check dan metrics aplikasi
Invoke-RestMethod "http://localhost:8082/q/health/live" | Format-List
Invoke-RestMethod "http://localhost:8082/q/health/ready" | Format-List
$r = Invoke-WebRequest "http://localhost:8082/q/metrics" -UseBasicParsing
$r.StatusCode
$r.Headers["Content-Type"]

# Status Kubernetes
kubectl get nodes
kubectl get pods -n argocd
kubectl get pods -n campus-cloud
```

> Jika aplikasi berjalan di dalam cluster, akses `localhost:8082` memerlukan port-forward, misalnya `kubectl port-forward svc/<nama-service> 8082:8082 -n campus-cloud`. Sesuaikan nama service dengan konfigurasi Anda.

## Kesimpulan

- Aplikasi sehat: endpoint liveness dan readiness berstatus **UP**, termasuk koneksi database, dan endpoint metrics merespons **HTTP 200**.
- Cluster Kubernetes sehat: kedua node **Ready**, seluruh komponen Argo CD **Running**, dan pod `campus-cloud-app` **Running** tanpa restart.
- Pod uji (`db-test`, `dns-test`) telah **Completed**, dan pod `db-connect-test` sudah dibersihkan.
