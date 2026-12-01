
package view;

import dao.UserProfileDAO;
import model.User;
import model.UserProfile;
import util.UserSession;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.Arrays;

public class ProfilFrame extends JFrame {

    private JTextField txtNama, txtEmail, txtNoHp;
    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasi;

    private JLabel lblUsername, lblRole, lblStatus, lblFoto;

    private final UserProfileDAO dao = new UserProfileDAO();
    private final User user = UserSession.getCurrentUser();

    private String fotoPath;

    public ProfilFrame() {

        setTitle("Profil Saya - SIKURSUS");
        setSize(650, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        if (user == null) {
            JOptionPane.showMessageDialog(
                    this, "Silakan login kembali."
            );
            dispose();
            return;
        }

        JPanel isi = new JPanel(new BorderLayout(10, 15));
        isi.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel judul = new JLabel(
                "PROFIL SAYA", SwingConstants.CENTER
        );
        judul.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        lblUsername = new JLabel(user.getUsername());
        lblRole = new JLabel(user.getRole());
        lblStatus = new JLabel();

        txtNama = new JTextField();
        txtEmail = new JTextField();
        txtNoHp = new JTextField();

        txtPasswordLama = new JPasswordField();
        txtPasswordBaru = new JPasswordField();
        txtKonfirmasi = new JPasswordField();

        form.add(new JLabel("Username"));
        form.add(lblUsername);

        form.add(new JLabel("Role"));
        form.add(lblRole);

        form.add(new JLabel("Status Akun"));
        form.add(lblStatus);

        form.add(new JLabel("Nama Lengkap"));
        form.add(txtNama);

        form.add(new JLabel("Email"));
        form.add(txtEmail);

        form.add(new JLabel("Nomor HP"));
        form.add(txtNoHp);

        lblFoto = new JLabel(
                "Belum ada foto", SwingConstants.CENTER
        );
        lblFoto.setPreferredSize(new Dimension(120, 120));
        lblFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JButton btnPilihFoto = new JButton("Pilih Foto");
        btnPilihFoto.addActionListener(e -> pilihFoto());

        JPanel panelFoto = new JPanel(new BorderLayout(5, 5));
        panelFoto.add(lblFoto, BorderLayout.CENTER);
        panelFoto.add(btnPilihFoto, BorderLayout.SOUTH);

        form.add(new JLabel("Foto Profil"));
        form.add(panelFoto);

        form.add(new JLabel("Password Lama"));
        form.add(txtPasswordLama);

        form.add(new JLabel("Password Baru"));
        form.add(txtPasswordBaru);

        form.add(new JLabel("Konfirmasi Password Baru"));
        form.add(txtKonfirmasi);

        JButton btnSimpanProfil = new JButton("Simpan Profil");
        JButton btnGantiPassword = new JButton("Ganti Password");

        btnSimpanProfil.addActionListener(
                e -> simpanProfil()
        );

        btnGantiPassword.addActionListener(
                e -> gantiPassword()
        );

        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 5)
        );

        tombol.add(btnSimpanProfil);
        tombol.add(btnGantiPassword);

        isi.add(judul, BorderLayout.NORTH);
        isi.add(form, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);

        add(new JScrollPane(isi));

        muatProfil();
    }

    private void muatProfil() {

        try {
            UserProfile p = dao.getById(user.getIdUser());

            if (p == null) {
                JOptionPane.showMessageDialog(
                        this, "Data profil tidak ditemukan."
                );
                return;
            }

            lblUsername.setText(p.getUsername());
            lblRole.setText(p.getRole());

            lblStatus.setText(
                    p.isAktif() ? "Aktif" : "Tidak Aktif"
            );

            txtNama.setText(p.getNamaLengkap());
            txtEmail.setText(p.getEmail());
            txtNoHp.setText(p.getNoHp());

            fotoPath = p.getFotoProfil();
            tampilkanFoto();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat profil: " + e.getMessage()
            );
        }
    }

    private void pilihFoto() {

        JFileChooser chooser = new JFileChooser();

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "File Gambar (JPG, PNG, GIF)",
                        "jpg", "jpeg", "png", "gif"
                )
        );

        int hasil = chooser.showOpenDialog(this);

        if (hasil == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            if (file.getAbsolutePath().length() > 255) {
                JOptionPane.showMessageDialog(
                        this,
                        "Lokasi file terlalu panjang."
                );
                return;
            }

            fotoPath = file.getAbsolutePath();
            tampilkanFoto();
        }
    }

    private void tampilkanFoto() {

        lblFoto.setIcon(null);
        lblFoto.setText("Belum ada foto");

        if (fotoPath == null || fotoPath.trim().isEmpty()) {
            return;
        }

        File file = new File(fotoPath);

        if (!file.exists()) {
            lblFoto.setText("Foto tidak ditemukan");
            return;
        }

        ImageIcon icon = new ImageIcon(fotoPath);

        if (icon.getIconWidth() <= 0) {
            lblFoto.setText("File foto tidak valid");
            return;
        }

        Image gambar = icon.getImage().getScaledInstance(
                120, 120, Image.SCALE_SMOOTH
        );

        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(gambar));
    }

    private void simpanProfil() {

        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Nama lengkap wajib diisi."
            );
            return;
        }

        UserProfile p = new UserProfile();

        // ID selalu berasal dari session login.
        p.setIdUser(user.getIdUser());

        p.setNamaLengkap(txtNama.getText().trim());
        p.setEmail(txtEmail.getText().trim());
        p.setNoHp(txtNoHp.getText().trim());

        // Pertahankan foto lama jika tidak diganti.
        p.setFotoProfil(fotoPath);

        try {
            if (dao.updateProfile(p)) {
                JOptionPane.showMessageDialog(
                        this, "Profil berhasil diperbarui."
                );
                muatProfil();
            } else {
                JOptionPane.showMessageDialog(
                        this, "Profil gagal diperbarui."
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan profil: " + e.getMessage()
            );
        }
    }

    private void gantiPassword() {

        char[] lama = txtPasswordLama.getPassword();
        char[] baru = txtPasswordBaru.getPassword();
        char[] konfirmasi = txtKonfirmasi.getPassword();

        try {

            if (lama.length == 0 || baru.length == 0
                    || konfirmasi.length == 0) {

                JOptionPane.showMessageDialog(
                        this, "Semua kolom password wajib diisi."
                );
                return;
            }

            if (baru.length < 6) {
                JOptionPane.showMessageDialog(
                        this,
                        "Password baru minimal 6 karakter."
                );
                return;
            }

            if (!Arrays.equals(baru, konfirmasi)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Konfirmasi password baru tidak sama."
                );
                return;
            }

            if (dao.changePassword(
                    user.getIdUser(), lama, baru)) {

                JOptionPane.showMessageDialog(
                        this, "Password berhasil diganti."
                );

                txtPasswordLama.setText("");
                txtPasswordBaru.setText("");
                txtKonfirmasi.setText("");

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Password lama salah atau akun tidak ditemukan."
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengganti password: " + e.getMessage()
            );

        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }
}
