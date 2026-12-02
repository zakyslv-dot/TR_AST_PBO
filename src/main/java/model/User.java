package model;

public class User {
    private final int idUser;
    private final String username;
    private final String namaLengkap;
    private final String role;

    public User(int idUser, String username, String namaLengkap, String role) {
        this.idUser = idUser;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.role = role;
    }

    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getNamaLengkap() { return namaLengkap == null ? username : namaLengkap; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "admin".equalsIgnoreCase(role); }
}

