package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

import static ui.Retro.*;


/** Drop-down lists: a dark field with a chevron, opening onto an amber-framed list. */
public class RetroComboBoxUI extends BasicComboBoxUI {
    public static ComponentUI createUI(JComponent c) {
        return new RetroComboBoxUI();
    }

    @Override
    protected JButton createArrowButton() {
        return new ArrowButton(SwingConstants.SOUTH, 18);
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        g.setColor(FIELD);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        hasFocus = comboBox.hasFocus();
        Rectangle r = rectangleForCurrentValue();
        paintCurrentValueBackground(g, r, false);
        paintCurrentValue(g, r, false);
        if (arrowButton != null) {
            g.setColor(LINE);
            int x = arrowButton.getX() - 1;
            g.drawLine(x, 3, x, c.getHeight() - 4);
        }
    }
}
