import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.*;
import java.util.Vector;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.ArrayList;

public class Sales extends JPanel {
    // UI components
    private JTable salesTable;
    private DefaultTableModel tableModel;
    private JTextField searchField, customerCodeField, productCodeField, dateField,
            sellingPriceField, quantityField, productNameField;
    private JComboBox<String> customerComboBox;
    private JButton sellButton, deleteButton, clearButton, refreshButton;

    // File paths for data storage
    private static final String SALES_DATA_FILE = "sales.txt";
    private static final String PRODUCTS_DATA_FILE = "products.txt";
    private static final String CUSTOMERS_DATA_FILE = "customers.txt";


    public Sales() {
        setLayout(new BorderLayout());

        // Top panel for search and refresh functionality
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.X_AXIS));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JLabel searchLabel = new JLabel("Search:");
        searchField = new JTextField(20);
        searchField.setMaximumSize(searchField.getPreferredSize());

        // Action listener for the search field
        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchSales();
            }
        });

        // Refresh button to reload sales data
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadSalesData();
            }
        });

        topPanel.add(searchLabel);
        topPanel.add(Box.createRigidArea(new Dimension(5, 0)));
        topPanel.add(searchField);
        topPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        topPanel.add(refreshButton);

        // Center panel for table and sales details
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 10));

        // Sales table configuration
        JPanel salesTablePanel = new JPanel(new BorderLayout());

        String[] columnNames = {"SALES ID", "PRODUCT", "PRODUCT NAME", "QUANTITY", "REVENUE", "NAME"};
        tableModel = new DefaultTableModel(columnNames, 0);
        salesTable = new JTable(tableModel);
        salesTable.setShowGrid(true);
        salesTable.setGridColor(Color.BLACK);
        JScrollPane tableScrollPane = new JScrollPane(salesTable);
        tableScrollPane.setPreferredSize(new Dimension(400, 200));
        tableScrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        salesTablePanel.setPreferredSize(null);
        salesTablePanel.add(tableScrollPane, BorderLayout.CENTER);

        // Right panel for entering and managing sales details
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title for the sales details section
        JLabel enterDetailsLabel = new JLabel("Sell Product");
        enterDetailsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        rightPanel.add(enterDetailsLabel, gbc);

        // Customer Code
        JLabel customerCodeLabel = new JLabel("Customer Code:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        rightPanel.add(customerCodeLabel, gbc);

        customerCodeField = new JTextField(10);
        customerCodeField.setEditable(false);
        customerCodeField.setBackground(new JTextField().getBackground());
        gbc.gridx = 1;
        gbc.gridy = 1;
        rightPanel.add(customerCodeField, gbc);

        // Customer ComboBox
        customerComboBox = new JComboBox<>();
        loadCustomerList();

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        rightPanel.add(customerComboBox, gbc);

        // Item listener for customer combo box
        customerComboBox.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    String selectedCustomer = (String) customerComboBox.getSelectedItem();
                    if ("Add New Customer".equals(selectedCustomer)) {
                        // Add new customer
                        String newCustomerName = JOptionPane.showInputDialog(Sales.this, "Enter new customer name:");
                        if (newCustomerName != null && !newCustomerName.trim().isEmpty()) {
                            Customers customersPanel = new Customers();
                            String newCustomerCode = customersPanel.addNewCustomer(newCustomerName);
                            if(!newCustomerCode.isEmpty()){
                                loadCustomerList();
                                customerComboBox.setSelectedItem(newCustomerName);
                                customerCodeField.setText(newCustomerCode);


                            }
                            else{
                                customerComboBox.setSelectedIndex(0);
                                JOptionPane.showMessageDialog(Sales.this, "Error adding new customer.", "Error", JOptionPane.ERROR_MESSAGE);

                            }


                        }
                        else {
                            customerComboBox.setSelectedIndex(0);
                        }
                    } else {
                        // Get customer code
                        String customerCode = getCustomerCode(selectedCustomer);
                        customerCodeField.setText(customerCode);
                    }
                }
            }
        });

        // Product Code
        JLabel productCodeLabel = new JLabel("Product Code:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        rightPanel.add(productCodeLabel, gbc);

        productCodeField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 3;
        rightPanel.add(productCodeField, gbc);

        // Product Name
        JLabel productNameLabel = new JLabel("Product Name:");
        gbc.gridx = 0;
        gbc.gridy = 4;
        rightPanel.add(productNameLabel, gbc);

        productNameField = new JTextField(10);
        productNameField.setEditable(true);
        productNameField.setBackground(new JTextField().getBackground());
        gbc.gridx = 1;
        gbc.gridy = 4;
        rightPanel.add(productNameField, gbc);

        // Action listener for product code field
        productCodeField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                autoPopulateProductDetails();
            }
        });

        // Date
        JLabel dateLabel = new JLabel("Date:");
        gbc.gridx = 0;
        gbc.gridy = 5;
        rightPanel.add(dateLabel, gbc);

        dateField = new JFormattedTextField(new SimpleDateFormat("dd/MM/yyyy"));
        dateField.setColumns(10);

        gbc.gridx = 1;
        gbc.gridy = 5;
        rightPanel.add(dateField, gbc);

        // Selling Price
        JLabel sellingPriceLabel = new JLabel("Selling Price:");
        gbc.gridx = 0;
        gbc.gridy = 6;
        rightPanel.add(sellingPriceLabel, gbc);

        sellingPriceField = new JTextField(10);
        sellingPriceField.setEditable(true);
        sellingPriceField.setBackground(new JTextField().getBackground());
        gbc.gridx = 1;
        gbc.gridy = 6;
        rightPanel.add(sellingPriceField, gbc);

        // Quantity
        JLabel quantityLabel = new JLabel("Quantity:");
        gbc.gridx = 0;
        gbc.gridy = 7;
        rightPanel.add(quantityLabel, gbc);

        quantityField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 7;
        rightPanel.add(quantityField, gbc);

        // Buttons for sales management
        sellButton = new JButton("SELL");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("CLEAR");

        // Button styling
        Dimension buttonSize = new Dimension(120, 30);
        sellButton.setPreferredSize(buttonSize);
        deleteButton.setPreferredSize(buttonSize);
        clearButton.setPreferredSize(buttonSize);

        // Panel for delete and clear buttons
        JPanel smallButtonPanel = new JPanel(new GridLayout(1,2,5,0));
        smallButtonPanel.add(deleteButton);
        smallButtonPanel.add(clearButton);

        // Panel for sell button
        JPanel sellButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        sellButtonPanel.add(sellButton);

        // Main button panel
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        GridBagConstraints buttonGbc = new GridBagConstraints();

        buttonGbc.gridx = 0;
        buttonGbc.gridy = 0;
        buttonGbc.insets = new Insets(5, 0, 0, 0);
        buttonPanel.add(sellButtonPanel, buttonGbc);

        buttonGbc.gridx = 0;
        buttonGbc.gridy = 1;
        buttonGbc.weighty = 1.0;
        buttonGbc.anchor = GridBagConstraints.NORTH;
        buttonPanel.add(smallButtonPanel, buttonGbc);


        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        rightPanel.add(buttonPanel, gbc);

        // Combine table and details panels
        centerPanel.add(salesTablePanel, BorderLayout.CENTER);
        centerPanel.add(rightPanel, BorderLayout.EAST);

        // Add panels to the main layout
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        // Check and create data files
        checkAndCreateDataFile(SALES_DATA_FILE);
        checkAndCreateDataFile(PRODUCTS_DATA_FILE);
        checkAndCreateDataFile(CUSTOMERS_DATA_FILE);

        // Load initial data
        loadSalesData();

        // Action listeners for buttons
        sellButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sellProduct();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSale();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });
    }
    private void setFieldDefaults(JTextField field) {
        field.setBackground(new JTextField().getBackground());
        field.setBorder(UIManager.getBorder("TextField.border"));
    }
    // Sells a product and updates the sales table and data files
    private void sellProduct() {
        // 1. Get data from the input fields
        String customerCode = customerCodeField.getText();
        String productCode = productCodeField.getText();
        String date = dateField.getText();
        String sellingPriceStr = sellingPriceField.getText();
        String quantityStr = quantityField.getText();

        // 2. Validate the input fields
        if (customerCode.isEmpty() || productCode.isEmpty() || date.isEmpty() || sellingPriceStr.isEmpty() || quantityStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double sellingPrice;
        int quantity;
        try {
            sellingPrice = Double.parseDouble(sellingPriceStr);
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid selling price or quantity.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. Check if the product exists and get available quantity
        int availableQuantity = getProductQuantity(productCode);
        if (availableQuantity == -1) {
            JOptionPane.showMessageDialog(this, "Product not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if enough quantity is available
        if (quantity > availableQuantity) {
            JOptionPane.showMessageDialog(this, "Not enough quantity available. Available: " + availableQuantity, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 4. Calculate the revenue
        double revenue = sellingPrice * quantity;

        // 5. Get customer name from the selected item in the combo box
        String customerName = (String) customerComboBox.getSelectedItem();
        if (customerName == null || customerName.equals("Add New Customer")) {
            JOptionPane.showMessageDialog(this, "Please select a valid customer.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 6. Generate a unique sales ID
        String salesId = generateSalesId();

        // 7. Create a new row for the sales table
        Vector<String> newRow = new Vector<>();
        newRow.add(salesId);
        newRow.add(productCode);
        newRow.add(getProductName(productCode));
        newRow.add(String.valueOf(quantity));
        newRow.add(String.valueOf(revenue));
        newRow.add(customerName);

        // 8. Add the new row to the sales table model
        tableModel.addRow(newRow);

        // 9. Save the new sale to sales.txt
        saveSalesData();

        // 10. Update product quantity in products.txt
        updateProductQuantity(productCode, availableQuantity - quantity);

        // 11. Clear the input fields
        clearFields();

        // 12. Display a success message
        JOptionPane.showMessageDialog(this, "Sale added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // Get product name from product.txt file
    private String getProductName(String productCode) {
        try (BufferedReader reader = new BufferedReader(new FileReader(PRODUCTS_DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 0 && parts[0].equals(productCode)) {
                    return parts[1];
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get product quantity from products.txt
    private int getProductQuantity(String productCode) {
        try (BufferedReader reader = new BufferedReader(new FileReader(PRODUCTS_DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 5 && parts[0].equals(productCode)) {
                    return Integer.parseInt(parts[5]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // Update product quantity in products.txt
    private void updateProductQuantity(String productCode, int newQuantity) {
        try {
            List<String> lines = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new FileReader(PRODUCTS_DATA_FILE))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length > 5 && parts[0].equals(productCode)) {
                        parts[5] = String.valueOf(newQuantity);
                        line = String.join(",", parts);
                    }
                    lines.add(line);
                }
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(PRODUCTS_DATA_FILE))) {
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

    // Deletes the selected sale from the table
    private void deleteSale() {
        int selectedRow = salesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a sale to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Get product code and quantity
        String productCode = (String) tableModel.getValueAt(selectedRow, 1);
        int deletedQuantity = Integer.parseInt((String) tableModel.getValueAt(selectedRow, 3));

        // Remove row
        tableModel.removeRow(selectedRow);

        // Save data to sales.txt
        saveSalesData();

        // Update product quantity
        int currentQuantity = getProductQuantity(productCode);
        if (currentQuantity != -1) {
            updateProductQuantity(productCode, currentQuantity + deletedQuantity);
        }

        // Display message
        JOptionPane.showMessageDialog(this, "Sale deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // Clears all input fields
    private void clearFields() {
        customerCodeField.setText("");
        productCodeField.setText("");
        dateField.setText("");
        sellingPriceField.setText("");
        quantityField.setText("");
        productNameField.setText("");
        customerComboBox.setSelectedIndex(0);
    }

    // Saves the current sales data to the file
    private void saveSalesData() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SALES_DATA_FILE))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Vector row = (Vector) tableModel.getDataVector().elementAt(i);
                String line = String.join(",", row);
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving sales data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // get customer code from customers.txt using customer name
    private String getCustomerCode(String customerName) {
        try (BufferedReader reader = new BufferedReader(new FileReader(CUSTOMERS_DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 1 && parts[1].trim().equals(customerName)) {
                    return parts[0].trim();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "";
    }

    // Generates a unique sales ID
    private String generateSalesId() {
        return "S" + System.currentTimeMillis();
    }

    // Loads the customer list into the customer combo box
    private void loadCustomerList() {
        customerComboBox.removeAllItems();
        try (BufferedReader reader = new BufferedReader(new FileReader(CUSTOMERS_DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 1) {
                    String customerName = parts[1].trim();
                    if (!customerName.isEmpty()) {
                        customerComboBox.addItem(customerName);
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading customer list.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        customerComboBox.addItem("Add New Customer");
    }
    // auto populate product details when product code entered
    private void autoPopulateProductDetails() {
        String productCode = productCodeField.getText().trim();
        if (!productCode.isEmpty()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(PRODUCTS_DATA_FILE))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");

                    if (parts.length >= 6 && parts[0].trim().equals(productCode)) {

                        productNameField.setText(parts[1].trim());
                        sellingPriceField.setText(parts[3].trim());
                        quantityField.setText(parts[5].trim());
                        return;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error reading product data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    // Loads sales data from the file into the table
    private void loadSalesData() {
        tableModel.setRowCount(0);
        try (BufferedReader reader = new BufferedReader(new FileReader(SALES_DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    Vector<String> row = new Vector<>();
                    for (String part : parts) {
                        row.add(part);
                    }
                    tableModel.addRow(row);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading sales data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Searches for sales in the table based on the search term
    private void searchSales() {
        String searchText = searchField.getText().toLowerCase();
        tableModel.setRowCount(0);
        try (BufferedReader reader = new BufferedReader(new FileReader(SALES_DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    boolean match = false;
                    for (String part : parts) {
                        if (part.toLowerCase().contains(searchText)) {
                            match = true;
                            break;
                        }
                    }
                    if (match) {
                        Vector<String> row = new Vector<>();
                        for (String part : parts) {
                            row.add(part);
                        }
                        tableModel.addRow(row);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching sales data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // check data files and create if not available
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


}