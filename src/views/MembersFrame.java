// views/MembersFrame.java
package views;

import dao.WorkspaceDAO;
import models.SessionManager;
import models.User;
import models.Workspace;
import models.WorkspaceMember;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class MembersFrame extends JFrame {
    private final User currentUser;
    private final Workspace workspace;
    private final WorkspaceDAO workspaceDAO = new WorkspaceDAO();
    private final boolean isAdmin;
    private JPanel membersContainer;
    
    public MembersFrame(JFrame parent, Workspace workspace) {
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        this.workspace = workspace;
        this.isAdmin = workspaceDAO.isAdmin(workspace.getId(), currentUser.getId());
        initComponents(parent);
        loadMembers();
    }
    
    private void initComponents(JFrame parent) {
        setTitle("WAVE - Members: " + workspace.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));
        mainPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 250, 252));
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Team Members");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 24));
        titleLabel.setForeground(new Color(30, 41, 59));
        
        if (isAdmin) {
            ModernButton inviteBtn = new ModernButton("+ Invite Member", true);
            inviteBtn.addActionListener(e -> inviteMember());
            headerPanel.add(inviteBtn, BorderLayout.EAST);
        }
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Members list
        membersContainer = new JPanel();
        membersContainer.setLayout(new BoxLayout(membersContainer, BoxLayout.Y_AXIS));
        membersContainer.setBackground(new Color(248, 250, 252));
        
        JScrollPane scrollPane = new JScrollPane(membersContainer);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(248, 250, 252));
        scrollPane.getViewport().setBackground(new Color(248, 250, 252));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void loadMembers() {
        membersContainer.removeAll();
        List<WorkspaceMember> members = workspaceDAO.getMembersOfWorkspace(workspace.getId());
        
        for (WorkspaceMember member : members) {
            JPanel memberCard = new JPanel(new BorderLayout());
            memberCard.setBackground(Color.WHITE);
            memberCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(12, 16, 12, 16)
            ));
            memberCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            
            // Member info
            JPanel infoPanel = new JPanel();
            infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
            infoPanel.setOpaque(false);
            
            JLabel nameLabel = new JLabel(member.getFullName());
            nameLabel.setFont(new Font("Inter", Font.BOLD, 14));
            nameLabel.setForeground(new Color(30, 41, 59));
            
            JLabel emailLabel = new JLabel(member.getEmail());
            emailLabel.setFont(new Font("Inter", Font.PLAIN, 12));
            emailLabel.setForeground(new Color(100, 116, 139));
            
            infoPanel.add(nameLabel);
            infoPanel.add(Box.createVerticalStrut(2));
            infoPanel.add(emailLabel);
            
            // Role badge and actions
            JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            rightPanel.setOpaque(false);
            
            JLabel roleLabel = new JLabel(member.getRole().toUpperCase());
            roleLabel.setFont(new Font("Inter", Font.BOLD, 11));
            roleLabel.setForeground(member.getRole().equals("owner") ? new Color(79, 70, 229) : new Color(100, 116, 139));
            JPanel roleBadge = new JPanel();
            roleBadge.setBackground(member.getRole().equals("owner") ? new Color(238, 242, 255) : new Color(241, 245, 249));
            roleBadge.setBorder(new EmptyBorder(4, 8, 4, 8));
            roleBadge.add(roleLabel);
            rightPanel.add(roleBadge);
            
            if (isAdmin && member.getUserId() != currentUser.getId() && !member.getRole().equals("owner")) {
                ModernButton removeBtn = new ModernButton("Remove", false);
                removeBtn.addActionListener(e -> removeMember(member));
                rightPanel.add(removeBtn);
                
                ModernButton assignBtn = new ModernButton("Assign Role", false);
                assignBtn.addActionListener(e -> assignRole(member));
                rightPanel.add(assignBtn);
            }
            
            memberCard.add(infoPanel, BorderLayout.WEST);
            memberCard.add(rightPanel, BorderLayout.EAST);
            
            membersContainer.add(memberCard);
            membersContainer.add(Box.createVerticalStrut(8));
        }
        
        membersContainer.revalidate();
        membersContainer.repaint();
    }
    
    private void inviteMember() {
        String email = JOptionPane.showInputDialog(this, "Enter email address to invite:", "Invite Member", JOptionPane.PLAIN_MESSAGE);
        if (email != null && !email.trim().isEmpty()) {
            if (workspaceDAO.inviteMember(workspace.getId(), currentUser.getId(), email.trim())) {
                JOptionPane.showMessageDialog(this, "Invitation sent to " + email, "Success", JOptionPane.INFORMATION_MESSAGE);
                loadMembers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to send invitation. User may not exist or already a member.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void removeMember(WorkspaceMember member) {
        int choice = JOptionPane.showConfirmDialog(this, 
            "Remove " + member.getFullName() + " from this workspace?", 
            "Remove Member", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            if (workspaceDAO.removeMember(workspace.getId(), currentUser.getId(), member.getUserId())) {
                loadMembers();
                JOptionPane.showMessageDialog(this, "Member removed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to remove member", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void assignRole(WorkspaceMember member) {
        String[] roles = {"member", "admin"};
        String currentRole = member.getRole().toLowerCase();
        String newRole = (String) JOptionPane.showInputDialog(this,
            "Select new role for " + member.getFullName() + ":",
            "Assign Role", JOptionPane.PLAIN_MESSAGE, null, roles, currentRole);
        
        if (newRole != null && !newRole.equals(currentRole)) {
            if (workspaceDAO.assignRole(workspace.getId(), currentUser.getId(), member.getUserId(), newRole)) {
                loadMembers();
                JOptionPane.showMessageDialog(this, "Role updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update role", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}