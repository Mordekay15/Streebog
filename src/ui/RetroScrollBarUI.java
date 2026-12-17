package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

import static ui.Retro.*;


/** Slim HUD scroll bars: a dotted rail, an outlined thumb with grip lines, chevron buttons. */
public class RetroScrollBarUI extends BasicScrollBarUI {
    public static ComponentUI createUI(JComponent c) {
        return new RetroScrollBarUI();
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return new ArrowButton(orientation, 12);
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return new ArrowButton(orientation, 12);
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        g.setColor(SCREEN);
        g.fillRect(r.x, r.y, r.width, r.height);
        g.setColor(LINE_FAINT);
        boolean vertical = scrollbar.getOrientation() == JScrollBar.VERTICAL;
        if (vertical) {
            int x = r.x + r.width / 2;
            for (int y = r.y; y < r.y + r.height; y += 3) g.drawLine(x, y, x, y);
        } else {
            int y = r.y + r.height / 2;
            for (int x = r.x; x < r.x + r.width; x += 3) g.drawLine(x, y, x, y);
        }
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) return;
        boolean hot = isThumbRollover() || isDragging;
        int x = r.x + 2, y = r.y + 1, w = r.width - 4, h = r.height - 2;
        if (scrollbar.getOrientation() == JScrollBar.HORIZONTAL) {
            x = r.x + 1; y = r.y + 2; w = r.width - 2; h = r.height - 4;
        }
        g.setColor(hot ? GLOW : alpha(AMBER, 28));
        g.fillRect(x, y, w, h);
        g.setColor(hot ? AMBER : LINE);
        g.drawRect(x, y, w - 1, h - 1);
        g.setColor(hot ? AMBER_BRIGHT : AMBER);
        int cx = x + w / 2, cy = y + h / 2;
        for (int i = -2; i <= 2; i += 2) {
            if (scrollbar.getOrientation() == JScrollBar.VERTICAL) g.drawLine(cx - 2, cy + i, cx + 2, cy + i);
            else g.drawLine(cx + i, cy - 2, cx + i, cy + 2);
        }
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return new Dimension(10, 16);
    }
}
