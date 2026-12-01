
package model;

public class Kelas {

    private int idKelas;
    private String namaKelas;
    private String kodeKursus;
    private int idInstruktur;
    private String jadwal;
    private int kapasitas;
    private String status;

    public Kelas(int idKelas, String namaKelas,
            String kodeKursus, int idInstruktur,
            String jadwal, int kapasitas, String status) {

        this.idKelas = idKelas;
        setNamaKelas(namaKelas);
        setKodeKursus(kodeKursus);
        setIdInstruktur(idInstruktur);
        setJadwal(jadwal);
        setKapasitas(kapasitas);
        setStatus(status);
    }

    public int getIdKelas() {
        return idKelas;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        if (namaKelas == null || namaKelas.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kelas wajib diisi");
        }
        this.namaKelas = namaKelas.trim();
    }

    public String getKodeKursus() {
        return kodeKursus;
    }

    public void setKodeKursus(String kodeKursus) {
        if (kodeKursus == null || kodeKursus.trim().isEmpty()) {
            throw new IllegalArgumentException("Kursus wajib dipilih");
        }
        this.kodeKursus = kodeKursus.trim();
    }

    public int getIdInstruktur() {
        return idInstruktur;
    }

    public void setIdInstruktur(int idInstruktur) {
        if (idInstruktur <= 0) {
            throw new IllegalArgumentException("Instruktur wajib dipilih");
        }
        this.idInstruktur = idInstruktur;
    }

    public String getJadwal() {
        return jadwal;
    }

    public void setJadwal(String jadwal) {
        if (jadwal == null || jadwal.trim().isEmpty()) {
            throw new IllegalArgumentException("Jadwal wajib diisi");
        }
        this.jadwal = jadwal.trim();
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0");
        }
        this.kapasitas = kapasitas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!"AKTIF".equals(status) && !"NONAKTIF".equals(status)) {
            throw new IllegalArgumentException("Status kelas tidak valid");
        }
        this.status = status;
    }
}
