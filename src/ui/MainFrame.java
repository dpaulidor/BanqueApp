package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import model.User;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;



    public MainFrame(User user) {


        // --- CONFIGURATION FENETRE ---
        setTitle("Gestions des clients");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(true); // Fenêtre redimensionnable

        // ===================== PANEL LATÉRAL =====================
        JPanel sidePanel = new JPanel();
        sidePanel.setBackground(new Color(0, 51, 102));
        sidePanel.setPreferredSize(new Dimension(220, 600));
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));

        JLabel lblUser = new JLabel("   " + user.getNom());
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Arial", Font.BOLD, 20));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblUser.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        sidePanel.add(lblUser);

        JButton btnClients = createMenuButton("Gérer Clients");
        JButton btnComptes = createMenuButton("Gérer Comptes");
        JButton btnOperations = createMenuButton("Opérations Comptes");
        JButton btnVirement = createMenuButton("Virement");
        JButton btnRapports = createMenuButton("Rapports");
        JButton btnLogout = createMenuButton("Déconnexion");
      


        sidePanel.add(btnClients);
        sidePanel.add(btnComptes);
        sidePanel.add(btnOperations);
        sidePanel.add(btnVirement);
        sidePanel.add(btnRapports);
        sidePanel.add(Box.createVerticalGlue());
        sidePanel.add(btnLogout);

        add(sidePanel, BorderLayout.WEST);

        // ===================== HEADER =====================
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0, 51, 102));
        header.setPreferredSize(new Dimension(1000, 70));

        JLabel lblTitle = new JLabel("Gestions des clients", SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 26));
        header.add(lblTitle);

        add(header, BorderLayout.NORTH);

        // ===================== CARDS DASHBOARD =====================
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(new Color(245, 245, 245));

        JPanel cardContainer = new JPanel(new GridBagLayout());
        cardContainer.setBackground(Color.WHITE);
        cardContainer.setPreferredSize(new Dimension(800, 220));
        cardContainer.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 25, 0));
        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setPreferredSize(new Dimension(750, 180));

        // Cartes
        JPanel cardClients = createCard("Clients", "Gestion des informations clients", new Color(76, 175, 80));
        JPanel cardComptes = createCard("Comptes", "Gestion des comptes bancaires", new Color(33, 150, 243));
        JPanel cardOperations = createCard("Opérations", "Dépôts, retraits et historiques", new Color(255, 193, 7));

        cardsPanel.add(cardClients);
        cardsPanel.add(cardComptes);
        cardsPanel.add(cardOperations);

        cardContainer.add(cardsPanel);
        content.add(cardContainer);

        add(content, BorderLayout.CENTER);

        // ===================== ACTIONS BOUTONS =====================
        btnClients.addActionListener(_ -> new ClientsFrame(user).setVisible(true));
        btnComptes.addActionListener(_ -> new GestionComptesFrame(user).setVisible(true));
        btnOperations.addActionListener(_ -> new OperationsComptesFrame(user).setVisible(true));
        btnVirement.addActionListener(_ -> new VirementFrame(user).setVisible(true));
        btnRapports.addActionListener(_ -> new RapportTransactionsFrame(user).setVisible(true));
        btnLogout.addActionListener(_ -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        // Actions sur les cartes
        cardClients.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) { new ClientsFrame(user).setVisible(true); }
        });
        cardComptes.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) { new GestionComptesFrame(user).setVisible(true); }
        });
        cardOperations.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseClicked(MouseEvent e) { new OperationsComptesFrame(user).setVisible(true); }
        });

        setVisible(true);
    }

    // ===================== METHODES UTILITAIRES =====================
    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(0, 51, 102));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.PLAIN, 16));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createCard(String title, String description, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(200, 160));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(accent);

        JLabel lblDesc = new JLabel("<html><p style='width:140px;'>" + description + "</p></html>");
        lblDesc.setFont(new Font("Arial", Font.PLAIN, 13));
        lblDesc.setForeground(Color.DARK_GRAY);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblDesc, BorderLayout.CENTER);

        // ===== Hover effect + shadow =====
        Color hoverBg = new Color(245, 245, 245);
        Color normalBg = Color.WHITE;

        card.addMouseListener(new MouseAdapter() {
            @Override
			public void mouseEntered(MouseEvent e) {
                card.setBackground(hoverBg);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(accent, 2),
                        BorderFactory.createEmptyBorder(10, 10, 20, 10)
                ));
            }
            @Override
			public void mouseExited(MouseEvent e) {
                card.setBackground(normalBg);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(accent, 2),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
        });

        return card;
    }
}
