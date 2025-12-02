package ui;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;

import dao.ClientDAO;
import model.Client;

public class ClientFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private ClientDAO clientDAO;
    private JTable table;
    private DefaultTableModel model;

    public ClientFrame() {
        clientDAO = new ClientDAO();
        setTitle("Gestion des Clients");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // --- Table model ---
        model = new DefaultTableModel(new String[]{"ID", "Nom", "Email", "Téléphone"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Boutons ---
        JPanel buttonsPanel = new JPanel();
        JButton btnAdd = new JButton("Ajouter");
        JButton btnEdit = new JButton("Modifier");
        JButton btnDelete = new JButton("Supprimer");
        JButton btnRefresh = new JButton("Rafraîchir");

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnEdit);
        buttonsPanel.add(btnDelete);
        buttonsPanel.add(btnRefresh);

        add(buttonsPanel, BorderLayout.SOUTH);

        // Charger les clients au démarrage
        chargerClients();

        // Actions des boutons
        btnRefresh.addActionListener(_ -> chargerClients());
        btnDelete.addActionListener(_ -> supprimerClient());

        setVisible(true);
    }

    private void chargerClients() {
        model.setRowCount(0); // vider le tableau
        List<Client> clients = clientDAO.listerClients();
        for (Client c : clients) {
            model.addRow(new Object[]{
                    c.getId(), c.getNom(), c.getEmail(), c.getTelephone()
            });
        }
    }

    private void supprimerClient() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionne un client !");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        if (clientDAO.supprimerClient(id)) {
            JOptionPane.showMessageDialog(this, "Client supprimé !");
            chargerClients();
        }
    }
}
