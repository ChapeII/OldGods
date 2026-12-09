/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package greekmythology;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OlympusGUI extends JFrame {
    private User currentUser;
    private AuthManager authManager;
    private List<MythologicalBeing> pantheon;
    private PantheonStore pantheonStore;
    private Titan rootOuranos;
    private Olympian zeus;
    private JTextArea displayArea;
    private JScrollPane displayScrollPane;
    private boolean darkOutputMode;

    public OlympusGUI(User user, AuthManager authManager) {
        if (user == null || authManager == null) {
            throw new IllegalArgumentException("An authenticated user and authentication manager are required.");
        }
        User authenticatedUser = authManager.login(user.getUsername(), user.getPassword());
        if (authenticatedUser == null) {
            throw new SecurityException("The user session is not authenticated.");
        }
        this.currentUser = authenticatedUser;
        this.authManager = authManager;
        initPantheonData();

        AppIcons.applyTo(this);
        setTitle("Greek Mythology Family Tree - Logged in as: "
                + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Header
        JLabel header = new JLabel("GREEK PANTHEON & OOP DEMONSTRATION", SwingConstants.CENTER);
        header.setFont(new Font("Serif", Font.BOLD, 20));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(header, BorderLayout.NORTH);

        // Center Display Area
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        displayArea.setMargin(new Insets(10, 10, 10, 10));
        displayArea.setBackground(Color.WHITE);
        displayArea.setForeground(Color.BLACK);
        displayArea.setCaretColor(Color.BLACK);
        displayScrollPane = new JScrollPane(displayArea);
        displayScrollPane.getViewport().setBackground(Color.WHITE);
        add(displayScrollPane, BorderLayout.CENTER);

        // Left Control Panel
        boolean oracleAccount = isOracle();
        JPanel controlPanel = new JPanel(new GridLayout(oracleAccount ? 12 : 9, 1, 8, 8));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 5));

        JButton btnTree = new JButton("1. View Family Tree");
        JButton btnAddBeing = new JButton("2. Add God / Demigod (Oracle)");
        JButton btnEditDemigod = new JButton("3. Edit Demigod (Oracle)");
        JButton btnDeleteBeing = new JButton("4. Delete God / Demigod (Oracle)");
        JButton btnCreateOracle = new JButton("5. Create Oracle Account");
        JButton btnDeletionHistory = new JButton((oracleAccount ? "6" : "2")
                + ". View Deletion History (Clear: Oracle Only)");
        JButton btnPowers = new JButton((oracleAccount ? "8" : "3") + ". Unleash Powers (Polymorphism)");
        JButton btnSmite = new JButton((oracleAccount ? "9" : "4") + ". Zeus Smite (Overloading)");
        JButton btnBlessing = new JButton((oracleAccount ? "10" : "5") + ". Pray at Shrine (Interface)");
        JButton btnPrayerLog = new JButton((oracleAccount ? "11. Review Prayer Log" : "6. Prayer Log"));
        JButton btnCensus = new JButton((oracleAccount ? "12" : "7") + ". Pantheon Census (Static)");
        JButton btnLogout = new JButton("Logout");

        controlPanel.add(btnTree);
        if (oracleAccount) {
            controlPanel.add(btnAddBeing);
            controlPanel.add(btnEditDemigod);
            controlPanel.add(btnDeleteBeing);
            controlPanel.add(btnCreateOracle);
        }
        controlPanel.add(btnDeletionHistory);
        controlPanel.add(btnPowers);
        controlPanel.add(btnSmite);
        controlPanel.add(btnBlessing);
        controlPanel.add(btnPrayerLog);
        controlPanel.add(btnCensus);
        if (!oracleAccount) {
            JButton btnToggleOutputColors = new JButton("8. Toggle Output Colors");
            btnToggleOutputColors.addActionListener(e -> toggleOutputColors());
            controlPanel.add(btnToggleOutputColors);
        }
        controlPanel.add(btnLogout);

        add(controlPanel, BorderLayout.WEST);

        // Show initial tree immediately on startup
        showFamilyTree();

        // Button Listeners
        btnTree.addActionListener(e -> showFamilyTree());

        btnAddBeing.addActionListener(e -> {
            if (!isOracle()) {
                JOptionPane.showMessageDialog(this, "Access Denied: Only 'Oracle' accounts can change the family tree!", "Restricted", JOptionPane.WARNING_MESSAGE);
                return;
            }
            openAddBeingDialog();
        });

        btnEditDemigod.addActionListener(e -> {
            if (!isOracle()) {
                JOptionPane.showMessageDialog(this, "Access Denied: Only 'Oracle' accounts can change the family tree!", "Restricted", JOptionPane.WARNING_MESSAGE);
                return;
            }
            editDemigod();
        });

        btnDeleteBeing.addActionListener(e -> {
            if (!isOracle()) {
                JOptionPane.showMessageDialog(this, "Access Denied: Only 'Oracle' accounts can change the family tree!", "Restricted", JOptionPane.WARNING_MESSAGE);
                return;
            }
            deleteBeing();
        });

        btnCreateOracle.addActionListener(e -> createOracleAccount());

        btnDeletionHistory.addActionListener(e -> showDeletionHistory());

        btnPowers.addActionListener(e -> {
            String output = captureConsoleOutput(() -> {
                System.out.println("=== UNLEASHING DIVINE POWERS (RUNTIME POLYMORPHISM) ===\n");
                for (MythologicalBeing being : pantheon) {
                    being.unleashPower();
                }
            });
            displayArea.setText(output);
        });

        btnSmite.addActionListener(e -> {
            if (zeus == null) {
                JOptionPane.showMessageDialog(this, "There are no Olympians available to smite.", "No Olympian", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String target = JOptionPane.showInputDialog(this, "Enter target to smite (e.g., Medusa):");
            if (target == null || target.trim().isEmpty()) return;

            String powerStr = JOptionPane.showInputDialog(this, "Enter power level (leave blank or 0 for standard strike):");
            String output = captureConsoleOutput(() -> {
                System.out.println("=== OLYMPIAN SMITE (METHOD OVERLOADING) ===\n");
                try {
                    int power = Integer.parseInt(powerStr.trim());
                    if (power > 0) {
                        zeus.smite(target, power);
                    } else {
                        zeus.smite(target);
                    }
                } catch (Exception ex) {
                    zeus.smite(target);
                }
            });
            displayArea.setText(output);
        });

        btnBlessing.addActionListener(e -> openPrayerDialog());

        btnPrayerLog.addActionListener(e -> showPrayerLog());

        btnCensus.addActionListener(e -> {
            int activePantheonSize = pantheon.size();
            int staticObjectCount = MythologicalBeing.getTotalBeingsCount();
            displayArea.setText(
                    "Active beings in this pantheon: " + activePantheonSize
                    + "\nClass-wide static count: " + staticObjectCount);
        });

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void createOracleAccount() {
        if (!isOracle()) {
            JOptionPane.showMessageDialog(this, "Only Oracle accounts can create Oracle accounts.",
                    "Restricted", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmationField = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("New Oracle username:"));
        panel.add(usernameField);
        panel.add(new JLabel("New Oracle password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm your Oracle password:"));
        panel.add(confirmationField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Create Oracle Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            boolean created = authManager.registerOracle(currentUser.getUsername(),
                    new String(confirmationField.getPassword()), usernameField.getText(),
                    new String(passwordField.getPassword()));
            if (created) {
                JOptionPane.showMessageDialog(this, "Oracle account created successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Username already exists or account details are invalid.",
                        "Unable to Create Account", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Authorization Failed",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Save Account",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initPantheonData() {
        pantheonStore = new PantheonStore();
        pantheon = pantheonStore.load();
        for (MythologicalBeing being : pantheon) {
            if (being instanceof Titan && being.getParent() == null && "Ouranos".equals(being.getName())) {
                rootOuranos = (Titan) being;
            } else if (being instanceof Olympian && "Zeus".equals(being.getName())) {
                zeus = (Olympian) being;
            }
        }
        if (rootOuranos == null || zeus == null) {
            throw new IllegalStateException("pantheon.json must contain the Ouranos root and Zeus.");
        }
    }

    private void showFamilyTree() {
        displayArea.setText("=== GENERATIONAL FAMILY TREE ===\n\n" + rootOuranos.getFamilyTreeText(""));
    }

    private void toggleOutputColors() {
        if (isOracle()) {
            JOptionPane.showMessageDialog(this, "This display option is only available to Mortal accounts.",
                    "Restricted", JOptionPane.WARNING_MESSAGE);
            return;
        }

        darkOutputMode = !darkOutputMode;
        Color background = darkOutputMode ? Color.BLACK : Color.WHITE;
        Color foreground = darkOutputMode ? Color.WHITE : Color.BLACK;
        displayArea.setBackground(background);
        displayArea.setForeground(foreground);
        displayArea.setCaretColor(foreground);
        displayScrollPane.getViewport().setBackground(background);
    }

    private void showDeletionHistory() {
        String historyText = buildDeletionHistoryText();
        displayArea.setText(historyText);

        JTextArea historyArea = new JTextArea(historyText, 18, 60);
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JDialog dialog = new JDialog(this, "Deletion History", true);
        dialog.setLayout(new BorderLayout(8, 8));
        dialog.add(new JScrollPane(historyArea), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (isOracle()) {
            JButton clearButton = new JButton("Clear Deletion History");
            clearButton.addActionListener(e -> clearDeletionHistory(historyArea));
            buttons.add(clearButton);
        }
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        buttons.add(closeButton);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private String buildDeletionHistoryText() {
        Map<String, List<PantheonStore.DeletionRecord>> historyByAccount
                = pantheonStore.getDeletionHistoryByAccount();
        StringBuilder text = new StringBuilder("=== DELETION HISTORY BY ACCOUNT ===\n\n");
        if (historyByAccount.isEmpty()) {
            text.append("No beings have been deleted.");
        } else {
            for (Map.Entry<String, List<PantheonStore.DeletionRecord>> entry : historyByAccount.entrySet()) {
                int count = entry.getValue().size();
                text.append(entry.getKey())
                        .append(" - ")
                        .append(count)
                        .append(count == 1 ? " deletion\n" : " deletions\n");
                for (PantheonStore.DeletionRecord record : entry.getValue()) {
                    text.append("  ").append(record.getSummary()).append('\n');
                }
                text.append('\n');
            }
        }
        return text.toString();
    }

    private void clearDeletionHistory(JTextArea historyArea) {
        if (!isOracle()) {
            JOptionPane.showMessageDialog(this, "Only Oracle accounts can clear deletion history.",
                    "Restricted", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(this,
                "Permanently clear deletion history? Pantheon beings and prayer logs will remain.",
                "Clear Deletion History", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            pantheonStore.clearDeletionHistory(pantheon, currentUser);
            String historyText = buildDeletionHistoryText();
            displayArea.setText(historyText);
            if (historyArea != null) {
                historyArea.setText(historyText);
            }
            JOptionPane.showMessageDialog(this, "Deletion history cleared.");
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Authorization Failed",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Clear History",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openPrayerDialog() {
        JComboBox<Worshipable> deityBox = new JComboBox<>();
        for (MythologicalBeing being : pantheon) {
            if (being instanceof Worshipable) {
                deityBox.addItem((Worshipable) being);
            }
        }
        if (deityBox.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "There are no Gods or Demigods to pray to.");
            return;
        }

        JTextArea prayerField = new JTextArea(4, 30);
        prayerField.setLineWrap(true);
        prayerField.setWrapStyleWord(true);

        JPanel selectionPanel = new JPanel(new GridLayout(1, 2, 6, 6));
        selectionPanel.add(new JLabel("Pray to:"));
        selectionPanel.add(deityBox);

        JPanel prayerPanel = new JPanel(new BorderLayout(4, 4));
        prayerPanel.add(new JLabel("What would you like to pray for?"), BorderLayout.NORTH);
        prayerPanel.add(new JScrollPane(prayerField), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(selectionPanel, BorderLayout.NORTH);
        panel.add(prayerPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Pray at Shrine", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String prayer = prayerField.getText().trim();
        if (prayer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a prayer before continuing.", "Empty Prayer", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Worshipable deity = (Worshipable) deityBox.getSelectedItem();
        String response = deity.grantBlessing(currentUser.getUsername(), prayer);
        try {
            pantheonStore.recordPrayer(
                    pantheon, currentUser, (MythologicalBeing) deity, prayer, response);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Save Prayer", JOptionPane.ERROR_MESSAGE);
            return;
        }
        boolean oracleAccount = isOracle();
        displayArea.setText("=== PRAYER SUBMITTED ===\n\n"
                + "To: " + deity + "\n"
                + "From: " + currentUser.getUsername() + "\n"
                + "Prayer: " + prayer + "\n"
                + (oracleAccount
                        ? "Status: Answered for the Oracle account."
                        : "Status: Pending Oracle review.\n"
                                + "The response will appear in your Prayer Log after an Oracle accepts it."));
    }

    private void showPrayerLog() {
        boolean oracleView = isOracle();
        String[] columns = oracleView
                ? new String[]{"Account", "Deity", "Prayer", "Submitted", "Status"}
                : new String[]{"Deity", "Prayer", "Submitted", "Status", "Response"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        List<PantheonStore.PrayerRecord> displayedPrayers = new ArrayList<>();
        try {
            refreshPrayerTable(tableModel, displayedPrayers, oracleView);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Load Prayer Log", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JDialog dialog = new JDialog(
                this,
                oracleView ? "Mortal Prayer Log - Oracle Review" : "Your Prayer Log",
                true);
        dialog.setLayout(new BorderLayout(8, 8));
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (oracleView) {
            JButton acceptButton = new JButton("Accept");
            JButton declineButton = new JButton("Decline");
            acceptButton.addActionListener(e -> decideSelectedPrayer(
                    table, tableModel, displayedPrayers, dialog, true));
            declineButton.addActionListener(e -> decideSelectedPrayer(
                    table, tableModel, displayedPrayers, dialog, false));
            buttons.add(acceptButton);
            buttons.add(declineButton);
        }
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dialog.dispose());
        buttons.add(closeButton);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setSize(950, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void refreshPrayerTable(DefaultTableModel tableModel,
            List<PantheonStore.PrayerRecord> displayedPrayers, boolean oracleView) {
        pantheonStore.refreshPrayerLogs();
        displayedPrayers.clear();
        displayedPrayers.addAll(pantheonStore.getVisiblePrayerLogs(currentUser));
        tableModel.setRowCount(0);
        for (PantheonStore.PrayerRecord prayer : displayedPrayers) {
            if (oracleView) {
                tableModel.addRow(new Object[]{
                    prayer.getUsername(),
                    prayer.getDeity(),
                    prayer.getPrayer(),
                    prayer.getCreatedAt(),
                    prayer.getStatus()
                });
            } else {
                tableModel.addRow(new Object[]{
                    prayer.getDeity(),
                    prayer.getPrayer(),
                    prayer.getCreatedAt(),
                    prayer.getStatus(),
                    prayer.getResponse()
                });
            }
        }
    }

    private void decideSelectedPrayer(JTable table, DefaultTableModel tableModel,
            List<PantheonStore.PrayerRecord> displayedPrayers, JDialog dialog, boolean accept) {
        if (!isOracle()) {
            JOptionPane.showMessageDialog(dialog, "Only Oracle accounts can decide Mortal prayers.", "Restricted", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedViewRow = table.getSelectedRow();
        if (selectedViewRow < 0) {
            JOptionPane.showMessageDialog(dialog, "Select a pending prayer first.", "No Prayer Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int selectedRow = table.convertRowIndexToModel(selectedViewRow);
        PantheonStore.PrayerRecord prayer = displayedPrayers.get(selectedRow);
        if (!"Mortal".equalsIgnoreCase(prayer.getAccountRole()) || !prayer.isPending()) {
            JOptionPane.showMessageDialog(dialog, "Only pending Mortal prayers can be accepted or declined.", "Prayer Already Handled", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (accept) {
                pantheonStore.acceptPrayer(pantheon, currentUser, prayer.getId());
            } else {
                pantheonStore.declinePrayer(pantheon, currentUser, prayer.getId());
            }
        } catch (IllegalStateException | IllegalArgumentException | SecurityException ex) {
            JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Unable to Update Prayer", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String message = accept ? "Prayer was Accepted and Answered." : "Prayer was Declined.";
        displayArea.setText(message);
        JOptionPane.showMessageDialog(
                dialog,
                message,
                accept ? "Prayer Answered" : "Prayer Declined",
                JOptionPane.INFORMATION_MESSAGE);
        try {
            refreshPrayerTable(tableModel, displayedPrayers, true);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Unable to Refresh Prayer Log", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean savePantheon() {
        try {
            pantheonStore.save(pantheon);
            return true;
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Save Pantheon", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean isOracle() {
        return "Oracle".equalsIgnoreCase(currentUser.getRole());
    }

    private Demigod selectDemigod() {
        List<Demigod> demigods = new ArrayList<>();
        for (MythologicalBeing being : pantheon) {
            if (being instanceof Demigod) {
                demigods.add((Demigod) being);
            }
        }
        if (demigods.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no Demigods to manage.");
            return null;
        }
        Object selected = JOptionPane.showInputDialog(
                this,
                "Choose a Demigod:",
                "Select Demigod",
                JOptionPane.PLAIN_MESSAGE,
                null,
                demigods.toArray(),
                demigods.get(0));
        return selected instanceof Demigod ? (Demigod) selected : null;
    }

    private void editDemigod() {
        Demigod demigod = selectDemigod();
        if (demigod == null) {
            return;
        }

        JTextField nameField = new JTextField(demigod.getName());
        JTextField domainField = new JTextField(demigod.getDomain());
        JTextField mortalParentField = new JTextField(demigod.getMortalParentName());
        JPanel panel = new JPanel(new GridLayout(3, 2, 6, 6));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Domain / Power:"));
        panel.add(domainField);
        panel.add(new JLabel("Mortal Parent:"));
        panel.add(mortalParentField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Edit Demigod", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        if (nameField.getText().trim().isEmpty()
                || domainField.getText().trim().isEmpty()
                || mortalParentField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Invalid Demigod", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String oldName = demigod.getName();
        String oldDomain = demigod.getDomain();
        String oldMortalParent = demigod.getMortalParentName();
        demigod.setName(nameField.getText());
        demigod.setDomain(domainField.getText());
        demigod.setMortalParentName(mortalParentField.getText());
        if (savePantheon()) {
            showFamilyTree();
        } else {
            demigod.setName(oldName);
            demigod.setDomain(oldDomain);
            demigod.setMortalParentName(oldMortalParent);
        }
    }

    private MythologicalBeing selectBeingToDelete() {
        List<MythologicalBeing> selectable = new ArrayList<>();
        for (MythologicalBeing being : pantheon) {
            if ((being instanceof Olympian || being instanceof Demigod)
                    && !pantheonStore.isPreloaded(being)) {
                selectable.add(being);
            }
        }
        if (selectable.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no added Gods or Demigods to delete.");
            return null;
        }
        Object selected = JOptionPane.showInputDialog(
                this,
                "Choose a God or Demigod:",
                "Delete Being",
                JOptionPane.PLAIN_MESSAGE,
                null,
                selectable.toArray(),
                selectable.get(0));
        return selected instanceof MythologicalBeing ? (MythologicalBeing) selected : null;
    }

    private void deleteBeing() {
        MythologicalBeing being = selectBeingToDelete();
        if (being == null) {
            return;
        }
        if (!being.getChildren().isEmpty()) {
            StringBuilder children = new StringBuilder();
            for (MythologicalBeing child : being.getChildren()) {
                if (children.length() > 0) {
                    children.append(", ");
                }
                children.append(child.getName());
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Delete or reassign this being's children first: " + children,
                    "Being Has Descendants",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int result = JOptionPane.showConfirmDialog(
                this,
                "Delete " + being.getName() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            try {
                pantheonStore.recordDeletion(pantheon, being, currentUser.getUsername());
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Save Deletion", JOptionPane.ERROR_MESSAGE);
                return;
            }
            being.delete();
            pantheon.remove(being);
            refreshZeusReference();
            showFamilyTree();
        }
    }

    private void refreshZeusReference() {
        zeus = null;
        for (MythologicalBeing being : pantheon) {
            if (being instanceof Olympian) {
                if (zeus == null || "Zeus".equals(being.getName())) {
                    zeus = (Olympian) being;
                }
                if ("Zeus".equals(being.getName())) {
                    break;
                }
            }
        }
    }

    // Updated Dialog: Allows adding either an Olympian God OR a Demigod
    private void openAddBeingDialog() {
        JComboBox<String> typeDropdown = new JComboBox<>(new String[]{"Olympian (God)", "Demigod"});
        JTextField nameField = new JTextField();
        JTextField domainField = new JTextField();
        JLabel extraLabel = new JLabel("Sacred Symbol:");
        JTextField extraField = new JTextField();

        List<MythologicalBeing> validParents = new ArrayList<>();
        JComboBox<String> parentDropdown = new JComboBox<>();

        // Helper to update parent dropdown and label based on selected type
        Runnable updateFormForType = () -> {
            validParents.clear();
            parentDropdown.removeAllItems();
            boolean isGod = typeDropdown.getSelectedIndex() == 0;

            if (isGod) {
                extraLabel.setText("Sacred Symbol (e.g., Bident):");
                for (MythologicalBeing b : pantheon) {
                    // Gods can descend from Titans or other Olympians
                    if (b instanceof Titan || b instanceof Olympian) {
                        validParents.add(b);
                        parentDropdown.addItem(b.getName() + " (" + b.getClass().getSimpleName() + ")");
                    }
                }
            } else {
                extraLabel.setText("Mortal Parent Name:");
                for (MythologicalBeing b : pantheon) {
                    // Demigods must have an Olympian parent
                    if (b instanceof Olympian) {
                        validParents.add(b);
                        parentDropdown.addItem(b.getName() + " (Olympian)");
                    }
                }
            }
        };

        // Initialize form state and listen for type switching
        updateFormForType.run();
        typeDropdown.addActionListener(e -> updateFormForType.run());

        JPanel panel = new JPanel(new GridLayout(5, 2, 6, 6));
        panel.add(new JLabel("Select Type:"));
        panel.add(typeDropdown);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Domain / Power:"));
        panel.add(domainField);
        panel.add(extraLabel);
        panel.add(extraField);
        panel.add(new JLabel("Divine Parent:"));
        panel.add(parentDropdown);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add God or Demigod", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        if (nameField.getText().trim().isEmpty()
                || domainField.getText().trim().isEmpty()
                || parentDropdown.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Name, domain, and a valid parent are required.", "Invalid Being", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        String domain = domainField.getText().trim();
        String extra = extraField.getText().trim();
        MythologicalBeing chosenParent = validParents.get(parentDropdown.getSelectedIndex());

        if (typeDropdown.getSelectedIndex() == 0) {
            // Create a new Olympian God
            String symbol = extra.isEmpty() ? "Divine Relic" : extra;
            Olympian newGod = new Olympian(name, domain, chosenParent, symbol);
            pantheon.add(newGod);
            if (!savePantheon()) {
                pantheon.remove(newGod);
                newGod.delete();
                return;
            }
        } else {
            // Create a new Demigod
            String mortal = extra.isEmpty() ? "Unknown Mortal" : extra;
            Demigod newHero = new Demigod(name, domain, (Olympian) chosenParent, mortal);
            pantheon.add(newHero);
            if (!savePantheon()) {
                pantheon.remove(newHero);
                newHero.delete();
                return;
            }
        }
        showFamilyTree();
    }

    private String captureConsoleOutput(Runnable action) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream oldOut = System.out;
        System.setOut(ps);
        action.run();
        System.out.flush();
        System.setOut(oldOut);
        return baos.toString();
    }
}
