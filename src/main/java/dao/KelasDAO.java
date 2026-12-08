package dao;

import config.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Kelas;

public class KelasDAO {

    public boolean insert(Kelas k) throws SQLException {
        String sql = "INSERT INTO kelas (id_kursus, id_instruktur, nama_kelas, tanggal_mulai, kapasitas) "
                + "VALUES (?, ?, ?, CURDATE(), ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdKursus());
            ps.setInt(2, k.getIdInstruktur());
            ps.setString(3, k.getNamaKelas());
            ps.setInt(4, k.getKapasitas());
            return ps.executeUpdate() == 1;
        }
    }

    private Kelas mapRow(ResultSet rs) throws SQLException {
        return new Kelas(
                rs.getInt("id_kelas"),
                rs.getString("nama_kelas"),
                rs.getInt("id_kursus"),
                rs.getString("kode_kursus"),
                rs.getInt("id_instruktur"),
                rs.getString("nama_instruktur"),
                rs.getDate("tanggal_mulai"),
                rs.getInt("kapasitas")
        );
    }

    private static final String SELECT_BASE
            = "SELECT k.id_kelas, k.nama_kelas, k.id_kursus, krs.kode_kursus, "
            + "k.id_instruktur, ins.nama AS nama_instruktur, k.tanggal_mulai, k.kapasitas "
            + "FROM kelas k "
            + "INNER JOIN kursus krs ON k.id_kursus = krs.id_kursus "
            + "INNER JOIN instruktur ins ON k.id_instruktur = ins.id_instruktur ";

    public List<Kelas> findAll() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY k.id_kelas DESC";
        List<Kelas> list = new ArrayList<Kelas>();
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
        String sql = "UPDATE kelas SET id_kursus=?, id_instruktur=?, nama_kelas=?, kapasitas=? WHERE id_kelas=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdKursus());
            ps.setInt(2, k.getIdInstruktur());
            ps.setString(3, k.getNamaKelas());
            ps.setInt(4, k.getKapasitas());
            ps.setInt(5, k.getIdKelas());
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
        String sql = SELECT_BASE
                + "WHERE k.nama_kelas LIKE ? OR krs.kode_kursus LIKE ? OR ins.nama LIKE ? "
                + "ORDER BY k.id_kelas DESC";
        List<Kelas> list = new ArrayList<Kelas>();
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
