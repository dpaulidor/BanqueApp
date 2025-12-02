package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.CompteDAO;
import model.Compte;
import model.User;

public class OperationsComptesFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private User user;
    private CompteDAO compteDAO;
    private JTable table;
    private DefaultTableModel tableModel;

    public OperationsComptesFrame(User user) {
        this.user = user;
        this.compteDAO = new CompteDAO();

        setTitle("Opérations sur les comptes");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initComponents();
        chargerComptes();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // --- HEADER ---
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnBack = new JButton("←");
        btnBack.setFont(new Font("Arial", Font.BOLD, 20));
        btnBack.setForeground(Color.WHITE);
        btnBack.setBackground(new Color(0, 102, 204));
        btnBack.setFocusPainted(false);
        btnBack.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(_ -> {
            dispose();
            new GestionComptesFrame(user);
        });
        header.setBackground(new Color(0, 102, 204));
        header.add(btnBack);
        add(header, BorderLayout.NORTH);

        // --- TABLE DES COMPTES ---
        String[] cols = {"ID", "Numéro", "Solde", "Client ID"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // --- BOUTONS ---
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        JButton btnCredit = new JButton("Créditer");
        JButton btnDebit = new JButton("Débiter");
        JButton btnVirement = new JButton("Virement");

        styliser(btnCredit);
        styliser(btnDebit);
        styliser(btnVirement);
        pnlButtons.add(btnCredit);
        pnlButtons.add(btnDebit);
        pnlButtons.add(btnVirement);
        add(pnlButtons, BorderLayout.SOUTH);

        // --- ACTIONS ---
        btnCredit.addActionListener(_ -> actionCrediter());
        btnDebit.addActionListener(_ -> actionDebiter());
        btnVirement.addActionListener(_ -> actionVirement());
    }

    private void chargerComptes() {
        tableModel.setRowCount(0);
        for (Compte c : compteDAO.getAllComptes()) {
            Object[] row = {c.getId(), c.getNumero(), c.getSolde(), c.getClientId()};
            tableModel.addRow(row);
        }
    }

    private void styliser(JButton b) {
        b.setBackground(new Color(0, 102, 204));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // --- ACTIONS DES BOUTONS ---
    private void actionCrediter() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un compte !", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int compteId = (int) tableModel.getValueAt(selectedRow, 0);
        Compte c = compteDAO.chercherParId(compteId); // <-- correction ici

        String montantStr = JOptionPane.showInputDialog(this, "Montant à créditer :");
        if (montantStr == null) return;

        try {
            double montant = Double.parseDouble(montantStr);
            if (montant <= 0) throw new NumberFormatException();

            c.setSolde(c.getSolde() + montant);
            compteDAO.modifierCompte(c);
            chargerComptes();
            JOptionPane.showMessageDialog(this, "Crédit effectué avec succès !");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Montant invalide !", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionDebiter() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un compte !", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int compteId = (int) tableModel.getValueAt(selectedRow, 0);
        Compte c = compteDAO.chercherParId(compteId); // <-- correction ici

        String montantStr = JOptionPane.showInputDialog(this, "Montant à débiter :");
        if (montantStr == null) return;

        try {
            double montant = Double.parseDouble(montantStr);
            if (montant <= 0 || montant > c.getSolde()) {
                JOptionPane.showMessageDialog(this, "Montant invalide ou supérieur au solde !", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            c.setSolde(c.getSolde() - montant);
            compteDAO.modifierCompte(c);
            chargerComptes();
            JOptionPane.showMessageDialog(this, "Débit effectué avec succès !");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Montant invalide !", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionVirement() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un compte source !", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int sourceId = (int) tableModel.getValueAt(selectedRow, 0);
        Compte source = compteDAO.chercherParId(sourceId);

        // --- Créer un tableau de comptes destinataires (sauf le compte source) ---
        java.util.List<Compte> comptes = compteDAO.getAllComptes();
        java.util.List<Compte> comptesDest = new java.util.ArrayList<>();
        for (Compte c : comptes) {
            if (c.getId() != sourceId) {
                comptesDest.add(c);
            }
        }

        if (comptesDest.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun compte destinataire disponible !", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // --- Préparer un tableau affichage pour selection ---
        String[] options = new String[comptesDest.size()];
        for (int i = 0; i < comptesDest.size(); i++) {
            Compte c = comptesDest.get(i);
            options[i] = "ID: " + c.getId() + " | Numéro: " + c.getNumero() + " | Solde: " + c.getSolde() + " HTG";
        }

        // --- Afficher une boîte de dialogue avec choix du compte destinataire ---
        String choix = (String) JOptionPane.showInputDialog(
                this,
                "Sélectionnez le compte destinataire :",
                "Virement",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choix == null) return; // Annulé

        // --- Récupérer l'ID du compte choisi ---
        int destId = Integer.parseInt(choix.split("\\|")[0].trim().replace("ID: ", ""));
        Compte dest = compteDAO.chercherParId(destId);

        // --- Saisie du montant ---
        String montantStr = JOptionPane.showInputDialog(this, "Montant à virer :");
        if (montantStr == null) return;

        try {
            double montant = Double.parseDouble(montantStr);
            if (montant <= 0 || montant > source.getSolde()) {
                JOptionPane.showMessageDialog(this, "Montant invalide ou supérieur au solde !", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // --- Effectuer le virement ---
            source.setSolde(source.getSolde() - montant);
            dest.setSolde(dest.getSolde() + montant);

            compteDAO.modifierCompte(source);
            compteDAO.modifierCompte(dest);
            chargerComptes();

            JOptionPane.showMessageDialog(this, "Virement effectué avec succès !");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valeur numérique invalide !", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

}
