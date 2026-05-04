// views/SignupFrame.java
package views;

import dao.UserDAO;
import models.User;
import javax.swing.*;
import java.awt.*;

public class SignupFrame extends JFrame {
    private ModernTextField fullNameField;
    private ModernTextField usernameField;
    private ModernTextField emailField;
    private ModernPasswordField passwordField;
    private ModernPasswordField confirmPasswordField;
    private JCheckBox termsCheckBox;
    private UserDAO userDAO;
    private LoginFrame loginFrame;
    
    public SignupFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        this.userDAO = new UserDAO();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("WAVE - Create Account");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 650);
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
        
        JLabel tagline = new JLabel("Join the collaboration revolution");
        tagline.setFont(new Font("Inter", Font.PLAIN, 16));
        tagline.setForeground(new Color(100, 116, 139));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        leftPanel.add(waveLogo, gbc);
        gbc.gridy = 1;
        leftPanel.add(tagline, gbc);
        
        // Right Panel
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.gridx = 0;
        formGbc.weightx = 1.0;
        
        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(new Color(30, 41, 59));
        formGbc.gridy = 0;
        formGbc.insets = new Insets(0, 0, 8, 0);
        rightPanel.add(titleLabel, formGbc);
        
        JLabel subtitleLabel = new JLabel("Get started with WAVE today");
        subtitleLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 116, 139));
        formGbc.gridy = 1;
        formGbc.insets = new Insets(0, 0, 32, 0);
        rightPanel.add(subtitleLabel, formGbc);
        
        fullNameField = new ModernTextField("Full Name");
        formGbc.gridy = 2;
        formGbc.insets = new Insets(0, 0, 16, 0);
        rightPanel.add(fullNameField, formGbc);
        
        usernameField = new ModernTextField("Username");
        formGbc.gridy = 3;
        rightPanel.add(usernameField, formGbc);
        
        emailField = new ModernTextField("Email");
        formGbc.gridy = 4;
        rightPanel.add(emailField, formGbc);
        
        passwordField = new ModernPasswordField();
        formGbc.gridy = 5;
        rightPanel.add(passwordField, formGbc);
        
        confirmPasswordField = new ModernPasswordField();
        formGbc.gridy = 6;
        rightPanel.add(confirmPasswordField, formGbc);
        
        termsCheckBox = new JCheckBox("I agree to the Terms of Service and Privacy Policy");
        termsCheckBox.setFont(new Font("Inter", Font.PLAIN, 12));
        termsCheckBox.setForeground(new Color(100, 116, 139));
        termsCheckBox.setBackground(Color.WHITE);
        termsCheckBox.setFocusPainted(false);
        formGbc.gridy = 7;
        formGbc.insets = new Insets(20, 0, 20, 0);
        rightPanel.add(termsCheckBox, formGbc);
        
        ModernButton signupButton = new ModernButton("Create Account", true);
        signupButton.addActionListener(e -> performSignup());
        formGbc.gridy = 8;
        formGbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(signupButton, formGbc);
        
        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        loginPanel.setBackground(Color.WHITE);
        JLabel haveAccountLabel = new JLabel("Already have an account?");
        haveAccountLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        haveAccountLabel.setForeground(new Color(100, 116, 139));
        JButton loginButton = new JButton("Sign In");
        loginButton.setFont(new Font("Inter", Font.BOLD, 13));
        loginButton.setForeground(new Color(79, 70, 229));
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> goBackToLogin());
        loginPanel.add(haveAccountLabel);
        loginPanel.add(loginButton);
        formGbc.gridy = 9;
        rightPanel.add(loginPanel, formGbc);
        
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        add(mainPanel);
    }
    
    private void performSignup() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());
        
        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields");
            return;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match");
            return;
        }
        if (password.length() < 6) {
            showError("Password must be at least 6 characters");
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showError("Please enter a valid email address");
            return;
        }
        if (!termsCheckBox.isSelected()) {
            showError("Please accept the Terms of Service");
            return;
        }
        if (userDAO.isUsernameExists(username)) {
            showError("Username already exists");
            return;
        }
        if (userDAO.isEmailExists(email)) {
            showError("Email already registered");
            return;
        }
        
        User newUser = new User(username, email, "", fullName);
        if (userDAO.createUser(newUser, password)) {
            JOptionPane.showMessageDialog(this, "Account created successfully!\nPlease log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            goBackToLogin();
        } else {
            showError("Error creating account");
        }
    }
    
    private void goBackToLogin() {
        loginFrame.setVisible(true);
        dispose();
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}