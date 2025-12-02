package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import dao.ClientDAO;
import model.Client;
import model.User;

public class ClientsFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTable tableClients;
    private DefaultTableModel model;
    private ClientDAO clientDAO = new ClientDAO();
    private JLabel lblMessage;
    private JTextField txtSearch;

    public ClientsFrame(User user) {

        setTitle("Gérer les Clients");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(245, 245, 245));
        setLayout(new BorderLayout(10, 10));

        // ---- TOP PANEL ----
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnBack = new JButton("← Retour");
        styleButton(btnBack, new Color(0, 51, 102));
        btnBack.addActionListener(_ -> {
            new MainFrame(user).setVisible(true);
            dispose();
        });
        topPanel.add(btnBack, BorderLayout.WEST);

        JLabel lblTitle = new JLabel("Gestion des Clients", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        topPanel.add(lblTitle, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // ---- CENTER PANEL ----
        JPanel centerPanel = new JPanel(null);
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        // ----- BARRE DE RECHERCHE -----
        JLabel lblSearch = new JLabel("Rechercher :");
        lblSearch.setBounds(20, 15, 100, 25);
        centerPanel.add(lblSearch);

        txtSearch = new JTextField("Rechercher...");
        txtSearch.setBounds(110, 15, 200, 28);
        txtSearch.setForeground(Color.GRAY);
        txtSearch.setBorder(BorderFactory.createLineBorder(new Color(180,180,180), 1));
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // placeholder intelligent
        txtSearch.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (txtSearch.getText().equals("Rechercher...")) {
                    txtSearch.setText("");
                    txtSearch.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (txtSearch.getText().trim().isEmpty()) {
                    txtSearch.setText("Rechercher...");
                    txtSearch.setForeground(Color.GRAY);
                }
            }
        });

        // Recherche en temps réel
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                searchClient();
            }
        });

        centerPanel.add(txtSearch);

        JButton btnSearch = new JButton("OK");
        styleButton(btnSearch, new Color(0, 51, 102));
        btnSearch.setBounds(320, 15, 60, 25);
        btnSearch.addActionListener(_ -> searchClient());
        centerPanel.add(btnSearch);

        // ----- TABLE -----
        model = new DefaultTableModel(new String[]{"ID", "Nom", "Prenom", "Email", "Téléphone"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tableClients = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(tableClients);
        scrollPane.setBounds(20, 60, 740, 300);
        centerPanel.add(scrollPane);

        add(centerPanel, BorderLayout.CENTER);

     // ---- BOTTOM PANEL ----
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 40, 20));
               bottomPanel.setPreferredSize(new Dimension(800, 120));
        bottomPanel.setBackground(Color.WHITE);


        JButton btnAdd = new JButton("Ajouter");
        JButton btnEdit = new JButton("Modifier");
        JButton btnDelete = new JButton("Supprimer");
//        JButton btnRefresh = new JButton("Actualiser");

        styleButton(btnAdd, new Color(0, 153, 51));
        styleButton(btnEdit, new Color(0, 51, 102));
        styleButton(btnDelete, new Color(204, 0, 0));
//        styleButton(btnRefresh, new Color(0, 102, 204));

        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(btnDelete);
//        bottomPanel.add(btnRefresh);

        lblMessage = new JLabel("", SwingConstants.CENTER);
        lblMessage.setForeground(Color.RED);
        lblMessage.setFont(new Font("Segoe UI", Font.BOLD, 12));

        bottomPanel.add(lblMessage);

        add(bottomPanel, BorderLayout.SOUTH);

        // ---- EVENTS ----
        btnAdd.addActionListener(_ -> addClient());
        btnEdit.addActionListener(_ -> editClient());
        btnDelete.addActionListener(_ -> deleteClient());
//      btnRefresh.addActionListener(_ -> loadClients());

        loadClients();
        setVisible(true);
    }

    // ---------------------------------
    //         OUTILS & FONCTIONS
    // ---------------------------------

    private void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void loadClients() {
        model.setRowCount(0);
        List<Client> clients = clientDAO.getAllClients();
        if (clients != null) {
            for (Client c : clients) {
                model.addRow(new Object[]{c.getId(), c.getNom(), c.getPrenom(), c.getEmail(), c.getTelephone()});
            }
        }
    }

    private void searchClient() {
        String keyword = txtSearch.getText().trim();

        // Si le placeholder, on recharge tout
        if (keyword.equals("Rechercher...") || keyword.isEmpty()) {
            loadClients();
            return;
        }

        model.setRowCount(0);
        List<Client> clients = clientDAO.rechercherClients(keyword);

        if (clients != null) {
            for (Client c : clients) {
                model.addRow(new Object[]{c.getId(), c.getNom(), c.getPrenom(),  c.getEmail(), c.getTelephone()});
            }
        }
    }

    private void addClient() {
        JTextField tfNom = new JTextField();
        JTextField tfPrenom = new JTextField();
        JTextField tfEmail = new JTextField();
        JTextField tfTelephone = new JTextField();
        Object[] msg = {"Nom:", tfNom, "Prenom:", tfPrenom, "Email:", tfEmail, "Téléphone:", tfTelephone};

        int opt = JOptionPane.showConfirmDialog(this, msg, "Ajouter client", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        if (tfNom.getText().isEmpty() || tfEmail.getText().isEmpty() || tfTelephone.getText().isEmpty()) {
            lblMessage.setText("Tous les champs sont requis !");
            return;
        }

        Client c = new Client(tfNom.getText(),tfPrenom.getText(), tfEmail.getText(), tfTelephone.getText());
        if (clientDAO.ajouterClient(c)) {
            lblMessage.setForeground(Color.GREEN);
            lblMessage.setText("Client ajouté avec succès !");
            loadClients();
        } else {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Erreur lors de l'ajout du client !");
        }
    }

    private void editClient() {
        int row = tableClients.getSelectedRow();
        if (row == -1) {
            lblMessage.setText("Sélectionnez un client !");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String nom = (String) model.getValueAt(row, 1);
        String prenom = (String) model.getValueAt(row, 2);
        String email = (String) model.getValueAt(row, 3);
        String telephone = (String) model.getValueAt(row, 4);

        JTextField tfNom = new JTextField(nom);
        JTextField tfPrenom = new JTextField(prenom);
        JTextField tfEmail = new JTextField(email);
        JTextField tfTelephone = new JTextField(telephone);

        Object[] msg = {"Nom:", tfNom, "Prenom:", tfPrenom, "Email:", tfEmail, "Téléphone:", tfTelephone};
        int opt = JOptionPane.showConfirmDialog(this, msg, "Modifier client", JOptionPane.OK_CANCEL_OPTION);
        if (opt != JOptionPane.OK_OPTION) return;

        Client c = new Client(id, tfNom.getText(), tfPrenom.getText(), tfEmail.getText(), tfTelephone.getText());

        if (clientDAO.modifierClient(c)) {
            lblMessage.setForeground(Color.GREEN);
            lblMessage.setText("Client mis à jour !");
            loadClients();
        } else {
            lblMessage.setForeground(Color.RED);
            lblMessage.setText("Erreur lors de la modification !");
        }
    }

    private void deleteClient() {
        int row = tableClients.getSelectedRow();
        if (row == -1) {
            lblMessage.setText("Sélectionnez un client à supprimer !");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vraiment supprimer ce client ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            clientDAO.supprimerClient(id);
            lblMessage.setForeground(Color.GREEN);
            lblMessage.setText("Client supprimé !");
            loadClients();
        }
    }
}
