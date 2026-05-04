// views/BoardViewFrame.java - COMPLETE WORKING VERSION with ALL features
package views;

import dao.BoardDAO;
import dao.CardDAO;
import dao.ListDAO;
import dao.NotificationDAO;
import models.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.dnd.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class BoardViewFrame extends JFrame {
    private final Board board;
    private final User currentUser;
    private final ListDAO listDAO = new ListDAO();
    private final CardDAO cardDAO = new CardDAO();
    private final NotificationDAO notifDAO = new NotificationDAO();
    private final BoardDAO boardDAO = new BoardDAO();
    
    private JPanel listsPanel;
    private JTextField searchField;
    private JComboBox<String> filterPriorityBox;
    private JCheckBox filterOverdueBox;
    private JButton filterBtn;
    
    public BoardViewFrame(JFrame parent, Board board) {
        this.board = board;
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        initComponents(parent);
        refreshBoard();
    }
    
    private void initComponents(JFrame parent) {
        setTitle("WAVE - " + board.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1400, 800);
        setLocationRelativeTo(parent);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));
        
        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(new Color(30, 41, 59));
        toolbar.setBorder(new EmptyBorder(12, 24, 12, 24));
        
        JLabel boardName = new JLabel(board.getName());
        boardName.setFont(new Font("Inter", Font.BOLD, 20));
        boardName.setForeground(Color.WHITE);
        
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actionsPanel.setBackground(new Color(30, 41, 59));
        
        // Search section
        searchField = new JTextField(15);
        searchField.setFont(new Font("Inter", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        searchField.setBackground(new Color(51, 65, 85));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        
        ModernButton searchBtn = new ModernButton("🔍 Search", false);
        searchBtn.addActionListener(e -> searchCards());
        
        // Filter section
        String[] priorities = {"All", "low", "medium", "high", "critical"};
        filterPriorityBox = new JComboBox<>(priorities);
        filterPriorityBox.setFont(new Font("Inter", Font.PLAIN, 12));
        filterPriorityBox.setBackground(new Color(51, 65, 85));
        filterPriorityBox.setForeground(Color.WHITE);
        
        filterOverdueBox = new JCheckBox("Overdue Only");
        filterOverdueBox.setFont(new Font("Inter", Font.PLAIN, 12));
        filterOverdueBox.setForeground(Color.WHITE);
        filterOverdueBox.setBackground(new Color(30, 41, 59));
        
        filterBtn = new ModernButton("🔧 Apply Filter", false);
        filterBtn.addActionListener(e -> applyFilter());
        
        ModernButton clearFilterBtn = new ModernButton("Clear Filter", false);
        clearFilterBtn.addActionListener(e -> {
            filterPriorityBox.setSelectedIndex(0);
            filterOverdueBox.setSelected(false);
            searchField.setText("");
            refreshBoard();
        });
        
        ModernButton dashboardBtn = new ModernButton("📊 Dashboard", false);
        dashboardBtn.addActionListener(e -> new BoardDashboardFrame(this, board).setVisible(true));
        
        ModernButton activityBtn = new ModernButton("📜 Activity", false);
        activityBtn.addActionListener(e -> new ActivityLogFrame(this, board).setVisible(true));
        
        ModernButton membersBtn = new ModernButton("👥 Members", false);
        membersBtn.addActionListener(e -> manageBoardMembers());
        
        ModernButton exportBtn = new ModernButton("⬇ Export", false);
        exportBtn.addActionListener(e -> exportBoard());
        
        ModernButton addListBtn = new ModernButton("+ Add List", true);
        addListBtn.addActionListener(e -> createList());
        
        actionsPanel.add(searchField);
        actionsPanel.add(searchBtn);
        actionsPanel.add(new JLabel("  "));
        actionsPanel.add(filterPriorityBox);
        actionsPanel.add(filterOverdueBox);
        actionsPanel.add(filterBtn);
        actionsPanel.add(clearFilterBtn);
        actionsPanel.add(new JLabel("  "));
        actionsPanel.add(dashboardBtn);
        actionsPanel.add(activityBtn);
        actionsPanel.add(membersBtn);
        actionsPanel.add(exportBtn);
        actionsPanel.add(addListBtn);
        
        toolbar.add(boardName, BorderLayout.WEST);
        toolbar.add(actionsPanel, BorderLayout.EAST);
        
        // Lists panel
        listsPanel = new JPanel();
        listsPanel.setLayout(new BoxLayout(listsPanel, BoxLayout.X_AXIS));
        listsPanel.setBackground(new Color(248, 250, 252));
        listsPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        JScrollPane scrollPane = new JScrollPane(listsPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(new Color(248, 250, 252));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollPane.getViewport().setBackground(new Color(248, 250, 252));
        
        mainPanel.add(toolbar, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void refreshBoard() {
        listsPanel.removeAll();
        List<TaskList> lists = listDAO.getListsForBoard(board.getId());
        
        if (lists.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(new Color(248, 250, 252));
            JLabel emptyLabel = new JLabel("No lists yet. Click '+ Add List' to get started!");
            emptyLabel.setFont(new Font("Inter", Font.PLAIN, 14));
            emptyLabel.setForeground(new Color(100, 116, 139));
            emptyPanel.add(emptyLabel);
            listsPanel.add(emptyPanel);
        } else {
            for (TaskList list : lists) {
                listsPanel.add(createListPanel(list));
                listsPanel.add(Box.createHorizontalStrut(16));
            }
        }
        
        listsPanel.revalidate();
        listsPanel.repaint();
    }
    
    private JPanel createListPanel(TaskList list) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(241, 245, 249));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(12, 12, 12, 12)
        ));
        panel.setPreferredSize(new Dimension(320, 600));
        panel.setMaximumSize(new Dimension(320, 800));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 0, 12, 0));
        
        JTextField nameField = new JTextField(list.getName());
        nameField.setFont(new Font("Inter", Font.BOLD, 14));
        nameField.setForeground(new Color(30, 41, 59));
        nameField.setBorder(null);
        nameField.setBackground(new Color(241, 245, 249));
        
        JPopupMenu listMenu = new JPopupMenu();
        JMenuItem renameItem = new JMenuItem("Rename List");
        JMenuItem moveLeftItem = new JMenuItem("Move Left");
        JMenuItem moveRightItem = new JMenuItem("Move Right");
        JMenuItem archiveItem = new JMenuItem("Archive List");
        JMenuItem deleteItem = new JMenuItem("Delete List");
        
        renameItem.addActionListener(e -> renameList(list));
        moveLeftItem.addActionListener(e -> moveList(list, -1));
        moveRightItem.addActionListener(e -> moveList(list, 1));
        archiveItem.addActionListener(e -> archiveList(list));
        deleteItem.addActionListener(e -> deleteList(list));
        
        listMenu.add(renameItem);
        listMenu.add(moveLeftItem);
        listMenu.add(moveRightItem);
        listMenu.addSeparator();
        listMenu.add(archiveItem);
        listMenu.add(deleteItem);
        
        JButton menuBtn = new JButton("⋯");
        menuBtn.setFont(new Font("Inter", Font.BOLD, 14));
        menuBtn.setBorderPainted(false);
        menuBtn.setContentAreaFilled(false);
        menuBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        menuBtn.addActionListener(e -> listMenu.show(menuBtn, 0, menuBtn.getHeight()));
        
        headerPanel.add(nameField, BorderLayout.WEST);
        headerPanel.add(menuBtn, BorderLayout.EAST);
        
        // Cards
        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setOpaque(false);
        
        List<Card> cards = cardDAO.getCardsForList(list.getId(), false);
        for (Card card : cards) {
            cardsPanel.add(createCardPanel(card, list));
            cardsPanel.add(Box.createVerticalStrut(8));
        }
        
        JScrollPane cardsScroll = new JScrollPane(cardsPanel);
        cardsScroll.setBorder(null);
        cardsScroll.setOpaque(false);
        cardsScroll.getViewport().setOpaque(false);
        cardsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cardsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        // Add card button
        ModernButton addCardBtn = new ModernButton("+ Add Card", false);
        addCardBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addCardBtn.addActionListener(e -> createCard(list));
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(cardsScroll, BorderLayout.CENTER);
        panel.add(addCardBtn, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createCardPanel(Card card, TaskList list) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(getPriorityColor(card.getPriority()), 2, true),
            new EmptyBorder(12, 12, 12, 12)
        ));
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        
        // Title
        JLabel titleLabel = new JLabel("<html><b>" + card.getTitle() + "</b></html>");
        titleLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        titleLabel.setForeground(new Color(30, 41, 59));
        
        // Description preview
        if (card.getDescription() != null && !card.getDescription().isEmpty()) {
            String preview = card.getDescription().length() > 80 ? 
                card.getDescription().substring(0, 80) + "..." : card.getDescription();
            JLabel descLabel = new JLabel("<html><font color='#64748b' size='2'>" + preview + "</font></html>");
            descLabel.setFont(new Font("Inter", Font.PLAIN, 11));
            panel.add(descLabel);
            panel.add(Box.createVerticalStrut(6));
        }
        
        // Meta info panel
        JPanel metaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        metaPanel.setOpaque(false);
        
        // Due date
        if (card.getDueDate() != null && !card.getDueDate().isEmpty()) {
            Color dateColor = isOverdue(card.getDueDate()) ? new Color(239, 68, 68) : new Color(100, 116, 139);
            JLabel dueLabel = new JLabel("📅 " + card.getDueDate());
            dueLabel.setFont(new Font("Inter", Font.PLAIN, 10));
            dueLabel.setForeground(dateColor);
            metaPanel.add(dueLabel);
        }
        
        // Priority badge
        JLabel priorityLabel = new JLabel(card.getPriority().toUpperCase());
        priorityLabel.setFont(new Font("Inter", Font.BOLD, 9));
        priorityLabel.setForeground(Color.WHITE);
        priorityLabel.setBackground(getPriorityColor(card.getPriority()));
        priorityLabel.setOpaque(true);
        priorityLabel.setBorder(new EmptyBorder(2, 6, 2, 6));
        metaPanel.add(priorityLabel);
        
        // Labels
        if (card.getLabels() != null && !card.getLabels().isEmpty()) {
            String[] labels = card.getLabels().split(",");
            for (String label : labels) {
                JLabel labelLabel = new JLabel("🏷 " + label.trim());
                labelLabel.setFont(new Font("Inter", Font.PLAIN, 10));
                labelLabel.setForeground(new Color(79, 70, 229));
                metaPanel.add(labelLabel);
            }
        }
        
        // Assigned members count
        List<User> assigned = cardDAO.getAssignedMembers(card.getId());
        if (!assigned.isEmpty()) {
            JLabel assignLabel = new JLabel("👥 " + assigned.size());
            assignLabel.setFont(new Font("Inter", Font.PLAIN, 10));
            assignLabel.setForeground(new Color(100, 116, 139));
            metaPanel.add(assignLabel);
        }
        
        // Checklist progress
        List<ChecklistItem> checklist = cardDAO.getChecklistItems(card.getId());
        if (!checklist.isEmpty()) {
            long completed = checklist.stream().filter(ChecklistItem::isComplete).count();
            JLabel checkLabel = new JLabel("✓ " + completed + "/" + checklist.size());
            checkLabel.setFont(new Font("Inter", Font.PLAIN, 10));
            checkLabel.setForeground(new Color(100, 116, 139));
            metaPanel.add(checkLabel);
        }
        
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(metaPanel);
        
        // Right-click context menu
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    new CardDetailFrame(BoardViewFrame.this, card, list, board).setVisible(true);
                    refreshBoard();
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    showCardContextMenu(e, card, list);
                }
            }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                panel.setBackground(new Color(248, 250, 252));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                panel.setBackground(Color.WHITE);
            }
        });
        
        return panel;
    }
    
    private void showCardContextMenu(java.awt.event.MouseEvent e, Card card, TaskList list) {
        JPopupMenu menu = new JPopupMenu();
        
        JMenuItem openItem = new JMenuItem("Open Card");
        JMenuItem moveItem = new JMenuItem("Move to List...");
        JMenuItem editItem = new JMenuItem("Quick Edit");
        JMenuItem archiveItem = new JMenuItem("Archive Card");
        JMenuItem deleteItem = new JMenuItem("Delete Card");
        
        openItem.addActionListener(ae -> {
            new CardDetailFrame(this, card, list, board).setVisible(true);
            refreshBoard();
        });
        
        moveItem.addActionListener(ae -> moveCardDialog(card));
        
        editItem.addActionListener(ae -> quickEditCard(card));
        
        archiveItem.addActionListener(ae -> {
            if (cardDAO.archiveCard(card.getId())) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Archived card: " + card.getTitle());
                refreshBoard();
            }
        });
        
        deleteItem.addActionListener(ae -> {
            int choice = JOptionPane.showConfirmDialog(this, "Delete card '" + card.getTitle() + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION && cardDAO.deleteCard(card.getId())) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Deleted card: " + card.getTitle());
                refreshBoard();
            }
        });
        
        menu.add(openItem);
        menu.add(moveItem);
        menu.add(editItem);
        menu.addSeparator();
        menu.add(archiveItem);
        menu.add(deleteItem);
        
        menu.show(e.getComponent(), e.getX(), e.getY());
    }
    
    private void quickEditCard(Card card) {
        JDialog dialog = new JDialog(this, "Quick Edit: " + card.getTitle(), true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        
        JTextField titleField = new JTextField(card.getTitle());
        titleField.setFont(new Font("Inter", Font.PLAIN, 14));
        
        JTextArea descArea = new JTextArea(card.getDescription(), 3, 20);
        descArea.setLineWrap(true);
        JScrollPane descScroll = new JScrollPane(descArea);
        
        String[] priorities = {"low", "medium", "high", "critical"};
        JComboBox<String> priorityBox = new JComboBox<>(priorities);
        priorityBox.setSelectedItem(card.getPriority());
        
        JTextField dueDateField = new JTextField(card.getDueDate() == null ? "" : card.getDueDate());
        dueDateField.setToolTipText("YYYY-MM-DD");
        
        JTextField labelsField = new JTextField(card.getLabels() == null ? "" : card.getLabels());
        
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridy = 1;
        panel.add(titleField, gbc);
        gbc.gridy = 2;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridy = 3;
        panel.add(descScroll, gbc);
        gbc.gridy = 4;
        panel.add(new JLabel("Priority:"), gbc);
        gbc.gridy = 5;
        panel.add(priorityBox, gbc);
        gbc.gridy = 6;
        panel.add(new JLabel("Due Date (YYYY-MM-DD):"), gbc);
        gbc.gridy = 7;
        panel.add(dueDateField, gbc);
        gbc.gridy = 8;
        panel.add(new JLabel("Labels (comma-separated):"), gbc);
        gbc.gridy = 9;
        panel.add(labelsField, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(ae -> {
            String newTitle = titleField.getText().trim();
            if (newTitle.isEmpty()) return;
            
            cardDAO.editCard(card.getId(), newTitle, descArea.getText().trim());
            cardDAO.setPriority(card.getId(), (String) priorityBox.getSelectedItem());
            cardDAO.setDueDate(card.getId(), dueDateField.getText().trim());
            cardDAO.setLabels(card.getId(), labelsField.getText().trim());
            
            dialog.dispose();
            refreshBoard();
            JOptionPane.showMessageDialog(this, "Card updated!");
        });
        
        cancelBtn.addActionListener(ae -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        gbc.gridy = 10;
        gbc.insets = new Insets(20, 0, 0, 0);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void moveCardDialog(Card card) {
        List<TaskList> lists = listDAO.getListsForBoard(board.getId());
        TaskList[] listArray = lists.toArray(new TaskList[0]);
        
        TaskList target = (TaskList) JOptionPane.showInputDialog(this,
            "Move card to which list?", "Move Card",
            JOptionPane.PLAIN_MESSAGE, null, listArray, listArray[0]);
        
        if (target != null && target.getId() != card.getListId()) {
            if (cardDAO.moveCard(card.getId(), target.getId())) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), 
                    "Moved card '" + card.getTitle() + "' to list '" + target.getName() + "'");
                refreshBoard();
                JOptionPane.showMessageDialog(this, "Card moved successfully!");
            }
        }
    }
    
    private Color getPriorityColor(String priority) {
        if (priority == null) return new Color(203, 213, 225);
        switch (priority.toLowerCase()) {
            case "low": return new Color(34, 197, 94);
            case "medium": return new Color(59, 130, 246);
            case "high": return new Color(249, 115, 22);
            case "critical": return new Color(239, 68, 68);
            default: return new Color(203, 213, 225);
        }
    }
    
    private boolean isOverdue(String dueDate) {
        if (dueDate == null || dueDate.isEmpty()) return false;
        try {
            return java.time.LocalDate.parse(dueDate).isBefore(java.time.LocalDate.now());
        } catch (Exception e) {
            return false;
        }
    }
    
    private void createList() {
        String name = JOptionPane.showInputDialog(this, "Enter list name:", "Create List", JOptionPane.PLAIN_MESSAGE);
        if (name != null && !name.trim().isEmpty()) {
            TaskList list = listDAO.createList(board.getId(), name.trim());
            if (list != null) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Created list: " + name);
                refreshBoard();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to create list", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void renameList(TaskList list) {
        String newName = JOptionPane.showInputDialog(this, "Enter new name:", list.getName());
        if (newName != null && !newName.trim().isEmpty()) {
            if (listDAO.renameList(list.getId(), newName.trim())) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Renamed list: " + list.getName() + " → " + newName);
                refreshBoard();
            }
        }
    }
    
    private void moveList(TaskList list, int direction) {
        List<TaskList> lists = listDAO.getListsForBoard(board.getId());
        int newPos = list.getPosition() + direction;
        if (newPos < 1 || newPos > lists.size()) return;
        if (listDAO.moveList(list.getId(), newPos, board.getId())) {
            refreshBoard();
        }
    }
    
    private void archiveList(TaskList list) {
        int choice = JOptionPane.showConfirmDialog(this, "Archive list '" + list.getName() + "'?", "Archive List", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            if (listDAO.archiveList(list.getId())) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Archived list: " + list.getName());
                refreshBoard();
            }
        }
    }
    
    private void deleteList(TaskList list) {
        int choice = JOptionPane.showConfirmDialog(this, 
            "Delete list '" + list.getName() + "'? All cards will be deleted!", 
            "Delete List", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            if (listDAO.deleteList(list.getId())) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Deleted list: " + list.getName());
                refreshBoard();
            }
        }
    }
    
    private void createCard(TaskList list) {
        JDialog dialog = new JDialog(this, "Create Card", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        
        JLabel titleLabel = new JLabel("Create New Card in \"" + list.getName() + "\"");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 18));
        titleLabel.setForeground(new Color(30, 41, 59));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(titleLabel, gbc);
        
        ModernTextField cardTitleField = new ModernTextField("Card Title");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 16, 0);
        panel.add(cardTitleField, gbc);
        
        JLabel descLabel = new JLabel("Description (optional):");
        descLabel.setFont(new Font("Inter", Font.PLAIN, 13));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        panel.add(descLabel, gbc);
        
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setFont(new Font("Inter", Font.PLAIN, 13));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true));
        JScrollPane descScroll = new JScrollPane(descArea);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 16, 0);
        panel.add(descScroll, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setOpaque(false);
        
        ModernButton cancelBtn = new ModernButton("Cancel", false);
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        ModernButton createBtn = new ModernButton("Create Card", true);
        createBtn.addActionListener(e -> {
            String title = cardTitleField.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Card title cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Card card = cardDAO.createCard(list.getId(), title, descArea.getText().trim(), currentUser.getId());
            if (card != null) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Created card: " + title);
                dialog.dispose();
                refreshBoard();
                JOptionPane.showMessageDialog(this, "Card created successfully!");
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to create card", "Error", JOptionPane.ERROR_MESSAGE);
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
    
    private void searchCards() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            refreshBoard();
            return;
        }
        
        listsPanel.removeAll();
        List<Card> results = cardDAO.searchCards(board.getId(), keyword);
        
        if (results.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(new Color(248, 250, 252));
            JLabel emptyLabel = new JLabel("No cards found matching '" + keyword + "'");
            emptyLabel.setFont(new Font("Inter", Font.PLAIN, 14));
            emptyLabel.setForeground(new Color(100, 116, 139));
            emptyPanel.add(emptyLabel);
            listsPanel.add(emptyPanel);
        } else {
            JPanel resultsPanel = new JPanel();
            resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
            resultsPanel.setBackground(new Color(248, 250, 252));
            
            JLabel resultsLabel = new JLabel("🔍 Search Results (" + results.size() + " cards found for '" + keyword + "')");
            resultsLabel.setFont(new Font("Inter", Font.BOLD, 16));
            resultsLabel.setForeground(new Color(30, 41, 59));
            resultsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            resultsPanel.add(resultsLabel);
            resultsPanel.add(Box.createVerticalStrut(16));
            
            for (Card card : results) {
                TaskList list = listDAO.getListById(card.getListId());
                if (list != null) {
                    resultsPanel.add(createCardPanel(card, list));
                    resultsPanel.add(Box.createVerticalStrut(8));
                }
            }
            
            listsPanel.add(resultsPanel);
        }
        
        listsPanel.revalidate();
        listsPanel.repaint();
    }
    
    private void applyFilter() {
        String priority = filterPriorityBox.getSelectedIndex() == 0 ? null : (String) filterPriorityBox.getSelectedItem();
        boolean overdueOnly = filterOverdueBox.isSelected();
        
        listsPanel.removeAll();
        List<TaskList> lists = listDAO.getListsForBoard(board.getId());
        
        if (lists.isEmpty()) {
            refreshBoard();
            return;
        }
        
        for (TaskList list : lists) {
            List<Card> filteredCards = cardDAO.filterCards(board.getId(), priority, null, 0, overdueOnly);
            filteredCards.removeIf(c -> c.getListId() != list.getId());
            
            if (!filteredCards.isEmpty() || !overdueOnly) {
                JPanel listPanel = createListPanel(list);
                
                // Replace the cards panel with filtered cards
                JPanel cardsPanel = new JPanel();
                cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
                cardsPanel.setOpaque(false);
                
                for (Card card : filteredCards) {
                    cardsPanel.add(createCardPanel(card, list));
                    cardsPanel.add(Box.createVerticalStrut(8));
                }
                
                // Find and replace the scroll pane in the list panel
                Component[] components = listPanel.getComponents();
                for (Component comp : components) {
                    if (comp instanceof JScrollPane) {
                        listPanel.remove(comp);
                        JScrollPane newScroll = new JScrollPane(cardsPanel);
                        newScroll.setBorder(null);
                        newScroll.setOpaque(false);
                        newScroll.getViewport().setOpaque(false);
                        newScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
                        listPanel.add(newScroll, BorderLayout.CENTER);
                        break;
                    }
                }
                
                listsPanel.add(listPanel);
                listsPanel.add(Box.createHorizontalStrut(16));
            }
        }
        
        if (listsPanel.getComponentCount() == 0) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(new Color(248, 250, 252));
            JLabel emptyLabel = new JLabel("No cards match the filter criteria");
            emptyLabel.setFont(new Font("Inter", Font.PLAIN, 14));
            emptyLabel.setForeground(new Color(100, 116, 139));
            emptyPanel.add(emptyLabel);
            listsPanel.add(emptyPanel);
        }
        
        listsPanel.revalidate();
        listsPanel.repaint();
    }
    
    private void manageBoardMembers() {
        if (!boardDAO.isOwner(board.getId(), currentUser.getId())) {
            JOptionPane.showMessageDialog(this, "Only the board owner can manage members.", "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String email = JOptionPane.showInputDialog(this, "Enter email address to add to this board:", "Add Member", JOptionPane.PLAIN_MESSAGE);
        if (email != null && !email.trim().isEmpty()) {
            if (boardDAO.addMemberByEmail(board.getId(), currentUser.getId(), email.trim())) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Added member: " + email);
                JOptionPane.showMessageDialog(this, "Member added successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add member. User may not exist or already a member.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportBoard() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("board_" + board.getId() + "_" + 
            new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                pw.println("Board:," + board.getName());
                pw.println("Exported:," + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                pw.println();
                pw.println("List,Card Title,Description,Priority,Due Date,Labels,Archived,Created At,Assigned Members");
                
                List<TaskList> lists = listDAO.getListsForBoard(board.getId());
                for (TaskList list : lists) {
                    List<Card> cards = cardDAO.getCardsForList(list.getId(), true);
                    for (Card card : cards) {
                        List<User> assigned = cardDAO.getAssignedMembers(card.getId());
                        String assignedNames = assigned.stream().map(User::getUsername).reduce((a,b) -> a + ", " + b).orElse("");
                        
                        pw.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                            list.getName(),
                            card.getTitle().replace("\"", "\"\""),
                            (card.getDescription() != null ? card.getDescription().replace("\"", "\"\"") : ""),
                            card.getPriority(),
                            (card.getDueDate() != null ? card.getDueDate() : ""),
                            (card.getLabels() != null ? card.getLabels() : ""),
                            card.isArchived() ? "Yes" : "No",
                            (card.getCreatedAt() != null ? card.getCreatedAt() : ""),
                            assignedNames
                        );
                    }
                }
                
                JOptionPane.showMessageDialog(this, "Board exported successfully to:\n" + file.getAbsolutePath(), "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}