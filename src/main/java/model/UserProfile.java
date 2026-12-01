
package model;

public class UserProfile {

    private int idUser;
    private String username, role;
    private boolean aktif;
    private String namaLengkap, email, noHp, fotoProfil;

    public int getIdUser() { return idUser; }
    public void setIdUser(int v) { idUser = v; }

    public String getUsername() { return username; }
    public void setUsername(String v) { username = v; }

    public String getRole() { return role; }
    public void setRole(String v) { role = v; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean v) { aktif = v; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String v) { namaLengkap = v; }

    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String v) { noHp = v; }

    public String getFotoProfil() { return fotoProfil; }
    public void setFotoProfil(String v) { fotoProfil = v; }
}
