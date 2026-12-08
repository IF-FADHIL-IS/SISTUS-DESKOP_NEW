package view;

import dao.KelasDAO;
import dao.KehadiranDAO;
import dao.PendaftaranDAO;
import dao.PesertaDAO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Kelas;
import model.Pendaftaran;
import model.PendaftaranInfo;
import model.Peserta;
import report.ReportService;

public class PendaftaranFrame extends JFrame {

    private final PendaftaranDAO dao = new PendaftaranDAO();
    private final PesertaDAO pesertaDAO = new PesertaDAO();
    private final KelasDAO kelasDAO = new KelasDAO();
    private final KehadiranDAO kehadiranDAO = new KehadiranDAO();
    
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "NIM", "Nama Peserta", "Kelas", "Kursus", "Instruktur", "Tanggal Daftar", "Status"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField txtCari = new JTextField(22);
    private final JTextField txtTanggal = new JTextField();
    private final JComboBox<Option> cbPeserta = new JComboBox<Option>();
    private final JComboBox<Option> cbKelas = new JComboBox<Option>();
    private final JComboBox<String> cbStatus = new JComboBox<String>(new String[]{"DAFTAR", "AKTIF", "SELESAI", "BATAL"});
    private final JLabel lblId = new JLabel("-");
    private Integer selectedId = null;

    private static class Option {
        final int id; final String label;
        Option(int id, String label) { this.id = id; this.label = label; }
        public String toString() { return label; }
    }

    public PendaftaranFrame() {
        setTitle("Data Pendaftaran - SIKURSUS");
        setSize(1100, 680);
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.add(buildForm(), BorderLayout.NORTH);
        root.add(buildTable(), BorderLayout.CENTER);
        root.add(buildBottom(), BorderLayout.SOUTH);
        add(root);

        loadOptions();
        loadData(null);
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Form Pendaftaran"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));

        g.gridx=0; g.gridy=0; panel.add(new JLabel("ID"), g);
        g.gridx=1; g.weightx=0.3; panel.add(lblId, g);
        g.gridx=2; g.weightx=0; panel.add(new JLabel("Tanggal (yyyy-MM-dd)"), g);
        g.gridx=3; g.weightx=0.3; panel.add(txtTanggal, g);

        g.gridx=0; g.gridy=1; g.weightx=0; panel.add(new JLabel("Peserta"), g);
        g.gridx=1; g.weightx=0.5; panel.add(cbPeserta, g);
        g.gridx=2; g.weightx=0; panel.add(new JLabel("Kelas"), g);
        g.gridx=3; g.weightx=0.5; panel.add(cbKelas, g);

        g.gridx=0; g.gridy=2; g.weightx=0; panel.add(new JLabel("Status"), g);
        g.gridx=1; g.weightx=0.3; panel.add(cbStatus, g);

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
        g.gridx=2; g.gridy=2; g.gridwidth=2; panel.add(actions, g);

        return panel;
    }

    private JPanel buildTable() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Cari (NIM/nama/kelas/kursus/status):"));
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
        JButton btnCetak = new JButton("Cetak Bukti Pendaftaran (ID terpilih)");
        JButton btnTutup = new JButton("Tutup");
        btnCetak.addActionListener(e -> cetakTerpilih());
        btnTutup.addActionListener(e -> dispose());
        bottom.add(btnCetak); bottom.add(btnTutup);
        return bottom;
    }

    private void loadOptions() {
        cbPeserta.removeAllItems();
        cbKelas.removeAllItems();
        try {
            List<Peserta> peserta = pesertaDAO.findAll();
            for (Peserta p : peserta) {
                cbPeserta.addItem(new Option(p.getId(), p.getNim() + " - " + p.getNama()));
            }
            List<Kelas> kelas = kelasDAO.findAll();
            for (Kelas k : kelas) {
                String label = k.getIdKelas() + " - " + k.getNamaKelas() + " (" + k.getKodeKursus() + " / " + k.getNamaInstruktur() + ")";
                cbKelas.addItem(new Option(k.getIdKelas(), label));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data pilihan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<PendaftaranInfo> data = (keyword == null || keyword.isEmpty()) ? dao.findAll() : dao.search(keyword);
            for (PendaftaranInfo p : data) {
                tableModel.addRow(new Object[]{p.getIdPendaftaran(), p.getNim(), p.getNamaPeserta(),
                        p.getNamaKelas(), p.getNamaKursus(), p.getNamaInstruktur(), p.getTanggalDaftar(), p.getStatus()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data pendaftaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihBaris(int row) {
        selectedId = Integer.valueOf(tableModel.getValueAt(row, 0).toString());
        lblId.setText(String.valueOf(selectedId));
        txtTanggal.setText(String.valueOf(tableModel.getValueAt(row, 6)));
        cbStatus.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 7)));
        // map peserta/kelas by id from DB for accuracy
        try {
            Pendaftaran p = dao.findById(selectedId.intValue());
            if (p != null) {
                selectOption(cbPeserta, p.getIdPeserta());
                selectOption(cbKelas, p.getIdKelas());
                if (p.getTanggalDaftar() != null) txtTanggal.setText(p.getTanggalDaftar().toString());
                cbStatus.setSelectedItem(p.getStatus());
            }
        } catch (SQLException e) {
            // ignore, table values already set
        }
    }

    private void selectOption(JComboBox<Option> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id == id) { combo.setSelectedIndex(i); return; }
        }
    }

    private Date parseTanggal() {
        String t = txtTanggal.getText().trim();
        if (t.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal daftar wajib diisi (yyyy-MM-dd).");
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            java.util.Date d = sdf.parse(t);
            return new Date(d.getTime());
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal tidak valid. Gunakan yyyy-MM-dd.");
            return null;
        }
    }

    private Pendaftaran buildFromForm(Integer id) {
        Option peserta = (Option) cbPeserta.getSelectedItem();
        Option kelas = (Option) cbKelas.getSelectedItem();
        if (peserta == null || kelas == null) {
            JOptionPane.showMessageDialog(this, "Peserta dan Kelas wajib dipilih.");
            return null;
        }
        Date tanggal = parseTanggal();
        if (tanggal == null) return null;
        String status = (String) cbStatus.getSelectedItem();
        if (status == null || status.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Status wajib dipilih.");
            return null;
        }
        Pendaftaran p = new Pendaftaran();
        if (id != null) p.setIdPendaftaran(id.intValue());
        p.setIdPeserta(peserta.id);
        p.setIdKelas(kelas.id);
        p.setTanggalDaftar(tanggal);
        p.setStatus(status);
        return p;
    }

    private void simpan() {
        Pendaftaran p = buildFromForm(null);
        if (p == null) return;
        try {
            if (dao.existsDuplicate(p.getIdPeserta(), p.getIdKelas(), null)) {
                JOptionPane.showMessageDialog(this, "Pendaftaran duplikat: peserta sudah terdaftar pada kelas ini (status bukan BATAL).");
                return;
            }
            int newId = dao.insert(p);
            if (newId > 0) {
                JOptionPane.showMessageDialog(this, "Pendaftaran berhasil disimpan (ID: " + newId + ").");
                loadData(null);
                resetForm();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pendaftaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubah() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data pendaftaran yang akan diubah.");
            return;
        }
        Pendaftaran p = buildFromForm(selectedId);
        if (p == null) return;
        try {
            if (dao.existsDuplicate(p.getIdPeserta(), p.getIdKelas(), selectedId)) {
                JOptionPane.showMessageDialog(this, "Pendaftaran duplikat: peserta sudah terdaftar pada kelas ini (status bukan BATAL).");
                return;
            }
            if (dao.update(p)) {
                JOptionPane.showMessageDialog(this, "Pendaftaran berhasil diubah.");
                loadData(null);
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data pendaftaran tidak ditemukan.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah pendaftaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data pendaftaran yang akan dihapus.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus pendaftaran ID " + selectedId + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;
        try {
            if (dao.hasPembayaran(selectedId.intValue())) {
                JOptionPane.showMessageDialog(this,
                        "Pendaftaran tidak dapat dihapus karena sudah memiliki data pembayaran.\n"
                        + "Hapus/ubah pembayaran terkait terlebih dahulu, atau ubah status pendaftaran menjadi BATAL.",
                        "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (kehadiranDAO.hasByPendaftaran(selectedId.intValue())) {
                JOptionPane.showMessageDialog(this,
                        "Pendaftaran tidak dapat dihapus karena sudah memiliki data kehadiran.\n"
                        + "Hapus data kehadiran terkait terlebih dahulu melalui menu Kehadiran.",
                        "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.delete(selectedId.intValue())) {
                JOptionPane.showMessageDialog(this, "Pendaftaran berhasil dihapus.");
                loadData(null);
                resetForm();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus pendaftaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        selectedId = null;
        lblId.setText("-");
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        cbStatus.setSelectedIndex(0);
        if (cbPeserta.getItemCount() > 0) cbPeserta.setSelectedIndex(0);
        if (cbKelas.getItemCount() > 0) cbKelas.setSelectedIndex(0);
        table.clearSelection();
    }

    private void cetakTerpilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih dulu data pendaftaran yang akan dicetak.");
            return;
        }
        Object value = tableModel.getValueAt(row, 0);
        int idPendaftaran;
        try { idPendaftaran = Integer.parseInt(value.toString()); }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID pendaftaran tidak valid.");
            return;
        }
        ReportService.cetakPendaftaran(idPendaftaran);
    }
}
