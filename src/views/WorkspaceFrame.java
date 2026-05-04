// views/WorkspaceFrame.java
package views;

import dao.WorkspaceDAO;
import models.SessionManager;
import models.User;
import models.Workspace;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class WorkspaceFrame extends JFrame {
    private final User currentUser;
    private final Workspace workspace;
    private final WorkspaceDAO workspaceDAO = new WorkspaceDAO();
    private JPanel membersPanel;
    private JPanel boardsPanel;
    
    public WorkspaceFrame(JFrame parent, Workspace workspace) {
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        this.workspace = workspace;
        initComponents(parent);
        loadMembers();
        loadBoards();
    }
    
    private void initComponents(JFrame parent) {
        setTitle("WAVE - " + workspace.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));
        mainPanel.setBorder(new EmptyBorder(24, 32, 24, 32));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 250, 252));
        headerPanel.setBorder(new EmptyBorder(0, 0, 24, 0));
        
        JLabel nameLabel = new JLabel(workspace.getName());
        nameLabel.setFont(new Font("Inter", Font.BOLD, 28));
        nameLabel.setForeground(new Color(30, 41, 59));
        
        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        headerActions.setBackground(new Color(248, 250, 252));
        
        if (workspaceDAO.isOwner(workspace.getId(), currentUser.getId())) {
            ModernButton renameBtn = new ModernButton("✏️ Rename", false);
            renameBtn.addActionListener(e -> renameWorkspace());
            ModernButton deleteBtn = new ModernButton("🗑️ Delete", false);
            deleteBtn.addActionListener(e -> deleteWorkspace());
            headerActions.add(renameBtn);
            headerActions.add(deleteBtn);
        }
        
        ModernButton membersBtn = new ModernButton("👥 Members", false);
        membersBtn.addActionListener(e -> new MembersFrame(this, workspace).setVisible(true));
        headerActions.add(membersBtn);
        
        headerPanel.add(nameLabel, BorderLayout.WEST);
        headerPanel.add(headerActions, BorderLayout.EAST);
        
        // Tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Inter", Font.PLAIN, 13));
        tabbedPane.setBackground(Color.WHITE);
        
        // Boards tab
        JPanel boardsTab = new JPanel(new BorderLayout());
        boardsTab.setBackground(new Color(248, 250, 252));
        boardsTab.setBorder(new EmptyBorder(16, 0, 0, 0));
        
        JPanel boardsHeader = new JPanel(new BorderLayout());
        boardsHeader.setBackground(new Color(248, 250, 252));
        boardsHeader.setBorder(new EmptyBorder(0, 0, 16, 0));
        
        JLabel boardsLabel = new JLabel("Boards");
        boardsLabel.setFont(new Font("Inter", Font.BOLD, 18));
        boardsLabel.setForeground(new Color(30, 41, 59));
        
        ModernButton createBoardBtn = new ModernButton("+ New Board", true);
        createBoardBtn.addActionListener(e -> createBoard());
        
        boardsHeader.add(boardsLabel, BorderLayout.WEST);
        boardsHeader.add(createBoardBtn, BorderLayout.EAST);
        
        boardsPanel = new JPanel();
        boardsPanel.setLayout(new GridLayout(0, 3, 20, 20));
        boardsPanel.setBackground(new Color(248, 250, 252));
        
        JScrollPane boardsScroll = new JScrollPane(boardsPanel);
        boardsScroll.setBorder(null);
        boardsScroll.setBackground(new Color(248, 250, 252));
        boardsScroll.getViewport().setBackground(new Color(248, 250, 252));
        
        boardsTab.add(boardsHeader, BorderLayout.NORTH);
        boardsTab.add(boardsScroll, BorderLayout.CENTER);
        
        // Members tab
        JPanel membersTab = new JPanel(new BorderLayout());
        membersTab.setBackground(new Color(248, 250, 252));
        membersTab.setBorder(new EmptyBorder(16, 0, 0, 0));
        
        membersPanel = new JPanel();
        membersPanel.setLayout(new BoxLayout(membersPanel, BoxLayout.Y_AXIS));
        membersPanel.setBackground(new Color(248, 250, 252));
        
        JScrollPane membersScroll = new JScrollPane(membersPanel);
        membersScroll.setBorder(null);
        membersScroll.setBackground(new Color(248, 250, 252));
        membersScroll.getViewport().setBackground(new Color(248, 250, 252));
        
        membersTab.add(membersScroll, BorderLayout.CENTER);
        
        tabbedPane.addTab("Boards", boardsTab);
        tabbedPane.addTab("Members", membersTab);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void loadBoards() {
        boardsPanel.removeAll();
        // Load boards from BoardDAO
        boardsPanel.revalidate();
        boardsPanel.repaint();
    }
    
    private void loadMembers() {
        membersPanel.removeAll();
        var members = workspaceDAO.getMembersOfWorkspace(workspace.getId());
        
        for (var member : members) {
            JPanel memberCard = new JPanel(new BorderLayout());
            memberCard.setBackground(Color.WHITE);
            memberCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(12, 16, 12, 16)
            ));
            memberCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            
            JLabel nameLabel = new JLabel(member.getFullName() + " (@" + member.getUsername() + ")");
            nameLabel.setFont(new Font("Inter", Font.PLAIN, 14));
            nameLabel.setForeground(new Color(30, 41, 59));
            
            JLabel roleLabel = new JLabel(member.getRole().toUpperCase());
            roleLabel.setFont(new Font("Inter", Font.BOLD, 11));
            roleLabel.setForeground(member.getRole().equals("owner") ? new Color(79, 70, 229) : new Color(100, 116, 139));
            
            JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            rightPanel.setOpaque(false);
            rightPanel.add(roleLabel);
            
            memberCard.add(nameLabel, BorderLayout.WEST);
            memberCard.add(rightPanel, BorderLayout.EAST);
            
            membersPanel.add(memberCard);
            membersPanel.add(Box.createVerticalStrut(8));
        }
        
        membersPanel.revalidate();
        membersPanel.repaint();
    }
    
    private void createBoard() {
        new BoardFrame(this, workspace.getId()).setVisible(true);
    }
    
    private void renameWorkspace() {
        String newName = JOptionPane.showInputDialog(this, "Enter new workspace name:", workspace.getName());
        if (newName != null && !newName.trim().isEmpty()) {
            if (workspaceDAO.renameWorkspace(workspace.getId(), currentUser.getId(), newName.trim())) {
                workspace.setName(newName.trim());
                setTitle("WAVE - " + workspace.getName());
                JOptionPane.showMessageDialog(this, "Workspace renamed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to rename workspace", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void deleteWorkspace() {
        int choice = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this workspace? This cannot be undone.", 
            "Delete Workspace", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            if (workspaceDAO.deleteWorkspace(workspace.getId(), currentUser.getId())) {
                JOptionPane.showMessageDialog(this, "Workspace deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete workspace", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}