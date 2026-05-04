// views/ModernPasswordField.java
package views;

import javax.swing.*;
import java.awt.*;

public class ModernPasswordField extends JPasswordField {
    private Color borderColor = new Color(203, 213, 225);
    private Color focusColor = new Color(79, 70, 229);
    
    public ModernPasswordField() {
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
}