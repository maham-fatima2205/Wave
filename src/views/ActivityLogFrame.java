// views/ActivityLogFrame.java
package views;

import dao.NotificationDAO;
import models.ActivityLog;
import models.Board;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ActivityLogFrame extends JFrame {
    private final Board board;
    private final NotificationDAO notifDAO = new NotificationDAO();
    
    public ActivityLogFrame(JFrame parent, Board board) {
        this.board = board;
        setTitle("Activity Log - " + board.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(parent);
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));
        mainPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        JLabel titleLabel = new JLabel("Activity Log - " + board.getName());
        titleLabel.setFont(new Font("Inter", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 41, 59));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        String[] columns = {"User", "Action", "Timestamp"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        
        List<ActivityLog> logs = notifDAO.getActivityLog(board.getId(), 200);
        for (ActivityLog log : logs) {
            model.addRow(new Object[]{
                log.getFullName() + " (@" + log.getUsername() + ")",
                log.getAction(),
                log.getCreatedAt()
            });
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Inter", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.getTableHeader().setFont(new Font("Inter", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(new Color(30, 41, 59));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true));
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
}