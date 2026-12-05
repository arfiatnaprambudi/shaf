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

## Membuat APK

1. Pasang [Android Studio](https://developer.android.com/studio) (Mac atau Windows)
2. **File › Open**, pilih folder `android/`. Biarkan Android Studio mengunduh Gradle dan SDK, lalu terima tawaran membuat Gradle wrapper bila muncul
3. **Build › Build App Bundle(s) / APK(s) › Build APK(s)**
4. Hasilnya ada di `android/app/build/outputs/apk/debug/app-debug.apk`

Folder `web/` otomatis disalin ke dalam APK saat build, jadi cukup ubah file di `web/` lalu build ulang.

Untuk dibagikan ke masjid lain, buat versi rilis yang ditandatangani: **Build › Generate Signed App Bundle / APK**.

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
