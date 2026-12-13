package entity;
import java.io.Serializable;
/**
 * Kelas turunan PeralatanMasak pada domain SIPACAMP.
 *
 * @author Maria
 */
public class PeralatanMasak extends AlatCamping implements InfoKelayakan, Serializable {
    private static final long serialVersionUID = 1L;
    private String bahanMaterial;
    private boolean kebersihanTerjaga;

    public PeralatanMasak(String kodeAlat, String namaAlat, double hargaSewaPerHari, int stok, String status, String bahanMaterial, boolean kebersihanTerjaga) {
        super(kodeAlat, namaAlat, hargaSewaPerHari, stok, status);
        this.bahanMaterial = bahanMaterial;
        this.kebersihanTerjaga = kebersihanTerjaga;
    }

    @Override
    public double hitungBiayaPerawatan() {
        return 3000;
    }

    @Override
    public boolean siapDisewakan() {
        return stok > 0 && kebersihanTerjaga && status.equalsIgnoreCase("Tersedia");
    }

    @Override
    public String getDetailAtributKhusus() {
        return "Material " + bahanMaterial + ", Kebersihan: " + (kebersihanTerjaga ? "Higienis" : "Perlu Cuci");
    }

    @Override
    public void tampilkanDetailKhusus() {
        System.out.println("Bahan Material: " + bahanMaterial + " | Kebersihan Terjaga: " + (kebersihanTerjaga ? "Ya" : "Tidak"));
    }

    @Override
    public boolean cekKondisiSiapPakai() {
        return siapDisewakan();
    }

    public String getBahanMaterial() {
        return bahanMaterial;
    }

    public boolean isKebersihanTerjaga() {
        return kebersihanTerjaga;
    }
}