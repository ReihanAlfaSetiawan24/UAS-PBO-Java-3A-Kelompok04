package model;

/**
 * Model akun pengguna aplikasi (ENCAPSULATION).
 * Password TIDAK disimpan di objek ini, hanya dipakai saat login.
 */
public class Pengguna {

    private int idPengguna;
    private String username;
    private String namaLengkap;
    private String role; // ADMIN atau KASIR

    public Pengguna(int idPengguna, String username, String namaLengkap, String role) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.role = role;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return namaLengkap + " (" + role + ")";
    }
}
