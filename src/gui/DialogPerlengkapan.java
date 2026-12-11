package gui;

import entity.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog modal View untuk menambah atau mengubah data perlengkapan camping pada SIPACAMP.
 *
 * @author Maria
 */
public class DialogPerlengkapan extends JDialog {

    // Palet warna serasi dengan JendelaUtama
    private static final Color WARNA_UTAMA = new Color(27, 67, 50);        // Hijau hutan tua (#1B4332)
    private static final Color WARNA_AKSEN_HIJAU = new Color(45, 106, 79); // Hijau emerald (#2D6A4F)
    private static final Color WARNA_NETRAL = new Color(71, 85, 105);      // Abu-abu gelap (#475569)
    private static final Color WARNA_LATAR = new Color(248, 250, 252);     // Putih lembut (#F8FAFC)

    private final JTextField fieldKode = new JTextField(18);
    private final JTextField fieldNama = new JTextField(22);
    private final JComboBox<String> comboTipe = new JComboBox<>(new String[]{"Tenda", "PeralatanMasak"});
    private final JTextField fieldHarga = new JTextField(14);
    private final JTextField fieldStok = new JTextField(10);
    private final JComboBox<String> comboStatus = new JComboBox<>(new String[]{"Tersedia", "Disewa", "Perawatan"});

    private final JLabel labelAtributSatu = buatLabelForm("Kapasitas (orang)");
    private final JTextField fieldAtributSatu = new JTextField(14);

    private final JLabel labelAtributDua = buatLabelForm("Pasak lengkap (ya/tidak)");
    private final JTextField fieldAtributDua = new JTextField(14);

    private final boolean modeUbah;
    private transient AlatCamping hasilAlat;

    public DialogPerlengkapan(JFrame induk, AlatCamping dataAwal) {
        super(induk, dataAwal == null ? "Tambah Perlengkapan Camping" : "Ubah Perlengkapan Camping", true);
        this.modeUbah = (dataAwal != null);

        susunKomponen();
        pasangListener();
        sesuaikanLabelTipe();
        if (dataAwal != null) {
            isiDataAwal(dataAwal);
        }

        pack();
        setMinimumSize(new Dimension(470, getHeight()));
        setLocationRelativeTo(induk);
    }

    private void susunKomponen() {
        getContentPane().setBackground(WARNA_LATAR);
        setLayout(new BorderLayout());

        // 1. Banner Header
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(WARNA_UTAMA);
        banner.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel teksHeader = new JPanel();
        teksHeader.setLayout(new BoxLayout(teksHeader, BoxLayout.Y_AXIS));
        teksHeader.setOpaque(false);

        JLabel labelJudul = new JLabel(modeUbah ? "Ubah Data Perlengkapan" : "Tambah Perlengkapan Baru");
        labelJudul.setFont(new Font("SansSerif", Font.BOLD, 16));
        labelJudul.setForeground(Color.WHITE);

        JLabel labelSubjudul = new JLabel("Lengkapi rincian spesifikasi dan ketersediaan alat camping");
        labelSubjudul.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelSubjudul.setForeground(new Color(216, 243, 220));

        teksHeader.add(labelJudul);
        teksHeader.add(labelSubjudul);
        banner.add(teksHeader, BorderLayout.WEST);

        // 2. Form Input dengan GridBagLayout agar proporsional
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(WARNA_LATAR);
        panelForm.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

        aturGayaInput(fieldKode);
        aturGayaInput(fieldNama);
        aturGayaInput(comboTipe);
        aturGayaInput(fieldHarga);
        aturGayaInput(fieldStok);
        aturGayaInput(comboStatus);
        aturGayaInput(fieldAtributSatu);
        aturGayaInput(fieldAtributDua);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tambahBarisForm(panelForm, gbc, 0, buatLabelForm("Kode Alat"), fieldKode);
        tambahBarisForm(panelForm, gbc, 1, buatLabelForm("Nama Perlengkapan"), fieldNama);
        tambahBarisForm(panelForm, gbc, 2, buatLabelForm("Tipe Perlengkapan"), comboTipe);
        tambahBarisForm(panelForm, gbc, 3, buatLabelForm("Harga Sewa / Hari (Rp)"), fieldHarga);
        tambahBarisForm(panelForm, gbc, 4, buatLabelForm("Stok"), fieldStok);
        tambahBarisForm(panelForm, gbc, 5, buatLabelForm("Status"), comboStatus);
        tambahBarisForm(panelForm, gbc, 6, labelAtributSatu, fieldAtributSatu);
        tambahBarisForm(panelForm, gbc, 7, labelAtributDua, fieldAtributDua);

        // 3. Panel Tombol Bawah
        JButton tombolBatal = buatTombol("Batal", WARNA_NETRAL);
        JButton tombolSimpan = buatTombol("Simpan", WARNA_AKSEN_HIJAU);

        tombolSimpan.addActionListener(e -> prosesSimpan());
        tombolBatal.addActionListener(e -> {
            hasilAlat = null;
            dispose();
        });

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        panelTombol.setBackground(new Color(226, 232, 240));
        panelTombol.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(203, 213, 225)),
            BorderFactory.createEmptyBorder(2, 12, 2, 12)
        ));
        panelTombol.add(tombolBatal);
        panelTombol.add(tombolSimpan);

        add(banner, BorderLayout.NORTH);
        add(panelForm, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);
    }

    private void tambahBarisForm(JPanel panel, GridBagConstraints gbc, int baris, JLabel label, JComponent input) {
        gbc.gridy = baris;

        gbc.gridx = 0;
        gbc.weightx = 0.35;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(input, gbc);
    }

    private JLabel buatLabelForm(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(new Color(51, 65, 85));
        return label;
    }

    private void aturGayaInput(JComponent komponen) {
        komponen.setFont(new Font("SansSerif", Font.PLAIN, 13));
        komponen.setPreferredSize(new Dimension(230, 32));
    }

    private JButton buatTombol(String teks, Color warnaLatar) {
        JButton tombol = new JButton(teks);
        tombol.setBackground(warnaLatar);
        tombol.setForeground(Color.WHITE);
        tombol.setFont(new Font("SansSerif", Font.BOLD, 12));
        tombol.setFocusPainted(false);
        tombol.setContentAreaFilled(false);
        tombol.setOpaque(true);
        tombol.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    private void pasangListener() {
        comboTipe.addActionListener(e -> sesuaikanLabelTipe());
    }

    private void sesuaikanLabelTipe() {
        String tipe = (String) comboTipe.getSelectedItem();
        if ("PeralatanMasak".equals(tipe)) {
            labelAtributSatu.setText("Bahan Material");
            labelAtributDua.setText("Kebersihan terjaga (ya/tidak)");
        } else {
            labelAtributSatu.setText("Kapasitas (orang)");
            labelAtributDua.setText("Pasak lengkap (ya/tidak)");
        }
    }

    private void isiDataAwal(AlatCamping alat) {
        fieldKode.setText(alat.getKodeAlat());
        fieldKode.setEditable(false);
        fieldKode.setBackground(new Color(226, 232, 240));
        fieldNama.setText(alat.getNamaAlat());
        fieldHarga.setText(String.valueOf(alat.getHargaSewaPerHari()));
        fieldStok.setText(String.valueOf(alat.getStok()));
        comboStatus.setSelectedItem(alat.getStatus());

        if (alat instanceof Tenda tenda) {
            comboTipe.setSelectedItem("Tenda");
            sesuaikanLabelTipe();
            fieldAtributSatu.setText(String.valueOf(tenda.getKapasitasOrang()));
            fieldAtributDua.setText(tenda.isKondisiPasakLengkap() ? "ya" : "tidak");
        } else if (alat instanceof PeralatanMasak masak) {
            comboTipe.setSelectedItem("PeralatanMasak");
            sesuaikanLabelTipe();
            fieldAtributSatu.setText(masak.getBahanMaterial());
            fieldAtributDua.setText(masak.isKebersihanTerjaga() ? "ya" : "tidak");
        }
    }

    private void prosesSimpan() {
        try {
            hasilAlat = rakitAlatDariMasukan();
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Pastikan harga, stok, dan kapasitas diisi dengan angka yang valid.",
                "Format Angka Tidak Valid",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private AlatCamping rakitAlatDariMasukan() {
        String kode = fieldKode.getText().trim();
        String nama = fieldNama.getText().trim();
        double harga = Double.parseDouble(fieldHarga.getText().trim());
        int stok = Integer.parseInt(fieldStok.getText().trim());
        String status = (String) comboStatus.getSelectedItem();
        String tipe = (String) comboTipe.getSelectedItem();

        if ("PeralatanMasak".equals(tipe)) {
            String bahan = fieldAtributSatu.getText().trim();
            boolean bersih = parseYaTidak(fieldAtributDua.getText().trim());
            return new PeralatanMasak(kode, nama, harga, stok, status, bahan, bersih);
        }

        int kapasitas = Integer.parseInt(fieldAtributSatu.getText().trim());
        boolean pasakLengkap = parseYaTidak(fieldAtributDua.getText().trim());
        return new Tenda(kode, nama, harga, stok, status, kapasitas, pasakLengkap);
    }

    private boolean parseYaTidak(String nilai) {
        return "ya".equalsIgnoreCase(nilai) || "y".equalsIgnoreCase(nilai) || "true".equalsIgnoreCase(nilai);
    }

    public AlatCamping getHasilAlat() {
        return hasilAlat;
    }
}