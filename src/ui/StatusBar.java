package ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;


/**
 * The status bar at the bottom of the main window: a hint for the menu item or toolbar
 * button under the mouse, information about the active window, and a clock.
 */
public class StatusBar extends JPanel {
    /** Client property holding the status bar hint of a menu item. */
    public static final String HINT = "retro.hint";
    private static final String READY = "Ready. Open or create a file, then pick an action from the menus or the toolbar.";
    private static StatusBar current;

    private final JLabel message = panel(READY);
    private final JLabel info = panel(" ");
    private final JLabel clock = panel("00:00");

    public StatusBar() {
        super(new BorderLayout(2, 0));
        setBorder(new EmptyBorder(2, 0, 0, 0));
        JPanel right = new JPanel(new BorderLayout(2, 0));
        info.setPreferredSize(new Dimension(340, info.getPreferredSize().height));
        right.add(info, BorderLayout.CENTER);
        right.add(clock, BorderLayout.EAST);
        add(message, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);

        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm");
        Timer timer = new Timer(1000, e -> clock.setText(LocalTime.now().format(format)));
        timer.setInitialDelay(0);
        timer.start();
        current = this;

        // Show the hint of whichever menu item is highlighted.
        MenuSelectionManager.defaultManager().addChangeListener(e -> {
            MenuElement[] path = MenuSelectionManager.defaultManager().getSelectedPath();
            String text = null;
            if (path.length > 0 && path[path.length - 1].getComponent() instanceof JComponent c) {
                text = (String) c.getClientProperty(HINT);
                if (text == null && path.length > 1 && path[path.length - 2].getComponent() instanceof JComponent p) {
                    text = (String) p.getClientProperty(HINT);
                }
            }
            hint(text);
        });
    }

    private static JLabel panel(String text) {
        JLabel label = new JLabel(text);
        label.setBorder(new CompoundBorder(Bevel.STATUS, new EmptyBorder(1, 4, 1, 4)));
        return label;
    }

    /** Shows a hint, or the "Ready" message for {@code null}. */
    public static void hint(String text) {
        if (current != null) current.message.setText(text == null ? READY : text);
    }

    public void setInfo(String text) {
        info.setText(text == null || text.isEmpty() ? " " : text);
    }
}
