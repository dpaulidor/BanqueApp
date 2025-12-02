package ui;

import dao.VirementDAO;
import model.User;
import model.Virement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RapportTransactionsFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel tableModel;
    private VirementDAO virementDAO = new VirementDAO();

    public RapportTransactionsFrame(User user) {
        setTitle("Rapports des Transactions");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(220, 230, 250)); // bleu pâle

        // HEADER
        JLabel lblTitle = new JLabel("Rapports des Transactions", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(new Color(0, 51, 102));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(lblTitle, BorderLayout.NORTH);

        // TABLEAU
        String[] columns = {"ID", "Compte Source", "Compte Destination", "Montant", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tableau non éditable
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(0, 102, 204));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(173, 216, 230));
        table.setGridColor(Color.LIGHT_GRAY);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Charger les transactions
        chargerTransactions();

        setVisible(true);
    }

    private void chargerTransactions() {
        tableModel.setRowCount(0);
        List<Virement> virements = virementDAO.getAllVirements();
        if (virements != null) {
            for (Virement v : virements) {
                Object[] row = {
                        v.getId(),
                        v.getCompteSource(),
                        v.getCompteDestinataire(),
                        v.getMontant(),
                        v.getDate()
                };
                tableModel.addRow(row);
            }
        }
    }
}
