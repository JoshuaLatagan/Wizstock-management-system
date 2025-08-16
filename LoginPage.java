import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

public class LoginPage {

    JDialog dialog;
    private JTextField userText;
    private JPasswordField passwordText;
    private JLabel messageLabel;
    private HashMap<String, String> loginInfo;

    public LoginPage(HashMap<String, String> loginInfoOriginal) {
        this.loginInfo = loginInfoOriginal;
        // Read user data from a file
        readUsersFromFile();

        // Create the login dialog
        dialog = new JDialog();
        dialog.setTitle("WizStock Manager");
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(410, 350);
        dialog.setLocationRelativeTo(null);
        dialog.setResizable(false);

        // Create the main panel for the dialog
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(64, 64, 64));

        // Title Label
        JLabel titleLabel = new JLabel("WizStock Manager");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Baskerville Old Face", Font.BOLD, 35));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBounds(50, 20, 300, 60);
        panel.add(titleLabel);

        // Username Label
        JLabel userLabel = new JLabel("Username:");
        styleLabel(userLabel);
        userLabel.setBounds(50, 100, 75, 25);
        panel.add(userLabel);

        // Username Text Field
        userText = new JTextField();
        styleTextField(userText);
        userText.setBounds(125, 100, 200, 25);
        panel.add(userText);

        // Password Label
        JLabel passwordLabel = new JLabel("Password:");
        styleLabel(passwordLabel);
        passwordLabel.setBounds(50, 150, 75, 25);
        panel.add(passwordLabel);

        // Password Text Field
        passwordText = new JPasswordField();
        styleTextField(passwordText);
        passwordText.setBounds(125, 150, 200, 25);
        panel.add(passwordText);

        // Login Button
        JButton loginButton = new JButton("Login");
        styleButton(loginButton);
        loginButton.setBounds(125, 200, 100, 25);
        loginButton.setFocusPainted(false);
        panel.add(loginButton);

        // Reset Button
        JButton resetButton = new JButton("Clear");
        styleButton(resetButton);
        resetButton.setBounds(225, 200, 100, 25);
        resetButton.setFocusPainted(false);
        panel.add(resetButton);

        // Message Label
        messageLabel = new JLabel();
        messageLabel.setBounds(125, 250, 250, 35);
        messageLabel.setFont(new Font(null, Font.ITALIC, 25));
        panel.add(messageLabel);

        dialog.setContentPane(panel);

        // Action listener for the login button
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Get the entered username and password
                String userID = userText.getText();
                String password = String.valueOf(passwordText.getPassword());

                // Check if the username exists
                if (loginInfo.containsKey(userID)) {
                    // Check if the password matches
                    if (loginInfo.get(userID).equals(password)) {
                        messageLabel.setForeground(Color.green);
                        messageLabel.setText("Login successful");
                        dialog.dispose(); // Close the login dialog

                        // Open the main application frame
                        MainFrame mainFrame = new MainFrame(userID, loginInfo);
                        mainFrame.setVisible(true);

                    } else {
                        messageLabel.setForeground(Color.red);
                        messageLabel.setText("Invalid password");
                    }
                } else {
                    messageLabel.setForeground(Color.red);
                    messageLabel.setText("Invalid username");
                }
            }
        });

        // Action listener for the reset button
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Clear the text fields and message label
                userText.setText("");
                passwordText.setText("");
                messageLabel.setText("");
            }
        });
    }

    // Show the login dialog
    public void showLoginDialog() {
        dialog.setVisible(true);
    }

    // Read user data from the "users.txt" file
    private void readUsersFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    loginInfo.put(parts[4].trim(), parts[5].trim()); // Store username and password
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error reading users from file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper methods for styling
    private void styleLabel(JLabel label) {
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
    }

    private void styleTextField(JTextField textField) {
        textField.setBackground(new Color(220, 220, 220));
        textField.setForeground(Color.BLACK);
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    }

    private void styleButton(JButton button) {
        button.setBackground(new Color(100, 100, 100));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        //add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(135, 135, 135));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(100, 100, 100));
            }
        });
    }
}