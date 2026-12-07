# ADR-001 — Keycloak sebagai Identity and Access Management

- **Tanggal:** 2026-11-22
- **Status:** Dipilih sebagai rancangan; konfigurasi Keycloak teramati, tetapi integrasi dengan endpoint aplikasi belum diverifikasi.

## Konteks

PKM Connect memiliki pengguna mahasiswa dan dosen dengan kewenangan yang berbeda. Oleh karena itu, diperlukan pengelolaan identitas dan role yang terpusat agar pembagian akses dapat diatur secara konsisten.

## Keputusan

Menggunakan Keycloak dengan realm `capstone` untuk pengelolaan identitas pengguna dan role (`mahasiswa` dan `dosen`). Keycloak dipilih sebagai komponen IAM yang akan mendukung proses autentikasi dan otorisasi pada aplikasi PKM Connect.

Integrasi verifikasi token OIDC/JWT dan penerapan pembatasan akses pada endpoint Quarkus masih menjadi bagian implementasi dan pengujian lanjutan yang perlu dibuktikan.

## Alasan

Keycloak menyediakan pengelolaan pengguna dan role secara terpusat. Administrator dapat mengatur akun serta meninjau pemetaan role melalui Admin Console tanpa harus membangun sendiri seluruh mekanisme pengelolaan identitas dan kredensial.

Selain itu, Evidence 06 memperlihatkan bahwa realm `capstone`, akun mahasiswa dan dosen, serta pemetaan role masing-masing sudah tersedia pada lingkungan lokal proyek.

## Alternatif yang Dipertimbangkan

1. **Membangun autentikasi sendiri pada backend:** Alternatif ini memberikan keleluasaan dalam mengatur mekanisme login dan role, tetapi menambah tanggung jawab pengembangan, pengamanan kredensial, dan pemeliharaan sistem autentikasi.

2. **Menggunakan layanan identitas eksternal:** Alternatif ini dapat mengurangi kebutuhan pengelolaan infrastruktur IAM secara mandiri, tetapi menambah ketergantungan pada penyedia layanan serta membutuhkan koneksi jaringan dan pengaturan integrasi tambahan.

## Konsekuensi dan Risiko

- (+) Pengelolaan akun dan role mahasiswa/dosen dapat dilakukan secara terpusat.
- (+) Administrator dapat memeriksa dan mengatur pemetaan role melalui Keycloak Admin Console.
- (-) Keycloak menjadi komponen tambahan yang perlu dijalankan dan dipelihara.
- (-) Konfigurasi role mapping pada Admin Console belum membuktikan bahwa endpoint API sudah menerapkan pembatasan akses berdasarkan role.
- (!) Lingkungan pengembangan masih menggunakan Keycloak `start-dev` dan menampilkan peringatan temporary admin. Konfigurasi tersebut belum dapat dianggap siap untuk lingkungan produksi.
- (!) Kredensial default, nilai konfigurasi contoh, dan pengaturan yang digunakan dalam lingkungan pengembangan saat ini hanya ditujukan untuk keperluan praktikum, pengembangan, dan demonstrasi lokal PKM Connect. Konfigurasi tersebut tidak boleh digunakan langsung pada lingkungan produksi.
- (!) Sebelum diterapkan pada lingkungan produksi, diperlukan penggantian kredensial default, pengamanan secrets, dan penguatan konfigurasi keamanan.

## Bukti dan Verifikasi Lanjutan

**Bukti yang tersedia:**
- `evidence/06-security/01-keycloak-realm.png`
- `evidence/06-security/02-keycloak-users.png`
- `evidence/06-security/03-mahasiswa-role.png`
- `evidence/06-security/04-dosen-role.png`

**Sumber konfigurasi:**
- `infrastructure/docker-compose.yml`
- `infrastructure/keycloak/realm-capstone.json`
- `src/main/resources/application.properties`

**Tindak lanjut:**

1. Mengonfigurasi integrasi OIDC pada aplikasi Quarkus.
2. Memastikan aplikasi dapat memverifikasi token JWT yang diterbitkan Keycloak.
3. Menguji akses endpoint tanpa token untuk memastikan respons `401 Unauthorized`.
4. Menguji akses menggunakan token dengan role yang tidak sesuai untuk memastikan respons `403 Forbidden`.
5. Mendokumentasikan hasil pengujian berdasarkan kondisi implementasi yang sebenarnya.

Hasil pengujian tersebut diperlukan sebelum menyatakan bahwa autentikasi dan otorisasi Keycloak telah diterapkan secara menyeluruh pada aplikasi.