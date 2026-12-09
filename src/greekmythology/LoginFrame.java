/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package greekmythology;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private static final Color DARK_BLUE = new Color(11, 31, 58);
    private static final Color LIGHT_TEXT = new Color(240, 245, 255);
    private static final Color BUTTON_BLUE = new Color(27, 76, 130);

    private AuthManager authManager;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        applyPopupTheme();
        authManager = new AuthManager();

        AppIcons.applyTo(this);
        setTitle("Olympus Gatekeeper - JSON Authentication");
        setSize(500, 240);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(DARK_BLUE);

        // Title Banner
        JLabel titleLabel = new JLabel("MOUNT OLYMPUS LOGIN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 18));
        titleLabel.setForeground(LIGHT_TEXT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Input Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(DARK_BLUE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        GridBagConstraints formConstraints = new GridBagConstraints();
        formConstraints.insets = new Insets(6, 8, 6, 8);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setForeground(LIGHT_TEXT);
        formConstraints.gridx = 0;
        formConstraints.gridy = 0;
        formConstraints.anchor = GridBagConstraints.LINE_END;
        formPanel.add(usernameLabel, formConstraints);
        usernameField = new JTextField(16);
        usernameField.setBackground(Color.WHITE);
        usernameField.setForeground(Color.BLACK);
        formConstraints.gridx = 1;
        formConstraints.anchor = GridBagConstraints.LINE_START;
        formPanel.add(usernameField, formConstraints);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(LIGHT_TEXT);
        formConstraints.gridx = 0;
        formConstraints.gridy = 1;
        formConstraints.anchor = GridBagConstraints.LINE_END;
        formPanel.add(passwordLabel, formConstraints);
        passwordField = new JPasswordField(16);
        passwordField.setBackground(Color.WHITE);
        passwordField.setForeground(Color.BLACK);
        formConstraints.gridx = 1;
        formConstraints.anchor = GridBagConstraints.LINE_START;
        formPanel.add(passwordField, formConstraints);

        add(formPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(DARK_BLUE);
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register as Mortal");
        JButton setupOracleBtn = new JButton("Set Up First Oracle");

        for (JButton button : new JButton[]{loginBtn, registerBtn, setupOracleBtn}) {
            button.setBackground(BUTTON_BLUE);
            button.setForeground(LIGHT_TEXT);
            button.setFocusPainted(false);
            button.setOpaque(true);
        }

        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);
        buttonPanel.add(setupOracleBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        boolean setupRequired = authManager.isInitialOracleSetupRequired();
        loginBtn.setEnabled(!setupRequired);
        registerBtn.setEnabled(!setupRequired);
        setupOracleBtn.setVisible(setupRequired);

        // Login Action
        loginBtn.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());

            User authenticatedUser = authManager.login(user, pass);
            if (authenticatedUser != null) {
                JOptionPane.showMessageDialog(this, "Welcome, " + authenticatedUser.getUsername() + " [" + authenticatedUser.getRole() + "]!");
                try {
                    OlympusGUI gui = new OlympusGUI(authenticatedUser, authManager);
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

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be empty.");
                return;
            }

            try {
                if (authManager.registerMortal(user, pass)) {
                    JOptionPane.showMessageDialog(this, "Registered '" + user + "' as Mortal! Saved to users.json.");
                } else {
                    JOptionPane.showMessageDialog(this, "Username already exists or account details are invalid!", "Error", JOptionPane.WARNING_MESSAGE);
                }
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Save Account", JOptionPane.ERROR_MESSAGE);
            }
        });

        setupOracleBtn.addActionListener(e -> {
            JTextField setupUsernameField = new JTextField();
            JPasswordField setupPasswordField = new JPasswordField();
            JPasswordField confirmPasswordField = new JPasswordField();
            JPanel setupPanel = new JPanel(new GridLayout(3, 2, 8, 8));
            setupPanel.add(new JLabel("First Oracle username:"));
            setupPanel.add(setupUsernameField);
            setupPanel.add(new JLabel("Password:"));
            setupPanel.add(setupPasswordField);
            setupPanel.add(new JLabel("Confirm password:"));
            setupPanel.add(confirmPasswordField);

            int result = JOptionPane.showConfirmDialog(this, setupPanel, "Initial Oracle Setup",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }
            if (!java.util.Arrays.equals(setupPasswordField.getPassword(),
                    confirmPasswordField.getPassword())) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.",
                        "Setup Failed", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                if (authManager.setupInitialOracle(setupUsernameField.getText(),
                        new String(setupPasswordField.getPassword()))) {
                    loginBtn.setEnabled(true);
                    registerBtn.setEnabled(true);
                    setupOracleBtn.setVisible(false);
                    JOptionPane.showMessageDialog(this, "Initial Oracle account created. You can now log in.");
                } else {
                    JOptionPane.showMessageDialog(this, "Account details are invalid.",
                            "Setup Failed", JOptionPane.WARNING_MESSAGE);
                }
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Save Account",
                        JOptionPane.ERROR_MESSAGE);
            } catch (SecurityException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Setup Unavailable",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void applyPopupTheme() {
        UIManager.put("Panel.background", DARK_BLUE);
        UIManager.put("Dialog.background", DARK_BLUE);
        UIManager.put("OptionPane.background", DARK_BLUE);
        UIManager.put("OptionPane.foreground", LIGHT_TEXT);
        UIManager.put("OptionPane.messageForeground", LIGHT_TEXT);
        UIManager.put("Label.foreground", LIGHT_TEXT);
        UIManager.put("Button.background", BUTTON_BLUE);
        UIManager.put("Button.foreground", LIGHT_TEXT);
        UIManager.put("Button.select", BUTTON_BLUE);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", Color.BLACK);
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("PasswordField.foreground", Color.BLACK);
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("TextArea.foreground", Color.BLACK);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", Color.BLACK);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", Color.BLACK);
        UIManager.put("Table.selectionBackground", BUTTON_BLUE);
        UIManager.put("Table.selectionForeground", LIGHT_TEXT);
        UIManager.put("TableHeader.background", BUTTON_BLUE);
        UIManager.put("TableHeader.foreground", LIGHT_TEXT);
        UIManager.put("ScrollPane.background", DARK_BLUE);
    }

    public static void main(String[] args) {
        // Launch the Swing GUI safely on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
