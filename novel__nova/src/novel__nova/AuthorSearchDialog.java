package novel__nova;

import javax.swing.*;
import javax.swing.border.EmptyBorder; // Import for padding
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;

public class AuthorSearchDialog extends JDialog {
    private Connection connection;

    // Database credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/novel_nova";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Jerry786@";

    // --- Components ---
    private JComboBox<String> authorDropdown;
    private JPanel radioButtonPanel;
    private JButton readButton;
    private ButtonGroup novelButtonGroup;

    public AuthorSearchDialog(Frame owner) {
        super(owner, "Search by Author", true);

        // Set custom size for the dialog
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

        // --- Top Panel: Author Dropdown ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        topPanel.setBackground(new Color(211, 228, 238));
        topPanel.setBorder(new EmptyBorder(15, 10, 10, 10)); // Add padding

        JLabel authorLabel = new JLabel("Select an Author:");
        authorLabel.setFont(new Font("Poppins", Font.BOLD, 20)); // Styled font
        authorLabel.setForeground(new Color(128, 0, 128));
        topPanel.add(authorLabel);

        authorDropdown = new JComboBox<>();
        authorDropdown.setFont(new Font("Comic Sans MS", Font.PLAIN, 16)); // Styled font
        authorDropdown.setPreferredSize(new Dimension(200, 30));
        topPanel.add(authorDropdown);
        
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
        readButton.setEnabled(false); // Disabled until an author is selected
        bottomPanel.add(readButton);
        
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Action Listeners ---
        authorDropdown.addActionListener(e -> loadNovelsForSelectedAuthor());
        readButton.addActionListener(e -> readSelectedNovel());

        // --- Load data ---
        populateAuthorDropdown();

        setLocationRelativeTo(owner); // Center the dialog
        setVisible(true);
    }

    /**
     * Fetches all authors from the DB and fills the dropdown.
     */
    private void populateAuthorDropdown() {
        try {
            String query = "SELECT name FROM User WHERE role = 'Author' ORDER BY name";
            PreparedStatement pst = connection.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            authorDropdown.addItem("--- Select One ---");
            while (rs.next()) {
                authorDropdown.addItem(rs.getString("name"));
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching authors.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Called when the dropdown selection changes.
     * Fetches novels for the chosen author and displays them.
     */
    private void loadNovelsForSelectedAuthor() {
        String selectedAuthor = (String) authorDropdown.getSelectedItem();

        // Clear previous novels
        radioButtonPanel.removeAll();
        novelButtonGroup = new ButtonGroup();
        readButton.setEnabled(false);

        if (selectedAuthor == null || selectedAuthor.equals("--- Select One ---")) {
            radioButtonPanel.revalidate();
            radioButtonPanel.repaint();
            return;
        }

        try {
            String query = "SELECT title FROM Novel WHERE author_email IN (SELECT email FROM User WHERE name = ?)";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, selectedAuthor);
            ResultSet rs = pst.executeQuery();

            ArrayList<String> novels = new ArrayList<>();
            while (rs.next()) {
                novels.add(rs.getString("title"));
            }

            if (novels.isEmpty()) {
                JLabel noNovelsLabel = new JLabel(" No novels found for this author.");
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