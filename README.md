# Shaf

Layar jadwal sholat untuk TV masjid. Diatur dari HP pengurus lewat Wi-Fi masjid, tanpa server, tanpa akun, tanpa internet.

- Jam besar di atas pemandangan masjid yang berganti sesuai waktu (pagi, senja, malam)
- Hitung mundur azan dan iqamah, layar khusus saat sholat dan khutbah Jumat
- Papan pengumuman kajian dan kegiatan, lengkap dengan poster
- Teks berjalan berisi ayat dan hadits pilihan pengurus
- Waktu sholat dihitung di perangkat (kriteria Kemenag RI atau Muhammadiyah), bisa dikoreksi per menit

## Cara kerjanya

```
TV box Android ──► aplikasi Shaf ──► server mini di port 8080
                                       ├─ /        layar TV
                                       └─ /atur/   editor di HP
HP pengurus (Wi-Fi yang sama) ──► pindai QR ──► http://IP-TV:8080/atur/
```

1. Tahan tombol **OK** di remote selama 3 detik. QR muncul di TV selama 60 detik
2. Pindai dengan kamera HP. Pertama kali: isi nama masjid, pilih kota, buat PIN
3. Setiap perubahan tersimpan otomatis dan tampil di TV dalam 3 detik

Tombol remote lain: **OK** sebentar saat layar sholat untuk mengintip jadwal, **Back** untuk menutup QR.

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

## Hal yang perlu dicek di lokasi

- **Wi-Fi memblokir antarperangkat.** Sebagian router (terutama Wi-Fi tamu) memakai *client isolation*, sehingga HP tidak bisa membuka alamat TV. Gejalanya: QR terpindai tapi halaman tidak terbuka. Matikan isolasi di pengaturan router, atau sambungkan HP ke jaringan utama
- **IP TV berubah.** Kalau router memberi IP baru, cukup panggil QR lagi. Agar tetap, atur *DHCP reservation* untuk TV box di router
- **Menyala sendiri setelah listrik padam.** Shaf mencoba terbuka otomatis setelah boot. Di Android 10 ke atas sebagian TV box membatasi ini. Jika tidak terbuka sendiri, jadikan Shaf aplikasi peluncur bawaan atau pakai aplikasi peluncur otomatis seperti "Launch on Boot"
- **Cuaca** memakai Open-Meteo dan butuh internet. Tanpa internet, layar tetap berjalan tanpa ikon cuaca. Bisa dimatikan dari menu Tampilan

## Catatan konten

- Teks ayat dan hadits bawaan perlu diperiksa ustaz atau pengurus sebelum dipakai. Gunakan terjemahan resmi Kemenag untuk ayat, dan sertakan perawi untuk hadits
- Gambar pemandangan masih hasil generatif berukuran 1024 px dan mirip masjid yang sudah ada. Untuk rilis publik sebaiknya diganti dengan gambar masjid rancangan sendiri, idealnya bernuansa Nusantara, beresolusi 1920 px atau lebih
- Waktu sholat sebaiknya dicocokkan sekali dengan jadwal resmi kota setempat, lalu disesuaikan dengan koreksi menit

## Lisensi pihak ketiga

- Inter oleh Rasmus Andersson, SIL Open Font License 1.1 (`web/assets/fonts/LICENSE-Inter.txt`)
- qrcode-generator oleh Kazuhiko Arase, MIT
- NanoHTTPD, BSD 3-Clause
- Data cuaca dari Open-Meteo, CC BY 4.0
