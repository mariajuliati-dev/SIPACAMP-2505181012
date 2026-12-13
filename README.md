```markdown
# SIPACAMP (Sistem Informasi Persewaan Alat Camping)

**SIPACAMP (Sistem Informasi Persewaan Alat Camping)** adalah aplikasi desktop berbasis **Java 17 (Swing)** dan **MySQL** untuk mengelola inventaris perlengkapan camping (seperti tenda, peralatan masak, dan pakaian outdoor) serta memproses transaksi persewaan dan pengembalian. Aplikasi ini dikembangkan oleh **Maria Juliati Sipayung (NIM: 2505181012)**, Program Studi **D-4 Teknologi Rekayasa Perangkat Lunak (TRPL)**, Jurusan Teknik Komputer dan Informatika, **Politeknik Negeri Medan**, sebagai Proyek Mandiri mata kuliah **Pemrograman Berorientasi Objek II (PLMKB301)** dan **Praktik PBO II (PLMKK308)**.

Sistem ini dirancang untuk menggantikan pencatatan manual dengan menerapkan konsep pemrograman berorientasi objek secara menyeluruh—mulai dari pewarisan (*abstract class* & *interface*), polimorfisme tanpa `instanceof`, koleksi generik dan komparator, penanganan eksepsi kustom, pola **DAO (Data Access Object)** dan **Strategy Pattern**, pemrosesan latar belakang (*multithreading* dengan `SwingWorker`), hingga pengujian unit menggunakan **JUnit**.

---

## 1. Fitur Utama

- **Antarmuka Dashboard 3-Panel Modern & Preview Foto Alat:** Dilengkapi kartu ringkasan statistik inventaris (Total Jenis Alat, Total Unit Stok, dan Unit Siap Disewakan), panel kontrol & filter dinamis (pencarian kata kunci, filter kategori, dan filter status), tabel katalog interaktif, serta panel *preview* foto dan detail spesifikasi perlengkapan (dengan dukungan penggantian foto maupun ilustrasi vektor otomatis).
- **Manajemen Inventaris Perlengkapan (CRUD, Filter & Pencarian):** Tambah, ubah, hapus, filter, dan pencarian data perlengkapan camping (`Tenda`, `PeralatanMasak`, dan `PakaianOutdoor`) yang tersimpan secara persisten di basis data MySQL melalui pola DAO (`PerlengkapanDAO` & `PerlengkapanDAOMySQL`) menggunakan `PreparedStatement`.
- **Transaksi Persewaan & Validasi Otomatis:** Pencatatan detail transaksi sewa (`Persewaan` & `DetailPersewaan`) yang memvalidasi kesiapan alat, kelengkapan syarat berkala (`TerperiksaBerkala`), serta ketersediaan stok sebelum memproses penyewaan, menghitung durasi hari sewa, dan menjumlahkan total biaya.
- **Perhitungan Denda Fleksibel (Strategy Pattern):** Mendukung dua strategi perhitungan denda keterlambatan pengembalian melalui antarmuka `AturanDendaCamping`, yaitu denda harian tetap (`DendaHarianCamping`) dan denda bertingkat (`DendaBertingkatCamping`).
- **Pengurutan & Pemaketan Generik:** Pengurutan daftar perlengkapan berdasarkan harga sewa dan stok (`UrutHargaLaluStok`) serta pengelompokan paket peralatan berbasis Generic (`PaketCamping<T extends AlatCamping>`).
- **Ekspor Laporan & Serialisasi Berkas:** Menyimpan arsip data perlengkapan ke berkas biner dan mengekspor rekap katalog terbaru ke berkas CSV (`laporan_katalog_sipacamp.csv`) dan teks (`laporan_katalog_sipacamp.txt`).
- **Pemantauan Latar Belakang (Multithreading):** Pemantauan status persewaan secara berkala (`PemantauPersewaan`) serta pemuatan data antarmuka Swing secara asinkron menggunakan `SwingWorker` tanpa membekukan tampilan.
- **Penanganan Eksepsi Kustom:** Validasi masukan dan aturan bisnis menggunakan hierarki eksepsi buatan sendiri (`AlatTidakSiapSewaException`, `PeriodeSewaTidakValidException`, `StokSewaKurangException`, `InputCampingTidakValidException`, dan `KesalahanPenyimpananException`) dengan pesan kesalahan yang mudah dipahami pengguna.

---

## 2. Cara Menjalankan

### Prasyarat Perangkat Lunak
- **Java Development Kit (JDK) 17** atau lebih baru
- **MySQL / MariaDB** (misalnya melalui XAMPP)
- **Apache NetBeans IDE** (opsional, jika dijalankan dari kode sumber)

### Langkah Pengaturan Basis Data
1. Jalankan layanan **MySQL** melalui XAMPP Control Panel.
2. Buka **phpMyAdmin** (`http://localhost/phpmyadmin`) atau klien MySQL, lalu buat basis data baru bernama `db_sipacamp`.
3. Impor berkas `db_sipacamp.sql` yang tersedia di direktori utama repositori ini untuk membuat struktur tabel dan 15 data awal perlengkapan camping.
4. Pastikan kredensial koneksi pada kelas `basisdata.KoneksiSipacamp` sesuai dengan pengaturan MySQL lokal (`url: jdbc:mysql://localhost:3306/db_sipacamp`, `user: root`, `password: kosong`).

### Menjalankan Aplikasi
- **Melalui Berkas JAR (GitHub Releases):**
  Unduh berkas `SIPACAMP.jar` dari halaman *Releases* repositori ini, lalu jalankan melalui terminal atau Command Prompt:
  ```bash
  java -jar SIPACAMP.jar

```

* **Melalui Apache NetBeans:**
1. Buka proyek **SIPACAMP** di Apache NetBeans.
2. Pastikan pustaka **MySQL Connector/J** dan **JUnit** pada folder `lib/` sudah terdaftar di **Project Properties > Libraries**.
3. Klik **Clean and Build Project**, lalu klik **Run Project** (atau jalankan berkas utama `AplikasiSIPACAMP.java` / `Main.java`).



### Pengujian Unit (JUnit)

Pengujian otomatis mencakup skenario normal, nilai batas (*boundary value*), dan kondisi gagal (*exception handling*) pada logika bisnis serta kontrol inventaris:

1. **`TendaDanPersewaanTest`:** Menguji kelayakan sewa tenda, validasi rentang tanggal persewaan, batas stok alat, perhitungan durasi hari, subtotal transaksi, dan perhitungan denda keterlambatan.
2. **`KontrolPerlengkapanTest`:** Menguji operasi tambah, ubah, hapus, pencarian, pengurutan data, serta perhitungan jumlah perlengkapan siap sewa.

Untuk menjalankannya di Apache NetBeans, klik kanan pada proyek **SIPACAMP** lalu pilih **Test** (atau tekan `Alt + F6`).

---

## 3. Struktur Paket & Direktori

```text
SIPACAMP-2505181012/
├── src/
│   ├── aturan/              # Interface AturanDendaCamping dan implementasi Strategy Pattern denda
│   ├── aturanurut/          # Comparator UrutHargaLaluStok untuk pengurutan koleksi perlengkapan
│   ├── basisdata/           # Singleton KoneksiSipacamp, interface PerlengkapanDAO, dan PerlengkapanDAOMySQL
│   ├── berkas/              # Pengelolaan penyimpanan berkas biner dan ekspor laporan CSV/teks
│   ├── eksepsi/             # Kelas-kelas custom exception untuk validasi domain dan penyimpanan
│   ├── entity/              # Kelas domain: AlatCamping (abstract), Tenda, PeralatanMasak, PakaianOutdoor,
│   │                        # TerperiksaBerkala (interface), InfoKelayakan, KelolaAlat, Pelanggan,
│   │                        # Petugas, PoskoCamping, Persewaan, dan DetailPersewaan
│   ├── gui/                 # Antarmuka Swing & MVC: JendelaUtama, DialogPerlengkapan,
│   │                        # KontrolPerlengkapan, ModelTabelPerlengkapan, dan PanelBulat
│   ├── layanan/             # InventarisCamping, PemantauPersewaan (thread), dan ValidatorPerlengkapan
│   ├── paket/               # Kelas generic PaketCamping
│   ├── AplikasiSIPACAMP.java
│   └── Main.java
├── test/                    # Pengujian unit JUnit (TendaDanPersewaanTest, KontrolPerlengkapanTest)
├── lib/                     # Pustaka eksternal (MySQL Connector/J, JUnit)
├── gambar_alat/             # Koleksi foto produk perlengkapan camping untuk panel preview GUI
├── arsip_perlengkapan_sipacamp.dat
├── build.xml
├── ClassDiagramAkhirSipacamp.png
├── ClassDiagramAwalSIPACAMP.png
├── db_sipacamp.sql
├── laporan_katalog_sipacamp.csv
├── laporan_katalog_sipacamp.txt
├── manifest.mf
└── README.md

```

---

## 4. Atribusi AI

Sesuai ketentuan integritas akademik mata kuliah **Pemrograman Berorientasi Objek II**, penggunaan AI generatif (**Google Gemini**) dalam proyek ini dibatasi sebagai alat bantu diskusi konsep, peninjauan pesan kesalahan, penyusunan kerangka pengujian, dan perapian dokumentasi, dengan rincian sebagai berikut:

* **Perancangan & Debugging Kode (`entity`, `gui`, `basisdata`, `test`):** Membantu peninjauan validasi logika pada `Persewaan` dan `DetailPersewaan`, pembaruan tata letak *dashboard* 3-panel Swing beserta panel *preview* foto, penanganan kesalahan kompilasi dan pengujian JUnit (`TendaDanPersewaanTest` dan `KontrolPerlengkapanTest`), serta perapian komentar JavaDoc.
* **Dokumentasi & Diagram:** Membantu menyusun sintaks Mermaid untuk pembaruan *Class Diagram* akhir agar sesuai dengan struktur paket aktual (termasuk entitas `PakaianOutdoor`) serta menyusun kerangka dokumen `README.md` dan skrip SQL.
