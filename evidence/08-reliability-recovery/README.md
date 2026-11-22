# Evidence 08 — Reliability & Disaster Recovery

| Parameter | Isi |
|---|---|
| Scope | Reliability & Disaster Recovery: backup/restore PostgreSQL, self-healing pod, dan HPA pada cluster Kubernetes capstone |
| Owner | Muhammad Nafis Dwi Noviansyah (2410512112) |
| Source / Version | PostgreSQL 17.11 (container capstone-postgres), pg_dump/pg_restore 17.11, k3d cluster capstone (k3s v1.35.5), kubectl, PowerShell 7.7.0 |
| Timestamp | 2026-11-23, 02:30-02:41 WIB |
| Method | (1) Skema dan seed PKM Connect diterapkan, ditambah 3 baris pkm_idea. (2) Backup dengan `scripts/backup-postgres.ps1` menghasilkan `capstone-20261123-023202.dump`. (3) Tabel di-DROP, lalu dipulihkan dengan `pg_restore --clean --if-exists`. (4) Pod `capstone-app-5888f597f8-w9zbh` dihapus untuk menguji self-healing. (5) HPA `capstone-app-hpa` dibuat (min 1, max 3, target CPU 50%). |
| Observation | Dump berukuran 10.622 bytes. Sebelum DROP: mahasiswa 1, dosen 1, pkm_idea 3; setelah restore kembali 1, 1, 3 dan relasi FK utuh. Pod pengganti `x2rkr` Running 1/1 sekitar 8 detik tanpa restart. Endpoint /health menjawab HTTP 200 via port 8088. HPA menunjukkan cpu 1%/50% dengan 1 replika, berstatus AbleToScale dan ScalingActive (ValidMetricFound). |
| Interpretation | Prosedur backup-restore berfungsi dan data beserta relasinya dapat dipulihkan. Kubernetes memulihkan pod secara otomatis, dan HPA siap menambah replika (maks 3) saat CPU melewati 50% dari request. |
| Limitation | Diuji di laptop lokal dengan data demo kecil dan beban minimal. Backup hanya disimpan lokal (belum ada salinan offsite atau jadwal otomatis). Skala HPA belum diuji dengan load test. Script `.ps1` memerlukan PowerShell 7. |
| Decision Supported | Prosedur backup-restore layak dijadikan SOP recovery, self-healing Kubernetes cukup untuk ketersediaan layanan dasar, dan HPA dengan batas 1-3 replika dipakai sebagai kebijakan autoscaling awal. |

## Bukti
Lihat file `08-01` sampai `08-10` di folder ini. Manifest HPA: `hpa.yaml`.