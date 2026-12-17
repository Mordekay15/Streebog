package ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.prefs.Preferences;


/**
 * The start screen, after the "Welcome to Windows 98" window: a list of big buttons on the
 * left, and a description of the one under the mouse on the right.
 */
public class WelcomeFrame extends JInternalFrame {
    private static final String SHOW_AT_STARTUP = "showWelcome";
    private static final Preferences PREFS = Preferences.userNodeForPackage(WelcomeFrame.class);

    public record Item(String[] icon, String title, String description, Runnable action) {
    }

    private final JLabel heading = new JLabel();
    private final JTextArea description = new JTextArea();

    public WelcomeFrame(List<Item> items) {
        super("Welcome", false, true, false, true);
        setFrameIcon(PixelIcons.get(PixelIcons.KEY));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout());
        content.add(banner(), BorderLayout.NORTH);

        JPanel list = new JPanel(new GridLayout(0, 1, 0, 2));
        list.setBorder(new EmptyBorder(8, 8, 8, 8));
        for (Item item : items) list.add(button(item));

        JPanel info = new JPanel(new BorderLayout(0, 8));
        info.setBackground(Color.WHITE);
        info.setBorder(new CompoundBorder(Bevel.FIELD, new EmptyBorder(12, 14, 12, 14)));
        heading.setFont(Retro.font(Font.BOLD, 15));
        heading.setForeground(Retro.NAVY);
        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(Retro.font());
        description.setOpaque(false);
        description.setBorder(null);
        info.add(heading, BorderLayout.NORTH);
        info.add(description, BorderLayout.CENTER);
        info.setPreferredSize(new Dimension(290, 10));
        showInfo("Welcome!", "LitoreR lets you look inside the GOST cryptographic standards: "
                + "the Kuznyechik and Magma block ciphers and the Streebog hash function.\n\n"
                + "Point at an item on the left to read what it does, then click it to start.\n\n"
                + "Everything is also in the menus and on the toolbar.");

        JPanel middle = new JPanel(new BorderLayout());
        middle.setBorder(new EmptyBorder(0, 0, 0, 10));
        middle.add(list, BorderLayout.WEST);
        JPanel infoWrap = new JPanel(new BorderLayout());
        infoWrap.setBorder(new EmptyBorder(8, 0, 8, 0));
        infoWrap.add(info);
        middle.add(infoWrap, BorderLayout.CENTER);
        content.add(middle, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, Retro.SHADOW),
                new CompoundBorder(new MatteBorder(1, 0, 0, 0, Color.WHITE), new EmptyBorder(6, 10, 8, 10))));
        JCheckBox startup = new JCheckBox("Show this screen each time LitoreR starts", showAtStartup());
        startup.addActionListener(e -> PREFS.putBoolean(SHOW_AT_STARTUP, startup.isSelected()));
        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        bottom.add(startup, BorderLayout.WEST);
        bottom.add(close, BorderLayout.EAST);
        content.add(bottom, BorderLayout.SOUTH);

        setContentPane(content);
        pack();
    }

    public static boolean showAtStartup() {
        try {
            return PREFS.getBoolean(SHOW_AT_STARTUP, true);
        } catch (RuntimeException e) {
            return true;
        }
    }

    private JComponent banner() {
        JPanel banner = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, Retro.NAVY, getWidth(), 0, Retro.TEAL));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        banner.setBorder(new EmptyBorder(12, 14, 12, 14));
        JLabel logo = new JLabel(PixelIcons.get(PixelIcons.KEY, 3));
        JLabel title = new JLabel("<html><span style='font-size:20pt'>Welcome to <b>LitoreR</b></span><br>"
                + "Kuznyechik &middot; Magma &middot; Streebog, one step at a time</html>");
        title.setForeground(Color.WHITE);
        banner.add(logo, BorderLayout.WEST);
        banner.add(title, BorderLayout.CENTER);
        return banner;
    }

    private JButton button(Item item) {
        JButton b = new JButton(item.title(), PixelIcons.get(item.icon(), 2));
        RetroButtonUI.makeFlat(b);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setIconTextGap(10);
        b.setFont(Retro.font(Font.BOLD, 12));
        b.setMargin(new Insets(4, 6, 4, 16));
        b.setFocusable(false);
        b.addActionListener(e -> item.action().run());
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                showInfo(item.title(), item.description());
            }
        });
        return b;
    }

    private void showInfo(String title, String text) {
        heading.setText(title);
        description.setText(text);
    }

    /** Adds the window to the desktop, centred. */
    public void showOn(JDesktopPane desktop) {
        desktop.add(this);
        Dimension size = getSize();
        setLocation(Math.max(0, (desktop.getWidth() - size.width) / 2), Math.max(0, (desktop.getHeight() - size.height) / 3));
        setVisible(true);
        try {
            setSelected(true);
        } catch (java.beans.PropertyVetoException ignored) {
        }
    }
}
