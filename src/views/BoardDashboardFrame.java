// views/BoardDashboardFrame.java
package views;

import dao.CardDAO;
import dao.ListDAO;
import models.Board;
import models.Card;
import models.TaskList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BoardDashboardFrame extends JFrame {
    private final Board board;
    private final CardDAO cardDAO = new CardDAO();
    private final ListDAO listDAO = new ListDAO();
    
    public BoardDashboardFrame(JFrame parent, Board board) {
        this.board = board;
        setTitle("WAVE - Dashboard: " + board.getName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(parent);
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 250, 252));
        mainPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        
        JLabel titleLabel = new JLabel("Dashboard - " + board.getName());
        titleLabel.setFont(new Font("Inter", Font.BOLD, 24));
        titleLabel.setForeground(new Color(30, 41, 59));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        List<Card> allCards = cardDAO.getAllCardsForBoard(board.getId());
        List<TaskList> allLists = listDAO.getListsForBoard(board.getId());
        
        int totalCards = (int) allCards.stream().filter(c -> !c.isArchived()).count();
        int archivedCards = (int) allCards.stream().filter(Card::isArchived).count();
        
        LocalDate today = LocalDate.now();
        int overdue = (int) allCards.stream()
            .filter(c -> !c.isArchived() && c.getDueDate() != null && !c.getDueDate().isEmpty())
            .filter(c -> {
                try { return LocalDate.parse(c.getDueDate()).isBefore(today); }
                catch (Exception e) { return false; }
            })
            .count();
        
        Map<String, Long> byPriority = allCards.stream()
            .filter(c -> !c.isArchived())
            .collect(Collectors.groupingBy(
                c -> c.getPriority() == null ? "medium" : c.getPriority(),
                Collectors.counting()
            ));
        
        // Stats Grid
        JPanel statsGrid = new JPanel(new GridLayout(2, 4, 16, 16));
        statsGrid.setBackground(new Color(248, 250, 252));
        statsGrid.setBorder(new EmptyBorder(0, 0, 24, 0));
        
        statsGrid.add(createStatCard("Total Cards", String.valueOf(totalCards), "📋", new Color(79, 70, 229)));
        statsGrid.add(createStatCard("Lists", String.valueOf(allLists.size()), "📁", new Color(59, 130, 246)));
        statsGrid.add(createStatCard("Archived", String.valueOf(archivedCards), "🗄️", new Color(100, 116, 139)));
        statsGrid.add(createStatCard("Overdue", String.valueOf(overdue), "⚠️", new Color(239, 68, 68)));
        statsGrid.add(createStatCard("Low Priority", String.valueOf(byPriority.getOrDefault("low", 0L)), "🟢", new Color(34, 197, 94)));
        statsGrid.add(createStatCard("Medium Priority", String.valueOf(byPriority.getOrDefault("medium", 0L)), "🔵", new Color(59, 130, 246)));
        statsGrid.add(createStatCard("High Priority", String.valueOf(byPriority.getOrDefault("high", 0L)), "🟠", new Color(249, 115, 22)));
        statsGrid.add(createStatCard("Critical", String.valueOf(byPriority.getOrDefault("critical", 0L)), "🔴", new Color(239, 68, 68)));
        
        // Cards per list section
        JPanel listSection = new JPanel();
        listSection.setLayout(new BoxLayout(listSection, BoxLayout.Y_AXIS));
        listSection.setBackground(new Color(248, 250, 252));
        
        JLabel listLabel = new JLabel("Cards per List");
        listLabel.setFont(new Font("Inter", Font.BOLD, 16));
        listLabel.setForeground(new Color(30, 41, 59));
        listLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        listSection.add(listLabel);
        listSection.add(Box.createVerticalStrut(12));
        
        for (TaskList list : allLists) {
            long count = allCards.stream()
                .filter(c -> c.getListId() == list.getId() && !c.isArchived())
                .count();
            
            JPanel rowPanel = new JPanel(new BorderLayout(12, 0));
            rowPanel.setBackground(new Color(248, 250, 252));
            rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            
            JLabel nameLabel = new JLabel(list.getName());
            nameLabel.setFont(new Font("Inter", Font.PLAIN, 13));
            nameLabel.setForeground(new Color(51, 65, 85));
            
            JProgressBar progressBar = new JProgressBar(0, Math.max(totalCards, 1));
            progressBar.setValue((int) count);
            progressBar.setString(count + " cards");
            progressBar.setStringPainted(true);
            progressBar.setForeground(new Color(79, 70, 229));
            
            rowPanel.add(nameLabel, BorderLayout.WEST);
            rowPanel.add(progressBar, BorderLayout.CENTER);
            
            listSection.add(rowPanel);
            listSection.add(Box.createVerticalStrut(8));
        }
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(statsGrid, BorderLayout.CENTER);
        mainPanel.add(listSection, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createStatCard(String label, String value, String icon, Color color) {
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
        valueLabel.setFont(new Font("Inter", Font.BOLD, 28));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(new Font("Inter", Font.PLAIN, 12));
        labelLabel.setForeground(new Color(100, 116, 139));
        labelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(iconLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(labelLabel);
        
        return card;
    }
}