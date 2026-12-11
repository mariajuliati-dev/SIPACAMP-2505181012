-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 11 Des 2026 pada 07.01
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
  `kode_alat` varchar(20) NOT NULL,
  `nama_alat` varchar(100) NOT NULL,
  `tipe_alat` varchar(25) NOT NULL,
  `harga_sewa_per_hari` double NOT NULL,
  `stok` int(11) NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'Tersedia',
  `kapasitas_orang` int(11) DEFAULT NULL,
  `kondisi_pasak_lengkap` tinyint(1) DEFAULT NULL,
  `bahan_material` varchar(80) DEFAULT NULL,
  `kebersihan_terjaga` tinyint(1) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `perlengkapan_camping`
--

INSERT INTO `perlengkapan_camping` (`kode_alat`, `nama_alat`, `tipe_alat`, `harga_sewa_per_hari`, `stok`, `status`, `kapasitas_orang`, `kondisi_pasak_lengkap`, `bahan_material`, `kebersihan_terjaga`) VALUES
('MSK-001', 'Nesting Cooking Set', 'PeralatanMasak', 25000, 5, 'Tersedia', NULL, NULL, 'Aluminum Anodized', 1),
('MSK-002', 'Kompor Portable Mini', 'PeralatanMasak', 20000, 8, 'Tersedia', NULL, NULL, 'Stainless Steel', 1),
('MSK-003', 'Grill Pan Lipat BBQ Outdoor', 'PeralatanMasak', 30000, 4, 'Tersedia', NULL, NULL, 'Besi Baja', 1),
('MSK-004', 'Teko & Gelas Lipat Camping Set', 'PeralatanMasak', 15000, 7, 'Tersedia', NULL, NULL, 'Titanium', 1),
('MSK-005', 'Jerigen Air Lipat 10 Liter', 'PeralatanMasak', 12000, 6, 'Tersedia', NULL, NULL, 'Plastik BPA-Free', 1),
('MSK-006', 'Kompor Windproof Gas Kaleng', 'PeralatanMasak', 28000, 2, 'Perawatan', NULL, NULL, 'Stainless Steel', 0),
('TND-001', 'Tenda Dome 4 Orang', 'Tenda', 75000, 3, 'Tersedia', 4, 1, NULL, NULL),
('TND-002', 'Tenda Ultralight 2 Orang', 'Tenda', 50000, 6, 'Tersedia', 2, 1, NULL, NULL),
('TND-003', 'Tenda Basecamp 6 Orang', 'Tenda', 90000, 2, 'Tersedia', 6, 0, NULL, NULL),
('TND-004', 'Flysheet Waterproof 3x4m + Tiang', 'Tenda', 35000, 5, 'Tersedia', 4, 1, NULL, NULL),
('TND-005', 'Bivak / Tenda Darurat Ultralight', 'Tenda', 45000, 3, 'Disewa', 2, 1, NULL, NULL);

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
