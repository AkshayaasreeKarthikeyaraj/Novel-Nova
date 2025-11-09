package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.sql.*;
import java.util.Optional;

public class EditChapterPage extends JFrame {
    private JTextField chapterTitleField;
    private JButton chooseFileButton;
    private String selectedFilePath;
    private Connection connection;

    public EditChapterPage(String novelTitle, int chapterNumber) {
        setTitle("Edit Chapter - " + novelTitle);
        setSize(500, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());

        // Establish database connection
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/novel_nova", "root", "Jerry786@");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        // Main Panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(211, 228, 238)); // Light blue background
        setContentPane(mainPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title Label
        JLabel label = new JLabel("Edit Chapter for \"" + novelTitle + "\"");
        label.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(label, gbc);

        // Chapter Title Label and Field
        JLabel chapterTitleLabel = new JLabel("Chapter Title:");
        chapterTitleLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(chapterTitleLabel, gbc);

        chapterTitleField = new JTextField(20);
        chapterTitleField.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(chapterTitleField, gbc);

        // File Selection Button
        chooseFileButton = new JButton("Choose Chapter Content File");
        chooseFileButton.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));
        chooseFileButton.setBackground(new Color(128, 0, 128));
        chooseFileButton.setForeground(Color.WHITE);
        chooseFileButton.addActionListener(e -> chooseFileForContent());
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        mainPanel.add(chooseFileButton, gbc);

        // Save Button
        JButton saveButton = new JButton("Save Changes");
        saveButton.setFont(new Font("Rockwell", Font.BOLD, 18));
        saveButton.setBackground(new Color(128, 0, 128));
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(e -> saveChapterDetails(novelTitle, chapterNumber));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(saveButton, gbc);

        // Load Chapter Details
        loadChapterDetails(novelTitle, chapterNumber);

        setVisible(true);
    }

    private void chooseFileForContent() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text Files", "txt"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedFilePath = selectedFile.getAbsolutePath();
            chooseFileButton.setText(selectedFile.getName()); // Change button label to file name
        }
    }

    private void loadChapterDetails(String novelTitle, int chapterNumber) {
        String query = "SELECT chapter_title, file_path FROM Chapter WHERE novel_title = ? AND chapter_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, novelTitle);
            stmt.setInt(2, chapterNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                chapterTitleField.setText(rs.getString("chapter_title"));
                selectedFilePath = rs.getString("file_path");
                File existingFile = new File(selectedFilePath);
                chooseFileButton.setText(existingFile.getName());
            } else {
                JOptionPane.showMessageDialog(this, "Chapter not found!", "Error", JOptionPane.ERROR_MESSAGE);
                dispose();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading chapter details!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveChapterDetails(String novelTitle, int chapterNumber) {
        String query = "UPDATE Chapter SET chapter_title = ?, file_path = ? WHERE novel_title = ? AND chapter_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, chapterTitleField.getText());
            stmt.setString(2, selectedFilePath);
            stmt.setString(3, novelTitle);
            stmt.setInt(4, chapterNumber);

            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Chapter updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update chapter.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving chapter details!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
