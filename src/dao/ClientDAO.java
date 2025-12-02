package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.Client;

public class ClientDAO {

    // --- Ajouter un client ---
    public boolean ajouterClient(Client client) {
        String sql = "INSERT INTO clients(nom, prenom, email, telephone) VALUES(?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, client.getNom());
            stmt.setString(2, client.getPrenom());
            stmt.setString(3, client.getEmail());
            stmt.setString(4, client.getTelephone());

            int lignes = stmt.executeUpdate();

            if (lignes > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        client.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Erreur ajout client : " + e.getMessage());
        }
        return false;
    }

    // --- Lister tous les clients ---
    public List<Client> listerClients() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Client c = new Client(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("telephone")
                );
                clients.add(c);
            }

        } catch (SQLException e) {
            System.out.println("Erreur liste clients : " + e.getMessage());
        }
        return clients;
    }

    // --- Modifier un client ---
    public boolean modifierClient(Client client) {

        String sql = "UPDATE clients SET nom = ?, prenom = ?, email = ?, telephone = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, client.getNom());
            stmt.setString(2, client.getPrenom());
            stmt.setString(3, client.getEmail());
            stmt.setString(4, client.getTelephone());
            stmt.setInt(5, client.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erreur modification client : " + e.getMessage());
        }

        return false;
    }

    // --- Supprimer un client ---
    public boolean supprimerClient(int id) {
        String sql = "DELETE FROM clients WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erreur suppression client : " + e.getMessage());
        }

        return false;
    }

    // --- Chercher un client par email ---
    public Client chercherClientParEmail(String email) {
        String sql = "SELECT * FROM clients WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Client(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("email"),
                            rs.getString("telephone")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Erreur recherche client : " + e.getMessage());
        }

        return null;
    }

    // --- Rechercher clients : nom, prenom, email, telephone ---
    public List<Client> rechercherClients(String keyword) {
        List<Client> clients = new ArrayList<>();

        String sql = """
            SELECT * FROM clients
            WHERE nom LIKE ?
               OR prenom LIKE ?
               OR email LIKE ?
               OR telephone LIKE ?
               OR id LIKE ?
            ORDER BY id DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String key = "%" + keyword + "%";

            stmt.setString(1, key);
            stmt.setString(2, key);
            stmt.setString(3, key);
            stmt.setString(4, key);
            stmt.setString(5, key);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Client c = new Client(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("telephone")
                );
                clients.add(c);
            }

        } catch (SQLException e) {
            System.out.println("Erreur recherche clients : " + e.getMessage());
        }

        return clients;
    }

    // Méthodes wrapper (pour la compatibilité avec l'énoncé)
    public Client chercherParId(int id) {
        String sql = "SELECT * FROM clients WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Client(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("email"),
                            rs.getString("telephone")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Erreur recherche client par ID : " + e.getMessage());
        }
        return null;
    }
    public List<Client> getAllClients() { return listerClients(); }
}
