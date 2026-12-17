package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicTextAreaUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.text.BadLocationException;
import javax.swing.text.Caret;
import javax.swing.text.DefaultCaret;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.geom.Rectangle2D;

import static ui.Retro.*;


/** Text boxes with a blinking block cursor, like a terminal; and the check box marks. */
public final class HudText {
    private HudText() {
    }

    public static class FieldUI extends BasicTextFieldUI {
        public static ComponentUI createUI(JComponent c) {
            return new FieldUI();
        }

        @Override
        protected Caret createCaret() {
            return new BlockCaret();
        }
    }

    public static class AreaUI extends BasicTextAreaUI {
        public static ComponentUI createUI(JComponent c) {
            return new AreaUI();
        }

        @Override
        protected Caret createCaret() {
            return new BlockCaret();
        }
    }


    /** A translucent amber block the width of one character. */
    static class BlockCaret extends DefaultCaret implements UIResource {
        BlockCaret() {
            setBlinkRate(530);
        }

        private int charWidth() {
            JTextComponent c = getComponent();
            return c == null ? 8 : c.getFontMetrics(c.getFont()).charWidth('W');
        }

        @Override
        protected synchronized void damage(Rectangle r) {
            if (r == null) return;
            x = r.x;
            y = r.y;
            width = charWidth() + 2;
            height = r.height;
            repaint();
        }

        @Override
        public void paint(Graphics g) {
            JTextComponent c = getComponent();
            if (c == null || !isVisible()) return;
            try {
                Rectangle2D r = c.modelToView2D(getDot());
                if (r == null) return;
                g.setColor(alpha(AMBER, 150));
                g.fillRect((int) r.getX(), (int) r.getY(), charWidth(), (int) r.getHeight());
            } catch (BadLocationException ignored) {
            }
        }
    }


    /** Check boxes and radio buttons: an outlined square (or diamond) filled with amber when on. */
    public static class ToggleIcon implements Icon, UIResource {
        private final boolean radio;

        public ToggleIcon(boolean radio) {
            this.radio = radio;
        }

        @Override
        public int getIconWidth() {
            return 14;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            AbstractButton b = (AbstractButton) c;
            boolean menu = c instanceof JMenuItem;
            boolean armed = menu && ((JMenuItem) c).isArmed();
            Color ink = !b.isEnabled() ? DISABLED : armed ? BG : b.getModel().isRollover() ? AMBER_BRIGHT : AMBER;
            Graphics2D g2 = smooth(g.create());
            g2.setColor(ink);
            if (radio) {
                Polygon outer = new Polygon(new int[]{x + 7, x + 13, x + 7, x + 1}, new int[]{y + 1, y + 7, y + 13, y + 7}, 4);
                g2.drawPolygon(outer);
                if (b.isSelected()) {
                    g2.fillPolygon(new int[]{x + 7, x + 10, x + 7, x + 4}, new int[]{y + 4, y + 7, y + 10, y + 7}, 4);
                }
            } else {
                g2.drawRect(x + 1, y + 1, 12, 12);
                if (b.isSelected()) g2.fillRect(x + 4, y + 4, 7, 7);
            }
            g2.dispose();
        }
    }
}
