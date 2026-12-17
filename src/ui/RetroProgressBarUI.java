package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;

import static ui.Retro.*;


/** The Windows 95/98 progress bar: navy blocks in a sunken trough. */
public class RetroProgressBarUI extends BasicProgressBarUI {
    private static final int BLOCK = 8, GAP = 2;

    public static ComponentUI createUI(JComponent c) {
        return new RetroProgressBarUI();
    }

    @Override
    protected void paintDeterminate(Graphics g, JComponent c) {
        Insets in = progressBar.getInsets();
        int w = progressBar.getWidth() - in.left - in.right - 2;
        int h = progressBar.getHeight() - in.top - in.bottom - 2;
        int filled = getAmountFull(in, w, h);
        blocks(g, in.left + 1, in.top + 1, filled, h);
    }

    @Override
    protected void paintIndeterminate(Graphics g, JComponent c) {
        Insets in = progressBar.getInsets();
        Rectangle box = getBox(null);
        if (box == null) return;
        int h = progressBar.getHeight() - in.top - in.bottom - 2;
        Shape clip = g.getClip();
        g.clipRect(in.left + 1, in.top + 1, progressBar.getWidth() - in.left - in.right - 2, h);
        int start = box.x - box.x % (BLOCK + GAP);
        blocks(g, start, in.top + 1, box.width, h);
        g.setClip(clip);
    }

    private void blocks(Graphics g, int x, int y, int width, int h) {
        g.setColor(NAVY);
        for (int i = 0; i + BLOCK <= width + BLOCK - 1; i += BLOCK + GAP) {
            g.fillRect(x + i, y + 1, Math.min(BLOCK, width - i), h - 2);
        }
    }
}
