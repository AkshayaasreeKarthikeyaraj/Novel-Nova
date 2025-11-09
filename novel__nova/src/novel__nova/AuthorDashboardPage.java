package novel__nova;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.*;

public class AuthorDashboardPage extends JFrame {
    private JLabel titleLabel, authorDetailsLabel, authorNameLabel, authorEmailLabel, novelCountLabel, logoLabel;
    private JTextField authorNameField, authorEmailField;
    private JLabel novelCountField;  // Changed from JTextField to JLabel for novel count
    private JButton editButton, saveButton, logoutButton; // Added logoutButton
    private JMenuBar menuBar;
    private JMenu novelMenu;
    private JMenuItem addNovelItem, deleteNovelItem, updateNovelItem, displayNovelItem;

    private String email;
    private Connection connection;

    // Database credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/novel_nova";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Jerry786@";

    public AuthorDashboardPage(String email) {
        this.email = email;

        setTitle("Author Dashboard - NOVEL NOVA");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        // Initialize database connection
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
        getContentPane().setBackground(new Color(211, 228, 238));

        // Set layout for the frame
        setLayout(new BorderLayout(10, 10));

        // Title label
        titleLabel = new JLabel("Author Dashboard");
        titleLabel.setFont(new Font("Rockwell", Font.BOLD, 40));
        titleLabel.setForeground(new Color(128, 0, 128));  // Title label color
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        // Main content panel (author details on the left)
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(211, 228, 238));
        add(mainPanel, BorderLayout.CENTER);

        // Author details panel
        JPanel authorDetailsPanel = new JPanel(new GridBagLayout());
        authorDetailsPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20)); // Increase top border padding
        authorDetailsPanel.setBackground(new Color(211, 228, 238)); // Updated background color
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        authorDetailsLabel = new JLabel("Author Details:");
        authorDetailsLabel.setFont(new Font("Poppins", Font.BOLD, 25));  // Updated font
        authorDetailsLabel.setForeground(new Color(128, 0, 128));       // Updated color (blue)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // Span 2 columns
        authorDetailsPanel.add(authorDetailsLabel, gbc);

        // Name label and text field
        authorNameLabel = new JLabel("Name:");
        authorNameLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        authorNameLabel.setForeground(new Color(128, 0, 128)); // Set label color to black
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1; // Reset to 1 column
        authorDetailsPanel.add(authorNameLabel, gbc);

        authorNameField = new JTextField(20);
        authorNameField.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        authorNameField.setEditable(false);
        authorNameField.setBackground(new Color(240, 240, 240));  // Set background color
        authorNameField.setForeground(new Color(0, 0, 0));  // Set text color to black
        authorNameField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));  // Set border color
        gbc.gridx = 1;
        gbc.gridy = 1;
        authorDetailsPanel.add(authorNameField, gbc);

        // Email label and text field
        authorEmailLabel = new JLabel("Email:");
        authorEmailLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        authorEmailLabel.setForeground(new Color(128, 0, 128)); // Set label color to black
        gbc.gridx = 0;
        gbc.gridy = 2;
        authorDetailsPanel.add(authorEmailLabel, gbc);

        authorEmailField = new JTextField(20);
        authorEmailField.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        authorEmailField.setEditable(false);
        authorEmailField.setBackground(new Color(240, 240, 240));  // Set background color
        authorEmailField.setForeground(new Color(0, 0, 0));  // Set text color to black
        authorEmailField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));  // Set border color
        gbc.gridx = 1;
        gbc.gridy = 2;
        authorDetailsPanel.add(authorEmailField, gbc);

        // Novel Count label and field
        novelCountLabel = new JLabel("Novels:");
        novelCountLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        novelCountLabel.setForeground(new Color(128, 0, 128)); // Set label color to black
        gbc.gridx = 0;
        gbc.gridy = 3;
        authorDetailsPanel.add(novelCountLabel, gbc);

        // Novel count displayed as label
        novelCountField = new JLabel("0");
        novelCountField.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        novelCountField.setForeground(new Color(0, 0, 0));  // Set text color to black
        //novelCountField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));  // Set border color
        gbc.gridx = 1;
        gbc.gridy = 3;
        authorDetailsPanel.add(novelCountField, gbc);

        // --- Button Creation (Moved) ---
        // Create buttons first, so we can add them to the button panel
        editButton = new JButton("Edit");
        editButton.setFont(new Font("Rockwell", Font.BOLD, 20));
        editButton.setPreferredSize(new Dimension(150, 50));
        editButton.setBackground(new Color(128, 0, 128));
        editButton.setForeground(Color.WHITE);
        editButton.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        editButton.addActionListener(e -> enableEditing());

        saveButton = new JButton("Save");
        saveButton.setFont(new Font("Rockwell", Font.BOLD, 20));
        saveButton.setPreferredSize(new Dimension(150, 50));
        saveButton.setBackground(new Color(128, 0, 128));
        saveButton.setForeground(Color.WHITE);
        saveButton.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        saveButton.setEnabled(false);
        saveButton.addActionListener(e -> saveDetails());

        logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Rockwell", Font.BOLD, 20));
        logoutButton.setPreferredSize(new Dimension(150, 50));
        logoutButton.setBackground(new Color(128, 0, 128));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        logoutButton.addActionListener(e -> logout());
        
        // --- New Button Panel ---
        // Create a new panel to hold the buttons with even spacing
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(211, 228, 238)); // Match panel background
        // FlowLayout (with a 10px gap) will automatically space the buttons evenly
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10)); 
        buttonPanel.add(editButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(logoutButton);

        // Add the single button panel to the GridBagLayout
        gbc.gridx = 0;
        gbc.gridy = 4;       // Put it on the next row (row 4)
        gbc.gridwidth = 2;   // Span both columns
        gbc.anchor = GridBagConstraints.CENTER; // Center the panel
        authorDetailsPanel.add(buttonPanel, gbc);
        
        // --- Removed old, individual button additions ---
        // -----------------------------------------------

        // Add author details panel to the center of the main panel
        mainPanel.add(authorDetailsPanel, BorderLayout.CENTER);

        // Logo panel (right side, on the east)
        logoLabel = new JLabel();
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        logoLabel.setIcon(new ImageIcon(getClass().getResource("/resources/b1.png"))); // Replace with actual logo path
        mainPanel.add(logoLabel, BorderLayout.EAST);

        // Menu bar
        menuBar = new JMenuBar();
        novelMenu = new JMenu("Menu");
        novelMenu.setFont(new Font("Poppins", Font.BOLD, 20));  // Updated font
        novelMenu.setForeground(new Color(128, 0, 128)); // Set menu color to dark blue

        addNovelItem = new JMenuItem("Add Novel");
        deleteNovelItem = new JMenuItem("Delete Novel");
        updateNovelItem = new JMenuItem("Edit Novel");
        displayNovelItem = new JMenuItem("Display Novels");

        addNovelItem.setFont(new Font("Poppins", Font.PLAIN, 18));  // Updated font
        deleteNovelItem.setFont(new Font("Poppins", Font.PLAIN, 18));  // Updated font
        updateNovelItem.setFont(new Font("Poppins", Font.PLAIN, 18));  // Updated font
        displayNovelItem.setFont(new Font("Poppins", Font.PLAIN, 18));  // Updated font

        // Menu item colors
        addNovelItem.setForeground(new Color(128, 0, 128));   // Green color for "Add Novel"
        deleteNovelItem.setForeground(new Color(128, 0, 128)); // Red color for "Delete Novel"
        updateNovelItem.setForeground(new Color(128, 0, 128)); // Orange color for "Update Novel"
        displayNovelItem.setForeground(new Color(128, 0, 128));  // Blue color for "Display Novels"

        // Add menu items to the menu
        novelMenu.add(addNovelItem);
        novelMenu.add(deleteNovelItem);
        novelMenu.add(updateNovelItem);
        novelMenu.add(displayNovelItem);

        // Add menu to the menu bar
        menuBar.add(novelMenu);
        setJMenuBar(menuBar);

        // --- Corrected Action Listeners ---
        addNovelItem.addActionListener(e -> new AddNovelPage(email));
        deleteNovelItem.addActionListener(e -> new DeleteNovelPage(email));
        updateNovelItem.addActionListener(e -> new EditNovelPage(email));
        displayNovelItem.addActionListener(e -> new DisplayNovelsPage(email));
        // ----------------------------------

        // Fetch user details from the database and display them
        fetchUserDetails();

        setVisible(true);
    }

    private void fetchUserDetails() {
        String query = "SELECT * FROM User WHERE email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                authorNameField.setText(rs.getString("name"));
                authorEmailField.setText(rs.getString("email"));
                int novelCount = getNovelCount(rs.getString("email"));
                novelCountField.setText(String.valueOf(novelCount));  // Display the count of novels
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private int getNovelCount(String email) {
        String query = "SELECT COUNT(*) FROM Novel WHERE author_email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);  // Return the count of novels
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;  // Return 0 if no novels are found
    }

    private void enableEditing() {
        authorNameField.setEditable(true);
        saveButton.setEnabled(true);
    }

    private void saveDetails() {
        String newName = authorNameField.getText();
        String query = "UPDATE User SET name = ? WHERE email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, newName);
            stmt.setString(2, email);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Details updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                authorNameField.setEditable(false);
                saveButton.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this, "Error updating details!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating details!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Logout Method ---
    private void logout() {
        // Open the sign-in page
        new NovelNovaSignInSignUp();
        // Close this (AuthorDashboardPage) window
        this.dispose();
    }
    // -------------------------

    public static void main(String[] args) {
        new AuthorDashboardPage("test@example.com");  // Pass the email for testing
    }
}