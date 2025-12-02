package model;



	import java.util.Date;

	public class Virement {
	    private int id;
	    private int compteSource;
	    private int compteDestinataire;
	    private double montant;
	    private Date date;

	    public Virement() {}

	    public Virement(int id, int compteSource, int compteDestinataire, double montant, Date date) {
	        this.id = id;
	        this.compteSource = compteSource;
	        this.compteDestinataire = compteDestinataire;
	        this.montant = montant;
	        this.date = date;
	    }

	    // --- Getters et Setters ---
	    public int getId() { return id; }
	    public void setId(int id) { this.id = id; }

	    public int getCompteSource() { return compteSource; }
	    public void setCompteSource(int compteSource) { this.compteSource = compteSource; }

	    public int getCompteDestinataire() { return compteDestinataire; }
	    public void setCompteDestinataire(int compteDestinataire) { this.compteDestinataire = compteDestinataire; }

	    public double getMontant() { return montant; }
	    public void setMontant(double montant) { this.montant = montant; }

	    public Date getDate() { return date; }
	    public void setDate(Date date) { this.date = date; }
	}


