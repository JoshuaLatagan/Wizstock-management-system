import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.*;
import java.util.Vector;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.ArrayList;

public class Purchase extends JPanel {
    // UI components
    private JTable purchaseTable;
    private DefaultTableModel tableModel;
    private JTextField searchField, productCodeField, productNameField, dateField,
            quantityField, costPriceField, sellingPriceField, brandField;
    private JComboBox<String> supplierComboBox;
    private JButton addSupplierButton, purchaseButton, deleteButton, clearButton, refreshButton;

    // File paths for data storage
    private String dataFilePath = "purchases.txt";
    private String suppliersFilePath = "suppliersDetails.txt";
    private String productsFilePath = "products.txt";

    public Purchase() {
        setLayout(new BorderLayout());

        // Top panel for search and refresh functionality
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        JLabel searchLabel = new JLabel("Search:");
        searchField = new JTextField(20);
        topPanel.add(searchLabel);
        topPanel.add(searchField);

        refreshButton = new JButton("REFRESH");
        topPanel.add(refreshButton);

        // Center panel for table and purchase details
        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel purchaseTablePanel = new JPanel(new BorderLayout());

        // Purchase table configuration
        String[] columnNames = {"PURCHASE ID", "PRODUCT CODE", "PRODUCT NAME", "QUANTITY", "TOTAL COST"};
        tableModel = new DefaultTableModel(columnNames, 0);
        purchaseTable = new JTable(tableModel);
        purchaseTable.setShowGrid(true);
        purchaseTable.setGridColor(Color.BLACK);
        JScrollPane tableScrollPane = new JScrollPane(purchaseTable);
        tableScrollPane.setPreferredSize(new Dimension(400, 200));
        tableScrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        purchaseTablePanel.add(tableScrollPane, BorderLayout.CENTER);

        // Right panel for entering and managing purchase details
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Title for the purchase details section
        JLabel enterDetailsLabel = new JLabel("Purchase Product");
        enterDetailsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        rightPanel.add(enterDetailsLabel, gbc);

        // Supplier selection
        JLabel supplierLabel = new JLabel("Supplier:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        rightPanel.add(supplierLabel, gbc);

        supplierComboBox = new JComboBox<>();
        loadSuppliers();
        gbc.gridx = 1;
        gbc.gridy = 1;
        rightPanel.add(supplierComboBox, gbc);

        // Button to add a new supplier
        addSupplierButton = new JButton("Click to add a new Supplier");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        rightPanel.add(addSupplierButton, gbc);

        // Input fields for purchase details
        JLabel productCodeLabel = new JLabel("Product Code:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        rightPanel.add(productCodeLabel, gbc);

        productCodeField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        rightPanel.add(productCodeField, gbc);

        JLabel productNameLabel = new JLabel("Product Name:");
        gbc.gridx = 0;
        gbc.gridy = 4;
        rightPanel.add(productNameLabel, gbc);

        productNameField = new JTextField(10);
        productNameField.setEditable(true);
        productNameField.setDisabledTextColor(Color.BLACK);
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        rightPanel.add(productNameField, gbc);

        JLabel dateLabel = new JLabel("Date:");
        gbc.gridx = 0;
        gbc.gridy = 5;
        rightPanel.add(dateLabel, gbc);

        dateField = new JTextField(10);
        dateField.setText(new SimpleDateFormat("dd/MM/yyyy").format(Calendar.getInstance().getTime()));
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        rightPanel.add(dateField, gbc);

        JLabel quantityLabel = new JLabel("Quantity:");
        gbc.gridx = 0;
        gbc.gridy = 6;
        rightPanel.add(quantityLabel, gbc);

        quantityField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        rightPanel.add(quantityField, gbc);

        JLabel costPriceLabel = new JLabel("Cost Price:");
        gbc.gridx = 0;
        gbc.gridy = 7;
        rightPanel.add(costPriceLabel, gbc);

        costPriceField = new JTextField(10);
        costPriceField.setEditable(true);
        costPriceField.setDisabledTextColor(Color.BLACK);
        gbc.gridx = 1;
        gbc.gridy = 7;
        rightPanel.add(costPriceField, gbc);

        JLabel sellingPriceLabel = new JLabel("Selling Price:");
        gbc.gridx = 0;
        gbc.gridy = 8;
        rightPanel.add(sellingPriceLabel, gbc);

        sellingPriceField = new JTextField(10);
        sellingPriceField.setEditable(true);
        sellingPriceField.setDisabledTextColor(Color.BLACK);
        gbc.gridx = 1;
        gbc.gridy = 8;
        rightPanel.add(sellingPriceField, gbc);

        JLabel brandLabel = new JLabel("Brand:");
        gbc.gridx = 0;
        gbc.gridy = 9;
        rightPanel.add(brandLabel, gbc);

        brandField = new JTextField(10);
        brandField.setEditable(true);
        brandField.setDisabledTextColor(Color.BLACK);
        gbc.gridx = 1;
        gbc.gridy = 9;
        rightPanel.add(brandField, gbc);

        // Buttons for purchase management
        purchaseButton = new JButton("Purchase");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("CLEAR");

        // Button styling
        Dimension buttonSize = new Dimension(95, 30);
        purchaseButton.setPreferredSize(buttonSize);
        deleteButton.setPreferredSize(buttonSize);
        clearButton.setPreferredSize(new Dimension(205, 30));

        clearButton.setBackground(purchaseButton.getBackground());
        clearButton.setForeground(purchaseButton.getForeground());
        clearButton.setFocusPainted(purchaseButton.isFocusPainted());
        clearButton.setBorder(purchaseButton.getBorder());

        addSupplierButton.setPreferredSize(clearButton.getPreferredSize());

        // Panel for purchase and delete buttons
        JPanel topButtonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        topButtonsPanel.add(purchaseButton);
        topButtonsPanel.add(deleteButton);

        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        rightPanel.add(topButtonsPanel, gbc);

        // Panel for clear button
        gbc.gridx = 0;
        gbc.gridy = 11;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        rightPanel.add(clearButton, gbc);

        // Combine table and details panels
        centerPanel.add(purchaseTablePanel, BorderLayout.CENTER);
        centerPanel.add(rightPanel, BorderLayout.EAST);

        // Add panels to the main layout
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        // Check for data files and create if they don't exist
        checkAndCreateDataFile(dataFilePath);
        checkAndCreateDataFile(productsFilePath);
        checkAndCreateDataFile(suppliersFilePath);

        // Load initial data
        loadPurchaseData();
        loadSuppliers();

        // Action listeners for buttons
        purchaseButton.addActionListener(e -> purchaseProduct());
        deleteButton.addActionListener(e -> deletePurchase());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> refreshTable());
        addSupplierButton.addActionListener(e -> addNewSupplier());

        // Key listener for search field
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    searchPurchase(searchField.getText());
                }
            }
        });

        // List selection listener for the table
        purchaseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = purchaseTable.getSelectedRow();
                if (selectedRow != -1) {
                    populateFields(selectedRow);
                }
            }
        });

        // Action listener for product code field
        productCodeField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                autoPopulateProductDetails();
            }
        });
    }

    // Check data files and create if not available
    private void checkAndCreateDataFile(String filePath) {
        File dataFile = new File(filePath);
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Loads purchase data from the file into the table
    private void loadPurchaseData() {
        try (BufferedReader reader = new BufferedReader(new FileReader(dataFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    Vector<String> row = new Vector<>();
                    row.add(parts[0]); // PURCHASE ID
                    row.add(parts[1]); // PRODUCT CODE
                    row.add(parts[2]); // PRODUCT NAME
                    row.add(parts[3]); // QUANTITY
                    row.add(parts[4]); // TOTAL COST
                    tableModel.addRow(row);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading purchase data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Loads suppliers from the file into the combo box
    private void loadSuppliers() {
        supplierComboBox.removeAllItems();
        supplierComboBox.addItem("Add New Supplier");
        try (BufferedReader reader = new BufferedReader(new FileReader(suppliersFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 1) {
                    supplierComboBox.addItem(parts[1]);
                }
            }
            // Add option for new supplier
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading suppliers.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Add new supplier to suppliers.txt
    private void addNewSupplier() {
        String newSupplierName = JOptionPane.showInputDialog(this, "Enter new supplier name:");
        if (newSupplierName != null && !newSupplierName.trim().isEmpty()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(suppliersFilePath, true))) {
                String newSupplierCode = generateSupplierCode();
                writer.write(newSupplierCode + "," + newSupplierName);
                writer.newLine();
                loadSuppliers();
                supplierComboBox.setSelectedItem(newSupplierName);
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error adding new supplier.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Generate new supplier code
    private String generateSupplierCode() {
        return "SUP" + System.currentTimeMillis();
    }

    // Handles the purchase of a product
    private void purchaseProduct() {
        // Get data from the input fields
        String productCode = productCodeField.getText();
        String productName = productNameField.getText();
        String date = dateField.getText();
        String quantityStr = quantityField.getText();
        String costPriceStr = costPriceField.getText();

        // Validate the input fields
        if (productCode.isEmpty() || productName.isEmpty() || date.isEmpty() || quantityStr.isEmpty() || costPriceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int quantity;
        double costPrice;
        try {
            quantity = Integer.parseInt(quantityField.getText());
            costPrice = Double.parseDouble(costPriceField.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid quantity or cost price.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Calculate total cost
        double totalCost = quantity * costPrice;

        // Generate a unique purchase ID
        String purchaseId = generatePurchaseId();

        // Create a new row for the purchase table
        Vector<String> newRow = new Vector<>();
        newRow.add(purchaseId);
        newRow.add(productCode);
        newRow.add(productName);
        newRow.add(String.valueOf(quantity));
        newRow.add(String.valueOf(totalCost));

        // Add the new row to the purchase table model
        tableModel.addRow(newRow);

        // Save the new purchase to purchases.txt
        savePurchaseData();

        // Update product quantity in products.txt
        updateProductQuantity(productCode, quantity);

        // Clear the input fields
        clearFields();

        // Display a success message
        JOptionPane.showMessageDialog(this, "Purchase added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // Generate purchase id
    private String generatePurchaseId() {
        return "P" + System.currentTimeMillis();
    }

    // Delete the selected row from purchase.txt
    private void deletePurchase() {
        int selectedRow = purchaseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a purchase to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.removeRow(selectedRow);
        savePurchaseData();
    }

    // Clears all input fields
    private void clearFields() {
        productCodeField.setText("");
        productNameField.setText("");
        dateField.setText("");
        quantityField.setText("");
        costPriceField.setText("");
        sellingPriceField.setText("");
        brandField.setText("");
        supplierComboBox.setSelectedIndex(0);
    }

    // Saves the current purchase data to the file
    private void savePurchaseData() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFilePath))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Vector row = (Vector) tableModel.getDataVector().elementAt(i);
                String line = String.join(",", row);
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving purchase data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Refreshes the table by reloading the data from the file
    private void refreshTable() {
        tableModel.setRowCount(0); // Clear the table
        loadPurchaseData(); // Reload data from the file
    }

    // Search for a purchase
    private void searchPurchase(String searchText) {
        if (searchText.trim().isEmpty()) {
            refreshTable();
        } else {
            tableModel.setRowCount(0);
            try (BufferedReader reader = new BufferedReader(new FileReader(dataFilePath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains(searchText)) {
                        String[] parts = line.split(",");
                        tableModel.addRow(parts);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error searching purchase data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Populate fields
    private void populateFields(int selectedRow) {
        String purchaseId = (String) tableModel.getValueAt(selectedRow, 0);
        String productCode = (String) tableModel.getValueAt(selectedRow, 1);
        String productName = (String) tableModel.getValueAt(selectedRow, 2);
        String quantity = (String) tableModel.getValueAt(selectedRow, 3);
        String totalCost = (String) tableModel.getValueAt(selectedRow, 4);

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5 && parts[0].equals(purchaseId)) {
                    productCodeField.setText(productCode);
                    productNameField.setText(productName);
                    quantityField.setText(quantity);

                    try {
                        double costPrice = Double.parseDouble(totalCost) / Integer.parseInt(quantity);
                        costPriceField.setText(String.valueOf(costPrice));
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(this, "Error calculating cost price.", "Error", JOptionPane.ERROR_MESSAGE);
                    }

                    findProductDetails(productCode);
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading purchase details.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Find product details using product code
    private void findProductDetails(String productCode) {
        try (BufferedReader reader = new BufferedReader(new FileReader(productsFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 7 && parts[0].equals(productCode)) {
                    String supplier = parts[5];
                    String brand = parts[6];
                    supplierComboBox.setSelectedItem(supplier);
                    brandField.setText(brand);
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading product details.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Update product quantity
    private void updateProductQuantity(String productCode, int purchasedQuantity) {
        try {

            List<String> lines = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new FileReader(productsFilePath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }

            for (int i = 0; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",");
                if (parts.length > 5 && parts[0].equals(productCode)) {
                    int currentQuantity = Integer.parseInt(parts[5]);
                    int updatedQuantity = currentQuantity + purchasedQuantity;
                    parts[5] = String.valueOf(updatedQuantity);
                    lines.set(i, String.join(",", parts));
                    break;
                }
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(productsFilePath))) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating product quantity.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Auto populate product details when product code entered
    private void autoPopulateProductDetails() {
        String productCode = productCodeField.getText().trim();
        if (!productCode.isEmpty()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(productsFilePath))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 6 && parts[0].trim().equals(productCode)) {

                        productNameField.setText(parts[1].trim());
                        costPriceField.setText(parts[2].trim());
                        sellingPriceField.setText(parts[3].trim());
                        brandField.setText(parts[4].trim());

                        String supplier = parts.length > 5 ? parts[5].trim() : "";
                        if (!supplier.isEmpty()) {
                            supplierComboBox.setSelectedItem(supplier);
                        }
                        return;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error reading product data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}