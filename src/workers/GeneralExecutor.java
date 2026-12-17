package workers;

import utils.Conversions;
import widgets.FileFrame;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;


public class GeneralExecutor extends SwingWorker<byte[], Object> {
    private final Callable<byte[]> payload;
    private final JDesktopPane parent;
    private final Function<byte[], FileFrame> callback;
    private final String process;
    private final JDialog dialog;

    public GeneralExecutor(JDesktopPane parentComponent, String process, Callable<byte[]> payload, Function<byte[], FileFrame> callback) {
        this.parent = parentComponent;
        this.process = process;
        this.payload = payload;
        this.callback = callback;

        this.dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parentComponent), process + "...");
        JProgressBar progressBar = new JProgressBar(JProgressBar.HORIZONTAL);
        progressBar.setIndeterminate(true);
        dialog.setLayout(new FlowLayout(FlowLayout.LEFT));
        dialog.add(progressBar);
        dialog.pack();
    }

    @Override
    protected byte[] doInBackground() throws Exception {
        dialog.setVisible(true);
        return payload.call();
    }

    public static void showNoFileSelected(Component parent, String process) {
        JOptionPane.showMessageDialog(parent, process + " is impossible because no data file is selected", "Execution failed", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    protected void done() {
        dialog.setVisible(false);
        dialog.dispose();
        try {
            byte[] result = this.get();
            if (result == null) {
                JOptionPane.showMessageDialog(parent, process + " failed", "Execution failed", JOptionPane.ERROR_MESSAGE);
            } else {
                FileFrame frame = callback.apply(result);
                if (frame != null) {
                    frame.display(parent);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            String reason = cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
            JOptionPane.showMessageDialog(parent, process + " failed: " + reason, "Execution failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
