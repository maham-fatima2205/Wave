// views/EditProfileFrame.java
package views;

import dao.UserDAO;
import models.SessionManager;
import models.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class EditProfileFrame extends JFrame {
    private final User currentUser;
    private final UserDAO userDAO = new UserDAO();
    private ModernTextField fullNameField;
    private ModernTextField emailField;
    private ModernPasswordField currentPasswordField;
    private ModernPasswordField newPasswordField;
    private ModernPasswordField confirmPasswordField;
    
    public EditProfileFrame(JFrame parent) {
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        initComponents(parent);
    }
    
    private void initComponents(JFrame parent) {
        setTitle("WAVE - Edit Profile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(32, 32, 32, 32));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        
        JLabel titleLabel = new JLabel("Edit Profile");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 24));
        titleLabel.setForeground(new Color(30, 41, 59));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        mainPanel.add(titleLabel, gbc);
        
        JLabel subtitleLabel = new JLabel("Update your account information");
        subtitleLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(100, 116, 139));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 32, 0);
        mainPanel.add(subtitleLabel, gbc);
        
        // Profile section
        fullNameField = new ModernTextField(currentUser.getFullName());
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 16, 0);
        mainPanel.add(fullNameField, gbc);
        
        emailField = new ModernTextField(currentUser.getEmail());
        gbc.gridy = 3;
        mainPanel.add(emailField, gbc);
        
        ModernButton saveBtn = new ModernButton("Save Changes", true);
        saveBtn.addActionListener(e -> saveProfile());
        gbc.gridy = 4;
        gbc.insets = new Insets(20, 0, 32, 0);
        mainPanel.add(saveBtn, gbc);
        
        // Password section
        JSeparator separator = new JSeparator();
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 20, 0);
        mainPanel.add(separator, gbc);
        
        JLabel passwordTitle = new JLabel("Change Password");
        passwordTitle.setFont(new Font("Inter", Font.BOLD, 16));
        passwordTitle.setForeground(new Color(30, 41, 59));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 16, 0);
        mainPanel.add(passwordTitle, gbc);
        
        currentPasswordField = new ModernPasswordField();
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 12, 0);
        mainPanel.add(currentPasswordField, gbc);
        
        newPasswordField = new ModernPasswordField();
        gbc.gridy = 8;
        mainPanel.add(newPasswordField, gbc);
        
        confirmPasswordField = new ModernPasswordField();
        gbc.gridy = 9;
        mainPanel.add(confirmPasswordField, gbc);
        
        ModernButton changePwBtn = new ModernButton("Change Password", true);
        changePwBtn.addActionListener(e -> changePassword());
        gbc.gridy = 10;
        gbc.insets = new Insets(20, 0, 0, 0);
        mainPanel.add(changePwBtn, gbc);
        
        add(mainPanel);
    }
    
    private void saveProfile() {
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        
        if (fullName.isEmpty() || email.isEmpty()) {
            showError("Please fill in all fields");
            return;
        }
        
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showError("Please enter a valid email address");
            return;
        }
        
        if (userDAO.updateProfile(currentUser.getId(), fullName, email)) {
            currentUser.setFullName(fullName);
            currentUser.setEmail(email);
            showSuccess("Profile updated successfully!");
        } else {
            showError("Failed to update profile");
        }
    }
    
    private void changePassword() {
        String current = new String(currentPasswordField.getPassword());
        String newPw = new String(newPasswordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());
        
        if (current.isEmpty() || newPw.isEmpty() || confirm.isEmpty()) {
            showError("Please fill in all password fields");
            return;
        }
        
        if (!newPw.equals(confirm)) {
            showError("New passwords do not match");
            return;
        }
        
        if (newPw.length() < 6) {
            showError("Password must be at least 6 characters");
            return;
        }
        
        if (userDAO.changePassword(currentUser.getId(), current, newPw)) {
            showSuccess("Password changed successfully!");
            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
        } else {
            showError("Current password is incorrect");
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}