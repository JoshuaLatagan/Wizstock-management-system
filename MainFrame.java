import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;

public class MainFrame extends JFrame {
    // Layout manager for switching between panels
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private Sidebar sidebar;
    private JButton menuButton;
    private LoginPage loginPage;
    private Dashboard dashboard;
    private JPanel topPanel;
    private JLabel userLabel;

    public MainFrame(String userId, HashMap<String, String> loginInfo) {
        // Setting up the main frame
        setTitle("WizStock Manager");
        setSize(1150, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initializing layout and main panel
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        // Initializing dashboard
        dashboard = new Dashboard(userId, loginInfo);
        // Initializing sidebar
        sidebar = new Sidebar(dashboard);
        sidebar.setMainFrame(this);

        // Creating and styling the menu button
        menuButton = new JButton("MENU");
        styleMenuButton(menuButton);
        menuButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleSidebar();
            }
        });
        // Style User Label
        userLabel = new JLabel();
        styleUserLabel(userLabel);
        // Set the user information on label
        String userType = dashboard.getUserType(userId);
        userLabel.setText("User: " + userId + " (" + userType + ")");
        topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(64, 64, 64));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        JPanel menuPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        menuPanel.setOpaque(false);
        menuPanel.add(menuButton);
        topPanel.add(menuPanel, BorderLayout.WEST);
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        userPanel.setOpaque(false);
        userPanel.add(userLabel);
        topPanel.add(userPanel, BorderLayout.EAST);
        // Setting layout and adding components to the frame
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        mainPanel.add(dashboard, "Dashboard");
        cardLayout.show(mainPanel, "Dashboard");
    }
    // Method to toggle the visibility of the sidebar
    private void toggleSidebar() {
        sidebar.setVisible(!sidebar.isVisible());
    }
    // Method to show the dashboard panel
    public void showDashboard(String userId, HashMap<String, String> loginInfo) {
        if (loginPage != null && loginPage.dialog != null) {
            mainPanel.remove(loginPage.dialog.getContentPane());
        }
        dashboard = new Dashboard(userId, loginInfo);
        mainPanel.add(dashboard, "Dashboard");
        sidebar.setDashboard(dashboard);
        // Update the user information label
        String userType = dashboard.getUserType(userId);
        userLabel.setText("User: " + userId + " (" + userType + ")");
        cardLayout.show(mainPanel, "Dashboard");
        sidebar.setVisible(false);
    }
    // Style menu button
    private void styleMenuButton(JButton button) {
        button.setBackground(new Color(64, 64, 64));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        button.setFocusPainted(false);
        // Hover effects
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 100, 100));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(64, 64, 64));
            }
        });
    }
    // Style user info label
    private void styleUserLabel(JLabel label) {
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 10));
    }

}