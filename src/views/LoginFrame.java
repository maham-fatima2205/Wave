// views/LoginFrame.java
package views;

import dao.UserDAO;
import models.DatabaseConnection;
import models.SessionManager;
import models.User;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class LoginFrame extends JFrame {
    private ModernTextField usernameField;
    private ModernPasswordField passwordField;
    private JCheckBox showPasswordCheckBox;
    private UserDAO userDAO;
    
    public LoginFrame() {
        userDAO = new UserDAO();
        initComponents();
        checkDatabaseConnection();
    }
    
    private void initComponents() {
        setTitle("WAVE - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(new Color(249, 250, 251));
        
        // Left Panel
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(new Color(249, 250, 251));
        
        JLabel waveLogo = new JLabel("WAVE");
        waveLogo.setFont(new Font("Inter", Font.BOLD, 48));
        waveLogo.setForeground(new Color(79, 70, 229));
        
        JLabel tagline = new JLabel("Team Collaboration Redefined");
        tagline.setFont(new Font("Inter", Font.PLAIN, 16));
        tagline.setForeground(new Color(100, 116, 139));
        
        JLabel desc = new JLabel("<html><center>Manage projects, track tasks,<br>and collaborate seamlessly<br>with your team.</center></html>");
        desc.setFont(new Font("Inter", Font.PLAIN, 14));
        desc.setForeground(new Color(148, 163, 184));
        desc.setHorizontalAlignment(SwingConstants.CENTER);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        leftPanel.add(waveLogo, gbc);
        gbc.gridy = 1;
        leftPanel.add(tagline, gbc);
        gbc.gridy = 2;
        leftPanel.add(desc, gbc);
        
        // Right Panel
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.gridx = 0;
        formGbc.weightx = 1.0;
        
        JLabel welcomeLabel = new JLabel("Welcome Back");
        welcomeLabel.setFont(new Font("Inter", Font.BOLD, 28));
        welcomeLabel.setForeground(new Color(30, 41, 59));
        formGbc.gridy = 0;
        formGbc.insets = new Insets(0, 0, 8, 0);
        rightPanel.add(welcomeLabel, formGbc);
        
        JLabel signInLabel = new JLabel("Sign in to your account");
        signInLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        signInLabel.setForeground(new Color(100, 116, 139));
        formGbc.gridy = 1;
        formGbc.insets = new Insets(0, 0, 32, 0);
        rightPanel.add(signInLabel, formGbc);
        
        usernameField = new ModernTextField("Username");
        formGbc.gridy = 2;
        formGbc.insets = new Insets(0, 0, 16, 0);
        rightPanel.add(usernameField, formGbc);
        
        passwordField = new ModernPasswordField();
        formGbc.gridy = 3;
        formGbc.insets = new Insets(0, 0, 8, 0);
        rightPanel.add(passwordField, formGbc);
        
        showPasswordCheckBox = new JCheckBox("Show password");
        showPasswordCheckBox.setFont(new Font("Inter", Font.PLAIN, 12));
        showPasswordCheckBox.setForeground(new Color(100, 116, 139));
        showPasswordCheckBox.setBackground(Color.WHITE);
        showPasswordCheckBox.setFocusPainted(false);
        showPasswordCheckBox.addActionListener(e -> passwordField.setEchoChar(showPasswordCheckBox.isSelected() ? (char)0 : '•'));
        formGbc.gridy = 4;
        formGbc.insets = new Insets(0, 0, 32, 0);
        rightPanel.add(showPasswordCheckBox, formGbc);
        
        ModernButton loginButton = new ModernButton("Sign In", true);
        loginButton.addActionListener(e -> performLogin());
        formGbc.gridy = 5;
        formGbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(loginButton, formGbc);
        
        JPanel signupPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        signupPanel.setBackground(Color.WHITE);
        JLabel noAccountLabel = new JLabel("Don't have an account?");
        noAccountLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        noAccountLabel.setForeground(new Color(100, 116, 139));
        JButton signupButton = new JButton("Sign Up");
        signupButton.setFont(new Font("Inter", Font.BOLD, 13));
        signupButton.setForeground(new Color(79, 70, 229));
        signupButton.setBorderPainted(false);
        signupButton.setContentAreaFilled(false);
        signupButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupButton.addActionListener(e -> openSignupFrame());
        signupPanel.add(noAccountLabel);
        signupPanel.add(signupButton);
        formGbc.gridy = 6;
        formGbc.insets = new Insets(0, 0, 0, 0);
        rightPanel.add(signupPanel, formGbc);
        
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        add(mainPanel);
        getRootPane().setDefaultButton(loginButton);
    }
    
    private void checkDatabaseConnection() {
        SwingUtilities.invokeLater(() -> {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Cannot connect to database!\nPlease ensure MySQL is running.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }
        
        User user = userDAO.authenticateUser(username, password);
        
        if (user != null) {
            SessionManager.getInstance().login(user);
            dispose();
            SwingUtilities.invokeLater(() -> new MainDashboardFrame().setVisible(true));
        } else {
            showError("Invalid username or password.");
            passwordField.setText("");
        }
    }
    
    private void openSignupFrame() {
        new SignupFrame(this).setVisible(true);
        setVisible(false);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}