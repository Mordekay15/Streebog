package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxUI;


/** Drop-down lists: a sunken white field with a raised arrow button. */
public class RetroComboBoxUI extends BasicComboBoxUI {
    public static ComponentUI createUI(JComponent c) {
        return new RetroComboBoxUI();
    }

    @Override
    protected JButton createArrowButton() {
        return new ArrowButton(SwingConstants.SOUTH);
    }
}
