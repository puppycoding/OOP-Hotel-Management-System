import javax.swing.*;
import java.awt.*;
import java.io.*;

public class Login extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel messageLabel;

    public Login() {
        setTitle("Hotel Booking System - Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Hotel Booking System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(new JLabel("Username:"), gbc);

        usernameField = new JTextField(15);
        gbc.gridx = 1;
        add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Password:"), gbc);

        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        add(passwordField, gbc);

        loginButton = new JButton("Login");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(loginButton, gbc);

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);
        gbc.gridy = 4;
        add(messageLabel, gbc);

        loginButton.addActionListener(e -> checkLogin());
        passwordField.addActionListener(e -> checkLogin());

        setVisible(true);
    }

    private void checkLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter Username and Password");
            return;
        }

        boolean success = false;
        String role = "";

        try (BufferedReader br = new BufferedReader(new FileReader("Employee.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(",");
                if (fields.length < 4) continue;
                String fileUsername = fields[1];
                String filePassword = fields[2];
                role = fields[3];

                if (username.equals(fileUsername) && password.equals(filePassword)) {
                    success = true;
                    break;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Cannot read Employee.txt file",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return;
        }

        if (success) {
            messageLabel.setForeground(new Color(0, 128, 0));
            JOptionPane.showMessageDialog(this, "Welcome, " + username + " (" + role + ")!");
            dispose();

            HotelManager manager = new HotelManager(); // สร้าง manager สำหรับจัดการโรงแรม

            if (role.equalsIgnoreCase("owner")) {
                new OwnerGUI(manager);
            } else {
                new EmployeeGUI(manager, username);

            }
        } else {
            messageLabel.setText("Invalid Username or Password");
            messageLabel.setForeground(Color.RED);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(Login::new);
    }
}
