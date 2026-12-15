# Evidence 7 – Monitoring & Observability (Prometheus + Grafana)

Dokumen ini adalah bukti (evidence) bahwa aplikasi **Capstone App** sudah terhubung ke stack monitoring berbasis **Prometheus** dan **Grafana** di lingkungan lokal.

## Daftar Isi

1. [Ringkasan](#ringkasan)
2. [Arsitektur](#arsitektur)
3. [Evidence 7a – Prometheus Target Health](#evidence-7a--prometheus-target-health)
4. [Evidence 7b – Grafana Dashboard](#evidence-7b--grafana-dashboard)
5. [Cara Reproduksi](#cara-reproduksi)
6. [Kesimpulan](#kesimpulan)

## Ringkasan

| Komponen | URL | Fungsi |
|---|---|---|
| Capstone App | `http://localhost:8088/metrics` | Mengekspos metrik aplikasi |
| Prometheus | `http://localhost:9090` | Mengumpulkan (scrape) dan menyimpan metrik |
| Grafana | `http://localhost:3000` | Visualisasi metrik dalam dashboard |

## Arsitektur

```
┌──────────────┐   scrape /metrics   ┌──────────────┐   query (PromQL)   ┌──────────────┐
│ Capstone App │ ◄────────────────── │  Prometheus  │ ◄───────────────── │   Grafana    │
│   :8088      │                     │    :9090     │                    │    :3000     │
└──────────────┘                     └──────────────┘                    └──────────────┘
```

Prometheus berjalan di dalam Docker, sehingga aplikasi di mesin host diakses melalui alamat `host.docker.internal:8088`.

## Evidence 7a – Prometheus Target Health

**File:** `Evidence_7a.jpeg`
**Halaman:** `http://localhost:9090/targets` (Status → Target health)

![Evidence 7a](Evidence_7a.jpeg)

### Hasil

| Scrape Pool | Endpoint | Labels | State | Scrape Duration |
|---|---|---|---|---|
| `capstone-app` | `http://host.docker.internal:8088/metrics` | `environment="local-capstone"`, `instance="host.docker.internal:8088"`, `job="capstone-app"` | **UP** | 2 ms |
| `prometheus` | `http://localhost:9090/metrics` | `instance="localhost:9090"`, `job="prometheus"` | **UP** | 5 ms |

### Penjelasan

- Kedua scrape pool menunjukkan status **1 / 1 up**, artinya semua target berhasil di-scrape.
- Target `capstone-app` memiliki label tambahan `environment="local-capstone"` yang membedakan metrik dari lingkungan lokal.
- Waktu scrape yang singkat (2 ms dan 5 ms) menunjukkan endpoint merespons dengan cepat.
- Target `prometheus` adalah self-monitoring, yaitu Prometheus memantau dirinya sendiri.

## Evidence 7b – Grafana Dashboard

**File:** `Evidence_7b.png`
**Dashboard:** `Capstone App - Observability`
**Rentang waktu:** Last 6 hours

![Evidence 7b](Evidence_7b.png)

### Panel

| Panel | Nilai | Keterangan |
|---|---|---|
| **Application Uptime** | `1` | Aplikasi dalam kondisi hidup (1 = up, 0 = down) |
| **HTTP Requests Total (placeholder, static)** | `42` | Nilai statis sebagai placeholder, **bukan** hasil hitung request nyata dari aplikasi |
| **Target Status Over Time** | Garis di nilai `1` | Target `capstone-app` (hijau) dan `prometheus` (kuning) berstatus up sejak data mulai terekam sekitar pukul 21:30 |
| **Availability (SLI)** | `100%` | Ketersediaan layanan 100% pada rentang waktu yang dipilih |

### Catatan

- Grafik pada panel *Target Status Over Time* baru terisi di sekitar pukul 21:30 karena stack monitoring baru dijalankan pada saat itu. Sebelumnya belum ada data yang di-scrape.
- Panel *HTTP Requests Total* masih berupa placeholder statis. Untuk menampilkan data nyata, aplikasi perlu mengekspos metrik counter request (misalnya `http_requests_total`) pada endpoint `/metrics`.

### Query PromQL yang Digunakan

> Catatan: query di bawah adalah perkiraan berdasarkan nama panel. Sesuaikan dengan query asli di dashboard Anda.

```promql
# Application Uptime
up{job="capstone-app"}

# Target Status Over Time
up

# Availability (SLI)
avg_over_time(up{job="capstone-app"}[$__range]) * 100
```

## Cara Reproduksi

> Sesuaikan path dan nama file dengan konfigurasi proyek Anda.

### 1. Konfigurasi Prometheus (`prometheus.yml`)

```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: "prometheus"
    static_configs:
      - targets: ["localhost:9090"]

  - job_name: "capstone-app"
    metrics_path: /metrics
    static_configs:
      - targets: ["host.docker.internal:8088"]
        labels:
          environment: "local-capstone"
```

### 2. Menjalankan Prometheus dan Grafana

```bash
docker run -d --name prometheus -p 9090:9090 \
  -v $(pwd)/prometheus.yml:/etc/prometheus/prometheus.yml \
  prom/prometheus

docker run -d --name grafana -p 3000:3000 grafana/grafana
```

### 3. Menghubungkan Grafana ke Prometheus

1. Buka `http://localhost:3000`, lalu masuk ke **Connections → Data sources → Add data source**.
2. Pilih **Prometheus**.
3. Isi URL dengan `http://host.docker.internal:9090`, lalu klik **Save & test**.

### 4. Verifikasi

1. Buka `http://localhost:9090/targets` dan pastikan semua target berstatus **UP**.
2. Buka dashboard **Capstone App - Observability** di Grafana dan pastikan semua panel menampilkan data.

## Kesimpulan

- Aplikasi berhasil mengekspos metrik di endpoint `/metrics` dan di-scrape oleh Prometheus tanpa error.
- Grafana berhasil menampilkan metrik tersebut pada dashboard dengan empat panel: uptime, total request HTTP (placeholder), status target dari waktu ke waktu, dan availability (SLI) sebesar 100%.
- Seluruh target berstatus **UP** secara konsisten, sehingga pipeline monitoring (App → Prometheus → Grafana) berfungsi dengan baik.
