# PROGRESS SALES KANVAS ANDROID

## 1. Halaman Login

<img src="screenshots/Screenshot_login.png" alt="Halaman Login" width="300">

Keterangan: Halaman Login digunakan oleh pengguna untuk masuk ke aplikasi Sales Kanvas menggunakan akun yang telah terdaftar.

## 2. Halaman Dashboard

<img src="screenshots/Screenshot_dashboard.png" alt="Halaman Dashboard" width="300">

Keterangan: Dashboard merupakan halaman utama aplikasi yang menjadi pusat navigasi untuk mengakses berbagai fitur Sales Kanvas.

## 3. Halaman Menu

<img src="screenshots/Screenshot_.menu.png" alt="Halaman Menu" width="300">

Keterangan: Halaman Menu menampilkan pilihan fitur yang dapat diakses pengguna untuk mempermudah navigasi di dalam aplikasi.

## 4. Halaman Daftar Sales Kanvas Plan

<img src="screenshots/Screenshot_planMenu.png" alt="Daftar Sales Kanvas Plan" width="300">

Keterangan: Halaman ini menampilkan daftar perencanaan Sales Kanvas yang tersedia. Pengguna dapat memilih salah satu data untuk melihat informasi lebih lanjut.

## 5. Halaman Detail Sales Kanvas Plan

<img src="screenshots/Screenshot_planDetail.png" alt="Detail Sales Kanvas Plan" width="300">

Keterangan: Halaman ini menampilkan rincian informasi Sales Kanvas Plan yang telah dipilih pengguna.

## 6. Menu Kunjungan dalam Kondisi Online

<img src="screenshots/Screenshot_menuVisitOn.png" alt="Menu Kunjungan Online" width="300">

Keterangan: Halaman Menu Kunjungan ketika aplikasi dapat terhubung dengan backend. Pengguna dapat mengakses fitur pengelolaan data kunjungan.

## 7. Form Tambah Kunjungan

<img src="screenshots/Screenshot_tambahKunjungan.png" alt="Form Tambah Kunjungan" width="300">

Keterangan: Form ini digunakan untuk memasukkan data kunjungan baru, seperti informasi toko, tanggal kunjungan, dan catatan yang diperlukan.

## 8. Penambahan Kunjungan dalam Kondisi Offline

<img src="screenshots/Screenshot_addVisitOff.png" alt="Tambah Kunjungan Offline" width="300">

Keterangan: Pengguna tetap dapat menambahkan data kunjungan ketika backend tidak dapat diakses. Data disimpan terlebih dahulu pada Room Database di perangkat Android sehingga tidak langsung hilang meskipun belum dapat dikirim ke server.

## 9. Halaman Detail Kunjungan

<img src="screenshots/Screenshot_detailVisit.png" alt="Detail Kunjungan" width="300">

Keterangan: Halaman ini menampilkan informasi kunjungan yang telah dibuat. Pengguna dapat melihat detail data, status kunjungan, serta informasi apakah data masih menunggu sinkronisasi atau sudah tersinkronisasi.

## 10. Data Menunggu Sinkronisasi

<img src="screenshots/Screenshot_sinkronDataOff.png" alt="Data Menunggu Sinkronisasi" width="300">

Keterangan: Menampilkan kondisi ketika data kunjungan belum berhasil dikirim ke backend. Data tetap tersimpan di perangkat dan masuk ke antrean sinkronisasi (Sync Queue) untuk diproses kembali ketika koneksi tersedia.

## 11. Proses Sinkronisasi Ketika Koneksi Kembali

Keterangan: Ketika perangkat kembali terhubung ke jaringan dan backend dapat diakses, WorkManager akan menjalankan pekerjaan sinkronisasi sesuai persyaratan jaringan. Data yang masih berada dalam antrean akan dikirimkan ke backend.

Jika pengiriman berhasil, data lokal akan diperbarui menjadi tersinkronisasi. Namun, jika pengiriman gagal, data tetap berada dalam antrean dan akan dicoba kembali sesuai mekanisme pengulangan (retry) yang diterapkan aplikasi.