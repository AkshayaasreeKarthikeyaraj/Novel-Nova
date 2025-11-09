package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

class DeleteChapterPage extends JFrame {
    private JTextField chapterNumberField;
    private Connection connection;

    public DeleteChapterPage(String novelTitle) {
        setTitle("Delete Chapter - " + novelTitle);
        setSize(400, 200);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(new Color(211, 228, 238)); // Light lavender background

        // Database Connection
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

        // Chapter Number Label and Field
        JLabel label = new JLabel("Enter Chapter Number to Delete:");
        label.setFont(new Font("Comic Sans MS", Font.BOLD, 18));
        label.setForeground(new Color(128,0,128));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(label, gbc);

        chapterNumberField = new JTextField(10);
        chapterNumberField.setFont(new Font("Comic Sans MS", Font.PLAIN, 16));
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(chapterNumberField, gbc);

        // Delete Button
        JButton deleteButton = new JButton("Delete");
        deleteButton.setFont(new Font("Rockwell", Font.BOLD, 18));
        deleteButton.setBackground(new Color(128, 0, 128)); // Dark purple background
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> {
            String chapterNumber = chapterNumberField.getText();
            if (chapterNumber.isEmpty() || !chapterNumber.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid chapter number!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                deleteChapterFromDatabase(novelTitle, Integer.parseInt(chapterNumber));
            }
        });

        gbc.gridx = 1;
        add(deleteButton, gbc);

        setVisible(true);
    }

    private void deleteChapterFromDatabase(String novelTitle, int chapterNumber) {
        String query = "DELETE FROM Chapter WHERE novel_title = ? AND chapter_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, novelTitle);
            stmt.setInt(2, chapterNumber);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Chapter " + chapterNumber + " deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Chapter not found!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting chapter!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

