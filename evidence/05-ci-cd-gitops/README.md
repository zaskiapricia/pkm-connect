# Evidence M4 — Delivery Automation & GitOps (Argo CD)

| Field | Keterangan |
| :--- | :--- |
| **Scope** | Otomasi pipeline pengiriman aplikasi (*Continuous Delivery*) berbasis GitOps menggunakan Argo CD dan Gitea. |
| **Owner** | Muhammad Nafis Dwi Noviansyah (2410512112) |
| **Source / Version** | Argo CD v3.5.6 / Gitea Actions v28.2.0 / Local OCI Registry localhost:5001 |
| **Timestamp** | 10 November 2026, 14:40 WIB |
| **Method** | Menghubungkan Git repository `capstone-gitops` ke Argo CD Controller untuk rekonsiliasi status cluster otomatis (*self-healing & automated sync*). |
| **Observation** | Argo CD Application `capstone-app` berstatus **`Synced`** (sinkron dengan Git commit terbaru) dan **`Healthy`** (semua resource Kubernetes berjalan tanpa degradasi). CI pipeline memisahkan tugas build kontainer tanpa menjalankan `kubectl apply` langsung. |
| **Interpretation** | Memenuhi kaidah GitOps murni di mana Git menjadi *single source of truth* untuk seluruh state cluster, menjamin *traceability* dan kemampuan *rollback* instan. |
| **Limitation** | Git repository saat ini masih berada di local Gitea instance laptop, belum menggunakan cloud Git hosting privat eksternal. |
| **Decision Supported** | Memvalidasi kepatuhan pada prinsip *Separation of Concerns* (CI memproduksi artefak immutable, Argo CD merekonsiliasi cluster). |

### File Artefak:
- Bukti visual: `05_evidence.jpg`
