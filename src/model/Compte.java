package model;

public class Compte {

    private int id;
    private String numero;
    private String type;
    private double solde;
    private int clientId;

    public Compte() {}

    public Compte(int id, String numero, String type, double solde, int clientId) {
        this.id = id;
        this.numero = numero;
        this.type = type;
        this.solde = solde;
        this.clientId = clientId;
    }

    public Compte(String numero, String type, double solde, int clientId) {
        this.numero = numero;
        this.type = type;
        this.solde = solde;
        this.clientId = clientId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getSolde() { return solde; }
    public void setSolde(double solde) { this.solde = solde; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    @Override
    public String toString() {
        return numero + " | Solde: " + solde + " $";
    }
}
