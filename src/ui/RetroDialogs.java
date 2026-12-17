package ui;

import algorithms.Padding;
import utils.Conversions;
import utils.Generation;
import widgets.HexTextField;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;


/** The dialogs of LitoreR: parameter forms, the progress window and the About box. */
public final class RetroDialogs {
    private RetroDialogs() {
    }

    /** A readable name for a padding procedure in drop-down lists. */
    public static String describe(Padding padding) {
        return switch (padding) {
            case _OOOOOO -> "Procedure 1: zero bytes (00 00 ...)";
            case _8OOOOO -> "Procedure 2: 80 then zero bytes (always adds a block)";
            case NO_3 -> "Procedure 3";
        };
    }

    /**
     * Shows a parameter form (secret key, padding, IV, data block) with labels on the left,
     * byte counts and "Random" buttons for hex fields. {@code inputs} alternates a label and
     * its field. Returns {@link JOptionPane#OK_OPTION} or another option constant.
     */
    public static int confirmForm(Component parent, String title, List<JComponent> inputs) {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.anchor = GridBagConstraints.WEST;
        int row = 0;
        JLabel pending = null;
        for (JComponent input : inputs) {
            if (input instanceof JLabel label) {
                pending = label;
                continue;
            }
            c.gridy = row++;
            c.gridx = 0;
            c.fill = GridBagConstraints.NONE;
            c.weightx = 0;
            JLabel label = pending == null ? new JLabel("") : pending;
            if (!label.getText().endsWith(":") && !label.getText().isEmpty()) label.setText(label.getText() + ":");
            label.setLabelFor(input);
            form.add(label, c);
            pending = null;

            c.gridx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            form.add(input, c);

            c.gridx = 2;
            c.fill = GridBagConstraints.NONE;
            c.weightx = 0;
            if (input instanceof HexTextField hex && hex.getBytesLength() > 0) {
                JPanel extra = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
                if (!hex.supportsStars()) {
                    JButton random = new JButton("Random");
                    random.setToolTipText("Fill with " + hex.getBytesLength() + " random bytes");
                    random.addActionListener(e -> hex.setText(Conversions.hex(Generation.randomBytes(hex.getBytesLength()))));
                    extra.add(random);
                }
                JLabel size = new JLabel(hex.getBytesLength() + " bytes" + (hex.supportsStars() ? ", * = unknown" : ""));
                size.setForeground(Retro.DIM);
                extra.add(size);
                form.add(extra, c);
            }
            if (input instanceof JComboBox<?> combo && combo.getItemCount() > 0 && combo.getItemAt(0) instanceof Padding) {
                combo.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                        Object shown = value instanceof Padding p ? describe(p) : value;
                        return super.getListCellRendererComponent(list, shown, index, selected, focus);
                    }
                });
            }
        }
        form.setBorder(new CompoundBorder(new Hud.Panel("Parameters"), new EmptyBorder(4, 2, 6, 2)));
        return JOptionPane.showConfirmDialog(parent, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE, HudIcons.get(HudIcons.KEY, 2));
    }

    /** A small "please wait" window with an hourglass and a segmented gauge. */
    public static JDialog progress(Component parent, String message) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, message.replace("...", ""));
        JPanel content = new JPanel(new BorderLayout(12, 10));
        content.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel text = new JLabel(Hud.caps(message), HudIcons.get(HudIcons.HOURGLASS, 2), SwingConstants.LEFT);
        text.setIconTextGap(12);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        bar.setPreferredSize(new Dimension(280, 16));
        content.add(text, BorderLayout.CENTER);
        content.add(bar, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        return dialog;
    }

    /** The About box, laid out as a ship's "system information" readout. */
    public static void about(Component parent) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        Hud.Heading name = new Hud.Heading("LITORER", 34, Retro.AMBER);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(name);
        JLabel tagline = new JLabel("System information.");
        tagline.setFont(Retro.display(15));
        tagline.setForeground(Retro.AMBER_BRIGHT);
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(tagline);
        panel.add(Box.createVerticalStrut(12));
        panel.add(Hud.readout("Version", "0.2 preview"));
        panel.add(Hud.readout("Ciphers", "Kuznyechik, Magma (GOST R 34.12-2015)"));
        panel.add(Hud.readout("Hash", "Streebog (GOST R 34.11-2012)"));
        panel.add(Hud.readout("Runtime", "Java " + System.getProperty("java.version")));
        panel.add(Hud.readout("Memory", String.format("%,d KB available", Runtime.getRuntime().maxMemory() / 1024)));
        panel.add(Box.createVerticalStrut(12));
        JLabel note = new JLabel("For study only. Do not use it to protect real data.");
        note.setForeground(Retro.HOT);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(note);
        JOptionPane.showMessageDialog(parent, panel, "About LitoreR", JOptionPane.PLAIN_MESSAGE, HudIcons.get(HudIcons.KEY, 3));
    }
}
