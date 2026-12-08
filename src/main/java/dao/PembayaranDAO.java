package dao;

import config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;
import model.PembayaranInfo;

public class PembayaranDAO {

    private static final String SELECT_DASAR
            = "SELECT pb.id_pembayaran, ps.nim, ps.nama AS nama_peserta, "
            + "krs.nama_kursus, kls.nama_kelas, pb.tanggal_bayar, pb.nominal, "
            + "pb.metode, pb.status AS status_pembayaran "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus ";

    public static class PendaftaranOption {
        public final int idPendaftaran;
        public final String label;
        public final BigDecimal biaya;
        public PendaftaranOption(int idPendaftaran, String label, BigDecimal biaya) {
            this.idPendaftaran = idPendaftaran;
            this.label = label;
            this.biaya = biaya;
        }
        public String toString() { return label; }
    }

    private PembayaranInfo mapRow(ResultSet rs) throws SQLException {
        return new PembayaranInfo(
                rs.getInt("id_pembayaran"),
                rs.getString("nim"),
                rs.getString("nama_peserta"),
                rs.getString("nama_kursus"),
                rs.getString("nama_kelas"),
                rs.getDate("tanggal_bayar"),
                rs.getBigDecimal("nominal"),
                rs.getString("metode"),
                rs.getString("status_pembayaran")
        );
    }

    public List<PembayaranInfo> findAll() throws SQLException {
        List<PembayaranInfo> data = new ArrayList<PembayaranInfo>();
        String sql = SELECT_DASAR + "ORDER BY pb.id_pembayaran DESC";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) { data.add(mapRow(rs)); }
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
        return data;
    }

    public List<PembayaranInfo> search(String keyword) throws SQLException {
        List<PembayaranInfo> data = new ArrayList<PembayaranInfo>();
        String sql = SELECT_DASAR
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR krs.nama_kursus LIKE ? "
                + "OR kls.nama_kelas LIKE ? OR pb.metode LIKE ? OR pb.status LIKE ? "
                + "ORDER BY pb.id_pembayaran DESC";
        String pattern = "%" + keyword.trim() + "%";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            for (int i = 1; i <= 6; i++) { ps.setString(i, pattern); }
            rs = ps.executeQuery();
            while (rs.next()) { data.add(mapRow(rs)); }
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
        return data;
    }

    public Pembayaran findById(int id) throws SQLException {
        String sql = "SELECT id_pembayaran, id_pendaftaran, tanggal_bayar, nominal, metode, status FROM pembayaran WHERE id_pembayaran=?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new Pembayaran(rs.getInt("id_pembayaran"), rs.getInt("id_pendaftaran"),
                        rs.getDate("tanggal_bayar"), rs.getBigDecimal("nominal"),
                        rs.getString("metode"), rs.getString("status"));
            }
            return null;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public List<PendaftaranOption> findPendaftaranOptions() throws SQLException {
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, kls.nama_kelas, krs.nama_kursus, krs.biaya "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
                + "WHERE p.status <> 'BATAL' ORDER BY p.id_pendaftaran DESC";
        List<PendaftaranOption> list = new ArrayList<PendaftaranOption>();
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id_pendaftaran");
                String label = "#" + id + " - " + rs.getString("nim") + " - " + rs.getString("nama_peserta")
                        + " (" + rs.getString("nama_kelas") + " / " + rs.getString("nama_kursus") + ")";
                list.add(new PendaftaranOption(id, label, rs.getBigDecimal("biaya")));
            }
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
        return list;
    }

    public BigDecimal getBiayaKursusByPendaftaran(int idPendaftaran) throws SQLException {
        String sql = "SELECT krs.biaya FROM pendaftaran p INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
                + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus WHERE p.id_pendaftaran=?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPendaftaran);
            rs = ps.executeQuery();
            if (rs.next()) return rs.getBigDecimal("biaya");
            return BigDecimal.ZERO;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public BigDecimal getTotalBayarLunas(int idPendaftaran, Integer excludeId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(nominal),0) FROM pembayaran WHERE id_pendaftaran=? AND status='LUNAS'";
        if (excludeId != null) sql += " AND id_pembayaran <> ?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPendaftaran);
            if (excludeId != null) ps.setInt(2, excludeId.intValue());
            rs = ps.executeQuery();
            rs.next();
            BigDecimal v = rs.getBigDecimal(1);
            return v == null ? BigDecimal.ZERO : v;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean existsDuplicate(int idPendaftaran, Date tanggalBayar, BigDecimal nominal, String metode, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pembayaran WHERE id_pendaftaran=? AND tanggal_bayar=? AND nominal=? AND metode=? AND status <> 'BATAL'";
        if (excludeId != null) sql += " AND id_pembayaran <> ?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, nominal);
            ps.setString(4, metode);
            if (excludeId != null) ps.setInt(5, excludeId.intValue());
            rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public int insert(Pembayaran p) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status) VALUES (?,?,?,?,?)";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, p.getIdPendaftaran());
            ps.setDate(2, p.getTanggalBayar());
            ps.setBigDecimal(3, p.getNominal());
            ps.setString(4, p.getMetode());
            ps.setString(5, p.getStatus());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
            return 0;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean update(Pembayaran p) throws SQLException {
        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, nominal=?, metode=?, status=? WHERE id_pembayaran=?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, p.getIdPendaftaran());
            ps.setDate(2, p.getTanggalBayar());
            ps.setBigDecimal(3, p.getNominal());
            ps.setString(4, p.getMetode());
            ps.setString(5, p.getStatus());
            ps.setInt(6, p.getIdPembayaran());
            return ps.executeUpdate() == 1;
        } finally {
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran=?";
        Connection conn = Database.getConnection();
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } finally {
            if (ps != null) try { ps.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }
}
