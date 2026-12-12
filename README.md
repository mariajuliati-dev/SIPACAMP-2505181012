# SIPACAMP — Sistem Informasi Persewaan Alat Camping

## 1. Deskripsi
**SIPACAMP (Sistem Informasi Persewaan Alat Camping)** 
adalah aplikasi desktop berbasis **Java 17 (Swing)** dan **MySQL** 
untuk mengelola inventaris perlengkapan camping (seperti tenda dan peralatan masak) 
serta memproses transaksi persewaan dan pengembalian. Aplikasi ini dikembangkan oleh 
**Maria Juliati Sipayung (NIM: 2505181012)**, 
Program Studi D-4 Teknologi Rekayasa Perangkat Lunak (TRPL), 
Jurusan Teknik Komputer dan Informatika, Politeknik Negeri Medan, 
sebagai Proyek Mandiri mata kuliah **Pemrograman Berorientasi Objek II (PLMKB301)** 
dan **Praktik PBO II (PLMKK308)**.

Sistem ini dirancang untuk menggantikan pencatatan manual dengan menerapkan 
konsep pemrograman berorientasi objek secara menyeluruh—mulai dari pewarisan 
(*abstract class* & *interface*), polimorfisme tanpa *instanceof*, 
koleksi generik dan komparator, penanganan eksepsi kustom, pola **DAO (Data Access Object)** 
dan **Strategy Pattern**, pemrosesan latar belakang (*multithreading*), 
hingga pengujian unit menggunakan **JUnit**.


## 2. Fitur
* **Manajemen Inventaris Perlengkapan (CRUD & Pencarian):** Tambah, ubah, hapus, dan pencarian data perlengkapan camping 
(`Tenda` dan `PeralatanMasak`) yang tersimpan secara persisten di basis data MySQL melalui pola DAO 
(`PerlengkapanDAO` & `PerlengkapanDAOMySQL`) menggunakan `PreparedStatement`.

* **Transaksi Persewaan & Validasi Otomatis:** Pencatatan detail transaksi sewa (`Persewaan` & `DetailPersewaan`) 
yang memvalidasi kesiapan alat, kelengkapan syarat berkala (`TerperiksaBerkala`), serta ketersediaan stok 
sebelum memproses penyewaan, menghitung durasi hari sewa, dan menjumlahkan total biaya.

* **Perhitungan Denda Fleksibel (*Strategy Pattern*):** Mendukung dua strategi perhitungan denda keterlambatan pengembalian 
melalui antarmuka `AturanDendaCamping`, yaitu denda harian tetap (`DendaHarianCamping`) dan denda bertingkat (`DendaBertingkatCamping`).

* **Pengurutan & Pemaketan Generik:** Pengurutan daftar perlengkapan berdasarkan harga sewa dan stok 
(`UrutHargaLaluStok`) serta pengelompokan paket peralatan berbasis *Generic* (`PaketCamping<T extends AlatCamping>`).

* **Ekspor Laporan & Serialisasi Berkas:** Menyimpan arsip data perlengkapan ke berkas biner dan mengekspor rekap data ke berkas CSV/teks.

* **Pemantauan Latar Belakang (*Multithreading*):** Pemantauan status persewaan secara berkala (`PemantauPersewaan`) 
serta pemuatan data antarmuka Swing yang aman dihentikan tanpa membekukan tampilan.

* **Penanganan Eksepsi Kustom:** Validasi masukan dan aturan bisnis menggunakan hierarki eksepsi buatan sendiri 
(`AlatTidakSiapSewaException`, `PeriodeSewaTidakValidException`, `StokSewaKurangException`, `InputCampingTidakValidException`, 
dan `KesalahanPenyimpananException`) dengan pesan kesalahan yang mudah dipahami pengguna.


## 3. Cara Menjalankan

### Prasyarat Perangkat Lunak
* **Java Development Kit (JDK) 17** atau lebih baru
* **MySQL / MariaDB** (misalnya melalui XAMPP)
* **Apache NetBeans IDE** (opsional, jika dijalankan dari kode sumber)

### Langkah Pengaturan Basis Data
1. Jalankan layanan **MySQL** melalui XAMPP Control Panel.
2. Buka **phpMyAdmin** (`http://localhost/phpmyadmin`) atau klien MySQL, lalu buat basis data baru bernama `db_sipacamp`.
3. Impor berkas **`db_sipacamp.sql`** yang tersedia di direktori utama repositori ini untuk membuat struktur tabel dan data awal.
4. Pastikan kredensial koneksi pada kelas `basisdata.KoneksiSipacamp` sesuai dengan pengaturan MySQL lokal 
(`url`: `jdbc:mysql://localhost:3306/db_sipacamp`, `user`: `root`, `password`: kosong).

### Menjalankan Aplikasi
* **Melalui Berkas JAR (GitHub Releases):**
  Unduh berkas `SIPACAMP.jar` dari halaman **Releases** repositori ini, lalu jalankan melalui terminal atau Command Prompt:
  ```bash
  java -jar SIPACAMP.jar


Melalui Apache NetBeans:

1. Buka proyek SIPACAMP di Apache NetBeans.
2. Pastikan pustaka MySQL Connector/J dan JUnit pada folder lib/ sudah terdaftar di Project Properties > Libraries.
3. Klik Clean and Build Project, lalu klik Run Project (atau jalankan berkas utama AplikasiSIPACAMP.java / Main.java).

Pengujian Unit (JUnit)
Pengujian otomatis mencakup skenario normal, nilai batas (boundary value), dan kondisi gagal (exception handling) pada logika bisnis serta kontrol inventaris:
1. TendaDanPersewaanTest: Menguji kelayakan sewa tenda, validasi rentang tanggal persewaan, batas stok alat, perhitungan durasi hari, subtotal transaksi, dan perhitungan denda keterlambatan.
2. KontrolPerlengkapanTest: Menguji operasi tambah, ubah, hapus, pencarian, pengurutan data, serta perhitungan jumlah perlengkapan siap sewa.

Untuk menjalankannya di Apache NetBeans, klik kanan pada proyek SIPACAMP lalu pilih Test (atau tekan Alt + F6).

## 4. Struktur Paket
SIPACAMP-2505181012/
## 4. Struktur Paket

- `src/` — Kode sumber utama aplikasi
  - `aturan/` — Interface `AturanDendaCamping` dan implementasi Strategy Pattern denda
  - `aturanurut/` — Comparator `UrutHargaLaluStok` untuk pengurutan koleksi perlengkapan
  - `basisdata/` — Singleton `KoneksiSipacamp`, interface `PerlengkapanDAO`, dan `PerlengkapanDAOMySQL`
  - `berkas/` — Pengelolaan penyimpanan berkas biner dan ekspor laporan CSV/teks
  - `eksepsi/` — Kelas-kelas custom exception untuk validasi domain dan penyimpanan
  - `entity/` — Kelas domain (`AlatCamping`, `Tenda`, `PeralatanMasak`, `TerperiksaBerkala`, `InfoKelayakan`, `KelolaAlat`, `Pelanggan`, `Petugas`, `PoskoCamping`, `Persewaan`, `DetailPersewaan`)
  - `gui/` — Antarmuka Swing & MVC (`JendelaUtama`, `DialogPerlengkapan`, `KontrolPerlengkapan`, `ModelTabelPerlengkapan`)
  - `layanan/` — `InventarisCamping`, `PemantauPersewaan` (thread), dan `ValidatorPerlengkapan`
  - `paket/` — Kelas generic `PaketCamping`
  - `AplikasiSIPACAMP.java` & `Main.java` — Kelas utama (entry point) aplikasi
- `test/` — Pengujian unit JUnit 5 (`TendaDanPersewaanTest`, `KontrolPerlengkapanTest`)
- `lib/` — Pustaka eksternal (`MySQL Connector/J`, `JUnit`)
- `db_sipacamp.sql` — Skrip skema dan data awal basis data MySQL
- `ClassDiagramAwalSIPACAMP.png` & `ClassDiagramAkhirSipacamp.png` — Diagram kelas awal dan akhir proyek
- `arsip_perlengkapan_sipacamp.dat`, `perlengkapan_sipacamp.csv`, `laporan_perlengkapan_sipacamp.txt` — Berkas arsip biner dan laporan inventaris
- `build.xml` & `manifest.mf` — Konfigurasi build Apache Ant/NetBeans
- `README.md` — Dokumentasi utama repositori

5. Atribusi AI
Sesuai ketentuan integritas akademik mata kuliah Pemrograman Berorientasi Objek II, 
penggunaan AI generatif (Google Gemini) dalam proyek ini dibatasi sebagai alat bantu diskusi konsep, 
peninjauan pesan kesalahan, penyusunan kerangka pengujian, dan perapian dokumentasi, dengan rincian sebagai berikut:

Perancangan & Debugging Kode (entity, gui, basisdata, test): Membantu peninjauan validasi logika pada Persewaan dan DetailPersewaan, 
penanganan kesalahan kompilasi dan pengujian JUnit (TendaDanPersewaanTest dan KontrolPerlengkapanTest), 
serta perapian komentar JavaDoc.

Dokumentasi & Diagram: Membantu menyusun sintaks Mermaid untuk pembaruan Class Diagram akhir 
agar sesuai dengan struktur paket aktual serta menyusun kerangka dokumen README.md dan skrip SQL awal.
