
package dao;

import config.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Kelas;

public class KelasDAO {

    public boolean insert(Kelas k) throws SQLException {
        String sql = "INSERT INTO kelas "
                + "(nama_kelas, kode_kursus, id_instruktur, "
                + "jadwal, kapasitas, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, k.getNamaKelas());
            ps.setString(2, k.getKodeKursus());
            ps.setInt(3, k.getIdInstruktur());
            ps.setString(4, k.getJadwal());
            ps.setInt(5, k.getKapasitas());
            ps.setString(6, k.getStatus());

            return ps.executeUpdate() == 1;
        }
    }

    private Kelas mapRow(ResultSet rs) throws SQLException {
        return new Kelas(
                rs.getInt("id_kelas"),
                rs.getString("nama_kelas"),
                rs.getString("kode_kursus"),
                rs.getInt("id_instruktur"),
                rs.getString("jadwal"),
                rs.getInt("kapasitas"),
                rs.getString("status")
        );
    }

    public List<Kelas> findAll() throws SQLException {
        String sql = "SELECT * FROM kelas ORDER BY id_kelas DESC";
        List<Kelas> list = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }

        return list;
    }

    public boolean update(Kelas k) throws SQLException {
        String sql = "UPDATE kelas SET nama_kelas=?, kode_kursus=?, "
                + "id_instruktur=?, jadwal=?, kapasitas=?, status=? "
                + "WHERE id_kelas=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, k.getNamaKelas());
            ps.setString(2, k.getKodeKursus());
            ps.setInt(3, k.getIdInstruktur());
            ps.setString(4, k.getJadwal());
            ps.setInt(5, k.getKapasitas());
            ps.setString(6, k.getStatus());
            ps.setInt(7, k.getIdKelas());

            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kelas WHERE id_kelas=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Kelas> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM kelas "
                + "WHERE nama_kelas LIKE ? OR kode_kursus LIKE ? "
                + "OR jadwal LIKE ? OR status LIKE ? "
                + "ORDER BY id_kelas DESC";

        List<Kelas> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 4; i++) {
                ps.setString(i, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }

        return list;
    }
}
