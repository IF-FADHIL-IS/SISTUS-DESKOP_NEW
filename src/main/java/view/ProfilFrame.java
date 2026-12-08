package view;

import dao.UserProfileDAO;
import java.awt.*;
import java.io.File;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import model.UserProfile;
import util.UserSession;

public class ProfilFrame extends JFrame {

    private static final Color NAVY  = new Color(15, 44, 82);
    private static final Color BLUE  = new Color(33, 99, 190);
    private static final Color LIGHT = new Color(244, 247, 251);
    private static final Color WHITE = Color.WHITE;
    private static final Color MUTED = new Color(110, 120, 135);
    private static final Color LINE  = new Color(225, 230, 238);

    private JTextField txtNama, txtEmail, txtNoHp;
    private JPasswordField txtPasswordLama, txtPasswordBaru, txtKonfirmasi;
    private JLabel lblUsername, lblRole, lblStatus, lblFoto;
    private JLabel lblHeaderName, lblHeaderRole;

    private final UserProfileDAO dao = new UserProfileDAO();
    private final User user = UserSession.getCurrentUser();
    private String fotoPath;

    public ProfilFrame() {
        setTitle("Profil Saya - SIKURSUS");
        setSize(860, 720);
        setMinimumSize(new Dimension(760, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(LIGHT);

        if (user == null) {
            JOptionPane.showMessageDialog(this, "Silakan login kembali.");
            dispose();
            return;
        }

        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        muatProfil();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Profil Saya");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(WHITE);
        JLabel sub = new JLabel("Kelola informasi akun dan keamanan Anda");
        sub.setFont(new Font("Arial", Font.PLAIN, 12));
        sub.setForeground(new Color(200, 215, 235));
        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(sub);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        lblHeaderName = new JLabel(user.getUsername());
        lblHeaderName.setFont(new Font("Arial", Font.BOLD, 14));
        lblHeaderName.setForeground(WHITE);
        lblHeaderName.setAlignmentX(Component.RIGHT_ALIGNMENT);
        lblHeaderRole = new JLabel(user.getRole());
        lblHeaderRole.setFont(new Font("Arial", Font.PLAIN, 12));
        lblHeaderRole.setForeground(new Color(200, 215, 235));
        lblHeaderRole.setAlignmentX(Component.RIGHT_ALIGNMENT);
        right.add(lblHeaderName);
        right.add(Box.createVerticalStrut(4));
        right.add(lblHeaderRole);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JComponent buildBody() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(LIGHT);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(0, 0, 0, 18);
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;

        gc.gridx = 0; gc.weightx = 0.38;
        content.add(buildProfileCard(), gc);
        gc.gridx = 1; gc.weightx = 0.62; gc.insets = new Insets(0, 0, 0, 0);
        content.add(buildSecurityCard(), gc);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(LIGHT);
        wrapper.add(content, BorderLayout.NORTH);
        wrapper.add(Box.createVerticalGlue(), BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(LIGHT);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel buildProfileCard() {
        JPanel card = cardPanel("Informasi Profil", "Perbarui data diri Anda");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        g.anchor = GridBagConstraints.CENTER;
        g.insets = new Insets(0, 0, 10, 0);

        lblFoto = new JLabel("Belum ada foto", SwingConstants.CENTER);
        lblFoto.setPreferredSize(new Dimension(130, 130));
        lblFoto.setMinimumSize(new Dimension(130, 130));
        lblFoto.setOpaque(true);
        lblFoto.setBackground(new Color(245, 248, 252));
        lblFoto.setForeground(MUTED);
        lblFoto.setBorder(BorderFactory.createLineBorder(LINE));
        form.add(lblFoto, g);

        g.gridy++;
        g.insets = new Insets(0, 0, 16, 0);
        JButton btnPilihFoto = secondaryButton("Pilih Foto");
        btnPilihFoto.addActionListener(e -> pilihFoto());
        form.add(btnPilihFoto, g);

        g.gridwidth = 1;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0;
        g.insets = new Insets(0, 0, 10, 10);

        lblUsername = valueLabel("-");
        lblRole = valueLabel("-");
        lblStatus = valueLabel("-");

        txtNama = field();
        txtEmail = field();
        txtNoHp = field();

        addRow(form, g, 2, "Username", lblUsername);
        addRow(form, g, 3, "Role", lblRole);
        addRow(form, g, 4, "Status Akun", lblStatus);
        addRow(form, g, 5, "Nama Lengkap", txtNama);
        addRow(form, g, 6, "Email", txtEmail);
        addRow(form, g, 7, "Nomor HP", txtNoHp);

        g.gridx = 0; g.gridy = 8; g.gridwidth = 2;
        g.insets = new Insets(10, 0, 0, 0);
        g.anchor = GridBagConstraints.EAST;
        g.fill = GridBagConstraints.NONE;
        JButton btnSimpan = primaryButton("Simpan Profil");
        btnSimpan.addActionListener(e -> simpanProfil());
        form.add(btnSimpan, g);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildSecurityCard() {
        JPanel card = cardPanel("Keamanan Akun", "Ganti password secara berkala untuk menjaga keamanan");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0;
        g.insets = new Insets(0, 0, 10, 10);

        txtPasswordLama = new JPasswordField();
        txtPasswordBaru = new JPasswordField();
        txtKonfirmasi = new JPasswordField();
        styleInput(txtPasswordLama);
        styleInput(txtPasswordBaru);
        styleInput(txtKonfirmasi);

        addRow(form, g, 0, "Password Lama", txtPasswordLama);
        addRow(form, g, 1, "Password Baru", txtPasswordBaru);
        addRow(form, g, 2, "Konfirmasi Password Baru", txtKonfirmasi);

        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        g.insets = new Insets(6, 0, 10, 0);
        JLabel hint = new JLabel("<html><i>Password baru minimal 6 karakter.</i></html>");
        hint.setFont(new Font("Arial", Font.PLAIN, 11));
        hint.setForeground(MUTED);
        form.add(hint, g);

        g.gridy = 4;
        g.insets = new Insets(8, 0, 0, 0);
        g.anchor = GridBagConstraints.EAST;
        g.fill = GridBagConstraints.NONE;
        JButton btnGanti = primaryButton("Ganti Password");
        btnGanti.addActionListener(e -> gantiPassword());
        form.add(btnGanti, g);

        // spacer
        g.gridy = 5; g.weighty = 1; g.fill = GridBagConstraints.BOTH;
        form.add(Box.createVerticalGlue(), g);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel cardPanel(String title, String subtitle) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                new EmptyBorder(20, 22, 22, 22)));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(new Font("Arial", Font.BOLD, 17));
        t.setForeground(NAVY);
        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("Arial", Font.PLAIN, 12));
        s.setForeground(MUTED);
        head.add(t);
        head.add(Box.createVerticalStrut(4));
        head.add(s);
        head.add(Box.createVerticalStrut(16));
        head.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        // add bottom padding after line
        JPanel headWrap = new JPanel(new BorderLayout());
        headWrap.setOpaque(false);
        headWrap.add(head, BorderLayout.CENTER);
        headWrap.setBorder(new EmptyBorder(0, 0, 16, 0));

        card.add(headWrap, BorderLayout.NORTH);
        return card;
    }

    private void addRow(JPanel form, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridx = 0; g.gridy = row; g.weightx = 0; g.gridwidth = 1;
        g.fill = GridBagConstraints.NONE;
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.PLAIN, 13));
        l.setForeground(NAVY);
        form.add(l, g);

        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        form.add(comp, g);
    }

    private JTextField field() {
        JTextField f = new JTextField();
        styleInput(f);
        return f;
    }

    private void styleInput(JComponent f) {
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 230)),
                new EmptyBorder(8, 10, 8, 10)));
        f.setBackground(WHITE);
        Dimension d = new Dimension(220, 36);
        f.setPreferredSize(d);
    }

    private JLabel valueLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setForeground(new Color(50, 60, 75));
        return l;
    }

    private JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setBackground(BLUE);
        b.setForeground(WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.PLAIN, 12));
        b.setBackground(new Color(236, 242, 250));
        b.setForeground(NAVY);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 215, 235)),
                new EmptyBorder(8, 16, 8, 16)));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    private void muatProfil() {
        try {
            UserProfile p = dao.getById(user.getIdUser());
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Data profil tidak ditemukan.");
                return;
            }
            lblUsername.setText(p.getUsername());
            lblRole.setText(p.getRole());
            String status = p.isAktif() ? "Aktif" : "Tidak Aktif";
            lblStatus.setText(status);
            lblStatus.setForeground(p.isAktif() ? new Color(35, 130, 70) : new Color(180, 60, 60));
            txtNama.setText(p.getNamaLengkap() == null ? "" : p.getNamaLengkap());
            txtEmail.setText(p.getEmail() == null ? "" : p.getEmail());
            txtNoHp.setText(p.getNoHp() == null ? "" : p.getNoHp());
            lblHeaderName.setText(p.getNamaLengkap() != null && !p.getNamaLengkap().trim().isEmpty()
                    ? p.getNamaLengkap() : p.getUsername());
            lblHeaderRole.setText(p.getRole());
            fotoPath = p.getFotoProfil();
            tampilkanFoto();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat profil: " + e.getMessage());
        }
    }

    private void pilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        int hasil = chooser.showOpenDialog(this);
        if (hasil == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (file.getAbsolutePath().length() > 255) {
                JOptionPane.showMessageDialog(this, "Lokasi file terlalu panjang.");
                return;
            }
            fotoPath = file.getAbsolutePath();
            tampilkanFoto();
        }
    }

    private void tampilkanFoto() {
        lblFoto.setIcon(null);
        lblFoto.setText("Belum ada foto");
        if (fotoPath == null || fotoPath.trim().isEmpty()) return;
        File file = new File(fotoPath);
        if (!file.exists()) { lblFoto.setText("Foto tidak ditemukan"); return; }
        ImageIcon icon = new ImageIcon(fotoPath);
        if (icon.getIconWidth() <= 0) { lblFoto.setText("File foto tidak valid"); return; }
        Image gambar = icon.getImage().getScaledInstance(130, 130, Image.SCALE_SMOOTH);
        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(gambar));
    }

    private void simpanProfil() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lengkap wajib diisi.");
            return;
        }
        UserProfile p = new UserProfile();
        p.setIdUser(user.getIdUser());
        p.setNamaLengkap(txtNama.getText().trim());
        p.setEmail(txtEmail.getText().trim());
        p.setNoHp(txtNoHp.getText().trim());
        p.setFotoProfil(fotoPath);
        try {
            if (dao.updateProfile(p)) {
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui.");
                muatProfil();
            } else {
                JOptionPane.showMessageDialog(this, "Profil gagal diperbarui.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan profil: " + e.getMessage());
        }
    }

    private void gantiPassword() {
        char[] lama = txtPasswordLama.getPassword();
        char[] baru = txtPasswordBaru.getPassword();
        char[] konfirmasi = txtKonfirmasi.getPassword();
        try {
            if (lama.length == 0 || baru.length == 0 || konfirmasi.length == 0) {
                JOptionPane.showMessageDialog(this, "Semua kolom password wajib diisi.");
                return;
            }
            if (baru.length < 6) {
                JOptionPane.showMessageDialog(this, "Password baru minimal 6 karakter.");
                return;
            }
            if (!Arrays.equals(baru, konfirmasi)) {
                JOptionPane.showMessageDialog(this, "Konfirmasi password baru tidak sama.");
                return;
            }
            if (dao.changePassword(user.getIdUser(), lama, baru)) {
                JOptionPane.showMessageDialog(this, "Password berhasil diganti.");
                txtPasswordLama.setText("");
                txtPasswordBaru.setText("");
                txtKonfirmasi.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Password lama salah atau akun tidak ditemukan.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengganti password: " + e.getMessage());
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }
}
