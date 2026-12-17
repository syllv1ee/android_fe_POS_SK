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

## 11. Dashboard Invoice dalam Kondisi Online

<img src="screenshots/Screenshot_InvoiceDash.png" alt="Dashboard Invoice Online" width="300">

Keterangan: Halaman Dashboard Invoice dalam kondisi online. Halaman ini menjadi bagian dari fitur Invoice yang dapat diakses pengguna melalui aplikasi Sales Kanvas ketika terhubung dengan backend.

## 12. Dashboard Invoice dalam Kondisi Offline

<img src="screenshots/Screenshot_invoiceDashOff.png" alt="Dashboard Invoice Offline" width="300">

Keterangan: Tampilan Dashboard Invoice ketika aplikasi berada dalam kondisi offline. Screenshot ini mendokumentasikan tampilan aplikasi ketika koneksi ke backend tidak tersedia.

## 13. Halaman Daftar Invoice dalam Kondisi Online

<img src="screenshots/Screenshot_InvoiceList.png" alt="Daftar Invoice Online" width="300">

Keterangan: Halaman ini menampilkan daftar Invoice dalam kondisi online. Pengguna dapat melihat data Invoice yang tersedia melalui aplikasi dan mengakses salah satu Invoice untuk melihat detailnya.

## 14. Halaman Daftar Invoice dalam Kondisi Offline

<img src="screenshots/Screenshot_InvoiceListOff.png" alt="Daftar Invoice Offline" width="300">

Keterangan: Halaman Daftar Invoice dalam kondisi offline. Data Invoice yang telah tersimpan pada cache lokal tetap dapat ditampilkan meskipun aplikasi tidak dapat mengambil data terbaru dari backend.

Pada kondisi tertentu, proses sinkronisasi Invoice dapat mengalami kegagalan karena produk yang tercantum dalam Invoice tidak sesuai dengan ketersediaan stok di gudang. Ketidaksesuaian stok tersebut menyebabkan data Invoice tidak dapat diproses lebih lanjut oleh backend. Data yang gagal disinkronkan perlu diperiksa dan disesuaikan agar proses sinkronisasi dapat dilakukan kembali.

## 15. Halaman Detail Invoice dalam Kondisi Online

<img src="screenshots/Screenshot_InvoiceDetail1.png" alt="Detail Invoice Online Bagian 1" width="300">

<img src="screenshots/Screenshot_InvoiceDetail2.png" alt="Detail Invoice Online Bagian 2" width="300">

Keterangan: Halaman Detail Invoice menampilkan informasi lebih lengkap dari Invoice yang dipilih pengguna. Kedua screenshot mendokumentasikan tampilan detail Invoice pada kondisi online.

## 16. Halaman Detail Invoice dalam Kondisi Offline

<img src="screenshots/Screenshot_InvoiceDetailOff.png" alt="Detail Invoice Offline" width="300">

Keterangan: Halaman Detail Invoice dalam kondisi offline. Informasi detail Invoice yang tersedia pada cache lokal dapat ditampilkan kembali tanpa harus mengambil data langsung dari backend.

## 17. Detail Invoice dengan Informasi Sisa Piutang

<img src="screenshots/Screenshot_sisaPiutang.png" alt="Detail Invoice dengan Informasi Sisa Piutang" width="300">

Keterangan: Halaman Detail Invoice menampilkan informasi total transaksi dan riwayat pembayaran. Pada Invoice dengan jenis pembayaran TOP (Tempo), aplikasi menampilkan total invoice, total pembayaran, sisa piutang, serta status pembayaran. Pada contoh ini, total invoice sebesar Rp75.000, total pembayaran sebesar Rp25.000, dan sisa piutang sebesar Rp50.000 dengan status Belum Lunas. Riwayat pembayaran juga menampilkan nominal dan tanggal pembayaran yang telah dilakukan.

## 18. Halaman Pembayaran Piutang

<img src="screenshots/Screenshot_PembayaranPiutang.png" alt="Halaman Pembayaran Piutang" width="300">

Keterangan: Halaman ini menampilkan proses pembayaran piutang pada Invoice dengan jenis pembayaran TOP (Tempo). Pengguna dapat melihat informasi pembayaran dan melakukan pencatatan pembayaran untuk mengurangi sisa piutang.

## 19. Halaman Detail Invoice dalam Kondisi Lunas

<img src="screenshots/Screenshot_DetailInvcLunas.png" alt="Detail Invoice Lunas" width="300">

Keterangan: Halaman ini menampilkan detail Invoice yang telah dilunasi. Screenshot ini mendokumentasikan tampilan informasi pembayaran ketika seluruh kewajiban pembayaran Invoice sudah terpenuhi.
