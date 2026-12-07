# ADR-002 — Baseline Lokal Docker, k3d/Kubernetes, dan GitOps

- **Tanggal:** 2026-11-22
- **Status:** Baseline teknologi dipilih dan file konfigurasi tersedia; deployment aplikasi secara end-to-end belum diverifikasi dalam evidence ini.

## Konteks

Proyek PKM Connect memerlukan lingkungan pengembangan yang dapat digunakan untuk menjalankan dan memperagakan aplikasi sekaligus mendukung penerapan teknologi container, orchestration, CI/CD, dan observability. Infrastruktur cloud eksternal belum menjadi prasyarat untuk pengujian dan demonstrasi lokal. Oleh karena itu, diperlukan pendekatan infrastruktur yang dapat dijalankan menggunakan perangkat yang tersedia dalam kelompok.

## Keputusan

Menggunakan Docker Compose untuk mengelola layanan infrastruktur dasar seperti Gitea, PostgreSQL, Keycloak, dan Registry. Selain itu, k3d/k3s dipilih sebagai lingkungan Kubernetes lokal, sedangkan Argo CD digunakan sebagai pendekatan GitOps melalui konfigurasi deployment yang bersifat deklaratif.

Pendekatan ini menggunakan konsep **local-first**, yaitu memprioritaskan lingkungan lokal untuk pengembangan dan demonstrasi. Keputusan tersebut bukan berarti infrastruktur sudah berjalan pada cloud publik atau memiliki karakteristik high availability.

## Alasan

Pemilihan teknologi didasarkan pada kebutuhan pengembangan dan demonstrasi proyek dengan lingkungan yang dapat dikelola melalui konfigurasi. Docker Compose memudahkan pengelolaan beberapa layanan dalam satu konfigurasi, sedangkan k3d menyediakan lingkungan Kubernetes lokal yang dapat dijalankan menggunakan container Docker.

Penggunaan Argo CD mendukung pendekatan GitOps, yaitu pengelolaan deployment berdasarkan konfigurasi yang tersimpan dalam repository Git. Dengan pendekatan tersebut, perubahan konfigurasi dapat ditelusuri dan kondisi deployment dapat dikelola berdasarkan deklarasi yang telah ditentukan.

## Alternatif yang Dipertimbangkan

1. **Docker Compose dibandingkan menjalankan layanan secara manual**

   Menjalankan layanan satu per satu dapat dilakukan, tetapi membutuhkan pengaturan dan perintah yang berulang. Docker Compose dipilih karena beberapa layanan dapat dikelola melalui satu file konfigurasi sehingga proses menjalankan dan menghentikan layanan lebih terorganisasi.

2. **k3d dibandingkan Minikube**

   Minikube dan k3d sama-sama dapat digunakan untuk menyediakan lingkungan Kubernetes lokal. k3d dipilih karena menjalankan k3s di dalam container Docker sehingga sesuai dengan pendekatan infrastruktur lokal yang digunakan dalam proyek. Selain itu, pendekatan ini memudahkan pengelolaan cluster dalam lingkungan yang sudah menggunakan Docker.

3. **Argo CD dibandingkan deployment manual**

   Deployment manual mengharuskan pengelola menjalankan proses pembaruan aplikasi secara langsung pada cluster. Argo CD dipilih karena mendukung pendekatan GitOps, yaitu menggunakan konfigurasi dalam repository Git sebagai acuan deployment. Pendekatan ini membantu pengelolaan perubahan aplikasi menjadi lebih terstruktur dan mudah ditelusuri.

4. **Infrastruktur lokal dibandingkan VM atau cloud publik**

   Penggunaan VM atau cloud publik dapat memberikan lingkungan yang lebih mendekati infrastruktur produksi, tetapi membutuhkan biaya, akses jaringan, dan administrasi tambahan. Lingkungan lokal dipilih karena lebih sesuai dengan kebutuhan demonstrasi dan pengembangan awal proyek.

## Konsekuensi dan Risiko

- (+) Pengelolaan layanan infrastruktur dapat dilakukan melalui file konfigurasi dan skrip yang tersedia.
- (+) Lingkungan Kubernetes lokal mendukung pembelajaran dan pengujian konsep container orchestration.
- (+) Pendekatan GitOps membantu pengelolaan konfigurasi deployment secara lebih terstruktur.
- (+) Template Kubernetes telah menyediakan konfigurasi readiness/liveness probe serta resource request/limit.
- (-) Penggunaan beberapa komponen membutuhkan sumber daya perangkat yang cukup besar.
- (-) Ketahanan infrastruktur masih dibatasi oleh penggunaan laptop atau single-host sehingga belum dapat diklaim memiliki high availability.
- (-) Keberadaan template Argo CD dan manifest Kubernetes belum membuktikan bahwa deployment sudah berhasil dan tersinkron.
- (-) Deployment lokal belum dapat dianggap setara dengan lingkungan produksi.
- (!) Konfigurasi infrastruktur, nilai default, dan kredensial yang digunakan saat ini ditujukan untuk keperluan praktikum, pengembangan, dan demonstrasi lokal PKM Connect, bukan untuk lingkungan produksi.
- (!) Pengaturan konfigurasi lokal belum dapat dianggap memenuhi seluruh kebutuhan keamanan operasional pada lingkungan produksi.
- (!) Sebelum digunakan pada lingkungan produksi, diperlukan penggantian kredensial default, pengamanan secrets, pembatasan akses, serta penyesuaian konfigurasi infrastruktur sesuai kebutuhan operasional.

## Bukti dan Verifikasi Lanjutan

**Sumber konfigurasi:**
- `infrastructure/docker-compose.yml`
- `scripts/up-core.ps1`
- `scripts/create-cluster.ps1`
- `templates/argocd/application.yaml`
- `templates/gitops-repo/base/deployment.yaml`

**Observasi yang tersedia:**

Berdasarkan pengamatan lingkungan proyek, layanan Keycloak, PostgreSQL, Gitea, dan Registry telah terlihat berjalan melalui Docker. Container k3d juga telah terlihat dalam status `Up`. Namun, kondisi tersebut belum membuktikan bahwa aplikasi telah berhasil di-deploy dan berjalan sepenuhnya pada cluster Kubernetes.

**Tindak lanjut:**

1. Memeriksa kondisi node Kubernetes menggunakan `kubectl get nodes`.
2. Memeriksa status pod menggunakan `kubectl get pods -A`.
3. Memeriksa status aplikasi pada Argo CD menggunakan `argocd app list` atau tampilan aplikasi pada Argo CD.
4. Melakukan pengujian rollout dan memastikan aplikasi dapat diakses.
5. Mendokumentasikan hasil pengujian menggunakan screenshot atau log aktual.

Hasil verifikasi tersebut diperlukan sebelum menyatakan bahwa deployment Kubernetes dan GitOps telah berhasil diterapkan secara menyeluruh pada PKM Connect.