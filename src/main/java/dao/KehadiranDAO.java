package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;
import model.KehadiranInfo;

public class KehadiranDAO {

    private static final String SELECT_DASAR
            = "SELECT kh.id_kehadiran, kh.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, "
            + "kls.nama_kelas, krs.nama_kursus, kh.pertemuan, kh.tanggal, kh.status, kh.keterangan "
            + "FROM kehadiran kh "
            + "INNER JOIN pendaftaran p ON kh.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus ";

    private KehadiranInfo mapRow(ResultSet rs) throws SQLException {
        return new KehadiranInfo(
                rs.getInt("id_kehadiran"),
                rs.getInt("id_pendaftaran"),
                rs.getString("nim"),
                rs.getString("nama_peserta"),
                rs.getString("nama_kelas"),
                rs.getString("nama_kursus"),
                rs.getInt("pertemuan"),
                rs.getDate("tanggal"),
                rs.getString("status"),
                rs.getString("keterangan")
        );
    }

    public List<KehadiranInfo> findAll() throws SQLException {
        List<KehadiranInfo> data = new ArrayList<KehadiranInfo>();
        String sql = SELECT_DASAR + "ORDER BY kh.id_kehadiran DESC";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(mapRow(rs));
            }
        }
        return data;
    }

    public List<KehadiranInfo> search(String keyword) throws SQLException {
        List<KehadiranInfo> data = new ArrayList<KehadiranInfo>();
        String sql = SELECT_DASAR
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? "
                + "OR krs.nama_kursus LIKE ? OR kh.status LIKE ? OR kh.keterangan LIKE ? "
                + "ORDER BY kh.id_kehadiran DESC";
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(mapRow(rs));
                }
            }
        }
        return data;
    }

    public Kehadiran findById(int idKehadiran) throws SQLException {
        String sql = "SELECT id_kehadiran, id_pendaftaran, pertemuan, tanggal, status, keterangan "
                + "FROM kehadiran WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKehadiran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Kehadiran(
                            rs.getInt("id_kehadiran"),
                            rs.getInt("id_pendaftaran"),
                            rs.getInt("pertemuan"),
                            rs.getDate("tanggal"),
                            rs.getString("status"),
                            rs.getString("keterangan"));
                }
                return null;
            }
        }
    }

    public boolean existsDuplicate(int idPendaftaran, int pertemuan, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kehadiran WHERE id_pendaftaran=? AND pertemuan=?";
        if (excludeId != null) {
            sql += " AND id_kehadiran <> ?";
        }
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            ps.setInt(2, pertemuan);
            if (excludeId != null) {
                ps.setInt(3, excludeId.intValue());
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public boolean hasByPendaftaran(int idPendaftaran) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kehadiran WHERE id_pendaftaran=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPendaftaran);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public int insert(Kehadiran k) throws SQLException {
        String sql = "INSERT INTO kehadiran (id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        }
    }

    public boolean update(Kehadiran k) throws SQLException {
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, tanggal=?, status=?, keterangan=? "
                + "WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            ps.setInt(6, k.getIdKehadiran());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int idKehadiran) throws SQLException {
        String sql = "DELETE FROM kehadiran WHERE id_kehadiran=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKehadiran);
            return ps.executeUpdate() == 1;
        }
    }
}
