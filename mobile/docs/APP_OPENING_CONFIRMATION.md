# App Opening Confirmation

Status: MVP specification (revisi)  
Project: Muslim Launcher — Sadaqah Code  
Date: 2026-12-08

## 1. Tujuan

App Opening Confirmation adalah jeda sebelum aplikasi dibuka melalui Muslim Launcher. Fitur ini membantu pengguna **sadar** akan apa yang ia buka: mengingat niat, tanggung jawab, nilai waktu, dan hubungan dengan Allah sebelum mengambil keputusan.

Tujuannya bukan memaksa pengguna membatalkan tindakan, mengawasi penggunaan aplikasi, atau menilai keimanan seseorang. Pengguna tetap dapat memilih untuk melanjutkan.

## 2. Dasar desain

- Pengguna memiliki tingkat pengetahuan agama, kemampuan teknologi, kebiasaan, dan kebutuhan yang berbeda.
- Kategori merupakan pilihan pengguna, bukan penilaian halal/haram terhadap aplikasi atau seluruh kontennya.
- Aplikasi yang sama dapat ditempatkan dalam kategori berbeda oleh pengguna berbeda. Misalnya, TikTok dapat ditempatkan dalam Deen.
- **Launcher tidak mengetahui niat maupun aktivitas yang akan dilakukan di dalam aplikasi.** Aplikasi ini offline-first dan tidak membuat pemetaan isi aplikasi. Modal adalah lapisan awal yang menyerahkan pertanyaan itu kepada pengguna sendiri.
- Pengingat membawa identitas Islam yang jelas tanpa mengasumsikan aktivitas spesifik.
- Modal harus mudah dipahami tanpa memerlukan konfigurasi terlebih dahulu.
- Muscle memory (mengetuk tombol lanjut tanpa membaca) tidak dapat dihilangkan sepenuhnya. Fitur ini melawannya lewat variasi pesan dan jeda singkat, bukan lewat trik seperti memindah posisi tombol.

Kategori berfungsi sebagai konteks untuk mengingatkan kembali pilihan pengguna, bukan sebagai bukti bahwa pengguna telah melakukan sesuatu yang benar atau salah.

## 3. App Category dan Opening Policy

Pisahkan dua konsep:

- **App Category:** menentukan konteks dan pesan refleksi.
- **Opening Policy:** menentukan apakah konfirmasi diperlukan sebelum aplikasi dibuka.

Opening Policy hanya memiliki dua nilai dalam MVP:

- **Direct:** langsung membuka aplikasi tanpa modal.
- **Confirm:** menampilkan modal sebelum membuka aplikasi.

Tidak ada pilihan policy Contextual. Konteks modal ditentukan secara otomatis saat modal ditampilkan.

### Kategori awal

Semua aplikasi di launcher yang belum dikategorikan pengguna otomatis berada di **Dunya — Optional**. Tidak ada kategori Uncategorized pada MVP.

### Default dan batas konfigurasi MVP

| Category          | Default | Pilihan tersedia | Dapat diubah |
| ----------------- | ------- | ---------------- | ------------ |
| Deen              | Direct  | Direct / Confirm | Ya           |
| Dunya — Necessary | Direct  | Direct / Confirm | Ya           |
| Dunya — Optional  | Confirm | Confirm          | Tidak        |
| Fitnah Risk       | Confirm | Confirm          | Tidak        |

Untuk Optional dan Fitnah Risk, kontrol pengaturan policy dinonaktifkan, **bukan fitur konfirmasinya**. Modal selalu ditampilkan ketika aplikasi dalam kategori tersebut dibuka melalui launcher.

Deen dan Necessary menggunakan Direct sebagai default untuk mengurangi hambatan pada aktivitas yang diprioritaskan pengguna. Hal ini bukan klaim bahwa setiap aktivitas di dalam kedua kategori pasti bermanfaat.

Karena kategori adalah pilihan pengguna, pengguna dapat memindahkan aplikasi ke Deen atau Necessary. Kunci pada Optional dan Fitnah Risk adalah gesekan yang disengaja, bukan perlindungan mutlak.

### Bypass berdasarkan peran sistem

Aplikasi yang saat ini dipilih pengguna sebagai default sistem untuk peran berikut dibuka langsung tanpa modal, apa pun kategorinya:

- Telepon (dialer)
- SMS

Deteksi memakai peran sistem Android (RoleManager), bukan nama paket atau daftar aplikasi bawaan OEM. Jika pengguna mengganti aplikasi default, bypass mengikuti pilihan itu. Jika tidak ada aplikasi dengan peran tersebut, tidak ada bypass.

Bypass ini mengikuti pilihan pengguna di sistem, bukan klaim tentang aplikasi. **Browser default tidak termasuk bypass** dan diperlakukan seperti aplikasi lain. Aplikasi sistem lain (kalkulator bawaan OEM, kamera, dan sebagainya) tidak otomatis bypass.

## 4. Pesan dinamis berdasarkan kategori

Gunakan pesan berikut sebagai copy dasar berbahasa Inggris. Setiap kategori memiliki beberapa variasi, sebagian berbentuk pertanyaan agar pengguna berhenti sejenak saat membaca.

| Category          | Variasi pesan                                                                                                                                                      | Makna                                |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------ |
| Deen              | Seek what brings you closer to Allah.<br>Is this for something that brings you closer to Allah?<br>Remember why you are opening this.                             | Mengingat tujuan agama.              |
| Dunya — Necessary | Fulfill your responsibilities with sincerity.<br>What responsibility are you attending to?<br>Do what needs to be done with sincerity.                            | Mengingat amanah dan tanggung jawab. |
| Dunya — Optional  | Spend your time on what benefits you.<br>Is this how you want to spend this time?<br>What do you hope to gain from this?                                           | Mengingat nilai waktu.               |
| Fitnah Risk       | Be mindful of what may lead you away from Allah.<br>You placed this app in Fitnah Risk. Open it mindfully.<br>Take a moment. Where do you want this to lead?       | Mengingat kehati-hatian.             |

Aturan pemilihan:

- Pilih variasi secara acak dari kategori saat ini.
- Jangan menampilkan variasi yang sama dua kali berturut-turut untuk kategori yang sama.
- Pengguna tidak diminta menjawab pertanyaan; pertanyaan hanya bahan renungan.

Pesan ini adalah copy reflektif produk, bukan kutipan ayat atau hadis. Terjemahan harus menjaga makna, nada yang tenang, dan keterbacaan. Pesan mengikuti kategori yang dipilih pengguna, bukan identitas aplikasi, nama pengembang, atau dugaan terhadap kontennya. Tidak boleh ada teks yang menyiratkan launcher mengetahui apa yang dilakukan pengguna di dalam aplikasi.

## 5. Automatic contextual modal

Jika Opening Policy adalah Confirm, modal secara otomatis menyusun informasi berdasarkan konteks yang tersedia:

1. Identitas aplikasi: ikon dan nama.
2. Kategori aplikasi.
3. Pesan refleksi kategori.
4. Konteks waktu salat apabila jadwal valid tersedia dan berada dalam jendela waktu.
5. Frekuensi membuka aplikasi apabila fitur open count sudah tersedia.
6. Dua tindakan: Cancel dan Open app.

Konteks tidak mengubah keputusan Direct/Confirm pada MVP. Ketika policy Direct, aplikasi langsung dibuka, termasuk ketika mendekati waktu salat, dan tidak ada informasi salat yang ditampilkan.

### Jeda tombol Open app

Tombol **Open app** tidak dapat diketuk sampai jeda selesai. Tujuannya memberi ruang agar pengguna sadar, sekaligus mencegah ketukan tidak sengaja saat modal baru muncul.

| Category          | Jeda (konstanta awal) |
| ----------------- | --------------------- |
| Deen              | 500 ms                |
| Dunya — Necessary | 500 ms                |
| Dunya — Optional  | 1000 ms               |
| Fitnah Risk       | 1500 ms               |

- Jeda dihitung dari saat modal selesai tampil (setelah animasi), bukan dari ketukan ikon.
- Nilai disimpan sebagai konstanta di kode, bukan setelan pengguna, dan dapat disesuaikan setelah pengujian.
- Tidak ada angka hitung mundur. Tombol tampil redup lalu menjadi aktif, dengan animasi halus yang hormat pada setelan "Remove animations" Android.
- **Cancel, tombol Back, dan dismiss selalu langsung aktif.**
- Jeda hanya berlaku pada Open app dan bukan hukuman: tidak ada batas frekuensi atau pembatasan lain.
- Untuk pembaca layar (TalkBack), tombol Open app tetap ada sebagai tombol nonaktif dengan deskripsi, lalu diumumkan ketika aktif.
- Posisi tombol tetap sama di semua kategori dan semua tampilan modal.

### Konteks waktu salat

Informasi waktu salat hanya tampil di modal Confirm dan hanya dalam jendela **15 menit sebelum sampai 15 menit sesudah** masuknya waktu salat. Di luar jendela itu, informasi disembunyikan.

| Kondisi                                          | Contoh tampilan          |
| ------------------------------------------------ | ------------------------ |
| Sebelum masuk waktu, dalam jendela 15 menit      | Asr begins in 12 minutes |
| Tepat setelah masuk waktu                        | Asr has just begun       |
| Setelah masuk waktu, dalam jendela 15 menit      | Asr began 8 minutes ago  |
| Di luar jendela, atau jadwal tidak tersedia/valid | Sembunyikan              |

Prinsip tampilan:

- Faktual, netral, dan tidak memerintah. Tidak ada kalimat seperti "It is now time for Asr".
- Satu baris teks biasa, tanpa warna peringatan, ikon, atau animasi urgensi.
- Gunakan nama waktu netral: Fajr, Dhuhr, Asr, Maghrib, Isha. Terbit matahari bukan waktu salat dan tidak ditampilkan.
- Tidak menampilkan batas akhir waktu salat karena berbeda antar mazhab dan metode perhitungan.
- Tidak ada label khusus untuk hari tertentu (misalnya Jumat) pada MVP.
- Jendela dihitung per waktu salat dari jadwal yang valid, termasuk Isya dan Subuh yang melewati tengah malam.
- Hanya ditampilkan jika lokasi dan metode perhitungan sudah diatur dan jadwalnya valid. Informasi yang tidak pasti lebih buruk daripada tidak ada informasi.
- Lebar jendela adalah konstanta di kode (`PRAYER_CONTEXT_WINDOW`), sama untuk semua waktu salat.
- Jangan mengasumsikan atau menanyakan apakah pengguna sudah salat.

Pesan kategori tetap dipertahankan. Informasi waktu salat menambahkan konteks faktual, bukan menggantikan kategori atau memberlakukan pembatasan baru.

### App opening count (future-ready)

Open count belum tersedia pada saat spesifikasi ini dibuat. Modal MVP tidak bergantung pada fitur tersebut.

Jika diimplementasikan:

- Hitung pembukaan melalui Muslim Launcher, bukan keseluruhan penggunaan Android.
- Simpan agregat lokal per aplikasi untuk hari, minggu, dan bulan; tidak perlu riwayat durasi.
- Tambahkan count setelah permintaan launch berhasil dikirim, bukan ketika modal muncul atau dibatalkan.
- Tampilkan angka sebagai informasi netral, misalnya “Opened 8 times today”.
- Tentukan batas hari (tengah malam atau lainnya) secara eksplisit sebelum implementasi.
- Jelaskan cakupan count dalam informasi tambahan jika diperlukan.
- Jangan tampilkan count palsu atau angka nol untuk data yang belum tersedia.
- Tidak ada skor, peringkat, batas frekuensi, maupun warna peringatan yang semata-mata ditentukan oleh count.

## 6. UI/UX

Gunakan satu struktur dialog yang konsisten untuk seluruh kategori. Contoh ilustratif:

> TikTok  
> Dunya — Optional
>
> **Is this how you want to spend this time?**
>
> Asr begins in 12 minutes  
> Opened 8 times today
>
> Cancel | Open app

Contoh di atas tidak menyatakan bahwa TikTok secara objektif termasuk kategori tertentu; kategori tersebut hanya contoh pilihan pengguna.

- Nama aplikasi dan pesan refleksi memiliki hierarki visual yang jelas.
- Informasi salat dan open count menjadi informasi pendukung.
- Gunakan bahasa sederhana, kontras yang cukup, dan ukuran target sentuh yang nyaman.
- Bobot visual Cancel dan Open app tidak berubah antarkategori. Tidak ada tombol yang disembunyikan atau dibuat samar secara permanen.
- Tidak perlu countdown berangka, input niat, atau kewajiban menjawab pertanyaan.
- Cancel, tombol Back, dan dismiss modal kembali ke launcher tanpa membuka aplikasi.
- Open app (setelah jeda) melanjutkan pembukaan aplikasi tanpa langkah konfirmasi tambahan.
- Cegah peluncuran ganda akibat ketukan berulang.
- Akses darurat tidak boleh bergantung pada dialog ini.

## 7. App Opening Settings

Pengaturan menampilkan seluruh kategori beserta policy-nya.

| Category          | Control                    |
| ----------------- | -------------------------- |
| Deen              | Direct / Confirm — enabled |
| Dunya — Necessary | Direct / Confirm — enabled |
| Dunya — Optional  | Confirm — disabled         |
| Fitnah Risk       | Confirm — disabled         |

Tampilkan keterangan singkat bahwa Optional dan Fitnah Risk selalu memerlukan konfirmasi dalam MVP. Jangan menggunakan kontrol terkunci tanpa penjelasan. Beri juga penjelasan satu kalimat untuk istilah Dunya dan Fitnah Risk agar mudah dipahami pengguna baru.

Tampilkan keterangan bahwa aplikasi default Telepon dan SMS dibuka langsung.

Tidak ada setelan untuk durasi jeda atau jendela waktu salat pada MVP. Nilainya konstanta di kode.

Reset to default mengembalikan Deen dan Necessary ke Direct. Optional dan Fitnah Risk tetap Confirm. Simpan pilihan secara lokal.

### Bulk categorization

Karena semua aplikasi dimulai di Optional, pengguna perlu cara cepat untuk mengatur kategori.

- Satu layar daftar aplikasi dengan pilihan ganda, lalu tindakan "Pindahkan ke…" untuk memilih kategori tujuan.
- Dapat dilewati dan dibuka kembali kapan saja dari pengaturan.
- Mengubah kategori tidak mengubah apa pun selain kategori aplikasi tersebut.

## 8. Alur pembukaan aplikasi

```mermaid
flowchart TD
    A[User selects app in launcher] --> B{Default Dialer or SMS role?}
    B -->|Yes| D[Launch app]
    B -->|No| C[Resolve current category]
    C --> P{Opening policy}
    P -->|Direct| D
    P -->|Confirm| E[Build contextual modal]
    E --> F{User decision}
    F -->|Open app after pause| D
    F -->|Cancel or dismiss| G[Return to launcher]
    D --> H{Launch succeeded?}
    H -->|Yes| I[Done]
    H -->|No| J[Show simple error, return to launcher]
```

Policy wajib diterapkan pada level logika pembukaan aplikasi, bukan hanya pada tampilan settings. Nilai yang tersimpan, termasuk dari backup atau data rusak, tidak boleh menonaktifkan Confirm untuk kategori yang dikunci pada MVP.

### Cakupan alur

MVP hanya mencakup pembukaan aplikasi dari dalam launcher (daftar aplikasi dan pintasan di launcher). Tidak tercakup: notifikasi, widget pihak ketiga, recents, dan intent dari aplikasi lain, karena berada di area sistem Android. Dokumen dan UI tidak boleh mengklaim bahwa semua pembukaan aplikasi dikonfirmasi.

## 9. Scope dan non-goals

### MVP

- [x] Spesifikasi kategori dan default Opening Policy.
- [ ] Pengaturan Direct/Confirm untuk Deen dan Necessary.
- [ ] Always Confirm untuk Optional dan Fitnah Risk.
- [ ] Modal dengan variasi pesan berdasarkan kategori.
- [ ] Jeda tombol Open app per kategori.
- [ ] Konteks jadwal salat otomatis dalam jendela ±15 menit bila tersedia.
- [ ] Bypass untuk aplikasi default Telepon dan SMS.
- [ ] Layar bulk categorization.
- [ ] Alur Cancel / Open dan penyimpanan setting lokal.

### Di luar scope MVP

- Screen time tracking.
- Monitoring aktivitas atau konten aplikasi.
- Device-wide app blocking.
- Accessibility Service atau Usage Access untuk fitur ini.
- Countdown berangka, opening limits, dan penguncian tombol Cancel.
- Grace window (membuka ulang aplikasi yang sama tanpa modal dalam jangka tertentu).
- Setelan pengguna untuk durasi jeda.
- Policy Contextual yang dapat dipilih pengguna.
- Override per aplikasi atau sakelar global untuk melewati Always Confirm.
- Bypass otomatis untuk browser atau aplikasi sistem lain.
- Konfirmasi untuk pembukaan dari notifikasi, widget, recents, atau intent aplikasi lain.
- Open count (fitur lanjutan, bukan prasyarat modal).
- Batas akhir waktu salat dan label khusus hari.
- Penilaian niat, iman, kesalehan, atau status ibadah pengguna.

## 10. Acceptance criteria

- Instalasi baru menempatkan semua aplikasi di Dunya — Optional dengan Confirm, dan Deen serta Necessary menggunakan default Direct.
- Deen dan Necessary dapat diubah secara independen menjadi Confirm dan kembali ke Direct.
- Optional dan Fitnah Risk selalu Confirm dan tidak dapat diubah melalui pengaturan MVP.
- Aplikasi dengan peran default Dialer atau SMS dibuka langsung; browser default tidak.
- Pesan modal mengikuti kategori saat ini, termasuk jika pengguna memindahkan aplikasi ke kategori lain.
- Pesan dipilih dari variasi kategori dan tidak sama dua kali berturut-turut untuk kategori yang sama.
- Tombol Open app tidak dapat dipicu sebelum jeda selesai; Cancel, Back, dan dismiss selalu langsung aktif.
- Jeda tidak menampilkan angka hitung mundur dan tidak muncul sebagai tombol yang hilang bagi pembaca layar.
- Informasi waktu salat tampil hanya dalam jendela 15 menit sebelum sampai sesudah masuk waktu, hanya pada modal Confirm, dan tersembunyi jika jadwal tidak valid.
- Tidak adanya jadwal salat atau open count tidak menghalangi fungsi modal.
- Cancel atau dismiss tidak membuka aplikasi maupun menambah open count.
- Open app meneruskan tindakan yang dipilih pengguna.
- Data tersimpan yang mencoba menetapkan Direct pada kategori terkunci diabaikan.
- Tidak ada klaim atas niat, isi aktivitas, atau apakah pengguna telah salat.

## 11. Prinsip akhir

Muslim Launcher mengingatkan manusia atas pilihan yang dibuatnya sendiri. Kategori memberikan arah, modal memberikan ruang untuk sadar, dan keputusan tetap berada pada pengguna. Jeda singkat adalah ruang, bukan hukuman.

**Guide, don't govern.**

## 12. Keputusan dan hal yang perlu diuji

Keputusan sesi desain:

- Default semua aplikasi: Dunya — Optional; Uncategorized dihapus dari MVP.
- Posisi tombol tetap; yang berubah adalah isi pesan dan jeda tombol Open app.
- Grace window ditunda, bukan MVP.
- Setelan durasi jeda tidak ada; konstanta di kode.
- Bypass hanya untuk default Telepon dan SMS; browser tidak.
- Cakupan hanya dari launcher.

Perlu diuji setelah implementasi:

- Apakah angka jeda (500 / 1000 / 1500 ms) terasa tepat, atau terlalu pendek/panjang.
- Apakah variasi pesan cukup mengurangi kebiasaan mengetuk tanpa membaca.
- Apakah pengguna memindahkan aplikasi ke Deen atau Necessary hanya untuk menghindari modal.

Dokumen terkait: CORE_VALUES.md, HUMAN_UNDERSTANDING.md, NON_GOALS.md, PHILOSOPHY.md, ISLAMIC_FOUNDATION.md.