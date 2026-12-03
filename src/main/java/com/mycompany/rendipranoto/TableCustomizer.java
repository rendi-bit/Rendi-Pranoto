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
        table.setSelectionBackground(new Color(254, 226, 226)); // Soft Rose Selection
        table.setSelectionForeground(new Color(69, 10, 10));    // Deep Maroon Text

        // Styling Header Tabel (Deep Crimson Elegan)
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 36));
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setOpaque(false);
        header.setBackground(new Color(127, 29, 29)); // Crimson 900
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(new Color(127, 29, 29)); // Crimson 900
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(220, 38, 38)),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));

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
                c.setFont(new Font("Segoe UI", Font.PLAIN, 13));

                if (isSelected) {
                    c.setBackground(new Color(254, 226, 226)); // Rose 100
                    c.setForeground(new Color(69, 10, 10));
                } else {
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(255, 245, 245)); // Rose ultra-soft
                    }
                    c.setForeground(new Color(55, 48, 48));
                }

                // Border bawah halus di tiap baris
                c.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(254, 226, 226)),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));

                String colName = table.getColumnName(column).toLowerCase();
                if (colName.contains("total") || colName.contains("bayar") || colName.contains("kembali")
                        || colName.contains("harga") || colName.contains("omzet") || colName.contains("subtotal")) {
                    c.setHorizontalAlignment(RIGHT);
                    if (!isSelected && (colName.contains("total") || colName.contains("omzet") || colName.contains("subtotal"))) {
                        c.setForeground(new Color(185, 28, 28)); // Crimson 700 aksen
                        c.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    }
                } else if (colName.equals("id") || colName.equals("kode") || colName.contains("stok") || colName.contains("jumlah") || colName.contains("terjual")) {
                    c.setHorizontalAlignment(CENTER);
                    if (!isSelected && colName.contains("stok") && value != null) {
                        try {
                            int stokVal = Integer.parseInt(value.toString().replaceAll("[^0-9-]", ""));
                            if (stokVal <= 5) {
                                c.setForeground(new Color(220, 38, 38));
                                c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                } else {
                    c.setHorizontalAlignment(LEFT);
                }

                return c;
            }
        });
    }
}
