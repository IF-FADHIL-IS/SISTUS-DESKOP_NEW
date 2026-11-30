
/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class ReportService {

    public static void tampilkanLaporanPeserta() {
        try (Connection conn = Database.getConnection()) {

            InputStream laporan =
                ReportService.class.getResourceAsStream(
                    "/report/laporan_peserta.jasper"
                );

            if (laporan == null) {
                throw new Exception("File laporan tidak ditemukan!");
            }

            JasperPrint print = JasperFillManager.fillReport(
                laporan,
                new HashMap<String, Object>(),
                conn
            );

            JasperViewer.viewReport(print, false);

        } catch (Exception e) {
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                null,
                "Gagal membuka laporan: " + e.getMessage()
            );
        }
    }
}
