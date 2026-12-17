package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import java.awt.*;

import static ui.Retro.*;


/**
 * HUD push and toggle buttons: capitals on a dark face with a thin outline, an amber glow
 * under the mouse and a solid amber face while pressed (or while a toggle is down).
 */
public class RetroButtonUI extends BasicButtonUI {
    /** Client property: a flat toolbar button that only shows brackets under the mouse. */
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
        b.setBorder(BorderFactory.createCompoundBorder(new Hud.ButtonBorder(), null));
        b.setFocusable(false);
    }

    static boolean isFlat(AbstractButton b) {
        return Boolean.TRUE.equals(b.getClientProperty(FLAT));
    }

    private static boolean lit(AbstractButton b) {
        ButtonModel m = b.getModel();
        return b.isEnabled() && ((m.isArmed() && m.isPressed()) || (b instanceof JToggleButton && m.isSelected()));
    }

    @Override
    protected void installDefaults(AbstractButton b) {
        super.installDefaults(b);
        b.setRolloverEnabled(true);
        b.setOpaque(false);
    }

    @Override
    public void update(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        if (b.isContentAreaFilled()) {
            ButtonModel m = b.getModel();
            int w = c.getWidth(), h = c.getHeight();
            if (lit(b)) {
                g.setColor(isFlat(b) && !m.isPressed() ? GLOW : AMBER);
                g.fillRect(0, 0, w, h);
            } else if (m.isRollover() && b.isEnabled()) {
                g.setColor(GLOW);
                g.fillRect(0, 0, w, h);
            } else if (!isFlat(b) && !(b.getParent() instanceof JToolBar)) {
                Color bg = b.getBackground();
                g.setColor(bg == null || bg instanceof javax.swing.plaf.UIResource ? SCREEN : bg);
                g.fillRect(0, 0, w, h);
            }
            if (b instanceof JToggleButton && m.isSelected() && isFlat(b)) {
                g.setColor(AMBER);
                g.fillRect(2, h - 2, w - 4, 2);
            }
        }
        paint(g, c);
    }

    @Override
    protected void paintText(Graphics g, AbstractButton b, Rectangle textRect, String text) {
        FontMetrics fm = g.getFontMetrics();
        int mnemonic = b.getDisplayedMnemonicIndex();
        Color fg = b.getForeground();
        if (!b.isEnabled()) fg = DISABLED;
        else if (lit(b) && !(isFlat(b) && !b.getModel().isPressed())) fg = BG;
        else if (fg == null || fg instanceof javax.swing.plaf.UIResource) fg = b.getModel().isRollover() ? AMBER_BRIGHT : AMBER;
        g.setColor(fg);
        BasicGraphicsUtils.drawStringUnderlineCharAt(b, (Graphics2D) g, Hud.caps(text), mnemonic, textRect.x, textRect.y + fm.getAscent());
    }

    @Override
    protected void paintFocus(Graphics g, AbstractButton b, Rectangle viewRect, Rectangle textRect, Rectangle iconRect) {
        // The border draws corner brackets around the focused button.
    }

    @Override
    protected void paintButtonPressed(Graphics g, AbstractButton b) {
        // update() fills the face.
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        Dimension d = super.getPreferredSize(c);
        AbstractButton b = (AbstractButton) c;
        if (d != null && !isFlat(b) && b.getText() != null && !b.getText().isEmpty() && !(b.getParent() instanceof JToolBar)) {
            d.width = Math.max(d.width, 84);
            d.height = Math.max(d.height, 26);
        }
        return d;
    }
}
