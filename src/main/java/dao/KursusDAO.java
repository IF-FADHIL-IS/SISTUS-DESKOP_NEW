
package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kursus;

public class KursusDAO {

    public boolean insert(Kursus k) throws SQLException {
        String sql = "INSERT INTO kursus (kode, nama, level, biaya) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, k.getKode());
            ps.setString(2, k.getNama());
            ps.setString(3, k.getLevel());
            ps.setDouble(4, k.getBiaya());

            return ps.executeUpdate() == 1;
        }
    }

    public List<Kursus> findAll() throws SQLException {
        String sql = "SELECT kode, nama, level, biaya "
                   + "FROM kursus ORDER BY kode ASC";

        List<Kursus> list = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Kursus(
                    rs.getString("kode"),
                    rs.getString("nama"),
                    rs.getString("level"),
                    rs.getDouble("biaya")
                ));
            }
        }

        return list;
    }

    public boolean update(Kursus k) throws SQLException {
        String sql = "UPDATE kursus SET nama=?, level=?, biaya=? "
                   + "WHERE kode=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, k.getNama());
            ps.setString(2, k.getLevel());
            ps.setDouble(3, k.getBiaya());
            ps.setString(4, k.getKode());

            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(String kode) throws SQLException {
        String sql = "DELETE FROM kursus WHERE kode=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode);

            return ps.executeUpdate() == 1;
        }
    }

    public List<Kursus> search(String keyword)
            throws SQLException {

        String sql = "SELECT kode, nama, level, biaya "
                   + "FROM kursus "
                   + "WHERE kode LIKE ? OR nama LIKE ? "
                   + "OR level LIKE ? ORDER BY kode ASC";

        List<Kursus> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Kursus(
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getString("level"),
                        rs.getDouble("biaya")
                    ));
                }
            }
        }

        return list;
    }
}
