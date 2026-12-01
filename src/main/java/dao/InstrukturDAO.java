
package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Instruktur;

public class InstrukturDAO {

    public boolean insert(Instruktur i) throws SQLException {
        String sql = "INSERT INTO instruktur "
                + "(nama, no_hp, keahlian) VALUES (?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, i.getNama());
            ps.setString(2, i.getNoHp());
            ps.setString(3, i.getKeahlian());

            return ps.executeUpdate() == 1;
        }
    }

    private Instruktur mapRow(ResultSet rs) throws SQLException {
        return new Instruktur(
                rs.getInt("id_instruktur"),
                rs.getString("nama"),
                rs.getString("no_hp"),
                rs.getString("keahlian")
        );
    }

    public List<Instruktur> findAll() throws SQLException {
        String sql = "SELECT id_instruktur, nama, no_hp, keahlian "
                + "FROM instruktur ORDER BY id_instruktur DESC";

        List<Instruktur> list = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }

        return list;
    }

    public boolean update(Instruktur i) throws SQLException {
        String sql = "UPDATE instruktur SET nama=?, no_hp=?, "
                + "keahlian=? WHERE id_instruktur=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, i.getNama());
            ps.setString(2, i.getNoHp());
            ps.setString(3, i.getKeahlian());
            ps.setInt(4, i.getId());

            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM instruktur WHERE id_instruktur=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Instruktur> search(String keyword) throws SQLException {
        String sql = "SELECT id_instruktur, nama, no_hp, keahlian "
                + "FROM instruktur "
                + "WHERE nama LIKE ? OR no_hp LIKE ? OR keahlian LIKE ? "
                + "ORDER BY nama";

        List<Instruktur> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }

        return list;
    }
}
