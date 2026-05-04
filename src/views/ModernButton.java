// views/ModernButton.java
package views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernButton extends JButton {
    private Color bgColor;
    private Color hoverColor;
    private Color pressedColor;
    private int cornerRadius = 8;
    private boolean isPrimary;
    
    public ModernButton(String text, boolean primary) {
        super(text);
        this.isPrimary = primary;
        initColors();
        setupUI();
    }
    
    private void initColors() {
        if (isPrimary) {
            bgColor = new Color(79, 70, 229);
            hoverColor = new Color(99, 102, 241);
            pressedColor = new Color(67, 56, 202);
        } else {
            bgColor = Color.WHITE;
            hoverColor = new Color(248, 250, 252);
            pressedColor = new Color(241, 245, 249);
        }
    }
    
    private void setupUI() {
        setFont(new Font("Inter", Font.BOLD, 13));
        setForeground(isPrimary ? Color.WHITE : new Color(51, 65, 85));
        setBackground(bgColor);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setContentAreaFilled(false);
        
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { setBackground(hoverColor); repaint(); }
            public void mouseExited(MouseEvent e) { setBackground(bgColor); repaint(); }
            public void mousePressed(MouseEvent e) { setBackground(pressedColor); repaint(); }
            public void mouseReleased(MouseEvent e) { setBackground(hoverColor); repaint(); }
        });
    }
    
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        if (!isPrimary) {
            g2.setColor(new Color(203, 213, 225));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}