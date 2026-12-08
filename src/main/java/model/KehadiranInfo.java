package model;

import java.sql.Date;

public class KehadiranInfo {

    private final int idKehadiran;
    private final int idPendaftaran;
    private final String nim;
    private final String namaPeserta;
    private final String namaKelas;
    private final String namaKursus;
    private final int pertemuan;
    private final Date tanggal;
    private final String status;
    private final String keterangan;

    public KehadiranInfo(int idKehadiran, int idPendaftaran, String nim,
            String namaPeserta, String namaKelas, String namaKursus,
            int pertemuan, Date tanggal, String status, String keterangan) {
        this.idKehadiran = idKehadiran;
        this.idPendaftaran = idPendaftaran;
        this.nim = nim;
        this.namaPeserta = namaPeserta;
        this.namaKelas = namaKelas;
        this.namaKursus = namaKursus;
        this.pertemuan = pertemuan;
        this.tanggal = tanggal;
        this.status = status;
        this.keterangan = keterangan;
    }

    public int getIdKehadiran() { return idKehadiran; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public String getNim() { return nim; }
    public String getNamaPeserta() { return namaPeserta; }
    public String getNamaKelas() { return namaKelas; }
    public String getNamaKursus() { return namaKursus; }
    public int getPertemuan() { return pertemuan; }
    public Date getTanggal() { return tanggal; }
    public String getStatus() { return status; }
    public String getKeterangan() { return keterangan; }
}
