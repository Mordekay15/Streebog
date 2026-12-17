package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


/**
 * A flat toolbar button: a line icon over a label in capitals, with corner brackets and an
 * amber glow under the mouse. Its hint is shown in the status bar while hovered.
 */
public class ToolButton extends JButton {
    public ToolButton(String text, HudIcons icon, String hint, boolean textBelow) {
        super(text, icon == null ? null : HudIcons.get(icon, textBelow ? 1 : 1));
        RetroButtonUI.makeFlat(this);
        setFont(Retro.font(Font.PLAIN, 10));
        setIconTextGap(3);
        setToolTipText(hint == null ? text : text + " - " + hint);
        if (textBelow) {
            setVerticalTextPosition(SwingConstants.BOTTOM);
            setHorizontalTextPosition(SwingConstants.CENTER);
            setMargin(new Insets(4, 9, 3, 9));
        } else {
            setMargin(new Insets(4, 6, 4, 8));
        }
        if (hint != null) {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    StatusBar.hint(hint);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    StatusBar.hint(null);
                }
            });
        }
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }
}
