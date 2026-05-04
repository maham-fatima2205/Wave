// views/BoardFrame.java
package views;

import dao.BoardDAO;
import models.Board;
import models.SessionManager;
import models.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class BoardFrame extends JFrame {
    private final User currentUser;
    private final int workspaceId;
    private final BoardDAO boardDAO = new BoardDAO();
    private JPanel boardsContainer;
    private List<Board> boards;
    
    public BoardFrame(JFrame parent, int workspaceId) {
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        this.workspaceId = workspaceId;
        initComponents(parent);
        loadBoards();
    }
    
    private void initComponents(JFrame parent) {
        setTitle("WAVE - Boards");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));
        mainPanel.setBorder(new EmptyBorder(24, 32, 24, 32));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 250, 252));
        headerPanel.setBorder(new EmptyBorder(0, 0, 24, 0));
        
        JLabel titleLabel = new JLabel("Boards");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(new Color(30, 41, 59));
        
        ModernButton createButton = new ModernButton("+ New Board", true);
        createButton.addActionListener(e -> createBoard());
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(createButton, BorderLayout.EAST);
        
        // Boards container
        boardsContainer = new JPanel();
        boardsContainer.setLayout(new GridLayout(0, 3, 20, 20));
        boardsContainer.setBackground(new Color(248, 250, 252));
        
        JScrollPane scrollPane = new JScrollPane(boardsContainer);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(248, 250, 252));
        scrollPane.getViewport().setBackground(new Color(248, 250, 252));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void loadBoards() {
        boardsContainer.removeAll();
        boards = boardDAO.getBoardsForWorkspace(workspaceId, false);
        
        if (boards.isEmpty()) {
            JLabel emptyLabel = new JLabel("No boards yet. Click 'New Board' to get started!");
            emptyLabel.setFont(new Font("Inter", Font.PLAIN, 14));
            emptyLabel.setForeground(new Color(100, 116, 139));
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            boardsContainer.add(emptyLabel);
        } else {
            for (Board board : boards) {
                boardsContainer.add(createBoardCard(board));
            }
        }
        
        boardsContainer.revalidate();
        boardsContainer.repaint();
    }
    
    private JPanel createBoardCard(Board board) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel nameLabel = new JLabel(board.getName());
        nameLabel.setFont(new Font("Inter", Font.BOLD, 16));
        nameLabel.setForeground(new Color(30, 41, 59));
        
        JLabel descLabel = new JLabel(board.getDescription() != null && !board.getDescription().isEmpty() ? 
            board.getDescription() : "No description");
        descLabel.setFont(new Font("Inter", Font.PLAIN, 12));
        descLabel.setForeground(new Color(100, 116, 139));
        
        JPanel badge = new JPanel();
        badge.setBackground(board.getVisibility().equals("public") ? new Color(220, 252, 231) : new Color(254, 242, 242));
        badge.setBorder(new EmptyBorder(4, 8, 4, 8));
        JLabel badgeLabel = new JLabel(board.getVisibility().equals("public") ? "🌐 Public" : "🔒 Private");
        badgeLabel.setFont(new Font("Inter", Font.PLAIN, 11));
        badgeLabel.setForeground(board.getVisibility().equals("public") ? new Color(22, 101, 52) : new Color(185, 28, 28));
        badge.add(badgeLabel);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(nameLabel, BorderLayout.WEST);
        topPanel.add(badge, BorderLayout.EAST);
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(topPanel);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(descLabel);
        
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsPanel.setOpaque(false);
        
        ModernButton openBtn = new ModernButton("Open", false);
        openBtn.addActionListener(e -> openBoard(board));
        
        if (boardDAO.isOwner(board.getId(), currentUser.getId())) {
            ModernButton editBtn = new ModernButton("Edit", false);
            editBtn.addActionListener(e -> editBoard(board));
            ModernButton deleteBtn = new ModernButton("Delete", false);
            deleteBtn.addActionListener(e -> deleteBoard(board));
            actionsPanel.add(editBtn);
            actionsPanel.add(deleteBtn);
        }
        
        actionsPanel.add(openBtn);
        
        card.add(textPanel, BorderLayout.CENTER);
        card.add(actionsPanel, BorderLayout.SOUTH);
        
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) openBoard(board);
            }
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
    
    private void createBoard() {
        JDialog dialog = new JDialog(this, "Create Board", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        
        JLabel titleLabel = new JLabel("Create New Board");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 41, 59));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(titleLabel, gbc);
        
        ModernTextField nameField = new ModernTextField("Board Name");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 16, 0);
        panel.add(nameField, gbc);
        
        ModernTextField descField = new ModernTextField("Description (optional)");
        gbc.gridy = 2;
        panel.add(descField, gbc);
        
        JComboBox<String> visibilityBox = new JComboBox<>(new String[]{"private", "public"});
        visibilityBox.setFont(new Font("Inter", Font.PLAIN, 14));
        visibilityBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));
        gbc.gridy = 3;
        panel.add(visibilityBox, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setOpaque(false);
        
        ModernButton cancelBtn = new ModernButton("Cancel", false);
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        ModernButton createBtn = new ModernButton("Create", true);
        createBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Board name cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String visibility = (String) visibilityBox.getSelectedItem();
            Board board = boardDAO.createBoard(workspaceId, name, descField.getText().trim(), 
                currentUser.getId(), visibility);
            if (board != null) {
                dialog.dispose();
                loadBoards();
                JOptionPane.showMessageDialog(this, "Board created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to create board", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(createBtn);
        gbc.gridy = 4;
        gbc.insets = new Insets(20, 0, 0, 0);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void editBoard(Board board) {
        JDialog dialog = new JDialog(this, "Edit Board", true);
        dialog.setSize(450, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        
        JLabel titleLabel = new JLabel("Edit Board");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 41, 59));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(titleLabel, gbc);
        
        ModernTextField nameField = new ModernTextField(board.getName());
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 16, 0);
        panel.add(nameField, gbc);
        
        ModernTextField descField = new ModernTextField(board.getDescription());
        gbc.gridy = 2;
        panel.add(descField, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setOpaque(false);
        
        ModernButton cancelBtn = new ModernButton("Cancel", false);
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        ModernButton saveBtn = new ModernButton("Save", true);
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Board name cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (boardDAO.editBoard(board.getId(), currentUser.getId(), name, descField.getText().trim())) {
                dialog.dispose();
                loadBoards();
                JOptionPane.showMessageDialog(this, "Board updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update board", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        gbc.gridy = 3;
        gbc.insets = new Insets(20, 0, 0, 0);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void deleteBoard(Board board) {
        int choice = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete board '" + board.getName() + "'? This cannot be undone.",
            "Delete Board", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            if (boardDAO.deleteBoard(board.getId(), currentUser.getId())) {
                loadBoards();
                JOptionPane.showMessageDialog(this, "Board deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete board", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void openBoard(Board board) {
        new BoardViewFrame(this, board).setVisible(true);
    }
}