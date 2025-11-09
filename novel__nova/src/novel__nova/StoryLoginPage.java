package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StoryLoginPage extends JFrame implements ActionListener {

    private JLabel titleLabel, userLabel, passwordLabel, logoLabel, loginLabel;
    private JTextField userTextField;
    private JPasswordField passwordField;
    private JButton loginButton, resetButton, backButton, forgetPasswordButton; // Added forgetPasswordButton
    private JLabel messageLabel;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/novel_nova";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "Jerry786@";

    public StoryLoginPage() {
        setTitle("NOVEL NOVA - Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        BackgroundPanel backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(null);
        setContentPane(backgroundPanel);

        ImageIcon logoIcon = new ImageIcon("logoo.png");
        logoLabel = new JLabel(logoIcon);
        backgroundPanel.add(logoLabel);

        titleLabel = new JLabel("NOVEL NOVA");
        titleLabel.setFont(new Font("Rockwell", Font.BOLD, 50));
        titleLabel.setForeground(new Color(128, 0, 128));
        backgroundPanel.add(titleLabel);

        loginLabel = new JLabel("Login");
        loginLabel.setFont(new Font("Poppins", Font.BOLD, 30));
        loginLabel.setForeground(new Color(128, 0, 128));
        backgroundPanel.add(loginLabel);

        userLabel = new JLabel("Email ID :");
        userLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 30));
        userLabel.setForeground(new Color(128, 0, 128));
        backgroundPanel.add(userLabel);

        userTextField = new JTextField();
        userTextField.setFont(new Font("Comic Sans MS", Font.PLAIN, 15));
        userTextField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        backgroundPanel.add(userTextField);

        passwordLabel = new JLabel("Password :");
        passwordLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 30));
        passwordLabel.setForeground(new Color(128, 0, 128));
        backgroundPanel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Comic Sans MS", Font.PLAIN, 15));
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        backgroundPanel.add(passwordField);

        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Rockwell", Font.BOLD, 17));
        loginButton.setBackground(new Color(128, 0, 128));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        loginButton.addActionListener(this);
        backgroundPanel.add(loginButton);

        resetButton = new JButton("Reset");
        resetButton.setFont(new Font("Rockwell", Font.BOLD, 17));
        resetButton.setBackground(new Color(128, 0, 128));
        resetButton.setForeground(Color.WHITE);
        resetButton.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        resetButton.addActionListener(this);
        backgroundPanel.add(resetButton);

        backButton = new JButton("Back");
        backButton.setFont(new Font("Rockwell", Font.BOLD, 17));
        backButton.setBackground(new Color(128, 0, 128));
        backButton.setForeground(Color.WHITE);
        backButton.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        backButton.addActionListener(this);
        backgroundPanel.add(backButton);
        
        // --- "Forget Password?" Button ---
        forgetPasswordButton = new JButton("Forget Password?");
        forgetPasswordButton.setFont(new Font("Rockwell", Font.BOLD, 17));
        forgetPasswordButton.setBackground(new Color(128, 0, 128));
        forgetPasswordButton.setForeground(Color.WHITE);
        forgetPasswordButton.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        forgetPasswordButton.addActionListener(this);
        backgroundPanel.add(forgetPasswordButton);
        // -------------------------------------

        messageLabel = new JLabel("");
        messageLabel.setFont(new Font("Poppins", Font.PLAIN, 15));
        backgroundPanel.add(messageLabel);

        addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent evt) {
                alignComponents();
            }
        });

        alignComponents();
        setVisible(true);
    }

    private void alignComponents() {
        int width = getContentPane().getWidth();
        int height = getContentPane().getHeight();

        logoLabel.setBounds(width / 2 - 50, height / 10 - 50, 100, 100);
        titleLabel.setBounds(width / 2 - 200, height / 10 + 70, 400, 50);
        loginLabel.setBounds(width / 2 - 75, height / 10 + 150, 150, 30);

        userLabel.setBounds(width / 2 - 200, height / 10 + 220, 190, 30);
        userTextField.setBounds(width / 2, height / 10 + 220, 190, 30);

        passwordLabel.setBounds(width / 2 - 200, height / 10 + 280, 190, 30);
        passwordField.setBounds(width / 2, height / 10 + 280, 190, 30);

        loginButton.setBounds(width / 2 - 120, height / 10 + 360, 100, 30);
        resetButton.setBounds(width / 2 + 20, height / 10 + 360, 100, 30);
        
        // --- Updated component alignment ---
        forgetPasswordButton.setBounds(width / 2 - 160, height / 10 + 420, 180, 30); // Positioned new button
        backButton.setBounds(width / 2 + 40, height / 10 + 420, 120, 30);             // Moved back button
        
        messageLabel.setBounds(width / 2 - 150, height / 10 + 480, 300, 25); // Pushed message label down
        // -----------------------------------
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            String email = userTextField.getText().trim();
            String password = String.valueOf(passwordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please enter email and password.");
                messageLabel.setForeground(Color.RED);
            } else {
                if (validateLogin(email, password)) {
                    String role = getUserRole(email);
                    if ("Author".equalsIgnoreCase(role)) {
                        new AuthorDashboardPage(email); // Pass email to load author details
                        //JOptionPane.showMessageDialog(this, "Welcome Author!");
                    } else if ("User".equalsIgnoreCase(role)) {
                        new ReaderDashboardPage(email); // Pass email to load reader details
                        //JOptionPane.showMessageDialog(this, "Welcome Reader!");
                    } else {
                        messageLabel.setText("Invalid role! Contact support.");
                        messageLabel.setForeground(Color.RED);
                    }
                    this.dispose();
                } else {
                    messageLabel.setText("Invalid email or password.");
                    messageLabel.setForeground(Color.RED);
                }
            }
        }

        if (e.getSource() == resetButton) {
            userTextField.setText("");
            passwordField.setText("");
            messageLabel.setText("");
        }

        if (e.getSource() == backButton) {
            new NovelNovaSignInSignUp();
            this.dispose();
        }
        
        // --- "Forget Password" logic ---
        if (e.getSource() == forgetPasswordButton) {
            String email = userTextField.getText().trim();
            if (email.isEmpty()) {
                messageLabel.setText("Please enter your email to reset password.");
                messageLabel.setForeground(Color.RED);
                return;
            }

            if (userExists(email)) {
                String newPassword = JOptionPane.showInputDialog(this, "Enter a new password:", "Password Reset", JOptionPane.PLAIN_MESSAGE);
                
                if (newPassword != null && !newPassword.trim().isEmpty()) {
                    String confirmPassword = JOptionPane.showInputDialog(this, "Confirm the new password:", "Confirm Password", JOptionPane.PLAIN_MESSAGE);

                    if (newPassword.equals(confirmPassword)) {
                        // Passwords match, proceed to update
                        if (updatePassword(email, newPassword)) {
                            messageLabel.setText("Password updated successfully!");
                            messageLabel.setForeground(new Color(0, 128, 0)); // Dark Green
                            passwordField.setText(""); // Clear password field
                        } else {
                            messageLabel.setText("Password update failed. Please try again.");
                            messageLabel.setForeground(Color.RED);
                        }
                    } else if (confirmPassword != null) { // User entered mismatching passwords
                        messageLabel.setText("Passwords do not match.");
                        messageLabel.setForeground(Color.RED);
                    } else {
                        // User cancelled the confirmation dialog
                        messageLabel.setText("Password reset cancelled.");
                        messageLabel.setForeground(Color.BLACK);
                    }
                } else if (newPassword != null) { // User entered an empty password
                     messageLabel.setText("Password cannot be empty.");
                     messageLabel.setForeground(Color.RED);
                } else {
                    // User cancelled the new password dialog
                    messageLabel.setText("Password reset cancelled.");
                    messageLabel.setForeground(Color.BLACK);
                }
            } else {
                messageLabel.setText("Email not found in our records.");
                messageLabel.setForeground(Color.RED);
            }
        }
        // -----------------------------------
    }

    private boolean validateLogin(String email, String password) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            String query = "SELECT password FROM User WHERE email = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, email);

            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                String storedPassword = resultSet.getString("password");
                return password.equals(storedPassword);
            } else {
                return false;
            }
        } catch (SQLException ex) {
            messageLabel.setText("Database connection error: " + ex.getMessage());
            messageLabel.setForeground(Color.RED);
            return false;
        }
    }

    private String getUserRole(String email) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            String query = "SELECT role FROM User WHERE email = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, email);

            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getString("role");
            }
        } catch (SQLException ex) {
            messageLabel.setText("Error retrieving user role: " + ex.getMessage());
            messageLabel.setForeground(Color.RED);
        }
        return "";
    }
    
    // --- Helper method to check if user exists ---
    private boolean userExists(String email) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            String query = "SELECT 1 FROM User WHERE email = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, email);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next(); // True if a record is found
        } catch (SQLException ex) {
            messageLabel.setText("Database error: " + ex.getMessage());
            messageLabel.setForeground(Color.RED);
            return false;
        }
    }
    
    // --- Helper method to update the password ---
    private boolean updatePassword(String email, String newPassword) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            String query = "UPDATE User SET password = ? WHERE email = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, newPassword);
            statement.setString(2, email);
            
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0; // True if the update was successful
        } catch (SQLException ex) {
            messageLabel.setText("Database update error: " + ex.getMessage());
            messageLabel.setForeground(Color.RED);
            return false;
        }
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            try {
                backgroundImage = new ImageIcon(getClass().getResource("/resources/story bg.jpg")).getImage();
            } catch (Exception e) {
                System.out.println("Background image not found: " + e.getMessage());
            }
        }
 
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    public static void main(String[] args) {
        new StoryLoginPage();
    }
}