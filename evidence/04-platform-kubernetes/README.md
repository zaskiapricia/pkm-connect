# Evidence M3 — Cloud-Native Platform (Kubernetes)

| Field | Keterangan |
| :--- | :--- |
| **Scope** | Orkestrasi kontainer, konfigurasi workload deklaratif, service networking, dan Traefik Ingress. |
| **Owner** | Muhammad Nafis Dwi Noviansyah (2410512112) |
| **Source / Version** | k3d v5.9.0 / Kubernetes v1.35.5-k3s1 / Traefik Ingress Controller |
| **Timestamp** | 10 November 2026, 14:30 WIB |
| **Method** | Deployment deklaratif berbasis Kubernetes Manifests (Deployment, Service, Ingress, Liveness/Readiness Probes, dan Resource Requests/Limits). |
| **Observation** | Node cluster k3d berstatus `Ready` (`k3d-capstone-server-0` dan `k3d-capstone-agent-0`). Workload berhasil di-deploy ke namespace `capstone` dengan port 8080 ter-expose via Service dan dapat diakses dari host via Ingress Traefik. Pod berstatus `Running`. |
| **Interpretation** | Membuktikan bahwa sistem PKM Connect dapat di-deploy secara konsisten (*repeatable*) ke platform cloud-native dan siap melayani traffic dari luar cluster. |
| **Limitation** | Pengujian dijalankan pada cluster k3d lokal di atas Docker Windows (single-host), sehingga belum memvalidasi ketahanan multi-zone public cloud sesungguhnya. |
| **Decision Supported** | Memvalidasi **ADR-001** (arsitektur cloud provider-neutral) dan skenario kualitas **QS-01** (alokasi batas resource CPU/RAM). |

### File Artefak:
- Bukti visual: `04_evidence.jpg`
