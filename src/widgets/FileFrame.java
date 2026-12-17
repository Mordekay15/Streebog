package widgets;

import ui.PixelIcons;
import ui.Retro;
import ui.RetroButtonUI;
import ui.ToolButton;
import utils.Conversions;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.InternalFrameEvent;
import javax.swing.event.InternalFrameListener;
import javax.swing.filechooser.FileFilter;
import java.awt.*;
import java.beans.PropertyVetoException;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Random;


public abstract class FileFrame extends JInternalFrame implements InternalFrameListener {
    private static final int STEP_X = 30;
    private static final int STEP_Y = 20;
    private static Point latest = new Point();
    protected static final Random generator = new Random();

    private HexTextArea bytes;
    protected JPanel container;

    protected boolean isBinary = false;
    protected Path backup = null;
    protected String name, type;
    /** True when the content differs from what is on disk (typed text, or a fresh result). */
    protected boolean modified = false;
    private final JToggleButton viewToggle = new JToggleButton("Hex");
    private final JLabel sizeLabel = new JLabel();
    private final DocumentListener changeTracker = new DocumentListener() {
        @Override
        public void insertUpdate(DocumentEvent e) {
            changed();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            changed();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
        }
    };

    protected FileFrame(String name, String type) {
        this.name = name;
        this.type = type;
        this.closable = true;
        this.maximizable = true;
        this.iconable = true;

        this.container = new JPanel(new BorderLayout());
        this.container.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(container);
        setLayout(new BorderLayout());
        add(createToolBar(), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        setFrameIcon(PixelIcons.get(switch (type) {
            case "binary" -> PixelIcons.BINARY;
            case "image" -> PixelIcons.IMAGE;
            default -> PixelIcons.TEXT;
        }));

        addInternalFrameListener(this);
        setDefaultCloseOperation(JInternalFrame.DO_NOTHING_ON_CLOSE);
    }

    private JToolBar createToolBar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        ToolButton save = new ToolButton("Save", PixelIcons.SAVE, "Save this file to disk", false);
        save.addActionListener(e -> saveAs());
        bar.add(save);
        bar.addSeparator();
        RetroButtonUI.makeFlat(viewToggle);
        viewToggle.setToolTipText("Show the raw bytes as hexadecimal");
        viewToggle.addActionListener(e -> toggleView());
        bar.add(viewToggle);
        bar.add(Box.createHorizontalGlue());
        sizeLabel.setForeground(Retro.SHADOW);
        bar.add(sizeLabel);
        bar.add(Box.createHorizontalStrut(4));
        return bar;
    }

    /** Whether this window can switch between its normal view and a hex dump. */
    public boolean canToggleView() {
        return true;
    }

    public void toggleView() {
        if (!canToggleView()) return;
        byte[] content = getByteContent();
        if (isBinary) switchToFormat(content);
        else switchToBinary(content);
        viewToggle.setSelected(isBinary);
        container.revalidate();
        container.repaint();
        updateSize();
    }

    private int sizeInBytes;

    /** The size shown in the window's toolbar and the status bar, as of the last change. */
    public int getSizeInBytes() {
        return sizeInBytes;
    }

    private void updateSize() {
        int size;
        try {
            size = getByteContent().length;
        } catch (RuntimeException e) {
            size = 0;
        }
        sizeInBytes = size;
        sizeLabel.setText(String.format("%,d byte%s", size, size == 1 ? "" : "s"));
    }

    private void changed() {
        modified = true;
        SwingUtilities.invokeLater(this::updateSize);
    }

    /** Starts tracking edits of a text component in this window. */
    protected void track(javax.swing.text.JTextComponent text) {
        text.getDocument().addDocumentListener(changeTracker);
    }

    /** Marks a freshly computed result as not yet saved. */
    protected <T extends FileFrame> T unsaved(T frame) {
        frame.modified = true;
        return frame;
    }


    protected static File getRandomFileFromResources(String path) {
        URL textFilesUrl = BinaryFileFrame.class.getResource("/files" + path);
        File[] textFiles = new File(Objects.requireNonNull(textFilesUrl).getFile()).listFiles();

        int textFileIndex = generator.nextInt(Objects.requireNonNull(textFiles).length);
        return Objects.requireNonNull(textFiles)[textFileIndex];
    }

    protected static File pickFile(FileFilter filter, Component parent) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select a file to open");
        if (filter != null) {
            fileChooser.setFileFilter(filter);
        }
        int result = fileChooser.showOpenDialog(parent);
        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile();
        } else return null;
    }

    protected static byte[] readBytesFromFile(Path path) {
        byte[] content;
        try {
            content = Files.readAllBytes(path);
        } catch (IOException e) {
            e.printStackTrace();
            content = new byte[0];
        }
        return content;
    }

    public byte[] getByteContent() {
        return bytes.getBytes();
    }

    protected byte[] getAllByteContent() {
        return bytes.getBytes();
    }

    protected void switchToBinary(byte[] content) {
        isBinary = true;
        container.removeAll();
        bytes = new HexTextArea(Conversions.hex(content), 25, 20);
        bytes.setEditable(isEditable());
        bytes.setLineWrap(true);
        bytes.setWrapStyleWord(true);
        track(bytes);
        container.add(bytes);
    }

    protected void switchToFormat(byte[] content) {
        isBinary = false;
        container.removeAll();
        String textContent = new String(content, StandardCharsets.UTF_8);
        JTextArea textArea = new JTextArea(textContent);
        textArea.setEditable(isEditable());
        container.add(textArea);
    }



    public abstract FileFrame process(byte[] processed, String code);

    protected abstract Dimension getDimension();


    protected boolean isEditable() {
        return backup == null || Files.isWritable(backup);
    }

    private void updateTitle() {
        String kind = type.substring(0, 1).toUpperCase() + type.substring(1);
        setTitle(name + " - " + kind + (isEditable() ? "" : " [Read-Only]"));
    }

    private void display(int parentWidth, int parentHeight) {
        Dimension size = getDimension();
        setSize(Math.max(size.width, 300), size.height + 34);
        updateTitle();
        viewToggle.setSelected(isBinary);
        viewToggle.setVisible(canToggleView());
        updateSize();

        int newWidth = latest.x + getWidth();
        int newHeight = latest.y + getHeight();

        if (newWidth > parentWidth || newHeight > parentHeight) latest = new Point(STEP_X, STEP_Y);
        else latest = new Point(latest.x + STEP_X, latest.y + STEP_Y);

        setLocation(latest);
        setVisible(true);
    }

    public void display(JDesktopPane parent) {
        try {
            display(parent.getWidth(), parent.getHeight());
            parent.add(this);
            parent.setSelectedFrame(this);
            setSelected(true);
        } catch (PropertyVetoException e) {
            throw new RuntimeException(e);
        }
    }

    /** Asks where to save the file and writes it. Returns false if the user cancelled or it failed. */
    public boolean saveAs() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save As");
        File suggested = backup != null ? backup.toFile() : new File(fileChooser.getCurrentDirectory(), name);
        fileChooser.setSelectedFile(suggested);

        if (fileChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        Path target = fileChooser.getSelectedFile().toPath();
        if (Files.exists(target) && !target.equals(backup)) {
            int replace = JOptionPane.showConfirmDialog(this, target.getFileName() + " already exists.\nDo you want to replace it?",
                    "Save As", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (replace != JOptionPane.YES_OPTION) return false;
        }
        try {
            Files.write(target, getAllByteContent());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The file cannot be saved:\n" + ex.getMessage(), "Save As", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        backup = target;
        name = target.getFileName().toString();
        modified = false;
        updateTitle();
        return true;
    }

    @Override
    public void internalFrameOpened(InternalFrameEvent e) {
    }

    @Override
    public void internalFrameClosing(InternalFrameEvent e) {
        if (!modified || !isEditable()) {
            dispose();
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Do you want to save the changes to " + name + "?", "LitoreR",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.NO_OPTION || (answer == JOptionPane.YES_OPTION && saveAs())) {
            dispose();
        }
    }

    @Override
    public void internalFrameActivated(InternalFrameEvent e) {
        updateSize();
    }

    @Override
    public void internalFrameClosed(InternalFrameEvent e) {
    }

    @Override
    public void internalFrameIconified(InternalFrameEvent e) {
    }

    @Override
    public void internalFrameDeiconified(InternalFrameEvent e) {
    }


    @Override
    public void internalFrameDeactivated(InternalFrameEvent e) {
    }
}
