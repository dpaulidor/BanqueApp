package model;

public class User {
    private int id;
    private String username;
    private String password;
    private String role;
    private String nom;

    public User(int id, String username, String password, String nom, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nom = nom;
        this.role = role;
    }

    public User(String username, String password, String nom, String role) {
        this.username = username;
        this.password = password;
        this.nom = nom;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getNom() { return nom; }
    public String getRole() { return role; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', nom='" + nom + "', role='" + role + "'}";
    }
}
