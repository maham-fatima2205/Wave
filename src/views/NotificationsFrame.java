// views/NotificationsFrame.java
package views;

import dao.NotificationDAO;
import models.Notification;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class NotificationsFrame extends JFrame {
    private final int userId;
    private final NotificationDAO notifDAO = new NotificationDAO();
    private DefaultTableModel model;
    
    public NotificationsFrame(JFrame parent, int userId) {
        this.userId = userId;
        setTitle("WAVE - Notifications");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 450);
        setLocationRelativeTo(parent);
        initComponents();
        loadNotifications();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));
        mainPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 250, 252));
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Notifications");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 24));
        titleLabel.setForeground(new Color(30, 41, 59));
        
        ModernButton markAllBtn = new ModernButton("Mark All Read", false);
        markAllBtn.addActionListener(e -> {
            notifDAO.markAllRead(userId);
            loadNotifications();
        });
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(markAllBtn, BorderLayout.EAST);
        
        // Table
        String[] columns = {"Status", "Message", "Time"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        
        JTable table = new JTable(model);
        table.setFont(new Font("Inter", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.getTableHeader().setFont(new Font("Inter", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(2).setMaxWidth(150);
        
        // Custom renderer for unread status
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                String status = (String) model.getValueAt(row, 0);
                if (!isSelected && "Unread".equals(status)) {
                    c.setBackground(new Color(238, 242, 255));
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (!isSelected) {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });
        
        // Mark as read on click
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    // Reload to refresh status
                    loadNotifications();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true));
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void loadNotifications() {
        model.setRowCount(0);
        List<Notification> notifications = notifDAO.getNotificationsForUser(userId);
        
        for (Notification n : notifications) {
            model.addRow(new Object[]{
                n.isRead() ? "Read" : "Unread",
                n.getMessage(),
                n.getCreatedAt()
            });
            if (!n.isRead()) {
                notifDAO.markRead(n.getId());
            }
        }
    }
}