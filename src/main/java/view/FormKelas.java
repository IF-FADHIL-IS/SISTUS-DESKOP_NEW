package view;

import dao.KelasDAO;
import dao.KursusDAO;
import dao.InstrukturDAO;
import model.Kelas;
import model.Kursus;
import model.Instruktur;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class FormKelas extends JFrame {

    private final KelasDAO kelasDAO = new KelasDAO();
    private final KursusDAO kursusDAO = new KursusDAO();
    private final InstrukturDAO instrukturDAO = new InstrukturDAO();

    private JTextField txtNama;
    private JTextField txtKapasitas;
    private JTextField txtCari;
    private JComboBox<Kursus> cmbKursus;
    private JComboBox<InstrukturItem> cmbInstruktur;
    private JTable tblKelas;
    private DefaultTableModel tableModel;

    private final Color NAVY = new Color(20, 40, 75);
    private final Color BLUE = new Color(42, 91, 160);
    private final Color LIGHT = new Color(245, 247, 251);

    public FormKelas() {
        setTitle("Master Data Kelas - SIKURSUS");
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buatTampilan();
        loadPilihan();
        loadTable();
    }

    private void buatTampilan() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel judul = new JLabel("MASTER DATA KELAS");
        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setForeground(NAVY);
        JLabel ket = new JLabel("Kelola data kelas kursus");
        ket.setForeground(new Color(100, 116, 139));
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);
        header.add(judul);
        header.add(ket);
        root.add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(10, 10));
        isi.setOpaque(false);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Informasi Kelas"));
        form.setBackground(Color.WHITE);

        txtNama = new JTextField();
        txtKapasitas = new JTextField("20");
        cmbKursus = new JComboBox<Kursus>();
        cmbInstruktur = new JComboBox<InstrukturItem>();

        form.add(new JLabel("Nama Kelas"));
        form.add(txtNama);
        form.add(new JLabel("Kursus"));
        form.add(cmbKursus);
        form.add(new JLabel("Instruktur"));
        form.add(cmbInstruktur);
        form.add(new JLabel("Kapasitas"));
        form.add(txtKapasitas);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.setOpaque(false);
        JButton btnTambah = buatTombol("Tambah", BLUE);
        JButton btnEdit = buatTombol("Edit", new Color(30, 64, 175));
        JButton btnHapus = buatTombol("Hapus", new Color(185, 28, 28));
        JButton btnBersih = buatTombol("Bersihkan", NAVY);
        tombol.add(btnTambah);
        tombol.add(btnEdit);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout(8, 8));
        atas.setOpaque(false);
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel pencarian = new JPanel(new BorderLayout(8, 8));
        pencarian.setOpaque(false);
        txtCari = new JTextField();
        JButton btnCari = buatTombol("Cari", BLUE);
        JButton btnRefresh = buatTombol("Tampilkan Semua", NAVY);
        JPanel tombolCari = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombolCari.setOpaque(false);
        tombolCari.add(btnCari);
        tombolCari.add(btnRefresh);
        pencarian.add(new JLabel("Cari Kelas: "), BorderLayout.WEST);
        pencarian.add(txtCari, BorderLayout.CENTER);
        pencarian.add(tombolCari, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Kelas", "Kode Kursus", "Nama Kursus(Ref)", "Instruktur", "Tanggal Mulai", "Kapasitas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblKelas = new JTable(tableModel);
        tblKelas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKelas.setRowHeight(24);
        tblKelas.getTableHeader().setBackground(NAVY);
        tblKelas.getTableHeader().setForeground(Color.WHITE);
        // hide helper column
        tblKelas.getColumnModel().getColumn(3).setMinWidth(0);
        tblKelas.getColumnModel().getColumn(3).setMaxWidth(0);

        JPanel data = new JPanel(new BorderLayout(8, 8));
        data.setBorder(BorderFactory.createTitledBorder("Daftar Kelas"));
        data.setBackground(Color.WHITE);
        data.add(pencarian, BorderLayout.NORTH);
        data.add(new JScrollPane(tblKelas), BorderLayout.CENTER);

        isi.add(atas, BorderLayout.NORTH);
        isi.add(data, BorderLayout.CENTER);
        root.add(isi, BorderLayout.CENTER);

        JButton btnTutup = buatTombol("Tutup", NAVY);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setOpaque(false);
        bawah.add(btnTutup);
        root.add(bawah, BorderLayout.SOUTH);
        add(root);

        btnTambah.addActionListener(e -> tambahKelas());
        btnEdit.addActionListener(e -> editKelas());
        btnHapus.addActionListener(e -> hapusKelas());
        btnBersih.addActionListener(e -> bersihkanForm());
        btnCari.addActionListener(e -> cariKelas());
        btnRefresh.addActionListener(e -> loadTable());
        btnTutup.addActionListener(e -> dispose());
        tblKelas.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) isiFormDariTabel(); });
    }

    private JButton buatTombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        return b;
    }

    private void loadPilihan() {
        try {
            cmbKursus.removeAllItems();
            for (Kursus k : kursusDAO.findAll()) {
                cmbKursus.addItem(k);
            }
            cmbInstruktur.removeAllItems();
            for (Instruktur i : instrukturDAO.findAll()) {
                cmbInstruktur.addItem(new InstrukturItem(i.getId(), i.getNama()));
            }
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void loadTable() {
        try { tampilkanData(kelasDAO.findAll()); } catch (SQLException e) { tampilkanError(e); }
    }

    private void tampilkanData(List<Kelas> data) {
        tableModel.setRowCount(0);
        for (Kelas k : data) {
            tableModel.addRow(new Object[]{
                Integer.valueOf(k.getIdKelas()), k.getNamaKelas(),
                k.getKodeKursus(), "", k.getNamaInstruktur(),
                k.getTanggalMulai(), Integer.valueOf(k.getKapasitas())
            });
        }
    }

    private Kelas ambilDataForm(int id) {
        Kursus kursus = (Kursus) cmbKursus.getSelectedItem();
        InstrukturItem instruktur = (InstrukturItem) cmbInstruktur.getSelectedItem();
        if (kursus == null) throw new IllegalArgumentException("Tambahkan data kursus terlebih dahulu.");
        if (instruktur == null) throw new IllegalArgumentException("Tambahkan data instruktur terlebih dahulu.");
        int kapasitas;
        try { kapasitas = Integer.parseInt(txtKapasitas.getText().trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Kapasitas harus berupa angka."); }
        return new Kelas(id, txtNama.getText(), kursus.getIdKursus(), kursus.getKode(),
                instruktur.id, instruktur.nama, null, kapasitas);
    }

    private void tambahKelas() {
        try {
            if (kelasDAO.insert(ambilDataForm(0))) {
                JOptionPane.showMessageDialog(this, "Kelas berhasil ditambahkan.");
                bersihkanForm();
                loadTable();
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void editKelas() {
        int row = tblKelas.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Pilih kelas yang ingin diedit."); return; }
        try {
            int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
            if (kelasDAO.update(ambilDataForm(id))) {
                JOptionPane.showMessageDialog(this, "Kelas berhasil diperbarui.");
                bersihkanForm();
                loadTable();
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void hapusKelas() {
        int row = tblKelas.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Pilih kelas yang ingin dihapus."); return; }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        int jawab = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus kelas ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            try { if (kelasDAO.delete(id)) { bersihkanForm(); loadTable(); } }
            catch (SQLException e) { tampilkanError(e); }
        }
    }

    private void cariKelas() {
        try { tampilkanData(kelasDAO.search(txtCari.getText())); } catch (SQLException e) { tampilkanError(e); }
    }

    private void isiFormDariTabel() {
        int row = tblKelas.getSelectedRow();
        if (row == -1) return;
        txtNama.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        String kode = String.valueOf(tableModel.getValueAt(row, 2));
        for (int i = 0; i < cmbKursus.getItemCount(); i++) {
            if (cmbKursus.getItemAt(i).getKode().equals(kode)) { cmbKursus.setSelectedIndex(i); break; }
        }
        String namaIns = String.valueOf(tableModel.getValueAt(row, 4));
        for (int i = 0; i < cmbInstruktur.getItemCount(); i++) {
            if (cmbInstruktur.getItemAt(i).nama.equals(namaIns)) { cmbInstruktur.setSelectedIndex(i); break; }
        }
        txtKapasitas.setText(String.valueOf(tableModel.getValueAt(row, 6)));
    }

    private void bersihkanForm() {
        txtNama.setText("");
        txtKapasitas.setText("20");
        tblKelas.clearSelection();
        txtNama.requestFocus();
    }

    private void tampilkanError(SQLException e) {
        JOptionPane.showMessageDialog(this, "Kesalahan database: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class InstrukturItem {
        int id;
        String nama;
        InstrukturItem(int id, String nama) { this.id = id; this.nama = nama; }
        @Override public String toString() { return nama; }
    }
}
