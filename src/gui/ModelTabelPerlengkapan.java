package gui;
import entity.AlatCamping;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;

/**
 * TableModel SIPACAMP yang menjembatani daftar AlatCamping dengan JTable.
 * Dibantu oleh AI untuk memformat tarif Rupiah dan kolom status katalog modern.
 *
 * @author Maria
 */
public class ModelTabelPerlengkapan extends AbstractTableModel {

    private static final String[] KOLOM = {
        "Kode", "Nama Perlengkapan", "Tipe", "Tarif / Hari", "Stok", "Status", "Siap Disewa"
    };

    private static final NumberFormat FORMAT_RUPIAH = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
    private transient List<AlatCamping> daftarData = new ArrayList<>();

    public void muatData(List<AlatCamping> dataBaru) {
        this.daftarData = (dataBaru != null) ? new ArrayList<>(dataBaru) : new ArrayList<>();
        fireTableDataChanged();
    }

    public AlatCamping ambilBaris(int indeksBaris) {
        if (indeksBaris < 0 || indeksBaris >= daftarData.size()) {
            return null;
        }
        return daftarData.get(indeksBaris);
    }

    public List<AlatCamping> semuaBaris() {
        return new ArrayList<>(daftarData);
    }

    @Override
    public int getRowCount() {
        return daftarData.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int kolom) {
        return KOLOM[kolom];
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        AlatCamping item = daftarData.get(baris);
        return switch (kolom) {
            case 0 -> item.getKodeAlat();
            case 1 -> item.getNamaAlat();
            case 2 -> item.getKategoriLabel();
            case 3 -> "Rp " + FORMAT_RUPIAH.format(Math.round(item.getHargaSewaPerHari()));
            case 4 -> item.getStok();
            case 5 -> item.getStatus();
            case 6 -> item.siapDisewakan() ? "Ya" : "Tidak";
            default -> "";
        };
    }

    @Override
    public boolean isCellEditable(int baris, int kolom) {
        return false;
    }
}
