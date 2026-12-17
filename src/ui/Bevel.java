package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.UIResource;
import java.awt.*;

import static ui.Retro.*;


/**
 * The 3D edges of the Windows 95/98 classic look (values from the Windows 98 standard
 * scheme): two one-pixel lines on each side, light on the top-left and dark on the
 * bottom-right for raised things, the other way round for sunken ones.
 */
public final class Bevel implements Border, UIResource {
    /** Push buttons, scroll bar thumbs: white / light outside-in on top, black / grey at the bottom. */
    public static final Bevel RAISED = new Bevel(HIGHLIGHT, LIGHT, SHADOW, DARK, 2);
    /** Window frames and pop-up menus. */
    public static final Bevel WINDOW = new Bevel(LIGHT, HIGHLIGHT, SHADOW, DARK, 2);
    /** Text fields, lists, scroll panes. */
    public static final Bevel FIELD = new Bevel(SHADOW, DARK, LIGHT, HIGHLIGHT, 2);
    /** Pressed buttons. */
    public static final Bevel PRESSED = new Bevel(DARK, SHADOW, LIGHT, HIGHLIGHT, 2);
    /** Status bar panels, progress bars: a single sunken line. */
    public static final Bevel STATUS = new Bevel(SHADOW, null, null, HIGHLIGHT, 1);
    /** Toolbar buttons under the mouse: a single raised line. */
    public static final Bevel THIN_RAISED = new Bevel(HIGHLIGHT, null, null, SHADOW, 1);
    /** Group boxes and separators: an etched groove. */
    public static final Bevel ETCHED = new Bevel(SHADOW, HIGHLIGHT, SHADOW, HIGHLIGHT, 2);

    private final Color outerTopLeft, innerTopLeft, innerBottomRight, outerBottomRight;
    private final int thickness;

    private Bevel(Color outerTopLeft, Color innerTopLeft, Color innerBottomRight, Color outerBottomRight, int thickness) {
        this.outerTopLeft = outerTopLeft;
        this.innerTopLeft = innerTopLeft;
        this.innerBottomRight = innerBottomRight;
        this.outerBottomRight = outerBottomRight;
        this.thickness = thickness;
    }

    public void paint(Graphics g, int x, int y, int w, int h) {
        if (this == ETCHED) {
            g.setColor(SHADOW);
            g.drawRect(x, y, w - 2, h - 2);
            g.setColor(HIGHLIGHT);
            g.drawLine(x + 1, y + 1, x + w - 3, y + 1);
            g.drawLine(x + 1, y + 1, x + 1, y + h - 3);
            g.drawLine(x, y + h - 1, x + w - 1, y + h - 1);
            g.drawLine(x + w - 1, y, x + w - 1, y + h - 1);
            return;
        }
        edge(g, x, y, w, h, outerTopLeft, outerBottomRight);
        if (thickness > 1) {
            edge(g, x + 1, y + 1, w - 2, h - 2, innerTopLeft, innerBottomRight);
        }
    }

    private static void edge(Graphics g, int x, int y, int w, int h, Color topLeft, Color bottomRight) {
        g.setColor(topLeft);
        g.drawLine(x, y, x + w - 2, y);
        g.drawLine(x, y, x, y + h - 2);
        g.setColor(bottomRight);
        g.drawLine(x, y + h - 1, x + w - 1, y + h - 1);
        g.drawLine(x + w - 1, y, x + w - 1, y + h - 1);
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        paint(g, x, y, width, height);
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(thickness, thickness, thickness, thickness);
    }

    @Override
    public boolean isBorderOpaque() {
        return true;
    }


    /**
     * Border of push buttons: raised, sunken while pressed, with the extra black outline of
     * the default button. Buttons marked {@link RetroButtonUI#FLAT} (toolbar buttons) only
     * show a thin edge while the mouse is over them.
     */
    public static final class ButtonBorder implements Border, UIResource {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            boolean pressed = (m.isArmed() && m.isPressed()) || (b instanceof JToggleButton && m.isSelected());
            if (RetroButtonUI.isFlat(b)) {
                if (pressed) STATUS.paint(g, x, y, w, h);
                else if (m.isRollover() && b.isEnabled()) THIN_RAISED.paint(g, x, y, w, h);
                return;
            }
            boolean isDefault = b instanceof JButton jb && jb.isDefaultButton();
            if (isDefault) {
                g.setColor(DARK);
                g.drawRect(x, y, w - 1, h - 1);
                x++; y++; w -= 2; h -= 2;
            }
            if (pressed && isDefault) {
                g.setColor(SHADOW);
                g.drawRect(x, y, w - 1, h - 1);
            } else {
                (pressed ? PRESSED : RAISED).paint(g, x, y, w, h);
            }
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int edge = c instanceof AbstractButton b && RetroButtonUI.isFlat(b) ? 1 : 3;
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
