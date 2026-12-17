package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;

import static ui.Retro.*;


/** A segmented amber gauge, like the "LOADING SYSTEM" bars of a ship's computer. */
public class RetroProgressBarUI extends BasicProgressBarUI {
    private static final int BLOCK = 6, GAP = 2;

    public static ComponentUI createUI(JComponent c) {
        return new RetroProgressBarUI();
    }

    @Override
    protected void paintDeterminate(Graphics g, JComponent c) {
        Insets in = progressBar.getInsets();
        int w = progressBar.getWidth() - in.left - in.right - 4;
        int h = progressBar.getHeight() - in.top - in.bottom - 4;
        trough(g, in, w, h);
        blocks(g, in.left + 2, in.top + 2, getAmountFull(in, w, h), h, AMBER);
    }

    @Override
    protected void paintIndeterminate(Graphics g, JComponent c) {
        Insets in = progressBar.getInsets();
        int w = progressBar.getWidth() - in.left - in.right - 4;
        int h = progressBar.getHeight() - in.top - in.bottom - 4;
        trough(g, in, w, h);
        Rectangle box = getBox(null);
        if (box == null) return;
        Shape clip = g.getClip();
        g.clipRect(in.left + 2, in.top + 2, w, h);
        int start = box.x - box.x % (BLOCK + GAP);
        blocks(g, start, in.top + 2, box.width, h, AMBER);
        g.setClip(clip);
    }

    private void trough(Graphics g, Insets in, int w, int h) {
        g.setColor(FIELD);
        g.fillRect(in.left, in.top, w + 4, h + 4);
        blocks(g, in.left + 2, in.top + 2, w, h, LINE_FAINT);
    }

    private void blocks(Graphics g, int x, int y, int width, int h, Color color) {
        g.setColor(color);
        for (int i = 0; i < width; i += BLOCK + GAP) {
            g.fillRect(x + i, y, Math.min(BLOCK, width - i), h);
        }
    }
}
