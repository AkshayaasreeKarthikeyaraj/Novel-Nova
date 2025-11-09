package novel__nova;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;
import java.awt.*;

public class NovelNovaSignInSignUp extends JFrame implements ActionListener {

    private JLabel titleLabel, logoLabel, promptSignUpLabel, promptSignInLabel;
    private JButton signInButton, signUpButton;
    private Image backgroundImage;

    public NovelNovaSignInSignUp() {
        // Frame settings
        setTitle("Novel Nova");
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximize the frame
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Load the background image
        backgroundImage = new ImageIcon(getClass().getResource("/resources/story bg.jpg")).getImage();

        // Container and layout
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        };
        backgroundPanel.setLayout(null);
        setContentPane(backgroundPanel);

        // Title label
        titleLabel = new JLabel("NOVEL NOVA");
        titleLabel.setFont(new Font("Rockwell", Font.BOLD, 40));
        titleLabel.setForeground(new Color(128, 0, 128)); // Dark purple
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        backgroundPanel.add(titleLabel);

        // Logo label with dynamic scaling
        ImageIcon originalLogoIcon = new ImageIcon(getClass().getResource("/resources/b1.png"));
        Image scaledLogoImage = originalLogoIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
        logoLabel = new JLabel(new ImageIcon(scaledLogoImage));
        backgroundPanel.add(logoLabel);

        // Prompt label for Sign Up
        promptSignUpLabel = new JLabel("If not already registered, please sign up");
        promptSignUpLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        promptSignUpLabel.setForeground(new Color(128, 0, 128)); // Dark purple
        promptSignUpLabel.setHorizontalAlignment(SwingConstants.CENTER);
        backgroundPanel.add(promptSignUpLabel);

        // Sign Up Button
        signUpButton = new JButton("Sign Up");
        signUpButton.setFont(new Font("Poppins", Font.BOLD, 20));
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setBackground(new Color(128, 0, 128)); // Dark purple
        signUpButton.addActionListener(this);
        backgroundPanel.add(signUpButton);

        // Prompt label for Sign In
        promptSignInLabel = new JLabel("Already have an account? Sign in below");
        promptSignInLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        promptSignInLabel.setForeground(new Color(128, 0, 128)); // Dark purple
        promptSignInLabel.setHorizontalAlignment(SwingConstants.CENTER);
        backgroundPanel.add(promptSignInLabel);

        // Sign In Button
        signInButton = new JButton("Sign In");
        signInButton.setFont(new Font("Poppins", Font.BOLD, 20));
        signInButton.setForeground(Color.WHITE);
        signInButton.setBackground(new Color(128, 0, 128)); // Dark purple
        signInButton.addActionListener(this);
        backgroundPanel.add(signInButton);

        // Adjust component positions dynamically
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                alignComponents();
            }
        });

        alignComponents();
        setVisible(true);
    }

    private void alignComponents() {
        int width = getContentPane().getWidth();
        int height = getContentPane().getHeight();

        titleLabel.setBounds(width / 2 - 200, height / 10, 400, 50);
        logoLabel.setBounds(width / 2 - 75, height / 4-50, 150, 150); // Center the scaled logo
        promptSignUpLabel.setBounds(width / 2 - 200, height / 2 - 50, 400, 30);
        signUpButton.setBounds(width / 2 - 75, height / 2, 150, 50);
        promptSignInLabel.setBounds(width / 2 - 200, height / 2 + 80, 400, 30);
        signInButton.setBounds(width / 2 - 75, height / 2 + 130, 150, 50);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == signInButton) {
            new StoryLoginPage();
            this.dispose();
        } else if (e.getSource() == signUpButton) {
            new StoryReaderRegistrationPage();
            this.dispose();
        }
    }

    public static void main(String[] args) {
        new NovelNovaSignInSignUp();
    }
}
