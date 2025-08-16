import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.Vector;

public class Users extends JPanel {
    // UI components
    private JTable usersTable;
    private DefaultTableModel tableModel;
    private JTextField fullNameField, locationField, contactField, usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> userTypeComboBox;
    private JButton addButton, deleteButton, clearButton;

    // File path for storing user data
    private String dataFilePath = "users.txt";

    public Users() {
        setLayout(new BorderLayout());

        // Top panel
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.X_AXIS));
        topPanel.add(Box.createHorizontalGlue());

        // Center panel for table and user details
        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel usersTablePanel = new JPanel(new BorderLayout());

        // Users table configuration
        String[] columnNames = {"ID", "NAME", "LOCATION", "PHONE", "USERNAME", "PASSWORD", "USERTYPE"};
        tableModel = new DefaultTableModel(columnNames, 0);
        usersTable = new JTable(tableModel);
        usersTable.setShowGrid(true);
        usersTable.setGridColor(Color.BLACK);
        JScrollPane tableScrollPane = new JScrollPane(usersTable);
        tableScrollPane.setPreferredSize(new Dimension(400, 200));
        tableScrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        usersTablePanel.add(tableScrollPane, BorderLayout.CENTER);

        // Right panel for entering and managing user details
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Title for the user details section
        JLabel enterDetailsLabel = new JLabel("Enter Employee Details");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        rightPanel.add(enterDetailsLabel, gbc);

        // Input fields for user details
        JLabel fullNameLabel = new JLabel("Full Name:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        rightPanel.add(fullNameLabel, gbc);

        fullNameField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 1;
        rightPanel.add(fullNameField, gbc);

        JLabel locationLabel = new JLabel("Location:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        rightPanel.add(locationLabel, gbc);

        locationField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 2;
        rightPanel.add(locationField, gbc);

        JLabel contactLabel = new JLabel("Contact:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        rightPanel.add(contactLabel, gbc);

        contactField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 3;
        rightPanel.add(contactField, gbc);

        JLabel usernameLabel = new JLabel("Username:");
        gbc.gridx = 0;
        gbc.gridy = 4;
        rightPanel.add(usernameLabel, gbc);

        usernameField = new JTextField(10);
        gbc.gridx = 1;
        gbc.gridy = 4;
        rightPanel.add(usernameField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 5;
        rightPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(10);
        gbc.gridx = 1;
        gbc.gridy = 5;
        rightPanel.add(passwordField, gbc);

        JLabel userTypeLabel = new JLabel("User Type:");
        gbc.gridx = 0;
        gbc.gridy = 6;
        rightPanel.add(userTypeLabel, gbc);

        String[] userTypes = {"ADMINISTRATOR", "EMPLOYEE"};
        userTypeComboBox = new JComboBox<>(userTypes);
        gbc.gridx = 1;
        gbc.gridy = 6;
        rightPanel.add(userTypeComboBox, gbc);

        // Buttons for user management
        addButton = new JButton("Add");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("CLEAR");

        // Button styling
        Dimension buttonSize = new Dimension(95, 25);
        addButton.setPreferredSize(buttonSize);
        deleteButton.setPreferredSize(buttonSize);
        clearButton.setPreferredSize(buttonSize);

        clearButton.setBackground(addButton.getBackground());
        clearButton.setForeground(addButton.getForeground());
        clearButton.setFocusPainted(addButton.isFocusPainted());
        clearButton.setBorder(addButton.getBorder());

        // Panel for add and delete buttons
        JPanel buttonsPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        buttonsPanel.add(addButton);
        buttonsPanel.add(deleteButton);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        rightPanel.add(buttonsPanel, gbc);

        // Panel for clear button
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        rightPanel.add(clearButton, gbc);

        // Combine table and details panels
        centerPanel.add(usersTablePanel, BorderLayout.CENTER);
        centerPanel.add(rightPanel, BorderLayout.EAST);

        // Add panels to the main layout
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        // Check for data file and create if it doesn't exist
        checkAndCreateDataFile();

        // Load initial data
        loadUsersData();

        // Action listeners for buttons
        addButton.addActionListener(e -> addEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        clearButton.addActionListener(e -> clearFields());
    }

    // check data file and create if not available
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

    // Loads user data from the file into the table
    private void loadUsersData() {
        try (BufferedReader reader = new BufferedReader(new FileReader(dataFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    Vector<String> row = new Vector<>();
                    row.add(parts[0]); // ID
                    row.add(parts[1]); // NAME
                    row.add(parts[2]); // LOCATION
                    row.add(parts[3]); // PHONE
                    row.add(parts[4]); // USERNAME
                    row.add(parts[5]); // PASSWORD
                    row.add(parts[6]); // USERTYPE
                    tableModel.addRow(row);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading user data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // add new user to users.txt
    private void addEmployee() {
        String fullName = fullNameField.getText();
        String location = locationField.getText();
        String contact = contactField.getText();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String userType = (String) userTypeComboBox.getSelectedItem();

        // Basic input validation
        if (fullName.isEmpty() || location.isEmpty() || contact.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Generate unique ID
        String id = generateUserId();

        // Add user to table model
        Vector<String> newRow = new Vector<>();
        newRow.add(id);
        newRow.add(fullName);
        newRow.add(location);
        newRow.add(contact);
        newRow.add(username);
        newRow.add(password);
        newRow.add(userType);
        tableModel.addRow(newRow);

        // Save user to users.txt
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFilePath, true))) {
            writer.write(id + "," + fullName + "," + location + "," + contact + "," + username + "," + password + "," + userType);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding user.", "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Clear fields
        clearFields();
        JOptionPane.showMessageDialog(this, "User added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // delete selected user from users.txt
    private void deleteEmployee() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Remove user from table model
        tableModel.removeRow(selectedRow);

        // Save changes to users.txt
        saveUsersData();

        JOptionPane.showMessageDialog(this, "User deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // Clears all input fields
    private void clearFields() {
        fullNameField.setText("");
        locationField.setText("");
        contactField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        userTypeComboBox.setSelectedIndex(0);
    }

    // Saves the current user data to the file
    private void saveUsersData() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFilePath))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Vector row = (Vector) tableModel.getDataVector().elementAt(i);
                String line = String.join(",", row);
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving user data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // generate user id
    private String generateUserId() {
        return "U" + System.currentTimeMillis();
    }
}