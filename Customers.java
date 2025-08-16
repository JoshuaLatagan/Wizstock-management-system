import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.Vector;

public class Customers extends JPanel {

    // UI Components
    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField, customerCodeField, fullNameField, locationField,
            contactField, debitAmountField, creditAmountField;
    private JButton addButton, editButton, deleteButton, clearButton, refreshButton;

    // File path for storing customer data
    private String dataFilePath = "customers.txt";

    public Customers() {
        setLayout(new BorderLayout());

        // Top panel for search functionality
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel searchLabel = new JLabel("Search:");
        searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(200, searchField.getPreferredSize().height));

        // Action listener for search field
        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchCustomers();
            }
        });

        // Refresh button to reload and display all customer data
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadCustomerData();
                searchField.setText("");
            }
        });

        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(refreshButton);

        // Center panel for table and customer details
        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel customerTablePanel = new JPanel(new BorderLayout());

        /// Table to display customer information
        String[] columnNames = {"CODE", "FULL NAME", "LOCATION", "PHONE", "DEBIT", "CREDIT"};
        tableModel = new DefaultTableModel(columnNames, 0);
        customerTable = new JTable(tableModel);
        customerTable.setShowGrid(true);
        customerTable.setGridColor(Color.BLACK);
        JScrollPane tableScrollPane = new JScrollPane(customerTable);
        tableScrollPane.setPreferredSize(new Dimension(400, 200));
        tableScrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        customerTablePanel.add(tableScrollPane, BorderLayout.CENTER);

        // Right panel for entering and managing customer details
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Title for the customer details section
        JLabel titleLabel = new JLabel("Enter Customer Details");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        rightPanel.add(titleLabel, gbc);

        // Input fields for customer details
        JLabel customerCodeLabel = new JLabel("Customer Code:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        rightPanel.add(customerCodeLabel, gbc);

        customerCodeField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 1;
        rightPanel.add(customerCodeField, gbc);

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

        // Buttons for customer management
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

        // Container for button panel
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

        // Combine table and detail panels
        centerPanel.add(customerTablePanel, BorderLayout.CENTER);
        centerPanel.add(rightPanel, BorderLayout.EAST);

        // Add panels to the main layout
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        // File handling and data loading
        checkAndCreateDataFile();
        loadCustomerData();

        // Action listeners for buttons
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCustomer();
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(                ActionEvent e) {
                editCustomer();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteCustomer();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });

        // List selection listener for table
        customerTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedRow = customerTable.getSelectedRow();
                    if (selectedRow != -1) {
                        // Populate fields with selected row data
                        customerCodeField.setText((String) tableModel.getValueAt(selectedRow, 0));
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

    // Checks if the customer data file exists, and creates it if it doesn't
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

    // Loads customer data from the file into the table
    private void loadCustomerData() {
        tableModel.setRowCount(0);

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 6) {
                    Vector<String> row = new Vector<>();
                    row.add(parts[0]); // CUSTOMER CODE
                    row.add(parts[1]); // FULL NAME
                    row.add(parts[2]); // LOCATION
                    row.add(parts[3]); // PHONE
                    row.add(parts[4]); // DEBIT AMOUNT
                    row.add(parts[5]); // CREDIT AMOUNT
                    tableModel.addRow(row);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Adds a new customer to the table and saves the data
    private void addCustomer() {
        String customerCode = customerCodeField.getText();
        String fullName = fullNameField.getText();
        String location = locationField.getText();
        String contact = contactField.getText();
        String debitAmount = debitAmountField.getText();
        String creditAmount = creditAmountField.getText();

        if (customerCode.isEmpty() || fullName.isEmpty() || location.isEmpty() || contact.isEmpty()
                || debitAmount.isEmpty() || creditAmount.isEmpty()) {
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
        newRow.add(customerCode);
        newRow.add(fullName);
        newRow.add(location);
        newRow.add(contact);
        newRow.add(debitAmount);
        newRow.add(creditAmount);

        tableModel.addRow(newRow);
        saveCustomerData();
        clearFields();
    }

    // Add a new customer to customers.txt
    public String addNewCustomer(String customerName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFilePath, true))) {
            String lastCustomerCode = getLastCustomerCode();
            String newCustomerCode = generateNextCustomerCode(lastCustomerCode);
            writer.write(newCustomerCode + "," + customerName + ",Placeholder City,000-000-0000,0,0");
            writer.newLine();
            return newCustomerCode;
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }


    // Edits the selected customer's information in the table
    private void editCustomer() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to edit.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String customerCode = customerCodeField.getText();
        String fullName = fullNameField.getText();
        String location = locationField.getText();
        String contact = contactField.getText();
        String debitAmount = debitAmountField.getText();
        String creditAmount = creditAmountField.getText();

        if (customerCode.isEmpty() || fullName.isEmpty() || location.isEmpty() || contact.isEmpty()
                || debitAmount.isEmpty() || creditAmount.isEmpty()) {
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

        // Update the table model
        tableModel.setValueAt(customerCode, selectedRow, 0);
        tableModel.setValueAt(fullName, selectedRow, 1);
        tableModel.setValueAt(location, selectedRow, 2);
        tableModel.setValueAt(contact, selectedRow, 3);
        tableModel.setValueAt(debitAmount, selectedRow, 4);
        tableModel.setValueAt(creditAmount, selectedRow, 5);

        saveCustomerData();
        clearFields();
    }

    // Deletes the selected customer from the table
    private void deleteCustomer() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.removeRow(selectedRow);
        saveCustomerData();
        clearFields();
    }

    // Clears all input fields
    private void clearFields() {
        customerCodeField.setText("");
        fullNameField.setText("");
        locationField.setText("");
        contactField.setText("");
        debitAmountField.setText("");
        creditAmountField.setText("");
    }

    // Saves the current customer data to the file
    private void saveCustomerData() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFilePath))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String customerCode = (String) tableModel.getValueAt(i, 0);
                String fullName = (String) tableModel.getValueAt(i, 1);
                String location = (String) tableModel.getValueAt(i, 2);
                String contact = (String) tableModel.getValueAt(i, 3);
                String debitAmount = (String) tableModel.getValueAt(i, 4);
                String creditAmount = (String) tableModel.getValueAt(i, 5);

                writer.write(customerCode + "," + fullName + "," + location + "," + contact + "," + debitAmount + "," + creditAmount);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving customer data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Searches for customers in the table based on the search term
    private void searchCustomers() {
        String searchTerm = searchField.getText().toLowerCase();
        tableModel.setRowCount(0);

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    // Check if the search term matches any relevant part
                    if (containsSearchTerm(parts, searchTerm)) {
                        Vector<String> row = new Vector<>();
                        row.add(parts[0]); // CUSTOMER CODE
                        row.add(parts[1]); // FULL NAME
                        row.add(parts[2]); // LOCATION
                        row.add(parts[3]); // PHONE
                        row.add(parts[4]); // DEBIT AMOUNT
                        row.add(parts[5]); // CREDIT AMOUNT
                        tableModel.addRow(row);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching customer data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // check if there is a search term in array or not
    private boolean containsSearchTerm(String[] parts, String searchTerm) {

        return parts[0].toLowerCase().contains(searchTerm) ||
                parts[1].toLowerCase().contains(searchTerm) ||
                parts[2].toLowerCase().contains(searchTerm);
    }

    // get last customer code from customers.txt
    private String getLastCustomerCode() {
        String lastCode = "";
        try (BufferedReader reader = new BufferedReader(new FileReader(dataFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 0) {
                    lastCode = parts[0];
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lastCode;
    }

    // generate the next customer code
    private String generateNextCustomerCode(String lastCustomerCode) {
        if (lastCustomerCode == null || lastCustomerCode.isEmpty()) {
            return "CUST001";
        }

        try {
            int lastCodeNumber = Integer.parseInt(lastCustomerCode.substring(4));
            int nextCodeNumber = lastCodeNumber + 1;
            return String.format("CUST%03d", nextCodeNumber);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return "CUST001";
        }
    }
}