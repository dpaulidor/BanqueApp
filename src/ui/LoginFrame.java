package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import dao.UserDAO;
import model.User;

public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JLabel lblError;

    private UserDAO userDAO = new UserDAO();

    public LoginFrame() {

        setTitle("SYSTÈME DE GESTION BANCAIRE");
        setSize(480, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ---- Fond gris clair comme dans le modèle ----
        getContentPane().setBackground(new Color(240, 240, 240));
        setLayout(new GridBagLayout());

        // ---- Carte blanche ----
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(360, 200));
        card.setBackground(Color.WHITE);
        card.setLayout(null); // positionnement libre comme dans un vrai mockup Canva
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        // ---- Titre ----
        JLabel lblTitle = new JLabel("SYSTÈME DE GESTION BANCAIRE", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setBounds(10, 10, 340, 25);
        card.add(lblTitle);

        // ---- Champ username ----
        JLabel lblUser = new JLabel("Nom d'utilisateur");
        lblUser.setBounds(20, 55, 150, 18);
        card.add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(160, 50, 170, 28);
        styleField(txtUser);
        card.add(txtUser);

        // ---- Champ password ----
        JLabel lblPass = new JLabel("Mot de passe");
        lblPass.setBounds(20, 95, 150, 18);
        card.add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(160, 90, 170, 28);
        styleField(txtPass);
        card.add(txtPass);

        // ---- Bouton connexion ----
        JButton btnLogin = new JButton("CONNEXION");
        btnLogin.setBounds(115, 140, 130, 30);
        styleButton(btnLogin);
        btnLogin.addActionListener(_ -> login());
        card.add(btnLogin);

        // ---- Zone d’erreur sous la carte ----
        lblError = new JLabel("", SwingConstants.CENTER);
        lblError.setForeground(Color.RED);
        lblError.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblError.setBounds(0, 170, 360, 25); // juste sous le bouton
        card.add(lblError);



        // ---- Placement fenêtre ----
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        add(card, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(10, 0, 0, 0);
        add(lblError, gbc);

        setVisible(true);
    }

    private void styleField(JComponent field) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private void styleButton(JButton btn) {
        btn.setBackground(new Color(0, 51, 102));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void login() {
        lblError.setText("");

        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Veuillez remplir tous les champs.");
            return;
        }

        User u = userDAO.login(user, pass);

        if (u != null) {
            new MainFrame(u).setVisible(true);
            dispose();
        } else {
            lblError.setText("Erreur : Mot de passe ou identifiants incorrects.");

        }
    }
}
