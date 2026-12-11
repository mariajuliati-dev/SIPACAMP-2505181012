package gui;

import entity.AlatCamping;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import layanan.PemantauPersewaan;

/**
 * Jendela utama View pada arsitektur MVC SIPACAMP yang menampilkan katalog
 * perlengkapan camping dan menghubungkan aksi pengguna ke KontrolPerlengkapan.
 *
 * @author Maria
 */
public class JendelaUtama extends JFrame {

    // Palet warna tema Outdoor / Camping
    private static final Color WARNA_UTAMA = new Color(27, 67, 50);        // Hijau hutan tua (#1B4332)
    private static final Color WARNA_AKSEN_HIJAU = new Color(45, 106, 79); // Hijau emerald (#2D6A4F)
    private static final Color WARNA_UBAH = new Color(217, 119, 6);        // Amber hangat (#D97706)
    private static final Color WARNA_HAPUS = new Color(220, 38, 38);       // Merah bata (#DC2626)
    private static final Color WARNA_NETRAL = new Color(71, 85, 105);      // Abu-abu gelap (#475569)
    private static final Color WARNA_LATAR = new Color(248, 250, 252);     // Putih lembut (#F8FAFC)
    private static final Color WARNA_BARIS_GENAP = new Color(241, 245, 249);

    private final transient KontrolPerlengkapan kontrol;
    private final ModelTabelPerlengkapan modelTabel = new ModelTabelPerlengkapan();
    private final JTable tabelPerlengkapan = new JTable(modelTabel);
    private final JTextField fieldCari = new JTextField(20);
    private final JLabel labelStatus = new JLabel("Siap.");
    private final transient PemantauPersewaan pemantau;

    public JendelaUtama(KontrolPerlengkapan kontrol) {
        super("SIPACAMP - Sistem Persewaan Perlengkapan Camping");
        this.kontrol = kontrol;
        this.pemantau = new PemantauPersewaan(
            15000L,
            pesan -> SwingUtilities.invokeLater(() -> labelStatus.setText(pesan))
        );

        susunTampilan();
        pemantau.mulai();
        muatDataAsync();

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 580);
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        getContentPane().setBackground(WARNA_LATAR);
        setLayout(new BorderLayout(0, 0));

        // 1. Bagian Header (Banner Judul + Toolbar Aksi)
        JPanel panelBagianAtas = new JPanel(new BorderLayout());
        panelBagianAtas.add(buatBannerHeader(), BorderLayout.NORTH);
        panelBagianAtas.add(buatToolbarAksi(), BorderLayout.CENTER);

        // 2. Bagian Tengah (Tabel Katalog dengan Margin Lega)
        kustomisasiTabel();
        JScrollPane scrollTabel = new JScrollPane(tabelPerlengkapan);
        scrollTabel.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1));
        scrollTabel.getViewport().setBackground(Color.WHITE);

        JPanel panelTengah = new JPanel(new BorderLayout());
        panelTengah.setBackground(WARNA_LATAR);
        panelTengah.setBorder(BorderFactory.createEmptyBorder(6, 18, 10, 18));
        panelTengah.add(scrollTabel, BorderLayout.CENTER);

        // 3. Bagian Bawah (Status Bar)
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBackground(new Color(226, 232, 240));
        panelBawah.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(203, 213, 225)),
            BorderFactory.createEmptyBorder(7, 18, 7, 18)
        ));
        labelStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelStatus.setForeground(new Color(30, 41, 59));
        panelBawah.add(labelStatus, BorderLayout.WEST);

        add(panelBagianAtas, BorderLayout.NORTH);
        add(panelTengah, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }

    private JPanel buatBannerHeader() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(WARNA_UTAMA);
        banner.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel teksHeader = new JPanel();
        teksHeader.setLayout(new BoxLayout(teksHeader, BoxLayout.Y_AXIS));
        teksHeader.setOpaque(false);

        JLabel labelJudul = new JLabel("SIPACAMP");
        labelJudul.setFont(new Font("SansSerif", Font.BOLD, 20));
        labelJudul.setForeground(Color.WHITE);

        JLabel labelSubjudul = new JLabel("Sistem Informasi Manajemen & Persewaan Perlengkapan Camping");
        labelSubjudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labelSubjudul.setForeground(new Color(216, 243, 220));

        teksHeader.add(labelJudul);
        teksHeader.add(labelSubjudul);
        banner.add(teksHeader, BorderLayout.WEST);

        return banner;
    }

    private JPanel buatToolbarAksi() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        toolbar.setBackground(WARNA_LATAR);
        toolbar.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));

        JLabel labelCari = new JLabel("Cari Alat:");
        labelCari.setFont(new Font("SansSerif", Font.BOLD, 12));
        labelCari.setForeground(new Color(51, 65, 85));

        fieldCari.setPreferredSize(new Dimension(200, 32));
        fieldCari.setFont(new Font("SansSerif", Font.PLAIN, 13));
        fieldCari.setToolTipText("Ketik kode atau nama perlengkapan...");

        JButton tombolCari = buatTombol("Cari", WARNA_NETRAL);
        JButton tombolTambah = buatTombol("+ Tambah", WARNA_AKSEN_HIJAU);
        JButton tombolUbah = buatTombol("Ubah", WARNA_UBAH);
        JButton tombolHapus = buatTombol("Hapus", WARNA_HAPUS);
        JButton tombolMuatUlang = buatTombol("Muat Ulang", WARNA_NETRAL);

        toolbar.add(labelCari);
        toolbar.add(fieldCari);
        toolbar.add(tombolCari);
        toolbar.add(tombolTambah);
        toolbar.add(tombolUbah);
        toolbar.add(tombolHapus);
        toolbar.add(tombolMuatUlang);

        // Hubungkan aksi tombol
        tombolCari.addActionListener(e -> aksiCari());
        fieldCari.addActionListener(e -> aksiCari());
        tombolTambah.addActionListener(e -> aksiTambah());
        tombolUbah.addActionListener(e -> aksiUbah());
        tombolHapus.addActionListener(e -> aksiHapus());
        tombolMuatUlang.addActionListener(e -> muatDataAsync());

        return toolbar;
    }

    private JButton buatTombol(String teks, Color warnaLatar) {
        JButton tombol = new JButton(teks);
        tombol.setBackground(warnaLatar);
        tombol.setForeground(Color.WHITE);
        tombol.setFont(new Font("SansSerif", Font.BOLD, 12));
        tombol.setFocusPainted(false);
        tombol.setContentAreaFilled(false);
        tombol.setOpaque(true);
        tombol.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    private void kustomisasiTabel() {
        tabelPerlengkapan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelPerlengkapan.setRowHeight(30);
        tabelPerlengkapan.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabelPerlengkapan.setGridColor(new Color(226, 232, 240));
        tabelPerlengkapan.setShowVerticalLines(false);
        tabelPerlengkapan.setIntercellSpacing(new Dimension(0, 1));
        tabelPerlengkapan.setSelectionBackground(new Color(209, 250, 229));
        tabelPerlengkapan.setSelectionForeground(new Color(6, 78, 59));

        // Styling Header Tabel agar warna hijau hutan tampil di Nimbus
        JTableHeader header = tabelPerlengkapan.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 34));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(WARNA_UTAMA);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(45, 106, 79)));
                return lbl;
            }
        });

        // Renderer khusus untuk baris belang-seling & warna status
        DefaultTableCellRenderer rendererKustom = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : WARNA_BARIS_GENAP);
                    c.setForeground(new Color(30, 41, 59));
                }

                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

                // Perataan kolom: Kode (0), Stok (4), Status (5), Siap Disewakan (6) rata tengah
                if (column == 0 || column == 4 || column == 5 || column == 6) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else if (column == 3) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                // Pewarnaan teks status agar mudah dibaca
                if (!isSelected && value != null) {
                    String teks = value.toString().trim();
                    if (teks.equalsIgnoreCase("Tersedia") || teks.equalsIgnoreCase("Ya")) {
                        c.setForeground(new Color(21, 128, 61));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (teks.equalsIgnoreCase("Disewa")) {
                        c.setForeground(new Color(180, 83, 9));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (teks.equalsIgnoreCase("Perawatan") || teks.equalsIgnoreCase("Tidak")) {
                        c.setForeground(new Color(185, 28, 28));
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                }
                return c;
            }
        };

        for (int i = 0; i < tabelPerlengkapan.getColumnCount(); i++) {
            tabelPerlengkapan.getColumnModel().getColumn(i).setCellRenderer(rendererKustom);
        }
    }

    private void muatDataAsync() {
        labelStatus.setText("Memuat data perlengkapan...");
        new SwingWorker<List<AlatCamping>, Void>() {
            @Override
            protected List<AlatCamping> doInBackground() throws Exception {
                kontrol.muatDariBasisData();
                return kontrol.daftarTerurut();
            }

            @Override
            protected void done() {
                try {
                    modelTabel.muatData(get());
                    perbaruiRingkasanStatus();
                } catch (Exception ex) {
                    tampilkanPesanGalat("Gagal memuat data: " + ambilPesanAsli(ex));
                }
            }
        }.execute();
    }

    private void aksiCari() {
        modelTabel.muatData(kontrol.cariPerlengkapan(fieldCari.getText()));
    }

    private void aksiTambah() {
        DialogPerlengkapan dialog = new DialogPerlengkapan(this, null);
        dialog.setVisible(true);
        AlatCamping alatBaru = dialog.getHasilAlat();
        if (alatBaru == null) {
            return;
        }
        jalankanSimpanAsync(alatBaru, true);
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
        if (alatDiubah == null) {
            return;
        }
        jalankanSimpanAsync(alatDiubah, false);
    }

    private void aksiHapus() {
        AlatCamping terpilih = modelTabel.ambilBaris(tabelPerlengkapan.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris perlengkapan terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Hapus perlengkapan dengan kode " + terpilih.getKodeAlat() + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        jalankanHapusAsync(terpilih);
    }

    private void jalankanSimpanAsync(AlatCamping alat, boolean tambahBaru) {
        labelStatus.setText("Menyimpan data ke basis data...");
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
                    modelTabel.muatData(get());
                    perbaruiRingkasanStatus();
                } catch (Exception ex) {
                    tampilkanPesanGalat("Gagal menyimpan data: " + ambilPesanAsli(ex));
                }
            }
        }.execute();
    }

    private void jalankanHapusAsync(AlatCamping alat) {
        labelStatus.setText("Menghapus data dari basis data...");
        new SwingWorker<List<AlatCamping>, Void>() {
            @Override
            protected List<AlatCamping> doInBackground() throws Exception {
                kontrol.hapusPerlengkapan(alat);
                return kontrol.daftarTerurut();
            }

            @Override
            protected void done() {
                try {
                    modelTabel.muatData(get());
                    perbaruiRingkasanStatus();
                } catch (Exception ex) {
                    tampilkanPesanGalat("Gagal menghapus data: " + ambilPesanAsli(ex));
                }
            }
        }.execute();
    }

    private void perbaruiRingkasanStatus() {
        labelStatus.setText(
            "Total item: " + kontrol.totalItem() + " | Siap disewakan: " + kontrol.totalSiapDisewakan()
        );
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
}