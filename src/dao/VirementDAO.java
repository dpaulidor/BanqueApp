package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Virement;

public class VirementDAO {

    // --- Vérifie le solde du compte ---
    private double getSolde(Connection conn, int compteId) throws SQLException {
        String sql = "SELECT solde FROM comptes WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, compteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("solde");
                }
            }
        }
        return -1;
    }

    // --- Effectuer un virement bancaire ---
    public boolean effectuerVirement(int sourceId, int destinataireId, double montant) {
        String debitSQL  = "UPDATE comptes SET solde = solde - ? WHERE id = ?";
        String creditSQL = "UPDATE comptes SET solde = solde + ? WHERE id = ?";
        String logSQL    =
            "INSERT INTO virements (compte_source, compte_destinataire, montant, date_virement) " +
            "VALUES (?, ?, ?, NOW())";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            // Vérifier solde du compte source
            double soldeSource = getSolde(conn, sourceId);
            if (soldeSource < montant) {
                conn.rollback();
                return false;
            }

            // Débiter source
            try (PreparedStatement ps = conn.prepareStatement(debitSQL)) {
                ps.setDouble(1, montant);
                ps.setInt(2, sourceId);
                ps.executeUpdate();
            }

            // Créditer destinataire
            try (PreparedStatement ps = conn.prepareStatement(creditSQL)) {
                ps.setDouble(1, montant);
                ps.setInt(2, destinataireId);
                ps.executeUpdate();
            }

            // Logger le virement
            try (PreparedStatement ps = conn.prepareStatement(logSQL)) {
                ps.setInt(1, sourceId);
                ps.setInt(2, destinataireId);
                ps.setDouble(3, montant);
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- Afficher tous les virements ---
    public List<Virement> getAllVirements() {
        List<Virement> list = new ArrayList<>();

        String sql = "SELECT * FROM virements ORDER BY date_virement DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Virement v = new Virement(
                    rs.getInt("id"),
                    rs.getInt("compte_source"),
                    rs.getInt("compte_destinataire"),
                    rs.getDouble("montant"),
                    rs.getTimestamp("date_virement")
                );
                list.add(v);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}
