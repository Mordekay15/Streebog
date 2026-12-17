package ui;

import javax.swing.*;
import java.awt.*;

import static ui.Retro.*;


/** The small chevron button used by scroll bars and drop-down lists. */
public class ArrowButton extends JButton {
    private final int direction;
    private final int size;

    public ArrowButton(int direction, int size) {
        this.direction = direction;
        this.size = size;
        setFocusable(false);
        setFocusPainted(false);
        setRequestFocusEnabled(false);
        setBorder(BorderFactory.createEmptyBorder());
        setContentAreaFilled(false);
        setRolloverEnabled(true);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(size, size);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = smooth(g.create());
        if (getModel().isRollover() && isEnabled()) {
            g2.setColor(GLOW);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.setColor(!isEnabled() ? DISABLED : getModel().isPressed() ? AMBER_BRIGHT : AMBER);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        float cx = getWidth() / 2f, cy = getHeight() / 2f, s = 3f;
        switch (direction) {
            case SwingConstants.NORTH -> poly(g2, cx - s, cy + s / 2, cx, cy - s / 2, cx + s, cy + s / 2);
            case SwingConstants.SOUTH -> poly(g2, cx - s, cy - s / 2, cx, cy + s / 2, cx + s, cy - s / 2);
            case SwingConstants.WEST -> poly(g2, cx + s / 2, cy - s, cx - s / 2, cy, cx + s / 2, cy + s);
            default -> poly(g2, cx - s / 2, cy - s, cx + s / 2, cy, cx - s / 2, cy + s);
        }
        g2.dispose();
    }

    private static void poly(Graphics2D g, float x1, float y1, float x2, float y2, float x3, float y3) {
        java.awt.geom.Path2D.Float p = new java.awt.geom.Path2D.Float();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        p.lineTo(x3, y3);
        g.draw(p);
    }
}
