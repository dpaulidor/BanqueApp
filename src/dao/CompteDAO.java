package dao;

import model.Compte;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompteDAO {

    // --- Ajouter un compte (retourne true si ok, et remplit l'id dans l'objet Compte si possible) ---
    public boolean ajouterCompte(Compte c) {
        String sql = "INSERT INTO comptes (numero, type, solde, client_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getNumero());
            ps.setString(2, c.getType());
            ps.setDouble(3, c.getSolde());
            ps.setInt(4, c.getClientId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        c.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur ajout compte : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // --- Modifier un compte ---
    public boolean modifierCompte(Compte c) {
        String sql = "UPDATE comptes SET numero = ?, type = ?, solde = ?, client_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getNumero());
            ps.setString(2, c.getType());
            ps.setDouble(3, c.getSolde());
            ps.setInt(4, c.getClientId());
            ps.setInt(5, c.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur modification compte : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // --- Supprimer un compte ---
    public boolean supprimerCompte(int id) {
        String sql = "DELETE FROM comptes WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erreur suppression compte : " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // --- Récupérer tous les comptes ---
    public List<Compte> getAllComptes() {
        List<Compte> comptes = new ArrayList<>();
        String sql = "SELECT id, numero, type, solde, client_id FROM comptes ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Compte c = new Compte(
                        rs.getInt("id"),
                        rs.getString("numero"),
                        rs.getString("type"),
                        rs.getDouble("solde"),
                        rs.getInt("client_id")
                );
                comptes.add(c);
            }

        } catch (SQLException e) {
            System.err.println("Erreur lecture comptes : " + e.getMessage());
            e.printStackTrace();
        }
        return comptes;
    }

    // --- Récupérer un compte par id ---
    public Compte chercherParId(int id) {
        String sql = "SELECT id, numero, type, solde, client_id FROM comptes WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Compte(
                        rs.getInt("id"),
                        rs.getString("numero"),
                        rs.getString("type"),
                        rs.getDouble("solde"),
                        rs.getInt("client_id")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur chercher compte : " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<Compte> rechercherComptes(String keyword) {
        List<Compte> comptes = new ArrayList<>();
        if (keyword == null) keyword = "";

        String sql = "SELECT c.id, c.numero, c.type, c.solde, c.client_id " +
                     "FROM comptes c " +
                     "LEFT JOIN clients cl ON c.client_id = cl.id " +
                     "WHERE c.id LIKE ? OR c.numero LIKE ? OR c.type LIKE ? OR cl.nom LIKE ? " +
                     "ORDER BY c.id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String kw = "$ %" + keyword + " $ %";
            ps.setString(1, kw); // recherche sur l'ID comme texte
            ps.setString(2, kw); // recherche sur le numéro
            ps.setString(3, kw); // recherche sur le type
            ps.setString(4, kw); // recherche sur le nom du client

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Compte c = new Compte(
                            rs.getInt("id"),
                            rs.getString("numero"),
                            rs.getString("type"),
                            rs.getDouble("solde"),
                            rs.getInt("client_id")
                    );
                    comptes.add(c);
                }
            }

        } catch (SQLException e) {
            System.err.println("Erreur recherche comptes : " + e.getMessage());
            e.printStackTrace();
        }
        return comptes;
    }
}  
