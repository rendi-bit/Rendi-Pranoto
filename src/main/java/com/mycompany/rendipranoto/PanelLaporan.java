package com.mycompany.rendipranoto;

import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelLaporan extends JPanel {

    private static final String URL = "jdbc:mysql://localhost:3306/admin_rpl2";
    private static final String USER = "root";
    private static final String PASS = "";

    private final JTextField txtDari = new JTextField(10);
    private final JTextField txtSampai = new JTextField(10);

    private final JLabel lblPendapatan = new JLabel("Total Pendapatan: Rp 0");
    private final JLabel lblJumlah = new JLabel("Jumlah Transaksi: 0");

    private long totalPendapatanTerakhir = 0;
    private int jumlahTransaksiTerakhir = 0;

    private final DefaultTableModel modelPenjualan = buatModel(
            "ID", "Tanggal", "Total", "Bayar", "Kembali");
    private final DefaultTableModel modelTerlaris = buatModel(
            "Kode", "Nama", "Terjual", "Omzet");

    public PanelLaporan() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        setBackground(new Color(255, 248, 248));

        // ===== Filter tanggal =====
        txtDari.setText(LocalDate.now().toString());
        txtSampai.setText(LocalDate.now().toString());
        txtDari.setPreferredSize(new Dimension(110, 32));
        txtSampai.setPreferredSize(new Dimension(110, 32));

        JButton btnTampil = new JButton("Tampilkan Data");
        btnTampil.setBackground(new Color(127, 29, 29));
        btnTampil.setForeground(Color.WHITE);
        btnTampil.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JButton btnHariIni = new JButton("Hari Ini");
        btnHariIni.setBackground(new Color(254, 242, 242));
        btnHariIni.setForeground(new Color(127, 29, 29));

        JButton btnBulanIni = new JButton("Bulan Ini");
        btnBulanIni.setBackground(new Color(254, 242, 242));
        btnBulanIni.setForeground(new Color(127, 29, 29));

        JButton btnCetak = new JButton("Cetak Laporan PDF");
        btnCetak.setBackground(new Color(220, 38, 38)); // Crimson Red
        btnCetak.setForeground(Color.WHITE);
        btnCetak.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCetak.setFocusPainted(false);
        btnCetak.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnTampil.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnHariIni.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBulanIni.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnTampil.addActionListener(e -> tampilkan());
        btnHariIni.addActionListener(e -> {
            txtDari.setText(LocalDate.now().toString());
            txtSampai.setText(LocalDate.now().toString());
            tampilkan();
        });
        btnBulanIni.addActionListener(e -> {
            txtDari.setText(LocalDate.now().withDayOfMonth(1).toString());
            txtSampai.setText(LocalDate.now().toString());
            tampilkan();
        });
        btnCetak.addActionListener(e -> cetak());

        JPanel cardFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        cardFilter.setBackground(Color.WHITE);
        cardFilter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        cardFilter.add(new JLabel("Periode Dari :"));
        cardFilter.add(txtDari);
        cardFilter.add(new JLabel("Sampai :"));
        cardFilter.add(txtSampai);
        cardFilter.add(btnTampil);
        cardFilter.add(btnHariIni);
        cardFilter.add(btnBulanIni);
        cardFilter.add(btnCetak);

        // ===== Kartu Ringkasan Modern (KPI Cards) =====
        JPanel cardPendapatan = buatKpiCard("TOTAL PENDAPATAN PERIODE INI", lblPendapatan, new Color(220, 38, 38), new Color(254, 242, 242));
        JPanel cardJumlah = buatKpiCard("JUMLAH TRANSAKSI TERCATAT", lblJumlah, new Color(127, 29, 29), new Color(254, 242, 242));

        lblPendapatan.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblPendapatan.setForeground(new Color(185, 28, 28));
        lblJumlah.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJumlah.setForeground(new Color(127, 29, 29));

        JPanel ringkasan = new JPanel(new GridLayout(1, 2, 18, 0));
        ringkasan.setOpaque(false);
        ringkasan.add(cardPendapatan);
        ringkasan.add(cardJumlah);

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(cardFilter, BorderLayout.NORTH);
        atas.add(ringkasan, BorderLayout.SOUTH);

        // ===== Dua tabel =====
        JScrollPane spPenjualan = new JScrollPane(buatTabel(modelPenjualan));
        spPenjualan.setBackground(Color.WHITE);
        spPenjualan.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1),
                "Riwayat Penjualan",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(127, 29, 29)));

        JScrollPane spTerlaris = new JScrollPane(buatTabel(modelTerlaris));
        spTerlaris.setBackground(Color.WHITE);
        spTerlaris.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1),
                "Barang Terlaris (10 teratas)",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(127, 29, 29)));

        JPanel tengah = new JPanel(new GridLayout(1, 2, 14, 0));
        tengah.setOpaque(false);
        tengah.add(spPenjualan);
        tengah.add(spTerlaris);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

        // Muat ulang setiap kali menu Laporan dibuka
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                tampilkan();
            }
        });

        tampilkan();
    }

    private JPanel buatKpiCard(String judul, JLabel labelNilai, Color aksen, Color bg) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        JLabel lblJ = new JLabel(judul);
        lblJ.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblJ.setForeground(new Color(153, 27, 27));

        JPanel isi = new JPanel(new GridLayout(2, 1, 0, 4));
        isi.setOpaque(false);
        isi.add(lblJ);
        isi.add(labelNilai);

        JLabel strip = new JLabel();
        strip.setOpaque(true);
        strip.setBackground(aksen);
        strip.setPreferredSize(new Dimension(5, 0));

        card.add(strip, BorderLayout.WEST);
        card.add(isi, BorderLayout.CENTER);
        return card;
    }

    private static DefaultTableModel buatModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable buatTabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        TableCustomizer.customize(t);
        return t;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private void tampilkan() {
        LocalDate dari;
        LocalDate sampai;
        try {
            dari = LocalDate.parse(txtDari.getText().trim());
            sampai = LocalDate.parse(txtSampai.getText().trim());
        } catch (DateTimeParseException e) {
            pesan("Format tanggal harus yyyy-MM-dd, contoh: 2026-11-13");
            return;
        }
        if (dari.isAfter(sampai)) {
            pesan("Tanggal 'Dari' tidak boleh setelah tanggal 'Sampai'");
            return;
        }

        Date tglDari = Date.valueOf(dari);
        Date tglSampai = Date.valueOf(sampai);
        SimpleDateFormat fmt = new SimpleDateFormat("dd-MM-yyyy HH:mm");

        modelPenjualan.setRowCount(0);
        modelTerlaris.setRowCount(0);
        long totalPendapatan = 0;
        int jumlahTransaksi = 0;

        String sqlPenjualan = "SELECT id, tanggal, total, bayar, kembali FROM penjualan "
                + "WHERE DATE(tanggal) BETWEEN ? AND ? ORDER BY tanggal DESC";

        String sqlTerlaris = "SELECT b.kode, b.nama, SUM(d.jumlah) AS terjual, SUM(d.subtotal) AS omzet "
                + "FROM detail_penjualan d "
                + "JOIN penjualan p ON p.id = d.penjualan_id "
                + "JOIN barang b ON b.id = d.barang_id "
                + "WHERE DATE(p.tanggal) BETWEEN ? AND ? "
                + "GROUP BY b.id, b.kode, b.nama ORDER BY terjual DESC LIMIT 10";

        try (Connection c = getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(sqlPenjualan)) {
                ps.setDate(1, tglDari);
                ps.setDate(2, tglSampai);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int total = rs.getInt("total");
                        totalPendapatan += total;
                        jumlahTransaksi++;
                        modelPenjualan.addRow(new Object[]{
                            rs.getInt("id"),
                            fmt.format(rs.getTimestamp("tanggal")),
                            rupiah(total),
                            rupiah(rs.getInt("bayar")),
                            rupiah(rs.getInt("kembali"))
                        });
                    }
                }
            }

            try (PreparedStatement ps = c.prepareStatement(sqlTerlaris)) {
                ps.setDate(1, tglDari);
                ps.setDate(2, tglSampai);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelTerlaris.addRow(new Object[]{
                            rs.getString("kode"),
                            rs.getString("nama"),
                            rs.getInt("terjual"),
                            rupiah(rs.getLong("omzet"))
                        });
                    }
                }
            }
        } catch (SQLException ex) {
            pesan("Gagal memuat laporan: " + ex.getMessage());
            return;
        }

        lblPendapatan.setText("Total Pendapatan: " + rupiah(totalPendapatan));
        lblJumlah.setText("Jumlah Transaksi: " + jumlahTransaksi);
        totalPendapatanTerakhir = totalPendapatan;
        jumlahTransaksiTerakhir = jumlahTransaksi;
    }

    private void cetak() {
        String tglDari = txtDari.getText().trim();
        String tglSampai = txtSampai.getText().trim();
        try {
            LocalDate dari = LocalDate.parse(tglDari);
            LocalDate sampai = LocalDate.parse(tglSampai);
            if (dari.isAfter(sampai)) {
                pesan("Tanggal 'Dari' tidak boleh setelah tanggal 'Sampai'");
                return;
            }
        } catch (DateTimeParseException e) {
            pesan("Format tanggal harus yyyy-MM-dd, contoh: 2026-11-13");
            return;
        }

        try (Connection c = getConnection()) {
            LaporanService.cetakLaporanPenjualan(
                    c,
                    tglDari,
                    tglSampai,
                    totalPendapatanTerakhir,
                    jumlahTransaksiTerakhir,
                    this);
        } catch (SQLException ex) {
            pesan("Gagal menghubungkan ke database: " + ex.getMessage());
        }
    }

    private String rupiah(long angka) {
        return "Rp " + String.format("%,d", angka);
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}
