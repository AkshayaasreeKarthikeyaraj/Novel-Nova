package novel__nova;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;

public class DeleteNovelPage extends JFrame {
    // --- Changed from JTextField to JComboBox ---
    private JComboBox<String> novelDropdown;
    private JButton deleteButton;
    private Connection connection;
    private String authorEmail; // Store the author's email

    // --- Constructor now takes author's email ---
    public DeleteNovelPage(String authorEmail) {
        this.authorEmail = authorEmail;
        setTitle("Delete Novel");
        setSize(500, 250);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(211, 228, 238));

        // Initialize database connection
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/novel_nova", "root", "Jerry786@");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        // Novel Title Label
        JLabel titleLabel = new JLabel("Select Novel to Delete:");
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        titleLabel.setForeground(new Color(128, 0, 128));
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(titleLabel, gbc);

        // --- Novel Dropdown (replaces text field) ---
        novelDropdown = new JComboBox<>();
        novelDropdown.setFont(new Font("Comic Sans MS", Font.PLAIN, 14));
        novelDropdown.setPreferredSize(new Dimension(300, 30)); // Wider
        gbc.gridx = 1;
        add(novelDropdown, gbc);

        // Delete Button
        deleteButton = new JButton("Delete Novel");
        deleteButton.setFont(new Font("Rockwell", Font.BOLD, 16));
        deleteButton.setBackground(new Color(128, 0, 128));
        deleteButton.setForeground(Color.WHITE);
        gbc.gridx = 1;
        gbc.gridy = 1;
        deleteButton.addActionListener(e -> deleteNovel());
        add(deleteButton, gbc);

        // --- Populate the dropdown with the author's novels ---
        populateNovelDropdown();

        setVisible(true);
    }

    /**
     * Fetches novels for the specific author and adds them to the dropdown.
     */
    private void populateNovelDropdown() {
        try {
            String query = "SELECT title FROM Novel WHERE author_email = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, this.authorEmail);
            ResultSet rs = pst.executeQuery();

            boolean hasNovels = false;
            novelDropdown.addItem("--- Select a Novel ---"); // Prompt text
            while (rs.next()) {
                novelDropdown.addItem(rs.getString("title"));
                hasNovels = true;
            }

            // If the author has no novels, disable the button
            if (!hasNovels) {
                novelDropdown.addItem("No novels found");
                novelDropdown.setSelectedIndex(1); // Show "No novels found"
                deleteButton.setEnabled(false);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to fetch novels.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteNovel() {
        // --- Get title from dropdown ---
        String novelTitle = (String) novelDropdown.getSelectedItem();

        // --- Validate selection ---
        if (novelTitle == null || novelTitle.equals("--- Select a Novel ---") || novelTitle.equals("No novels found")) {
            JOptionPane.showMessageDialog(this, "Please select a valid novel to delete!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // --- Confirmation Dialog ---
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to permanently delete '" + novelTitle + "'?\nThis will delete all its chapters.",
            "Confirm Deletion", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE);
            
        if (confirm != JOptionPane.YES_OPTION) {
            return; // User cancelled
        }

        // Query to delete the novel and its related data
        String deleteChaptersQuery = "DELETE FROM Chapter WHERE novel_title = ?";
        String deleteNovelQuery = "DELETE FROM Novel WHERE title = ?";

        try (PreparedStatement deleteChaptersStmt = connection.prepareStatement(deleteChaptersQuery);
             PreparedStatement deleteNovelStmt = connection.prepareStatement(deleteNovelQuery)) {

            // Delete associated chapters first
            deleteChaptersStmt.setString(1, novelTitle);
            deleteChaptersStmt.executeUpdate();

            // Delete the novel
            deleteNovelStmt.setString(1, novelTitle);
            int rowsDeleted = deleteNovelStmt.executeUpdate();

            if (rowsDeleted > 0) {
                JOptionPane.showMessageDialog(this, "Novel deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                // --- Remove the item from the dropdown ---
                novelDropdown.removeItem(novelTitle);
            } else {
                JOptionPane.showMessageDialog(this, "Novel not found. Please check the title.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error during deletion!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // --- Test requires an author email ---
        SwingUtilities.invokeLater(() -> new DeleteNovelPage("test.author@example.com"));
    }
}