package entity;
import java.io.Serializable;
/**
 * Kelas turunan Tenda pada domain SIPACAMP.
 *
 * @author Maria
 */
public class Tenda extends AlatCamping implements InfoKelayakan, Serializable {
    private static final long serialVersionUID = 1L;
    private int kapasitasOrang;
    private boolean kondisiPasakLengkap;

    public Tenda(String kodeAlat, String namaAlat, double hargaSewaPerHari, int stok, String status, int kapasitasOrang, boolean kondisiPasakLengkap) {
        super(kodeAlat, namaAlat, hargaSewaPerHari, stok, status);
        this.kapasitasOrang = kapasitasOrang;
        this.kondisiPasakLengkap = kondisiPasakLengkap;
    }

    @Override
    public double hitungBiayaPerawatan() {
        return 5000 * kapasitasOrang;
    }

    @Override
    public boolean siapDisewakan() {
        return stok > 0 && kondisiPasakLengkap && status.equalsIgnoreCase("Tersedia");
    }

    @Override
    public String getDetailAtributKhusus() {
        return "Kapasitas " + kapasitasOrang + " Orang, Pasak: " + (kondisiPasakLengkap ? "Lengkap" : "Kurang");
    }

    @Override
    public void tampilkanDetailKhusus() {
        System.out.println("Kapasitas: " + kapasitasOrang + " Orang | Pasak Lengkap: " + (kondisiPasakLengkap ? "Ya" : "Tidak"));
    }

    @Override
    public boolean cekKondisiSiapPakai() {
        return siapDisewakan();
    }

    public int getKapasitasOrang() {
        return kapasitasOrang;
    }

    public boolean isKondisiPasakLengkap() {
        return kondisiPasakLengkap;
    }
}