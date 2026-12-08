package model;

import java.math.BigDecimal;
import java.sql.Date;

public class Pembayaran {

    private int idPembayaran;
    private int idPendaftaran;
    private Date tanggalBayar;
    private BigDecimal nominal;
    private String metode;
    private String status;

    public Pembayaran() {
    }

    public Pembayaran(int idPembayaran, int idPendaftaran, Date tanggalBayar,
            BigDecimal nominal, String metode, String status) {
        this.idPembayaran = idPembayaran;
        this.idPendaftaran = idPendaftaran;
        this.tanggalBayar = tanggalBayar;
        this.nominal = nominal;
        this.metode = metode;
        this.status = status;
    }

    public int getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(int idPembayaran) { this.idPembayaran = idPembayaran; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int idPendaftaran) { this.idPendaftaran = idPendaftaran; }
    public Date getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(Date tanggalBayar) { this.tanggalBayar = tanggalBayar; }
    public BigDecimal getNominal() { return nominal; }
    public void setNominal(BigDecimal nominal) { this.nominal = nominal; }
    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
