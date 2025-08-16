import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Dashboard extends JPanel {

    // Panel setup for card switching
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private String userID;
    private String loggedInUserType;
    private JFrame parentFrame;

    public Dashboard(String userID, HashMap<String, String> loginInfo) {
        this.userID = userID;
        this.loggedInUserType = getUserType(userID);

        // Initialize card layout and main panel
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create instances of content panels
        JPanel homePanel = createHomePanel();
        Products productPanel = new Products();
        CurrentStock currentStockPanel = new CurrentStock();
        Customers customersPanel = new Customers();
        Suppliers suppliersPanel = new Suppliers();
        Sales salesPanel = new Sales();
        Purchase purchasePanel = new Purchase();
        Users usersPanel = new Users();

        // Add content panels to main panel
        mainPanel.add(homePanel, "Home");
        mainPanel.add(productPanel, "Product");
        mainPanel.add(currentStockPanel, "Current Stock");
        mainPanel.add(customersPanel, "Customers");
        mainPanel.add(suppliersPanel, "Suppliers");
        mainPanel.add(salesPanel, "Sales");
        mainPanel.add(purchasePanel, "Purchase");
        // Add users panel if user is an administrator
        if (loggedInUserType != null && loggedInUserType.equals("ADMINISTRATOR")) {
            mainPanel.add(usersPanel, "Users");
        }

        // Set layout and add main panel
        setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        // Show home panel initially
        cardLayout.show(mainPanel, "Home");
    }
    // Get user ID
    public String getUserID(){
        return this.userID;
    }
    // Method to display selected panel
    public void showCard(String cardName) {
        cardLayout.show(mainPanel, cardName);
    }

    // Create home panel with welcome message
    private JPanel createHomePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.LIGHT_GRAY);
        panel.setLayout(new GridBagLayout());

        JLabel welcomeLabel = new JLabel("Welcome, " + userID + "! (" + loggedInUserType + ")");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(welcomeLabel, gbc);

        return panel;
    }
    // Method to retrieve user type from users.txt
    public String getUserType(String username) {
        try (BufferedReader reader = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7 && parts[4].trim().equals(username)) {
                    return parts[6].trim();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();

        }
        return null;
    }
}