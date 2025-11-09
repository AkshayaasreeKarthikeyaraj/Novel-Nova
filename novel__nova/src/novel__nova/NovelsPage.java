package novel__nova;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class NovelsPage extends JFrame {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/novel_nova";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Jerry786@";
    private JTable novelsTable;

    public NovelsPage() {
        setTitle("Novels - NOVEL NOVA");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Set layout and main panel
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(211, 228, 238));  // Application background color

        // Title label
        JLabel titleLabel = new JLabel("Available Novels");
        titleLabel.setFont(new Font("Rockwell", Font.BOLD, 30));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(new Color(128, 0, 128));  // Match application color
        panel.add(titleLabel, BorderLayout.NORTH);

        // Table for displaying novels
        String[] columnNames = {"Title", "Author",  "Genre", "Chapter Count", "Ratings"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        novelsTable = new JTable(tableModel);
        loadNovels(tableModel);

        // Set the table header background and text color
        JTableHeader tableHeader = novelsTable.getTableHeader();
        tableHeader.setBackground(new Color(128, 0, 128));  // Purple background
        tableHeader.setForeground(Color.WHITE);  // White text
        tableHeader.setFont(new Font("Poppins",Font.BOLD,15));
        
        novelsTable.setBackground(new Color(211,228,238));
        novelsTable.setForeground(new Color(128,0,128));
        novelsTable.setFont(new Font("Poppins",Font.PLAIN,15));

        JScrollPane scrollPane = new JScrollPane(novelsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Back button
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Poppins", Font.PLAIN, 18));
        backButton.setBackground(new Color(128, 0, 128));  // Match application color
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> {
            ReaderDashboardPage dashboard = new ReaderDashboardPage("reader@example.com");
            dashboard.setVisible(true);
            dispose();  // Close the current page
        });

        panel.add(backButton, BorderLayout.SOUTH);

        add(panel);
    }

    private void loadNovels(DefaultTableModel tableModel) {
    	String query = "SELECT n.title, u.name AS author,  n.genre, n.rating, COUNT(c.id) AS chapter_count " +
                "FROM novel n " +
                "JOIN user u ON n.author_email = u.email " +
                "LEFT JOIN chapter c ON n.title = c.novel_title " +
                "GROUP BY n.title, u.name, n.description, n.genre, n.rating";



        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String title = rs.getString("title");
                String author = rs.getString("author");
                String genre = rs.getString("genre");
                int chapterCount = rs.getInt("chapter_count");
                double ratings = rs.getDouble("rating");

                tableModel.addRow(new Object[]{title, author,  genre, chapterCount, ratings});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading novels from database.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new NovelsPage().setVisible(true));
    }
}
