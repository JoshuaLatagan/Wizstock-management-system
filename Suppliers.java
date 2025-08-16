import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.Vector;

public class Suppliers extends JPanel {

    // UI components
    private JTable supplierTable;
    private DefaultTableModel tableModel;
    private JTextField searchField, supplierCodeField, fullNameField, locationField,
            contactField, debitAmountField, creditAmountField;
    private JButton addButton, editButton, deleteButton, clearButton, refreshButton;

    // File path for storing supplier data
    private String dataFilePath = "suppliersDetails.txt";

    public Suppliers() {
        setLayout(new BorderLayout());

        // Top panel for search and refresh functionality
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel searchLabel = new JLabel("Search:");
        searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(200, searchField.getPreferredSize().height));

        // Action listener for the search field
        searchField.addActionListener(e -> searchSuppliers());
        topPanel.add(searchLabel);
        topPanel.add(searchField);

        // Refresh button to reload supplier data
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadSupplierData());
        topPanel.add(refreshButton);

        // Center panel for table and supplier details
        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel supplierTablePanel = new JPanel(new BorderLayout());

        // Supplier table configuration
        String[] columnNames = {"CODE", "FULL NAME", "LOCATION", "MOBILE", "DEBIT", "CREDIT"};
        tableModel = new DefaultTableModel(columnNames, 0);
        supplierTable = new JTable(tableModel);
        supplierTable.setShowGrid(true);
        supplierTable.setGridColor(Color.BLACK);
        JScrollPane tableScrollPane = new JScrollPane(supplierTable);
        tableScrollPane.setPreferredSize(new Dimension(400, 200));
        tableScrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        supplierTablePanel.add(tableScrollPane, BorderLayout.CENTER);

        // Right panel for entering and managing supplier details
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Title for the supplier details section
        JLabel enterDetailsLabel = new JLabel("Enter Supplier Details");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        rightPanel.add(enterDetailsLabel, gbc);

        // Input fields for supplier details
        JLabel supplierCodeLabel = new JLabel("Supplier Code:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        rightPanel.add(supplierCodeLabel, gbc);

        supplierCodeField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 1;
        rightPanel.add(supplierCodeField, gbc);

        JLabel fullNameLabel = new JLabel("Full Name:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        rightPanel.add(fullNameLabel, gbc);

        fullNameField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 2;
        rightPanel.add(fullNameField, gbc);

        JLabel locationLabel = new JLabel("Location:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        rightPanel.add(locationLabel, gbc);

        locationField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 3;
        rightPanel.add(locationField, gbc);

        JLabel contactLabel = new JLabel("Contact:");
        gbc.gridx = 0;
        gbc.gridy = 4;
        rightPanel.add(contactLabel, gbc);

        contactField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 4;
        rightPanel.add(contactField, gbc);

        JLabel debitAmountLabel = new JLabel("Debit Amount:");
        gbc.gridx = 0;
        gbc.gridy = 5;
        rightPanel.add(debitAmountLabel, gbc);

        debitAmountField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 5;
        rightPanel.add(debitAmountField, gbc);

        JLabel creditAmountLabel = new JLabel("Credit Amount:");
        gbc.gridx = 0;
        gbc.gridy = 6;
        rightPanel.add(creditAmountLabel, gbc);

        creditAmountField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 6;
        rightPanel.add(creditAmountField, gbc);

        // Buttons for supplier management
        addButton = new JButton("Add");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("CLEAR");

        // Button styling
        Dimension buttonSize = new Dimension(90, 25);
        addButton.setPreferredSize(buttonSize);
        editButton.setPreferredSize(buttonSize);
        deleteButton.setPreferredSize(buttonSize);
        clearButton.setPreferredSize(buttonSize);

        // Button panel layout
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Container for the button panel
        JPanel buttonContainer = new JPanel(new GridBagLayout());
        GridBagConstraints gbcButtonPanel = new GridBagConstraints();
        gbcButtonPanel.gridx = 0;
        gbcButtonPanel.gridy = 0;
        gbcButtonPanel.weightx = 1.0;
        gbcButtonPanel.weighty = 1.0;
        gbcButtonPanel.anchor = GridBagConstraints.SOUTH;
        buttonContainer.add(buttonPanel, gbcButtonPanel);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        rightPanel.add(buttonContainer, gbc);

        // Combine table and details panels
        centerPanel.add(supplierTablePanel, BorderLayout.CENTER);
        centerPanel.add(rightPanel, BorderLayout.EAST);

        // Add panels to the main layout
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        // File handling and data loading
        checkAndCreateDataFile();
        loadSupplierData();

        // Action listeners for buttons
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addSupplier();
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editSupplier();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSupplier();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });

        // List selection listener for the table
        supplierTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedRow = supplierTable.getSelectedRow();
                    if (selectedRow != -1) {
                        // Populate fields with selected row data
                        supplierCodeField.setText((String) tableModel.getValueAt(selectedRow, 0));
                        fullNameField.setText((String) tableModel.getValueAt(selectedRow, 1));
                        locationField.setText((String) tableModel.getValueAt(selectedRow, 2));
                        contactField.setText((String) tableModel.getValueAt(selectedRow, 3));
                        debitAmountField.setText((String) tableModel.getValueAt(selectedRow, 4));
                        creditAmountField.setText((String) tableModel.getValueAt(selectedRow, 5));
                    }
                }
            }
        });
    }

    // Checks if the supplier data file exists and creates it if it doesn't
    private void checkAndCreateDataFile() {
        File dataFile = new File(dataFilePath);
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Loads supplier data from the file into the table
    private void loadSupplierData() {
        tableModel.setRowCount(0);

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 6) {
                    Vector<String> row = new Vector<>();
                    row.add(parts[0]); // Supplier Code
                    row.add(parts[1]); // Full Name
                    row.add(parts[2]); // Location
                    row.add(parts[3]); // Contact
                    row.add(parts[4]); // Debit Amount
                    row.add(parts[5]); // Credit Amount
                    tableModel.addRow(row);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading supplier data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Adds a new supplier to the table and saves the data
    private void addSupplier() {
        String supplierCode = supplierCodeField.getText();
        String fullName = fullNameField.getText();
        String location = locationField.getText();
        String contact = contactField.getText();
        String debitAmount = debitAmountField.getText();
        String creditAmount = creditAmountField.getText();

        if (supplierCode.isEmpty() || fullName.isEmpty() || location.isEmpty() || contact.isEmpty() || debitAmount.isEmpty() || creditAmount.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Double.parseDouble(debitAmount);
            Double.parseDouble(creditAmount);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Debit and Credit Amounts.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Vector<String> newRow = new Vector<>();
        newRow.add(supplierCode);
        newRow.add(fullName);
        newRow.add(location);
        newRow.add(contact);
        newRow.add(debitAmount);
        newRow.add(creditAmount);

        tableModel.addRow(newRow);
        saveSupplierData();
        clearFields();
    }

    // Edits the selected supplier's information
    private void editSupplier() {
        int selectedRow = supplierTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier to edit.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String supplierCode = supplierCodeField.getText();
        String fullName = fullNameField.getText();
        String location = locationField.getText();
        String contact = contactField.getText();
        String debitAmount = debitAmountField.getText();
        String creditAmount = creditAmountField.getText();

        if (supplierCode.isEmpty() || fullName.isEmpty() || location.isEmpty() || contact.isEmpty() || debitAmount.isEmpty() || creditAmount.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Double.parseDouble(debitAmount);
            Double.parseDouble(creditAmount);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Debit and Credit Amounts.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.setValueAt(supplierCode, selectedRow, 0);
        tableModel.setValueAt(fullName, selectedRow, 1);
        tableModel.setValueAt(location, selectedRow, 2);
        tableModel.setValueAt(contact, selectedRow, 3);
        tableModel.setValueAt(debitAmount, selectedRow, 4);
        tableModel.setValueAt(creditAmount, selectedRow, 5);

        saveSupplierData();
        clearFields();
    }

    // Deletes the selected supplier from the table
    private void deleteSupplier() {
        int selectedRow = supplierTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.removeRow(selectedRow);
        saveSupplierData();
        clearFields();
    }

    // Clears all input fields
    private void clearFields() {
        supplierCodeField.setText("");
        fullNameField.setText("");
        locationField.setText("");
        contactField.setText("");
        debitAmountField.setText("");
        creditAmountField.setText("");
    }

    // Saves the current supplier data to the file
    private void saveSupplierData() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFilePath))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String supplierCode = (String) tableModel.getValueAt(i, 0);
                String fullName = (String) tableModel.getValueAt(i, 1);
                String location = (String) tableModel.getValueAt(i, 2);
                String contact = (String) tableModel.getValueAt(i, 3);
                String debitAmount = (String) tableModel.getValueAt(i, 4);
                String creditAmount = (String) tableModel.getValueAt(i, 5);


                writer.write(supplierCode + "," + fullName + "," + location + "," + contact + "," + debitAmount + "," + creditAmount);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving supplier data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Searches for suppliers in the table based on the search term
    private void searchSuppliers() {
        String searchTerm = searchField.getText().toLowerCase();
        tableModel.setRowCount(0);

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                // Check if the search term matches any relevant part
                if (containsSearchTerm(parts, searchTerm)) {
                    Vector<String> row = new Vector<>();
                    row.add(parts[0]); // SUPPLIER CODE
                    row.add(parts[1]); // FULL NAME
                    row.add(parts[2]); // LOCATION
                    row.add(parts[3]); // MOBILE
                    row.add(parts[4]); // DEBIT AMOUNT
                    row.add(parts[5]); // CREDIT AMOUNT
                    tableModel.addRow(row);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching supplier data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // check if there is search term in the array or not
    private boolean containsSearchTerm(String[] parts, String searchTerm) {

        return parts[0].toLowerCase().contains(searchTerm) ||
                parts[1].toLowerCase().contains(searchTerm) ||
                parts[2].toLowerCase().contains(searchTerm);
    }
}