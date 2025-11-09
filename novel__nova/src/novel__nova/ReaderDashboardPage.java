package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ReaderDashboardPage extends JFrame {
    private JLabel titleLabel, readerDetailsLabel, readerNameLabel, readerEmailLabel, readerAgeLabel, readerGenreLabel, logoLabel;
    private JTextField readerNameField, readerEmailField, readerAgeField;
    
    // --- Changed JTextField to JComboBox ---
    private JComboBox<String> readerGenreField; 
    
    private JButton editButton, saveButton, logoutButton; // Added logoutButton
    private JMenuBar menuBar;
    private JMenu searchMenu,mainMenu;
    private JMenuItem searchByTitleItem, searchByAuthorItem, searchByGenreItem, dashboard, novels;

    private String email;
    private Connection connection;

    // Database credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/novel_nova";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Jerry786@";

    // --- EXPANDED Genre Options ---
    private String[] genreOptions = {
        "Fantasy", 
        "Science Fiction", 
        "Romance", 
        "Mystery", 
        "Thriller", 
        "Horror", 
        "Historical Fiction",
        "Contemporary Fiction",
        "Literary Fiction",
        "Adventure",
        "Young Adult",
        "Children's",
        "Dystopian",
        "Paranormal",
        "Humor",
        "Biography",
        "Autobiography",
        "Memoir",
        "Non-Fiction",
        "Self-Help",
        "Poetry",
        "Other"
    };

    public ReaderDashboardPage(String email) {
        this.email = email;

        setTitle("Reader Dashboard - NOVEL NOVA");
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
        titleLabel = new JLabel("Reader Dashboard");
        titleLabel.setFont(new Font("Rockwell", Font.BOLD, 40));
        titleLabel.setForeground(new Color(128, 0, 128));  // Title label color
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        // Main content panel (Reader details on the left)
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(211, 228, 238));
        add(mainPanel, BorderLayout.CENTER);

        // Reader details panel
        JPanel readerDetailsPanel = new JPanel(new GridBagLayout());
        readerDetailsPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20)); // Increase top border padding
        readerDetailsPanel.setBackground(new Color(211, 228, 238)); // Updated background color
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        readerDetailsLabel = new JLabel("Reader Details:");
        readerDetailsLabel.setFont(new Font("Poppins", Font.BOLD, 25));  // Updated font
        readerDetailsLabel.setForeground(new Color(128, 0, 128));       // Updated color (purple)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        readerDetailsPanel.add(readerDetailsLabel, gbc);

        // Name label and text field
        readerNameLabel = new JLabel("Name:");
        readerNameLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        readerNameLabel.setForeground(new Color(128, 0, 128)); // Set label color
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        readerDetailsPanel.add(readerNameLabel, gbc);

        readerNameField = new JTextField(20);
        readerNameField.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        readerNameField.setEditable(false);
        readerNameField.setBackground(new Color(240, 240, 240));  // Set background color
        readerNameField.setForeground(new Color(0, 0, 0));  // Set text color to black
        readerNameField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));  // Set border color
        gbc.gridx = 1;
        gbc.gridy = 1;
        readerDetailsPanel.add(readerNameField, gbc);

        // Email label and text field
        readerEmailLabel = new JLabel("Email:");
        readerEmailLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        readerEmailLabel.setForeground(new Color(128, 0, 128)); // Set label color
        gbc.gridx = 0;
        gbc.gridy = 2;
        readerDetailsPanel.add(readerEmailLabel, gbc);

        readerEmailField = new JTextField(20);
        readerEmailField.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        readerEmailField.setEditable(false);
        readerEmailField.setBackground(new Color(240, 240, 240));  // Set background color
        readerEmailField.setForeground(new Color(0, 0, 0));  // Set text color to black
        readerEmailField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));  // Set border color
        gbc.gridx = 1;
        gbc.gridy = 2;
        readerDetailsPanel.add(readerEmailField, gbc);

        // Age label and text field
        readerAgeLabel = new JLabel("Age:");
        readerAgeLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        readerAgeLabel.setForeground(new Color(128, 0, 128)); // Set label color
        gbc.gridx = 0;
        gbc.gridy = 3;
        readerDetailsPanel.add(readerAgeLabel, gbc);

        readerAgeField = new JTextField(20);
        readerAgeField.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        readerAgeField.setEditable(false);
        readerAgeField.setBackground(new Color(240, 240, 240));  // Set background color
        readerAgeField.setForeground(new Color(0, 0, 0));  // Set text color to black
        readerAgeField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));  // Set border color
        gbc.gridx = 1;
        gbc.gridy = 3;
        readerDetailsPanel.add(readerAgeField, gbc);

        // Genre label and dropdown
        readerGenreLabel = new JLabel("Preferred Genre:");
        readerGenreLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 20));
        readerGenreLabel.setForeground(new Color(128, 0, 128)); // Set label color
        gbc.gridx = 0;
        gbc.gridy = 4;
        readerDetailsPanel.add(readerGenreLabel, gbc);

        // --- Initialized JComboBox ---
        readerGenreField = new JComboBox<>(genreOptions); // Uses the expanded list
        readerGenreField.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        readerGenreField.setEnabled(false); // Disabled by default
        readerGenreField.setBackground(new Color(240, 240, 240));
        readerGenreField.setForeground(new Color(0, 0, 0));
        readerGenreField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Make it fill the cell
        readerDetailsPanel.add(readerGenreField, gbc);
        gbc.fill = GridBagConstraints.NONE; // Reset fill

        // --- Button Creation ---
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
        saveButton.setEnabled(false); // Initially disabled
        saveButton.addActionListener(e -> saveChanges());
        
        // --- New Logout Button ---
        logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Rockwell", Font.BOLD, 20));
        logoutButton.setPreferredSize(new Dimension(150, 50));
        logoutButton.setBackground(new Color(128, 0, 128));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        logoutButton.addActionListener(e -> logout()); // Add action listener
        
        // --- New Button Panel (for even spacing) ---
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(211, 228, 238)); // Match panel background
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10)); 
        buttonPanel.add(editButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(logoutButton); // Add the new button

        // Add the single button panel to the GridBagLayout
        gbc.gridx = 0;
        gbc.gridy = 5;       // Put it on the next row (row 5)
        gbc.gridwidth = 2;   // Span both columns
        gbc.anchor = GridBagConstraints.CENTER; // Center the panel
        readerDetailsPanel.add(buttonPanel, gbc);
        // -----------------------------------------------

        // Add reader details panel to the main panel
        mainPanel.add(readerDetailsPanel, BorderLayout.CENTER);

        // Logo
        logoLabel = new JLabel();
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        logoLabel.setIcon(new ImageIcon(getClass().getResource("/resources/b1.png"))); // Replace with actual logo path
        mainPanel.add(logoLabel, BorderLayout.EAST);

        // Menu bar
        menuBar = new JMenuBar();

        
        mainMenu = new JMenu("Home");
        mainMenu.setFont(new Font("Poppins", Font.BOLD, 20));  // Updated font
        mainMenu.setForeground(new Color(128, 0, 128));
        
        dashboard = new JMenuItem("Dash Board");
        novels = new JMenuItem("Novels");

        dashboard.setFont(new Font("Poppins", Font.PLAIN, 18));  // Updated font
        novels.setFont(new Font("Poppins", Font.PLAIN, 18));  // Updated font
        
        // Search menu
        searchMenu = new JMenu("Search");
        searchMenu.setFont(new Font("Poppins", Font.BOLD, 20));  // Updated font
        searchMenu.setForeground(new Color(128, 0, 128));
        
        searchByTitleItem = new JMenuItem("By Title");
        searchByAuthorItem = new JMenuItem("By Author");
        searchByGenreItem = new JMenuItem("By Genre");

        searchByTitleItem.setFont(new Font("Poppins", Font.PLAIN, 18));  // Updated font
        searchByAuthorItem.setFont(new Font("Poppins", Font.PLAIN, 18));  // Updated font
        searchByGenreItem.setFont(new Font("Poppins", Font.PLAIN, 18));  // Updated font
        

        // Menu item colors
        searchByTitleItem.setForeground(new Color(128, 0, 128));   // Green color for "Add Novel"
        searchByAuthorItem.setForeground(new Color(128, 0, 128)); // Red color for "Delete Novel"
        searchByGenreItem.setForeground(new Color(128, 0, 128)); // Orange color for "Update Novel"
      
        dashboard.setForeground(new Color(128, 0, 128));   // Green color for "Add Novel"
        novels.setForeground(new Color(128, 0, 128)); 
        
        mainMenu.add(dashboard);
        mainMenu.add(novels);
        menuBar.add(mainMenu);

        searchMenu.add(searchByTitleItem);
        searchMenu.add(searchByAuthorItem);
        searchMenu.add(searchByGenreItem);
        menuBar.add(searchMenu);

        setJMenuBar(menuBar);
        searchByTitleItem.addActionListener(e -> searchByTitle());
        searchByAuthorItem.addActionListener(e -> searchByAuthor());
        searchByGenreItem.addActionListener(e -> searchByGenre());
        
        novels.addActionListener(e -> showNovelsPage());

        // Fetch reader details from the database
        fetchReaderDetails();

        setVisible(true);
    }
    
    

    private void showNovelsPage() {
        NovelsPage novelsPage = new NovelsPage();
        novelsPage.setVisible(true);
        dispose(); // Close the current page
    }
    
    // --- THIS METHOD IS NOW FIXED ---
    private void searchByTitle() {
        // This now opens your new, elegant dialog
        new TitleSearchDialog(this);
    }

    private void searchByAuthor() {
    // This now opens your new dialog directly.
    // No more JOptionPane.showInputDialog!
    	new AuthorSearchDialog(this);
    }
 // This method is in ReaderDashboardPage.java

    private void searchByGenre() {
        // This now opens your new, elegant dialog
        new GenreSearchDialog(this);
    }
    
    

    private void fetchReaderDetails() {
        try {
            String query = "SELECT * FROM User WHERE email = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                readerNameField.setText(rs.getString("name"));
                readerEmailField.setText(rs.getString("email"));
                readerAgeField.setText(rs.getString("age"));
                
                // --- Use setSelectedItem for JComboBox ---
                String savedGenre = rs.getString("preferred_genre");
                if (savedGenre != null) {
                    readerGenreField.setSelectedItem(savedGenre);
                } else {
                    readerGenreField.setSelectedIndex(0); // Default to first item if null
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to fetch reader details", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void enableEditing() {
        readerNameField.setEditable(true);
        readerAgeField.setEditable(true);
        
        // --- Use setEnabled for JComboBox ---
        readerGenreField.setEnabled(true);
        
        saveButton.setEnabled(true);
        editButton.setEnabled(false);
    }

    private void saveChanges() {
        try {
            String query = "UPDATE User SET name = ?, age = ?, preferred_genre = ? WHERE email = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, readerNameField.getText());
            pst.setString(2, readerAgeField.getText());
            
            // --- Get selected item from JComboBox ---
            pst.setString(3, (String) readerGenreField.getSelectedItem());
            
            pst.setString(4, email);

            int rowsUpdated = pst.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Profile updated successfully");
                saveButton.setEnabled(false);  // Disable Save button after saving
                editButton.setEnabled(true);   // Re-enable Edit button
                
                // --- Disable JComboBox after saving ---
                readerGenreField.setEnabled(false);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to update profile", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- New Logout Method ---
    private void logout() {
        // Open the sign-in page
        new NovelNovaSignInSignUp();
        // Close this (ReaderDashboardPage) window
        this.dispose();
    }
    // -------------------------

    public static void main(String[] args) {
        new ReaderDashboardPage("reader@example.com");
    }
}