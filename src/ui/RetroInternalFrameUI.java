package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicDesktopIconUI;
import javax.swing.plaf.basic.BasicInternalFrameTitlePane;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import java.awt.*;

import static ui.Retro.*;


/** Windows 98 style windows inside the desktop: gradient title bar, 16x14 caption buttons. */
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


    public static class TitlePane extends BasicInternalFrameTitlePane {
        public TitlePane(JInternalFrame frame) {
            super(frame);
            setOpaque(true);
        }

        @Override
        protected void createButtons() {
            super.createButtons();
            for (JButton b : new JButton[]{iconButton, maxButton, closeButton}) {
                b.setFocusPainted(false);
                b.setBackground(FACE);
                b.setOpaque(true);
            }
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(super.getPreferredSize().width, 20);
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(super.getMinimumSize().width, 20);
        }

        @Override
        protected void paintTitleBackground(Graphics g) {
            boolean active = frame.isSelected();
            Graphics2D g2 = (Graphics2D) g;
            g2.setPaint(new GradientPaint(0, 0, active ? TITLE_ACTIVE : TITLE_INACTIVE,
                    getWidth(), 0, active ? TITLE_ACTIVE_END : TITLE_INACTIVE_END));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }


    /** Caption button glyphs, drawn pixel by pixel; the button itself draws the 3D frame. */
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
            return 14;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(c.isEnabled() ? DARK : SHADOW);
            int ox = x + 4, oy = y + 3;
            switch (kind) {
                case CLOSE -> {
                    for (int i = 0; i < 7; i++) {
                        g.fillRect(ox + i, oy + i, 2, 1);
                        g.fillRect(ox + 6 - i, oy + i, 2, 1);
                    }
                }
                case MINIMIZE -> g.fillRect(ox, oy + 6, 6, 2);
                case MAXIMIZE -> {
                    g.drawRect(ox - 1, oy - 1, 8, 8);
                    g.drawLine(ox - 1, oy, ox + 7, oy);
                }
                case RESTORE -> {
                    g.drawRect(ox + 1, oy - 1, 5, 4);
                    g.drawLine(ox + 1, oy, ox + 6, oy);
                    g.setColor(FACE);
                    g.fillRect(ox - 1, oy + 2, 6, 5);
                    g.setColor(c.isEnabled() ? DARK : SHADOW);
                    g.drawRect(ox - 1, oy + 2, 5, 4);
                    g.drawLine(ox - 1, oy + 3, ox + 4, oy + 3);
                }
            }
        }
    }


    /** Minimised windows: a small title bar like the full one. */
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
            return new Dimension(170, 26);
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
