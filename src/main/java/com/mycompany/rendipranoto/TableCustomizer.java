package com.mycompany.rendipranoto;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class TableCustomizer {

    public static void customize(JTable table) {
        // Konfigurasi tinggi baris & font
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(224, 242, 254)); // Light Blue Selection
        table.setSelectionForeground(new Color(15, 23, 42));    // Dark Slate Text

        // Styling Header Tabel (Dark Slate Elegan)
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 36));
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setOpaque(false);
        header.setBackground(new Color(30, 41, 59)); // Slate 800
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(new Color(30, 41, 59));
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(51, 65, 85)),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));

                // Alignment untuk kolom angka/rupiah/omzet/total
                String colName = table.getColumnName(column).toLowerCase();
                if (colName.contains("total") || colName.contains("bayar") || colName.contains("kembali")
                        || colName.contains("harga") || colName.contains("omzet") || colName.contains("terjual")
                        || colName.contains("subtotal")) {
                    lbl.setHorizontalAlignment(RIGHT);
                } else if (colName.equals("id") || colName.equals("kode") || colName.contains("stok") || colName.contains("jumlah")) {
                    lbl.setHorizontalAlignment(CENTER);
                } else {
                    lbl.setHorizontalAlignment(LEFT);
                }
                return lbl;
            }
        });

        // Zebra-striping & Cell Padding untuk seluruh baris isi
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setOpaque(true);

                if (isSelected) {
                    c.setBackground(new Color(224, 242, 254)); // Selected row
                    c.setForeground(new Color(15, 23, 42));
                } else {
                    // Zebra striping selang-seling halus
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(248, 250, 252)); // Slate 50 ultra-soft
                    }
                    c.setForeground(new Color(51, 65, 85));
                }

                // Border bawah halus di tiap baris
                c.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));

                // Alignment isi sel
                String colName = table.getColumnName(column).toLowerCase();
                if (colName.contains("total") || colName.contains("bayar") || colName.contains("kembali")
                        || colName.contains("harga") || colName.contains("omzet") || colName.contains("subtotal")) {
                    c.setHorizontalAlignment(RIGHT);
                    // Warna teks aksen untuk total/omzet
                    if (!isSelected && (colName.contains("total") || colName.contains("omzet"))) {
                        c.setForeground(new Color(2, 132, 199)); // Cyan/Blue aksen
                        c.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    }
                } else if (colName.equals("id") || colName.equals("kode") || colName.contains("stok") || colName.contains("jumlah") || colName.contains("terjual")) {
                    c.setHorizontalAlignment(CENTER);
                } else {
                    c.setHorizontalAlignment(LEFT);
                }

                return c;
            }
        });
    }
}
