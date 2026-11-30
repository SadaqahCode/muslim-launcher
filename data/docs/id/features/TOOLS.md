# Tools

Muslim Launcher menyediakan tools untuk kebutuhan praktis, ibadah, dan akses referensi Islam. Halaman ini mencatat fitur yang tersedia, fitur yang belum selesai, serta ide dan pertimbangan pengembangan yang terbuka untuk komunitas.

Daftar ini bukan jadwal rilis. Sebuah ide dapat diusulkan, didiskusikan, digabungkan dengan fitur lain, ditunda, atau ditolak berdasarkan manfaat, ruang lingkup, keandalan sumber, privasi, dan kemampuan pemeliharaan project.

## Status

| Status        | Keterangan                                                                      |
| ------------- | ------------------------------------------------------------------------------- |
| ✅ Done       | Sudah diimplementasikan.                                                        |
| 🚧 Incomplete | Sudah masuk registry, tetapi implementasi belum selesai atau masih placeholder. |
| 📋 Planned    | Kandidat pengembangan yang telah diidentifikasi, belum tentu sedang dikerjakan. |
| 💡 Idea       | Usulan yang belum masuk pengembangan.                                           |
| 🔍 Review     | Masih perlu dipertimbangkan sebelum keputusan implementasi.                     |
| 🔗 Integrate  | Diarahkan untuk menjadi bagian dari fitur lain, bukan tool tersendiri.          |
| ⏸️ Deferred   | Tidak menjadi prioritas saat ini; dapat dipertimbangkan kembali.                |

## Tools dalam registry

| Tool               | Group     | Status        | Data            | Keterangan / arah pengembangan                                                                                    |
| ------------------ | --------- | ------------- | --------------- | ----------------------------------------------------------------------------------------------------------------- |
| Qibla              | Worship   | ✅ Done       | Local           | Menentukan arah kiblat. Perhatikan akurasi sensor dan izin lokasi.                                                |
| Tasbih             | Worship   | ✅ Done       | Local           | Alat bantu menghitung bacaan, tanpa penilaian kualitas ibadah.                                                    |
| Islamic Countdown  | Seasonal  | ✅ Done       | API             | Informasi dan hitung mundur peristiwa Islam; perhatikan sumber serta kemungkinan perbedaan tanggal Hijriah.       |
| Dua Collection     | Worship   | ✅ Done       | API             | Kumpulan doa berdasarkan kebutuhan dan situasi.                                                                   |
| Salawat            | Worship   | ✅ Done       | API             | Kumpulan bacaan selawat beserta sumbernya.                                                                        |
| Adhkar             | Worship   | ✅ Done       | API             | Kumpulan zikir sesuai konteks dan rujukan.                                                                        |
| Asmaul Husna       | Knowledge | 🚧 Incomplete | TBD             | Masih dummy. Arah: nama-nama Allah, makna, dan referensi yang dapat dipertanggungjawabkan.                        |
| Islamic Calculator | Finance   | 🚧 Incomplete | TBD             | Masih dummy. Arah: satu tool untuk beberapa jenis perhitungan kewajiban Islam. Modul dan metode belum final.      |
| Prayer Focus       | Worship   | 📋 Planned    | Local / Android | Sudah masuk registry sebagai ide mode fokus yang mengubah tampilan launcher dan mengurangi interupsi melalui DND. |

Status Done menunjukkan bahwa tool telah diimplementasikan berdasarkan informasi pengembangan saat ini, bukan bahwa seluruh aspek pengujian atau dukungan offline telah selesai. API tidak otomatis berarti cache offline tersedia.

## Kandidat dan ide tools

Tools berikut belum diaktifkan dalam registry. Status dan alasan di bawah dapat berubah melalui diskusi komunitas.

| Tool                | Group              | Status       | Pertimbangan / keputusan sementara                                                                                                                    |
| ------------------- | ------------------ | ------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------- |
| Masjid Finder       | Journey            | 📋 Planned   | Kandidat MVP berikutnya. Membantu menemukan masjid, terutama ketika berada di tempat baru. Sumber lokasi, cakupan, dan privasi perlu dipertimbangkan. |
| Travel Prayer Guide | Journey            | 📋 Planned   | Kandidat MVP berikutnya. Referensi salat dalam perjalanan dengan sumber dan penjelasan perbedaan pendapat yang relevan.                               |
| Worship Guide       | Worship (usulan)   | 💡 Idea      | Satu tool dengan tiga kategori: Wudu, Salah, dan Janazah. Data sudah dimiliki project; dikerjakan setelah tools utama siap.                           |
| Islamic Knowledge   | Knowledge          | 🔍 Review    | Lingkup terlalu luas jika menjadi portal konten umum. Referensi praktis dengan tujuan spesifik masih dapat diusulkan.                                 |
| Hijri               | Seasonal           | 🔍 Review    | Tanggal Hijriah sudah ada di home. Kalender interaktif atau konversi tanggal dapat menjadi manfaat tambahan.                                          |
| Prayer Times        | Worship            | 🔗 Integrate | Hindari duplikasi dengan jadwal salat di home. Halaman detail dapat diakses dari fitur yang sudah ada.                                                |
| Remind Me           | Worship (saat ini) | 🔍 Review    | Pengingat lokal dapat berguna, tetapi belum tentu perlu menjadi Islamic Tool atau berada dalam group Worship.                                         |
| Fasting             | Tracking           | 🔍 Review    | Pencatatan puasa pribadi dapat membantu kebutuhan nyata. Hindari skor, streak, atau tekanan performa.                                                 |
| Qadha Tracker       | Tracking           | 🔍 Review    | Pencatatan kewajiban pribadi berdasarkan input pengguna; tidak menetapkan kewajiban secara otomatis.                                                  |
| Quran Tracker       | Tracking           | 🔍 Review    | Bookmark atau posisi terakhir membaca lebih relevan daripada statistik performa bacaan.                                                               |
| Ramadan Planner     | Seasonal           | ⏸️ Deferred  | Perencanaan Ramadan dapat berguna, tetapi lingkup dan manfaat tambahan perlu diperjelas.                                                              |
| Hadith Reference    | Knowledge          | ⏸️ Deferred  | Membutuhkan dataset, atribusi, metadata riwayat, dan mekanisme pencarian yang dapat dipercaya.                                                        |
| Jumuah              | Worship            | 🔍 Review    | Pertimbangkan informasi kontekstual hari Jumat daripada tool permanen.                                                                                |
| Faraid Calculator   | Finance            | ⏸️ Deferred  | Perhitungan waris kompleks dan membutuhkan validasi mendalam; dapat dipertimbangkan sebagai modul Islamic Calculator.                                 |
| Wasiat Notes        | Finance            | ⏸️ Deferred  | Data pribadi sensitif dan memiliki konsekuensi hukum. Catatan aplikasi tidak otomatis menjadi wasiat yang sah.                                        |
| Manzil              | Worship            | 🔍 Review    | Pertimbangkan sebagai koleksi bacaan dalam reader yang sudah ada, dengan rujukan yang jelas.                                                          |
| Halal Food Finder   | Journey            | ⏸️ Deferred  | Bukan prioritas sekarang. Membutuhkan sumber status halal yang terpercaya, cakupan wilayah, dan pembaruan data.                                       |

## Fitur launcher terkait

Tidak semua fitur Muslim Launcher perlu menjadi tool independen.

| Fitur           | Status / keputusan    | Keterangan                                                                                                                                   |
| --------------- | --------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- |
| Intention Pause | Core feature          | Modal konfirmasi sebelum membuka aplikasi berkategori selain Deen, berdasarkan core category data. Bukan entry point tersendiri dalam Tools. |
| Prayer Focus    | Planned launcher mode | Dapat diakses melalui Tools, tetapi memengaruhi pengalaman launcher secara keseluruhan.                                                      |

## Catatan ide dan keputusan terbuka

### Prayer Focus

- Ide: mode fokus seperti focus mode, dengan perubahan tampilan launcher dan pengurangan interupsi notifikasi melalui Android DND.
- Pertimbangan: aktivasi manual atau berdasarkan waktu salat, durasi, akses aplikasi penting, penghentian mode, serta pemulihan state launcher dan DND.
- DND bergantung pada izin dan kebijakan Android; tidak menjamin seluruh notifikasi diblokir.
- Detail UX, otomatisasi, dan implementasi masih terbuka untuk diskusi.

### Worship Guide

Data panduan sudah tersedia. Usulan saat ini adalah satu tool dengan tiga kategori inti, bukan tiga tool terpisah:

| Kategori | Isi                                                   |
| -------- | ----------------------------------------------------- |
| Wudu     | Panduan wudu.                                         |
| Salah    | Panduan salat.                                        |
| Janazah  | Panduan terkait jenazah sesuai dataset yang tersedia. |

Strategi data belum diputuskan: bundled local data, API dengan persistent cache, atau kombinasi keduanya. Pertimbangkan ketersediaan offline sejak instalasi, ukuran aplikasi, pembaruan konten, sumber, dan lisensi.

### Islamic Calculator

Zakat dan fidyah merupakan usulan modul awal, bukan lingkup final. Faraid dapat dipertimbangkan kemudian. Metode, asumsi, sumber, dan perbedaan pendapat fikih perlu diperjelas dan divalidasi sebelum modul dirilis. Tool membantu perhitungan, bukan menggantikan bimbingan agama yang kompeten.

### Konten berbasis API

Dua Collection, Salawat, dan Adhkar tetap memiliki entry point masing-masing. Penggunaan reader UI, model konten, pencarian, dan cache bersama dapat dipertimbangkan tanpa menyatukan ketiga koleksi tersebut. Ketersediaan offline dan strategi pembaruan merupakan area yang masih terbuka untuk perbaikan.

## Usulan dari komunitas

Kontributor dipersilakan mengusulkan tool baru, perbaikan tool yang ada, atau perubahan terhadap keputusan dalam dokumen ini melalui [GitHub Issues](https://github.com/SadaqahCode/muslim-launcher/issues). Perubahan dokumentasi juga dapat diusulkan melalui pull request.

Untuk mempermudah diskusi, usulan dapat menyertakan:

- Nama dan deskripsi tool atau perubahan fitur.
- Kebutuhan pengguna yang ingin diselesaikan dan alasan fitur tersebut relevan bagi Muslim Launcher.
- Kemungkinan integrasi dengan fitur yang sudah ada.
- Sumber data atau referensi, kebutuhan izin, jaringan, dan pertimbangan offline jika relevan.
- Risiko, keterbatasan, atau alternatif yang dapat dipertimbangkan.

Usulan tidak harus memiliki implementasi atau jawaban teknis lengkap. Ide yang belum matang tetap dapat didiskusikan. Status Planned atau Idea bukan komitmen rilis, dan status Deferred bukan penolakan permanen.

## Batas lingkup

Tools mengikuti nilai inti Muslim Launcher: manfaat nyata, privasi, aksesibilitas, ketelitian konten agama, dan penghormatan terhadap perhatian pengguna. Pencatatan pribadi tidak sama dengan penilaian ibadah; launcher tidak dirancang untuk mengukur keimanan atau kesalehan pengguna. Tidak semua kebutuhan harus menjadi fitur internal jika dapat dipenuhi dengan baik oleh aplikasi terpisah.
