package dao;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Pendaftaran;
import model.PendaftaranInfo;

public class PendaftaranDAO {

    private static final String SELECT_DASAR
            = "SELECT p.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, "
            + "kls.nama_kelas, krs.nama_kursus, ins.nama AS nama_instruktur, "
            + "p.tanggal_daftar, p.status AS status_pendaftaran "
            + "FROM pendaftaran p "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
            + "INNER JOIN instruktur ins ON kls.id_instruktur = ins.id_instruktur ";

    private PendaftaranInfo mapRow(ResultSet rs) throws SQLException {
        return new PendaftaranInfo(
                rs.getInt("id_pendaftaran"),
                rs.getString("nim"),
                rs.getString("nama_peserta"),
                rs.getString("nama_kelas"),
                rs.getString("nama_kursus"),
                rs.getString("nama_instruktur"),
                rs.getDate("tanggal_daftar"),
                rs.getString("status_pendaftaran")
        );
    }

    public List<PendaftaranInfo> findAll() throws SQLException {
        List<PendaftaranInfo> data = new ArrayList<PendaftaranInfo>();
        String sql = SELECT_DASAR + "ORDER BY p.id_pendaftaran DESC";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                data.add(mapRow(rs));
            }
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
        return data;
    }

    public List<PendaftaranInfo> search(String keyword) throws SQLException {
        List<PendaftaranInfo> data = new ArrayList<PendaftaranInfo>();
        String sql = SELECT_DASAR
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? "
                + "OR krs.nama_kursus LIKE ? OR ins.nama LIKE ? OR p.status LIKE ? "
                + "ORDER BY p.id_pendaftaran DESC";
        String pattern = "%" + keyword.trim() + "%";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, pattern);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                data.add(mapRow(rs));
            }
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
        return data;
    }

    public Pendaftaran findById(int idPendaftaran) throws SQLException {
        String sql = "SELECT id_pendaftaran, id_peserta, id_kelas, tanggal_daftar, status FROM pendaftaran WHERE id_pendaftaran=?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPendaftaran);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new Pendaftaran(
                        rs.getInt("id_pendaftaran"),
                        rs.getInt("id_peserta"),
                        rs.getInt("id_kelas"),
                        rs.getDate("tanggal_daftar"),
                        rs.getString("status"));
            }
            return null;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean existsDuplicate(int idPeserta, int idKelas, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pendaftaran WHERE id_peserta=? AND id_kelas=? AND status <> 'BATAL'";
        if (excludeId != null) {
            sql += " AND id_pendaftaran <> ?";
        }
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPeserta);
            ps.setInt(2, idKelas);
            if (excludeId != null) {
                ps.setInt(3, excludeId.intValue());
            }
            rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public int insert(Pendaftaran p) throws SQLException {
        String sql = "INSERT INTO pendaftaran (id_peserta, id_kelas, tanggal_daftar, status) VALUES (?, ?, ?, ?)";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, p.getIdPeserta());
            ps.setInt(2, p.getIdKelas());
            ps.setDate(3, p.getTanggalDaftar());
            ps.setString(4, p.getStatus());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean update(Pendaftaran p) throws SQLException {
        String sql = "UPDATE pendaftaran SET id_peserta=?, id_kelas=?, tanggal_daftar=?, status=? WHERE id_pendaftaran=?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, p.getIdPeserta());
            ps.setInt(2, p.getIdKelas());
            ps.setDate(3, p.getTanggalDaftar());
            ps.setString(4, p.getStatus());
            ps.setInt(5, p.getIdPendaftaran());
            return ps.executeUpdate() == 1;
        } finally {
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean delete(int idPendaftaran) throws SQLException {
        String sql = "DELETE FROM pendaftaran WHERE id_pendaftaran=?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPendaftaran);
            return ps.executeUpdate() == 1;
        } finally {
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean hasPembayaran(int idPendaftaran) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pembayaran WHERE id_pendaftaran=?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPendaftaran);
            rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }
}
