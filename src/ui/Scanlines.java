package ui;

import javax.swing.*;
import javax.swing.plaf.LayerUI;
import java.awt.*;
import java.awt.image.BufferedImage;


/**
 * The CRT effect: faint dark lines every third pixel row, laid over everything inside the
 * layer. Wrap a component with {@link #wrap(JComponent)}; switch the effect on and off with
 * {@link #setEnabled(boolean)}.
 */
public class Scanlines extends LayerUI<JComponent> {
    private static final TexturePaint LINES;

    static {
        BufferedImage img = new BufferedImage(1, 3, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 2, new Color(0, 0, 0, 70).getRGB());
        LINES = new TexturePaint(img, new Rectangle(0, 0, 1, 3));
    }

    private boolean enabled;
    private JLayer<JComponent> layer;

    public Scanlines(boolean enabled) {
        this.enabled = enabled;
    }

    public JLayer<JComponent> wrap(JComponent view) {
        layer = new JLayer<>(view, this);
        return layer;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (layer != null) layer.repaint();
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        super.paint(g, c);
        if (!enabled) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(LINES);
        g2.fillRect(0, 0, c.getWidth(), c.getHeight());
        g2.dispose();
    }
}
