// views/CardDetailFrame.java
package views;

import dao.BoardDAO;
import dao.CardDAO;
import dao.ListDAO;
import dao.NotificationDAO;
import models.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class CardDetailFrame extends JDialog {
    private Card card;
    private final TaskList currentList;
    private final Board board;
    private final User currentUser;
    private final CardDAO cardDAO = new CardDAO();
    private final ListDAO listDAO = new ListDAO();
    private final BoardDAO boardDAO = new BoardDAO();
    private final NotificationDAO notifDAO = new NotificationDAO();
    
    private JPanel checklistPanel;
    private JPanel commentsPanel;
    private JPanel attachmentsPanel;
    private JTextArea commentInput;
    
    public CardDetailFrame(JFrame parent, Card card, TaskList currentList, Board board) {
        super(parent, "Card: " + card.getTitle(), true);
        this.card = card;
        this.currentList = currentList;
        this.board = board;
        this.currentUser = SessionManager.getInstance().getCurrentUser();
        initComponents();
        refreshChecklist();
        refreshComments();
        refreshAttachments();
    }
    
    private void initComponents() {
        setSize(900, 700);
        setLocationRelativeTo(getOwner());
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));
        mainPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 250, 252));
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JTextField titleField = new JTextField(card.getTitle());
        titleField.setFont(new Font("Inter", Font.BOLD, 20));
        titleField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(203, 213, 225)),
            new EmptyBorder(0, 0, 4, 0)
        ));
        
        ModernButton saveTitleBtn = new ModernButton("Save", false);
        saveTitleBtn.addActionListener(e -> {
            String newTitle = titleField.getText().trim();
            if (!newTitle.isEmpty() && cardDAO.editCard(card.getId(), newTitle, card.getDescription())) {
                card.setTitle(newTitle);
                setTitle("Card: " + newTitle);
                JOptionPane.showMessageDialog(this, "Title updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        JPanel titlePanel = new JPanel(new BorderLayout(8, 0));
        titlePanel.setOpaque(false);
        titlePanel.add(titleField, BorderLayout.CENTER);
        titlePanel.add(saveTitleBtn, BorderLayout.EAST);
        
        headerPanel.add(titlePanel, BorderLayout.CENTER);
        
        // Content split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(550);
        splitPane.setBorder(null);
        
        // Left panel - Details
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(248, 250, 252));
        
        // Description
        JLabel descLabel = new JLabel("Description");
        descLabel.setFont(new Font("Inter", Font.BOLD, 14));
        descLabel.setForeground(new Color(30, 41, 59));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea descArea = new JTextArea(card.getDescription() == null ? "" : card.getDescription(), 4, 30);
        descArea.setFont(new Font("Inter", Font.PLAIN, 13));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            new EmptyBorder(8, 8, 8, 8)
        ));
        
        ModernButton saveDescBtn = new ModernButton("Save Description", false);
        saveDescBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveDescBtn.addActionListener(e -> {
            if (cardDAO.editCard(card.getId(), card.getTitle(), descArea.getText().trim())) {
                card.setDescription(descArea.getText().trim());
                JOptionPane.showMessageDialog(this, "Description updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        leftPanel.add(descLabel);
        leftPanel.add(Box.createVerticalStrut(6));
        leftPanel.add(descArea);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(saveDescBtn);
        leftPanel.add(Box.createVerticalStrut(20));
        
        // Checklist
        JLabel checklistLabel = new JLabel("Checklist");
        checklistLabel.setFont(new Font("Inter", Font.BOLD, 14));
        checklistLabel.setForeground(new Color(30, 41, 59));
        checklistLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        checklistPanel = new JPanel();
        checklistPanel.setLayout(new BoxLayout(checklistPanel, BoxLayout.Y_AXIS));
        checklistPanel.setBackground(new Color(248, 250, 252));
        checklistPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        ModernButton addChecklistBtn = new ModernButton("+ Add Item", false);
        addChecklistBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addChecklistBtn.addActionListener(e -> addChecklistItem());
        
        leftPanel.add(checklistLabel);
        leftPanel.add(Box.createVerticalStrut(6));
        leftPanel.add(checklistPanel);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(addChecklistBtn);
        leftPanel.add(Box.createVerticalStrut(20));
        
        // Comments
        JLabel commentsLabel = new JLabel("Comments");
        commentsLabel.setFont(new Font("Inter", Font.BOLD, 14));
        commentsLabel.setForeground(new Color(30, 41, 59));
        commentsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        commentsPanel = new JPanel();
        commentsPanel.setLayout(new BoxLayout(commentsPanel, BoxLayout.Y_AXIS));
        commentsPanel.setBackground(new Color(248, 250, 252));
        commentsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JScrollPane commentsScroll = new JScrollPane(commentsPanel);
        commentsScroll.setBorder(null);
        commentsScroll.setBackground(new Color(248, 250, 252));
        commentsScroll.getViewport().setBackground(new Color(248, 250, 252));
        commentsScroll.setPreferredSize(new Dimension(0, 150));
        
        commentInput = new JTextArea(3, 30);
        commentInput.setFont(new Font("Inter", Font.PLAIN, 13));
        commentInput.setLineWrap(true);
        commentInput.setWrapStyleWord(true);
        commentInput.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            new EmptyBorder(8, 8, 8, 8)
        ));
        
        ModernButton postCommentBtn = new ModernButton("Post Comment", true);
        postCommentBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        postCommentBtn.addActionListener(e -> postComment());
        
        leftPanel.add(commentsLabel);
        leftPanel.add(Box.createVerticalStrut(6));
        leftPanel.add(commentsScroll);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(commentInput);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(postCommentBtn);
        
        // Right panel - Actions
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(new Color(248, 250, 252));
        rightPanel.setBorder(new EmptyBorder(0, 16, 0, 0));
        
        // Priority
        JLabel priorityLabel = new JLabel("Priority");
        priorityLabel.setFont(new Font("Inter", Font.BOLD, 13));
        priorityLabel.setForeground(new Color(30, 41, 59));
        priorityLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        String[] priorities = {"low", "medium", "high", "critical"};
        JComboBox<String> priorityBox = new JComboBox<>(priorities);
        priorityBox.setSelectedItem(card.getPriority());
        priorityBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        priorityBox.addActionListener(e -> {
            String pri = (String) priorityBox.getSelectedItem();
            cardDAO.setPriority(card.getId(), pri);
            card.setPriority(pri);
            notifDAO.logActivity(board.getId(), currentUser.getId(), "Set priority of card '" + card.getTitle() + "' to " + pri);
        });
        
        rightPanel.add(priorityLabel);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(priorityBox);
        rightPanel.add(Box.createVerticalStrut(16));
        
        // Due Date
        JLabel dueDateLabel = new JLabel("Due Date");
        dueDateLabel.setFont(new Font("Inter", Font.BOLD, 13));
        dueDateLabel.setForeground(new Color(30, 41, 59));
        dueDateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextField dueDateField = new JTextField(card.getDueDate() == null ? "" : card.getDueDate());
        dueDateField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        
        ModernButton setDueDateBtn = new ModernButton("Set Due Date", false);
        setDueDateBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        setDueDateBtn.addActionListener(e -> {
            String date = dueDateField.getText().trim();
            if (!date.isEmpty() && !date.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Please use YYYY-MM-DD format", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (cardDAO.setDueDate(card.getId(), date)) {
                card.setDueDate(date);
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Set due date for card '" + card.getTitle() + "' to " + date);
                JOptionPane.showMessageDialog(this, "Due date updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        rightPanel.add(dueDateLabel);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(dueDateField);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(setDueDateBtn);
        rightPanel.add(Box.createVerticalStrut(16));
        
        // Labels
        JLabel labelsLabel = new JLabel("Labels");
        labelsLabel.setFont(new Font("Inter", Font.BOLD, 13));
        labelsLabel.setForeground(new Color(30, 41, 59));
        labelsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextField labelsField = new JTextField(card.getLabels() == null ? "" : card.getLabels());
        labelsField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        
        ModernButton setLabelsBtn = new ModernButton("Set Labels", false);
        setLabelsBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        setLabelsBtn.addActionListener(e -> {
            if (cardDAO.setLabels(card.getId(), labelsField.getText().trim())) {
                card.setLabels(labelsField.getText().trim());
                JOptionPane.showMessageDialog(this, "Labels updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        rightPanel.add(labelsLabel);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(labelsField);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(setLabelsBtn);
        rightPanel.add(Box.createVerticalStrut(16));
        
        // Move Card
        JLabel moveLabel = new JLabel("Move to List");
        moveLabel.setFont(new Font("Inter", Font.BOLD, 13));
        moveLabel.setForeground(new Color(30, 41, 59));
        moveLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        List<TaskList> lists = listDAO.getListsForBoard(board.getId());
        JComboBox<TaskList> listBox = new JComboBox<>(lists.toArray(new TaskList[0]));
        listBox.setSelectedItem(currentList);
        listBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        
        ModernButton moveBtn = new ModernButton("Move Card", false);
        moveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        moveBtn.addActionListener(e -> {
            TaskList target = (TaskList) listBox.getSelectedItem();
            if (target != null && target.getId() != card.getListId()) {
                if (cardDAO.moveCard(card.getId(), target.getId())) {
                    card.setListId(target.getId());
                    notifDAO.logActivity(board.getId(), currentUser.getId(), "Moved card '" + card.getTitle() + "' to list '" + target.getName() + "'");
                    JOptionPane.showMessageDialog(this, "Card moved to '" + target.getName() + "'!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        rightPanel.add(moveLabel);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(listBox);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(moveBtn);
        rightPanel.add(Box.createVerticalStrut(16));
        
        // Assign Members
        JLabel assignLabel = new JLabel("Assign Members");
        assignLabel.setFont(new Font("Inter", Font.BOLD, 13));
        assignLabel.setForeground(new Color(30, 41, 59));
        assignLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        List<User> boardMembers = boardDAO.getBoardMembers(board.getId());
        List<User> assignedMembers = cardDAO.getAssignedMembers(card.getId());
        
        JPanel membersPanel = new JPanel();
        membersPanel.setLayout(new BoxLayout(membersPanel, BoxLayout.Y_AXIS));
        membersPanel.setBackground(new Color(248, 250, 252));
        membersPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        for (User user : boardMembers) {
            boolean isAssigned = assignedMembers.stream().anyMatch(u -> u.getId() == user.getId());
            JCheckBox cb = new JCheckBox(user.getFullName() + " (@" + user.getUsername() + ")", isAssigned);
            cb.setFont(new Font("Inter", Font.PLAIN, 12));
            cb.setBackground(new Color(248, 250, 252));
            cb.addActionListener(e -> {
                if (cb.isSelected()) {
                    cardDAO.assignMember(card.getId(), user.getId());
                    notifDAO.createNotification(user.getId(), "You were assigned to card: " + card.getTitle());
                } else {
                    cardDAO.unassignMember(card.getId(), user.getId());
                }
            });
            membersPanel.add(cb);
        }
        
        rightPanel.add(assignLabel);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(membersPanel);
        rightPanel.add(Box.createVerticalStrut(16));
        
        // Attachments
        JLabel attachmentsLabel = new JLabel("Attachments");
        attachmentsLabel.setFont(new Font("Inter", Font.BOLD, 13));
        attachmentsLabel.setForeground(new Color(30, 41, 59));
        attachmentsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        attachmentsPanel = new JPanel();
        attachmentsPanel.setLayout(new BoxLayout(attachmentsPanel, BoxLayout.Y_AXIS));
        attachmentsPanel.setBackground(new Color(248, 250, 252));
        attachmentsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JScrollPane attachmentsScroll = new JScrollPane(attachmentsPanel);
        attachmentsScroll.setBorder(null);
        attachmentsScroll.setBackground(new Color(248, 250, 252));
        attachmentsScroll.getViewport().setBackground(new Color(248, 250, 252));
        attachmentsScroll.setPreferredSize(new Dimension(0, 120));
        
        ModernButton uploadBtn = new ModernButton("📎 Upload File", false);
        uploadBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        uploadBtn.addActionListener(e -> uploadAttachment());
        
        rightPanel.add(attachmentsLabel);
        rightPanel.add(Box.createVerticalStrut(6));
        rightPanel.add(attachmentsScroll);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(uploadBtn);
        
        // Archive/Delete
        rightPanel.add(Box.createVerticalStrut(20));
        
        ModernButton archiveBtn = new ModernButton("📦 Archive Card", false);
        archiveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        archiveBtn.addActionListener(e -> {
            if (cardDAO.archiveCard(card.getId())) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Archived card: " + card.getTitle());
                JOptionPane.showMessageDialog(this, "Card archived!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
        });
        
        ModernButton deleteBtn = new ModernButton("🗑️ Delete Card", false);
        deleteBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        deleteBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Delete this card? This cannot be undone.", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION && cardDAO.deleteCard(card.getId())) {
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Deleted card: " + card.getTitle());
                JOptionPane.showMessageDialog(this, "Card deleted!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
        });
        
        rightPanel.add(archiveBtn);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(deleteBtn);
        
        splitPane.setLeftComponent(new JScrollPane(leftPanel));
        splitPane.setRightComponent(new JScrollPane(rightPanel));
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void refreshChecklist() {
        checklistPanel.removeAll();
        List<ChecklistItem> items = cardDAO.getChecklistItems(card.getId());
        
        int total = items.size();
        long completed = items.stream().filter(ChecklistItem::isComplete).count();
        
        if (total > 0) {
            JProgressBar progressBar = new JProgressBar(0, total);
            progressBar.setValue((int) completed);
            progressBar.setString(completed + "/" + total + " completed");
            progressBar.setStringPainted(true);
            progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
            progressBar.setForeground(new Color(34, 197, 94));
            checklistPanel.add(progressBar);
            checklistPanel.add(Box.createVerticalStrut(8));
        }
        
        for (ChecklistItem item : items) {
            JPanel itemPanel = new JPanel(new BorderLayout(8, 0));
            itemPanel.setBackground(new Color(248, 250, 252));
            itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            
            JCheckBox checkBox = new JCheckBox(item.getDescription(), item.isComplete());
            checkBox.setFont(new Font("Inter", Font.PLAIN, 12));
            checkBox.setBackground(new Color(248, 250, 252));
            checkBox.addActionListener(e -> {
                cardDAO.setChecklistItemComplete(item.getId(), checkBox.isSelected());
                refreshChecklist();
            });
            
            JButton deleteBtn = new JButton("✕");
            deleteBtn.setFont(new Font("Inter", Font.PLAIN, 10));
            deleteBtn.setBorderPainted(false);
            deleteBtn.setContentAreaFilled(false);
            deleteBtn.setForeground(Color.RED);
            deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            deleteBtn.addActionListener(e -> {
                cardDAO.deleteChecklistItem(item.getId());
                refreshChecklist();
            });
            
            itemPanel.add(checkBox, BorderLayout.CENTER);
            itemPanel.add(deleteBtn, BorderLayout.EAST);
            checklistPanel.add(itemPanel);
        }
        
        checklistPanel.revalidate();
        checklistPanel.repaint();
    }
    
    private void addChecklistItem() {
        String description = JOptionPane.showInputDialog(this, "Enter checklist item:", "Add Item", JOptionPane.PLAIN_MESSAGE);
        if (description != null && !description.trim().isEmpty()) {
            cardDAO.addChecklistItem(card.getId(), description.trim());
            refreshChecklist();
        }
    }
    
    private void refreshComments() {
        commentsPanel.removeAll();
        List<Comment> comments = cardDAO.getComments(card.getId());
        
        for (Comment comment : comments) {
            JPanel commentPanel = new JPanel(new BorderLayout(8, 4));
            commentPanel.setBackground(Color.WHITE);
            commentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(10, 10, 10, 10)
            ));
            commentPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
            
            JLabel headerLabel = new JLabel("<html><b>" + comment.getFullName() + "</b> <font color='#64748b'>@" + comment.getUsername() + "</font> • " + comment.getCreatedAt() + "</html>");
            headerLabel.setFont(new Font("Inter", Font.PLAIN, 11));
            
            JLabel contentLabel = new JLabel("<html>" + comment.getContent().replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>") + "</html>");
            contentLabel.setFont(new Font("Inter", Font.PLAIN, 12));
            
            commentPanel.add(headerLabel, BorderLayout.NORTH);
            commentPanel.add(contentLabel, BorderLayout.CENTER);
            
            if (comment.getUserId() == currentUser.getId()) {
                JButton deleteBtn = new JButton("✕");
                deleteBtn.setFont(new Font("Inter", Font.PLAIN, 10));
                deleteBtn.setBorderPainted(false);
                deleteBtn.setContentAreaFilled(false);
                deleteBtn.setForeground(Color.RED);
                deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                deleteBtn.addActionListener(e -> {
                    cardDAO.deleteComment(comment.getId(), currentUser.getId());
                    refreshComments();
                });
                commentPanel.add(deleteBtn, BorderLayout.EAST);
            }
            
            commentsPanel.add(commentPanel);
            commentsPanel.add(Box.createVerticalStrut(8));
        }
        
        commentsPanel.revalidate();
        commentsPanel.repaint();
    }
    
    private void postComment() {
        String content = commentInput.getText().trim();
        if (content.isEmpty()) return;
        
        if (cardDAO.addComment(card.getId(), currentUser.getId(), content) != null) {
            notifDAO.processMentions(content, currentUser.getId(), card.getTitle());
            notifDAO.logActivity(board.getId(), currentUser.getId(), "Commented on card: " + card.getTitle());
            commentInput.setText("");
            refreshComments();
        }
    }
    
    private void refreshAttachments() {
        attachmentsPanel.removeAll();
        List<Attachment> attachments = cardDAO.getAttachments(card.getId());
        
        for (Attachment att : attachments) {
            JPanel attPanel = new JPanel(new BorderLayout(8, 0));
            attPanel.setBackground(new Color(248, 250, 252));
            attPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            
            JButton downloadBtn = new JButton("📎 " + att.getFileName() + " (" + att.getFormattedSize() + ")");
            downloadBtn.setFont(new Font("Inter", Font.PLAIN, 11));
            downloadBtn.setBorderPainted(false);
            downloadBtn.setContentAreaFilled(false);
            downloadBtn.setForeground(new Color(79, 70, 229));
            downloadBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            downloadBtn.addActionListener(e -> downloadAttachment(att));
            
            JButton deleteBtn = new JButton("✕");
            deleteBtn.setFont(new Font("Inter", Font.PLAIN, 10));
            deleteBtn.setBorderPainted(false);
            deleteBtn.setContentAreaFilled(false);
            deleteBtn.setForeground(Color.RED);
            deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            deleteBtn.addActionListener(e -> {
                cardDAO.deleteAttachment(att.getId());
                new File(att.getFilePath()).delete();
                refreshAttachments();
            });
            
            attPanel.add(downloadBtn, BorderLayout.CENTER);
            attPanel.add(deleteBtn, BorderLayout.EAST);
            attachmentsPanel.add(attPanel);
        }
        
        attachmentsPanel.revalidate();
        attachmentsPanel.repaint();
    }
    
    private void uploadAttachment() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File src = chooser.getSelectedFile();
            File destDir = new File("wave_attachments/card_" + card.getId());
            destDir.mkdirs();
            File dest = new File(destDir, src.getName());
            
            try {
                Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                cardDAO.saveAttachment(card.getId(), currentUser.getId(), src.getName(), dest.getAbsolutePath(), src.length());
                notifDAO.logActivity(board.getId(), currentUser.getId(), "Uploaded attachment to card: " + card.getTitle());
                refreshAttachments();
                JOptionPane.showMessageDialog(this, "File uploaded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Upload failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void downloadAttachment(Attachment att) {
        File src = new File(att.getFilePath());
        if (!src.exists()) {
            JOptionPane.showMessageDialog(this, "File not found", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(att.getFileName()));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File dest = chooser.getSelectedFile();
            try {
                Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                JOptionPane.showMessageDialog(this, "File saved to:\n" + dest.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Download failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}