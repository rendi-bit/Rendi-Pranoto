package com.mycompany.rendipranoto;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;

public class PanelBarang extends JPanel {

    private final BarangDao dao = AppConfig.getContext().getBean(BarangDao.class);

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtCari = new JTextField(18);

    private final JLabel lblInfoTotal = new JLabel("Total: 0 Barang Terdaftar");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Kode", "Nama Barang", "Harga (Rp)", "Sisa Stok"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private TableRowSorter<DefaultTableModel> sorter;

    private int idTerpilih = -1;

    public PanelBarang() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        setBackground(new Color(255, 248, 248));

        // ===== Kartu Form Input (Panel Putih Beraksen Merah) =====
        JPanel formCard = new JPanel(new BorderLayout(10, 12));
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JLabel lblFormTitle = new JLabel("Form Kelola Data Barang");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblFormTitle.setForeground(new Color(127, 29, 29));

        JPanel formGrid = new JPanel(new GridLayout(2, 4, 12, 6));
        formGrid.setOpaque(false);
        formGrid.add(buatLabelField("Kode Barang"));
        formGrid.add(buatLabelField("Nama Barang"));
        formGrid.add(buatLabelField("Harga Jual (Rp)"));
        formGrid.add(buatLabelField("Jumlah Stok"));
        formGrid.add(txtKode);
        formGrid.add(txtNama);
        formGrid.add(txtHarga);
        formGrid.add(txtStok);

        txtKode.putClientProperty("JTextField.placeholderText", "Contoh: B001");
        txtNama.putClientProperty("JTextField.placeholderText", "Contoh: Kopi Susu");
        txtHarga.putClientProperty("JTextField.placeholderText", "Contoh: 15000");
        txtStok.putClientProperty("JTextField.placeholderText", "Contoh: 50");

        // ===== Tombol Aksi =====
        JButton btnTambah = new JButton("+ Tambah Produk Baru");
        btnTambah.setBackground(new Color(220, 38, 38)); // Crimson Red
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnTambah.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnUbah = new JButton("Ubah Data");
        btnUbah.setBackground(new Color(234, 88, 12)); // Coral Orange
        btnUbah.setForeground(Color.WHITE);
        btnUbah.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnUbah.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnHapus = new JButton("Hapus Data");
        btnHapus.setBackground(new Color(127, 29, 29)); // Dark Maroon
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnHapus.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnBersih = new JButton("Bersihkan Form");
        btnBersih.setBackground(new Color(254, 242, 242));
        btnBersih.setForeground(new Color(127, 29, 29));
        btnBersih.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        tombol.setOpaque(false);
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        formCard.add(lblFormTitle, BorderLayout.NORTH);
        formCard.add(formGrid, BorderLayout.CENTER);
        formCard.add(tombol, BorderLayout.SOUTH);

        // ===== Bilah Pencarian & Info Total =====
        JPanel filterBar = new JPanel(new BorderLayout(10, 0));
        filterBar.setOpaque(false);
        filterBar.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 2));

        lblInfoTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblInfoTotal.setForeground(new Color(127, 29, 29));

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBox.setOpaque(false);
        txtCari.putClientProperty("JTextField.placeholderText", "Ketik nama/kode barang...");
        txtCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterData(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterData(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterData(); }
        });

        searchBox.add(new JLabel("Pencarian Cepat :"));
        searchBox.add(txtCari);

        filterBar.add(lblInfoTotal, BorderLayout.WEST);
        filterBar.add(searchBox, BorderLayout.EAST);

        // ===== Tabel Produk =====
        TableCustomizer.customize(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(0).setMaxWidth(60);

        sorter = new TableRowSorter<>(model);
        tabel.setRowSorter(sorter);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        JScrollPane scrollTable = new JScrollPane(tabel);
        scrollTable.setBorder(BorderFactory.createLineBorder(new Color(254, 202, 202), 1));

        JPanel tabelContainer = new JPanel(new BorderLayout(0, 8));
        tabelContainer.setOpaque(false);
        tabelContainer.add(filterBar, BorderLayout.NORTH);
        tabelContainer.add(scrollTable, BorderLayout.CENTER);

        add(formCard, BorderLayout.NORTH);
        add(tabelContainer, BorderLayout.CENTER);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                loadData();
            }
        });

        loadData();
    }

    private JLabel buatLabelField(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(127, 29, 29));
        return l;
    }

    private void filterData() {
        String query = txtCari.getText().trim();
        if (query.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
        }
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            List<Barang> daftar = dao.findAll();
            for (Barang b : daftar) {
                model.addRow(new Object[]{
                    b.getId(),
                    b.getKode(),
                    b.getNama(),
                    "Rp " + String.format("%,d", b.getHarga()),
                    b.getStok()
                });
            }
            lblInfoTotal.setText("Total: " + daftar.size() + " Barang Terdaftar");
        } catch (DataAccessException ex) {
            pesan("Gagal memuat data: " + ex.getMessage());
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        int modelRow = tabel.convertRowIndexToModel(baris);
        idTerpilih = (int) model.getValueAt(modelRow, 0);
        txtKode.setText(model.getValueAt(modelRow, 1).toString());
        txtNama.setText(model.getValueAt(modelRow, 2).toString());

        String hargaStr = model.getValueAt(modelRow, 3).toString().replaceAll("[^0-9]", "");
        txtHarga.setText(hargaStr);
        txtStok.setText(model.getValueAt(modelRow, 4).toString());
    }

    private Barang bacaForm() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String harga = txtHarga.getText().trim();
        String stok = txtStok.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || harga.isEmpty() || stok.isEmpty()) {
            pesan("Semua kolom wajib diisi");
            return null;
        }
        try {
            return new Barang(idTerpilih, kode, nama,
                    Integer.parseInt(harga), Integer.parseInt(stok));
        } catch (NumberFormatException e) {
            pesan("Harga dan stok harus berupa angka");
            return null;
        }
    }

    private void tambah() {
        idTerpilih = 0; // Pastikan ID 0 untuk entitas baru di Hibernate
        Barang b = bacaForm();
        if (b == null) {
            return;
        }
        try {
            dao.save(b);
            loadData();
            bersihkan();
            pesan("Barang berhasil ditambahkan!");
        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage();
            if (msg != null && msg.toLowerCase().contains("duplicate")) {
                pesan("Kode barang '" + b.getKode() + "' sudah digunakan!");
            } else {
                pesan("Gagal menambah barang: " + (msg != null ? msg : e.toString()));
            }
        }
    }

    private void ubah() {
        if (idTerpilih <= 0) {
            pesan("Pilih barang yang ingin diubah dari tabel terlebih dahulu");
            return;
        }
        Barang b = bacaForm();
        if (b == null) {
            return;
        }
        try {
            dao.update(b);
            loadData();
            bersihkan();
            pesan("Data barang berhasil diperbarui!");
        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage();
            if (msg != null && msg.toLowerCase().contains("duplicate")) {
                pesan("Kode barang '" + b.getKode() + "' sudah digunakan!");
            } else {
                pesan("Gagal mengubah barang: " + (msg != null ? msg : e.toString()));
            }
        }
    }

    private void hapus() {
        if (idTerpilih <= 0) {
            pesan("Pilih barang yang ingin dihapus dari tabel terlebih dahulu");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus barang '" + txtNama.getText() + "'?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(idTerpilih);
            loadData();
            bersihkan();
            pesan("Barang berhasil dihapus!");
        } catch (Exception e) {
            e.printStackTrace();
            String msg = e.getMessage();
            Throwable cause = e.getCause();
            String fullErr = (msg != null ? msg : "") + " " + (cause != null && cause.getMessage() != null ? cause.getMessage() : "");
            
            if (fullErr.toLowerCase().contains("constraint") || fullErr.toLowerCase().contains("foreign key") || fullErr.toLowerCase().contains("detail_penjualan")) {
                pesan("Barang '" + txtNama.getText() + "' TIDAK BISA dihapus karena sudah pernah ada di riwayat transaksi penjualan.\n\nTips: Anda bisa mengubah nama atau menolkan stoknya saja.");
            } else {
                pesan("Gagal menghapus barang: " + (msg != null ? msg : e.toString()));
            }
        }
    }

    private void bersihkan() {
        idTerpilih = -1;
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        tabel.clearSelection();
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}
