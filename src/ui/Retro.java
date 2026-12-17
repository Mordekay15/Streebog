package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.io.InputStream;
import java.util.Locale;
import java.util.prefs.Preferences;


/**
 * The retro-futuristic look of LitoreR: an 80s sci-fi terminal with amber line work and
 * phosphor-green data on near-black screens. Holds the palette and the fonts; call
 * {@link #install()} once, before any window is created.
 */
public final class Retro {
    // Screens, from the desktop up to raised panels
    public static final Color BG = new Color(0x090A09);
    public static final Color SCREEN = new Color(0x0F110F);
    public static final Color PANEL = new Color(0x151714);
    public static final Color FIELD = new Color(0x0B0D0B);

    // Amber line work
    public static final Color AMBER = new Color(0xFF8C2A);
    public static final Color AMBER_BRIGHT = new Color(0xFFB466);
    public static final Color LINE = new Color(0x6B3C16);
    public static final Color LINE_FAINT = new Color(0x2A190B);
    public static final Color GLOW = new Color(0x3A2210);     // amber-tinted fills: hover, highlights
    public static final Color DIM = new Color(0x8C6A4A);      // secondary text, hints
    public static final Color DISABLED = new Color(0x5A4430);

    // Data
    public static final Color GREEN = new Color(0x7CF29C);    // phosphor: ordinary values and text
    public static final Color GREEN_DIM = new Color(0x2F6B45);
    public static final Color DATA = AMBER_BRIGHT;            // values being worked on
    public static final Color HOT = new Color(0xFF5440);      // keys, rounds, alerts
    public static final Color CYAN = new Color(0x5FE3D3);
    public static final Color INK = GREEN;                    // default text in value boxes

    // Backgrounds of the value boxes in the visualizations
    public static final Color PAPER = new Color(0x120E0B);    // inputs: data block, keys
    public static final Color RESULT = new Color(0x0C130E);   // results of a transformation
    public static final Color WORK = new Color(0x141410);     // intermediate cells

    private static final Preferences PREFS = Preferences.userNodeForPackage(Retro.class);
    private static final String SCANLINES = "scanlines";

    private static String monoFamily = Font.MONOSPACED;
    private static String displayFamily = Font.MONOSPACED;

    private Retro() {
    }

    public static void install() {
        // Smooth vector lines and text, like a vector display. Must be set before the toolkit starts.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        monoFamily = load("/fonts/JetBrainsMono.ttf", Font.MONOSPACED);
        displayFamily = load("/fonts/Tektur.ttf", monoFamily);

        try {
            UIManager.setLookAndFeel(new RetroLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }
        // Dialogs get our own title bars, so they match the windows on the desktop.
        JDialog.setDefaultLookAndFeelDecorated(true);
    }

    /** Registers a bundled font and returns its family name, or the fallback if it is missing. */
    private static String load(String resource, String fallback) {
        try (InputStream in = Retro.class.getResourceAsStream(resource)) {
            if (in == null) return fallback;
            Font font = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font.getFamily(Locale.ROOT);
        } catch (Exception e) {
            return fallback;
        }
    }

    /** The interface font: a technical monospace with Cyrillic. */
    public static Font font(int style, int size) {
        return new Font(monoFamily, style, size);
    }

    public static Font font() {
        return font(Font.PLAIN, 12);
    }

    /** Values, hex dumps and file contents. */
    public static Font mono(int size) {
        return new Font(monoFamily, Font.PLAIN, size);
    }

    /** Headings: a squared-off sci-fi display face. */
    public static Font display(int size) {
        return new Font(displayFamily, Font.PLAIN, size);
    }

    public static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    public static boolean scanlines() {
        return PREFS.getBoolean(SCANLINES, true);
    }

    public static void setScanlines(boolean on) {
        PREFS.putBoolean(SCANLINES, on);
    }

    /** A thin amber frame with a little inner padding, for value boxes. */
    public static Border fieldBorder() {
        return new CompoundBorder(Hud.FIELD, new EmptyBorder(4, 6, 4, 6));
    }

    /** Gives every bare text box in a visualization the thin frame of a HUD readout. */
    public static void decorate(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTextComponent text) {
                if (!(SwingUtilities.getAncestorOfClass(JScrollPane.class, text) instanceof JScrollPane)) {
                    text.setBorder(fieldBorder());
                }
            } else if (c instanceof Container container) {
                decorate(container);
            }
        }
    }
}
