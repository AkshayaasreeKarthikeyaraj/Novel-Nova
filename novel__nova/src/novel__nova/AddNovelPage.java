package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class AddNovelPage extends JFrame {
    private JTextField titleField, genreField;
    private JTextArea descriptionArea;
    private JButton saveButton, cancelButton;

    private Connection connection;
    private String authorEmail;

    public AddNovelPage(String authorEmail) {
        this.authorEmail = authorEmail;

        setTitle("Add Novel - NOVEL NOVA");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximize the window
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(211,228, 238)); // Soft purple background

        // Initialize database connection
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/novel_nova", "root", "Jerry786@");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }

        // Background Panel
        JPanel backgroundPanel = new JPanel(new GridBagLayout());
        backgroundPanel.setBackground(new Color(211, 228, 238)); // Match frame background
        add(backgroundPanel, BorderLayout.CENTER);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        formPanel.setBackground(new Color(211, 228, 238)); // Light purple background
        formPanel.setPreferredSize(new Dimension(800, 600));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.CENTER;

        // Title Field
        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        titleLabel.setForeground(new Color(128, 0, 128)); // Dark purple
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(titleLabel, gbc);

        titleField = new JTextField(30);
        titleField.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        titleField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2)); // Purple border
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);

        // Genre Field
        JLabel genreLabel = new JLabel("Genre:");
        genreLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        genreLabel.setForeground(new Color(128, 0, 128)); // Dark purple
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(genreLabel, gbc);

        genreField = new JTextField(30);
        genreField.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        genreField.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2)); // Purple border
        gbc.gridx = 1;
        formPanel.add(genreField, gbc);

        // Description Area
        JLabel descriptionLabel = new JLabel("Description:");
        descriptionLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 20));
        descriptionLabel.setForeground(new Color(128, 0, 128)); // Dark purple
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(descriptionLabel, gbc);

        descriptionArea = new JTextArea(6, 30);
        descriptionArea.setFont(new Font("Comic Sans MS", Font.PLAIN, 18));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 128), 2)); // Purple border
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        gbc.gridx = 1;
        formPanel.add(scrollPane, gbc);

        // Buttons Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(211, 228, 238)); // Match frame background

        saveButton = new JButton("Save");
        saveButton.setFont(new Font("Rockwell", Font.BOLD, 20));
        saveButton.setBackground(new Color(128, 0, 128)); // Purple
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveNovel();
            }
        });

        cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Rockwell", Font.BOLD, 20));
        cancelButton.setBackground(new Color(128, 0, 128)); // Purple like save button
        cancelButton.setForeground(Color.WHITE);
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // Add components to background panel
        backgroundPanel.add(formPanel);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void saveNovel() {
        String title = titleField.getText();
        String genre = genreField.getText();
        String description = descriptionArea.getText();

        if (title.isEmpty() || genre.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String query = "INSERT INTO Novel (title, genre, description, author_email) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, title);
            stmt.setString(2, genre);
            stmt.setString(3, description);
            stmt.setString(4, authorEmail);
            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(this, "Novel added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add novel.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving novel!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
