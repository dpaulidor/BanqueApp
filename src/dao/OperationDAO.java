package dao;

	import static dao.DatabaseConnection.getConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import model.Operation;

	public class OperationDAO {

	    public void ajouter(Operation op) {
	        String sql = "INSERT INTO operations (type, montant, date, compte_id) VALUES (?, ?, ?, ?)";

	        try (Connection conn = getConnection();
	             PreparedStatement stmt = conn.prepareStatement(sql)) {

	            stmt.setString(1, op.getType());
	            stmt.setDouble(2, op.getMontant());
	            stmt.setTimestamp(3, Timestamp.valueOf(op.getDate()));
	            stmt.setInt(4, op.getCompteId());
	            stmt.executeUpdate();

	            System.out.println("Opération enregistrée : " + op);

	        } catch (SQLException e) {
	            System.out.println("Erreur ajout opération : " + e.getMessage());
	        }
	    }

	    public List<Operation> getByCompte(int compteId) {
	        List<Operation> list = new ArrayList<>();
	        String sql = "SELECT * FROM operations WHERE compte_id = ? ORDER BY date DESC";

	        try (Connection conn = getConnection();
	             PreparedStatement stmt = conn.prepareStatement(sql)) {

	            stmt.setInt(1, compteId);
	            ResultSet rs = stmt.executeQuery();

	            while (rs.next()) {
	                Operation op = new Operation();
	                op.setId(rs.getInt("id"));
	                op.setType(rs.getString("type"));
	                op.setMontant(rs.getDouble("montant"));
	                op.setDate(rs.getTimestamp("date").toLocalDateTime());
	                op.setCompteId(rs.getInt("compte_id"));
	                list.add(op);
	            }

	        } catch (SQLException e) {
	            System.out.println("Erreur récupération opérations : " + e.getMessage());
	        }
	        return list;
	    }
	}


