
package view;

import dao.KursusDAO;
import model.Kursus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class FormKursus extends JFrame {

    private final KursusDAO dao = new KursusDAO();

    private JTextField txtKode;
    private JTextField txtNama;
    private JTextField txtLevel;
    private JTextField txtBiaya;
    private JTextField txtCari;
    private JTable tblKursus;
    private DefaultTableModel tableModel;

    public FormKursus() {
        setTitle("Master Data Kursus - SIKURSUS");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buatTampilan();
        loadTable();
    }

    private void buatTampilan() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel judul = new JLabel("MASTER DATA KURSUS");
        judul.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel keterangan = new JLabel("Kelola data program kursus");
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.add(judul);
        header.add(keterangan);

        root.add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Form Kursus"));

        txtKode = new JTextField();
        txtNama = new JTextField();
        txtLevel = new JTextField();
        txtBiaya = new JTextField();

        form.add(new JLabel("Kode Kursus"));
        form.add(txtKode);
        form.add(new JLabel("Nama Kursus"));
        form.add(txtNama);
        form.add(new JLabel("Level"));
        form.add(txtLevel);
        form.add(new JLabel("Biaya"));
        form.add(txtBiaya);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");

        tombol.add(btnTambah);
        tombol.add(btnEdit);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout(8, 8));
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel pencarian = new JPanel(new BorderLayout(8, 8));
        txtCari = new JTextField();
        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Tampilkan Semua");

        JPanel tombolCari = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombolCari.add(btnCari);
        tombolCari.add(btnRefresh);

        pencarian.add(new JLabel("Cari Kursus: "), BorderLayout.WEST);
        pencarian.add(txtCari, BorderLayout.CENTER);
        pencarian.add(tombolCari, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new Object[]{"Kode", "Nama Kursus", "Level", "Biaya"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblKursus = new JTable(tableModel);
        tblKursus.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JPanel data = new JPanel(new BorderLayout(8, 8));
        data.setBorder(
                BorderFactory.createTitledBorder("Daftar Kursus")
        );
        data.add(pencarian, BorderLayout.NORTH);
        data.add(new JScrollPane(tblKursus), BorderLayout.CENTER);

        isi.add(atas, BorderLayout.NORTH);
        isi.add(data, BorderLayout.CENTER);

        root.add(isi, BorderLayout.CENTER);

        JButton btnTutup = new JButton("Tutup");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnTutup);
        root.add(bawah, BorderLayout.SOUTH);

        add(root);

        btnTambah.addActionListener(e -> tambahKursus());
        btnEdit.addActionListener(e -> editKursus());
        btnHapus.addActionListener(e -> hapusKursus());
        btnBersih.addActionListener(e -> bersihkanForm());
        btnCari.addActionListener(e -> cariKursus());
        btnRefresh.addActionListener(e -> loadTable());
        btnTutup.addActionListener(e -> dispose());

        tblKursus.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    private void loadTable() {
        try {
            tampilkanData(dao.findAll());
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void tampilkanData(List<Kursus> data) {
        tableModel.setRowCount(0);

        for (Kursus k : data) {
            tableModel.addRow(new Object[]{
                k.getKode(),
                k.getNama(),
                k.getLevel(),
                k.getBiaya()
            });
        }
    }

    private void tambahKursus() {
        try {
            Kursus k = ambilDataForm();

            if (dao.insert(k)) {
                JOptionPane.showMessageDialog(
                        this, "Data kursus berhasil ditambahkan."
                );
                bersihkanForm();
                loadTable();
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void editKursus() {
        int row = tblKursus.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih data kursus yang ingin diedit."
            );
            return;
        }

        try {
            Kursus k = ambilDataForm();

            if (dao.update(k)) {
                JOptionPane.showMessageDialog(
                        this, "Data kursus berhasil diperbarui."
                );
                bersihkanForm();
                loadTable();
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private void hapusKursus() {
        int row = tblKursus.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih data kursus yang ingin dihapus."
            );
            return;
        }

        String kode = tableModel.getValueAt(row, 0).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus kursus " + kode + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                if (dao.delete(kode)) {
                    JOptionPane.showMessageDialog(
                            this, "Data kursus berhasil dihapus."
                    );
                    bersihkanForm();
                    loadTable();
                }
            } catch (SQLException e) {
                tampilkanError(e);
            }
        }
    }

    private void cariKursus() {
        try {
            tampilkanData(dao.search(txtCari.getText()));
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private Kursus ambilDataForm() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String level = txtLevel.getText().trim();
        String biayaText = txtBiaya.getText().trim();

        if (biayaText.isEmpty()) {
            throw new IllegalArgumentException(
                    "Biaya kursus wajib diisi."
            );
        }

        double biaya;

        try {
            biaya = Double.parseDouble(biayaText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Biaya harus berupa angka."
            );
        }

        return new Kursus(kode, nama, level, biaya);
    }

    private void isiFormDariTabel() {
        int row = tblKursus.getSelectedRow();

        if (row != -1) {
            txtKode.setText(
                    tableModel.getValueAt(row, 0).toString()
            );
            txtNama.setText(
                    tableModel.getValueAt(row, 1).toString()
            );
            txtLevel.setText(
                    tableModel.getValueAt(row, 2).toString()
            );
            txtBiaya.setText(
                    tableModel.getValueAt(row, 3).toString()
            );

            txtKode.setEditable(false);
        }
    }

    private void bersihkanForm() {
        txtKode.setText("");
        txtNama.setText("");
        txtLevel.setText("");
        txtBiaya.setText("");
        txtKode.setEditable(true);
        tblKursus.clearSelection();
        txtKode.requestFocus();
    }

    private void tampilkanError(SQLException e) {
        JOptionPane.showMessageDialog(
                this,
                "Terjadi kesalahan database: " + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
