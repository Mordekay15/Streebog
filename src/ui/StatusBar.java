package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;


/**
 * The readout strip at the bottom of the main window: a hint for the menu item or toolbar
 * button under the mouse, the active window, a memory gauge and the ship's clock.
 */
public class StatusBar extends JPanel {
    /** Client property holding the status bar hint of a menu item. */
    public static final String HINT = "retro.hint";
    private static final String READY = "Ready. Open or create a file, then pick an action from the menus or the toolbar.";
    private static StatusBar current;

    private final JLabel message = segment(READY, Retro.AMBER);
    private final JLabel info = segment(" ", Retro.GREEN);
    private final JLabel clock = segment("00:00:00", Retro.AMBER_BRIGHT);
    private final Gauge memory = new Gauge();

    public StatusBar() {
        super(new BorderLayout(0, 0));
        setBackground(Retro.PANEL);
        setBorder(new MatteBorder(1, 0, 0, 0, Retro.LINE));

        JLabel tag = new JLabel("SYS");
        tag.setOpaque(true);
        tag.setBackground(Retro.AMBER);
        tag.setForeground(Retro.BG);
        tag.setFont(Retro.font(Font.BOLD, 11));
        tag.setBorder(new EmptyBorder(3, 8, 3, 8));

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(tag, BorderLayout.WEST);
        left.add(message, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(0, 0));
        right.setOpaque(false);
        info.setPreferredSize(new Dimension(340, info.getPreferredSize().height));
        right.add(info, BorderLayout.WEST);
        right.add(memory, BorderLayout.CENTER);
        right.add(clock, BorderLayout.EAST);
        add(left, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);

        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm:ss");
        Timer timer = new Timer(1000, e -> {
            clock.setText("T " + LocalTime.now().format(format));
            memory.repaint();
        });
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

    private static final Border SEGMENT = new CompoundBorder(new MatteBorder(0, 1, 0, 0, Retro.LINE), new EmptyBorder(3, 10, 3, 10));

    private static JLabel segment(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(Retro.font(Font.PLAIN, 11));
        label.setBorder(SEGMENT);
        return label;
    }

    /** Shows a hint, or the "Ready" message for {@code null}. */
    public static void hint(String text) {
        if (current != null) current.message.setText(text == null ? READY : text);
    }

    public void setInfo(String text) {
        info.setText(text == null || text.isEmpty() ? " " : text);
        info.setToolTipText(text);
    }


    /** "MEM" and ten segments showing how much of the memory Java may use is in use. */
    private static class Gauge extends JComponent {
        Gauge() {
            setBorder(SEGMENT);
            setToolTipText("Memory in use");
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(130, 20);
        }

        @Override
        protected void paintComponent(Graphics g) {
            getBorder().paintBorder(this, g, 0, 0, getWidth(), getHeight());
            Runtime rt = Runtime.getRuntime();
            double used = (rt.totalMemory() - rt.freeMemory()) / (double) rt.maxMemory();
            Graphics2D g2 = Retro.smooth(g);
            g2.setFont(Retro.font(Font.PLAIN, 11));
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(Retro.DIM);
            g2.drawString("MEM", 11, y);
            int x = 11 + fm.stringWidth("MEM") + 6;
            int lit = (int) Math.ceil(used * 10);
            for (int i = 0; i < 10; i++) {
                g2.setColor(i < lit ? (i >= 8 ? Retro.HOT : Retro.GREEN) : Retro.GREEN_DIM);
                g2.fillRect(x + i * 7, getHeight() / 2 - 4, 5, 8);
            }
        }
    }
}
