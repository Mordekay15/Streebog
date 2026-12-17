package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


/**
 * A flat toolbar button in the style of the Windows 98 "cool bars": no edge until the
 * mouse is over it. Its hint is shown in the status bar while hovered.
 */
public class ToolButton extends JButton {
    public ToolButton(String text, String[] icon, String hint, boolean textBelow) {
        super(text, icon == null ? null : PixelIcons.get(icon));
        RetroButtonUI.makeFlat(this);
        setToolTipText(hint == null ? text : text + " - " + hint);
        if (textBelow) {
            setVerticalTextPosition(SwingConstants.BOTTOM);
            setHorizontalTextPosition(SwingConstants.CENTER);
            setMargin(new Insets(2, 6, 1, 6));
        } else {
            setMargin(new Insets(2, 4, 2, 6));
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
