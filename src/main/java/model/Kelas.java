package model;

import java.sql.Date;

public class Kelas {

    private int idKelas;
    private String namaKelas;
    private int idKursus;
    private String kodeKursus;
    private int idInstruktur;
    private String namaInstruktur;
    private Date tanggalMulai;
    private int kapasitas;

    public Kelas(int idKelas, String namaKelas,
            int idKursus, String kodeKursus,
            int idInstruktur, String namaInstruktur,
            Date tanggalMulai, int kapasitas) {
        this.idKelas = idKelas;
        this.idKursus = idKursus;
        this.kodeKursus = kodeKursus;
        this.idInstruktur = idInstruktur;
        this.namaInstruktur = namaInstruktur;
        this.tanggalMulai = tanggalMulai;
        setNamaKelas(namaKelas);
        setKapasitas(kapasitas);
    }

    public int getIdKelas() { return idKelas; }
    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) {
        if (namaKelas == null || namaKelas.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kelas wajib diisi");
        }
        this.namaKelas = namaKelas.trim();
    }
    public int getIdKursus() { return idKursus; }
    public String getKodeKursus() { return kodeKursus; }
    public int getIdInstruktur() { return idInstruktur; }
    public String getNamaInstruktur() { return namaInstruktur; }
    public Date getTanggalMulai() { return tanggalMulai; }
    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(int kapasitas) {
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0");
        }
        this.kapasitas = kapasitas;
    }
    public void setIdKursus(int idKursus) { this.idKursus = idKursus; }
    public void setIdInstruktur(int idInstruktur) { this.idInstruktur = idInstruktur; }
    public void setKodeKursus(String kodeKursus) { this.kodeKursus = kodeKursus; }
    public void setNamaInstruktur(String namaInstruktur) { this.namaInstruktur = namaInstruktur; }
}
