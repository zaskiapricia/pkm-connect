# ADR-001 — Keycloak sebagai Identity and Access Management

- **Tanggal:** 2026-11-22
- **Status:** Dipilih sebagai rancangan; konfigurasi Keycloak teramati, integrasi endpoint belum diverifikasi
- **Konteks:** PKM Connect memiliki pengguna mahasiswa dan dosen dengan kewenangan berbeda. Identitas dan role perlu dikelola secara konsisten.

## Keputusan
Menggunakan Keycloak realm `capstone` untuk pengelolaan identitas dan role (`mahasiswa` dan `dosen`) sebagai landasan autentikasi/otorisasi aplikasi. Integrasi verifikasi JWT/OIDC dan pembatasan endpoint Quarkus adalah pekerjaan implementasi dan pengujian yang masih harus dibuktikan.

## Alasan
Keycloak menyediakan pengelolaan user dan role terpusat; administrator dapat meninjau role mapping tanpa membangun sendiri sistem manajemen kredensial. Evidence 06 memperlihatkan realm, akun, dan pemetaan role yang sudah aktif dalam lingkungan lokal.

## Alternatif
1. Membuat login dan tabel role sendiri di backend: lebih sederhana pada awalnya tetapi menambah tanggung jawab keamanan dan perawatan kredensial.
2. Menggunakan layanan identitas eksternal: berpotensi mengurangi operasi lokal, tetapi menambah ketergantungan layanan dan akses jaringan.

## Konsekuensi dan risiko
- (+) Role mahasiswa/dosen dapat dikelola pada satu layanan IAM.
- (-) Keycloak menjadi dependensi operasional tambahan.
- (-) Role mapping pada console **belum** berarti request API ditolak jika tidak punya role.
- (!) Lingkungan contoh menjalankan Keycloak `start-dev` dengan peringatan temporary admin; ini bukan konfigurasi produksi.

## Bukti dan verifikasi lanjutan
- Teramati: `evidence/06-security/01-keycloak-realm.png` sampai `04-dosen-role.png`.
- Source: `infrastructure/docker-compose.yml`, `infrastructure/keycloak/realm-capstone.json`, `src/main/resources/application.properties`.
- **Tindak lanjut:** konfigurasikan OIDC di Quarkus, buat pengujian akses tanpa token (401) dan role tidak sesuai (403), lalu dokumentasikan hasil realnya. Jangan klaim status uji sebelum dilakukan.
