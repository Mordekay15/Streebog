package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.Arrays;
import java.util.List;


/**
 * The "classic" 90s look of LitoreR: the Windows 95/98 grey palette, the 16-colour VGA
 * accents and the fonts used everywhere. Call {@link #install()} once, before any window
 * is created.
 */
public final class Retro {
    // Windows 98 "Windows Standard" scheme
    public static final Color FACE = new Color(0xC0C0C0);
    public static final Color LIGHT = new Color(0xDFDFDF);
    public static final Color HIGHLIGHT = Color.WHITE;
    public static final Color SHADOW = new Color(0x808080);
    public static final Color DARK = new Color(0x0A0A0A);
    public static final Color DESKTOP = new Color(0x008080);
    public static final Color TITLE_ACTIVE = new Color(0x000080);
    public static final Color TITLE_ACTIVE_END = new Color(0x1084D0);
    public static final Color TITLE_INACTIVE = new Color(0x808080);
    public static final Color TITLE_INACTIVE_END = new Color(0xB5B5B5);
    public static final Color INFO = new Color(0xFFFFE1);

    // VGA accents
    public static final Color NAVY = new Color(0x000080);
    public static final Color MAROON = new Color(0x800000);
    public static final Color GREEN = new Color(0x008000);
    public static final Color TEAL = new Color(0x008080);
    public static final Color PURPLE = new Color(0x800080);
    public static final Color OLIVE = new Color(0x808000);

    // Backgrounds of the value boxes in the visualizations
    public static final Color PAPER = Color.WHITE;          // inputs: data block, keys
    public static final Color RESULT = INFO;                // results of a transformation
    public static final Color WORK = new Color(0xECECEC);   // intermediate cells

    private static String uiFontName = Font.DIALOG;
    private static String monoFontName = Font.MONOSPACED;

    private Retro() {
    }

    public static void install() {
        // Crisp, un-smoothed text, like the 90s. Must be set before the toolkit starts.
        System.setProperty("awt.useSystemAAFontSettings", "off");
        System.setProperty("swing.aatext", "false");

        List<String> available = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        uiFontName = firstAvailable(available, Font.DIALOG, "Microsoft Sans Serif", "MS Sans Serif", "Tahoma", "Verdana");
        monoFontName = firstAvailable(available, Font.MONOSPACED, "Lucida Console", "Courier New", "DejaVu Sans Mono");

        try {
            UIManager.setLookAndFeel(new RetroLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }
    }

    private static String firstAvailable(List<String> available, String fallback, String... names) {
        for (String name : names) {
            if (available.contains(name)) return name;
        }
        return fallback;
    }

    public static Font font(int style, int size) {
        return new Font(uiFontName, style, size);
    }

    public static Font font() {
        return font(Font.PLAIN, 12);
    }

    public static Font mono(int size) {
        return new Font(monoFontName, Font.PLAIN, size);
    }

    /** A sunken white "field" frame with a little inner padding, for value boxes. */
    public static Border fieldBorder() {
        return new CompoundBorder(Bevel.FIELD, new EmptyBorder(3, 4, 3, 4));
    }

    /** Gives every bare text box in a visualization the sunken 3D frame of a 90s field. */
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
