package claimsrecovery;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Graphical interface for the Claims/Recovery section of ReFind.
 * Contains separate forms for submitting claims, reviewing claims and
 * processing unclaimed items.
 * Author: Abdulmateen Olatilewa
 */
public class ClaimsRecoveryGUI extends JFrame {
    private final ClaimsRecovery manager;
    private final DefaultTableModel claimModel;
    private final DefaultTableModel recoveryModel;
    private final JTable claimTable;
    private final JTable recoveryTable;

    public ClaimsRecoveryGUI() {
        manager = new ClaimsRecovery();

        setTitle("ReFind - Claims & Recovery");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        claimModel = new DefaultTableModel(
                new String[]{"Claim ID", "Item ID", "Claimant", "Evidence", "Status", "Decision"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        recoveryModel = new DefaultTableModel(
                new String[]{"Recovery ID", "Item ID", "Condition", "Destination", "Handling"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        claimTable = new JTable(claimModel);
        recoveryTable = new JTable(recoveryModel);

        tabs.addTab("Submit a Claim", createSubmitClaimPanel());
        tabs.addTab("Review & Manage Claims", createReviewPanel());
        tabs.addTab("Unclaimed Item Recovery", createRecoveryPanel());
        tabs.addTab("Tracking", createTrackingPanel());

        add(tabs, BorderLayout.CENTER);
        refreshTables();
    }

    // FORM 1: A user submits a claim and provides ownership evidence.
    private JPanel createSubmitClaimPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        JTextField claimId = new JTextField();
        JTextField itemId = new JTextField();
        JTextField claimant = new JTextField();
        JTextArea evidence = new JTextArea(4, 25);
        evidence.setLineWrap(true);
        evidence.setWrapStyleWord(true);

        form.add(new JLabel("Claim ID:"));
        form.add(claimId);
        form.add(new JLabel("Found Item ID:"));
        form.add(itemId);
        form.add(new JLabel("Claimant name:"));
        form.add(claimant);
        form.add(new JLabel("Ownership evidence:"));
        form.add(new JScrollPane(evidence));

        JButton submit = new JButton("Submit Claim");
        submit.addActionListener(e -> {
            try {
                manager.addClaim(
                        Integer.parseInt(claimId.getText().trim()),
                        Integer.parseInt(itemId.getText().trim()),
                        claimant.getText(),
                        evidence.getText());
                showMessage("Your claim has been submitted and is pending review.");
                claimId.setText("");
                itemId.setText("");
                claimant.setText("");
                evidence.setText("");
                refreshTables();
            } catch (NumberFormatException ex) {
                showError("Claim ID and Item ID must be whole numbers.");
            } catch (RuntimeException ex) {
                showError(ex.getMessage());
            }
        });

        panel.add(titlePanel("Submit a claim", "Enter the found item's ID and evidence that helps establish ownership."), BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(submit, BorderLayout.SOUTH);
        return panel;
    }

    // FORM 2: An authorised reviewer searches for and decides a claim.
    private JPanel createReviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchId = new JTextField(8);
        JButton search = new JButton("Search Claim ID");
        JButton showAll = new JButton("Show All");
        JButton approve = new JButton("Approve Selected");
        JButton reject = new JButton("Reject Selected");
        JButton delete = new JButton("Delete Selected");

        search.addActionListener(e -> {
            try {
                int id = Integer.parseInt(searchId.getText().trim());
                Claim claim = manager.findClaimById(id);
                if (claim == null) {
                    showMessage("No claim found with that ID.");
                } else {
                    showMessage(claim.getRecordDetails());
                }
            } catch (NumberFormatException ex) {
                showError("Enter a valid claim ID.");
            }
        });
        showAll.addActionListener(e -> refreshTables());
        approve.addActionListener(e -> decideSelectedClaim(true));
        reject.addActionListener(e -> decideSelectedClaim(false));
        delete.addActionListener(e -> deleteSelectedClaim());

        controls.add(new JLabel("Claim ID:"));
        controls.add(searchId);
        controls.add(search);
        controls.add(showAll);
        controls.add(approve);
        controls.add(reject);
        controls.add(delete);

        panel.add(titlePanel("Review claims", "Select a claim from the table. Only authorised users should use the decision controls."), BorderLayout.NORTH);
        panel.add(new JScrollPane(claimTable), BorderLayout.CENTER);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    // FORM 3: An authorised user records the route for an item with no active claim.
    private JPanel createRecoveryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        JTextField recoveryId = new JTextField();
        JTextField itemId = new JTextField();
        JComboBox<String> condition = new JComboBox<String>(
                new String[]{"Undamaged", "Damaged"});

        form.add(new JLabel("Recovery ID:"));
        form.add(recoveryId);
        form.add(new JLabel("Found Item ID:"));
        form.add(itemId);
        form.add(new JLabel("Item condition:"));
        form.add(condition);

        JButton process = new JButton("Process Unclaimed Item");
        process.addActionListener(e -> {
            try {
                Recovery recovery = manager.processUnclaimedItem(
                        Integer.parseInt(recoveryId.getText().trim()),
                        Integer.parseInt(itemId.getText().trim()),
                        condition.getSelectedItem().toString());
                showMessage("Item processed. Destination: " + recovery.getDestination());
                recoveryId.setText("");
                itemId.setText("");
                refreshTables();
            } catch (NumberFormatException ex) {
                showError("Recovery ID and Item ID must be whole numbers.");
            } catch (RuntimeException ex) {
                showError(ex.getMessage());
            }
        });

        JButton delete = new JButton("Delete Selected Recovery");
        delete.addActionListener(e -> deleteSelectedRecovery());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(process);
        bottom.add(delete);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.add(form, BorderLayout.NORTH);
        content.add(new JScrollPane(recoveryTable), BorderLayout.CENTER);

        panel.add(titlePanel("Unclaimed item handling", "Undamaged items are directed to handover/reuse; damaged items are directed to recycling."), BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createTrackingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JTextArea output = new JTextArea();
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);

        JButton refresh = new JButton("Refresh Tracking Information");
        refresh.addActionListener(e -> {
            output.setText("");
            ArrayList<String> details = manager.getAllTrackingDetails();
            if (details.isEmpty()) {
                output.setText("There are currently no claims or recovery records.");
            } else {
                for (String detail : details) {
                    output.append(detail + "\n\n");
                }
            }
        });

        panel.add(titlePanel("Track claims and recovery", "View the current status of claims and the destination of processed items."), BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        panel.add(refresh, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel titlePanel(String heading, String description) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        JLabel title = new JLabel(heading);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitle = new JLabel(description);
        subtitle.setForeground(Color.DARK_GRAY);
        panel.add(title, BorderLayout.NORTH);
        panel.add(subtitle, BorderLayout.SOUTH);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        return panel;
    }

    private void decideSelectedClaim(boolean approve) {
        int row = claimTable.getSelectedRow();
        if (row < 0) {
            showError("Select a claim from the table first.");
            return;
        }
        int claimId = Integer.parseInt(claimModel.getValueAt(row, 0).toString());
        String prompt = approve ? "Enter approval note:" : "Enter reason for rejection:";
        String note = JOptionPane.showInputDialog(this, prompt);
        if (note == null) return;

        try {
            if (approve) manager.approveClaim(claimId, note);
            else manager.rejectClaim(claimId, note);
            showMessage(approve ? "Claim approved." : "Claim rejected.");
            refreshTables();
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelectedClaim() {
        int row = claimTable.getSelectedRow();
        if (row < 0) {
            showError("Select a claim first.");
            return;
        }
        int id = Integer.parseInt(claimModel.getValueAt(row, 0).toString());
        int answer = JOptionPane.showConfirmDialog(this, "Delete claim #" + id + "?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            try {
                if (!manager.deleteClaim(id)) showMessage("Claim not found.");
                refreshTables();
            } catch (RuntimeException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void deleteSelectedRecovery() {
        int row = recoveryTable.getSelectedRow();
        if (row < 0) {
            showError("Select a recovery record first.");
            return;
        }
        int id = Integer.parseInt(recoveryModel.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this, "Delete recovery #" + id + "?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            manager.deleteRecovery(id);
            refreshTables();
        }
    }

    private void refreshTables() {
        claimModel.setRowCount(0);
        for (Claim claim : manager.getClaims()) {
            claimModel.addRow(new Object[]{
                claim.getClaimId(), claim.getItemId(), claim.getClaimantName(),
                claim.getOwnershipEvidence(), claim.getStatus(), claim.getDecisionNote()
            });
        }

        recoveryModel.setRowCount(0);
        for (Recovery recovery : manager.getRecoveries()) {
            recoveryModel.addRow(new Object[]{
                recovery.getRecoveryId(), recovery.getItemId(),
                recovery.getItemCondition(), recovery.getDestination(),
                recovery.getHandlingNote()
            });
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "ReFind", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "ReFind - Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClaimsRecoveryGUI().setVisible(true));
    }
}
