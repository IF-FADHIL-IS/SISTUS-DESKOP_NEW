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

    private Kursus mapRow(ResultSet rs) throws SQLException {
        return new Kursus(
                rs.getInt("id_kursus"),
                rs.getString("kode_kursus"),
                rs.getString("nama_kursus"),
                rs.getString("level"),
                rs.getDouble("biaya")
        );
    }

    public boolean insert(Kursus k) throws SQLException {
        String sql = "INSERT INTO kursus (kode_kursus, nama_kursus, level, biaya) VALUES (?, ?, ?, ?)";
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
        String sql = "SELECT id_kursus, kode_kursus, nama_kursus, level, biaya FROM kursus ORDER BY id_kursus DESC";
        List<Kursus> list = new ArrayList<Kursus>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean update(Kursus k) throws SQLException {
        String sql = "UPDATE kursus SET nama_kursus=?, level=?, biaya=? WHERE kode_kursus=?";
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
        String sql = "DELETE FROM kursus WHERE kode_kursus=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Kursus> search(String keyword) throws SQLException {
        String sql = "SELECT id_kursus, kode_kursus, nama_kursus, level, biaya FROM kursus "
                + "WHERE kode_kursus LIKE ? OR nama_kursus LIKE ? OR level LIKE ? ORDER BY id_kursus DESC";
        List<Kursus> list = new ArrayList<Kursus>();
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
