import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Vector;

public class CurrentStock extends JPanel {
    // UI Components
    private JTable stockTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton refreshButton;

    // File path for products data
    private String productsFilePath = "products.txt";

    public CurrentStock() {
        setLayout(new BorderLayout());

        // Top panel for search and refresh functionality
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel searchLabel = new JLabel("Search:");
        searchField = new JTextField(20);

        // Action listener for search field
        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchStock();
            }
        });

        // Refresh button to reload stock data
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadStockData();
                searchField.setText("");
            }
        });

        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(refreshButton);

        // Center panel for the stock table
        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel stockTablePanel = new JPanel(new BorderLayout());

        // Stock table configuration
        String[] columnNames = {"CODE", "PRODUCT", "COST", "PRICE", "BRAND", "QUANTITY", "DATE"};
        tableModel = new DefaultTableModel(columnNames, 0);
        stockTable = new JTable(tableModel);
        stockTable.setShowGrid(true);
        stockTable.setGridColor(Color.BLACK);
        JScrollPane tableScrollPane = new JScrollPane(stockTable);
        tableScrollPane.setPreferredSize(new Dimension(400, 200));

        tableScrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        stockTablePanel.add(tableScrollPane, BorderLayout.CENTER);
        centerPanel.add(stockTablePanel, BorderLayout.CENTER);

        // Add panels to the main layout
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        // Load initial stock data
        loadStockData();
    }

    // Loads stock data from the products file into the table
    private void loadStockData() {
        tableModel.setRowCount(0); // Clear existing data

        try (BufferedReader reader = new BufferedReader(new FileReader(productsFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    Vector<String> row = new Vector<>();
                    row.add(parts[0]); // CODE
                    row.add(parts[1]); // PRODUCT
                    row.add(parts[2]); // COST
                    row.add(parts[3]); // PRICE
                    row.add(parts[4]); // BRAND
                    row.add(parts[5]); // QUANTITY
                    row.add(parts[6]); // DATE
                    tableModel.addRow(row);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading stock data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Searches for stock items in the table based on the search term
    private void searchStock() {
        String searchTerm = searchField.getText().toLowerCase();
        tableModel.setRowCount(0); // Clear existing data

        try (BufferedReader reader = new BufferedReader(new FileReader(productsFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    // Check if any field matches the search term
                    if (containsSearchTerm(parts, searchTerm)) {
                        Vector<String> row = new Vector<>();
                        row.add(parts[0]); // CODE
                        row.add(parts[1]); // PRODUCT
                        row.add(parts[2]); // COST
                        row.add(parts[3]); // PRICE
                        row.add(parts[4]); // BRAND
                        row.add(parts[5]); // QUANTITY
                        row.add(parts[6]); // DATE
                        tableModel.addRow(row);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching stock data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Checks if any part of the product data contains the search term
    private boolean containsSearchTerm(String[] parts, String searchTerm) {
        for (String part : parts) {
            if (part.toLowerCase().contains(searchTerm)) {
                return true;
            }
        }
        return false;
    }
}