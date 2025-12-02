package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.CompteDAO;
import model.Compte;
import model.User;

public class GestionComptesFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel model;
    private CompteDAO compteDAO = new CompteDAO();
    private JLabel lblMessage;
    private JTextField txtSearch;

    public GestionComptesFrame(User user) {
        setTitle("Gérer les Comptes");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(245, 245, 245));
        setLayout(new BorderLayout(10, 10));

        // TOP PANEL
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245,245,245));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JButton btnBack = new JButton("← Retour");
        styleButton(btnBack);
        btnBack.addActionListener(_ -> {
            new MainFrame(user).setVisible(true);
            dispose();
        });
        topPanel.add(btnBack, BorderLayout.WEST);

        JLabel lblTitle = new JLabel("Gestion des Comptes", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        topPanel.add(lblTitle, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // CENTER PANEL
        JPanel centerPanel = new JPanel(null);
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        JLabel lblSearch = new JLabel("Rechercher :");
        lblSearch.setBounds(20, 15, 100, 25);
        centerPanel.add(lblSearch);

        txtSearch = new JTextField();
        txtSearch.setBounds(110, 15, 200, 25);

        // REAL-TIME SEARCH
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { searchCompte(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { searchCompte(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { searchCompte(); }
        });

        centerPanel.add(txtSearch);

        JButton btnSearch = new JButton("OK");
        styleButton(btnSearch);
        btnSearch.setBounds(320, 15, 60, 25);
        btnSearch.addActionListener(_ -> searchCompte());
        centerPanel.add(btnSearch);

        model = new DefaultTableModel(new String[]{"ID", "Numéro", "Type", "Solde", "Client ID"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(20, 60, 840, 300);
        centerPanel.add(scrollPane);

        add(centerPanel, BorderLayout.CENTER);

        // BOTTOM PANEL
     // ---- BOTTOM PANEL ----
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        bottomPanel.setPreferredSize(new Dimension(800, 120));
        bottomPanel.setBackground(Color.WHITE);


        JButton btnAdd = new JButton("Ajouter");
        JButton btnEdit = new JButton("Modifier");
        JButton btnDelete = new JButton("Supprimer");
//      JButton btnRefresh = new JButton("Actualiser");

        btnAdd.setBackground(new Color(0, 153, 0));
        btnEdit.setBackground(new Color(0, 51, 102));
        btnDelete.setBackground(new Color(204, 0, 0));
//      btnRefresh.setBackground(new Color(0, 102, 204));

        btnAdd.setForeground(Color.WHITE);
        btnEdit.setForeground(Color.WHITE);
        btnDelete.setForeground(Color.WHITE);
//      btnRefresh.setForeground(Color.WHITE);

        btnAdd.setFocusPainted(false);
        btnEdit.setFocusPainted(false);
        btnDelete.setFocusPainted(false);
//        btnRefresh.setFocusPainted(false);

        btnAdd.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEdit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDelete.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
//      btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(btnDelete);
//      bottomPanel.add(btnRefresh);

        lblMessage = new JLabel("", SwingConstants.CENTER);
        lblMessage.setForeground(Color.RED);
        lblMessage.setFont(new Font("Segoe UI", Font.BOLD, 12));

        bottomPanel.add(lblMessage);

        add(bottomPanel, BorderLayout.SOUTH);
        // BUTTON ACTIONS
        btnAdd.addActionListener(_ -> addCompte());
        btnEdit.addActionListener(_ -> editCompte());
        btnDelete.addActionListener(_ -> deleteCompte());
//        btnRefresh.addActionListener(_ -> loadComptes());

        loadComptes();
        setVisible(true);
    }

    private void styleButton(JButton btn) {
        btn.setBackground(new Color(0, 51, 102));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void loadComptes() {
        model.setRowCount(0);
        List<Compte> comptes = compteDAO.getAllComptes();
        if (comptes != null) {
            for (Compte c : comptes) {
                model.addRow(new Object[]{
                    c.getId(),
                    c.getNumero(),
                    c.getType(),
                    String.format(" $ %.2f", c.getSolde()),
                    c.getClientId()
                });
            }
        }
    }

    private void searchCompte() {
        String keyword = txtSearch.getText().trim();
        model.setRowCount(0);
        List<Compte> comptes = compteDAO.rechercherComptes(keyword);
        if (comptes != null) {
            for (Compte c : comptes) {
                model.addRow(new Object[]{
                    c.getId(),
                    c.getNumero(),
                    c.getType(),
                    String.format("$ %.2f", c.getSolde()),
                    c.getClientId()
                });
            }
        }
    }

    private void addCompte() {
        JTextField tfNumero = new JTextField();
        JTextField tfType = new JTextField();
        JTextField tfSolde = new JTextField("0.00");
        JTextField tfClientId = new JTextField();

        Object[] msg = {
                "Numéro:", tfNumero,
                "Type:", tfType,
                "Solde initial:", tfSolde,
                "Client ID:", tfClientId
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "Ajouter compte", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        if (tfNumero.getText().isEmpty() || tfType.getText().isEmpty() ||
            tfSolde.getText().isEmpty() || tfClientId.getText().isEmpty()) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Tous les champs sont requis !");
            return;
        }

        try {
            Compte c = new Compte(
                    tfNumero.getText().trim(),
                    tfType.getText().trim(),
                    Double.parseDouble(tfSolde.getText().trim()),
                    Integer.parseInt(tfClientId.getText().trim())
            );

            boolean ok = compteDAO.ajouterCompte(c);

            if (ok) {
                lblMessage.setForeground(new Color(0, 153, 0));
                lblMessage.setText("Compte ajouté !");
                loadComptes();
            } else {
                lblMessage.setForeground(Color.RED);
                lblMessage.setText("Erreur lors de l'ajout !");
            }

        } catch (NumberFormatException ex) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Solde ou Client ID invalide !");
        }
    }

    private void editCompte() {
        int row = table.getSelectedRow();
        if (row == -1) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Sélectionnez un compte !");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        JTextField tfNumero = new JTextField(String.valueOf(model.getValueAt(row, 1)));
        JTextField tfType = new JTextField(String.valueOf(model.getValueAt(row, 2)));
        JTextField tfSolde = new JTextField(String.valueOf(model.getValueAt(row, 3)));
        JTextField tfClientId = new JTextField(String.valueOf(model.getValueAt(row, 4)));

        Object[] msg = {
                "Numéro:", tfNumero,
                "Type:", tfType,
                "Solde:", tfSolde,
                "Client ID:", tfClientId
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "Modifier compte", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        try {
            Compte c = new Compte(
                    id,
                    tfNumero.getText().trim(),
                    tfType.getText().trim(),
                    Double.parseDouble(tfSolde.getText().trim()),
                    Integer.parseInt(tfClientId.getText().trim())
            );

            if (compteDAO.modifierCompte(c)) {
                lblMessage.setForeground(new Color(0, 153, 0));
                lblMessage.setText("Compte mis à jour !");
                loadComptes();
            } else {
                lblMessage.setForeground(Color.RED);
                lblMessage.setText("Erreur lors de la modification !");
            }

        } catch (NumberFormatException ex) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Valeurs numériques invalides !");
        }
    }

    private void deleteCompte() {
        int row = table.getSelectedRow();
        if (row == -1) {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Sélectionnez un compte à supprimer !");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vraiment supprimer ce compte ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (compteDAO.supprimerCompte(id)) {
                lblMessage.setForeground(new Color(0, 153, 0));
                lblMessage.setText("Compte supprimé !");
                loadComptes();
            } else {
                lblMessage.setForeground(Color.RED);
                lblMessage.setText("Erreur lors de la suppression !");
            }
        }
    }
}
