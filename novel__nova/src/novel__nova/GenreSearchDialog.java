package novel__nova;

import javax.swing.*;
import javax.swing.border.EmptyBorder; // Import for padding
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;

public class GenreSearchDialog extends JDialog {
    private Connection connection;

    // Database credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/novel_nova";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Jerry786@";

    // --- Components ---
    private JComboBox<String> genreDropdown;
    private JPanel radioButtonPanel;
    private JButton readButton;
    private ButtonGroup novelButtonGroup;

    public GenreSearchDialog(Frame owner) {
        // Constructor no longer takes a 'genre' string
        super(owner, "Search by Genre", true);

        // Set custom size and styling
        setSize(450, 500); // Slightly wider for better padding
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

        // --- Top Panel: Genre Dropdown ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        topPanel.setBackground(new Color(211, 228, 238));
        topPanel.setBorder(new EmptyBorder(15, 10, 10, 10)); // Add padding

        JLabel genreLabel = new JLabel("Select a Genre:");
        genreLabel.setFont(new Font("Poppins", Font.BOLD, 20)); // Styled font
        genreLabel.setForeground(new Color(128, 0, 128));
        topPanel.add(genreLabel);

        genreDropdown = new JComboBox<>();
        genreDropdown.setFont(new Font("Comic Sans MS", Font.PLAIN, 16)); // Styled font
        genreDropdown.setPreferredSize(new Dimension(200, 30));
        topPanel.add(genreDropdown);
        
        add(topPanel, BorderLayout.NORTH);

        // --- Center Panel: Novel Radio Buttons ---
        radioButtonPanel = new JPanel(new GridLayout(0, 1, 5, 5)); // 0 rows, 1 col, 5px gaps
        radioButtonPanel.setBackground(new Color(211, 228, 238));
        radioButtonPanel.setBorder(new EmptyBorder(10, 25, 10, 25)); // Add padding
        novelButtonGroup = new ButtonGroup();

        // Add to a JScrollPane
        JScrollPane scrollPane = new JScrollPane(radioButtonPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Remove default border
        add(scrollPane, BorderLayout.CENTER);

        // --- Bottom Panel: Read Button ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(new Color(211, 228, 238));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 15, 10)); // Add padding

        readButton = new JButton("Read");
        readButton.setFont(new Font("Rockwell", Font.BOLD, 18)); // Styled font
        readButton.setPreferredSize(new Dimension(150, 40)); // Consistent size
        readButton.setBackground(new Color(128, 0, 128));
        readButton.setForeground(Color.WHITE);
        readButton.setEnabled(false); // Disabled until a genre is selected
        bottomPanel.add(readButton);
        
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Action Listeners ---
        genreDropdown.addActionListener(e -> loadNovelsForSelectedGenre());
        readButton.addActionListener(e -> readSelectedNovel());

        // --- Load data ---
        populateGenreDropdown();

        setLocationRelativeTo(owner); // Center the dialog
        setVisible(true);
    }

    /**
     * Fetches all distinct genres from the DB and fills the dropdown.
     */
    private void populateGenreDropdown() {
        try {
            // Select only distinct, non-empty genres
            String query = "SELECT DISTINCT genre FROM Novel WHERE genre IS NOT NULL AND genre != '' ORDER BY genre";
            PreparedStatement pst = connection.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            genreDropdown.addItem("--- Select One ---");
            while (rs.next()) {
                genreDropdown.addItem(rs.getString("genre"));
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching genres.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Called when the dropdown selection changes.
     * Fetches novels for the chosen genre and displays them.
     */
    private void loadNovelsForSelectedGenre() {
        String selectedGenre = (String) genreDropdown.getSelectedItem();

        // Clear previous novels
        radioButtonPanel.removeAll();
        novelButtonGroup = new ButtonGroup();
        readButton.setEnabled(false);

        if (selectedGenre == null || selectedGenre.equals("--- Select One ---")) {
            radioButtonPanel.revalidate();
            radioButtonPanel.repaint();
            return;
        }

        try {
            String query = "SELECT title FROM Novel WHERE genre = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, selectedGenre);
            ResultSet rs = pst.executeQuery();

            ArrayList<String> novels = new ArrayList<>();
            while (rs.next()) {
                novels.add(rs.getString("title"));
            }

            if (novels.isEmpty()) {
                JLabel noNovelsLabel = new JLabel(" No novels found for this genre.");
                noNovelsLabel.setFont(new Font("Comic Sans MS", Font.ITALIC, 16)); // Styled font
                noNovelsLabel.setForeground(Color.GRAY);
                radioButtonPanel.add(noNovelsLabel);
            } else {
                for (String novelTitle : novels) {
                    JRadioButton rb = new JRadioButton(novelTitle);
                    rb.setFont(new Font("Comic Sans MS", Font.PLAIN, 16)); // Styled font
                    rb.setForeground(new Color(128, 0, 128));
                    rb.setOpaque(false); // Make transparent
                    novelButtonGroup.add(rb);
                    radioButtonPanel.add(rb);
                }
                readButton.setEnabled(true); // Enable the read button
            }

            // Refresh the panel
            radioButtonPanel.revalidate();
            radioButtonPanel.repaint();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error finding novels.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Finds the selected radio button and opens the novel.
     */
    private void readSelectedNovel() {
        // Iterate over components to find the selected radio button
        for (Component comp : radioButtonPanel.getComponents()) {
            if (comp instanceof JRadioButton) {
                JRadioButton rb = (JRadioButton) comp;
                if (rb.isSelected()) {
                    String selectedNovel = rb.getText();
                    new NovelReadingPage(selectedNovel); // Open the selected novel
                    dispose(); // Close this dialog
                    return; // Exit method
                }
            }
        }
        // If no novel was selected
        JOptionPane.showMessageDialog(this, "Please select a novel to read.", "No Selection", JOptionPane.WARNING_MESSAGE);
    }
}