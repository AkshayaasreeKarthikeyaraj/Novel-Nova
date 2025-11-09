package novel__nova;

import javax.swing.*;
import javax.swing.border.EmptyBorder; // Import for padding
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class TitleSearchDialog extends JDialog {
    private Connection connection;

    // Database credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/novel_nova";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Jerry786@";

    // --- Components ---
    private JComboBox<String> titleDropdown;
    private JButton readButton;

    public TitleSearchDialog(Frame owner) {
        super(owner, "Search by Title", true);

        // Set custom size and styling
        setSize(450, 250); // Shorter, as we only have one dropdown
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(211, 228, 238)); // Set main background

        // Initialize database connection
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }

        // --- Top Panel: Title Dropdown ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        topPanel.setBackground(new Color(211, 228, 238));
        topPanel.setBorder(new EmptyBorder(30, 10, 10, 10)); // Extra top padding

        JLabel titleLabel = new JLabel("Select a Novel Title:");
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 20)); // Styled font
        titleLabel.setForeground(new Color(128, 0, 128));
        topPanel.add(titleLabel);

        titleDropdown = new JComboBox<>();
        titleDropdown.setFont(new Font("Comic Sans MS", Font.PLAIN, 16)); // Styled font
        titleDropdown.setPreferredSize(new Dimension(250, 30)); // Wider dropdown
        topPanel.add(titleDropdown);
        
        add(topPanel, BorderLayout.CENTER); // Changed to CENTER

        // --- Bottom Panel: Read Button ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(new Color(211, 228, 238));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 20, 10)); // Add padding

        readButton = new JButton("Read");
        readButton.setFont(new Font("Rockwell", Font.BOLD, 18)); // Styled font
        readButton.setPreferredSize(new Dimension(150, 40)); // Consistent size
        readButton.setBackground(new Color(128, 0, 128));
        readButton.setForeground(Color.WHITE);
        readButton.setEnabled(false); // Disabled until a title is selected
        bottomPanel.add(readButton);
        
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Action Listeners ---
        // Enable button only when a valid title is selected
        titleDropdown.addActionListener(e -> {
            String selected = (String) titleDropdown.getSelectedItem();
            if (selected != null && !selected.equals("--- Select One ---")) {
                readButton.setEnabled(true);
            } else {
                readButton.setEnabled(false);
            }
        });

        readButton.addActionListener(e -> readSelectedNovel());

        // --- Load data ---
        populateTitleDropdown();

        setLocationRelativeTo(owner); // Center the dialog
        setVisible(true);
    }

    /**
     * Fetches all distinct titles from the DB and fills the dropdown.
     */
    private void populateTitleDropdown() {
        try {
            // Select only distinct, non-empty titles
            String query = "SELECT DISTINCT title FROM Novel WHERE title IS NOT NULL AND title != '' ORDER BY title";
            PreparedStatement pst = connection.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            titleDropdown.addItem("--- Select One ---");
            while (rs.next()) {
                titleDropdown.addItem(rs.getString("title"));
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching novel titles.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Reads the selected title and opens the NovelReadingPage.
     */
    private void readSelectedNovel() {
        String selectedNovel = (String) titleDropdown.getSelectedItem();
        
        // This check is redundant if button is disabled, but good practice
        if (selectedNovel != null && !selectedNovel.equals("--- Select One ---")) {
            new NovelReadingPage(selectedNovel); // Open the selected novel
            dispose(); // Close this dialog
        }
    }
}