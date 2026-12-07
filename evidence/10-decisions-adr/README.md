# Evidence 10 — Architecture Decisions (ADR)

## Tujuan
Mendokumentasikan pilihan arsitektur PKM Connect beserta alasan, alternatif, konsekuensi, bukti yang tersedia, dan batasan verifikasinya. Dokumentasi ini merupakan **catatan keputusan**, bukan klaim bahwa seluruh rancangan telah terimplementasi.

## Daftar keputusan

| ID | Judul | Status dokumentasi | Rujukan |
|---|---|---|---|
| ADR-001 | Keycloak sebagai Identity and Access Management | Dipilih sebagai rancangan; konfigurasi IAM teramati, enforcement API belum teruji | [ADR-001](ADR-001-keycloak-iam.md) |
| ADR-002 | Infrastruktur lokal Docker dan k3d/Kubernetes | Baseline proyek tersedia; Keycloak dan layanan inti teramati berjalan; deployment aplikasi pada k3d belum diverifikasi di evidence ini | [ADR-002](ADR-002-local-cloud-native.md) |
| ADR-003 | Konfigurasi dan secrets dipisahkan dari source code | Pola konfigurasi dicantumkan; keamanan seluruh runtime secrets belum diaudit | [ADR-003](ADR-003-secrets-config.md) |

## Metadata evidence (9 parameter)

| Parameter | Keterangan |
|---|---|
| **Scope** | Pilihan arsitektur IAM, platform cloud-native lokal, dan pengelolaan konfigurasi/secrets untuk PKM Connect. |
| **Owner** | Nahda Nur Fadillah — Evidence 10: Architecture Decisions. |
| **Source/Version** | Repository `zaskiapricia/pkm-connect`; Keycloak 26.8.1, PostgreSQL 17, konfigurasi Docker Compose, serta template k3d/k3s dan Argo CD yang tersedia di repository. Versi komponen lainnya mengikuti konfigurasi proyek. |
| **Timestamp** | 2026-11-22 (penyusunan dokumentasi; bukan waktu pengujian seluruh komponen). |
| **Method** | Meninjau konfigurasi, template, `SECURITY_NOTES.md`, panduan capstone, serta hasil pengamatan Keycloak dari Evidence 06; menyusun ADR berisi konteks, alternatif, keputusan, trade-off dan keterbatasan. |
| **Observation** | Realm `capstone`, akun `mahasiswa01`/`dosen01`, dan role mapping telah diamati melalui Evidence 06. Repository juga menyediakan konfigurasi Docker Compose serta template Kubernetes untuk mendukung rancangan infrastruktur proyek. |
| **Interpretation** | Arsitektur memilih IAM terpusat dan baseline platform lokal yang dapat direproduksi; keamanan operasional membutuhkan pengujian dan hardening tambahan. |
| **Limitation** | Belum ada bukti dalam dokumen ini bahwa Quarkus API menegakkan otorisasi Keycloak, seluruh deployment GitOps sudah tersinkron, atau secrets produksi dikelola secara aman. Keputusan dalam ADR perlu dikonfirmasi tim dan ditinjau kembali jika implementasi berubah. Seluruh kredensial default, nilai konfigurasi contoh, dan pengaturan yang digunakan dalam proyek ini ditujukan untuk keperluan praktikum, pengembangan, dan demonstrasi lokal PKM Connect, bukan untuk lingkungan produksi. Sebelum diterapkan pada lingkungan produksi, diperlukan penggantian kredensial default, pengamanan secrets, pembatasan akses, dan penguatan konfigurasi keamanan. |
| **Decision Supported** | Melanjutkan implementasi dan verifikasi integrasi Keycloak, deployment Kubernetes/GitOps serta pengelolaan rahasia sebelum klaim produksi. |

## Sumber yang dapat ditelusuri
- `guides/Cloud_Computing_Final_Capstone_Project_Guideline.docx` (bagian 9.1: `10-decisions-adr`, evidence standard dan architecture decisions)
- `guides/Cloud_Computing_Common_Capstone_Infrastructure_Guide.docx`
- `infrastructure/docker-compose.yml`
- `infrastructure/keycloak/realm-capstone.json`
- `src/main/resources/application.properties`
- `templates/gitops-repo/base/deployment.yaml`
- `templates/gitops-repo/base/secret.example.yaml`
- `SECURITY_NOTES.md`
- `evidence/06-security/README.md` dan screenshot terkait.

## Catatan review kelompok
Sebelum merge: pastikan penanggung jawab arsitektur menyetujui keputusan ini; perbarui status ADR jika sudah diterapkan/diubah, lalu tautkan evidence uji aktual yang relevan. Jangan menambahkan token, password, atau isi `.env`.
