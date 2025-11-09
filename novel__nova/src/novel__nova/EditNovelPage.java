package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class EditNovelPage extends JFrame {
    private JComboBox<String> novelDropdown;
    private JButton addChapterButton, deleteChapterButton, editChapterButton, viewChaptersButton, backButton; // Added backButton
    private Connection connection;
    private String authorEmail; // Store the author's email

    public EditNovelPage(String authorEmail) {
        this.authorEmail = authorEmail;
        setTitle("Edit Novel - NOVEL NOVA");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(211, 228, 238));
        setResizable(false);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Database Connection
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/novel_nova", "root", "Jerry786@");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;

        // Title Label and Dropdown
        JLabel titleLabel = new JLabel("Select Novel to Edit:");
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        titleLabel.setForeground(new Color(128, 0, 128));
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(titleLabel, gbc);

        // JComboBox for novels
        novelDropdown = new JComboBox<>();
        novelDropdown.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        novelDropdown.setPreferredSize(new Dimension(350, 30));
        novelDropdown.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        gbc.gridx = 1;
        add(novelDropdown, gbc);

        // --- Panel for buttons ---
        // Using GridLayout for a cleaner, wrapped layout
        JPanel buttonPanel = new JPanel(new GridLayout(0, 3, 20, 10)); // 0 rows, 3 cols, 20px h-gap, 10px v-gap
        buttonPanel.setBackground(new Color(211, 228, 238));

        // Add Chapter Button
        addChapterButton = new JButton("Add Chapter");
        styleButton(addChapterButton);
        addChapterButton.addActionListener(e -> addChapter());
        buttonPanel.add(addChapterButton);

        // Delete Chapter Button
        deleteChapterButton = new JButton("Delete Chapter");
        styleButton(deleteChapterButton);
        deleteChapterButton.addActionListener(e -> deleteChapter());
        buttonPanel.add(deleteChapterButton);

        // Edit Chapter Button
        editChapterButton = new JButton("Edit Chapter");
        styleButton(editChapterButton);
        editChapterButton.addActionListener(e -> editChapter());
        buttonPanel.add(editChapterButton);

        // View Chapters Button
        viewChaptersButton = new JButton("View Chapters");
        styleButton(viewChaptersButton);
        viewChaptersButton.addActionListener(e -> viewChapters());
        buttonPanel.add(viewChaptersButton);

        // --- New Back Button ---
        backButton = new JButton("Back");
        styleButton(backButton);
        backButton.addActionListener(e -> this.dispose()); // Simply close this window
        buttonPanel.add(backButton);
        // -------------------------

        // Add the button panel to the layout
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER; // Center the panel
        add(buttonPanel, gbc);

        populateNovelDropdown();
        setVisible(true);
    }
    
    /**
     * Helper method to apply consistent styling to buttons
     */
    private void styleButton(JButton button) {
        button.setFont(new Font("Rockwell", Font.BOLD, 18));
        button.setBackground(new Color(128, 0, 128));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(200, 50)); // Set a preferred size
    }

    private void populateNovelDropdown() {
        try {
            String query = "SELECT title FROM Novel WHERE author_email = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, this.authorEmail);
            ResultSet rs = pst.executeQuery();

            boolean hasNovels = false;
            novelDropdown.addItem("--- Select a Novel ---");
            while (rs.next()) {
                novelDropdown.addItem(rs.getString("title"));
                hasNovels = true;
            }

            if (!hasNovels) {
                novelDropdown.addItem("No novels found");
                novelDropdown.setSelectedIndex(1);
                setButtonsEnabled(false);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to fetch novels.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        addChapterButton.setEnabled(enabled);
        deleteChapterButton.setEnabled(enabled);
        editChapterButton.setEnabled(enabled);
        viewChaptersButton.setEnabled(enabled);
        // Back button is always enabled
    }

    private String getSelectedNovel() {
        String novelTitle = (String) novelDropdown.getSelectedItem();
        if (novelTitle == null || novelTitle.equals("--- Select a Novel ---") || novelTitle.equals("No novels found")) {
            JOptionPane.showMessageDialog(this, "Please select a valid novel first.", "No Novel Selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return novelTitle;
    }

    // --- Button Action Methods ---

    private void addChapter() {
        String novelTitle = getSelectedNovel();
        if (novelTitle != null) {
            new AddChapterPage(novelTitle);
        }
    }

    // --- MODIFIED ---
    private void deleteChapter() {
        String novelTitle = getSelectedNovel();
        if (novelTitle == null) return;

        // --- Use new dropdown helper ---
        int chapterNumber = selectChapterDropdown(novelTitle, "Select Chapter to Delete");
        if (chapterNumber == -1) {
            return; // User cancelled or no chapters
        }

        // Confirm deletion
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete Chapter " + chapterNumber + " from '" + novelTitle + "'?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Perform deletion
        try {
            String query = "DELETE FROM Chapter WHERE novel_title = ? AND chapter_number = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, novelTitle);
            pst.setInt(2, chapterNumber);

            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Chapter " + chapterNumber + " deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Could not find chapter to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error during deletion.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- MODIFIED ---
    private void editChapter() {
        String novelTitle = getSelectedNovel();
        if (novelTitle == null) return;

        // --- Use new dropdown helper ---
        int chapterNumber = selectChapterDropdown(novelTitle, "Select Chapter to Edit");
        if (chapterNumber == -1) {
            return; // User cancelled or no chapters
        }

        // Open the EditChapterPage with the selected chapter
        new EditChapterPage(novelTitle, chapterNumber);
    }
    
    /**
     * New helper method to show a dropdown of chapters for a novel.
     * Returns the selected chapter number, or -1 if cancelled.
     */
    private int selectChapterDropdown(String novelTitle, String dialogTitle) {
        // Map to store "Display String" -> chapter_number
        Map<String, Integer> chapterMap = new HashMap<>();
        
        try {
            String query = "SELECT chapter_number, chapter_title FROM Chapter WHERE novel_title = ? ORDER BY chapter_number";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, novelTitle);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                int num = rs.getInt("chapter_number");
                String title = rs.getString("chapter_title");
                String displayString = "Chapter " + num + ": " + title;
                chapterMap.put(displayString, num);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching chapters.", "Error", JOptionPane.ERROR_MESSAGE);
            return -1;
        }

        if (chapterMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "This novel has no chapters to edit or delete.", "No Chapters Found", JOptionPane.WARNING_MESSAGE);
            return -1;
        }

        // Create a JComboBox with the chapter display strings
        JComboBox<String> chapterDropdown = new JComboBox<>(chapterMap.keySet().toArray(new String[0]));
        
        // Show the dropdown in a dialog
        int result = JOptionPane.showConfirmDialog(this, chapterDropdown, dialogTitle,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String selectedString = (String) chapterDropdown.getSelectedItem();
            return chapterMap.get(selectedString); // Return the corresponding chapter number
        }

        return -1; // User cancelled
    }

    private void viewChapters() {
        String novelTitle = getSelectedNovel();
        if (novelTitle != null) {
            String query = "SELECT chapter_number, chapter_title FROM Chapter WHERE novel_title = ? ORDER BY chapter_number";
            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                stmt.setString(1, novelTitle);
                ResultSet rs = stmt.executeQuery();

                StringBuilder chapters = new StringBuilder("Chapters for " + novelTitle + ":\n\n");
                boolean hasChapters = false;
                while (rs.next()) {
                    chapters.append("Chapter ").append(rs.getInt("chapter_number"))
                            .append(": ").append(rs.getString("chapter_title")).append("\n");
                    hasChapters = true;
                }

                if (!hasChapters) {
                    chapters.append("No chapters available for this novel.");
                }

                JOptionPane.showMessageDialog(this, chapters.toString(), "Chapters", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error retrieving chapters!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EditNovelPage("test.author@example.com"));
    }
}