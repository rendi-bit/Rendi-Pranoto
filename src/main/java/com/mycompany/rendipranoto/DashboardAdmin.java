package com.mycompany.rendipranoto;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DashboardAdmin extends JFrame {

    private static final Color SIDEBAR_BG = new Color(69, 10, 10);        // Deep Maroon #450A0A
    private static final Color SIDEBAR_IDLE = new Color(92, 16, 16);      // Maroon Idle
    private static final Color SIDEBAR_HOVER = new Color(153, 27, 27);    // Crimson Hover #991B1B
    private static final Color SIDEBAR_ACTIVE = new Color(220, 38, 38);   // Vibrant Red #DC2626
    private static final Color CONTENT_BG = new Color(255, 248, 248);     // Soft Rose White
    private static final Color BORDER_ROSE = new Color(254, 202, 202);    // Rose Border #FECACA

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final List<JButton> daftarTombolMenu = new ArrayList<>();
    private JButton tombolAktif = null;

    // Top Header Bar Dinamis
    private final JLabel lblHeaderJudul = new JLabel("Beranda & Statistik Toko");
    private final JLabel lblHeaderSub = new JLabel("Ikhtisar stok, transaksi terbaru, dan omzet warung secara langsung");
    private final JLabel lblJam = new JLabel();
    private final Timer timerJam;

    // Label KPI Live di Beranda
    private final JLabel lblStatBarang = new JLabel("0 Produk");
    private final JLabel lblStatStok = new JLabel("0 Unit");
    private final JLabel lblStatTransaksi = new JLabel("0 Transaksi");
    private final JLabel lblStatOmzet = new JLabel("Rp 0");

    // Mini Tabel Dashboard (5 Transaksi Terakhir & Stok Menipis)
    private final DefaultTableModel modelTerakhir = buatModelReadOnly("ID", "Waktu", "Total", "Bayar");
    private final DefaultTableModel modelStokTipis = buatModelReadOnly("Kode", "Nama Barang", "Sisa Stok");

    public DashboardAdmin() {
        setTitle("Admin Warung - Crimson POS & Manajemen Toko");
        setSize(1220, 740);
        setMinimumSize(new Dimension(1020, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ===== Sidebar Merah Maroon Elegan =====
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(245, 0));

        // Header Sidebar: Logo & Title
        JPanel headerSidebar = new JPanel(new BorderLayout(0, 6));
        headerSidebar.setOpaque(false);
        headerSidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(127, 29, 29)),
                BorderFactory.createEmptyBorder(22, 20, 18, 20)));

        JLabel lblLogo = new JLabel("WARUNG ADMIN", SwingConstants.LEFT);
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JLabel lblSub = new JLabel("Crimson POS & Inventory");
        lblSub.setForeground(new Color(254, 202, 202));
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 3));
        brandText.setOpaque(false);
        brandText.add(lblLogo);
        brandText.add(lblSub);

        JLabel badgeRed = new JLabel(" SISTEM KASIR AKTIF ", SwingConstants.CENTER);
        badgeRed.setOpaque(true);
        badgeRed.setBackground(SIDEBAR_ACTIVE);
        badgeRed.setForeground(Color.WHITE);
        badgeRed.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badgeRed.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        headerSidebar.add(brandText, BorderLayout.CENTER);
        headerSidebar.add(badgeRed, BorderLayout.SOUTH);
        sidebar.add(headerSidebar, BorderLayout.NORTH);

        // List Tombol Navigasi
        JPanel menuContainer = new JPanel();
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setOpaque(false);
        menuContainer.setBorder(BorderFactory.createEmptyBorder(16, 14, 10, 14));

        JLabel lblMenuTitle = new JLabel("  MENU NAVIGASI");
        lblMenuTitle.setForeground(new Color(252, 165, 165));
        lblMenuTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMenuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuContainer.add(lblMenuTitle);
        menuContainer.add(Box.createVerticalStrut(10));

        JButton btnDash = buatMenu("  Beranda Dashboard", "dashboard");
        JButton btnBarang = buatMenu("  Data Master Barang", "barang");
        JButton btnTrans = buatMenu("  Transaksi Kasir", "transaksi");
        JButton btnLap = buatMenu("  Laporan & Ekspor PDF", "laporan");

        menuContainer.add(btnDash);
        menuContainer.add(Box.createVerticalStrut(8));
        menuContainer.add(btnBarang);
        menuContainer.add(Box.createVerticalStrut(8));
        menuContainer.add(btnTrans);
        menuContainer.add(Box.createVerticalStrut(8));
        menuContainer.add(btnLap);

        sidebar.add(menuContainer, BorderLayout.CENTER);

        // Footer Sidebar: Info & Logout Button
        JPanel footerSidebar = new JPanel(new BorderLayout(0, 8));
        footerSidebar.setOpaque(false);
        footerSidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(127, 29, 29)),
                BorderFactory.createEmptyBorder(14, 14, 18, 14)));

        JLabel lblDb = new JLabel("DB: admin_rpl2 (MySQL)", SwingConstants.CENTER);
        lblDb.setForeground(new Color(254, 202, 202));
        lblDb.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JButton btnLogout = new JButton("Logout Keluar");
        btnLogout.setPreferredSize(new Dimension(0, 40));
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setBackground(new Color(185, 28, 28));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnLogout.setBackground(SIDEBAR_ACTIVE);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnLogout.setBackground(new Color(185, 28, 28));
            }
        });
        btnLogout.addActionListener(e -> logout());

        footerSidebar.add(lblDb, BorderLayout.NORTH);
        footerSidebar.add(btnLogout, BorderLayout.CENTER);
        sidebar.add(footerSidebar, BorderLayout.SOUTH);

        // ===== Area Kanan: Top Header Dinamis + Konten =====
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBackground(CONTENT_BG);

        JPanel topBar = buatTopHeaderBar();

        contentPanel.setBackground(CONTENT_BG);
        contentPanel.add(buatDashboardHome(), "dashboard");
        contentPanel.add(new PanelBarang(), "barang");
        contentPanel.add(new PanelTransaksi(), "transaksi");
        contentPanel.add(new PanelLaporan(), "laporan");

        rightWrapper.add(topBar, BorderLayout.NORTH);
        rightWrapper.add(contentPanel, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(rightWrapper, BorderLayout.CENTER);

        // Jam Live Real-Time
        SimpleDateFormat fmtJam = new SimpleDateFormat("dd MMM yyyy  |  HH:mm:ss");
        lblJam.setText(fmtJam.format(new Date()));
        timerJam = new Timer(1000, e -> lblJam.setText(fmtJam.format(new Date())));
        timerJam.start();

        // Aktifkan tab pertama & muat data statistik
        setMenuAktif(btnDash, "dashboard");
        muatStatistikLive();
    }

    private JPanel buatTopHeaderBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_ROSE),
                BorderFactory.createEmptyBorder(14, 25, 14, 25)));

        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 2));
        kiri.setOpaque(false);
        lblHeaderJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeaderJudul.setForeground(new Color(127, 29, 29));
        lblHeaderSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHeaderSub.setForeground(new Color(120, 113, 108));
        kiri.add(lblHeaderJudul);
        kiri.add(lblHeaderSub);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        kanan.setOpaque(false);

        lblJam.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblJam.setForeground(new Color(153, 27, 27));
        lblJam.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_ROSE, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        lblJam.setOpaque(true);
        lblJam.setBackground(new Color(254, 242, 242));

        JLabel lblAdmin = new JLabel("Admin Online");
        lblAdmin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAdmin.setForeground(Color.WHITE);
        lblAdmin.setOpaque(true);
        lblAdmin.setBackground(SIDEBAR_ACTIVE);
        lblAdmin.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        kanan.add(lblJam);
        kanan.add(lblAdmin);

        top.add(kiri, BorderLayout.WEST);
        top.add(kanan, BorderLayout.EAST);
        return top;
    }

    private JButton buatMenu(String teks, String namaCard) {
        JButton b = new JButton(teks);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setPreferredSize(new Dimension(215, 44));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        b.setBackground(SIDEBAR_IDLE);
        b.setForeground(new Color(254, 226, 226));

        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b != tombolAktif) {
                    b.setBackground(SIDEBAR_HOVER);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (b != tombolAktif) {
                    b.setBackground(SIDEBAR_IDLE);
                }
            }
        });

        b.addActionListener(e -> {
            setMenuAktif(b, namaCard);
            if (namaCard.equals("dashboard")) {
                muatStatistikLive();
            }
        });
        daftarTombolMenu.add(b);
        return b;
    }

    private void setMenuAktif(JButton tombol, String namaCard) {
        tombolAktif = tombol;
        cardLayout.show(contentPanel, namaCard);

        switch (namaCard) {
            case "dashboard":
                lblHeaderJudul.setText("Beranda & Ikhtisar Toko");
                lblHeaderSub.setText("Ringkasan stok, aktivitas transaksi terakhir, dan total pendapatan warung");
                break;
            case "barang":
                lblHeaderJudul.setText("Data Master Barang");
                lblHeaderSub.setText("Tambah, ubah, cari cepat, dan pantau ketersediaan stok barang via Hibernate");
                break;
            case "transaksi":
                lblHeaderJudul.setText("Transaksi Kasir (POS)");
                lblHeaderSub.setText("Proses keranjang belanja pelanggan dan hitung kembalian otomatis");
                break;
            case "laporan":
                lblHeaderJudul.setText("Laporan Penjualan & PDF");
                lblHeaderSub.setText("Filter omzet harian/bulanan, barang terlaris, dan cetak PDF JasperReports");
                break;
            default:
                break;
        }

        for (JButton b : daftarTombolMenu) {
            if (b == tombol) {
                b.setBackground(SIDEBAR_ACTIVE);
                b.setForeground(Color.WHITE);
                b.setFont(new Font("Segoe UI", Font.BOLD, 13));
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, Color.WHITE),
                        BorderFactory.createEmptyBorder(0, 10, 0, 14)));
            } else {
                b.setBackground(SIDEBAR_IDLE);
                b.setForeground(new Color(254, 226, 226));
                b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                b.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            }
        }
    }

    private JPanel buatDashboardHome() {
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setBackground(CONTENT_BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Baris Kontrol Atas Dashboard
        JPanel barKontrol = new JPanel(new BorderLayout());
        barKontrol.setOpaque(false);

        JLabel lblSection = new JLabel("RINGKASAN PERFORMA WARUNG");
        lblSection.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSection.setForeground(new Color(153, 27, 27));

        JButton btnRefresh = new JButton("Perbarui Data Live");
        btnRefresh.setBackground(SIDEBAR_ACTIVE);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> muatStatistikLive());

        barKontrol.add(lblSection, BorderLayout.WEST);
        barKontrol.add(btnRefresh, BorderLayout.EAST);

        // 4 Kartu KPI Statistik Live
        lblStatBarang.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblStatBarang.setForeground(new Color(185, 28, 28));

        lblStatStok.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblStatStok.setForeground(new Color(225, 29, 72));

        lblStatTransaksi.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblStatTransaksi.setForeground(new Color(234, 88, 12));

        lblStatOmzet.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblStatOmzet.setForeground(new Color(127, 29, 29));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(buatKpiWidget("MASTER BARANG", lblStatBarang, "Ragam produk terdaftar", new Color(220, 38, 38)));
        kpiGrid.add(buatKpiWidget("TOTAL STOK UNIT", lblStatStok, "Total seluruh unit barang", new Color(225, 29, 72)));
        kpiGrid.add(buatKpiWidget("TOTAL TRANSAKSI", lblStatTransaksi, "Nota penjualan tersimpan", new Color(234, 88, 12)));
        kpiGrid.add(buatKpiWidget("TOTAL OMZET", lblStatOmzet, "Akumulasi pendapatan", new Color(127, 29, 29)));

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(barKontrol, BorderLayout.NORTH);
        atas.add(kpiGrid, BorderLayout.CENTER);

        // Bagian Tengah: 2 Kolom Kompleks (5 Transaksi Terakhir + Stok Menipis & Pintasan)
        JTable tblTerakhir = new JTable(modelTerakhir);
        TableCustomizer.customize(tblTerakhir);
        tblTerakhir.getColumnModel().getColumn(0).setMaxWidth(50);

        JPanel panelKiri = buatCardTabel("5 Transaksi Penjualan Terakhir", tblTerakhir, "Buka Semua Laporan ->",
                () -> setMenuAktif(daftarTombolMenu.get(3), "laporan"));

        JTable tblStokTipis = new JTable(modelStokTipis);
        TableCustomizer.customize(tblStokTipis);

        JPanel panelKananAtas = buatCardTabel("Peringatan Stok Menipis (<= 5 Unit)", tblStokTipis, "Kelola Stok Barang ->",
                () -> setMenuAktif(daftarTombolMenu.get(1), "barang"));

        // Quick Action Pintasan Cepat
        JPanel quickBar = new JPanel(new GridLayout(1, 3, 10, 0));
        quickBar.setOpaque(false);
        quickBar.add(buatTombolPintasan("+ Tambah Barang", new Color(185, 28, 28),
                () -> setMenuAktif(daftarTombolMenu.get(1), "barang")));
        quickBar.add(buatTombolPintasan("Buka Kasir POS", new Color(220, 38, 38),
                () -> setMenuAktif(daftarTombolMenu.get(2), "transaksi")));
        quickBar.add(buatTombolPintasan("Laporan & PDF", new Color(127, 29, 29),
                () -> setMenuAktif(daftarTombolMenu.get(3), "laporan")));

        JPanel panelKanan = new JPanel(new BorderLayout(0, 12));
        panelKanan.setOpaque(false);
        panelKanan.add(panelKananAtas, BorderLayout.CENTER);
        panelKanan.add(quickBar, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new GridLayout(1, 2, 16, 0));
        tengah.setOpaque(false);
        tengah.add(panelKiri);
        tengah.add(panelKanan);

        p.add(atas, BorderLayout.NORTH);
        p.add(tengah, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatCardTabel(String judul, JTable tabel, String teksTombol, Runnable aksi) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_ROSE, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lJ = new JLabel(judul);
        lJ.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lJ.setForeground(new Color(127, 29, 29));

        JButton btn = new JButton(teksTombol);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(new Color(185, 28, 28));
        btn.setBackground(new Color(254, 242, 242));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.addActionListener(e -> aksi.run());

        header.add(lJ, BorderLayout.WEST);
        header.add(btn, BorderLayout.EAST);

        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_ROSE, 1));

        card.add(header, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JButton buatTombolPintasan(String teks, Color warna, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setPreferredSize(new Dimension(0, 42));
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private static DefaultTableModel buatModelReadOnly(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel buatKpiWidget(String judul, JLabel lblNilai, String catatan, Color aksen) {
        JPanel card = new JPanel(new BorderLayout(12, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_ROSE, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        JLabel strip = new JLabel();
        strip.setOpaque(true);
        strip.setBackground(aksen);
        strip.setPreferredSize(new Dimension(5, 0));

        JPanel isi = new JPanel(new GridLayout(3, 1, 0, 4));
        isi.setOpaque(false);
        JLabel lJ = new JLabel(judul);
        lJ.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lJ.setForeground(new Color(153, 27, 27));

        JLabel lC = new JLabel(catatan);
        lC.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lC.setForeground(new Color(120, 113, 108));

        isi.add(lJ);
        isi.add(lblNilai);
        isi.add(lC);

        card.add(strip, BorderLayout.WEST);
        card.add(isi, BorderLayout.CENTER);
        return card;
    }

    private void muatStatistikLive() {
        String url = "jdbc:mysql://localhost:3306/admin_rpl2";
        SimpleDateFormat fmt = new SimpleDateFormat("dd-MM HH:mm");
        modelTerakhir.setRowCount(0);
        modelStokTipis.setRowCount(0);

        try (Connection conn = DriverManager.getConnection(url, "root", "");
             Statement stmt = conn.createStatement()) {

            // Hitung total barang & total stok
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*), COALESCE(SUM(stok), 0) FROM barang")) {
                if (rs.next()) {
                    lblStatBarang.setText(rs.getInt(1) + " Produk");
                    lblStatStok.setText(String.format("%,d Unit", rs.getLong(2)));
                }
            }
            // Hitung total transaksi & omzet
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*), COALESCE(SUM(total), 0) FROM penjualan")) {
                if (rs.next()) {
                    lblStatTransaksi.setText(rs.getInt(1) + " Transaksi");
                    lblStatOmzet.setText("Rp " + String.format("%,d", rs.getLong(2)));
                }
            }
            // 5 transaksi terakhir
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT id, tanggal, total, bayar FROM penjualan ORDER BY tanggal DESC LIMIT 5")) {
                while (rs.next()) {
                    modelTerakhir.addRow(new Object[]{
                        rs.getInt("id"),
                        fmt.format(rs.getTimestamp("tanggal")),
                        "Rp " + String.format("%,d", rs.getInt("total")),
                        "Rp " + String.format("%,d", rs.getInt("bayar"))
                    });
                }
            }
            // Stok menipis (<= 5)
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT kode, nama, stok FROM barang WHERE stok <= 5 ORDER BY stok ASC")) {
                while (rs.next()) {
                    modelStokTipis.addRow(new Object[]{
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getInt("stok")
                    });
                }
            }
        } catch (Exception ex) {
            lblStatBarang.setText("-");
            lblStatStok.setText("-");
            lblStatTransaksi.setText("-");
            lblStatOmzet.setText("-");
        }
    }

    private void logout() {
        int pilih = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (pilih == JOptionPane.YES_OPTION) {
            if (timerJam != null) {
                timerJam.stop();
            }
            dispose();
            JFrame f = new JFrame("Login - Admin Warung");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(new LoginFrom());
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        }
    }
}
