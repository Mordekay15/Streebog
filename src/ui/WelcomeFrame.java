package ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.prefs.Preferences;


/**
 * The start screen, like the boot screen of a ship's computer: a big title with system
 * checks, lettered options on the left (press A, B, C... or click), and a "system
 * information" panel on the right that types out what the option under the mouse does.
 */
public class WelcomeFrame extends JInternalFrame {
    private static final String SHOW_AT_STARTUP = "showWelcome";
    private static final Preferences PREFS = Preferences.userNodeForPackage(WelcomeFrame.class);

    public record Item(HudIcons icon, String title, String description, Runnable action) {
    }

    private final JLabel heading = new JLabel();
    private final JTextArea description = new JTextArea();
    private final Timer typer;
    private String typing = "";
    private int typed;
    private JButton close;

    public WelcomeFrame(List<Item> items) {
        super("Welcome", false, true, false, true);
        setFrameIcon(HudIcons.get(HudIcons.KEY));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        typer = new Timer(12, e -> {
            typed = Math.min(typing.length(), typed + 3);
            description.setText(typing.substring(0, typed) + (typed < typing.length() ? "_" : ""));
            if (typed >= typing.length()) ((Timer) e.getSource()).stop();
        });

        JPanel content = new JPanel(new BorderLayout());
        content.add(banner(), BorderLayout.NORTH);

        JPanel list = new JPanel(new GridLayout(0, 1, 0, 4));
        list.setOpaque(false);
        list.setBorder(new EmptyBorder(14, 14, 14, 10));
        for (int i = 0; i < items.size(); i++) list.add(button(items.get(i), (char) ('A' + i)));

        JPanel info = new JPanel(new BorderLayout(0, 10));
        info.setBorder(new CompoundBorder(new Hud.Panel("System information"), new EmptyBorder(6, 6, 6, 6)));
        heading.setFont(Retro.display(19));
        heading.setForeground(Retro.AMBER_BRIGHT);
        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(Retro.mono(12));
        description.setForeground(Retro.GREEN);
        description.setOpaque(false);
        description.setBorder(null);
        info.add(heading, BorderLayout.NORTH);
        info.add(description, BorderLayout.CENTER);
        info.setPreferredSize(new Dimension(330, 10));
        showInfo("Welcome.", "LitoreR lets you look inside the GOST cryptographic standards: "
                + "the Kuznyechik and Magma block ciphers and the Streebog hash function.\n\n"
                + "Point at an option on the left to read what it does. Click it, or press its letter, to start.\n\n"
                + "Everything is also in the menus and on the toolbar.");

        JPanel middle = new JPanel(new BorderLayout());
        middle.add(list, BorderLayout.WEST);
        JPanel infoWrap = new JPanel(new BorderLayout());
        infoWrap.setBorder(new EmptyBorder(14, 0, 14, 14));
        infoWrap.add(info);
        middle.add(infoWrap, BorderLayout.CENTER);
        content.add(middle, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Retro.PANEL);
        bottom.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, Retro.LINE), new EmptyBorder(8, 14, 8, 14)));
        JCheckBox startup = new JCheckBox("Show this screen each time LitoreR starts", showAtStartup());
        startup.setOpaque(false);
        startup.addActionListener(e -> PREFS.putBoolean(SHOW_AT_STARTUP, startup.isSelected()));
        close = new JButton("Close");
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
        JPanel banner = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Retro.BG);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Retro.LINE_FAINT);
                for (int y = 6; y < getHeight(); y += 4) g.drawLine(0, y, getWidth(), y);
                Hud.ticks(g, 14, getHeight() - 8, getWidth() - 28, 6, Retro.LINE);
                g.setColor(Retro.LINE);
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
        banner.setBorder(new EmptyBorder(14, 16, 16, 16));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel kicker = new JLabel("WELCOME TO");
        kicker.setFont(Retro.font(Font.PLAIN, 11));
        kicker.setForeground(Retro.DIM);
        Hud.Heading name = new Hud.Heading("LITORER", 42, Retro.AMBER);
        JLabel sub = new JLabel("GOST CRYPTO LAB  //  KUZNYECHIK · MAGMA · STREEBOG");
        sub.setFont(Retro.font(Font.PLAIN, 11));
        sub.setForeground(Retro.AMBER);
        for (JComponent c : new JComponent[]{kicker, name, sub}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            titles.add(c);
        }

        JPanel checks = new JPanel(new GridLayout(0, 1, 0, 1));
        checks.setOpaque(false);
        for (String check : new String[]{"CIPHER CORE", "HASH UNIT", "KEY SCHEDULER", "ANALYSIS BAY"}) {
            JLabel l = new JLabel("<html><span style='color:#8C6A4A'>" + String.format("%-14s", check).replace(" ", ".")
                    + "</span> OK</html>");
            l.setFont(Retro.font(Font.PLAIN, 11));
            l.setForeground(Retro.GREEN);
            checks.add(l);
        }
        banner.add(titles, BorderLayout.CENTER);
        banner.add(checks, BorderLayout.EAST);
        return banner;
    }

    private JButton button(Item item, char letter) {
        JButton b = new JButton(item.title(), new TaggedIcon(letter, HudIcons.get(item.icon(), 2)));
        RetroButtonUI.makeFlat(b);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setIconTextGap(12);
        b.setFont(Retro.font(Font.BOLD, 12));
        b.setMargin(new Insets(5, 8, 5, 22));
        b.setFocusable(false);
        b.addActionListener(e -> item.action().run());
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                showInfo(item.title(), item.description());
            }
        });
        String key = "welcome-" + letter;
        JComponent root = getRootPane();
        root.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(letter), key);
        root.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(Character.toLowerCase(letter)), key);
        root.getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                b.doClick();
            }
        });
        b.setToolTipText("Press " + letter);
        return b;
    }

    private void showInfo(String title, String text) {
        if (text.equals(typing)) return;
        heading.setText(title);
        typing = text;
        typed = 0;
        typer.restart();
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
        close.requestFocusInWindow();
    }


    /** A boxed key letter in front of an icon: the "[A]" tags of the option list. */
    private record TaggedIcon(char letter, Icon icon) implements Icon {
        @Override
        public int getIconWidth() {
            return 24 + icon.getIconWidth();
        }

        @Override
        public int getIconHeight() {
            return icon.getIconHeight();
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = Retro.smooth(g.create());
            int top = y + (icon.getIconHeight() - 16) / 2;
            g2.setColor(Retro.AMBER);
            g2.drawRect(x, top, 15, 15);
            g2.setFont(Retro.font(Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            String s = String.valueOf(letter);
            g2.drawString(s, x + (16 - fm.stringWidth(s)) / 2, top + (16 - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
            icon.paintIcon(c, g, x + 24, y);
        }
    }
}
