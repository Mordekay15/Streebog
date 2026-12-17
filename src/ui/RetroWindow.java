package ui;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.beans.PropertyVetoException;


/**
 * Base class of the visualization windows: a window inside the LitoreR desktop (so it gets
 * the same title bar as everything else and is listed in the Window menu), sized to fit
 * the desktop, with keyboard shortcuts for its step buttons.
 */
public class RetroWindow extends JInternalFrame {
    /** Button label prefix, key, and the name of the key shown in the tooltip. */
    private static final Object[][] SHORTCUTS = {
            {"Next step", KeyEvent.VK_RIGHT, "Right arrow"},
            {"Step >", KeyEvent.VK_RIGHT, "Right arrow"},
            {"< Previous step", KeyEvent.VK_LEFT, "Left arrow"},
            {"< Step", KeyEvent.VK_LEFT, "Left arrow"},
            {"Next round", KeyEvent.VK_PAGE_DOWN, "Page Down"},
            {"<< Previous round", KeyEvent.VK_PAGE_UP, "Page Up"},
    };

    private final JDesktopPane desktop;
    /** The original content pane, once it has been put inside a scroll pane. */
    private Container scrolledContent;

    public RetroWindow(Component owner, String title) {
        super(title, true, true, true, true);
        desktop = owner instanceof JDesktopPane d ? d : (JDesktopPane) SwingUtilities.getAncestorOfClass(JDesktopPane.class, owner);
        setFrameIcon(PixelIcons.get(PixelIcons.MONITOR));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible && getParent() == null && desktop != null) {
            Retro.decorate(getContentPane());
            bindShortcuts(getContentPane());
            desktop.add(this);
            Dimension size = getSize().width > 0 ? getSize() : getPreferredSize();
            if (size.width > desktop.getWidth() || size.height > desktop.getHeight()) {
                addScrollBars();
            }
            int w = Math.min(size.width, desktop.getWidth());
            int h = Math.min(size.height, desktop.getHeight());
            setBounds(Math.max(0, (desktop.getWidth() - w) / 2), Math.max(0, (desktop.getHeight() - h) / 2), w, h);
        }
        super.setVisible(visible);
        if (visible) {
            try {
                setSelected(true);
            } catch (PropertyVetoException ignored) {
            }
        }
    }

    /**
     * The desktop is smaller than the window: show the content in a scroll pane. The code of
     * the visualizations keeps working with the original content pane (see getContentPane).
     */
    private void addScrollBars() {
        Container content = super.getContentPane();
        if (content.getWidth() > 0) content.setPreferredSize(content.getSize());
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        scrolledContent = content;
        setContentPane(scroll);
    }

    @Override
    public Container getContentPane() {
        return scrolledContent != null ? scrolledContent : super.getContentPane();
    }

    /** Arrow keys and Page Up/Down press the step buttons; value boxes stay out of the way. */
    private void bindShortcuts(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTextComponent text && !text.isEditable()) {
                text.setFocusable(false);
            } else if (c instanceof AbstractButton button && button.getText() != null) {
                for (Object[] s : SHORTCUTS) {
                    if (button.getText().startsWith((String) s[0])) {
                        String name = "step:" + s[0];
                        JComponent pane = (JComponent) getContentPane();
                        pane.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke((int) s[1], 0), name);
                        pane.getActionMap().put(name, new AbstractAction() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                if (button.isShowing() && button.isEnabled()) button.doClick();
                            }
                        });
                        button.setToolTipText(button.getText().replaceAll("[<>]", "").trim() + " (" + s[2] + ")");
                    }
                }
            }
            if (c instanceof Container container) bindShortcuts(container);
        }
    }
}
