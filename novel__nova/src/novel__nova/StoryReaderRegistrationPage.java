package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StoryReaderRegistrationPage extends JFrame implements ActionListener {

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/novel_nova";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "Jerry786@";

    // Components of the form
    private JLabel titleLabel, nameLabel, emailLabel, ageLabel, passwordLabel, reEnterPasswordLabel, roleLabel;
    private JTextField nameTextField, emailTextField, ageTextField;
    private JPasswordField passwordField, reEnterPasswordField;
    private JRadioButton authorRadioButton, userRadioButton;
    private ButtonGroup roleGroup;
    private JButton submitButton, resetButton, backButton;  // Added backButton
    private JLabel messageLabel;
    private BackgroundPanel backgroundPanel;

    public StoryReaderRegistrationPage() {
        // Frame settings
        setTitle("NOVEL NOVA - Registration");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximize the frame
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        // Background Panel
        backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(null);
        setContentPane(backgroundPanel);

        // Title Label
        titleLabel = new JLabel("NOVEL NOVA");
        titleLabel.setFont(new Font("Rockwell", Font.BOLD, 40));
        titleLabel.setForeground(new Color(128, 0, 128)); // Dark purple
        backgroundPanel.add(titleLabel);

        // Input fields with labels
        nameLabel = createLabel("Name:", 20);
        nameTextField = createTextField();

        emailLabel = createLabel("Email ID:", 20);
        emailTextField = createTextField();

        ageLabel = createLabel("Age:", 20);
        ageTextField = createTextField();

        passwordLabel = createLabel("Password:", 20);
        passwordField = createPasswordField();

        reEnterPasswordLabel = createLabel("Re-enter Password:", 20);
        reEnterPasswordField = createPasswordField();

        // Role Radio Buttons
        roleLabel = createLabel("Role:", 20);
        authorRadioButton = createRadioButton("Author");
        userRadioButton = createRadioButton("Reader");
        roleGroup = new ButtonGroup();
        roleGroup.add(authorRadioButton);
        roleGroup.add(userRadioButton);

        // Buttons
        submitButton = createButton("Submit", this);
        resetButton = createButton("Reset", this);
        backButton = createButton("Back", this);  // Added Back button

        // Message Label
        messageLabel = new JLabel("");
        messageLabel.setFont(new Font("Poppins", Font.PLAIN, 15));
        messageLabel.setForeground(Color.RED);
        backgroundPanel.add(messageLabel);

        // Add a listener for resizing
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                adjustComponentPositions();
            }
        });

        setVisible(true);
    }

    // Adjust the positions of components dynamically
    private void adjustComponentPositions() {
        int width = getWidth();
        int height = getHeight();
        int fieldWidth = 300;
        int fieldHeight = 30;
        int buttonWidth = 100;
        int buttonHeight = 40;
        int xCenter = width / 2;

        titleLabel.setBounds(xCenter - 150, 50, 300, 50);

        int y = 150;
        int spacing = 50;
        nameLabel.setBounds(xCenter - 200, y, 200, fieldHeight);
        nameTextField.setBounds(xCenter, y, fieldWidth, fieldHeight);

        y += spacing;
        emailLabel.setBounds(xCenter - 200, y, 200, fieldHeight);
        emailTextField.setBounds(xCenter, y, fieldWidth, fieldHeight);

        y += spacing;
        ageLabel.setBounds(xCenter - 200, y, 200, fieldHeight);
        ageTextField.setBounds(xCenter, y, fieldWidth, fieldHeight);

        y += spacing;
        passwordLabel.setBounds(xCenter - 200, y, 200, fieldHeight);
        passwordField.setBounds(xCenter, y, fieldWidth, fieldHeight);

        y += spacing;
        reEnterPasswordLabel.setBounds(xCenter - 200, y, 200, fieldHeight);
        reEnterPasswordField.setBounds(xCenter, y, fieldWidth, fieldHeight);

        y += spacing;
        roleLabel.setBounds(xCenter - 200, y, 200, fieldHeight);
        authorRadioButton.setBounds(xCenter, y, 100, fieldHeight);
        userRadioButton.setBounds(xCenter + 120, y, 100, fieldHeight);

        y += spacing + 20;

        // Align the buttons horizontally
        submitButton.setBounds(xCenter - 160, y, buttonWidth, buttonHeight);
        resetButton.setBounds(xCenter, y, buttonWidth, buttonHeight);
        backButton.setBounds(xCenter + 160, y, buttonWidth, buttonHeight);  // Align the Back button to the right

        y += 60;
        messageLabel.setBounds(xCenter - 200, y, 400, 30);
    }

    // Create a JLabel with common properties
    private JLabel createLabel(String text, int fontSize) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Comic Sans MS", Font.PLAIN, fontSize));
        label.setForeground(new Color(128, 0, 128));
        backgroundPanel.add(label);
        return label;
    }

    // Create a JTextField with common properties
    private JTextField createTextField() {
        JTextField textField = new JTextField();
        textField.setFont(new Font("Comic Sans MS", Font.PLAIN, 15));
        textField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        backgroundPanel.add(textField);
        return textField;
    }

    // Create a JPasswordField with common properties
    private JPasswordField createPasswordField() {
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("Comic Sans MS", Font.PLAIN, 15));
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        backgroundPanel.add(passwordField);
        return passwordField;
    }

    // Create a JRadioButton with common properties
    private JRadioButton createRadioButton(String text) {
        JRadioButton radioButton = new JRadioButton(text);
        radioButton.setFont(new Font("Poppins", Font.PLAIN, 15));
        radioButton.setForeground(new Color(128, 0, 128));
        radioButton.setBackground(Color.WHITE);
        backgroundPanel.add(radioButton);
        return radioButton;
    }

    // Create a JButton with common properties
    private JButton createButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(new Font("Poppins", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(128, 0, 128));
        button.addActionListener(listener);
        backgroundPanel.add(button);
        return button;
    }

    // --- New, more robust validation method ---
    private boolean validateInputFormats(String name, String email, String ageStr, String password, String reEnteredPassword, String role) {
        // 1. Check for empty fields
        if (name.isEmpty() || email.isEmpty() || ageStr.isEmpty() || password.isEmpty() || reEnteredPassword.isEmpty()) {
            messageLabel.setText("All fields must be filled.");
            return false;
        }

        // 2. Check if a role is selected
        if (role == null) {
            messageLabel.setText("Please select a role (Author or Reader).");
            return false;
        }

        // 3. Validate Name (only letters and spaces)
        if (!name.matches("^[a-zA-Z ]+$")) {
            messageLabel.setText("Name must contain only letters and spaces.");
            return false;
        }

        // 4. Validate Age (must be a number and in reasonable range)
        try {
            int age = Integer.parseInt(ageStr);
            if (age <= 0 || age > 120) {
                messageLabel.setText("Age must be a valid number (e.g., between 1 and 120).");
                return false;
            }
        } catch (NumberFormatException e) {
            messageLabel.setText("Age must be a valid number (e.g., 25).");
            return false;
        }

        // 5. Validate Email (using existing method)
        if (!isValidEmail(email)) {
            messageLabel.setText("Invalid email format (e.g., name@example.com).");
            return false;
        }

        // 6. Validate Password Strength (e.g., minimum 8 characters)
        if (password.length() < 8) {
            messageLabel.setText("Password must be at least 8 characters long.");
            return false;
        }

        // 7. Validate Password Match
        if (!password.equals(reEnteredPassword)) {
            messageLabel.setText("Passwords do not match.");
            return false;
        }

        // All checks passed
        messageLabel.setText(""); // Clear any old errors
        return true;
    }


    // Action listeners for submit, reset, and back buttons
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submitButton) {
            // Get all values, trimming whitespace
            String name = nameTextField.getText().trim();
            String email = emailTextField.getText().trim();
            String ageStr = ageTextField.getText().trim();
            String password = String.valueOf(passwordField.getPassword());
            String reEnteredPassword = String.valueOf(reEnterPasswordField.getPassword());
            String role = null;

            if (authorRadioButton.isSelected()) {
                role = "Author";
            } else if (userRadioButton.isSelected()) {
                role = "User";
            }

            // --- Run all format validations first ---
            if (validateInputFormats(name, email, ageStr, password, reEnteredPassword, role)) {
                
                // --- All formats are good, NOW check the database ---
                try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
                    
                    // Check if email already exists
                    String checkQuery = "SELECT COUNT(*) FROM User WHERE email = ?";
                    PreparedStatement checkStatement = connection.prepareStatement(checkQuery);
                    checkStatement.setString(1, email);
                    ResultSet resultSet = checkStatement.executeQuery();
                    resultSet.next();
                    int emailCount = resultSet.getInt(1);

                    if (emailCount > 0) {
                        messageLabel.setText("Email is already registered.");
                    } else {
                        // --- All checks passed, proceed with insertion ---
                        String query = "INSERT INTO User (name, email, age, password, role) VALUES (?, ?, ?, ?, ?)";
                        PreparedStatement preparedStatement = connection.prepareStatement(query);
                        preparedStatement.setString(1, name);
                        preparedStatement.setString(2, email);
                        preparedStatement.setInt(3, Integer.parseInt(ageStr)); // Safe to parse now
                        preparedStatement.setString(4, password);
                        preparedStatement.setString(5, role);

                        int result = preparedStatement.executeUpdate();

                        if (result > 0) {
                            // Show success popup
                            JOptionPane.showMessageDialog(this, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            
                            // Close the registration page and open login page
                            dispose();
                            new StoryLoginPage(); // Open login page
                        } else {
                            messageLabel.setText("Registration failed. Please try again.");
                        }
                        preparedStatement.close();
                    }
                    checkStatement.close();
                } catch (SQLException ex) {
                    messageLabel.setText("Database Error: " + ex.getMessage());
                }
            }
            // --- If validation failed, the messageLabel was already set ---

        } else if (e.getSource() == resetButton) {
            nameTextField.setText("");
            emailTextField.setText("");
            ageTextField.setText("");
            passwordField.setText("");
            reEnterPasswordField.setText("");
            roleGroup.clearSelection();
            messageLabel.setText("");
        } else if (e.getSource() == backButton) {
            // Close the registration window and open the sign-in/sign-up page
            dispose();
            new NovelNovaSignInSignUp(); 
        }
    }

    private boolean isValidEmail(String email) {
        // Improved regular expression to validate email format
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }


    // Background Panel
    class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            try {
                backgroundImage = new ImageIcon(getClass().getResource("/resources/story bg.jpg")).getImage();
            } catch (Exception e) {
                System.out.println("Background image not found");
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
        // Create an instance of the registration page and make it visible
        SwingUtilities.invokeLater(() -> new StoryReaderRegistrationPage());
    }
}