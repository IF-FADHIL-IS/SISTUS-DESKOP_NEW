package view;

import dao.PembayaranDAO;
import dao.PembayaranDAO.PendaftaranOption;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Pembayaran;
import model.PembayaranInfo;
import report.ReportService;

public class PembayaranFrame extends JFrame {

    private final PembayaranDAO dao = new PembayaranDAO();
    
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID Bayar", "NIM", "Nama Peserta", "Kursus", "Kelas", "Tanggal Bayar", "Nominal", "Metode", "Status"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField txtCari = new JTextField(20);
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtNominal = new JTextField();
    private final JComboBox<PendaftaranOption> cbPendaftaran = new JComboBox<PendaftaranOption>();
    private final JComboBox<String> cbMetode = new JComboBox<String>(new String[]{"TUNAI", "TRANSFER", "QRIS"});
    private final JComboBox<String> cbStatus = new JComboBox<String>(new String[]{"LUNAS", "MENUNGGU", "BATAL"});
    private final JLabel lblId = new JLabel("-");
    private final JLabel lblInfoBiaya = new JLabel("Biaya: - | Total lunas: - | Sisa: -");
    private Integer selectedId = null;

    public PembayaranFrame() {
        setTitle("Data Pembayaran - SIKURSUS");
        setSize(1150, 700);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.add(buildForm(), BorderLayout.NORTH);
        root.add(buildTable(), BorderLayout.CENTER);
        root.add(buildBottom(), BorderLayout.SOUTH);
        add(root);

        loadPendaftaranOptions();
        loadData(null);
        refreshInfoBiaya();
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Form Transaksi Pembayaran"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));

        g.gridx=0; g.gridy=0; panel.add(new JLabel("ID Bayar"), g);
        g.gridx=1; g.weightx=0.2; panel.add(lblId, g);
        g.gridx=2; g.weightx=0; panel.add(new JLabel("Tanggal (yyyy-MM-dd)"), g);
        g.gridx=3; g.weightx=0.3; panel.add(txtTanggal, g);

        g.gridx=0; g.gridy=1; g.weightx=0; panel.add(new JLabel("Pendaftaran"), g);
        g.gridx=1; g.gridwidth=3; g.weightx=1; cbPendaftaran.setPrototypeDisplayValue(new PendaftaranOption(0, "################################################################", BigDecimal.ZERO));
        panel.add(cbPendaftaran, g);
        g.gridwidth=1;

        g.gridx=0; g.gridy=2; g.weightx=0; panel.add(new JLabel("Nominal (Rp)"), g);
        g.gridx=1; g.weightx=0.3; panel.add(txtNominal, g);
        g.gridx=2; g.weightx=0; panel.add(new JLabel("Metode"), g);
        g.gridx=3; g.weightx=0.3; panel.add(cbMetode, g);

        g.gridx=0; g.gridy=3; g.weightx=0; panel.add(new JLabel("Status Bayar"), g);
        g.gridx=1; g.weightx=0.3; panel.add(cbStatus, g);
        g.gridx=2; g.gridwidth=2; panel.add(lblInfoBiaya, g);
        g.gridwidth=1;

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnReset = new JButton("Reset");
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
        actions.add(btnSimpan); actions.add(btnUbah); actions.add(btnHapus); actions.add(btnReset);
        g.gridx=0; g.gridy=4; g.gridwidth=4; panel.add(actions, g);

        cbPendaftaran.addActionListener(e -> refreshInfoBiaya());
        cbStatus.addActionListener(e -> refreshInfoBiaya());
        return panel;
    }

    private JPanel buildTable() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Cari (NIM/nama/kursus/kelas/metode/status):"));
        top.add(txtCari);
        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Tampilkan Semua");
        btnCari.addActionListener(e -> loadData(txtCari.getText().trim()));
        btnRefresh.addActionListener(e -> { txtCari.setText(""); loadData(null); });
        top.add(btnCari); top.add(btnRefresh);
        panel.add(top, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) pilihBaris(row);
            }
        });
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnKuitansi = new JButton("Cetak Kuitansi (ID terpilih)");
        JButton btnLaporan = new JButton("Laporan Pembayaran (Periode)");
        JButton btnTutup = new JButton("Tutup");
        btnKuitansi.addActionListener(e -> cetakKuitansi());
        btnLaporan.addActionListener(e -> new LaporanPembayaranFrame().setVisible(true));
        btnTutup.addActionListener(e -> dispose());
        bottom.add(btnKuitansi); bottom.add(btnLaporan); bottom.add(btnTutup);
        return bottom;
    }

    private void loadPendaftaranOptions() {
        cbPendaftaran.removeAllItems();
        try {
            List<PendaftaranOption> list = dao.findPendaftaranOptions();
            for (PendaftaranOption o : list) cbPendaftaran.addItem(o);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pendaftaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<PembayaranInfo> data = (keyword == null || keyword.isEmpty()) ? dao.findAll() : dao.search(keyword);
            for (PembayaranInfo p : data) {
                tableModel.addRow(new Object[]{p.getIdPembayaran(), p.getNim(), p.getNamaPeserta(), p.getNamaKursus(),
                        p.getNamaKelas(), p.getTanggalBayar(), p.getNominal(), p.getMetode(), p.getStatus()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data pembayaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihBaris(int row) {
        selectedId = Integer.valueOf(tableModel.getValueAt(row, 0).toString());
        lblId.setText(String.valueOf(selectedId));
        try {
            Pembayaran p = dao.findById(selectedId.intValue());
            if (p != null) {
                txtTanggal.setText(p.getTanggalBayar() == null ? "" : p.getTanggalBayar().toString());
                txtNominal.setText(p.getNominal() == null ? "" : p.getNominal().toPlainString());
                cbMetode.setSelectedItem(p.getMetode());
                cbStatus.setSelectedItem(p.getStatus());
                selectPendaftaran(p.getIdPendaftaran());
                refreshInfoBiaya();
            }
        } catch (SQLException e) {
            // ignore
        }
    }

    private void selectPendaftaran(int idPendaftaran) {
        for (int i = 0; i < cbPendaftaran.getItemCount(); i++) {
            if (cbPendaftaran.getItemAt(i).idPendaftaran == idPendaftaran) { cbPendaftaran.setSelectedIndex(i); return; }
        }
    }

    private Date parseTanggal() {
        String t = txtTanggal.getText().trim();
        if (t.isEmpty()) { JOptionPane.showMessageDialog(this, "Tanggal bayar wajib diisi (yyyy-MM-dd)."); return null; }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            return new Date(sdf.parse(t).getTime());
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal tidak valid. Gunakan yyyy-MM-dd.");
            return null;
        }
    }

    private BigDecimal parseNominal() {
        String s = txtNominal.getText().trim().replace(".", "").replace(",", ".");
        if (s.isEmpty()) { JOptionPane.showMessageDialog(this, "Nominal wajib diisi."); return null; }
        try {
            BigDecimal n = new BigDecimal(s);
            if (n.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Nominal harus lebih dari 0.");
                return null;
            }
            return n;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Nominal tidak valid. Contoh: 150000");
            return null;
        }
    }

    private void refreshInfoBiaya() {
        PendaftaranOption opt = (PendaftaranOption) cbPendaftaran.getSelectedItem();
        if (opt == null) { lblInfoBiaya.setText("Biaya: - | Total lunas: - | Sisa: -"); return; }
        try {
            BigDecimal biaya = dao.getBiayaKursusByPendaftaran(opt.idPendaftaran);
            BigDecimal total = dao.getTotalBayarLunas(opt.idPendaftaran, selectedId);
            BigDecimal sisa = biaya.subtract(total);
            lblInfoBiaya.setText("Biaya: Rp " + biaya.toPlainString() + " | Total lunas: Rp " + total.toPlainString() + " | Sisa: Rp " + sisa.toPlainString());
        } catch (SQLException e) {
            lblInfoBiaya.setText("Gagal hitung biaya.");
        }
    }

    private Pembayaran buildFromForm(Integer id) {
        PendaftaranOption opt = (PendaftaranOption) cbPendaftaran.getSelectedItem();
        if (opt == null) { JOptionPane.showMessageDialog(this, "Pendaftaran wajib dipilih."); return null; }
        Date tanggal = parseTanggal();
        if (tanggal == null) return null;
        BigDecimal nominal = parseNominal();
        if (nominal == null) return null;
        String metode = (String) cbMetode.getSelectedItem();
        String status = (String) cbStatus.getSelectedItem();
        if (metode == null || status == null) { JOptionPane.showMessageDialog(this, "Metode dan status wajib dipilih."); return null; }
        Pembayaran p = new Pembayaran();
        if (id != null) p.setIdPembayaran(id.intValue());
        p.setIdPendaftaran(opt.idPendaftaran);
        p.setTanggalBayar(tanggal);
        p.setNominal(nominal);
        p.setMetode(metode);
        p.setStatus(status);
        return p;
    }

    private boolean validasiBisnis(Pembayaran p, Integer excludeId) throws SQLException {
        if (p.getNominal() == null || p.getNominal().compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(this, "Nominal harus lebih dari 0."); return false;
        }
        if (dao.existsDuplicate(p.getIdPendaftaran(), p.getTanggalBayar(), p.getNominal(), p.getMetode(), excludeId)) {
            JOptionPane.showMessageDialog(this, "Transaksi duplikat terdeteksi (pendaftaran/tanggal/nominal/metode sama).", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        // cegah overpay: total lunas (exclude current) + nominal baru (jika status LUNAS) <= biaya
        BigDecimal biaya = dao.getBiayaKursusByPendaftaran(p.getIdPendaftaran());
        BigDecimal totalLunasLain = dao.getTotalBayarLunas(p.getIdPendaftaran(), excludeId);
        if ("LUNAS".equals(p.getStatus())) {
            BigDecimal totalSetelah = totalLunasLain.add(p.getNominal());
            if (totalSetelah.compareTo(biaya) > 0) {
                JOptionPane.showMessageDialog(this,
                        "Pembayaran melebihi total tagihan.\nBiaya: Rp " + biaya.toPlainString()
                        + "\nTotal lunas lain: Rp " + totalLunasLain.toPlainString()
                        + "\nNominal ini: Rp " + p.getNominal().toPlainString()
                        + "\nSisa yang boleh dibayar (LUNAS): Rp " + biaya.subtract(totalLunasLain).toPlainString(),
                        "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        return true;
    }

    private void simpan() {
        Pembayaran p = buildFromForm(null);
        if (p == null) return;
        try {
            if (!validasiBisnis(p, null)) return;
            int newId = dao.insert(p);
            if (newId > 0) {
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil disimpan (ID: " + newId + ").");
                loadData(null);
                resetForm();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pembayaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubah() {
        if (selectedId == null) { JOptionPane.showMessageDialog(this, "Pilih data pembayaran yang akan diubah."); return; }
        Pembayaran p = buildFromForm(selectedId);
        if (p == null) return;
        try {
            if (!validasiBisnis(p, selectedId)) return;
            if (dao.update(p)) {
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil diubah.");
                loadData(null);
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data pembayaran tidak ditemukan.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah pembayaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (selectedId == null) { JOptionPane.showMessageDialog(this, "Pilih data pembayaran yang akan dihapus."); return; }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus pembayaran ID " + selectedId + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;
        try {
            if (dao.delete(selectedId.intValue())) {
                JOptionPane.showMessageDialog(this, "Pembayaran berhasil dihapus.");
                loadData(null);
                resetForm();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus pembayaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        selectedId = null;
        lblId.setText("-");
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        txtNominal.setText("");
        cbStatus.setSelectedIndex(0);
        cbMetode.setSelectedIndex(0);
        if (cbPendaftaran.getItemCount() > 0) cbPendaftaran.setSelectedIndex(0);
        table.clearSelection();
        refreshInfoBiaya();
    }

    private void cetakKuitansi() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Pilih dulu data pembayaran yang akan dicetak kuitansinya."); return; }
        Object value = tableModel.getValueAt(row, 0);
        int idPembayaran;
        try { idPembayaran = Integer.parseInt(value.toString()); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "ID pembayaran tidak valid."); return; }
        ReportService.cetakKuitansi(idPembayaran);
    }
}
