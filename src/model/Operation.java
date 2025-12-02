package model;

	import java.time.LocalDateTime;

	public class Operation {
	    private int id;
	    private String type; // DEPOT, RETRAIT, VIREMENT
	    private double montant;
	    private LocalDateTime date;
	    private int compteId;

	    public Operation() {}

	    public Operation(String type, double montant, int compteId) {
	        this.type = type;
	        this.montant = montant;
	        this.compteId = compteId;
	        this.date = LocalDateTime.now();
	    }

	    public int getId() { return id; }
	    public void setId(int id) { this.id = id; }

	    public String getType() { return type; }
	    public void setType(String type) { this.type = type; }

	    public double getMontant() { return montant; }
	    public void setMontant(double montant) { this.montant = montant; }

	    public LocalDateTime getDate() { return date; }
	    public void setDate(LocalDateTime date) { this.date = date; }

	    public int getCompteId() { return compteId; }
	    public void setCompteId(int compteId) { this.compteId = compteId; }

	    @Override
	    public String toString() {
	        return "Operation{id=" + id + ", type='" + type + "', montant=" + montant +
	                ", date=" + date + ", compteId=" + compteId + "}";
	    }
	}


