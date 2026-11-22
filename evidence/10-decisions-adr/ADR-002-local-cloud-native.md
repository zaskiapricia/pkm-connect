# ADR-002 — Baseline lokal Docker, k3d/Kubernetes, dan GitOps

- **Tanggal:** 2026-11-22
- **Status:** Baseline dipilih dan file tersedia; deployment aplikasi end-to-end belum diverifikasi di evidence ini

## Konteks
Capstone memerlukan aplikasi yang bisa diperagakan pada lingkungan yang tersedia sambil mempraktikkan container, orchestration, CI/CD dan observability. Infrastruktur cloud eksternal belum menjadi prasyarat pengujian lokal.

## Keputusan
Menggunakan Docker Compose untuk layanan dasar (Gitea, PostgreSQL, Keycloak, Registry); k3d/k3s sebagai cluster Kubernetes lokal dan template Argo CD/GitOps untuk pendekatan deployment deklaratif. Penggunaan ini bersifat **local-first**, bukan klaim cloud publik atau high availability.

## Alasan
Lingkungan lokal mendukung pengulangan demonstrasi pada laptop kelompok, mengurangi ketergantungan biaya layanan luar, dan selaras dengan common infrastructure guide.

## Alternatif
1. Menjalankan semua aplikasi hanya dengan Docker Compose: lebih sederhana, tetapi tidak memenuhi demonstrasi Kubernetes/GitOps secara langsung.
2. Memakai VM/cloud publik sejak awal: lingkungan lebih dekat ke produksi, tetapi memerlukan biaya, akses, dan administrasi tambahan.

## Konsekuensi dan risiko
- (+) Setup dapat diulang melalui skrip dan file konfigurasi.
- (+) Template Kubernetes, readiness/liveness probe serta resource request/limit tersedia.
- (-) Ketahanan tetap dibatasi laptop/single-host; tidak dapat diklaim high availability.
- (-) Template Argo CD dan manifest bukan bukti deployment tersinkron.

## Bukti dan verifikasi lanjutan
- Source: `infrastructure/docker-compose.yml`, `scripts/up-core.ps1`, `scripts/create-cluster.ps1`, `templates/argocd/application.yaml`, `templates/gitops-repo/base/deployment.yaml`.
- Observasi yang telah diberikan: Docker menunjukkan Keycloak, PostgreSQL, Gitea, Registry berjalan; container k3d juga terlihat `Up`.
- **Tindak lanjut:** tampilkan `kubectl get pods`, status `argocd app`, dan uji rollout/akses aplikasi sebelum mengklaim deployment berhasil.
