// views/ModernTextField.java
package views;

import javax.swing.*;
import java.awt.*;

public class ModernTextField extends JTextField {
    private String placeholder;
    private Color borderColor = new Color(203, 213, 225);
    private Color focusColor = new Color(79, 70, 229);
    
    public ModernTextField(String placeholder) {
        this.placeholder = placeholder;
        setupUI();
    }
    
    private void setupUI() {
        setFont(new Font("Inter", Font.PLAIN, 14));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        setBackground(Color.WHITE);
        
        addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(focusColor, 2, true),
                    BorderFactory.createEmptyBorder(9, 11, 9, 11)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(borderColor, 1, true),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));
            }
        });
    }
    
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && placeholder != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(148, 163, 184));
            g2.setFont(new Font("Inter", Font.PLAIN, 14));
            g2.drawString(placeholder, 12, getHeight() / 2 + 5);
            g2.dispose();
        }
    }
}