# Cuanku (draf kode)

Proyek Android Studio: Kotlin + Jetpack Compose, minSdk 24. Draf ini ditulis dengan bantuan AI dan BELUM DIUJI.

## Cara menjalankan
1. Buka folder `Cuanku` di Android Studio (Hedgehog atau lebih baru) lalu tunggu Gradle sync.
2. Jika diminta memperbarui versi plugin atau pustaka, ikuti saran Android Studio.
3. Jalankan di emulator atau perangkat (Run > Run 'app').

## Peta kode ke laporan
| Kode | Layar | Berkas |
|------|-------|--------|
| L-01 | Beranda | BerandaScreen.kt |
| L-02 | Atur Saldo | AturSaldoScreen.kt |
| L-03 | Tambah Pengeluaran | TambahPengeluaranScreen.kt |
| L-04 | Grafik Bulanan | GrafikScreen.kt |
| L-05 | Pengaturan | PengaturanScreen.kt |

Logika jatah harian ada di `Models.kt` (CuankuState) dan state diatur `CuankuViewModel.kt`.
Data masih di memori (data contoh), belum memakai Room.

## Memasang di HP tanpa Android Studio (opsional)
1. Unggah isi folder ini ke repositori GitHub milik kelompok.
2. Buka tab Actions > "Build APK" > Run workflow. Setelah selesai, unduh artefak `Cuanku-debug-apk`.
3. Pindahkan `app-debug.apk` ke HP, izinkan "pasang aplikasi dari sumber tidak dikenal", lalu pasang.
Jika build gagal, salin pesan error dari log dan kirim ke asisten untuk diperbaiki.
