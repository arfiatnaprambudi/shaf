# Catatan pengembang

Bagian ini untuk yang ingin mengubah kode Shaf. Pengurus masjid cukup membaca [README](../README.md).

## Struktur

```
web/            layar TV (index.html) dan editor HP (atur/)
web/assets/     gambar pemandangan, font Inter, pembuat QR
dev/server.js   server tiruan untuk dicoba di laptop (Node, tanpa dependensi)
android/        proyek Android TV (Kotlin, WebView + NanoHTTPD)
```

Data hanya ada di penyimpanan TV box. PIN disimpan sebagai hash.

## Mencoba di laptop

Butuh Node 18 atau lebih baru.

```
node dev/server.js
```

- Layar TV: http://localhost:8080
- Tahan Enter 3 detik untuk memunculkan QR, lalu pindai dari HP yang satu Wi-Fi dengan laptop
- `?panel=1` memunculkan panel uji, misalnya http://localhost:8080/?panel=1
- Data tersimpan di `dev/data/`. Atur `SHAF_DATA` untuk memakai folder lain, misalnya `SHAF_DATA=/tmp/shaf node dev/server.js`

## Membuat APK

1. Pasang [Android Studio](https://developer.android.com/studio) (Mac atau Windows)
2. **File › Open**, pilih folder `android/`. Biarkan Android Studio mengunduh Gradle dan SDK, lalu terima tawaran membuat Gradle wrapper bila muncul
3. **Build › Build App Bundle(s) / APK(s) › Build APK(s)**
4. Hasilnya ada di `android/app/build/outputs/apk/debug/app-debug.apk`

Folder `web/` otomatis disalin ke dalam APK saat build, jadi cukup ubah file di `web/` lalu build ulang.

Untuk dibagikan ke masjid lain, buat versi rilis yang ditandatangani: **Build › Generate Signed App Bundle / APK**.

## Kunci tanda tangan

APK dari GitHub Actions ditandatangani kunci tetap `android/shaf.keystore`, supaya versi baru bisa dipasang di atas versi lama tanpa menghapus data di TV.

- File kunci ada di repo, tapi terkunci sandi. Sandinya hanya ada di rahasia GitHub `SHAF_KEY_PASSWORD` (Settings › Secrets and variables › Actions)
- Kunci dibuat otomatis oleh build pertama di `main` setelah rahasia itu diisi
- Jangan hapus file kunci dan jangan ganti sandinya. APK dengan kunci lain akan ditolak TV yang sudah memasang Shaf
- Build di laptop tanpa sandi memakai kunci debug biasa, jadi APK-nya tidak bisa dipasang di atas APK dari Releases

Nomor versi diisi otomatis: `versionCode` dari nomor build, `versionName` dari nama tag (misalnya `v0.5` menjadi `0.5`).

## Memasang di TV

Cara paling mudah:

1. Salin APK ke flashdisk, colokkan ke TV box
2. Buka dengan aplikasi file manager (misalnya X-plore), izinkan "pasang dari sumber tidak dikenal"
3. Shaf muncul di baris aplikasi TV

Alternatif tanpa flashdisk: aplikasi **Send Files to TV** di HP dan TV, atau `adb install app-debug.apk` lewat Wi-Fi bila mode pengembang sudah aktif.

## Build otomatis

Setiap push ke `main` membuat APK di tab Actions. Tag berawalan `v` (misalnya `v0.2`) membuat rilis baru dengan `Shaf.apk` di halaman Releases.

## Logo

`brand/mark.svg` adalah sumber logo: lengkung mihrab, dua baris shaf, dan titik amber sebagai lampu atau penanda waktu. Ikon Android, banner TV, dan favicon dibuat dari file ini.

## Jam dan lokasi

- `web/assets/js/kota.js` berisi 514 kabupaten/kota: nama, provinsi, koordinat ibu kota, zona waktu, dan kode Kemendagri. Sumber: [cahyadsn/wilayah](https://github.com/cahyadsn/wilayah) (MIT)
- `POST /api/clock {now}` (dan `now` di `/api/auth`) mengirim jam HP. Server menyimpannya relatif ke waktu sejak perangkat menyala (`SystemClock.elapsedRealtime` di Android), sehingga tetap benar walau jam sistem salah. Nilai ini gugur saat TV box menyala ulang
- `GET /api/state` mengembalikan `clockFix`: selisih jam HP terhadap jam TV dalam milidetik, atau `null` bila belum pernah disamakan
- Layar menyembunyikan jadwal dan menampilkan peringatan bila jam TV lebih awal dari 1 Desember 2026 dan belum pernah disamakan dengan HP
