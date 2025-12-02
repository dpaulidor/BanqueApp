package ui;

import dao.CompteDAO;
import dao.VirementDAO;
import model.Compte;
import model.User;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.List;

public class VirementFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JComboBox<Compte> cbSource;
    private JComboBox<Compte> cbDestination;
    private JTextField txtMontant;
    private JLabel lblMessage;

    private CompteDAO compteDAO = new CompteDAO();
    private VirementDAO virementDAO = new VirementDAO();

    public VirementFrame(User user) {
        setTitle("Virement entre Comptes");
        setSize(600, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(200, 220, 255)); // bleu pâle

        // Carte blanche
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(500, 330));
        card.setBackground(Color.WHITE);
        card.setLayout(null);
        card.setBorder(new LineBorder(new Color(180, 180, 180), 1, true));

        // Bouton retour
        JButton btnBack = new JButton("← Retour");
        btnBack.setBounds(10, 10, 100, 30);
        styleButton(btnBack, new Color(0, 51, 102));
        btnBack.addActionListener(_ -> {
            new MainFrame(user).setVisible(true);
            dispose();
        });
        card.add(btnBack);

        // Titre
        JLabel lblTitle = new JLabel("Virement entre Comptes", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setBounds(120, 10, 360, 30);
        card.add(lblTitle);

        // Compte Source
        JLabel lblSource = new JLabel("Compte Source :");
        lblSource.setBounds(40, 70, 150, 25);
        card.add(lblSource);

        cbSource = new JComboBox<>();
        cbSource.setBounds(200, 70, 250, 25);
        card.add(cbSource);

        // Compte Destination
        JLabel lblDest = new JLabel("Compte Destination :");
        lblDest.setBounds(40, 120, 150, 25);
        card.add(lblDest);

        cbDestination = new JComboBox<>();
        cbDestination.setBounds(200, 120, 250, 25);
        card.add(cbDestination);

        // Montant
        JLabel lblMontant = new JLabel("Montant :");
        lblMontant.setBounds(40, 170, 150, 25);
        card.add(lblMontant);

        txtMontant = new JTextField();
        txtMontant.setBounds(200, 170, 250, 25);
        card.add(txtMontant);

        // Bouton Virement
        JButton btnVirement = new JButton("Effectuer Virement");
        btnVirement.setBounds(200, 220, 250, 35);
        styleButton(btnVirement, new Color(0, 102, 204)); // bleu vif
        btnVirement.addActionListener(_ -> effectuerVirement());
        addHoverEffect(btnVirement, new Color(0, 102, 204));
        card.add(btnVirement);

        // Message
        lblMessage = new JLabel("", SwingConstants.CENTER);
        lblMessage.setBounds(40, 270, 410, 25);
        lblMessage.setFont(new Font("Segoe UI", Font.BOLD, 12));
        card.add(lblMessage);

        GridBagConstraints gbc = new GridBagConstraints();
        add(card, gbc);

        chargerComptes();

        setVisible(true);
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new LineBorder(Color.DARK_GRAY, 1, true));
    }

    private void addHoverEffect(JButton btn, Color baseColor) {
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(baseColor.darker());
                btn.setBorder(new LineBorder(Color.BLACK, 2, true));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(baseColor);
                btn.setBorder(new LineBorder(Color.DARK_GRAY, 1, true));
            }
        });
    }

    private void chargerComptes() {
        cbSource.removeAllItems();
        cbDestination.removeAllItems();
        List<Compte> comptes = compteDAO.getAllComptes();
        if (comptes != null) {
            for (Compte c : comptes) {
                cbSource.addItem(c);
                cbDestination.addItem(c);
            }
        }
    }

    private void effectuerVirement() {
        Compte source = (Compte) cbSource.getSelectedItem();
        Compte dest = (Compte) cbDestination.getSelectedItem();
        String montantStr = txtMontant.getText().trim();

        if (source == null || dest == null) {
            afficherErreur("Sélectionnez les deux comptes !");
            return;
        }
        if (source.getId() == dest.getId()) {
            afficherErreur("Impossible de virer vers le même compte !");
            return;
        }
        if (montantStr.isEmpty()) {
            afficherErreur("Montant requis !");
            return;
        }

        try {
            double montant = Double.parseDouble(montantStr);
            if (montant <= 0) {
                afficherErreur("Le montant doit être positif !");
                return;
            }
            boolean ok = virementDAO.effectuerVirement(source.getId(), dest.getId(), montant);
            if (ok) {
                afficherSucces("Virement réussi !");
            } else {
                afficherErreur("Échec du virement !");
            }
        } catch (Exception e) {
            afficherErreur("Montant invalide !");
        }
    }

    private void afficherErreur(String msg) {
        lblMessage.setForeground(Color.RED);
        lblMessage.setText(msg);
    }

    private void afficherSucces(String msg) {
        lblMessage.setForeground(new Color(0, 150, 0));
        lblMessage.setText(msg);
    }
}
