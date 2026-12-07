# Evidence 06 — Security: Keycloak Identity & Access Management (IAM)

## Ringkasan

Evidence ini mendokumentasikan konfigurasi Identity & Access Management (IAM) menggunakan **Keycloak 26.8.1** pada lingkungan lokal proyek **PKM Connect**. Pemeriksaan dilakukan pada realm `capstone`, termasuk keberadaan pengguna `mahasiswa01` dan `dosen01` serta role mapping masing-masing pengguna.

## Metadata Evidence — 9 Parameter

| Parameter | Keterangan |
|---|---|
| **Scope** | Pemeriksaan konfigurasi IAM Keycloak pada realm `capstone`: akses Admin Console, daftar pengguna, dan role mapping untuk akun mahasiswa serta dosen. |
| **Owner** | Nahda Nur Fadillah — Evidence 06: Security. |
| **Source/Version** | Keycloak **26.8.1**, image `quay.io/keycloak/keycloak:26.8.1`, dijalankan dengan Docker pada port host `127.0.0.1:8081`; sumber bukti: Keycloak Admin Console dan log container lokal. |
| **Timestamp** | **22 November 2026 (WIB, UTC+07:00)**. Waktu screenshot secara presisi tidak dicatat; log startup mencatat Keycloak mulai berjalan pada `2026-11-22 01:51:24` (timestamp log container). |
| **Method** | (1) Menjalankan infrastruktur dengan `./scripts/up-core.ps1` dari PowerShell; (2) memeriksa container melalui `docker ps` dan `docker logs capstone-keycloak --tail 30`; (3) membuka `http://localhost:8081/admin/`, login sebagai administrator, dan memilih realm `capstone`; (4) memeriksa menu **Users**; (5) membuka tab **Role mapping** untuk `mahasiswa01` dan `dosen01`; (6) menyimpan screenshot hasil pemeriksaan. |
| **Observation** | Keycloak berhasil startup dan realm `capstone` dapat dibuka. Daftar Users menampilkan enam akun, termasuk `mahasiswa01` dan `dosen01`. User `mahasiswa01` berstatus **Enabled** dan memiliki role `mahasiswa` serta `default-roles-capstone`; user `dosen01` berstatus **Enabled** dan memiliki role `dosen` serta `default-roles-capstone`. Kolom **Inherited** untuk role yang terlihat bernilai `False`. |
| **Interpretation** | Realm `capstone` telah memiliki identitas pengguna dan pemetaan role terpisah untuk mahasiswa dan dosen. Hal ini mendukung rancangan pengelolaan identitas terpusat dan pemisahan peran pada PKM Connect. |
| **Limitation** | Bukti ini hanya memverifikasi konfigurasi IAM pada Keycloak di lingkungan *development* lokal. **Belum** dilakukan pengujian token OIDC/JWT maupun pengujian untuk memastikan endpoint API PKM Connect benar-benar menerapkan kontrol akses berbasis *role*. Selain itu, Admin Console menunjukkan bahwa akun administrator yang digunakan masih berstatus **temporary admin**, sehingga konfigurasi ini belum dapat dianggap siap untuk lingkungan produksi. Proses impor ulang realm juga dilewati karena realm `capstone` sudah tersedia (`Realm 'capstone' already exists. Import skipped`). Dengan demikian, pengguna dan *role mapping* yang ditampilkan merupakan kondisi aktual realm saat pemeriksaan dilakukan, bukan hasil verifikasi langsung dari proses impor file konfigurasi awal. Seluruh kredensial default, nilai konfigurasi contoh, dan pengaturan yang digunakan dalam proyek ini ditujukan untuk keperluan praktikum, pengembangan, dan demonstrasi lokal PKM Connect. Konfigurasi tersebut tidak boleh digunakan langsung pada lingkungan produksi tanpa penggantian kredensial dan penguatan pengaturan keamanan. |
| **Decision Supported** | Keycloak dapat digunakan sebagai komponen IAM untuk mengelola pengguna dan role `mahasiswa` serta `dosen`. Validasi integrasi OIDC pada API, pengujian akses per role, dan penguatan akun admin diperlukan sebelum mengklaim keamanan aplikasi end-to-end atau kesiapan produksi. |

## Daftar Screenshot

### 1. Realm `capstone`

![Keycloak — realm capstone](01-keycloak-realm.png)

Admin Console dapat diakses dan menampilkan realm `capstone` sebagai realm aktif.

### 2. Daftar pengguna

![Keycloak — daftar pengguna](02-keycloak-users.png)

Daftar pengguna di realm `capstone` menunjukkan akun `mahasiswa01` dan `dosen01`.

### 3. Role mapping `mahasiswa01`

![Keycloak — role mapping mahasiswa01](03-mahasiswa-role.png)

Pengguna `mahasiswa01` berstatus Enabled dan memiliki role `mahasiswa` secara langsung (`Inherited: False`).

### 4. Role mapping `dosen01`

![Keycloak — role mapping dosen01](04-dosen-role.png)

Pengguna `dosen01` berstatus Enabled dan memiliki role `dosen` secara langsung (`Inherited: False`).

## Kesimpulan

Konfigurasi dasar IAM pada Keycloak untuk PKM Connect **terverifikasi pada realm, pengguna, dan role mapping**. Bukti ini tidak dengan sendirinya membuktikan bahwa aplikasi telah menerapkan autentikasi dan otorisasi Keycloak pada API; hal tersebut memerlukan pengujian tambahan.
