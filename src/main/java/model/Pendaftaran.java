package model;

import java.sql.Date;

public class Pendaftaran {

    private int idPendaftaran;
    private int idPeserta;
    private int idKelas;
    private Date tanggalDaftar;
    private String status;

    public Pendaftaran() {
    }

    public Pendaftaran(int idPendaftaran, int idPeserta, int idKelas, Date tanggalDaftar, String status) {
        this.idPendaftaran = idPendaftaran;
        this.idPeserta = idPeserta;
        this.idKelas = idKelas;
        this.tanggalDaftar = tanggalDaftar;
        this.status = status;
    }

    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int idPendaftaran) { this.idPendaftaran = idPendaftaran; }
    public int getIdPeserta() { return idPeserta; }
    public void setIdPeserta(int idPeserta) { this.idPeserta = idPeserta; }
    public int getIdKelas() { return idKelas; }
    public void setIdKelas(int idKelas) { this.idKelas = idKelas; }
    public Date getTanggalDaftar() { return tanggalDaftar; }
    public void setTanggalDaftar(Date tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
