/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package greekmythology;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private AuthManager authManager;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;

    public LoginFrame() {
        authManager = new AuthManager();

        setTitle("Olympus Gatekeeper - JSON Authentication");
        setSize(400, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout(10, 10));

        // Title Banner
        JLabel titleLabel = new JLabel("MOUNT OLYMPUS LOGIN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Input Form Panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        formPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        formPanel.add(new JLabel("Role (for Register):"));
        roleBox = new JComboBox<>(new String[]{"Oracle", "Mortal"});
        formPanel.add(roleBox);

        add(formPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Login Action
        loginBtn.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());

            User authenticatedUser = authManager.login(user, pass);
            if (authenticatedUser != null) {
                JOptionPane.showMessageDialog(this, "Welcome, " + authenticatedUser.getUsername() + " [" + authenticatedUser.getRole() + "]!");
                try {
                    OlympusGUI gui = new OlympusGUI(authenticatedUser);
                    dispose();
                    gui.setVisible(true);
                } catch (IllegalStateException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Load Pantheon", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Register Action
        registerBtn.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());
            String role = (String) roleBox.getSelectedItem();

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be empty.");
                return;
            }

            try {
                if (authManager.register(user, pass, role)) {
                    JOptionPane.showMessageDialog(this, "Registered '" + user + "' as " + role + "! Saved to users.json.");
                } else {
                    JOptionPane.showMessageDialog(this, "Username already exists or acco unt details are invalid!", "Error", JOptionPane.WARNING_MESSAGE);
                }
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Save Account", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public static void main(String[] args) {
        // Launch the Swing GUI safely on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
