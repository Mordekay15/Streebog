package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicDesktopPaneUI;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

import static ui.Retro.*;


/**
 * The desktop behind the windows: a dark navigation screen with a dot grid, a wireframe
 * floor running to the horizon, a striped planet with a ring, and instrument labels in
 * the corners. Drawn once per size and cached, so dragging windows stays smooth.
 */
public class HudDesktopUI extends BasicDesktopPaneUI {
    private BufferedImage cache;

    public static ComponentUI createUI(JComponent c) {
        return new HudDesktopUI();
    }

    @Override
    public void update(Graphics g, JComponent c) {
        paint(g, c);
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        int w = c.getWidth(), h = c.getHeight();
        if (w <= 0 || h <= 0) return;
        if (cache == null || cache.getWidth() != w || cache.getHeight() != h) {
            cache = render(w, h);
        }
        g.drawImage(cache, 0, 0, null);
    }

    private static BufferedImage render(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = smooth(img.createGraphics());
        g.setColor(BG);
        g.fillRect(0, 0, w, h);

        int horizon = (int) (h * 0.64);
        int cx = w / 2;

        // dot grid in the sky
        g.setColor(LINE_FAINT);
        for (int y = 24; y < horizon - 8; y += 24) {
            for (int x = 24; x < w; x += 24) {
                g.fillRect(x, y, 1, 1);
            }
        }

        // the planet: a striped half-disc sitting on the horizon, with a thin ring
        int r = (int) (Math.min(w, h) * 0.17);
        Shape oldClip = g.getClip();
        g.clipRect(0, 0, w, horizon);
        Ellipse2D disc = new Ellipse2D.Double(cx - r, horizon - r, 2 * r, 2 * r);
        g.setColor(alpha(AMBER, 14));
        g.fill(disc);
        Shape clip = g.getClip();
        g.clip(disc);
        g.setColor(alpha(AMBER, 34));
        for (int y = horizon - r, gap = 9; y < horizon; y += gap, gap = Math.max(3, gap - 1)) {
            g.fillRect(cx - r, y, 2 * r, Math.max(1, (y - (horizon - r)) / 14));
        }
        g.setClip(clip);
        g.setColor(alpha(AMBER, 90));
        g.draw(disc);
        g.setClip(oldClip);
        g.setColor(alpha(AMBER, 60));
        g.draw(new Ellipse2D.Double(cx - r * 1.7, horizon - r * 0.55, r * 3.4, r * 0.5));

        // wireframe floor
        g.setColor(alpha(AMBER, 110));
        g.drawLine(0, horizon, w, horizon);
        int floor = h - horizon;
        for (int k = 1; k <= 14; k++) {
            double t = k / 14.0;
            int y = horizon + (int) (floor * t * t);
            g.setColor(alpha(AMBER, (int) (20 + 70 * t)));
            g.drawLine(0, y, w, y);
        }
        int step = Math.max(40, w / 16);
        for (int i = -40; i <= 40; i++) {
            int xb = cx + i * step;
            g.setPaint(new GradientPaint(cx, horizon, alpha(AMBER, 10), cx, h, alpha(AMBER, 80)));
            g.drawLine(cx + i * 6, horizon, xb, h);
        }

        // instrument labels in the corners
        g.setFont(font(Font.PLAIN, 10));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(DIM);
        g.drawString("LITORER // GOST CRYPTO LAB", 16, 24);
        g.drawString("R 34.12-2015  ·  R 34.11-2012", 16, 38);
        String sys = "SYSTEM ONLINE";
        g.drawString(sys, w - 16 - fm.stringWidth(sys) - 30, 24);
        g.setColor(AMBER);
        for (int i = 0; i < 3; i++) g.fillRect(w - 40 + i * 8, 17, 5, 7);
        g.setColor(DIM);
        String modes = "KUZNYECHIK  ·  MAGMA  ·  STREEBOG";
        g.drawString(modes, w - 16 - fm.stringWidth(modes), h - 14);
        g.drawString("GRID 24  /  SECTOR 07", 16, h - 14);
        Hud.ticks(g, 16, 46, 180, 6, LINE);
        Hud.brackets(g, 6, 6, w - 12, h - 12, 22, 1, LINE);
        g.dispose();
        return img;
    }
}
