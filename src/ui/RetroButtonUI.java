package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import java.awt.*;

import static ui.Retro.*;


/**
 * Windows 95/98 push and toggle buttons: grey face, 3D edges, a dotted focus rectangle,
 * embossed text when disabled, a dithered face for toggle buttons that are down.
 */
public class RetroButtonUI extends BasicButtonUI {
    /** Client property: a flat toolbar button that only shows an edge under the mouse. */
    public static final String FLAT = "retro.flat";

    private static final RetroButtonUI INSTANCE = new RetroButtonUI();

    public static ComponentUI createUI(JComponent c) {
        return INSTANCE;
    }

    /**
     * Turns a button into a flat toolbar button. The border is wrapped so that JToolBar,
     * which replaces the look-and-feel borders of its buttons, leaves it alone.
     */
    public static void makeFlat(AbstractButton b) {
        b.putClientProperty(FLAT, Boolean.TRUE);
        b.updateUI();
        b.setBorder(BorderFactory.createCompoundBorder(new Bevel.ButtonBorder(), null));
        b.setFocusable(false);
    }

    static boolean isFlat(AbstractButton b) {
        return Boolean.TRUE.equals(b.getClientProperty(FLAT));
    }

    @Override
    protected void installDefaults(AbstractButton b) {
        super.installDefaults(b);
        b.setRolloverEnabled(true);
        b.setOpaque(!isFlat(b));
    }

    @Override
    public void update(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        if (b.isContentAreaFilled() && (b.isOpaque() || isFlat(b))) {
            g.setColor(b.getBackground());
            g.fillRect(0, 0, c.getWidth(), c.getHeight());
            if (b instanceof JToggleButton && b.getModel().isSelected() && !b.getModel().isPressed()) {
                dither(g, 2, 2, c.getWidth() - 4, c.getHeight() - 4);
            }
        }
        paint(g, c);
    }

    /** The checkered face of a toggle button that stays pressed. */
    static void dither(Graphics g, int x, int y, int w, int h) {
        g.setColor(HIGHLIGHT);
        for (int j = y; j < y + h; j++) {
            for (int i = x + ((j + x) & 1); i < x + w; i += 2) {
                g.drawLine(i, j, i, j);
            }
        }
    }

    @Override
    protected void paintText(Graphics g, AbstractButton b, Rectangle textRect, String text) {
        FontMetrics fm = g.getFontMetrics();
        int mnemonic = b.getDisplayedMnemonicIndex();
        if (b.isEnabled()) {
            g.setColor(b.getForeground());
            BasicGraphicsUtils.drawStringUnderlineCharAt(b, (Graphics2D) g, text, mnemonic, textRect.x, textRect.y + fm.getAscent());
        } else {
            g.setColor(HIGHLIGHT);
            BasicGraphicsUtils.drawStringUnderlineCharAt(b, (Graphics2D) g, text, mnemonic, textRect.x + 1, textRect.y + fm.getAscent() + 1);
            g.setColor(SHADOW);
            BasicGraphicsUtils.drawStringUnderlineCharAt(b, (Graphics2D) g, text, mnemonic, textRect.x, textRect.y + fm.getAscent());
        }
    }

    @Override
    protected void paintFocus(Graphics g, AbstractButton b, Rectangle viewRect, Rectangle textRect, Rectangle iconRect) {
        if (isFlat(b) || !b.isFocusPainted()) return;
        g.setColor(DARK);
        Rectangle r = viewRect;
        BasicGraphicsUtils.drawDashedRect(g, r.x + 1, r.y + 1, r.width - 2, r.height - 2);
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension d = super.getPreferredSize(c);
        AbstractButton b = (AbstractButton) c;
        // Classic dialog buttons are at least 75x23 pixels.
        if (d != null && !isFlat(b) && b.getText() != null && !b.getText().isEmpty() && !(b.getParent() instanceof JToolBar)) {
            d.width = Math.max(d.width, 75);
            d.height = Math.max(d.height, 23);
        }
        return d;
    }

    @Override
    protected void paintButtonPressed(Graphics g, AbstractButton b) {
        // The face does not change colour; the border and the 1px text shift show the press.
    }
}
