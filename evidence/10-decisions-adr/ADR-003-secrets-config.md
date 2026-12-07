# ADR-003 — Pemisahan Konfigurasi dan Secrets

- **Tanggal:** 2026-11-22
- **Status:** Pola konfigurasi dipilih; audit keamanan secrets dan kesiapan produksi belum diverifikasi.

## Konteks

PKM Connect membutuhkan berbagai nilai konfigurasi saat aplikasi dijalankan, seperti kredensial database dan akun administrator layanan. Menyimpan kredensial asli secara langsung di dalam source code atau repository Git dapat meningkatkan risiko kebocoran akses. Oleh karena itu, diperlukan pemisahan antara source code, contoh konfigurasi, dan nilai konfigurasi yang digunakan pada lingkungan lokal.

## Keputusan

Menggunakan `infrastructure/.env.example` sebagai template konfigurasi yang dapat dibagikan kepada anggota kelompok, sedangkan `infrastructure/.env` digunakan untuk menyimpan nilai konfigurasi lokal saat layanan dijalankan dan tidak boleh diunggah ke repository.

Pada konfigurasi Kubernetes, file `secret.example.yaml` digunakan sebagai contoh referensi Secret, sedangkan ConfigMap dan Secret digunakan sesuai kebutuhan konfigurasi aplikasi. File yang berisi kredensial asli, token, dan password tidak boleh dimasukkan ke repository.

## Alasan

Pemisahan source code dan konfigurasi membantu anggota kelompok menyiapkan lingkungan pengembangan dengan struktur konfigurasi yang sama tanpa harus membagikan kredensial lokal. Pendekatan ini juga mengurangi risiko nilai rahasia ikut terunggah ketika perubahan kode dikirim ke repository Git.

## Alternatif yang Dipertimbangkan

1. **Menyimpan seluruh konfigurasi langsung pada source code atau manifest:** Cara ini lebih sederhana dalam pengaturan awal, tetapi berisiko mengekspos kredensial apabila file tersebut dibagikan atau diunggah ke repository.

2. **Menggunakan Vault atau secret manager khusus:** Alternatif ini menyediakan pengelolaan rahasia yang lebih terpusat dan dapat mendukung pengaturan akses serta rotasi kredensial. Namun, penggunaannya membutuhkan infrastruktur dan pengaturan operasional tambahan.

## Konsekuensi dan Risiko

- (+) Contoh konfigurasi dapat dibagikan kepada anggota kelompok tanpa menyertakan nilai kredensial lokal.
- (+) Konfigurasi aplikasi dapat dipisahkan dari source code sehingga lebih mudah disesuaikan dengan lingkungan pengembangan.
- (+) Manifest Kubernetes dapat menggunakan ConfigMap dan Secret untuk kebutuhan konfigurasi aplikasi.
- (-) File `.env` lokal bukan pengganti secret manager dan tidak menyediakan enkripsi maupun rotasi kredensial secara otomatis.
- (!) File `.env.example`, kredensial default, dan konfigurasi yang digunakan dalam proyek ini ditujukan untuk keperluan praktikum, pengembangan, dan demonstrasi lokal PKM Connect. Nilai tersebut tidak boleh digunakan langsung pada lingkungan produksi.
- (!) Sebelum diterapkan pada lingkungan produksi, kredensial default harus diganti dan pengelolaan secrets perlu diperkuat sesuai kebutuhan keamanan operasional.
- (!) Kubernetes Secret tidak otomatis menjamin keamanan data. Pengaturan RBAC, akses terhadap Secret, dan perlindungan penyimpanan tetap perlu diperhatikan.
- (!) File `.env` yang tidak sengaja masuk ke repository dapat menyebabkan kredensial terekspos dan memerlukan penanganan lebih lanjut.

## Bukti dan Verifikasi Lanjutan

**Sumber konfigurasi:**
- `.gitignore`
- `infrastructure/.env.example`
- `infrastructure/docker-compose.yml`
- `templates/gitops-repo/base/secret.example.yaml`
- `SECURITY_NOTES.md`

**Tindak lanjut:**

1. Memeriksa `.gitignore` untuk memastikan file `.env` masuk dalam daftar pengecualian Git.
2. Memeriksa file yang dilacak menggunakan `git ls-files` untuk memastikan file `.env` tidak ikut masuk ke repository.
3. Melakukan pemeriksaan secret scanning untuk mengetahui kemungkinan kredensial yang tidak sengaja tersimpan dalam repository.
4. Memeriksa konfigurasi RBAC dan pembatasan akses terhadap Kubernetes Secret.
5. Menyiapkan prosedur rotasi kredensial apabila konfigurasi akan digunakan pada lingkungan bersama atau produksi.

Hasil pemeriksaan tersebut diperlukan untuk memastikan bahwa pemisahan konfigurasi dan pengelolaan secrets telah diterapkan dengan baik.