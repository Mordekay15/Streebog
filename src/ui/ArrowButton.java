package ui;

import javax.swing.*;
import java.awt.*;

import static ui.Retro.*;


/** The small raised button with a black triangle used by scroll bars and drop-down lists. */
public class ArrowButton extends JButton {
    private final int direction;

    public ArrowButton(int direction) {
        this.direction = direction;
        setFocusable(false);
        setFocusPainted(false);
        setRequestFocusEnabled(false);
        setBackground(FACE);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(16, 16);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        boolean pressed = getModel().isArmed() && getModel().isPressed();
        int cx = getWidth() / 2 + (pressed ? 1 : 0);
        int cy = getHeight() / 2 + (pressed ? 1 : 0);
        if (isEnabled()) {
            triangle(g, cx, cy, DARK);
        } else {
            triangle(g, cx + 1, cy + 1, HIGHLIGHT);
            triangle(g, cx, cy, SHADOW);
        }
    }

    private void triangle(Graphics g, int cx, int cy, Color color) {
        g.setColor(color);
        for (int i = 0; i < 4; i++) {
            switch (direction) {
                case SwingConstants.NORTH -> g.drawLine(cx - i, cy - 2 + i, cx + i, cy - 2 + i);
                case SwingConstants.SOUTH -> g.drawLine(cx - 3 + i, cy - 1 + i, cx + 3 - i, cy - 1 + i);
                case SwingConstants.WEST -> g.drawLine(cx - 2 + i, cy - i, cx - 2 + i, cy + i);
                default -> g.drawLine(cx - 1 + i, cy - 3 + i, cx - 1 + i, cy + 3 - i);
            }
        }
    }
}
