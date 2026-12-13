-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 13 Des 2026 pada 06.07
-- Versi server: 10.11.19-MariaDB
-- Versi PHP: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Basis data: `db_sipacamp`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `perlengkapan_camping`
--

CREATE TABLE `perlengkapan_camping` (
  `kode_alat` varchar(15) NOT NULL,
  `nama_alat` varchar(100) NOT NULL,
  `tipe_alat` varchar(30) NOT NULL,
  `harga_sewa_per_hari` double NOT NULL,
  `stok` int(11) NOT NULL,
  `status` varchar(25) NOT NULL,
  `kapasitas_orang` int(11) DEFAULT NULL,
  `kondisi_pasak_lengkap` tinyint(1) DEFAULT NULL,
  `bahan_material` varchar(80) DEFAULT NULL,
  `kebersihan_terjaga` tinyint(1) DEFAULT NULL,
  `ukuran_dan_bahan` varchar(80) DEFAULT NULL,
  `tahan_air` tinyint(1) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `perlengkapan_camping`
--

INSERT INTO `perlengkapan_camping` (`kode_alat`, `nama_alat`, `tipe_alat`, `harga_sewa_per_hari`, `stok`, `status`, `kapasitas_orang`, `kondisi_pasak_lengkap`, `bahan_material`, `kebersihan_terjaga`, `ukuran_dan_bahan`, `tahan_air`) VALUES
('MSK-001', 'Nesting Cooking Set DS-308', 'PERALATAN_MASAK', 25000, 5, 'Tersedia', NULL, NULL, 'Aluminium Anodized', 1, NULL, NULL),
('MSK-002', 'Kompor Portable Mini', 'PERALATAN_MASAK', 20000, 8, 'Tersedia', NULL, NULL, 'Stainless Steel', 1, NULL, NULL),
('MSK-003', 'Grill Pan Lipat BBQ Outdoor', 'PERALATAN_MASAK', 30000, 4, 'Tersedia', NULL, NULL, 'Besi Anti Lengket', 1, NULL, NULL),
('MSK-004', 'Teko & Gelas Lipat Camping', 'PERALATAN_MASAK', 15000, 7, 'Tersedia', NULL, NULL, 'Silikon & Stainless', 1, NULL, NULL),
('MSK-005', 'Jerigen Air Lipat 10 Liter', 'PERALATAN_MASAK', 12000, 6, 'Tersedia', NULL, NULL, 'Plastik Food Grade', 1, NULL, NULL),
('MSK-006', 'Kompor Windproof Gas Portable', 'PERALATAN_MASAK', 28000, 2, 'Perawatan', NULL, NULL, 'Tembaga & Baja', 0, NULL, NULL),
('PKN-001', 'Jaket Gunung Waterproof Thermal', 'PAKAIAN_OUTDOOR', 20000, 6, 'Tersedia', NULL, NULL, NULL, NULL, 'Ukuran L/XL, Gore-Tex & Fleece', 1),
('PKN-002', 'Sepatu Trekking Vibram Outdoor', 'PAKAIAN_OUTDOOR', 30000, 4, 'Tersedia', NULL, NULL, NULL, NULL, 'Ukuran 40-43, Kulit & Karet Vibram', 1),
('PKN-003', 'Jas Hujan Ponco Raincoat Heavy-Duty', 'PAKAIAN_OUTDOOR', 10000, 8, 'Tersedia', NULL, NULL, NULL, NULL, 'All Size, PVC Ripstop Tebal', 1),
('PKN-004', 'Sarung Tangan & Gaiter Pendaki', 'PAKAIAN_OUTDOOR', 12000, 5, 'Tersedia', NULL, NULL, NULL, NULL, 'All Size, Polar & Nylon', 1),
('TND-001', 'Tenda Dome 4 Orang', 'TENDA', 75000, 3, 'Tersedia', 4, 1, NULL, NULL, NULL, NULL),
('TND-002', 'Tenda Ultralight 2 Orang Naturehike', 'TENDA', 50000, 6, 'Tersedia', 2, 1, NULL, NULL, NULL, NULL),
('TND-003', 'Tenda Basecamp 6 Orang', 'TENDA', 90000, 2, 'Tersedia', 6, 0, NULL, NULL, NULL, NULL),
('TND-004', 'Flysheet Waterproof 3x4 Meter', 'TENDA', 35000, 5, 'Tersedia', 4, 1, NULL, NULL, NULL, NULL),
('TND-005', 'Bivak / Tenda Darurat Ultralight', 'TENDA', 45000, 3, 'Disewa', 2, 1, NULL, NULL, NULL, NULL);

--
-- Indeks untuk tabel yang dibuang
--

--
-- Indeks untuk tabel `perlengkapan_camping`
--
ALTER TABLE `perlengkapan_camping`
  ADD PRIMARY KEY (`kode_alat`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
