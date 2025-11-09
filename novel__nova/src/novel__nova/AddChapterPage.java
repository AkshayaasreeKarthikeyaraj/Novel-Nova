package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.io.*;

class AddChapterPage extends JFrame {
    private JTextField chapterTitleField;
    private JSpinner chapterNumberSpinner;
    private JButton chooseFileButton;
    private Connection connection;
    private File selectedFile;

    public AddChapterPage(String novelTitle) {
        setTitle("Add Chapter - " + novelTitle);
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

        // Main Panel with Background Color
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(211, 228, 238)); // Light blue background
        setContentPane(mainPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title Label
        JLabel label = new JLabel("Add Chapter for \"" + novelTitle + "\"");
        label.setFont(new Font("Comic Sans MS", Font.BOLD, 24));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setForeground(new Color(128, 0, 128)); // Dark purple
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(label, gbc);

        // Chapter Number Label and Spinner
        JLabel chapterNumberLabel = new JLabel("Chapter Number:");
        chapterNumberLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        chapterNumberLabel.setForeground(new Color(128, 0, 128));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(chapterNumberLabel, gbc);

        chapterNumberSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        chapterNumberSpinner.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(chapterNumberSpinner, gbc);

        // Chapter Title Label and Field
        JLabel chapterTitleLabel = new JLabel("Chapter Title:");
        chapterTitleLabel.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        chapterTitleLabel.setForeground(new Color(128, 0, 128));
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(chapterTitleLabel, gbc);

        chapterTitleField = new JTextField(20);
        chapterTitleField.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));
        chapterTitleField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2));
        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(chapterTitleField, gbc);

        // Chapter Content File Selection Button
        chooseFileButton = new JButton("Choose Chapter Content File");
        chooseFileButton.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));
        chooseFileButton.setBackground(new Color(128, 0, 128));
        chooseFileButton.setForeground(Color.WHITE);
        chooseFileButton.addActionListener(e -> chooseFileForContent());
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(chooseFileButton, gbc);

        // Save Button
        JButton saveButton = new JButton("Save Chapter");
        saveButton.setFont(new Font("Rockwell", Font.BOLD, 18));
        saveButton.setBackground(new Color(128, 0, 128));
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(e -> {
            String chapterTitle = chapterTitleField.getText();
            int chapterNumber = (int) chapterNumberSpinner.getValue();

            if (chapterTitle.isEmpty() || selectedFile == null) {
                JOptionPane.showMessageDialog(this, "Please provide a title and select a content file.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                if (saveChapterToDatabase(novelTitle, chapterNumber, chapterTitle, selectedFile.getAbsolutePath())) {
                    JOptionPane.showMessageDialog(this, "Chapter added successfully!\n" + "Number: " + chapterNumber + "\nTitle: " + chapterTitle, "Success", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add chapter!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(saveButton, gbc);

        setVisible(true);
    }

    private void chooseFileForContent() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text Files", "txt"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            chooseFileButton.setText(selectedFile.getName()); // Change button label to file name
        }
    }

    private boolean saveChapterToDatabase(String novelTitle, int chapterNumber, String chapterTitle, String filePath) {
        // Check if chapter already exists
        if (chapterExists(novelTitle, chapterNumber)) {
            JOptionPane.showMessageDialog(this, "A chapter with this number already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Insert the chapter into the database
        String query = "INSERT INTO Chapter (novel_title, chapter_number, chapter_title, file_path) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, novelTitle);
            stmt.setInt(2, chapterNumber);
            stmt.setString(3, chapterTitle);
            stmt.setString(4, filePath); // Save the file path only
            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private boolean chapterExists(String novelTitle, int chapterNumber) {
        String query = "SELECT COUNT(*) FROM Chapter WHERE novel_title = ? AND chapter_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, novelTitle);
            stmt.setInt(2, chapterNumber);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }
}
