package model;

import java.sql.Date;

public class PendaftaranInfo {

    private final int idPendaftaran;
    private final String nim;
    private final String namaPeserta;
    private final String namaKelas;
    private final String namaKursus;
    private final String namaInstruktur;
    private final Date tanggalDaftar;
    private final String status;

    public PendaftaranInfo(int idPendaftaran, String nim, String namaPeserta,
            String namaKelas, String namaKursus, String namaInstruktur,
            Date tanggalDaftar, String status) {
        this.idPendaftaran = idPendaftaran;
        this.nim = nim;
        this.namaPeserta = namaPeserta;
        this.namaKelas = namaKelas;
        this.namaKursus = namaKursus;
        this.namaInstruktur = namaInstruktur;
        this.tanggalDaftar = tanggalDaftar;
        this.status = status;
    }

    public int getIdPendaftaran() { return idPendaftaran; }
    public String getNim() { return nim; }
    public String getNamaPeserta() { return namaPeserta; }
    public String getNamaKelas() { return namaKelas; }
    public String getNamaKursus() { return namaKursus; }
    public String getNamaInstruktur() { return namaInstruktur; }
    public Date getTanggalDaftar() { return tanggalDaftar; }
    public String getStatus() { return status; }
}
