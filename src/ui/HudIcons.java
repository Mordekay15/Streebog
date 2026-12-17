package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

import static ui.Retro.*;


/**
 * Wireframe icons, drawn as thin glowing lines on a 16-unit grid so they stay sharp at any
 * size and need no image files. {@code get(icon, 2)} gives the 32-pixel version.
 */
public enum HudIcons {
    NEW, TEXT, BINARY, IMAGE, OPEN, SAVE, LOCK, UNLOCK, HASH, SIGN, MONITOR, HELP, KEY, HOURGLASS,
    WARNING, ERROR, INFO;

    public static Icon get(HudIcons icon) {
        return get(icon, 1);
    }

    public static Icon get(HudIcons icon, int scale) {
        return new Glyph(icon, 16 * scale, null);
    }

    public static Icon get(HudIcons icon, int scale, Color color) {
        return new Glyph(icon, 16 * scale, color);
    }

    /** The icon on a dark tile, for the window and the task bar. */
    public static Image image(HudIcons icon, int scale) {
        int size = 16 * scale;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = smooth(img.createGraphics());
        g.setColor(BG);
        g.fillRect(0, 0, size, size);
        g.setColor(AMBER);
        g.drawRect(0, 0, size - 1, size - 1);
        new Glyph(icon, size, AMBER).paintIcon(null, g, 0, 0);
        g.dispose();
        return img;
    }


    private record Glyph(HudIcons icon, int size, Color color) implements Icon {
        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Color ink = color;
            if (ink == null) {
                if (c != null && !c.isEnabled()) ink = DISABLED;
                else if (c instanceof JMenuItem item && item.isArmed()) ink = BG;
                else ink = AMBER;
            }
            Graphics2D g2 = smooth(g.create());
            g2.translate(x, y);
            float s = size / 16f;
            g2.scale(s, s);
            g2.setStroke(new BasicStroke((1f + size / 32f) / s, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2, icon, ink);
            g2.dispose();
        }
    }

    private static void draw(Graphics2D g, HudIcons icon, Color ink) {
        Color fill = alpha(ink, 34);
        switch (icon) {
            case NEW -> {
                page(g, ink, fill);
                line(g, 8, 7, 8, 12);
                line(g, 5.5, 9.5, 10.5, 9.5);
            }
            case TEXT -> {
                page(g, ink, fill);
                line(g, 5, 7, 11, 7);
                line(g, 5, 9.5, 11, 9.5);
                line(g, 5, 12, 9, 12);
            }
            case BINARY -> {
                page(g, ink, fill);
                g.draw(new RoundRectangle2D.Double(5, 7, 2.6, 5, 1.6, 1.6));
                line(g, 10, 7, 10, 12);
                line(g, 9, 8, 10, 7);
            }
            case IMAGE -> {
                shape(g, new Rectangle2D.Double(1.5, 3, 13, 10), ink, fill);
                Path2D p = new Path2D.Double();
                p.moveTo(3, 11);
                p.lineTo(6, 7.5);
                p.lineTo(8.5, 10);
                p.lineTo(10.5, 8);
                p.lineTo(13, 11);
                g.draw(p);
                g.draw(new Ellipse2D.Double(10, 4.8, 2.2, 2.2));
            }
            case OPEN -> {
                Path2D back = new Path2D.Double();
                back.moveTo(1.5, 13);
                back.lineTo(1.5, 3.5);
                back.lineTo(6, 3.5);
                back.lineTo(7.5, 5);
                back.lineTo(13, 5);
                back.lineTo(13, 7.5);
                g.draw(back);
                Path2D flap = new Path2D.Double();
                flap.moveTo(1.5, 13);
                flap.lineTo(4, 7.5);
                flap.lineTo(15, 7.5);
                flap.lineTo(12.5, 13);
                flap.closePath();
                shape(g, flap, ink, fill);
            }
            case SAVE -> {
                Path2D p = new Path2D.Double();
                p.moveTo(2, 2);
                p.lineTo(11.5, 2);
                p.lineTo(14, 4.5);
                p.lineTo(14, 14);
                p.lineTo(2, 14);
                p.closePath();
                shape(g, p, ink, fill);
                g.draw(new Rectangle2D.Double(5, 2, 5.5, 3.8));
                g.draw(new Rectangle2D.Double(4.5, 8.8, 7, 5.2));
                line(g, 6.5, 11, 9.5, 11);
            }
            case LOCK, UNLOCK -> {
                shape(g, new RoundRectangle2D.Double(3, 7, 10, 7.5, 1.5, 1.5), ink, fill);
                if (icon == LOCK) {
                    g.draw(new Arc2D.Double(5, 2, 6, 6, 0, 180, Arc2D.OPEN));
                    line(g, 5, 5, 5, 7);
                    line(g, 11, 5, 11, 7);
                } else {
                    g.draw(new Arc2D.Double(8, 1.2, 6, 6, 0, 180, Arc2D.OPEN));
                    line(g, 14, 4.2, 14, 6);
                    line(g, 8, 4.2, 8, 7);
                }
                line(g, 8, 9.8, 8, 11.8);
            }
            case HASH -> {
                line(g, 6.3, 2, 5, 14);
                line(g, 11, 2, 9.7, 14);
                line(g, 2.5, 6, 14, 6);
                line(g, 2, 10.5, 13.5, 10.5);
            }
            case SIGN -> {
                Path2D pen = new Path2D.Double();
                pen.moveTo(11, 1.8);
                pen.lineTo(14.2, 5);
                pen.lineTo(6, 13.2);
                pen.lineTo(2.8, 13.2);
                pen.lineTo(2.8, 10);
                pen.closePath();
                shape(g, pen, ink, fill);
                line(g, 9.5, 3.3, 12.7, 6.5);
                line(g, 8.5, 14.5, 14.5, 14.5);
            }
            case MONITOR -> {
                shape(g, new Rectangle2D.Double(1.5, 2, 13, 9.5), ink, fill);
                line(g, 8, 11.5, 8, 14);
                line(g, 5, 14, 11, 14);
                Path2D wave = new Path2D.Double();
                wave.moveTo(3.5, 7.5);
                wave.lineTo(5.5, 7.5);
                wave.lineTo(6.5, 4.8);
                wave.lineTo(8, 9.5);
                wave.lineTo(9.5, 4.5);
                wave.lineTo(10.5, 7.5);
                wave.lineTo(12.5, 7.5);
                g.draw(wave);
            }
            case HELP -> {
                shape(g, new Ellipse2D.Double(1.5, 1.5, 13, 13), ink, fill);
                Path2D q = new Path2D.Double();
                q.moveTo(5.9, 6.2);
                q.curveTo(5.9, 3.4, 10.1, 3.4, 10.1, 6.2);
                q.curveTo(10.1, 7.8, 8, 8, 8, 9.6);
                g.draw(q);
                dot(g, 8, 11.8, ink);
            }
            case KEY -> {
                shape(g, new Ellipse2D.Double(1.5, 5, 6, 6), ink, fill);
                line(g, 7.5, 8, 14.5, 8);
                line(g, 12, 8, 12, 10.5);
                line(g, 14.5, 8, 14.5, 10);
                dot(g, 4.5, 8, ink);
            }
            case HOURGLASS -> {
                line(g, 3.5, 1.5, 12.5, 1.5);
                line(g, 3.5, 14.5, 12.5, 14.5);
                Path2D p = new Path2D.Double();
                p.moveTo(5, 1.5);
                p.lineTo(5, 4);
                p.lineTo(8, 8);
                p.lineTo(5, 12);
                p.lineTo(5, 14.5);
                p.moveTo(11, 1.5);
                p.lineTo(11, 4);
                p.lineTo(8, 8);
                p.lineTo(11, 12);
                p.lineTo(11, 14.5);
                g.draw(p);
                Path2D sand = new Path2D.Double();
                sand.moveTo(6.3, 13.6);
                sand.lineTo(9.7, 13.6);
                sand.lineTo(8, 11.2);
                sand.closePath();
                g.setColor(ink);
                g.fill(sand);
            }
            case WARNING -> {
                Path2D t = new Path2D.Double();
                t.moveTo(8, 1.5);
                t.lineTo(15, 14);
                t.lineTo(1, 14);
                t.closePath();
                shape(g, t, ink, fill);
                line(g, 8, 6, 8, 9.8);
                dot(g, 8, 11.9, ink);
            }
            case ERROR -> {
                Path2D oct = new Path2D.Double();
                double[] xs = {5.3, 10.7, 14.5, 14.5, 10.7, 5.3, 1.5, 1.5};
                double[] ys = {1.5, 1.5, 5.3, 10.7, 14.5, 14.5, 10.7, 5.3};
                oct.moveTo(xs[0], ys[0]);
                for (int i = 1; i < xs.length; i++) oct.lineTo(xs[i], ys[i]);
                oct.closePath();
                shape(g, oct, ink, fill);
                line(g, 5.5, 5.5, 10.5, 10.5);
                line(g, 10.5, 5.5, 5.5, 10.5);
            }
            case INFO -> {
                shape(g, new Rectangle2D.Double(1.5, 1.5, 13, 13), ink, fill);
                line(g, 8, 7, 8, 11.8);
                dot(g, 8, 4.6, ink);
            }
        }
    }

    private static void page(Graphics2D g, Color ink, Color fill) {
        Path2D p = new Path2D.Double();
        p.moveTo(3, 1.5);
        p.lineTo(10, 1.5);
        p.lineTo(13, 4.5);
        p.lineTo(13, 14.5);
        p.lineTo(3, 14.5);
        p.closePath();
        shape(g, p, ink, fill);
        Path2D fold = new Path2D.Double();
        fold.moveTo(10, 1.5);
        fold.lineTo(10, 4.5);
        fold.lineTo(13, 4.5);
        g.draw(fold);
    }

    private static void shape(Graphics2D g, Shape s, Color ink, Color fill) {
        g.setColor(fill);
        g.fill(s);
        g.setColor(ink);
        g.draw(s);
    }

    private static void line(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static void dot(Graphics2D g, double x, double y, Color ink) {
        g.setColor(ink);
        g.fill(new Ellipse2D.Double(x - 0.85, y - 0.85, 1.7, 1.7));
    }
}
