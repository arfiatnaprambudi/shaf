<img src="brand/header.png" alt="Shaf, layar jadwal sholat untuk TV masjid">

Ubah TV masjid jadi layar jadwal sholat yang indah. Diatur dari HP pengurus, tanpa langganan, tanpa akun, tanpa internet.

<img src="docs/preview/tv-jam.jpg" alt="Layar utama Shaf: jam besar di atas foto masjid malam hari, jadwal lima waktu, acara berikutnya, dan teks berjalan">

| Menjelang azan | Papan pengumuman |
|---|---|
| <img src="docs/preview/tv-pre.jpg" alt="Hitung mundur menuju azan Subuh"> | <img src="docs/preview/tv-board.jpg" alt="Papan pengumuman berisi kajian dan kegiatan"> |
| **Menunggu iqamah** | **Atur dari HP** |
| <img src="docs/preview/tv-iqamah.jpg" alt="Hitung mundur iqamah"> | <img src="docs/preview/tv-qr.jpg" alt="QR untuk menyambungkan HP"> |

<img src="docs/preview/hp.png" alt="Pengaturan di HP: jadwal iqamah, daftar acara, dan tampilan">

## Yang dibutuhkan

- TV dengan **Android TV** atau **TV box Android** (misalnya Mi Box, Google TV Streamer, atau TV box Android lain)
- **Wi-Fi masjid**. Internet tidak wajib
- **HP pengurus** yang tersambung ke Wi-Fi yang sama
- **Flashdisk** untuk memindahkan aplikasi

## Pasang dalam 3 langkah

### 1. Unduh aplikasinya

**[⬇ Unduh Shaf.apk](https://github.com/arfiatnaprambudi/shaf/releases/latest/download/Shaf.apk)**

Simpan file itu ke flashdisk.

### 2. Pasang di TV

1. Colokkan flashdisk ke TV atau TV box
2. Buka aplikasi pengelola file di TV. Kalau belum ada, pasang **File Commander** atau **X-plore** dari Play Store
3. Pilih **Shaf.apk**, lalu **Pasang**
4. Kalau TV bertanya soal "sumber tidak dikenal", pilih **Izinkan**, lalu ulangi langkah 3
5. Buka **Shaf** dari daftar aplikasi TV

Layar jadwal langsung tampil.

### 3. Atur dari HP

1. **Tahan tombol OK** di remote selama 3 detik. QR muncul di TV
2. Buka kamera HP, arahkan ke QR, lalu ketuk tautan yang muncul
3. Isi nama masjid, pilih kota, lalu buat **PIN pengurus** 4 angka

Selesai. Setiap perubahan dari HP muncul di TV dalam beberapa detik. Lain kali, cukup tahan OK, pindai, dan masukkan PIN.

## Yang bisa diatur dari HP

- **Jadwal**: jeda azan ke iqamah, kriteria Kemenag atau Muhammadiyah, koreksi menit per waktu sholat
- **Acara**: kajian dan kegiatan, lengkap dengan foto poster
- **Renungan**: ayat dan hadits yang berjalan di bawah layar
- **Tampilan**: suasana siang atau malam, cuaca, mode hemat untuk TV box lama, dan tombol uji untuk melihat tampilan azan atau iqamah di TV

## Tombol remote

| Tombol | Fungsi |
|---|---|
| Tahan **OK** 3 detik | Munculkan QR untuk mengatur dari HP |
| Tekan **OK** saat sholat | Lihat jadwal sebentar |
| **Kembali** | Tutup QR |

## Kalau ada kendala

**QR sudah dipindai, tapi halaman di HP tidak terbuka**
Pastikan HP tersambung ke Wi-Fi masjid yang sama dengan TV, bukan memakai data seluler. Kalau tetap tidak bisa, Wi-Fi tersebut mungkin memblokir sambungan antarperangkat (sering terjadi pada Wi-Fi tamu). Minta bantuan yang mengurus router untuk mematikan *client isolation*.

**Lupa PIN**
Buka Pengaturan TV, pilih Aplikasi, Shaf, lalu Hapus data. Setelah itu atur ulang dari langkah 3. Daftar acara dan pengaturan ikut terhapus.

**Shaf tidak terbuka sendiri setelah listrik padam**
Sebagian TV box membatasi aplikasi yang terbuka otomatis. Pasang aplikasi **Launch on Boot** dari Play Store dan pilih Shaf.

**Jadwal selisih satu atau dua menit dengan jadwal resmi**
Buka menu Jadwal di HP, pilih Lanjutan, lalu geser koreksi menit pada waktu yang selisih.

## Sebelum dipakai

- Minta ustaz atau pengurus memeriksa teks ayat dan hadits bawaan di menu Renungan
- Cocokkan jadwal sekali dengan jadwal resmi kota setempat

## Gratis dan terbuka

Shaf gratis untuk semua masjid. Data hanya tersimpan di TV masjid dan tidak dikirim ke mana pun.

Ingin mengubah kodenya? Baca [catatan pengembang](docs/PENGEMBANG.md).

<sub>Memakai font Inter (SIL OFL 1.1), qrcode-generator (MIT), NanoHTTPD (BSD 3-Clause), dan data cuaca Open-Meteo (CC BY 4.0).</sub>
