package com.mycompany.rendipranoto;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelTransaksi extends JPanel {

    private static final String URL = "jdbc:mysql://localhost:3306/admin_rpl2";
    private static final String USER = "root";
    private static final String PASS = "";

    private static class Item {
        int id;
        String kode;
        String nama;
        int harga;
        int stok;

        @Override
        public String toString() {
            return kode + " - " + nama + " (Harga: Rp " + String.format("%,d", harga) + " | Stok: " + stok + ")";
        }
    }

    private final JComboBox<Item> cmbBarang = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JTextField txtBayar = new JTextField(12);
    private final JLabel lblTotal = new JLabel("Rp 0");
    private final JLabel lblKembali = new JLabel("Rp 0");
    private final JLabel lblJumlahItem = new JLabel("0 Barang di Keranjang");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Kode", "Nama Produk", "Harga Satuan", "Jumlah", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public PanelTransaksi() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        setBackground(new Color(255, 248, 248));

        // ===== Panel Pilih Barang (Atas) =====
        JPanel cardPilih = new JPanel(new BorderLayout(10, 10));
        cardPilih.setBackground(Color.WHITE);
        cardPilih.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)));

        JLabel lblTitlePilih = new JLabel("Pilih Barang & Masukkan ke Keranjang Belanja");
        lblTitlePilih.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitlePilih.setForeground(new Color(127, 29, 29));

        JPanel barPilih = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        barPilih.setOpaque(false);

        JButton btnTambah = new JButton("+ Tambah ke Keranjang");
        btnTambah.setBackground(new Color(220, 38, 38)); // Crimson Red
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnTambah.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTambah.addActionListener(e -> tambahKeKeranjang());

        cmbBarang.setPreferredSize(new Dimension(380, 34));
        spnJumlah.setPreferredSize(new Dimension(80, 34));

        barPilih.add(new JLabel("Pilih Produk:"));
        barPilih.add(cmbBarang);
        barPilih.add(new JLabel("Qty/Jumlah:"));
        barPilih.add(spnJumlah);
        barPilih.add(btnTambah);

        cardPilih.add(lblTitlePilih, BorderLayout.NORTH);
        cardPilih.add(barPilih, BorderLayout.CENTER);

        // ===== Tabel Keranjang (Tengah) =====
        TableCustomizer.customize(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setMaxWidth(60);

        JScrollPane scrollKeranjang = new JScrollPane(tabel);
        scrollKeranjang.setBorder(BorderFactory.createLineBorder(new Color(254, 202, 202), 1));

        JPanel tabelWrapper = new JPanel(new BorderLayout(0, 8));
        tabelWrapper.setOpaque(false);

        JPanel infoKeranjang = new JPanel(new BorderLayout());
        infoKeranjang.setOpaque(false);
        JLabel lblHeaderTabel = new JLabel("Daftar Item Belanjaan Pelanggan");
        lblHeaderTabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHeaderTabel.setForeground(new Color(127, 29, 29));

        lblJumlahItem.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblJumlahItem.setForeground(new Color(153, 27, 27));

        infoKeranjang.add(lblHeaderTabel, BorderLayout.WEST);
        infoKeranjang.add(lblJumlahItem, BorderLayout.EAST);

        tabelWrapper.add(infoKeranjang, BorderLayout.NORTH);
        tabelWrapper.add(scrollKeranjang, BorderLayout.CENTER);

        // ===== Bagian Bawah: Checkout Card Kasir =====
        JPanel cardCheckout = new JPanel(new BorderLayout(15, 10));
        cardCheckout.setBackground(Color.WHITE);
        cardCheckout.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)));

        txtBayar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtBayar.setPreferredSize(new Dimension(160, 36));
        txtBayar.putClientProperty("JTextField.placeholderText", "Contoh: 50000");
        txtBayar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                hitungKembalian();
            }
        });

        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotal.setForeground(new Color(185, 28, 28)); // Crimson Red

        lblKembali.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblKembali.setForeground(new Color(16, 185, 129)); // Emerald Green

        JPanel kpiBayar = new JPanel(new GridLayout(1, 3, 20, 0));
        kpiBayar.setOpaque(false);

        kpiBayar.add(buatKasirWidget("TOTAL TAGIHAN", lblTotal, new Color(185, 28, 28)));
        
        // Input Bayar Widget
        JPanel widgetBayar = new JPanel(new BorderLayout(8, 4));
        widgetBayar.setOpaque(false);
        JLabel lblB = new JLabel("UANG BAYAR (RP) :");
        lblB.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblB.setForeground(new Color(127, 29, 29));
        widgetBayar.add(lblB, BorderLayout.NORTH);
        widgetBayar.add(txtBayar, BorderLayout.CENTER);
        kpiBayar.add(widgetBayar);

        kpiBayar.add(buatKasirWidget("UANG KEMBALIAN", lblKembali, new Color(16, 185, 129)));

        // Tombol Checkout
        JButton btnHapusItem = new JButton("Hapus Item Terpilih");
        btnHapusItem.setBackground(new Color(127, 29, 29));
        btnHapusItem.setForeground(Color.WHITE);
        btnHapusItem.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnSimpan = new JButton("PROSES & SIMPAN TRANSAKSI");
        btnSimpan.setBackground(new Color(220, 38, 38)); // Crimson Primary
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSimpan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSimpan.setPreferredSize(new Dimension(280, 38));

        JButton btnBatal = new JButton("Batal / Kosongkan");
        btnBatal.setBackground(new Color(254, 242, 242));
        btnBatal.setForeground(new Color(127, 29, 29));
        btnBatal.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnHapusItem.addActionListener(e -> hapusItem());
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> reset());

        JPanel tombolBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        tombolBar.setOpaque(false);
        tombolBar.add(btnHapusItem);
        tombolBar.add(btnBatal);
        tombolBar.add(btnSimpan);

        cardCheckout.add(kpiBayar, BorderLayout.CENTER);
        cardCheckout.add(tombolBar, BorderLayout.SOUTH);

        add(cardPilih, BorderLayout.NORTH);
        add(tabelWrapper, BorderLayout.CENTER);
        add(cardCheckout, BorderLayout.SOUTH);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                loadBarang();
            }
        });

        loadBarang();
    }

    private JPanel buatKasirWidget(String judul, JLabel nilai, Color aksen) {
        JPanel p = new JPanel(new BorderLayout(8, 2));
        p.setOpaque(false);
        JLabel l = new JLabel(judul);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(new Color(100, 116, 139));
        p.add(l, BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private void loadBarang() {
        cmbBarang.removeAllItems();
        String sql = "SELECT id, kode, nama, harga, stok FROM barang WHERE stok > 0 ORDER BY nama";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Item it = new Item();
                it.id = rs.getInt("id");
                it.kode = rs.getString("kode");
                it.nama = rs.getString("nama");
                it.harga = rs.getInt("harga");
                it.stok = rs.getInt("stok");
                cmbBarang.addItem(it);
            }
        } catch (SQLException ex) {
            pesan("Gagal memuat barang: " + ex.getMessage());
        }
    }

    private void tambahKeKeranjang() {
        Item it = (Item) cmbBarang.getSelectedItem();
        if (it == null) {
            pesan("Tidak ada barang yang dipilih");
            return;
        }
        int jumlah = (int) spnJumlah.getValue();

        for (int i = 0; i < model.getRowCount(); i++) {
            if ((int) model.getValueAt(i, 0) == it.id) {
                int jumlahBaru = (int) model.getValueAt(i, 4) + jumlah;
                if (jumlahBaru > it.stok) {
                    pesan("Stok tidak cukup. Sisa stok: " + it.stok);
                    return;
                }
                model.setValueAt(jumlahBaru, i, 4);
                model.setValueAt("Rp " + String.format("%,d", jumlahBaru * it.harga), i, 5);
                hitungTotal();
                return;
            }
        }

        if (jumlah > it.stok) {
            pesan("Stok tidak cukup. Sisa stok: " + it.stok);
            return;
        }
        model.addRow(new Object[]{
            it.id,
            it.kode,
            it.nama,
            "Rp " + String.format("%,d", it.harga),
            jumlah,
            "Rp " + String.format("%,d", it.harga * jumlah)
        });
        spnJumlah.setValue(1);
        hitungTotal();
    }

    private void hapusItem() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan("Pilih item di keranjang terlebih dahulu");
            return;
        }
        model.removeRow(baris);
        hitungTotal();
    }

    private int getTotal() {
        int total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            String subStr = model.getValueAt(i, 5).toString().replaceAll("[^0-9]", "");
            total += Integer.parseInt(subStr);
        }
        return total;
    }

    private void hitungTotal() {
        int tot = getTotal();
        lblTotal.setText("Rp " + String.format("%,d", tot));
        lblJumlahItem.setText(model.getRowCount() + " Macam Produk di Keranjang");
        hitungKembalian();
    }

    private void hitungKembalian() {
        try {
            int bayar = Integer.parseInt(txtBayar.getText().trim());
            int kembali = bayar - getTotal();
            if (kembali >= 0) {
                lblKembali.setText("Rp " + String.format("%,d", kembali));
                lblKembali.setForeground(new Color(16, 185, 129));
            } else {
                lblKembali.setText("Kurang: Rp " + String.format("%,d", Math.abs(kembali)));
                lblKembali.setForeground(new Color(239, 68, 68)); // Warning Red
            }
        } catch (NumberFormatException e) {
            lblKembali.setText("Rp 0");
            lblKembali.setForeground(new Color(16, 185, 129));
        }
    }

    private void simpan() {
        if (model.getRowCount() == 0) {
            pesan("Keranjang masih kosong");
            return;
        }
        int total = getTotal();
        int bayar;
        try {
            bayar = Integer.parseInt(txtBayar.getText().trim());
        } catch (NumberFormatException e) {
            pesan("Isi kolom bayar dengan angka");
            return;
        }
        if (bayar < total) {
            pesan("Uang bayar masih kurang Rp " + String.format("%,d", total - bayar));
            return;
        }

        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                int penjualanId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO penjualan (total, bayar, kembali) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, total);
                    ps.setInt(2, bayar);
                    ps.setInt(3, bayar - total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        penjualanId = keys.getInt(1);
                    }
                }

                for (int i = 0; i < model.getRowCount(); i++) {
                    int barangId = (int) model.getValueAt(i, 0);
                    String nama = model.getValueAt(i, 2).toString();
                    String hrgStr = model.getValueAt(i, 3).toString().replaceAll("[^0-9]", "");
                    int harga = Integer.parseInt(hrgStr);
                    int jumlah = (int) model.getValueAt(i, 4);
                    String subStr = model.getValueAt(i, 5).toString().replaceAll("[^0-9]", "");
                    int subtotal = Integer.parseInt(subStr);

                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO detail_penjualan (penjualan_id, barang_id, harga, jumlah, subtotal) "
                            + "VALUES (?, ?, ?, ?, ?)")) {
                        ps.setInt(1, penjualanId);
                        ps.setInt(2, barangId);
                        ps.setInt(3, harga);
                        ps.setInt(4, jumlah);
                        ps.setInt(5, subtotal);
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE barang SET stok = stok - ? WHERE id = ? AND stok >= ?")) {
                        ps.setInt(1, jumlah);
                        ps.setInt(2, barangId);
                        ps.setInt(3, jumlah);
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Stok tidak cukup untuk " + nama);
                        }
                    }
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }

            pesan("Transaksi Penjualan Berhasil Disimpan!\n\nTotal Belanja: Rp " + String.format("%,d", total)
                    + "\nUang Diterima: Rp " + String.format("%,d", bayar)
                    + "\nUang Kembalian: Rp " + String.format("%,d", bayar - total));
            reset();
        } catch (SQLException ex) {
            pesan("Transaksi gagal: " + ex.getMessage());
        }
    }

    private void reset() {
        model.setRowCount(0);
        txtBayar.setText("");
        spnJumlah.setValue(1);
        hitungTotal();
        loadBarang();
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}
