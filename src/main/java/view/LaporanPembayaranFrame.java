package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import report.ReportService;

public class LaporanPembayaranFrame extends JFrame {

    private final Color NAVY = new Color(20, 40, 75);
    private final Color BLUE = new Color(42, 91, 160);
    private final Color LIGHT = new Color(245, 247, 251);

    private JTextField txtTanggalAwal;
    private JTextField txtTanggalAkhir;

    public LaporanPembayaranFrame() {
        setTitle("Laporan Pembayaran - SIKURSUS");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(520, 280);
        setLocationRelativeTo(null);
        buatTampilan();
    }

    private void buatTampilan() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(LIGHT);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel judul = new JLabel("LAPORAN PEMBAYARAN", JLabel.CENTER);
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        judul.setForeground(Color.WHITE);
        judul.setOpaque(true);
        judul.setBackground(NAVY);
        judul.setBorder(new EmptyBorder(14, 10, 14, 10));
        root.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(20, 20, 20, 20)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel l1 = new JLabel("Tanggal Awal (yyyy-MM-dd)");
        l1.setForeground(NAVY);
        l1.setFont(new Font("Arial", Font.BOLD, 12));
        JLabel l2 = new JLabel("Tanggal Akhir (yyyy-MM-dd)");
        l2.setForeground(NAVY);
        l2.setFont(new Font("Arial", Font.BOLD, 12));

        txtTanggalAwal = new JTextField();
        txtTanggalAwal.setPreferredSize(new Dimension(180, 30));
        txtTanggalAkhir = new JTextField();
        txtTanggalAkhir.setPreferredSize(new Dimension(180, 30));

        gbc.gridx = 0; gbc.gridy = 0; form.add(l1, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.fill = GridBagConstraints.HORIZONTAL; form.add(txtTanggalAwal, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; form.add(l2, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.fill = GridBagConstraints.HORIZONTAL; form.add(txtTanggalAkhir, gbc);

        root.add(form, BorderLayout.CENTER);

        JButton btnCetak = buatTombol("Tampilkan Laporan", BLUE);
        JButton btnTutup = buatTombol("Tutup", NAVY);
        btnCetak.addActionListener(e -> cetak());
        btnTutup.addActionListener(e -> dispose());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bawah.setOpaque(false);
        bawah.add(btnCetak);
        bawah.add(btnTutup);
        root.add(bawah, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JButton buatTombol(String teks, Color bg) {
        JButton b = new JButton(teks);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setPreferredSize(new Dimension(150, 34));
        return b;
    }

    private void cetak() {
        String awalStr = txtTanggalAwal.getText().trim();
        String akhirStr = txtTanggalAkhir.getText().trim();
        if (awalStr.isEmpty() || akhirStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tanggal awal dan tanggal akhir wajib diisi (format: yyyy-MM-dd).",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final java.sql.Date awal;
        final java.sql.Date akhir;
        try {
            awal = java.sql.Date.valueOf(awalStr);
            akhir = java.sql.Date.valueOf(akhirStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal tidak valid. Gunakan yyyy-MM-dd, contoh: 2026-11-01.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (awal.after(akhir)) {
            JOptionPane.showMessageDialog(this,
                    "Tanggal awal tidak boleh melewati tanggal akhir.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ReportService.cetakPembayaran(awal, akhir);
    }
}
