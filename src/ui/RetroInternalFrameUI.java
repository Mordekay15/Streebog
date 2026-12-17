package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicDesktopIconUI;
import javax.swing.plaf.basic.BasicInternalFrameTitlePane;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import java.awt.*;

import static ui.Retro.*;


/**
 * Windows on the desktop as HUD panels: an amber frame with heavy corner brackets, a title
 * strip in capitals followed by warning-tape hatching, and outlined caption buttons.
 */
public class RetroInternalFrameUI extends BasicInternalFrameUI {
    public RetroInternalFrameUI(JInternalFrame frame) {
        super(frame);
    }

    public static ComponentUI createUI(JComponent c) {
        return new RetroInternalFrameUI((JInternalFrame) c);
    }

    @Override
    protected JComponent createNorthPane(JInternalFrame w) {
        return new TitlePane(w);
    }


    /** The window frame; bright while the window is active, dim otherwise. */
    public static class FrameBorder implements Border, UIResource {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            boolean active;
            if (c instanceof JInternalFrame f) {
                active = f.isSelected();
            } else {
                Window window = SwingUtilities.getWindowAncestor(c);
                active = window == null || window.isActive();
            }
            g.setColor(SCREEN);
            g.drawRect(x + 1, y + 1, w - 3, h - 3);
            g.drawRect(x + 2, y + 2, w - 5, h - 5);
            g.setColor(active ? AMBER : LINE);
            g.drawRect(x, y, w - 1, h - 1);
            Hud.brackets(g, x, y, w, h, 14, 3, active ? AMBER : LINE);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(3, 3, 3, 3);
        }

        @Override
        public boolean isBorderOpaque() {
            return true;
        }
    }


    public static class TitlePane extends BasicInternalFrameTitlePane {
        public static final int HEIGHT = 24;

        public TitlePane(JInternalFrame frame) {
            super(frame);
            setOpaque(true);
        }

        @Override
        protected void createButtons() {
            super.createButtons();
            for (JButton b : new JButton[]{iconButton, maxButton, closeButton}) {
                b.setFocusPainted(false);
                b.setContentAreaFilled(false);
                b.setRolloverEnabled(true);
                b.setOpaque(false);
                b.setBorder(BorderFactory.createEmptyBorder());
            }
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(super.getPreferredSize().width, HEIGHT);
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(super.getMinimumSize().width, HEIGHT);
        }

        @Override
        public void paintComponent(Graphics g) {
            boolean active = frame.isSelected();
            int w = getWidth(), h = getHeight();
            g.setColor(active ? GLOW : PANEL);
            g.fillRect(0, 0, w, h);
            g.setColor(active ? AMBER : LINE);
            g.drawLine(0, h - 1, w, h - 1);

            int left = menuBar != null && menuBar.isVisible() ? menuBar.getX() + menuBar.getWidth() + 6 : 8;
            int right = w;
            for (JButton b : new JButton[]{iconButton, maxButton, closeButton}) {
                if (b != null && b.isVisible() && b.getParent() == this && b.getWidth() > 0) right = Math.min(right, b.getX());
            }
            Graphics2D g2 = smooth(g);
            g2.setFont(font(Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            String title = Hud.caps(frame.getTitle());
            int room = right - left - 50;
            if (title != null && fm.stringWidth(title) > room) {
                while (!title.isEmpty() && fm.stringWidth(title + "..") > room) title = title.substring(0, title.length() - 1);
                title += "..";
            }
            int baseline = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(active ? AMBER_BRIGHT : DIM);
            if (title != null) g2.drawString(title, left, baseline);
            int hatchX = left + (title == null ? 0 : fm.stringWidth(title)) + 12;
            if (right - 10 > hatchX) {
                Hud.hatch(g2, hatchX, 7, right - 10 - hatchX, h - 14, 5, active ? LINE : LINE_FAINT);
            }
        }
    }


    /** Caption button glyphs: thin outlined squares with a line symbol inside. */
    public static class CaptionIcon implements Icon, UIResource {
        public enum Kind {CLOSE, MINIMIZE, MAXIMIZE, RESTORE}

        private final Kind kind;

        public CaptionIcon(Kind kind) {
            this.kind = kind;
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            boolean hot = c instanceof AbstractButton b && b.getModel().isRollover();
            boolean pressed = c instanceof AbstractButton b && b.getModel().isPressed();
            Color ink = !c.isEnabled() ? DISABLED : hot ? (kind == Kind.CLOSE ? HOT : AMBER_BRIGHT) : AMBER;
            if (pressed || hot) {
                g.setColor(pressed ? alpha(ink, 90) : GLOW);
                g.fillRect(x, y, 16, 16);
            }
            g.setColor(ink);
            g.drawRect(x, y, 15, 15);
            int ox = x + 4, oy = y + 4;
            switch (kind) {
                case CLOSE -> {
                    g.drawLine(ox, oy, ox + 7, oy + 7);
                    g.drawLine(ox + 1, oy, ox + 7, oy + 6);
                    g.drawLine(ox + 7, oy, ox, oy + 7);
                    g.drawLine(ox + 6, oy, ox, oy + 6);
                }
                case MINIMIZE -> g.fillRect(ox, oy + 6, 8, 2);
                case MAXIMIZE -> {
                    g.drawRect(ox, oy, 7, 7);
                    g.drawLine(ox, oy + 1, ox + 7, oy + 1);
                }
                case RESTORE -> {
                    g.drawRect(ox + 2, oy, 5, 5);
                    g.drawRect(ox, oy + 2, 5, 5);
                }
            }
        }
    }


    /** Minimised windows: a small title strip like the full one. */
    public static class DesktopIconUI extends BasicDesktopIconUI {
        public static ComponentUI createUI(JComponent c) {
            return new DesktopIconUI();
        }

        @Override
        protected void installComponents() {
            frame = desktopIcon.getInternalFrame();
            iconPane = new TitlePane(frame);
            desktopIcon.setLayout(new BorderLayout());
            desktopIcon.add(iconPane, BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(200, TitlePane.HEIGHT + 6);
        }

        @Override
        public Dimension getMinimumSize(JComponent c) {
            return getPreferredSize(c);
        }

        @Override
        public Dimension getMaximumSize(JComponent c) {
            return getPreferredSize(c);
        }
    }
}
