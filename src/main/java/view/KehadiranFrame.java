package view;

import dao.KehadiranDAO;
import dao.PendaftaranDAO;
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
import model.Kehadiran;
import model.KehadiranInfo;
import model.PendaftaranInfo;

public class KehadiranFrame extends JFrame {

    private static final String[] STATUS_KEHADIRAN
            = {"HADIR", "IZIN", "SAKIT", "ALPA"};

    private static final int MAKS_PERTEMUAN = 16;

    private final KehadiranDAO dao = new KehadiranDAO();
    private final PendaftaranDAO pendaftaranDAO = new PendaftaranDAO();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Peserta", "Kelas", "Pertemuan", "Tanggal", "Status", "Keterangan", "ID Pendaftaran"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField txtCari = new JTextField(22);
    private final JTextField txtPertemuan = new JTextField("1");
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtKeterangan = new JTextField();
    private final JComboBox<Option> cbPendaftaran = new JComboBox<Option>();
    private final JComboBox<String> cbStatus = new JComboBox<String>(STATUS_KEHADIRAN);
    private final JLabel lblId = new JLabel("-");
    private Integer selectedId = null;

    private static class Option {
        final int id; final String label;
        Option(int id, String label) { this.id = id; this.label = label; }
        public String toString() { return label; }
    }

    public KehadiranFrame() {
        setTitle("Data Kehadiran - SIKURSUS");
        setSize(1150, 700);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        java.net.URL iconURL = getClass().getResource("/icons/icon_sikursus.png");
        if (iconURL != null) {
            setIconImage(new ImageIcon(iconURL).getImage());
        }

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        root.add(buildForm(), BorderLayout.NORTH);
        root.add(buildTable(), BorderLayout.CENTER);
        root.add(buildBottom(), BorderLayout.SOUTH);
        add(root);

        loadOptions();
        loadData(null);

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowActivated(java.awt.event.WindowEvent e) {
                muatUlangPilihan();
            }
        });
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Form Kehadiran"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));

        g.gridx=0; g.gridy=0; panel.add(new JLabel("ID Kehadiran"), g);
        g.gridx=1; g.weightx=0.3; panel.add(lblId, g);
        g.gridx=2; g.weightx=0; panel.add(new JLabel("Tanggal (yyyy-MM-dd)"), g);
        g.gridx=3; g.weightx=0.3; panel.add(txtTanggal, g);

        g.gridx=0; g.gridy=1; g.weightx=0; panel.add(new JLabel("Peserta / Pendaftaran"), g);
        g.gridx=1; g.weightx=0.5; g.gridwidth=3; panel.add(cbPendaftaran, g);
        g.gridwidth=1;

        g.gridx=0; g.gridy=2; g.weightx=0; panel.add(new JLabel("Pertemuan"), g);
        g.gridx=1; g.weightx=0.3; panel.add(txtPertemuan, g);
        g.gridx=2; g.weightx=0; panel.add(new JLabel("Status"), g);
        g.gridx=3; g.weightx=0.3; panel.add(cbStatus, g);

        g.gridx=0; g.gridy=3; g.weightx=0; panel.add(new JLabel("Keterangan"), g);
        g.gridx=1; g.weightx=0.5; g.gridwidth=3; panel.add(txtKeterangan, g);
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
        g.gridx=2; g.gridy=4; g.gridwidth=2; panel.add(actions, g);

        return panel;
    }

    private JPanel buildTable() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Cari (NIM/nama/kelas/kursus/status/keterangan):"));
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
        table.getColumnModel().getColumn(7).setMinWidth(0);
        table.getColumnModel().getColumn(7).setMaxWidth(0);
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
        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());
        bottom.add(btnTutup);
        return bottom;
    }

    private void loadOptions() {
        cbPendaftaran.removeAllItems();
        try {
            List<PendaftaranInfo> data = pendaftaranDAO.findAll();
            for (PendaftaranInfo p : data) {
                String label = p.getIdPendaftaran() + " - " + p.getNim() + " "
                        + p.getNamaPeserta() + " (" + p.getNamaKelas()
                        + " / " + p.getNamaKursus() + ")";
                cbPendaftaran.addItem(new Option(p.getIdPendaftaran(), label));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data pendaftaran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatUlangPilihan() {
        Option dipilih = (Option) cbPendaftaran.getSelectedItem();
        int idDipilih = dipilih == null ? -1 : dipilih.id;
        loadOptions();
        if (idDipilih > 0) {
            selectOption(cbPendaftaran, idDipilih);
        }
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<KehadiranInfo> data = (keyword == null || keyword.isEmpty()) ? dao.findAll() : dao.search(keyword);
            for (KehadiranInfo k : data) {
                tableModel.addRow(new Object[]{k.getIdKehadiran(), k.getNamaPeserta(), k.getNamaKelas(),
                        k.getPertemuan(), k.getTanggal(), k.getStatus(), k.getKeterangan(), k.getIdPendaftaran()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data kehadiran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihBaris(int row) {
        selectedId = Integer.valueOf(tableModel.getValueAt(row, 0).toString());
        lblId.setText(String.valueOf(selectedId));
        try {
            Kehadiran k = dao.findById(selectedId.intValue());
            if (k != null) {
                selectOption(cbPendaftaran, k.getIdPendaftaran());
                txtPertemuan.setText(String.valueOf(k.getPertemuan()));
                if (k.getTanggal() != null) txtTanggal.setText(k.getTanggal().toString());
                cbStatus.setSelectedItem(k.getStatus());
                txtKeterangan.setText(k.getKeterangan() == null ? "" : k.getKeterangan());
            } else {
                resetForm();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat detail kehadiran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Tanggal wajib diisi (yyyy-MM-dd).");
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            java.util.Date d = sdf.parse(t);
            if (!sdf.format(d).equals(t)) {
                JOptionPane.showMessageDialog(this, "Format tanggal tidak valid. Gunakan yyyy-MM-dd.");
                return null;
            }
            return new Date(d.getTime());
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal tidak valid. Gunakan yyyy-MM-dd.");
            return null;
        }
    }

    private Integer parsePertemuan() {
        String t = txtPertemuan.getText().trim();
        if (t.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pertemuan wajib diisi.");
            return null;
        }
        int nilai;
        try {
            nilai = Integer.parseInt(t);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Pertemuan harus berupa angka.");
            return null;
        }
        if (nilai < 1 || nilai > MAKS_PERTEMUAN) {
            JOptionPane.showMessageDialog(this, "Pertemuan harus di antara 1 dan " + MAKS_PERTEMUAN + ".");
            return null;
        }
        return Integer.valueOf(nilai);
    }

    private Kehadiran buildFromForm(Integer id) {
        Option pendaftaran = (Option) cbPendaftaran.getSelectedItem();
        if (pendaftaran == null) {
            JOptionPane.showMessageDialog(this, "Peserta / Pendaftaran wajib dipilih.");
            return null;
        }
        Integer pertemuan = parsePertemuan();
        if (pertemuan == null) return null;
        Date tanggal = parseTanggal();
        if (tanggal == null) return null;
        String status = (String) cbStatus.getSelectedItem();
        if (status == null || status.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Status wajib dipilih.");
            return null;
        }
        String keterangan = txtKeterangan.getText().trim();
        if (keterangan.length() > 255) {
            JOptionPane.showMessageDialog(this, "Keterangan maksimal 255 karakter.");
            return null;
        }
        Kehadiran k = new Kehadiran();
        if (id != null) k.setIdKehadiran(id.intValue());
        k.setIdPendaftaran(pendaftaran.id);
        k.setPertemuan(pertemuan.intValue());
        k.setTanggal(tanggal);
        k.setStatus(status);
        k.setKeterangan(keterangan.isEmpty() ? null : keterangan);
        return k;
    }

    private void simpan() {
        Kehadiran k = buildFromForm(null);
        if (k == null) return;
        try {
            if (dao.existsDuplicate(k.getIdPendaftaran(), k.getPertemuan(), null)) {
                JOptionPane.showMessageDialog(this, "Kehadiran duplikat: peserta ini sudah memiliki catatan pada pertemuan tersebut.");
                return;
            }
            int newId = dao.insert(k);
            if (newId > 0) {
                JOptionPane.showMessageDialog(this, "Kehadiran berhasil disimpan (ID: " + newId + ").");
                loadData(null);
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Kehadiran gagal disimpan.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan kehadiran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubah() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data kehadiran yang akan diubah.");
            return;
        }
        Kehadiran k = buildFromForm(selectedId);
        if (k == null) return;
        try {
            if (dao.existsDuplicate(k.getIdPendaftaran(), k.getPertemuan(), selectedId)) {
                JOptionPane.showMessageDialog(this, "Kehadiran duplikat: peserta ini sudah memiliki catatan pada pertemuan tersebut.");
                return;
            }
            if (dao.update(k)) {
                JOptionPane.showMessageDialog(this, "Kehadiran berhasil diubah.");
                loadData(null);
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data kehadiran tidak ditemukan.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah kehadiran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data kehadiran yang akan dihapus.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus kehadiran ID " + selectedId + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;
        try {
            if (dao.delete(selectedId.intValue())) {
                JOptionPane.showMessageDialog(this, "Kehadiran berhasil dihapus.");
                loadData(null);
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data kehadiran tidak ditemukan.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus kehadiran: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        selectedId = null;
        lblId.setText("-");
        txtPertemuan.setText("1");
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        txtKeterangan.setText("");
        cbStatus.setSelectedIndex(0);
        if (cbPendaftaran.getItemCount() > 0) cbPendaftaran.setSelectedIndex(0);
        table.clearSelection();
        txtPertemuan.requestFocus();
    }
}
