package report;

import config.Database;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

public final class ReportService {

    private static final String FOLDER = "/report/";

    private ReportService() {
    }

    public static void tampilkanLaporanPeserta() {
        tampilkan("laporan_peserta",
                new HashMap<String, Object>(),
                "Laporan Peserta",
                "Belum ada data peserta untuk dicetak.");
    }

    public static void cetakPendaftaran(int idPendaftaran) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("P_ID_PENDAFTARAN", Integer.valueOf(idPendaftaran));
        tampilkan("laporan_pendaftaran",
                params,
                "Laporan Pendaftaran",
                "Data pendaftaran dengan ID " + idPendaftaran + " tidak ditemukan.");
    }

    public static void cetakPembayaran(java.sql.Date tanggalAwal, java.sql.Date tanggalAkhir) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("P_TANGGAL_AWAL", tanggalAwal);
        params.put("P_TANGGAL_AKHIR", tanggalAkhir);
        tampilkan("laporan_pembayaran",
                params,
                "Laporan Pembayaran",
                "Tidak ada transaksi pembayaran pada rentang tanggal tersebut.");
    }

    public static void cetakKuitansi(int idPembayaran) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("P_ID_PEMBAYARAN", Integer.valueOf(idPembayaran));
        tampilkan("laporan_kuitansi",
                params,
                "Kuitansi Pembayaran",
                "Pembayaran dengan ID " + idPembayaran + " tidak ditemukan.");
    }

    private static void tampilkan(String namaReport,
            Map<String, Object> params,
            String judulDialog,
            String pesanKosong) {

        try (Connection conn = Database.getConnection()) {
            JasperReport report = muatReport(namaReport);
            JasperPrint print = JasperFillManager.fillReport(report, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, pesanKosong,
                        judulDialog, JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JasperViewer.viewReport(print, false);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Gagal membuka laporan: " + e.getMessage(),
                    judulDialog, JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JasperReport muatReport(String nama) throws JRException, IOException {
        InputStream compiled = ReportService.class.getResourceAsStream(FOLDER + nama + ".jasper");
        if (compiled != null) {
            try {
                JasperReport report = (JasperReport) JRLoader.loadObject(compiled);
                compiled.close();
                return report;
            } catch (JRException ex) {
                compiled.close();
                System.err.println("File " + nama + ".jasper tidak bisa dibaca ("
                        + ex.getMessage() + "), mencoba compile dari .jrxml");
            }
        }
        InputStream source = ReportService.class.getResourceAsStream(FOLDER + nama + ".jrxml");
        if (source == null) {
            throw new IllegalStateException("File " + nama
                    + ".jasper / .jrxml tidak ditemukan di " + FOLDER);
        }
        try {
            return JasperCompileManager.compileReport(source);
        } finally {
            source.close();
        }
    }
}
