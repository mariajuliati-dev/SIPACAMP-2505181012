package entity;
import java.io.Serializable;
/**
 * Kelas turunan PakaianOutdoor untuk perlengkapan sandang pendaki seperti jaket gunung,
 * sepatu trekking, dan jas hujan ponco pada SIPACAMP.
 *
 * @author Maria
 */
public class PakaianOutdoor extends AlatCamping implements InfoKelayakan, Serializable {
    private static final long serialVersionUID = 1L;
    private String ukuranDanBahan;
    private boolean tahanAir;

    public PakaianOutdoor(String kodeAlat, String namaAlat, double hargaSewaPerHari, int stok, String status, String ukuranDanBahan, boolean tahanAir) {
        super(kodeAlat, namaAlat, hargaSewaPerHari, stok, status);
        this.ukuranDanBahan = ukuranDanBahan;
        this.tahanAir = tahanAir;
    }

    @Override
    public double hitungBiayaPerawatan() {
        return tahanAir ? 4500 : 2500;
    }

    @Override
    public boolean siapDisewakan() {
        return stok > 0 && status.equalsIgnoreCase("Tersedia");
    }

    @Override
    public String getDetailAtributKhusus() {
        return "Ukuran/Bahan: " + ukuranDanBahan + " (" + (tahanAir ? "Waterproof" : "Non-Waterproof") + ")";
    }

    @Override
    public void tampilkanDetailKhusus() {
        System.out.println("Spesifikasi Pakaian: " + ukuranDanBahan + " | Waterproof: " + (tahanAir ? "Ya" : "Tidak"));
    }

    @Override
    public boolean cekKondisiSiapPakai() {
        return siapDisewakan();
    }

    public String getUkuranDanBahan() {
        return ukuranDanBahan;
    }

    public boolean isTahanAir() {
        return tahanAir;
    }
}
