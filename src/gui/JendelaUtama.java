package gui;
import entity.AlatCamping;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import layanan.PemantauPersewaan;
/**
 *
 * @author Maria
 */
public class JendelaUtama extends JFrame {

    private static final Color WARNA_HEADER = new Color(24, 62, 46);
    private static final Color WARNA_HEADER_BADGE = new Color(36, 84, 63);
    private static final Color WARNA_HIJAU_TOMBOL = new Color(154, 91, 37);
    private static final Color WARNA_ORANYE_TOMBOL = new Color(27, 67, 50);
    private static final Color WARNA_MERAH_TOMBOL = new Color(153, 27, 27);
    private static final Color WARNA_BIRU_TOMBOL = new Color(30, 78, 95);
    private static final Color WARNA_NETRAL_TOMBOL = new Color(68, 86, 78);
    private static final Color WARNA_LATAR = new Color(243, 245, 244);
    private static final Color WARNA_SIDEBAR = new Color(228, 234, 229);
    private static final Color WARNA_BORDER = new Color(214, 221, 217);
    private static final Color WARNA_TEKS_UTAMA = new Color(30, 41, 35);
    private static final Color WARNA_TEKS_SEKUNDER = new Color(100, 116, 108);

    private static final NumberFormat FORMAT_RUPIAH = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
    private static final File FOLDER_GAMBAR = new File("gambar_alat");

    private final transient KontrolPerlengkapan kontrol;
    private final ModelTabelPerlengkapan modelTabel = new ModelTabelPerlengkapan();
    private final JTable tabelPerlengkapan = new JTable(modelTabel);
    private final transient PemantauPersewaan pemantau;

    // Komponen Kartu Statistik
    private final JLabel nilaiKartuJenis = new JLabel("0 Kategori / Item");
    private final JLabel subKartuJenis = new JLabel("Tenda, Peralatan Masak, Pakaian");
    private final JLabel nilaiKartuStok = new JLabel("0 Unit Fisik");
    private final JLabel subKartuStok = new JLabel("Inventaris terdata di gudang");
    private final JLabel nilaiKartuSiap = new JLabel("0 Unit Tersedia");
    private final JLabel subKartuSiap = new JLabel("Status: Aman & Layak Pakai");

    // Komponen Sidebar Filter & Pencarian
    private final JTextField fieldCari = new JTextField();
    private final JComboBox<String> comboFilterKategori = new JComboBox<>(
        new String[]{"Semua Kategori", "Tenda", "PeralatanMasak", "PakaianOutdoor"}
    );
    private final JComboBox<String> comboFilterStatus = new JComboBox<>(
        new String[]{"Semua Status", "Tersedia", "Disewa", "Perawatan"}
    );

    // Komponen Panel Kanan (Preview & Detail Alat)
    private final JLabel labelJudulPreview = new JLabel("Pilih item pada tabel");
    private final JLabel labelGambarPreview = new JLabel("", SwingConstants.CENTER);
    private final JLabel valKode = new JLabel("-");
    private final JLabel valNama = new JLabel("-");
    private final JLabel valKategori = new JLabel("-");
    private final JLabel valAtribut = new JLabel("-");
    private final JLabel valTarif = new JLabel("-");
    private final JLabel valStok = new JLabel("-");
    private final JLabel valStatus = new JLabel("-");

    // Komponen Status Bar
    private final JLabel labelStatus = new JLabel("Memuat sistem...");

    public JendelaUtama(KontrolPerlengkapan kontrol) {
        super("SIPACAMP - Sistem Persewaan Perlengkapan Camping");
        this.kontrol = kontrol;
        if (!FOLDER_GAMBAR.exists()) {
            FOLDER_GAMBAR.mkdirs();
        }

        this.pemantau = new PemantauPersewaan(
            15000L,
            pesan -> SwingUtilities.invokeLater(() -> perbaruiTeksStatusBar(pesan))
        );

        susunTampilan();
        pasangEventListener();
        pemantau.mulai();
        muatDataAsync();

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1280, 740);
        setMinimumSize(new Dimension(1120, 650));
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        getContentPane().setBackground(WARNA_LATAR);
        setLayout(new BorderLayout(0, 0));

        // 1. Bagian Atas: Banner Header + 3 Kartu Statistik
        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.setOpaque(false);
        panelAtas.add(buatBannerHeader(), BorderLayout.NORTH);
        panelAtas.add(buatPanelKartuStatistik(), BorderLayout.CENTER);

        // 2. Bagian Utama: 3 Kolom (Sidebar Kiri - Tabel Tengah - Preview Kanan)
        JPanel panelUtama = new JPanel(new BorderLayout(14, 0));
        panelUtama.setOpaque(false);
        panelUtama.setBorder(BorderFactory.createEmptyBorder(4, 18, 14, 18));

        panelUtama.add(buatSidebarKiri(), BorderLayout.WEST);
        panelUtama.add(buatPanelTabelTengah(), BorderLayout.CENTER);
        panelUtama.add(buatPanelPreviewKanan(), BorderLayout.EAST);

        // 3. Bagian Bawah: Status Bar Informatif
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBackground(new Color(235, 240, 237));
        panelBawah.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, WARNA_BORDER),
            BorderFactory.createEmptyBorder(7, 18, 7, 18)
        ));
        labelStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelStatus.setForeground(WARNA_TEKS_UTAMA);
        panelBawah.add(labelStatus, BorderLayout.WEST);

        add(panelAtas, BorderLayout.NORTH);
        add(panelUtama, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }

    private JPanel buatBannerHeader() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(WARNA_HEADER);
        banner.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel panelKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        panelKiri.setOpaque(false);

        JLabel ikonLogo = new JLabel(new ImageIcon(buatIkonLogoCamping(46, 46)));
        panelKiri.add(ikonLogo);

        JPanel teksJudul = new JPanel();
        teksJudul.setLayout(new BoxLayout(teksJudul, BoxLayout.Y_AXIS));
        teksJudul.setOpaque(false);

        JLabel judul = new JLabel("SIPACAMP");
        judul.setFont(new Font("SansSerif", Font.BOLD, 24));
        judul.setForeground(Color.WHITE);

        JLabel subjudul = new JLabel("Sistem Persewaan Perlengkapan Camping");
        subjudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subjudul.setForeground(new Color(187, 224, 203));

        teksJudul.add(judul);
        teksJudul.add(subjudul);
        panelKiri.add(teksJudul);

        PanelBulat badgeInfo = new PanelBulat(12, WARNA_HEADER_BADGE, new Color(64, 118, 92));
        badgeInfo.setLayout(new BoxLayout(badgeInfo, BoxLayout.Y_AXIS));
        badgeInfo.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        JLabel lblPetugas = new JLabel("Petugas: Maria Juliati | Shift Pagi");
        lblPetugas.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPetugas.setForeground(Color.WHITE);

        badgeInfo.add(lblPetugas);
        badgeInfo.add(Box.createVerticalStrut(2));

        banner.add(panelKiri, BorderLayout.WEST);
        banner.add(badgeInfo, BorderLayout.EAST);
        return banner;
    }

    private JPanel buatPanelKartuStatistik() {
        JPanel wadah = new JPanel(new GridLayout(1, 3, 14, 0));
        wadah.setOpaque(false);
        wadah.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));

        wadah.add(buatKartuStatistik(
            "Total Jenis Alat", nilaiKartuJenis, subKartuJenis, new Color(34, 102, 68)
        ));
        wadah.add(buatKartuStatistik(
            "Total Unit Stok", nilaiKartuStok, subKartuStok, new Color(29, 98, 115)
        ));
        wadah.add(buatKartuStatistik(
            "Siap Disewakan", nilaiKartuSiap, subKartuSiap, new Color(46, 133, 85)
        ));
        return wadah;
    }

    private JPanel buatKartuStatistik(String judul, JLabel labelAngka, JLabel labelKeterangan, Color warnaGarisAtas) {
        PanelBulat kartu = new PanelBulat(14, Color.WHITE, WARNA_BORDER);
        kartu.setLayout(new BorderLayout());

        JPanel garisAksen = new JPanel();
        garisAksen.setBackground(warnaGarisAtas);
        garisAksen.setPreferredSize(new Dimension(0, 5));

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblJudul.setForeground(warnaGarisAtas);

        labelAngka.setFont(new Font("SansSerif", Font.BOLD, 21));
        labelAngka.setForeground(WARNA_TEKS_UTAMA);

        labelKeterangan.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelKeterangan.setForeground(WARNA_TEKS_SEKUNDER);

        isi.add(lblJudul);
        isi.add(Box.createVerticalStrut(4));
        isi.add(labelAngka);
        isi.add(Box.createVerticalStrut(2));
        isi.add(labelKeterangan);

        kartu.add(garisAksen, BorderLayout.NORTH);
        kartu.add(isi, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatSidebarKiri() {
        PanelBulat sidebar = new PanelBulat(14, WARNA_SIDEBAR, WARNA_BORDER);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel konten = new JPanel();
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setOpaque(false);

        JLabel judulSidebar = new JLabel("PANEL KONTROL & FILTER");
        judulSidebar.setFont(new Font("SansSerif", Font.BOLD, 12));
        judulSidebar.setForeground(WARNA_HEADER);
        judulSidebar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblCari = buatLabelKecil("Cari Perlengkapan:");
        JPanel barisCari = new JPanel(new BorderLayout(5, 0));
        barisCari.setOpaque(false);
        barisCari.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        barisCari.setAlignmentX(Component.LEFT_ALIGNMENT);

        fieldCari.setFont(new Font("SansSerif", Font.PLAIN, 12));
        fieldCari.setToolTipText("Ketik kode atau nama...");

        JPanel grupTombolCari = new JPanel(new GridLayout(1, 2, 4, 0));
        grupTombolCari.setOpaque(false);
        JButton btnCari = buatTombol("Cari", WARNA_HEADER, 11, 6, 8);
        JButton btnReset = buatTombol("Reset", WARNA_NETRAL_TOMBOL, 11, 6, 8);
        grupTombolCari.add(btnCari);
        grupTombolCari.add(btnReset);

        barisCari.add(fieldCari, BorderLayout.CENTER);
        barisCari.add(grupTombolCari, BorderLayout.EAST);

        JLabel lblKategori = buatLabelKecil("Kategori Alat:");
        comboFilterKategori.setFont(new Font("SansSerif", Font.PLAIN, 12));
        comboFilterKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        comboFilterKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblStatus = buatLabelKecil("Status Filter:");
        comboFilterStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        comboFilterStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        comboFilterStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pemisah = new JPanel();
        pemisah.setBackground(new Color(195, 206, 198));
        pemisah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        pemisah.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnTambah = buatTombolSidebar("+ Perlengkapan Baru", WARNA_HIJAU_TOMBOL);
        JButton btnUbah = buatTombolSidebar("Edit Detail Data", WARNA_ORANYE_TOMBOL);
        JButton btnHapus = buatTombolSidebar("Hapus Item", WARNA_MERAH_TOMBOL);
        JButton btnEkspor = buatTombolSidebar("Ekspor Laporan (.csv/.txt)", WARNA_BIRU_TOMBOL);
        JButton btnSegarkan = buatTombolSidebar("Segarkan Data", WARNA_NETRAL_TOMBOL);

        konten.add(judulSidebar);
        konten.add(Box.createVerticalStrut(12));
        konten.add(lblCari);
        konten.add(Box.createVerticalStrut(4));
        konten.add(barisCari);
        konten.add(Box.createVerticalStrut(10));
        konten.add(lblKategori);
        konten.add(Box.createVerticalStrut(4));
        konten.add(comboFilterKategori);
        konten.add(Box.createVerticalStrut(10));
        konten.add(lblStatus);
        konten.add(Box.createVerticalStrut(4));
        konten.add(comboFilterStatus);
        konten.add(Box.createVerticalStrut(14));
        konten.add(pemisah);
        konten.add(Box.createVerticalStrut(14));
        konten.add(btnTambah);
        konten.add(Box.createVerticalStrut(8));
        konten.add(btnUbah);
        konten.add(Box.createVerticalStrut(8));
        konten.add(btnHapus);
        konten.add(Box.createVerticalStrut(8));
        konten.add(btnEkspor);
        konten.add(Box.createVerticalStrut(8));
        konten.add(btnSegarkan);

        btnCari.addActionListener(e -> terapkanFilterDanPencarian());
        fieldCari.addActionListener(e -> terapkanFilterDanPencarian());
        btnReset.addActionListener(e -> {
            fieldCari.setText("");
            comboFilterKategori.setSelectedIndex(0);
            comboFilterStatus.setSelectedIndex(0);
            terapkanFilterDanPencarian();
        });
        comboFilterKategori.addActionListener(e -> terapkanFilterDanPencarian());
        comboFilterStatus.addActionListener(e -> terapkanFilterDanPencarian());

        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnEkspor.addActionListener(e -> aksiEksporLaporan());
        btnSegarkan.addActionListener(e -> muatDataAsync());

        sidebar.add(konten, BorderLayout.NORTH);
        return sidebar;
    }

    private JPanel buatPanelTabelTengah() {
        PanelBulat kartuTabel = new PanelBulat(14, Color.WHITE, WARNA_BORDER);
        kartuTabel.setLayout(new BorderLayout(0, 8));
        kartuTabel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel judulTabel = new JLabel("KATALOG PERLENGKAPAN CAMPING");
        judulTabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        judulTabel.setForeground(WARNA_HEADER);

        kustomisasiTabel();
        JScrollPane scroll = new JScrollPane(tabelPerlengkapan);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 230), 1));
        scroll.getViewport().setBackground(Color.WHITE);

        kartuTabel.add(judulTabel, BorderLayout.NORTH);
        kartuTabel.add(scroll, BorderLayout.CENTER);
        return kartuTabel;
    }

    private JPanel buatPanelPreviewKanan() {
        PanelBulat kartuPreview = new PanelBulat(14, Color.WHITE, WARNA_BORDER);
        kartuPreview.setPreferredSize(new Dimension(285, 0));
        kartuPreview.setLayout(new BorderLayout(0, 8));
        kartuPreview.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel bagianAtas = new JPanel();
        bagianAtas.setLayout(new BoxLayout(bagianAtas, BoxLayout.Y_AXIS));
        bagianAtas.setOpaque(false);

        JLabel judulPanel = new JLabel("PREVIEW & DETAIL ALAT");
        judulPanel.setFont(new Font("SansSerif", Font.BOLD, 12));
        judulPanel.setForeground(WARNA_HEADER);
        judulPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        labelJudulPreview.setFont(new Font("SansSerif", Font.BOLD, 13));
        labelJudulPreview.setForeground(WARNA_TEKS_UTAMA);
        labelJudulPreview.setAlignmentX(Component.LEFT_ALIGNMENT);

        PanelBulat bingkaiGambar = new PanelBulat(10, new Color(245, 248, 246), WARNA_BORDER);
        bingkaiGambar.setLayout(new BorderLayout());
        bingkaiGambar.setPreferredSize(new Dimension(250, 155));
        bingkaiGambar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));
        bingkaiGambar.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelGambarPreview.setIcon(new ImageIcon(buatIlustrasiAlat("Tenda", "TND-001", 230, 140)));
        bingkaiGambar.add(labelGambarPreview, BorderLayout.CENTER);

        bagianAtas.add(judulPanel);
        bagianAtas.add(Box.createVerticalStrut(8));
        bagianAtas.add(labelJudulPreview);
        bagianAtas.add(Box.createVerticalStrut(8));
        bagianAtas.add(bingkaiGambar);
        JPanel panelDetail = new JPanel(new GridBagLayout());
        panelDetail.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 2, 4, 4);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tambahBarisDetail(panelDetail, gbc, 0, "Kode:", valKode);
        tambahBarisDetail(panelDetail, gbc, 1, "Nama:", valNama);
        tambahBarisDetail(panelDetail, gbc, 2, "Kategori:", valKategori);
        tambahBarisDetail(panelDetail, gbc, 3, "Spesifikasi:", valAtribut);
        tambahBarisDetail(panelDetail, gbc, 4, "Tarif Sewa:", valTarif);
        tambahBarisDetail(panelDetail, gbc, 5, "Stok:", valStok);
        tambahBarisDetail(panelDetail, gbc, 6, "Status:", valStatus);

        JPanel panelTombolPreview = new JPanel(new GridLayout(1, 2, 8, 0));
        panelTombolPreview.setOpaque(false);
        JButton btnUbahFoto = buatTombol("Ubah Foto", WARNA_NETRAL_TOMBOL, 11, 7, 8);
        JButton btnCekRiwayat = buatTombol("Cek Kelayakan", WARNA_HEADER, 11, 7, 8);
        panelTombolPreview.add(btnUbahFoto);
        panelTombolPreview.add(btnCekRiwayat);

        btnUbahFoto.addActionListener(e -> aksiUbahFotoAlat());
        btnCekRiwayat.addActionListener(e -> aksiCekKelayakanTerpilih());

        kartuPreview.add(bagianAtas, BorderLayout.NORTH);
        kartuPreview.add(panelDetail, BorderLayout.CENTER);
        kartuPreview.add(panelTombolPreview, BorderLayout.SOUTH);
        return kartuPreview;
    }

    private void tambahBarisDetail(JPanel panel, GridBagConstraints gbc, int baris, String kunci, JLabel nilai) {
        gbc.gridy = baris;
        gbc.gridx = 0;
        gbc.weightx = 0.34;
        JLabel lblKunci = new JLabel(kunci);
        lblKunci.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblKunci.setForeground(WARNA_TEKS_SEKUNDER);
        panel.add(lblKunci, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.66;
        nilai.setFont(new Font("SansSerif", Font.PLAIN, 11));
        nilai.setForeground(WARNA_TEKS_UTAMA);
        panel.add(nilai, gbc);
    }

    private void kustomisasiTabel() {
        tabelPerlengkapan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelPerlengkapan.setRowHeight(36);
        tabelPerlengkapan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabelPerlengkapan.setGridColor(new Color(235, 240, 238));
        tabelPerlengkapan.setShowVerticalLines(false);
        tabelPerlengkapan.setIntercellSpacing(new Dimension(0, 1));
        tabelPerlengkapan.setSelectionBackground(new Color(214, 238, 224));
        tabelPerlengkapan.setSelectionForeground(new Color(20, 56, 39));

        int[] lebarKolom = {75, 200, 110, 95, 50, 95, 80};
        for (int i = 0; i < lebarKolom.length; i++) {
            tabelPerlengkapan.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
        }

        JTableHeader header = tabelPerlengkapan.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );
                lbl.setBackground(new Color(245, 248, 246));
                lbl.setForeground(WARNA_TEKS_UTAMA);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, WARNA_BORDER),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)
                ));
                lbl.setHorizontalAlignment(column == 1 || column == 2 ? SwingConstants.LEFT : SwingConstants.CENTER);
                return lbl;
            }
        });

        DefaultTableCellRenderer rendererUmum = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
                );
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 252, 251));
                    lbl.setForeground(WARNA_TEKS_UTAMA);
                }
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (column == 0 || column == 4 || column == 6) {
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                } else if (column == 3) {
                    lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                    lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                } else {
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                }
                if (column == 6 && value != null) {
                    boolean ya = "Ya".equalsIgnoreCase(value.toString());
                    lbl.setForeground(ya ? new Color(22, 101, 52) : new Color(153, 27, 27));
                    lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                }
                return lbl;
            }
        };

        for (int i = 0; i < tabelPerlengkapan.getColumnCount(); i++) {
            if (i == 5) {
                tabelPerlengkapan.getColumnModel().getColumn(i).setCellRenderer(new RendererBadgeStatus());
            } else {
                tabelPerlengkapan.getColumnModel().getColumn(i).setCellRenderer(rendererUmum);
            }
        }
    }

    private void pasangEventListener() {
        tabelPerlengkapan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                AlatCamping terpilih = modelTabel.ambilBaris(tabelPerlengkapan.getSelectedRow());
                tampilkanDetailPreview(terpilih);
            }
        });
    }

    private void tampilkanDetailPreview(AlatCamping alat) {
        if (alat == null) {
            labelJudulPreview.setText("Pilih item pada tabel");
            valKode.setText("-");
            valNama.setText("-");
            valKategori.setText("-");
            valAtribut.setText("-");
            valTarif.setText("-");
            valStok.setText("-");
            valStatus.setText("-");
            return;
        }

        labelJudulPreview.setText(alat.getKodeAlat() + " - " + alat.getNamaAlat());
        valKode.setText(alat.getKodeAlat());
        valNama.setText("<html><body style='width:145px'>" + alat.getNamaAlat() + "</body></html>");
        valKategori.setText(alat.getKategoriLabel());
        valAtribut.setText("<html><body style='width:145px'>" + alat.getDetailAtributKhusus() + "</body></html>");
        valTarif.setText("Rp " + FORMAT_RUPIAH.format(Math.round(alat.getHargaSewaPerHari())) + " / hari");
        valStok.setText(alat.getStok() + " Unit (" + (alat.siapDisewakan() ? "Siap Sewa" : "Tertahan") + ")");
        valStatus.setText(alat.getStatus());

        ImageIcon fotoCustom = muatFotoDariFolder(alat.getKodeAlat(), 230, 140);
        if (fotoCustom != null) {
            labelGambarPreview.setIcon(fotoCustom);
        } else {
            labelGambarPreview.setIcon(
                new ImageIcon(buatIlustrasiAlat(alat.getKategoriLabel(), alat.getKodeAlat(), 230, 140))
            );
        }
    }

    private ImageIcon muatFotoDariFolder(String kodeAlat, int lebar, int tinggi) {
        String[] ekstensi = {".png", ".jpg", ".jpeg"};
        for (String ext : ekstensi) {
            File fileFoto = new File(FOLDER_GAMBAR, kodeAlat.toUpperCase(Locale.ROOT) + ext);
            if (fileFoto.exists()) {
                try {
                    BufferedImage img = ImageIO.read(fileFoto);
                    if (img != null) {
                        Image scaled = img.getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
                        return new ImageIcon(scaled);
                    }
                } catch (IOException ignored) {
                    // Fallback ke ilustrasi vektor
                }
            }
        }
        return null;
    }

    private void aksiUbahFotoAlat() {
        AlatCamping terpilih = modelTabel.ambilBaris(tabelPerlengkapan.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih perlengkapan pada tabel terlebih dahulu.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto untuk " + terpilih.getKodeAlat());
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas Gambar (PNG, JPG)", "png", "jpg", "jpeg"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File sumber = chooser.getSelectedFile();
            File tujuan = new File(FOLDER_GAMBAR, terpilih.getKodeAlat().toUpperCase(Locale.ROOT) + ".png");
            try {
                Files.copy(sumber.toPath(), tujuan.toPath(), StandardCopyOption.REPLACE_EXISTING);
                tampilkanDetailPreview(terpilih);
                perbaruiTeksStatusBar("Foto berhasil diperbarui untuk " + terpilih.getKodeAlat());
            } catch (IOException ex) {
                tampilkanPesanGalat("Gagal menyimpan foto: " + ex.getMessage());
            }
        }
    }

    private void aksiCekKelayakanTerpilih() {
        AlatCamping terpilih = modelTabel.ambilBaris(tabelPerlengkapan.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih perlengkapan pada tabel terlebih dahulu.");
            return;
        }
        String info = "Kode: " + terpilih.getKodeAlat()
            + "\nNama: " + terpilih.getNamaAlat()
            + "\nKategori: " + terpilih.getKategoriLabel()
            + "\nSpesifikasi: " + terpilih.getDetailAtributKhusus()
            + "\nEstimasi Biaya Perawatan: Rp " + FORMAT_RUPIAH.format(Math.round(terpilih.hitungBiayaPerawatan()))
            + "\nStatus Kelayakan: " + (terpilih.siapDisewakan() ? "LAYAK & SIAP DISEWAKAN" : "BELUM SIAP DISEWAKAN");
        JOptionPane.showMessageDialog(this, info, "Pemeriksaan Kelayakan Alat", JOptionPane.INFORMATION_MESSAGE);
    }

    private void terapkanFilterDanPencarian() {
        String kataKunci = fieldCari.getText();
        String kategoriDipilih = (String) comboFilterKategori.getSelectedItem();
        String statusDipilih = (String) comboFilterStatus.getSelectedItem();

        List<AlatCamping> dasar = kontrol.cariPerlengkapan(kataKunci);
        List<AlatCamping> tersaring = new ArrayList<>();

        for (AlatCamping alat : dasar) {
            boolean cocokKategori = "Semua Kategori".equals(kategoriDipilih)
                || alat.getKategoriLabel().equalsIgnoreCase(kategoriDipilih);
            boolean cocokStatus = "Semua Status".equals(statusDipilih)
                || alat.getStatus().equalsIgnoreCase(statusDipilih);

            if (cocokKategori && cocokStatus) {
                tersaring.add(alat);
            }
        }

        modelTabel.muatData(tersaring);
        if (!tersaring.isEmpty()) {
            tabelPerlengkapan.setRowSelectionInterval(0, 0);
        } else {
            tampilkanDetailPreview(null);
        }
    }

    private void perbaruiKartuDanStatus() {
        List<AlatCamping> semua = kontrol.daftarTerurut();
        int totalJenis = semua.size();
        int totalUnitStok = 0;
        int unitSiap = 0;

        for (AlatCamping alat : semua) {
            totalUnitStok += alat.getStok();
            if (alat.siapDisewakan()) {
                unitSiap += alat.getStok();
            }
        }

        nilaiKartuJenis.setText(totalJenis + " Kategori / Item");
        nilaiKartuStok.setText(totalUnitStok + " Unit Fisik");
        nilaiKartuSiap.setText(unitSiap + " Unit Tersedia");

        terapkanFilterDanPencarian();
        perbaruiTeksStatusBar("Pemantauan berkala aktif");
    }

    private void perbaruiTeksStatusBar(String prefix) {
        String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id", "ID")));
        labelStatus.setText(
            prefix + "  •  Database: MySQL (XAMPP)  •  Total: " + kontrol.totalItem()
            + " Item (" + kontrol.totalSiapDisewakan() + " Siap)  •  " + tanggal
        );
    }

    private void muatDataAsync() {
        labelStatus.setText("Memuat data perlengkapan dari MySQL...");
        new SwingWorker<List<AlatCamping>, Void>() {
            @Override
            protected List<AlatCamping> doInBackground() throws Exception {
                kontrol.muatDariBasisData();
                return kontrol.daftarTerurut();
            }

            @Override
            protected void done() {
                try {
                    get();
                    perbaruiKartuDanStatus();
                } catch (Exception ex) {
                    tampilkanPesanGalat("Gagal memuat data: " + ambilPesanAsli(ex));
                }
            }
        }.execute();
    }

    private void aksiTambah() {
        DialogPerlengkapan dialog = new DialogPerlengkapan(this, null);
        dialog.setVisible(true);
        AlatCamping alatBaru = dialog.getHasilAlat();
        if (alatBaru != null) {
            jalankanSimpanAsync(alatBaru, true);
        }
    }

    private void aksiUbah() {
        AlatCamping terpilih = modelTabel.ambilBaris(tabelPerlengkapan.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris perlengkapan terlebih dahulu.");
            return;
        }
        DialogPerlengkapan dialog = new DialogPerlengkapan(this, terpilih);
        dialog.setVisible(true);
        AlatCamping alatDiubah = dialog.getHasilAlat();
        if (alatDiubah != null) {
            jalankanSimpanAsync(alatDiubah, false);
        }
    }

    private void aksiHapus() {
        AlatCamping terpilih = modelTabel.ambilBaris(tabelPerlengkapan.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris perlengkapan terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Hapus perlengkapan dengan kode " + terpilih.getKodeAlat() + " (" + terpilih.getNamaAlat() + ")?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            jalankanHapusAsync(terpilih);
        }
    }

    private void aksiEksporLaporan() {
        List<AlatCamping> data = modelTabel.semuaBaris();
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.");
            return;
        }
        File fileCsv = new File("laporan_katalog_sipacamp.csv");
        File fileTxt = new File("laporan_katalog_sipacamp.txt");

        try (
            PrintWriter pwCsv = new PrintWriter(new FileWriter(fileCsv, StandardCharsets.UTF_8));
            PrintWriter pwTxt = new PrintWriter(new FileWriter(fileTxt, StandardCharsets.UTF_8))
        ) {
            pwCsv.println("Kode,Nama Perlengkapan,Kategori,Tarif Per Hari,Stok,Status,Siap Disewakan,Spesifikasi");
            pwTxt.println("==========================================================================");
            pwTxt.println("              LAPORAN INVENTARIS PERLENGKAPAN CAMPING SIPACAMP            ");
            pwTxt.println("==========================================================================");

            for (AlatCamping alat : data) {
                pwCsv.printf(
                    "%s,\"%s\",%s,%.0f,%d,%s,%s,\"%s\"%n",
                    alat.getKodeAlat(),
                    alat.getNamaAlat(),
                    alat.getKategoriLabel(),
                    alat.getHargaSewaPerHari(),
                    alat.getStok(),
                    alat.getStatus(),
                    alat.siapDisewakan() ? "Ya" : "Tidak",
                    alat.getDetailAtributKhusus()
                );
                pwTxt.println(alat.laporanRingkas() + " | " + alat.getDetailAtributKhusus());
            }

            JOptionPane.showMessageDialog(
                this,
                "Laporan berhasil diekspor ke:\n1. " + fileCsv.getAbsolutePath()
                + "\n2. " + fileTxt.getAbsolutePath(),
                "Ekspor Laporan Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );
            perbaruiTeksStatusBar("Ekspor laporan CSV & TXT selesai");
        } catch (IOException ex) {
            tampilkanPesanGalat("Gagal mengekspor laporan: " + ex.getMessage());
        }
    }

    private void jalankanSimpanAsync(AlatCamping alat, boolean tambahBaru) {
        labelStatus.setText("Menyimpan perubahan ke basis data...");
        new SwingWorker<List<AlatCamping>, Void>() {
            @Override
            protected List<AlatCamping> doInBackground() throws Exception {
                if (tambahBaru) {
                    kontrol.tambahPerlengkapan(alat);
                } else {
                    kontrol.perbaruiPerlengkapan(alat);
                }
                return kontrol.daftarTerurut();
            }

            @Override
            protected void done() {
                try {
                    get();
                    perbaruiKartuDanStatus();
                } catch (Exception ex) {
                    tampilkanPesanGalat("Gagal menyimpan data: " + ambilPesanAsli(ex));
                }
            }
        }.execute();
    }

    private void jalankanHapusAsync(AlatCamping alat) {
        labelStatus.setText("Menghapus item dari basis data...");
        new SwingWorker<List<AlatCamping>, Void>() {
            @Override
            protected List<AlatCamping> doInBackground() throws Exception {
                kontrol.hapusPerlengkapan(alat);
                return kontrol.daftarTerurut();
            }

            @Override
            protected void done() {
                try {
                    get();
                    perbaruiKartuDanStatus();
                } catch (Exception ex) {
                    tampilkanPesanGalat("Gagal menghapus data: " + ambilPesanAsli(ex));
                }
            }
        }.execute();
    }

    private JLabel buatLabelKecil(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(WARNA_TEKS_UTAMA);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton buatTombolSidebar(String teks, Color warna) {
        JButton btn = buatTombol(teks, warna, 12, 9, 12);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private JButton buatTombol(String teks, Color warna, int ukuranFont, int padV, int padH) {
        JButton tombol = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? warna.darker() : warna);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tombol.setForeground(Color.WHITE);
        tombol.setFont(new Font("SansSerif", Font.BOLD, ukuranFont));
        tombol.setFocusPainted(false);
        tombol.setContentAreaFilled(false);
        tombol.setBorderPainted(false);
        tombol.setOpaque(false);
        tombol.setBorder(BorderFactory.createEmptyBorder(padV, padH, padV, padH));
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    private BufferedImage buatIlustrasiAlat(String kategori, String kode, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(224, 238, 229));
        g2.fillRoundRect(0, 0, w, h, 14, 14);

        g2.setColor(new Color(163, 198, 177));
        g2.fillOval(-20, h - 55, w + 40, 80);
        g2.setColor(new Color(95, 143, 114));
        g2.fillRect(0, h - 26, w, 26);

        int cx = w / 2;
        int cy = h / 2;

        if ("PakaianOutdoor".equalsIgnoreCase(kategori)) {
            g2.setColor(new Color(34, 76, 58));
            int[] xJaket = {cx - 38, cx - 22, cx + 22, cx + 38, cx + 28, cx + 22, cx - 22, cx - 28};
            int[] yJaket = {cy - 18, cy - 36, cy - 36, cy - 18, cy + 16, cy + 34, cy + 34, cy + 16};
            g2.fillPolygon(xJaket, yJaket, xJaket.length);
            g2.setColor(new Color(217, 130, 32));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(cx, cy - 35, cx, cy + 33);
        } else if ("PeralatanMasak".equalsIgnoreCase(kategori)) {
            g2.setColor(new Color(71, 85, 105));
            g2.fillRoundRect(cx - 32, cy - 10, 64, 30, 8, 8);
            g2.setColor(new Color(217, 130, 32));
            g2.fillOval(cx - 16, cy - 22, 32, 14);
            g2.setColor(new Color(30, 41, 59));
            g2.setStroke(new BasicStroke(3f));
            g2.drawLine(cx + 32, cy, cx + 52, cy - 6);
        } else {
            g2.setColor(new Color(39, 118, 76));
            int[] xTenda = {cx - 52, cx, cx + 52};
            int[] yTenda = {cy + 32, cy - 34, cy + 32};
            g2.fillPolygon(xTenda, yTenda, 3);
            g2.setColor(new Color(24, 62, 46));
            int[] xPintu = {cx - 16, cx, cx + 16};
            int[] yPintu = {cy + 32, cy - 4, cy + 32};
            g2.fillPolygon(xPintu, yPintu, 3);
        }

        g2.setColor(new Color(24, 62, 46));
        g2.fillRoundRect(10, 10, 64, 20, 8, 8);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString(kode, 18, 24);

        g2.dispose();
        return img;
    }

    private String ambilPesanAsli(Exception ex) {
        if (ex instanceof ExecutionException && ex.getCause() != null) {
            return ex.getCause().getMessage();
        }
        return ex.getMessage();
    }

    private void tampilkanPesanGalat(String pesan) {
        labelStatus.setText(pesan);
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void dispose() {
        pemantau.hentikan();
        super.dispose();
    }

    private static class PanelBulat extends JPanel {
        private final int radius;
        private final Color warnaLatar;
        private final Color warnaGaris;

        PanelBulat(int radius, Color warnaLatar, Color warnaGaris) {
            this.radius = radius;
            this.warnaLatar = warnaLatar;
            this.warnaGaris = warnaGaris;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warnaLatar);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.setColor(warnaGaris);
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RendererBadgeStatus extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String teks = value == null ? "" : value.toString().trim();
            JPanel wadah = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
            wadah.setBackground(
                isSelected ? new Color(214, 238, 224) : (row % 2 == 0 ? Color.WHITE : new Color(250, 252, 251))
            );

            Color latarBadge;
            Color teksBadge;
            if ("Tersedia".equalsIgnoreCase(teks)) {
                latarBadge = new Color(220, 252, 231);
                teksBadge = new Color(22, 101, 52);
            } else if ("Disewa".equalsIgnoreCase(teks)) {
                latarBadge = new Color(254, 243, 199);
                teksBadge = new Color(180, 83, 9);
            } else {
                latarBadge = new Color(254, 226, 226);
                teksBadge = new Color(185, 28, 28);
            }

            JLabel pil = new JLabel(teks, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(latarBadge);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pil.setFont(new Font("SansSerif", Font.BOLD, 11));
            pil.setForeground(teksBadge);
            pil.setPreferredSize(new Dimension(78, 22));
            wadah.add(pil);
            return wadah;
        }
    }

    private BufferedImage buatIkonLogoCamping(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(45, 106, 79));
        g2.fillRoundRect(0, 0, w, h, 12, 12);

        g2.setColor(new Color(187, 247, 208));
        int[] xGunung = {6, 18, 30};
        int[] yGunung = {34, 12, 34};
        g2.fillPolygon(xGunung, yGunung, 3);

        g2.setColor(Color.WHITE);
        int[] xTenda = {14, 28, 42};
        int[] yTenda = {36, 16, 36};
        g2.fillPolygon(xTenda, yTenda, 3);

        g2.setColor(WARNA_HEADER);
        int[] xPintu = {24, 28, 32};
        int[] yPintu = {36, 25, 36};
        g2.fillPolygon(xPintu, yPintu, 3);

        g2.dispose();
        return img;
    }
}