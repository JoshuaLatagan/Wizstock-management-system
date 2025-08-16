import javax.swing.SwingUtilities;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.util.HashMap;
import javax.swing.JOptionPane;

public class Main {
    public static void main(String[] args) {
        // See if a 'users.txt' file exists and has content.
        if (!usersFileExistsAndHasData()) {
            createDefaultAdminUser();
        }

        // Start the login window.
        SwingUtilities.invokeLater(() -> {
            HashMap<String, String> loginInfo = new HashMap<>(); // Store user login information.
            LoginPage loginPage = new LoginPage(loginInfo);
            loginPage.dialog.setVisible(true);
        });
    }

    // Check if the 'users.txt' file is present and contains data.
    private static boolean usersFileExistsAndHasData() {
        File usersFile = new File("users.txt");
        return usersFile.exists() && usersFile.length() > 0;
    }

    // Create a default admin user in 'users.txt'.
    private static void createDefaultAdminUser() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("users.txt"))) {
            writer.write("U0000000000001,Admin User,Unknown,N/A,admin,admin,ADMINISTRATOR");
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Problem making the default user.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}