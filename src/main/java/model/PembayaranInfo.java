package model;

import java.math.BigDecimal;
import java.sql.Date;

public class PembayaranInfo {

    private final int idPembayaran;
    private final String nim;
    private final String namaPeserta;
    private final String namaKursus;
    private final String namaKelas;
    private final Date tanggalBayar;
    private final BigDecimal nominal;
    private final String metode;
    private final String status;

    public PembayaranInfo(int idPembayaran, String nim, String namaPeserta,
            String namaKursus, String namaKelas, Date tanggalBayar,
            BigDecimal nominal, String metode, String status) {
        this.idPembayaran = idPembayaran;
        this.nim = nim;
        this.namaPeserta = namaPeserta;
        this.namaKursus = namaKursus;
        this.namaKelas = namaKelas;
        this.tanggalBayar = tanggalBayar;
        this.nominal = nominal;
        this.metode = metode;
        this.status = status;
    }

    public int getIdPembayaran() { return idPembayaran; }
    public String getNim() { return nim; }
    public String getNamaPeserta() { return namaPeserta; }
    public String getNamaKursus() { return namaKursus; }
    public String getNamaKelas() { return namaKelas; }
    public Date getTanggalBayar() { return tanggalBayar; }
    public BigDecimal getNominal() { return nominal; }
    public String getMetode() { return metode; }
    public String getStatus() { return status; }
}
