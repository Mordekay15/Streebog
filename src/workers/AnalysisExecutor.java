package workers;

import analysis.Analysis;
import ui.PixelIcons;
import ui.StatusBar;
import widgets.FileFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;


public class AnalysisExecutor extends SwingWorker<byte[], Object> {
    private static final class Cancelled extends RuntimeException {
        Cancelled() { super("Brute-force key search cancelled"); }
    }

    private final Analysis analysis;
    private final byte[] data;
    private final JDesktopPane parent;
    private final Function<byte[], FileFrame> callback;

    private final JDialog dialog;
    private final JProgressBar bar = new JProgressBar(0, 1000);
    private final JLabel note = new JLabel("Starting...");
    private volatile boolean cancelled;
    private long started;
    private long lastUpdate;

    public AnalysisExecutor(Analysis analysis, byte[] data, JDesktopPane parentComponent, Function<byte[], FileFrame> callback) {
        this.analysis = analysis;
        this.data = data;
        this.parent = parentComponent;
        this.callback = callback;
        this.dialog = buildDialog();
    }

    private JDialog buildDialog() {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, "Brute-Force Key Search");
        JPanel content = new JPanel(new BorderLayout(10, 8));
        content.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel text = new JLabel("Trying every value of the unknown key bytes...",
                PixelIcons.get(PixelIcons.KEY, 2), SwingConstants.LEFT);
        text.setIconTextGap(10);
        bar.setPreferredSize(new Dimension(320, 18));
        JPanel middle = new JPanel(new BorderLayout(0, 6));
        middle.add(bar, BorderLayout.NORTH);
        middle.add(note, BorderLayout.SOUTH);
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> {
            cancelled = true;
            cancel.setEnabled(false);
            note.setText("Stopping...");
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(cancel);
        content.add(text, BorderLayout.NORTH);
        content.add(middle, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        d.setContentPane(content);
        d.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        d.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) { cancel.doClick(); }
        });
        d.setResizable(false);
        d.pack();
        d.setLocationRelativeTo(owner);
        return d;
    }

    /** Shows the progress window and starts the search. */
    public void start() {
        dialog.setVisible(true);
        execute();
    }

    @Override
    public byte[] doInBackground() {
        started = System.currentTimeMillis();
        return analysis.analyze(data, (Double progress) -> {
            if (cancelled) throw new Cancelled();
            long now = System.currentTimeMillis();
            if (now - lastUpdate < 100) return;
            lastUpdate = now;
            long elapsed = now - started;
            String eta = progress > 0 && elapsed > 1000
                    ? "About " + duration((long) (elapsed / progress) - elapsed) + " left"
                    : "Estimating time left...";
            int value = (int) Math.round(progress * 1000);
            String text = String.format("%.1f%% checked. %s", progress * 100, eta);
            SwingUtilities.invokeLater(() -> {
                bar.setValue(value);
                if (!cancelled) note.setText(text);
            });
        });
    }

    private static String duration(long millis) {
        long s = Math.max(1, millis / 1000);
        if (s < 60) return s + " s";
        if (s < 3600) return (s / 60) + " min " + (s % 60) + " s";
        return (s / 3600) + " h " + (s / 60 % 60) + " min";
    }

    @Override
    protected void done() {
        dialog.dispose();
        byte[] key;
        try {
            key = get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Cancelled) {
                StatusBar.hint("Key search cancelled.");
                return;
            }
            JOptionPane.showMessageDialog(parent, "The key search failed: " + cause,
                    "Brute-Force Key Search", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (key == null) {
            JOptionPane.showMessageDialog(parent,
                    "<html>No key produced readable English or Russian text.<br>"
                            + "Check the known key bytes, the mode, the IV and the padding.</html>",
                    "Brute-Force Key Search", JOptionPane.WARNING_MESSAGE);
            return;
        }
        FileFrame frame = callback.apply(key);
        if (frame != null) frame.display(parent);
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < key.length; i++) {
            if (i > 0) hex.append(i % 16 == 0 ? "<br>" : " ");
            hex.append(String.format("%02X", key[i]));
        }
        JOptionPane.showMessageDialog(parent,
                "<html>Key found in " + duration(System.currentTimeMillis() - started) + ":<br><br><tt>"
                        + hex + "</tt><br><br>The decrypted text is open in a new window.</html>",
                "Brute-Force Key Search", JOptionPane.INFORMATION_MESSAGE, PixelIcons.get(PixelIcons.UNLOCK, 2));
    }
}
