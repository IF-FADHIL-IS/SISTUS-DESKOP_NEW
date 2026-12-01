
package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.UserProfile;
import util.PasswordUtil;

public class UserProfileDAO {

    public UserProfile getById(int id) throws SQLException {

        String sql = "SELECT * FROM users WHERE id_user=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    UserProfile p = new UserProfile();

                    p.setIdUser(rs.getInt("id_user"));
                    p.setUsername(rs.getString("username"));
                    p.setRole(rs.getString("role"));
                    p.setAktif(rs.getBoolean("aktif"));
                    p.setNamaLengkap(rs.getString("nama_lengkap"));
                    p.setEmail(rs.getString("email"));
                    p.setNoHp(rs.getString("no_hp"));
                    p.setFotoProfil(rs.getString("foto_profil"));

                    return p;
                }
            }
        }

        return null;
    }

    public boolean updateProfile(UserProfile p)
            throws SQLException {

        String sql = "UPDATE users SET nama_lengkap=?, "
                + "email=?, no_hp=?, foto_profil=? "
                + "WHERE id_user=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getEmail());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getFotoProfil());
            ps.setInt(5, p.getIdUser());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean changePassword(
            int id, char[] oldPassword, char[] newPassword)
            throws SQLException {

        String sql = "SELECT password_hash FROM users "
                + "WHERE id_user=?";

        try (Connection conn = Database.getConnection()) {

            String oldHash;

            try (PreparedStatement ps =
                    conn.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return false;
                    }

                    oldHash = rs.getString("password_hash");
                }
            }

            if (!PasswordUtil.verify(oldPassword, oldHash)) {
                return false;
            }

            if (PasswordUtil.verify(newPassword, oldHash)) {
                throw new SQLException(
                    "Password baru harus berbeda dari password lama."
                );
            }

            String newHash = PasswordUtil.hash(newPassword);

            String update = "UPDATE users SET password_hash=? "
                    + "WHERE id_user=?";

            try (PreparedStatement ps =
                    conn.prepareStatement(update)) {

                ps.setString(1, newHash);
                ps.setInt(2, id);

                return ps.executeUpdate() > 0;
            }
        }
    }
}
