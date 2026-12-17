package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.UIResource;
import java.awt.*;
import java.util.Locale;

import static ui.Retro.*;


/**
 * The line work of a sci-fi heads-up display: thin amber frames, bright corner brackets,
 * hatched strips and labelled panels. Holds the borders and the drawing helpers the rest
 * of the theme is built from.
 */
public final class Hud {
    /** A plain one-pixel frame. */
    public static final Border LINE_BORDER = new Line(LINE, 0);
    /** Text fields, lists and scroll panes: a dim frame that lights up with the focus. */
    public static final Border FIELD = new Field();

    private Hud() {
    }

    // ------------------------------------------------------------------ drawing helpers

    /** Bright L-shaped brackets on the four corners of a rectangle. */
    public static void brackets(Graphics g, int x, int y, int w, int h, int len, int thick, Color color) {
        g.setColor(color);
        int r = x + w - 1, b = y + h - 1;
        len = Math.min(len, Math.min(w, h) / 2);
        for (int t = 0; t < thick; t++) {
            g.drawLine(x, y + t, x + len, y + t);
            g.drawLine(x + t, y, x + t, y + len);
            g.drawLine(r - len, y + t, r, y + t);
            g.drawLine(r - t, y, r - t, y + len);
            g.drawLine(x, b - t, x + len, b - t);
            g.drawLine(x + t, b - len, x + t, b);
            g.drawLine(r - len, b - t, r, b - t);
            g.drawLine(r - t, b - len, r - t, b);
        }
    }

    /** Diagonal warning-tape stripes filling a rectangle. */
    public static void hatch(Graphics g, int x, int y, int w, int h, int gap, Color color) {
        if (w <= 0 || h <= 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clipRect(x, y, w, h);
        g2.setColor(color);
        for (int i = -h; i < w; i += gap) {
            g2.drawLine(x + i, y + h - 1, x + i + h - 1, y);
        }
        g2.dispose();
    }

    /** A row of small ticks, like the scale on an instrument. */
    public static void ticks(Graphics g, int x, int y, int w, int gap, Color color) {
        g.setColor(color);
        for (int i = 0, n = 0; i < w; i += gap, n++) {
            g.drawLine(x + i, y, x + i, y + (n % 5 == 0 ? 4 : 2));
        }
    }

    /** Text with a soft glow around it, for headings. */
    public static void glowText(Graphics2D g, String text, int x, int y, Color color) {
        g.setColor(alpha(color, 40));
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                if (Math.abs(dx) + Math.abs(dy) == 2) g.drawString(text, x + dx, y + dy);
            }
        }
        g.setColor(color);
        g.drawString(text, x, y);
    }

    public static String caps(String s) {
        return s == null ? null : s.toUpperCase(Locale.ROOT);
    }

    /** A big heading in the display face, with a glow and a hatched strip after it. */
    public static class Heading extends JComponent {
        private final String text;
        private final int size;
        private final Color color;

        public Heading(String text, int size, Color color) {
            this.text = text;
            this.size = size;
            this.color = color;
            setFont(display(size));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(text) + 70, fm.getAscent() + fm.getDescent() + 6);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g.create());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int y = 3 + fm.getAscent();
            glowText(g2, text, 2, y, color);
            int x = fm.stringWidth(text) + 14;
            hatch(g2, x, y - fm.getAscent() / 2 - 4, Math.min(56, getWidth() - x), 8, 4, LINE);
            g2.dispose();
        }
    }

    /**
     * A readout row of a "system information" table: a dim label, a dotted leader and a
     * green value, all in the monospace face.
     */
    public static JComponent readout(String label, String value) {
        JLabel l = new JLabel(String.format("%-12s", caps(label)).replace(' ', '.') + "  " + value);
        l.setFont(font(Font.PLAIN, 12));
        l.setForeground(GREEN);
        l.setText("<html><span style='color:#8C6A4A'>" + String.format("%-12s", caps(label)).replace(" ", ".")
                + "</span>&nbsp;&nbsp;" + escape(value) + "</html>");
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ------------------------------------------------------------------ borders

    /** A one-pixel frame in a fixed colour, with optional corner brackets. */
    public static final class Line implements Border, UIResource {
        private final Color color;
        private final int bracket;

        public Line(Color color, int bracket) {
            this.color = color;
            this.bracket = bracket;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            g.setColor(color);
            g.drawRect(x, y, w - 1, h - 1);
            if (bracket > 0) brackets(g, x, y, w, h, bracket, 1, AMBER);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    private static final class Field implements Border, UIResource {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            boolean focused = focusOwner(c);
            g.setColor(focused ? AMBER : LINE);
            g.drawRect(x, y, w - 1, h - 1);
            brackets(g, x, y, w, h, 3, 1, focused ? AMBER_BRIGHT : AMBER);
        }

        private static boolean focusOwner(Component c) {
            if (c.hasFocus()) return true;
            if (c instanceof JScrollPane sp && sp.getViewport().getView() != null) return sp.getViewport().getView().hasFocus();
            return false;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    /**
     * A labelled panel: a dim frame with bright corner brackets and a tab at the top-left
     * that carries the title in capitals, followed by a strip of hatching.
     */
    public static final class Panel implements Border {
        private final String title;

        public Panel(String title) {
            this.title = title;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            int top = title == null ? 0 : 9;
            g.setColor(LINE);
            g.drawRect(x, y + top, w - 1, h - 1 - top);
            brackets(g, x, y + top, w, h - top, 10, 2, AMBER);
            if (title == null) return;
            Graphics2D g2 = smooth(g);
            g2.setFont(font(Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            String text = caps(title);
            int tw = fm.stringWidth(text) + 16;
            g2.setColor(c.getBackground() != null ? c.getBackground() : SCREEN);
            g2.fillRect(x + 14, y, tw + 40, 18);
            g2.setColor(AMBER);
            g2.fillRect(x + 14, y + 2, 4, 14);
            g2.drawString(text, x + 24, y + 4 + fm.getAscent());
            hatch(g2, x + 14 + tw + 6, y + 5, 28, 8, 4, LINE);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(title == null ? 10 : 24, 12, 10, 12);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }


    /**
     * Push buttons: a dim outline that turns amber under the mouse and fills solid amber when
     * pressed. The default button and the focused button carry corner brackets. Buttons
     * marked {@link RetroButtonUI#FLAT} (toolbar buttons) only show brackets under the mouse.
     */
    public static final class ButtonBorder implements Border, UIResource {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            boolean hot = b.isEnabled() && (m.isRollover() || (m.isArmed() && m.isPressed()));
            if (RetroButtonUI.isFlat(b)) {
                if (hot || (b instanceof JToggleButton && m.isSelected())) {
                    brackets(g, x, y, w, h, 5, 1, hot ? AMBER_BRIGHT : AMBER);
                }
                return;
            }
            boolean isDefault = b instanceof JButton jb && jb.isDefaultButton();
            g.setColor(!b.isEnabled() ? LINE_FAINT : hot || isDefault ? AMBER : LINE);
            g.drawRect(x, y, w - 1, h - 1);
            if (b.isEnabled() && (isDefault || b.hasFocus())) {
                brackets(g, x - 0, y - 0, w, h, 5, 2, AMBER_BRIGHT);
            }
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int edge = c instanceof AbstractButton b && RetroButtonUI.isFlat(b) ? 1 : 2;
            Insets m = c instanceof AbstractButton b ? b.getMargin() : null;
            if (m == null || m instanceof javax.swing.plaf.UIResource && !(c instanceof JButton || c instanceof JToggleButton)) {
                return new Insets(edge, edge, edge, edge);
            }
            return new Insets(edge + m.top, edge + m.left, edge + m.bottom, edge + m.right);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}
