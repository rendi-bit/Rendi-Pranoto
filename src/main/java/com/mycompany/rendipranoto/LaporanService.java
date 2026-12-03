package com.mycompany.rendipranoto;

import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

public class LaporanService {

    public static void cetakLaporanPenjualan(
            Connection conn,
            String tglDari,
            String tglSampai,
            long totalPendapatan,
            int jumlahTransaksi,
            java.awt.Component parent) {

        try {
            JasperReport jasperReport = null;

            // 1. Coba load file .jasper yang sudah terkompilasi
            InputStream jasperStream = LaporanService.class.getResourceAsStream("/reports/Laporan_Penjualan.jasper");
            if (jasperStream == null) {
                File f = new File("src/main/resources/reports/Laporan_Penjualan.jasper");
                if (f.exists()) {
                    jasperStream = new java.io.FileInputStream(f);
                }
            }

            if (jasperStream != null) {
                jasperReport = (JasperReport) JRLoader.loadObject(jasperStream);
            } else {
                // 2. Fallback kompilasi langsung dari .jrxml
                InputStream jrxmlStream = LaporanService.class.getResourceAsStream("/reports/Laporan_Penjualan.jrxml");
                if (jrxmlStream == null) {
                    File f = new File("src/main/resources/reports/Laporan_Penjualan.jrxml");
                    if (f.exists()) {
                        jrxmlStream = new java.io.FileInputStream(f);
                    }
                }
                if (jrxmlStream == null) {
                    JOptionPane.showMessageDialog(parent,
                            "File laporan Laporan_Penjualan.jrxml atau Laporan_Penjualan.jasper tidak ditemukan!",
                            "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                jasperReport = JasperCompileManager.compileReport(jrxmlStream);
            }

            // Set parameter laporan
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
            String tglCetak = sdf.format(new Date());

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("TGL_DARI", tglDari);
            parameters.put("TGL_SAMPAI", tglSampai);
            parameters.put("TOTAL_PENDAPATAN", "Rp " + String.format("%,d", totalPendapatan));
            parameters.put("JUMLAH_TRANSAKSI", String.valueOf(jumlahTransaksi));
            parameters.put("TGL_CETAK", tglCetak);

            // Isi laporan dengan koneksi database
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, conn);

            if (jasperPrint.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(parent,
                        "Tidak ada data transaksi pada periode " + tglDari + " s/d " + tglSampai,
                        "Informasi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Pilihan Preview atau Simpan PDF
            Object[] options = {"Preview Laporan", "Simpan PDF Langsung", "Batal"};
            int pilihan = JOptionPane.showOptionDialog(parent,
                    "Laporan berhasil dibuat. Pilih tindakan:",
                    "Cetak Laporan Penjualan",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (pilihan == 0) {
                // Tampilkan window preview
                JasperViewer viewer = new JasperViewer(jasperPrint, false);
                viewer.setTitle("Preview Laporan Penjualan (" + tglDari + " s/d " + tglSampai + ")");
                viewer.setLocationRelativeTo(parent);
                viewer.setVisible(true);
            } else if (pilihan == 1) {
                // Simpan langsung ke berkas PDF
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Simpan Laporan Penjualan sebagai PDF");
                fileChooser.setSelectedFile(new File("Laporan_Penjualan_" + tglDari + "_sd_" + tglSampai + ".pdf"));
                fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Documents (*.pdf)", "pdf"));

                int userSelection = fileChooser.showSaveDialog(parent);
                if (userSelection == JFileChooser.APPROVE_OPTION) {
                    File fileToSave = fileChooser.getSelectedFile();
                    String filePath = fileToSave.getAbsolutePath();
                    if (!filePath.toLowerCase().endsWith(".pdf")) {
                        filePath += ".pdf";
                    }
                    JasperExportManager.exportReportToPdfFile(jasperPrint, filePath);
                    JOptionPane.showMessageDialog(parent,
                            "Laporan PDF berhasil disimpan ke:\n" + filePath,
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parent,
                    "Gagal mencetak laporan: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
