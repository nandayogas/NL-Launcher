# NL Launcher: panduan rilis

## 1. Buat keystore (sekali saja)

Di Termux:

```bash
pkg install openjdk-17 -y
cd ~
keytool -genkeypair -v \
  -keystore nl-release.jks \
  -alias nl-launcher \
  -keyalg RSA -keysize 2048 -validity 10000
```

Keytool akan menanyakan password keystore, password key, dan data sertifikat.
Catat ketiganya.

**Penting:** simpan `nl-release.jks` dan passwordnya di tempat aman (misalnya Google Drive pribadi atau password manager).
Jika keystore hilang, APK berikutnya tidak bisa menggantikan versi yang sudah terpasang.

## 2. Simpan ke GitHub Secrets

Ubah keystore menjadi teks:

```bash
base64 -w 0 ~/nl-release.jks > ~/nl-release.b64
cat ~/nl-release.b64
```

Di repo GitHub: **Settings → Secrets and variables → Actions → New repository secret**, buat empat secret:

| Nama secret | Isi |
|---|---|
| `KEYSTORE_BASE64` | isi file `nl-release.b64` |
| `KEYSTORE_PASSWORD` | password keystore |
| `KEY_ALIAS` | `nl-launcher` |
| `KEY_PASSWORD` | password key |

Setelah disimpan, hapus file `nl-release.b64` dari HP:

```bash
rm ~/nl-release.b64
```

## 3. Buat rilis

Naikkan `versionCode` dan `versionName` di `app/build.gradle.kts` jika ada perubahan, lalu:

```bash
git add .
git commit -m "Rilis v1.0.0"
git tag v1.0.0
git push
git push origin v1.0.0
```

Workflow **Build Release APK** akan berjalan otomatis. APK yang sudah ditandatangani ada di tab **Actions → artifact NL-Launcher-release**.

Untuk build manual tanpa tag, buka tab **Actions**, pilih **Build Release APK**, lalu **Run workflow**.

## 4. Checklist uji manual

Jalankan di HP Android 10 ke atas. Centang setiap poin setelah diuji.

**Instalasi dan Default Home**
- [ ] APK terpasang tanpa error
- [ ] Onboarding muncul saat pertama kali dibuka
- [ ] Tombol "Atur sebagai Home" memunculkan pilihan launcher
- [ ] Tombol Home membuka NL Launcher setelah dipilih
- [ ] Setelah menekan Home, tombol Back tidak menutup launcher

**Home dan ikon**
- [ ] Jam, tanggal, dan persentase baterai tampil dan berubah sesuai waktu
- [ ] Ikon aplikasi menampilkan ikon asli, bukan placeholder abu-abu
- [ ] Geser pager ke kiri dan kanan tanpa tersendat
- [ ] Indikator halaman sesuai jumlah halaman
- [ ] Ketuk ikon membuka aplikasinya
- [ ] Aplikasi yang baru dibuka muncul di "Aplikasi terbaru" pada drawer

**App Drawer**
- [ ] Swipe ke atas membuka drawer mengikuti jari
- [ ] Swipe ke bawah membuka drawer dengan kolom pencarian aktif
- [ ] Pencarian memfilter secara realtime
- [ ] Filter kategori dan urutan A-Z atau Terbaru berfungsi
- [ ] Tekan lama ikon lalu "Sembunyikan" menghapusnya dari Home dan drawer
- [ ] Filter Tersembunyi menampilkan aplikasi tersebut, dan bisa dikembalikan
- [ ] Tombol Back menutup drawer, bukan keluar dari Home

**Widget**
- [ ] Menu tekan lama → Tambah widget menampilkan daftar
- [ ] Jam, Baterai, dan Kalender bawaan tampil dengan data benar
- [ ] Widget aplikasi (misalnya cuaca) bisa ditambahkan dan menampilkan data
- [ ] Mode Atur widget: seret memindah, seret pegangan biru mengubah ukuran, ✕ menghapus
- [ ] Widget tetap ada setelah aplikasi ditutup dan dibuka lagi

**Personalisasi dan NL Control**
- [ ] Wallpaper dari galeri tampil dan tetap ada setelah restart
- [ ] Ukuran ikon, bentuk, label, kolom, dan dock berubah langsung di pratinjau
- [ ] Blur saat drawer terbuka (Android 12 ke atas terlihat jelas)
- [ ] Pengaturan di NL Control sama dengan yang di Studio

**Kontrol cepat**
- [ ] Senter menyala dan mati dari sheet
- [ ] Jalan pintas Wi-Fi, Bluetooth, dan lainnya membuka pengaturan yang benar

**Stabilitas**
- [ ] Setelah 10 menit pemakaian, tidak ada crash atau gejala memori bocor
- [ ] Rotasi layar tidak menutup launcher atau merusak layout
- [ ] Mematikan dan menyalakan ulang HP tetap menjalankan launcher dengan konfigurasi yang sama

## 5. Yang sudah dioptimalkan

- R8 dan shrink resources aktif untuk build rilis.
- Ikon dimuat sekali lalu disimpan di `LruCache`, sehingga scroll tidak memuat ulang.
- Wallpaper di-decode dengan downsample agar tidak memakan memori berlebihan.
- Perubahan posisi saat geser dan blur memakai lambda, sehingga tidak memicu recompose di setiap frame.
- Jam hanya diperbarui tepat di pergantian menit, bukan setiap detik.
- Status baterai dan widget aplikasi hanya aktif saat Home terlihat (lifecycle).

## 6. Diketahui belum selesai

- Icon pack, mode terang, dan accent color belum dibuat.
- Widget cuaca bawaan belum dibuat. Cuaca tersedia lewat widget aplikasi cuaca.
- Blur sungguhan hanya di Android 12 ke atas.
- Belum ada baseline profile. Ini bisa ditambahkan untuk mempercepat startup.
