
package view;

import dao.InstrukturDAO;
import model.Instruktur;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class FormInstruktur extends JFrame {

    private final InstrukturDAO dao = new InstrukturDAO();

    private JTextField txtNama;
    private JTextField txtNoHp;
    private JTextField txtKeahlian;
    private JTextField txtCari;

    private JTable tblInstruktur;
    private DefaultTableModel tableModel;

    public FormInstruktur() {
        setTitle("Master Data Instruktur - SIKURSUS");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buatTampilan();
        loadTable();
    }

    private void buatTampilan() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        );

        JLabel judul = new JLabel("MASTER DATA INSTRUKTUR");
        judul.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel keterangan = new JLabel(
                "Kelola data pengajar dan keahlian instruktur"
        );

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.add(judul);
        header.add(keterangan);

        root.add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(
                BorderFactory.createTitledBorder("Form Instruktur")
        );

        txtNama = new JTextField();
        txtNoHp = new JTextField();
        txtKeahlian = new JTextField();

        form.add(new JLabel("Nama Instruktur"));
        form.add(txtNama);

        form.add(new JLabel("Nomor HP"));
        form.add(txtNoHp);

        form.add(new JLabel("Keahlian"));
        form.add(txtKeahlian);

        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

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

        JPanel tombolCari = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        tombolCari.add(btnCari);
        tombolCari.add(btnRefresh);

        pencarian.add(
                new JLabel("Cari Instruktur: "),
                BorderLayout.WEST
        );
        pencarian.add(txtCari, BorderLayout.CENTER);
        pencarian.add(tombolCari, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new Object[]{
                    "ID", "Nama Instruktur", "Nomor HP", "Keahlian"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblInstruktur = new JTable(tableModel);

        tblInstruktur.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JPanel data = new JPanel(new BorderLayout(8, 8));

        data.setBorder(
                BorderFactory.createTitledBorder("Daftar Instruktur")
        );

        data.add(pencarian, BorderLayout.NORTH);
        data.add(new JScrollPane(tblInstruktur), BorderLayout.CENTER);

        isi.add(atas, BorderLayout.NORTH);
        isi.add(data, BorderLayout.CENTER);

        root.add(isi, BorderLayout.CENTER);

        JButton btnTutup = new JButton("Tutup");

        JPanel bawah = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bawah.add(btnTutup);

        root.add(bawah, BorderLayout.SOUTH);

        add(root);

        btnTambah.addActionListener(e -> tambahInstruktur());
        btnEdit.addActionListener(e -> editInstruktur());
        btnHapus.addActionListener(e -> hapusInstruktur());
        btnBersih.addActionListener(e -> bersihkanForm());
        btnCari.addActionListener(e -> cariInstruktur());
        btnRefresh.addActionListener(e -> loadTable());
        btnTutup.addActionListener(e -> dispose());

        tblInstruktur.getSelectionModel().addListSelectionListener(e -> {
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

    private void tampilkanData(List<Instruktur> data) {
        tableModel.setRowCount(0);

        for (Instruktur i : data) {
            tableModel.addRow(new Object[]{
                i.getId(),
                i.getNama(),
                i.getNoHp(),
                i.getKeahlian()
            });
        }
    }

    private void tambahInstruktur() {
        try {
            Instruktur i = ambilDataForm();

            if (dao.insert(i)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Data instruktur berhasil ditambahkan."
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

    private void editInstruktur() {
        int row = tblInstruktur.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih data instruktur yang ingin diedit."
            );
            return;
        }

        try {
            int id = Integer.parseInt(
                    tableModel.getValueAt(row, 0).toString()
            );

            Instruktur i = ambilDataForm(id);

            if (dao.update(i)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Data instruktur berhasil diperbarui."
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

    private void hapusInstruktur() {
        int row = tblInstruktur.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih data instruktur yang ingin dihapus."
            );
            return;
        }

        int id = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        String nama = tableModel.getValueAt(row, 1).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus instruktur " + nama + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                if (dao.delete(id)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Data instruktur berhasil dihapus."
                    );

                    bersihkanForm();
                    loadTable();
                }
            } catch (SQLException e) {
                tampilkanError(e);
            }
        }
    }

    private void cariInstruktur() {
        try {
            tampilkanData(dao.search(txtCari.getText()));
        } catch (SQLException e) {
            tampilkanError(e);
        }
    }

    private Instruktur ambilDataForm() {
        return ambilDataForm(0);
    }

    private Instruktur ambilDataForm(int id) {
        return new Instruktur(
                id,
                txtNama.getText().trim(),
                txtNoHp.getText().trim(),
                txtKeahlian.getText().trim()
        );
    }

    private void isiFormDariTabel() {
        int row = tblInstruktur.getSelectedRow();

        if (row != -1) {
            txtNama.setText(
                    tableModel.getValueAt(row, 1).toString()
            );

            txtNoHp.setText(
                    tableModel.getValueAt(row, 2).toString()
            );

            txtKeahlian.setText(
                    tableModel.getValueAt(row, 3).toString()
            );
        }
    }

    private void bersihkanForm() {
        txtNama.setText("");
        txtNoHp.setText("");
        txtKeahlian.setText("");

        tblInstruktur.clearSelection();
        txtNama.requestFocus();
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
