package novel__nova;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader; 
import java.awt.*;
import java.sql.*;

public class DisplayNovelsPage extends JFrame {
    private JTable novelsTable;
    private DefaultTableModel tableModel;
    private Connection connection;

    public DisplayNovelsPage(String authorEmail) {
        setTitle("Display Novels");
        setSize(800, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Set background color for the frame
        getContentPane().setBackground(new Color(211, 228, 238));  // Light gray background

        // Initialize database connection
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/novel_nova", "root", "Jerry786@");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        // Table Model for displaying novels
        tableModel = new DefaultTableModel();
        tableModel.addColumn("Novel Title");
        tableModel.addColumn("Genre");
        tableModel.addColumn("Chapter Count");

        novelsTable = new JTable(tableModel);

        // Customize table background and text colors
        novelsTable.setBackground(new Color(211,228, 238));  // White background for the table
        novelsTable.setForeground(Color.BLACK);  // Black text color for table rows

        // Disable row selection
        novelsTable.setRowSelectionAllowed(false);  // Disable row selection

        // Disable cell editing
        novelsTable.setDefaultEditor(Object.class, null);  // Disable editing

        // Set table header background and text color
        JTableHeader header = novelsTable.getTableHeader();
        header.setBackground(new Color(128, 0, 120));  // Steel blue background for header
        header.setForeground(new Color(255, 255, 255));  // White text for header

        JScrollPane scrollPane = new JScrollPane(novelsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Load novels data by the author
        loadNovelsByAuthor(authorEmail);

        setVisible(true);
    }

    private void loadNovelsByAuthor(String authorEmail) {
        // SQL Query to get all novels by the author
        String query = "SELECT n.title, n.genre, COUNT(c.chapter_title) AS chapter_count "
                + "FROM Novel n "
                + "LEFT JOIN Chapter c ON n.title = c.novel_title "
                + "WHERE n.author_email = ? "
                + "GROUP BY n.title, n.genre";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, authorEmail);  // Set the author's email

            ResultSet rs = stmt.executeQuery();

            // Debugging: Print the result to console
            int rowCount = 0;

            // Populate the table with the result set
            while (rs.next()) {
                String title = rs.getString("title");
                String genre = rs.getString("genre");
                int chapterCount = rs.getInt("chapter_count");

                // Add a row to the table
                tableModel.addRow(new Object[]{title, genre, chapterCount});
                rowCount++;
            }

            // Debugging: Check how many rows were retrieved
            System.out.println("Total novels loaded: " + rowCount);
            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this, "No novels found for this author.", "Information", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading novels!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Prompt for the author's email
        String authorEmail = JOptionPane.showInputDialog("Enter the author's email:");

        if (authorEmail != null && !authorEmail.trim().isEmpty()) {
            // If the email is valid, launch the display page
            SwingUtilities.invokeLater(() -> new DisplayNovelsPage(authorEmail));
        } else {
            // If the email is empty or null, show an error message
            JOptionPane.showMessageDialog(null, "Please enter a valid email address", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
