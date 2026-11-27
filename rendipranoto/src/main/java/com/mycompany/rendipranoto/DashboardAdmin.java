package com.mycompany.rendipranoto;

import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class DashboardAdmin extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final List<JButton> daftarTombolMenu = new ArrayList<>();

    // Label KPI Live di Beranda
    private final JLabel lblStatBarang = new JLabel("0 Produk");
    private final JLabel lblStatTransaksi = new JLabel("0 Transaksi");
    private final JLabel lblStatOmzet = new JLabel("Rp 0");

    public DashboardAdmin() {
        setTitle("Admin Warung - Sistem Kasir & Manajemen Toko");
        setSize(1180, 720);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ===== Sidebar Elegan (Dark Slate: #0F172A) =====
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(new Color(15, 23, 42));
        sidebar.setPreferredSize(new Dimension(240, 0));

        // Header Sidebar: Logo & Title
        JPanel headerSidebar = new JPanel(new GridLayout(2, 1, 0, 4));
        headerSidebar.setOpaque(false);
        headerSidebar.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));

        JLabel lblLogo = new JLabel("WARUNG ADMIN", SwingConstants.LEFT);
        lblLogo.setForeground(new Color(56, 189, 248)); // Sky Blue Accent
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel lblSub = new JLabel("Versi Pro Modern Desktop", SwingConstants.LEFT);
        lblSub.setForeground(new Color(148, 163, 184)); // Slate 400
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        headerSidebar.add(lblLogo);
        headerSidebar.add(lblSub);
        sidebar.add(headerSidebar, BorderLayout.NORTH);

        // List Tombol Navigasi
        JPanel menuContainer = new JPanel();
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setOpaque(false);
        menuContainer.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JButton btnDash = buatMenu("  Beranda Dashboard", "dashboard");
        JButton btnBarang = buatMenu("  Data Master Barang", "barang");
        JButton btnTrans = buatMenu("  Transaksi Kasir", "transaksi");
        JButton btnLap = buatMenu("  Laporan & Ekspor PDF", "laporan");

        menuContainer.add(btnDash);
        menuContainer.add(Box.createVerticalStrut(10));
        menuContainer.add(btnBarang);
        menuContainer.add(Box.createVerticalStrut(10));
        menuContainer.add(btnTrans);
        menuContainer.add(Box.createVerticalStrut(10));
        menuContainer.add(btnLap);

        sidebar.add(menuContainer, BorderLayout.CENTER);

        // Footer Sidebar: Logout Button
        JPanel footerSidebar = new JPanel(new BorderLayout());
        footerSidebar.setOpaque(false);
        footerSidebar.setBorder(BorderFactory.createEmptyBorder(15, 15, 20, 15));

        JButton btnLogout = new JButton("Logout Keluar");
        btnLogout.setPreferredSize(new Dimension(0, 42));
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setBackground(new Color(239, 68, 68)); // Danger Red
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> logout());
        footerSidebar.add(btnLogout, BorderLayout.CENTER);

        sidebar.add(footerSidebar, BorderLayout.SOUTH);

        // ===== Konten Utama =====
        contentPanel.setBackground(new Color(248, 250, 252));
        contentPanel.add(buatDashboardHome(), "dashboard");
        contentPanel.add(new PanelBarang(), "barang");
        contentPanel.add(new PanelTransaksi(), "transaksi");
        contentPanel.add(new PanelLaporan(), "laporan");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Aktifkan tab pertama & muat data statistik
        setMenuAktif(btnDash, "dashboard");
        muatStatistikLive();
    }

    private JButton buatMenu(String teks, String namaCard) {
        JButton b = new JButton(teks);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.setPreferredSize(new Dimension(210, 46));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        b.setBackground(new Color(30, 41, 59));
        b.setForeground(new Color(226, 232, 240));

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
        cardLayout.show(contentPanel, namaCard);

        for (JButton b : daftarTombolMenu) {
            if (b == tombol) {
                b.setBackground(new Color(37, 99, 235)); // Active Modern Blue
                b.setForeground(Color.WHITE);
                b.setFont(new Font("Segoe UI", Font.BOLD, 13));
            } else {
                b.setBackground(new Color(30, 41, 59)); // Inactive Dark Slate
                b.setForeground(new Color(203, 213, 225));
                b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            }
        }
    }

    private JPanel buatDashboardHome() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setBackground(new Color(248, 250, 252));
        p.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Header Selamat Datang
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);

        JPanel teksAtas = new JPanel(new GridLayout(2, 1, 0, 4));
        teksAtas.setOpaque(false);
        JLabel lJudul = new JLabel("Pusat Kontrol & Ikhtisar Toko");
        lJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lJudul.setForeground(new Color(15, 23, 42));

        JLabel lSub = new JLabel("Pantau ringkasan master data, penjualan, dan omzet toko secara langsung.");
        lSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lSub.setForeground(new Color(100, 116, 139));
        teksAtas.add(lJudul);
        teksAtas.add(lSub);

        JButton btnRefresh = new JButton("Perbarui Data");
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> muatStatistikLive());

        atas.add(teksAtas, BorderLayout.WEST);
        atas.add(btnRefresh, BorderLayout.EAST);

        // Section Live KPI Statistik
        lblStatBarang.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblStatBarang.setForeground(new Color(2, 132, 199));

        lblStatTransaksi.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblStatTransaksi.setForeground(new Color(16, 185, 129));

        lblStatOmzet.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblStatOmzet.setForeground(new Color(139, 92, 246));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 18, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(buatKpiWidget("TOTAL MASTER BARANG", lblStatBarang, "Jumlah ragam item aktif", new Color(2, 132, 199)));
        kpiGrid.add(buatKpiWidget("PENJUALAN TERCATAT", lblStatTransaksi, "Total seluruh nota transaksi", new Color(16, 185, 129)));
        kpiGrid.add(buatKpiWidget("TOTAL OMZET KESELURUHAN", lblStatOmzet, "Akumulasi pendapatan warung", new Color(139, 92, 246)));

        // Quick Action Cards
        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setOpaque(false);
        cards.add(buatQuickCard("Data Master Barang", "Input produk baru, atur harga jual, dan kontrol stok minimum.", new Color(59, 130, 246), () -> setMenuAktif(daftarTombolMenu.get(1), "barang")));
        cards.add(buatQuickCard("Transaksi Kasir", "Lakukan checkout keranjang belanja pelanggan dan cetak kembalian.", new Color(16, 185, 129), () -> setMenuAktif(daftarTombolMenu.get(2), "transaksi")));
        cards.add(buatQuickCard("Laporan & PDF", "Analisis 10 barang paling laku dan ekspor berkas PDF JasperReports.", new Color(139, 92, 246), () -> setMenuAktif(daftarTombolMenu.get(3), "laporan")));

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 18));
        centerPanel.setOpaque(false);
        centerPanel.add(kpiGrid);
        centerPanel.add(cards);

        p.add(atas, BorderLayout.NORTH);
        p.add(centerPanel, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatKpiWidget(String judul, JLabel lblNilai, String catatan, Color aksen) {
        JPanel card = new JPanel(new BorderLayout(12, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JLabel strip = new JLabel();
        strip.setOpaque(true);
        strip.setBackground(aksen);
        strip.setPreferredSize(new Dimension(5, 0));

        JPanel isi = new JPanel(new GridLayout(3, 1, 0, 4));
        isi.setOpaque(false);
        JLabel lJ = new JLabel(judul);
        lJ.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lJ.setForeground(new Color(100, 116, 139));

        JLabel lC = new JLabel(catatan);
        lC.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lC.setForeground(new Color(148, 163, 184));

        isi.add(lJ);
        isi.add(lblNilai);
        isi.add(lC);

        card.add(strip, BorderLayout.WEST);
        card.add(isi, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatQuickCard(String judul, String deskripsi, Color aksen, Runnable onClick) {
        JPanel c = new JPanel(new BorderLayout(10, 10));
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 6));
        info.setOpaque(false);
        JLabel lJ = new JLabel(judul);
        lJ.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lJ.setForeground(new Color(15, 23, 42));

        JLabel lD = new JLabel("<html>" + deskripsi + "</html>");
        lD.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lD.setForeground(new Color(100, 116, 139));

        info.add(lJ);
        info.add(lD);
        c.add(info, BorderLayout.CENTER);

        JButton bBuka = new JButton("Buka Layar Modul ->");
        bBuka.setFocusPainted(false);
        bBuka.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bBuka.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bBuka.addActionListener(e -> onClick.run());
        c.add(bBuka, BorderLayout.SOUTH);

        return c;
    }

    private void muatStatistikLive() {
        String url = "jdbc:mysql://localhost:3306/admin_rpl2";
        try (Connection conn = DriverManager.getConnection(url, "root", "");
             Statement stmt = conn.createStatement()) {

            // Hitung total barang
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM barang")) {
                if (rs.next()) {
                    lblStatBarang.setText(rs.getInt(1) + " Produk");
                }
            }
            // Hitung total transaksi & omzet
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*), COALESCE(SUM(total), 0) FROM penjualan")) {
                if (rs.next()) {
                    lblStatTransaksi.setText(rs.getInt(1) + " Transaksi");
                    lblStatOmzet.setText("Rp " + String.format("%,d", rs.getLong(2)));
                }
            }
        } catch (Exception ex) {
            lblStatBarang.setText("-");
            lblStatTransaksi.setText("-");
            lblStatOmzet.setText("-");
        }
    }

    private void logout() {
        int pilih = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (pilih == JOptionPane.YES_OPTION) {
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
