package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;

public class NovelReadingPage extends JFrame {
    private JTabbedPane tabbedPane; // JTabbedPane for navigation
    private JLabel novelTitleLabel, chapterLabel, progressLabel, ratingLabel, chapterTitleLabel;
    private JTextArea chapterTextArea;
    private JButton nextChapterButton, rateButton;
    private JProgressBar progressBar;
    private int currentChapterIndex = 0;
    private ArrayList<String> chapters;
    private ArrayList<String> chapterTitles;  // Store chapter titles
    private String novelTitle;
    private Connection connection;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/novel_nova";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Jerry786@";

    public NovelReadingPage(String novelTitle) {
        this.novelTitle = novelTitle;
        this.chapters = new ArrayList<>();
        this.chapterTitles = new ArrayList<>();  // Initialize chapter titles list

        setTitle(novelTitle + " - Reading");
        setSize(800, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(new Color(211, 228, 238)); // Set background color for the frame
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        // Initialize database connection
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            if (!isNovelExists()) {
                JOptionPane.showMessageDialog(
                    null,
                    "Novel not found! Please select a valid novel.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
                dispose(); // Close the window
                return;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }

        // Initialize the tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(new Color(211, 228, 238));
        tabbedPane.setForeground(new Color(128,0,128)); // Set tabbed pane text color to white

        // Create and add the "Novel Reading" panel
        JPanel novelReadingPanel = createNovelReadingPanel();
        tabbedPane.addTab("Novel Reading", novelReadingPanel);

        // Create and add the "Author Details" panel
        JPanel authorDetailsPanel = createAuthorDetailsPanel(novelTitle);
        tabbedPane.addTab("Author Details", authorDetailsPanel);

        // Create and add the "Story Details" panel
        JPanel storyDetailsPanel = createStoryDetailsPanel();
        tabbedPane.addTab("Novel Details", storyDetailsPanel);

        add(tabbedPane);

        // Load chapters from database
        loadChapters();
        // Load and display the current rating
        loadCurrentRating();

        setVisible(true);
    }

    private JPanel createNovelReadingPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBackground(new Color(211, 228, 238));

        // Title label with rating
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(211, 228, 238));

        novelTitleLabel = new JLabel(novelTitle, SwingConstants.CENTER);
        novelTitleLabel.setFont(new Font("Rockwell", Font.BOLD, 30));
        novelTitleLabel.setForeground(new Color(128, 0, 128));

        // Subpanel for vertically stacking labels
        JPanel titleSubPanel = new JPanel();
        titleSubPanel.setLayout(new BoxLayout(titleSubPanel, BoxLayout.Y_AXIS));
        titleSubPanel.setBackground(new Color(211, 228, 238));

        // Add labels to the subpanel
        chapterLabel = new JLabel("Chapter 1", SwingConstants.CENTER);
        chapterLabel.setFont(new Font("Arial", Font.BOLD, 20));
        chapterLabel.setForeground(new Color(128, 0, 128));

        ratingLabel = new JLabel("Rating: Not Rated", SwingConstants.CENTER);
        ratingLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        ratingLabel.setForeground(new Color(128, 0, 128));

        chapterTitleLabel = new JLabel("", SwingConstants.CENTER); // Initially empty
        chapterTitleLabel.setFont(new Font("Arial", Font.ITALIC, 18));
        chapterTitleLabel.setForeground(new Color(128, 0, 128));

        // Add labels to the titleSubPanel
        titleSubPanel.add(Box.createVerticalStrut(10)); // Add spacing
        titleSubPanel.add(novelTitleLabel);
        titleSubPanel.add(Box.createVerticalStrut(10)); // Add spacing
        titleSubPanel.add(ratingLabel);
        titleSubPanel.add(Box.createVerticalStrut(5)); // Add spacing
        titleSubPanel.add(chapterLabel);
        titleSubPanel.add(Box.createVerticalStrut(5)); // Add spacing
        titleSubPanel.add(chapterTitleLabel);

        titlePanel.add(titleSubPanel, BorderLayout.CENTER);
        panel.add(titlePanel, BorderLayout.NORTH);

        // Chapter content text area
        chapterTextArea = new JTextArea();
        chapterTextArea.setEditable(false);
        chapterTextArea.setFont(new Font("Arial", Font.PLAIN, 18));
        chapterTextArea.setLineWrap(true);
        chapterTextArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(chapterTextArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Progress bar and next chapter button
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(211, 228, 238));

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        bottomPanel.add(progressBar, BorderLayout.NORTH);

        nextChapterButton = new JButton("Next Chapter");
        nextChapterButton.setFont(new Font("Rockwell", Font.BOLD, 18));
        nextChapterButton.setBackground(new Color(128, 0, 128));
        nextChapterButton.setForeground(Color.WHITE);
        nextChapterButton.addActionListener(e -> loadNextChapter());
        bottomPanel.add(nextChapterButton, BorderLayout.CENTER);

        rateButton = new JButton("Rate Novel");
        rateButton.setFont(new Font("Rockwell", Font.BOLD, 18));
        rateButton.setBackground(new Color(128, 0, 128));
        rateButton.setForeground(Color.WHITE);
        rateButton.addActionListener(e -> rateNovel());
        bottomPanel.add(rateButton, BorderLayout.SOUTH);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private boolean isNovelExists() {
        try {
            String query = "SELECT COUNT(*) AS count FROM novel WHERE title = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, novelTitle);
            ResultSet rs = pst.executeQuery();

            if (rs.next() && rs.getInt("count") > 0) {
                return true; // Novel exists
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false; // Novel does not exist
    }

    private JPanel createStoryDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(211, 228, 238));

        // Add a label for the panel title
        JLabel titleLabel = new JLabel("Novel Details", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Rockwell", Font.BOLD, 24));
        titleLabel.setForeground(new Color(128, 0, 128));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Fetch story details from the database
        String[] storyDetails = getStoryDetails();

        // Main content panel with GridBagLayout
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(211, 228, 238));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Spacing

        // Add labels for details (left side)
        gbc.gridx = 0; // Column
        gbc.anchor = GridBagConstraints.WEST; // Align labels to the left

        gbc.gridy = 0;
        JLabel titleLabelDetail = new JLabel("Title: " + (storyDetails[0] != null ? storyDetails[0] : "N/A"));
        titleLabelDetail.setFont(new Font("Poppins", Font.BOLD, 18));
        titleLabelDetail.setForeground(new Color(128, 0, 128));
        contentPanel.add(titleLabelDetail, gbc);

        gbc.gridy = 1;
        JLabel authorLabel = new JLabel("Author: " + (storyDetails[1] != null ? storyDetails[1] : "N/A"));
        authorLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        authorLabel.setForeground(new Color(128, 0, 128));
        contentPanel.add(authorLabel, gbc);

        gbc.gridy = 2;
        JLabel genreLabel = new JLabel("Genre: " + (storyDetails[2] != null ? storyDetails[2] : "N/A"));
        genreLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        genreLabel.setForeground(new Color(128, 0, 128));
        contentPanel.add(genreLabel, gbc);

        gbc.gridy = 3;
        JLabel chapterCountLabel = new JLabel("Chapter Count: " + (storyDetails[4] != null ? storyDetails[4] : "0"));
        chapterCountLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        chapterCountLabel.setForeground(new Color(128, 0, 128));
        contentPanel.add(chapterCountLabel, gbc);

        gbc.gridy = 4;
        JLabel ratingLabel = new JLabel("Rating: " + (storyDetails[5] != null ? storyDetails[5] + " stars" : "Not Rated"));
        ratingLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        ratingLabel.setForeground(new Color(128, 0, 128));
        contentPanel.add(ratingLabel, gbc);

        // Add a label above the description text area
        gbc.gridy = 5;
        gbc.gridx = 0; // Reset to the first column
        gbc.gridwidth = 2; // Span across two columns
        JLabel descriptionLabel = new JLabel("Description:");
        descriptionLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        descriptionLabel.setForeground(new Color(128, 0, 128));
        contentPanel.add(descriptionLabel, gbc);

        // Description in a non-editable JTextArea with a JScrollPane
        gbc.gridy = 6;
        JTextArea descriptionTextArea = new JTextArea(5, 30); // 5 rows, 30 columns
        descriptionTextArea.setText(storyDetails[3] != null ? storyDetails[3] : "N/A");
        descriptionTextArea.setFont(new Font("Poppins", Font.PLAIN, 16));
        descriptionTextArea.setForeground(new Color(128, 0, 128));
        descriptionTextArea.setBackground(new Color(240, 248, 255));
        descriptionTextArea.setLineWrap(true);
        descriptionTextArea.setWrapStyleWord(true);
        descriptionTextArea.setEditable(false); // Make non-editable

        JScrollPane scrollPane = new JScrollPane(descriptionTextArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        contentPanel.add(scrollPane, gbc);

        gbc.gridwidth = 1; // Reset gridwidth for subsequent components

        // Add logo (right side) with resized image
        gbc.gridx = 1; // Second column
        gbc.gridy = 0; // Align at the top of the column
        gbc.gridheight = 6; // Span all rows
        gbc.anchor = GridBagConstraints.CENTER; // Align to the center

        ImageIcon originalIcon = new ImageIcon(getClass().getResource("/resources/b1.png")); // Replace with actual logo path
        Image originalImage = originalIcon.getImage();
        Image resizedImage = originalImage.getScaledInstance(200, 200, Image.SCALE_SMOOTH); // Resize image
        ImageIcon resizedIcon = new ImageIcon(resizedImage);
        JLabel logoLabel = new JLabel(resizedIcon);
        contentPanel.add(logoLabel, gbc);

        // Add content panel to the center of the main panel
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }



    
    private String[] getStoryDetails() {
        String[] details = new String[6]; // [0]: title, [1]: author, [2]: genre, [3]: description, [4]: chapter count, [5]: rating
        try {
            String query = "SELECT n.title, u.name AS author_name, n.genre, n.description, " +
                           "       (SELECT COUNT(*) FROM chapter WHERE novel_title = n.title) AS chapter_count, " +
                           "       n.rating " +
                           "FROM novel n " +
                           "INNER JOIN user u ON n.author_email = u.email " +
                           "WHERE n.title = ?";

            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, novelTitle);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                details[0] = rs.getString("title");             // Title
                details[1] = rs.getString("author_name");      // Author
                details[2] = rs.getString("genre");            // Genre
                details[3] = rs.getString("description");      // Description
                details[4] = rs.getString("chapter_count");    // Chapter count
                details[5] = rs.getString("rating");           // Rating
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to fetch story details.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return details;
    }


 // Modify the loadChapters method to fetch the chapter path from the database
    private void loadChapters() {
        chapters.clear(); // Clear any previous chapters
        chapterTitles.clear(); // Clear chapter titles

        try {
            String query = "SELECT file_path, chapter_title FROM chapter WHERE novel_title = ? ORDER BY chapter_number";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, novelTitle); // Using novelTitle to fetch chapters for this novel
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String chapterPath = rs.getString("file_path");
                String chapterTitle = rs.getString("chapter_title");
                chapterTitles.add(chapterTitle);

                // Load chapter content from the file
                String chapterContent = loadChapterContent(chapterPath);
                if (chapterContent != null) {
                    chapters.add(chapterContent);
                }
            }

            // Display the first chapter by default
            if (!chapters.isEmpty()) {
                chapterTextArea.setText(chapters.get(0));
                chapterTitleLabel.setText(chapterTitles.get(0));
                chapterLabel.setText("Chapter 1");
                progressBar.setValue(0);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load chapters.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method to read the chapter content from the file
    private String loadChapterContent(String chapterPath) {
        StringBuilder content = new StringBuilder();
        try {
            File file = new File(chapterPath);
            if (file.exists()) {
                Scanner scanner = new Scanner(file);
                while (scanner.hasNextLine()) {
                    content.append(scanner.nextLine()).append("\n");
                }
                scanner.close();
                return content.toString();
            } else {
                JOptionPane.showMessageDialog(this, "Chapter file not found: " + chapterPath, "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        } catch (FileNotFoundException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to read the chapter file.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }



    private void loadCurrentRating() {
        try {
            String query = "SELECT rating FROM novel WHERE title = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, novelTitle);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String rating = rs.getString("rating");
                if (rating != null) {
                    ratingLabel.setText("Rating: " + rating + " stars");
                } else {
                    ratingLabel.setText("Rating: Not Rated");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load rating.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadNextChapter() {
        if (currentChapterIndex < chapters.size() - 1) {
            currentChapterIndex++;
            chapterTextArea.setText(chapters.get(currentChapterIndex));
            chapterTitleLabel.setText(chapterTitles.get(currentChapterIndex));  // Update chapter title
            chapterLabel.setText("Chapter " + (currentChapterIndex + 1));
            progressBar.setValue((int) ((currentChapterIndex + 1) * 100.0 / chapters.size()));
        } else {
            JOptionPane.showMessageDialog(this, "You have finished reading all the chapters.");
            nextChapterButton.setEnabled(false);
            rateButton.setEnabled(true);
        }
    }

    private void rateNovel() {
        String[] ratingOptions = {"1", "2", "3", "4", "5"};
        String rating = (String) JOptionPane.showInputDialog(
                this, "Rate the novel:", "Novel Rating", JOptionPane.PLAIN_MESSAGE, null, ratingOptions, ratingOptions[0]
        );
        if (rating != null) {
            JOptionPane.showMessageDialog(this, "Thank you for rating the novel: " + rating + " stars!");
            saveRatingToDatabase(rating);
        }
    }

    private String[] getAuthorDetails(String novelTitle) {
        String[] authorDetails = new String[3]; // [0]: name, [1]: email, [2]: novel count
        try {
            String query = "SELECT u.name AS author_name, u.email AS author_email, " +
                           "       (SELECT COUNT(*) FROM novel WHERE author_email = u.email) AS novel_count " +
                           "FROM user u " +
                           "INNER JOIN novel n ON u.email = n.author_email " +
                           "WHERE n.title = ? AND u.role = 'author'";

            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, novelTitle);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                authorDetails[0] = rs.getString("author_name");  // Author's name
                authorDetails[1] = rs.getString("author_email"); // Author's email
                authorDetails[2] = rs.getString("novel_count");  // Correct total novel count
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to fetch author details.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return authorDetails;
    }


    private JPanel createAuthorDetailsPanel(String novelTitle) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(211, 228, 238));

        // Add a label for the panel title
        JLabel titleLabel = new JLabel("Author Details for " + novelTitle, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Rockwell", Font.BOLD, 24));
        titleLabel.setForeground(new Color(128, 0, 128));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Fetch author details from the database
        String[] authorDetails = getAuthorDetails(novelTitle);

        // Main content panel with GridBagLayout
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(211, 228, 238));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Spacing

        // Add labels for details (left side)
        gbc.gridx = 0; // Column
        gbc.anchor = GridBagConstraints.WEST; // Align labels to the left

        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Author Name: " + (authorDetails[0] != null ? authorDetails[0] : "N/A"));
        nameLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        nameLabel.setForeground(new Color(128, 0, 128));
        contentPanel.add(nameLabel, gbc);

        gbc.gridy = 1; // Next row
        JLabel emailLabel = new JLabel("Email: " + (authorDetails[1] != null ? authorDetails[1] : "N/A"));
        emailLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        emailLabel.setForeground(new Color(128, 0, 128));
        contentPanel.add(emailLabel, gbc);

        gbc.gridy = 2; // Next row
        JLabel countLabel = new JLabel("Number of Novels: " + (authorDetails[2] != null ? authorDetails[2] : "0"));
        countLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        countLabel.setForeground(new Color(128, 0, 128));
        contentPanel.add(countLabel, gbc);

        // Add logo (right side) with resized image
        gbc.gridx = 1; // Second column
        gbc.gridy = 0; // Align at the top of the column
        gbc.gridheight = 3; // Span 3 rows
        gbc.anchor = GridBagConstraints.CENTER; // Align to the center

        ImageIcon originalIcon = new ImageIcon(getClass().getResource("/resources/b1.png")); // Replace with actual logo path
        Image originalImage = originalIcon.getImage();
        Image resizedImage = originalImage.getScaledInstance(200, 200, Image.SCALE_SMOOTH); // Resize image
        ImageIcon resizedIcon = new ImageIcon(resizedImage);
        JLabel logoLabel = new JLabel(resizedIcon);
        contentPanel.add(logoLabel, gbc);

        // Add content panel to the center of the main panel
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    private void saveRatingToDatabase(String newRating) {
        try {
            // Fetch the current rating (cumulative average so far) from the database
            String query = "SELECT rating FROM Novel WHERE title = ?";
            PreparedStatement pst = connection.prepareStatement(query);
            pst.setString(1, novelTitle);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                double existingRating = rs.getDouble("rating");

                // Parse the new rating
                double newRatingValue = Double.parseDouble(newRating);

                // Simulate cumulative averaging without count storage
                // Assuming a hardcoded count (e.g., ratingCount) for simplicity
                int ratingCount = 1; // Replace this with actual logic if you know the count
                double cumulativeRating = ((existingRating * ratingCount) + newRatingValue) / (ratingCount + 1);

                // Update the database with the new cumulative average
                String updateQuery = "UPDATE Novel SET rating = ? WHERE title = ?";
                PreparedStatement updatePst = connection.prepareStatement(updateQuery);
                updatePst.setDouble(1, cumulativeRating);
                updatePst.setString(2, novelTitle);
                updatePst.executeUpdate();

                // Update the UI with the new average rating
                ratingLabel.setText("Rating: " + String.format("%.1f", cumulativeRating) + " stars");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    public static void main(String[] args) {
        new NovelReadingPage("Example Novel Title");
    }
}
