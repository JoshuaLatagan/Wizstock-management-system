import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;
import java.util.HashMap;

public class Sidebar extends JPanel {
    private Dashboard dashboard;
    private MainFrame mainFrame;

    public Sidebar(Dashboard dashboard) {
        this.dashboard = dashboard;
        setLayout(new GridLayout(0, 1, 0, 5));
        setBackground(new Color(64, 64, 64));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setVisible(false);

        // Buttons
        add(createHomeButton());
        add(regularButton("Products", "Product"));
        add(regularButton("Current Stock", "Current Stock"));
        add(regularButton("Customers", "Customers"));
        add(regularButton("Suppliers", "Suppliers"));
        add(regularButton("Sales", "Sales"));
        add(regularButton("Purchase", "Purchase"));
        add(regularButton("Users", "Users"));
        add(createLogoutButton());
    }

    // Log out button
    private JButton createLogoutButton() {
        JButton logoutButton = new JButton("Sign Out");
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        logoutButton.setFocusPainted(false);
        logoutButton.setHorizontalAlignment(SwingConstants.CENTER);
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutButton.setBackground(Color.RED);
        // Hover effect
        logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(new Color(200, 0, 0));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutButton.setBackground(Color.RED);
            }
        });

        // Action listener with confirmation dialog
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                        SwingUtilities.getWindowAncestor(Sidebar.this),
                        "Are you sure you want to logout?\nYou will have to login again.",
                        "Confirmation",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (choice == JOptionPane.YES_OPTION) {
                    if (mainFrame != null) {
                        mainFrame.dispose();
                        HashMap<String, String> loginInfo = new HashMap<>();
                        LoginPage loginPage = new LoginPage(loginInfo);
                        loginPage.showLoginDialog();
                    }
                }
            }
        });

        return logoutButton;
    }
    // Setting main frame
    public void setMainFrame(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }
    // Updating dashboard reference
    public void setDashboard(Dashboard dashboard) {
        this.dashboard = dashboard;
        Component[] components = getComponents();
        for (Component component : components) {
            if (component instanceof JButton && ((JButton) component).getText().equals("Sign Out")) {
                remove(component);
                break;
            }
        }
        add(createLogoutButton());

    }
    // Home button with icon
    private JButton createHomeButton() {
        ImageIcon homeIcon = imageIcon("/Icons/homepages_home_house_icon_150665.png");
        JButton button = new JButton(homeIcon);
        styleSidebarButton(button);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setContentAreaFilled(false);
        button.setBorderPainted(true);
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setVerticalAlignment(SwingConstants.CENTER);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        // Action listener for home button
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (dashboard != null) {
                    dashboard.showCard("Home");
                }
            }
        });

        return button;
    }
    // Regular navigation button
    private JButton regularButton(String label, String cardName) {
        JButton button = new JButton(label);
        styleSidebarButton(button);
        button.setBackground(new Color(100, 149, 237));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        // Action listener for buttons
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (dashboard != null) {
                    dashboard.showCard(cardName);
                }
            }
        });

        return button;
    }
    // Style for buttons
    private void styleSidebarButton(JButton button) {
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.CENTER);
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(65, 105, 225));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 149, 237));
            }
        });
    }
    // Load image icon
    private ImageIcon imageIcon(String path) {
        try {
            URL imgURL = getClass().getResource(path);
            if (imgURL != null) {
                Image img = new ImageIcon(imgURL).getImage();
                Image scaledImg = img.getScaledInstance(40, 35, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImg);
            } else {
                System.err.println("Couldn't find file: " + path);
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error loading image: " + e.getMessage());
            return null;
        }
    }
    // Button with an icon
    private JButton iconButton(ImageIcon icon, String cardName) {
        JButton button = new JButton(icon);
        // Action listener for buttons
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (dashboard != null) {
                    dashboard.showCard(cardName);
                }
            }
        });

        return button;
    }
}