// views/MainDashboardFrame.java
package views;

import dao.WorkspaceDAO;
import models.SessionManager;
import models.User;
import models.Workspace;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class MainDashboardFrame extends JFrame {
    private final User currentUser;
    private final WorkspaceDAO workspaceDAO = new WorkspaceDAO();
    private JPanel workspacesContainer;
    
    public MainDashboardFrame() {
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            new LoginFrame().setVisible(true);
            dispose();
            return;
        }
        initComponents();
        loadWorkspaces();
    }
    
    private void initComponents() {
        setTitle("WAVE - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));
        mainPanel.setBorder(new EmptyBorder(24, 32, 24, 32));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 250, 252));
        headerPanel.setBorder(new EmptyBorder(0, 0, 24, 0));
        
        JLabel welcomeLabel = new JLabel("Welcome back, " + currentUser.getFullName().split(" ")[0] + "!");
        welcomeLabel.setFont(new Font("Inter", Font.BOLD, 28));
        welcomeLabel.setForeground(new Color(30, 41, 59));
        
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        headerRight.setBackground(new Color(248, 250, 252));
        
        ModernButton profileBtn = new ModernButton("👤 Profile", false);
        profileBtn.addActionListener(e -> new EditProfileFrame(this).setVisible(true));
        
        ModernButton logoutBtn = new ModernButton("🚪 Logout", false);
        logoutBtn.addActionListener(e -> logout());
        
        headerRight.add(profileBtn);
        headerRight.add(logoutBtn);
        
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(headerRight, BorderLayout.EAST);
        
        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setBackground(new Color(248, 250, 252));
        statsPanel.setBorder(new EmptyBorder(0, 0, 32, 0));
        
        int workspaceCount = workspaceDAO.getWorkspacesForUser(currentUser.getId()).size();
        statsPanel.add(createStatCard("Workspaces", String.valueOf(workspaceCount), "📁"));
        statsPanel.add(createStatCard("Active Projects", "0", "📋"));
        statsPanel.add(createStatCard("Team Members", "0", "👥"));
        statsPanel.add(createStatCard("Tasks", "0", "✅"));
        
        // Workspaces Section
        JLabel workspacesLabel = new JLabel("Your Workspaces");
        workspacesLabel.setFont(new Font("Inter", Font.BOLD, 20));
        workspacesLabel.setForeground(new Color(30, 41, 59));
        
        JPanel workspacesHeader = new JPanel(new BorderLayout());
        workspacesHeader.setBackground(new Color(248, 250, 252));
        workspacesHeader.setBorder(new EmptyBorder(0, 0, 16, 0));
        workspacesHeader.add(workspacesLabel, BorderLayout.WEST);
        
        ModernButton createWorkspaceBtn = new ModernButton("+ New Workspace", true);
        createWorkspaceBtn.addActionListener(e -> createWorkspace());
        workspacesHeader.add(createWorkspaceBtn, BorderLayout.EAST);
        
        workspacesContainer = new JPanel();
        workspacesContainer.setLayout(new GridLayout(0, 3, 20, 20));
        workspacesContainer.setBackground(new Color(248, 250, 252));
        
        JScrollPane scrollPane = new JScrollPane(workspacesContainer);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(248, 250, 252));
        scrollPane.getViewport().setBackground(new Color(248, 250, 252));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(248, 250, 252));
        contentPanel.add(workspacesHeader, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(statsPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createStatCard(String title, String value, String icon) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Inter", Font.BOLD, 24));
        valueLabel.setForeground(new Color(79, 70, 229));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        titleLabel.setForeground(new Color(100, 116, 139));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(titleLabel);
        
        return card;
    }
    
    private void loadWorkspaces() {
        workspacesContainer.removeAll();
        List<Workspace> workspaces = workspaceDAO.getWorkspacesForUser(currentUser.getId());
        
        if (workspaces.isEmpty()) {
            JLabel emptyLabel = new JLabel("No workspaces yet. Click 'New Workspace' to get started!");
            emptyLabel.setFont(new Font("Inter", Font.PLAIN, 14));
            emptyLabel.setForeground(new Color(100, 116, 139));
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            workspacesContainer.add(emptyLabel);
        } else {
            for (Workspace workspace : workspaces) {
                workspacesContainer.add(createWorkspaceCard(workspace));
            }
        }
        
        workspacesContainer.revalidate();
        workspacesContainer.repaint();
    }
    
    private JPanel createWorkspaceCard(Workspace workspace) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel nameLabel = new JLabel(workspace.getName());
        nameLabel.setFont(new Font("Inter", Font.BOLD, 16));
        nameLabel.setForeground(new Color(30, 41, 59));
        
        JLabel roleLabel = new JLabel(workspaceDAO.isOwner(workspace.getId(), currentUser.getId()) ? "Owner" : "Member");
        roleLabel.setFont(new Font("Inter", Font.PLAIN, 11));
        roleLabel.setForeground(workspaceDAO.isOwner(workspace.getId(), currentUser.getId()) ? new Color(79, 70, 229) : new Color(100, 116, 139));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(nameLabel, BorderLayout.WEST);
        topPanel.add(roleLabel, BorderLayout.EAST);
        
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsPanel.setOpaque(false);
        
        ModernButton openBtn = new ModernButton("Open", false);
        openBtn.addActionListener(e -> openWorkspace(workspace));
        
        actionsPanel.add(openBtn);
        
        card.add(topPanel, BorderLayout.NORTH);
        card.add(actionsPanel, BorderLayout.SOUTH);
        
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { openWorkspace(workspace); }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(79, 70, 229), 1, true),
                    new EmptyBorder(16, 16, 16, 16)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                    new EmptyBorder(16, 16, 16, 16)
                ));
            }
        });
        
        return card;
    }
    
    private void createWorkspace() {
        JDialog dialog = new JDialog(this, "Create Workspace", true);
        dialog.setSize(400, 220);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        
        JLabel titleLabel = new JLabel("Create New Workspace");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 18));
        titleLabel.setForeground(new Color(30, 41, 59));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(titleLabel, gbc);
        
        ModernTextField nameField = new ModernTextField("Workspace Name");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(nameField, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setOpaque(false);
        
        ModernButton cancelBtn = new ModernButton("Cancel", false);
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        ModernButton createBtn = new ModernButton("Create", true);
        createBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Workspace name cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Workspace ws = workspaceDAO.createWorkspace(name, currentUser.getId());
            if (ws != null) {
                dialog.dispose();
                loadWorkspaces();
                JOptionPane.showMessageDialog(this, "Workspace created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to create workspace", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(createBtn);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void openWorkspace(Workspace workspace) {
        new WorkspaceFrame(this, workspace).setVisible(true);
    }
    
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}