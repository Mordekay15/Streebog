package ui;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.image.BufferedImage;

import static ui.Retro.*;


/** Windows 95/98 scroll bars: dithered track, raised thumb, square arrow buttons. */
public class RetroScrollBarUI extends BasicScrollBarUI {
    private static final TexturePaint TRACK;

    static {
        BufferedImage dots = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        dots.setRGB(0, 0, HIGHLIGHT.getRGB());
        dots.setRGB(1, 1, HIGHLIGHT.getRGB());
        dots.setRGB(1, 0, FACE.getRGB());
        dots.setRGB(0, 1, FACE.getRGB());
        TRACK = new TexturePaint(dots, new Rectangle(0, 0, 2, 2));
    }

    public static ComponentUI createUI(JComponent c) {
        return new RetroScrollBarUI();
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return new ArrowButton(orientation);
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return new ArrowButton(orientation);
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setPaint(TRACK);
        g2.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) return;
        g.setColor(FACE);
        g.fillRect(r.x, r.y, r.width, r.height);
        Bevel.RAISED.paint(g, r.x, r.y, r.width, r.height);
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return new Dimension(8, 8);
    }
}
