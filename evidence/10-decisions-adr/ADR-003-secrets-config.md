# ADR-003 — Pemisahan konfigurasi dan secrets

- **Tanggal:** 2026-11-22
- **Status:** Pola konfigurasi dipilih; audit keamanan secrets dan kesiapan produksi belum diverifikasi

## Konteks
PKM Connect membutuhkan nilai runtime seperti akun database dan administrator layanan. Menyimpan kredensial nyata di Git berisiko membocorkan akses.

## Keputusan
Menggunakan `infrastructure/.env.example` sebagai template konfigurasi lokal dan `infrastructure/.env` untuk nilai runtime yang tidak di-commit; template Kubernetes hanya menyertakan `secret.example.yaml` dan menggunakan Secret/ConfigMap sebagai referensi. Hindari pengunggahan file `.env`, token, dan password ke repository.

## Alasan
Memisahkan source dan konfigurasi memudahkan reproduksi lingkungan serta mengurangi risiko kredensial runtime terunggah bersama kode.

## Alternatif
1. Menaruh semua nilai langsung pada manifest/source: praktis tetapi berbahaya untuk kredensial.
2. Menggunakan vault/secret manager khusus: lebih tepat bagi produksi, tetapi menambah kebutuhan infrastruktur dan operasional.

## Konsekuensi dan risiko
- (+) Contoh konfigurasi dapat dibagikan tanpa mengikutkan nilai lokal.
- (+) Manifest bisa merujuk ConfigMap dan Secret.
- (-) `.env` lokal bukan secret manager dengan enkripsi/rotasi otomatis.
- (!) `.env.example` dan konfigurasi kelas berisi nilai default/demo; **jangan** digunakan sebagai kredensial produksi.
- (!) Keberadaan Secret Kubernetes saja belum membuktikan isolasi akses atau rotasi kunci.

## Bukti dan verifikasi lanjutan
- Source: `.gitignore`, `infrastructure/.env.example`, `infrastructure/docker-compose.yml`, `templates/gitops-repo/base/secret.example.yaml`, `SECURITY_NOTES.md`.
- **Tindak lanjut:** periksa `git status`/`git ls-files` untuk memastikan `.env` tidak dilacak, lakukan secret scanning, audit RBAC dan siapkan prosedur rotasi jika akan dipakai pada lingkungan bersama.
