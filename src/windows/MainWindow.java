package windows;

import algorithms.*;
import ciphers.CipherHolder;
import hashfunctions.HashFunctionHolder;
import hashfunctions.Streebog;
import ui.*;
import visuals.MenuItemConstructor;
import widgets.*;

import javax.swing.*;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.beans.PropertyVetoException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;


public class MainWindow extends JFrame {
    private final JDesktopPane desktop = new JDesktopPane();
    private final StatusBar statusBar = new StatusBar();

    private final List<CipherHolder> ciphers;
    private final List<HashFunctionHolder> hashfunctions = List.of(new HashFunctionHolder(Streebog.class));
    private final List<Class<? extends Algorithm>> algorithms = List.of(ECB.class, CBC.class, CFB.class, CTR.class, OFB.class);

    /** Commands that need an open file; greyed out when there is none. */
    private final List<Component> fileCommands = new ArrayList<>();
    /** The CRT effect laid over the whole window. */
    private final Scanlines scanlines = new Scanlines(Retro.scanlines());
    private String lastInfo;

    // Items the toolbar and the Welcome screen trigger.
    private JMenuItem newText, openText, readme, hashItem, kuznyechikRound, magmaRound, streebogVisual;

    public MainWindow(String name, CipherHolder... holders) {
        super(name);
        ciphers = Arrays.asList(holders);
        try {
            setIconImage(HudIcons.image(HudIcons.KEY, 2));
            setJMenuBar(createMenuBar());
            JPanel content = new JPanel(new BorderLayout());
            content.add(createToolBar(), BorderLayout.NORTH);
            content.add(desktop, BorderLayout.CENTER);
            content.add(statusBar, BorderLayout.SOUTH);
            setContentPane(scanlines.wrap(content));
            setDefaultCloseOperation(EXIT_ON_CLOSE);

            new Timer(300, e -> trackActiveWindow()).start();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, e.getMessage(), "Application initialization error", JOptionPane.ERROR_MESSAGE);
        }
    }


    // ----------------------------------------------------------------- menus

    private static String modeName(Class<? extends Algorithm> algorithm) {
        return switch (algorithm.getSimpleName()) {
            case "ECB" -> "Electronic Codebook (ECB)";
            case "CBC" -> "Cipher Block Chaining (CBC)";
            case "CFB" -> "Cipher Feedback (CFB)";
            case "CTR" -> "Counter (CTR)";
            case "OFB" -> "Output Feedback (OFB)";
            default -> algorithm.getSimpleName();
        };
    }

    private static <T extends JComponent> T hint(T item, String text) {
        item.putClientProperty(StatusBar.HINT, text);
        return item;
    }

    private static JMenu menu(String text, int mnemonic) {
        JMenu menu = new JMenu(Hud.caps(text));
        menu.setMnemonic(mnemonic);
        return menu;
    }

    private MenuItemConstructor items() {
        return MenuItemConstructor.get(desktop);
    }

    private JMenuItem fileItem(String text, HudIcons icon, String hintText, Callable<FileFrame> create) {
        JMenuItem item = items().fileCreateItem(text, create);
        if (icon != null) item.setIcon(HudIcons.get(icon));
        return hint(item, hintText);
    }

    /** Fills a menu or pop-up with one sub-menu per cipher, each with the five modes. */
    private void cipherModes(Consumer<JMenuItem> target, String verb, MenuItemConstructor.Mode mode) {
        for (CipherHolder cipher : ciphers) {
            JMenu sub = hint(new JMenu(cipher.getName()), verb + " the active file with " + cipher.getName());
            for (Class<? extends Algorithm> algorithm : algorithms) {
                AlgorithmHolder holder = new AlgorithmHolder(algorithm, cipher);
                sub.add(hint(items().encodeDecodeItem(modeName(algorithm), holder, mode),
                        verb + " the active file with " + cipher.getName() + " in " + modeName(algorithm) + " mode"));
            }
            target.accept(sub);
        }
    }

    private void signItems(Consumer<JMenuItem> target) {
        for (CipherHolder cipher : ciphers) {
            target.accept(hint(items().subscribeItem("CMAC with " + cipher.getName(), cipher),
                    "Compute a CMAC tag of the active file with the " + cipher.getName() + " cipher"));
        }
    }

    private void visualizationItems(Consumer<JMenuItem> target, boolean keepReferences) {
        JMenu kuz = hint(new JMenu("Kuznyechik cipher"), "Step through the Kuznyechik block cipher");
        JMenuItem kRound = hint(items().visualizeKuznyechikRoundItem("Round transformation", ciphers.get(0)),
                "Watch the X, S and L transformations of one Kuznyechik round");
        kuz.add(kRound);
        kuz.add(hint(items().visualizeExpandKeyItem("Key expansion", ciphers.get(0)),
                "Watch how the 10 round keys of Kuznyechik are derived from the secret key"));
        JMenuItem register = items().visualizeRegister("Shift register", ciphers.get(0));
        register.setEnabled(false);
        kuz.add(hint(register, "Not available yet"));

        JMenu magma = hint(new JMenu("Magma cipher"), "Step through the Magma block cipher");
        JMenuItem mRound = hint(items().visualizeMagmaRoundItem("Round transformation", ciphers.get(1)),
                "Follow one Feistel round of Magma: add the key, S-boxes, shift by 11, XOR");
        magma.add(mRound);
        magma.add(hint(items().visualizeMagmaKeyItem("Key expansion", ciphers.get(1)),
                "Watch the round key schedule of all 32 Magma rounds"));

        JMenu hash = hint(new JMenu("Hash functions"), "Step through a hash function");
        JMenuItem streebog = hint(items().visualizeStreebogItem("Streebog-256", 256, hashfunctions.get(0)),
                "A guided three-stage walkthrough of Streebog-256 over the active file");
        hash.add(streebog);

        target.accept(kuz);
        target.accept(magma);
        target.accept(hash);
        if (keepReferences) {
            kuznyechikRound = kRound;
            magmaRound = mRound;
            streebogVisual = streebog;
        }
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        // File
        JMenu file = menu("File", KeyEvent.VK_F);
        JMenu create = hint(menu("New", KeyEvent.VK_N), "Create a new file");
        newText = fileItem("Text file", HudIcons.TEXT, "Create an empty text file", TextFileFrame::createEmpty);
        newText.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        create.add(newText);
        create.add(fileItem("Binary file", HudIcons.BINARY, "Create an empty binary file, edited as hex", BinaryFileFrame::createEmpty));

        JMenu open = hint(menu("Open", KeyEvent.VK_O), "Open a file from disk");
        openText = fileItem("Text file (.txt)...", HudIcons.TEXT, "Open a file and show it as text", () -> TextFileFrame.createFromFile(this));
        openText.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        open.add(openText);
        open.add(fileItem("Binary file (.bin)...", HudIcons.BINARY, "Open a file and show its bytes as hex", () -> BinaryFileFrame.createFromFile(this)));
        open.add(fileItem("Image (.png, .bmp)...", HudIcons.IMAGE, "Open a picture; its pixels can be encrypted", () -> ImageFileFrame.createFromFile(this)));

        JMenuItem saveAs = hint(new JMenuItem("Save As...", HudIcons.get(HudIcons.SAVE)), "Save the active file to disk");
        saveAs.setMnemonic(KeyEvent.VK_A);
        saveAs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveAs.addActionListener(e -> withActiveFile(FileFrame::saveAs));
        JMenuItem hexView = hint(new JMenuItem("Toggle Hex View"), "Switch the active file between its normal view and hexadecimal bytes");
        hexView.setMnemonic(KeyEvent.VK_H);
        hexView.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK));
        hexView.addActionListener(e -> withActiveFile(FileFrame::toggleView));
        fileCommands.add(saveAs);
        fileCommands.add(hexView);

        JMenuItem exit = hint(new JMenuItem("Exit"), "Quit LitoreR");
        exit.setMnemonic(KeyEvent.VK_X);
        exit.addActionListener(e -> dispatchEvent(new java.awt.event.WindowEvent(this, java.awt.event.WindowEvent.WINDOW_CLOSING)));

        file.add(create);
        file.add(open);
        file.addSeparator();
        file.add(saveAs);
        file.add(hexView);
        file.addSeparator();
        file.add(exit);

        // Encryption, Decryption
        JMenu encrypt = menu("Encryption", KeyEvent.VK_E);
        cipherModes(encrypt::add, "Encrypt", MenuItemConstructor.Mode.ENCRYPT);
        JMenu decrypt = menu("Decryption", KeyEvent.VK_D);
        cipherModes(decrypt::add, "Decrypt", MenuItemConstructor.Mode.DECRYPT);

        // Authentication
        JMenu authentication = menu("Authentication", KeyEvent.VK_U);
        JMenu signing = hint(menu("Signing (CMAC)", KeyEvent.VK_S), "Compute a message authentication code with a block cipher");
        signItems(signing::add);
        JMenu hashing = hint(menu("Hashing", KeyEvent.VK_H), "Compute a hash of the active file");
        hashItem = hint(items().streebogItem("Streebog-256", 256, hashfunctions.get(0)), "Compute the Streebog-256 hash of the active file");
        hashing.add(hashItem);
        JMenu hmac = hint(menu("HMAC", KeyEvent.VK_M), "Keyed hash of the active file");
        hmac.add(hint(items().HMACItem("HMAC-256 (Streebog)", 256), "Compute HMAC-256 over Streebog with a key you type"));
        authentication.add(signing);
        authentication.add(hashing);
        authentication.add(hmac);

        // Visualization
        JMenu visualization = menu("Visualization", KeyEvent.VK_V);
        visualizationItems(visualization::add, true);

        // Analysis
        JMenu analysis = menu("Analysis", KeyEvent.VK_A);
        JMenu keySearch = hint(menu("Brute-Force Key Search", KeyEvent.VK_B),
                "Recover unknown key bytes (marked with *) by trying every value");
        for (CipherHolder cipher : ciphers) {
            JMenu sub = new JMenu(cipher.getName());
            for (Class<? extends Algorithm> algorithm : algorithms) {
                sub.add(hint(items().analyzeItem(modeName(algorithm), new AlgorithmHolder(algorithm, cipher)),
                        "Search the * bytes of a " + cipher.getName() + " key that decrypts the active file to readable text"));
            }
            keySearch.add(sub);
        }
        analysis.add(keySearch);
        analysis.addSeparator();
        for (String[] group : new String[][]{
                {"Attacks on the block cipher", "Differential cryptanalysis", "Linear cryptanalysis"},
                {"Attacks on the cipher mode", "Electronic Codebook (ECB)", "Cipher Block Chaining (CBC)"},
                {"Attacks on hash functions", "Rainbow table attack", "Birthday attack"},
                {"Tools", "Hamming distance"}}) {
            JMenu sub = hint(new JMenu(group[0]), "Coming in a later version");
            for (int i = 1; i < group.length; i++) {
                JMenuItem item = hint(new JMenuItem(group[i]), "Coming in a later version");
                item.setEnabled(false);
                sub.add(item);
            }
            analysis.add(sub);
        }

        bar.add(file);
        bar.add(encrypt);
        bar.add(decrypt);
        bar.add(authentication);
        bar.add(visualization);
        bar.add(analysis);
        bar.add(createWindowMenu());
        bar.add(createHelpMenu());
        return bar;
    }

    private JMenu createWindowMenu() {
        JMenu window = menu("Window", KeyEvent.VK_W);
        window.addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                window.removeAll();
                window.add(hint(action("Cascade", KeyEvent.VK_C, e1 -> cascade()), "Arrange the windows so they overlap"));
                window.add(hint(action("Tile", KeyEvent.VK_T, e1 -> tile()), "Arrange the windows side by side"));
                window.add(hint(action("Minimize All", KeyEvent.VK_M, e1 -> forEachFrame(f -> setIcon(f, true))), "Minimize every window"));
                window.add(hint(action("Close All", KeyEvent.VK_A, e1 -> forEachFrame(JInternalFrame::doDefaultCloseAction)), "Close every window (asks to save changes)"));
                window.addSeparator();
                JCheckBoxMenuItem crt = new JCheckBoxMenuItem("CRT Scanlines", scanlines.isEnabled());
                crt.setMnemonic(KeyEvent.VK_S);
                crt.addActionListener(e1 -> {
                    scanlines.setEnabled(crt.isSelected());
                    Retro.setScanlines(crt.isSelected());
                });
                window.add(hint(crt, "Show or hide the scanlines of the old monitor"));
                JInternalFrame[] frames = desktop.getAllFrames();
                if (frames.length > 0) window.addSeparator();
                for (int i = 0; i < frames.length; i++) {
                    JInternalFrame f = frames[i];
                    JRadioButtonMenuItem item = new JRadioButtonMenuItem((i + 1) + " " + f.getTitle(), f.isSelected());
                    if (i < 9) item.setMnemonic(KeyEvent.VK_1 + i);
                    item.addActionListener(e1 -> activate(f));
                    window.add(item);
                }
            }

            @Override
            public void menuDeselected(MenuEvent e) {
            }

            @Override
            public void menuCanceled(MenuEvent e) {
            }
        });
        return window;
    }

    private JMenu createHelpMenu() {
        JMenu help = menu("Help", KeyEvent.VK_H);
        readme = items().fileCreateItem("ReadMe", TextFileFrame::createReadme);
        readme.setIcon(HudIcons.get(HudIcons.HELP));
        readme.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        help.add(hint(readme, "Open the short introduction to LitoreR"));
        help.add(hint(action("Welcome Screen", KeyEvent.VK_W, e -> showWelcome()), "Show the start screen with quick links"));
        help.addSeparator();
        help.add(hint(action("About LitoreR...", KeyEvent.VK_A, e -> RetroDialogs.about(this)), "Version and memory information"));
        return help;
    }

    private static JMenuItem action(String text, int mnemonic, java.awt.event.ActionListener listener) {
        JMenuItem item = new JMenuItem(text);
        item.setMnemonic(mnemonic);
        item.addActionListener(listener);
        return item;
    }


    // --------------------------------------------------------------- toolbar

    private JToolBar createToolBar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.setBorder(new javax.swing.border.CompoundBorder(
                new javax.swing.border.MatteBorder(0, 0, 1, 0, Retro.LINE),
                new javax.swing.border.EmptyBorder(3, 4, 3, 4)));

        bar.add(tool("New", HudIcons.NEW, "Create an empty text file (Ctrl+N)", e -> newText.doClick(), false));
        bar.add(tool("Open", HudIcons.OPEN, "Open a file as text (Ctrl+O); more formats in File > Open", e -> openText.doClick(), false));
        bar.add(tool("Save", HudIcons.SAVE, "Save the active file (Ctrl+S)", e -> withActiveFile(FileFrame::saveAs), true));
        bar.addSeparator();
        bar.add(dropDown("Encrypt", HudIcons.LOCK, "Encrypt the active file: choose a cipher and a mode",
                p -> cipherModes(p::add, "Encrypt", MenuItemConstructor.Mode.ENCRYPT), true));
        bar.add(dropDown("Decrypt", HudIcons.UNLOCK, "Decrypt the active file: choose a cipher and a mode",
                p -> cipherModes(p::add, "Decrypt", MenuItemConstructor.Mode.DECRYPT), true));
        bar.addSeparator();
        bar.add(tool("Hash", HudIcons.HASH, "Compute the Streebog-256 hash of the active file", e -> hashItem.doClick(), true));
        bar.add(dropDown("Sign", HudIcons.SIGN, "Compute a CMAC tag of the active file", p -> signItems(p::add), true));
        bar.addSeparator();
        bar.add(dropDown("Visualize", HudIcons.MONITOR, "Step through an algorithm round by round",
                p -> visualizationItems(p::add, false), false));
        bar.add(Box.createHorizontalGlue());
        bar.add(tool("Help", HudIcons.HELP, "Open the ReadMe (F1)", e -> readme.doClick(), false));
        return bar;
    }

    private ToolButton tool(String text, HudIcons icon, String hintText, java.awt.event.ActionListener action, boolean needsFile) {
        ToolButton b = new ToolButton(text, icon, hintText, true);
        b.addActionListener(action);
        if (needsFile) fileCommands.add(b);
        return b;
    }

    /** A toolbar button that drops down a menu built on demand. */
    private ToolButton dropDown(String text, HudIcons icon, String hintText, Consumer<JPopupMenu> fill, boolean needsFile) {
        ToolButton b = new ToolButton(text + " \u25BC", icon, hintText, true);
        b.addActionListener(e -> {
            JPopupMenu popup = new JPopupMenu();
            fill.accept(popup);
            popup.show(b, 0, b.getHeight());
        });
        if (needsFile) fileCommands.add(b);
        return b;
    }


    // --------------------------------------------------------------- windows

    private FileFrame activeFile() {
        return visuals.MenuItemConstructor.currentFile(desktop);
    }

    private void withActiveFile(Consumer<FileFrame> action) {
        FileFrame file = activeFile();
        if (file == null) {
            JOptionPane.showMessageDialog(this, "Open or create a file first.", "LitoreR", JOptionPane.INFORMATION_MESSAGE);
        } else {
            action.accept(file);
        }
    }

    /** Keeps the status bar and the file commands in step with the active window. */
    private void trackActiveWindow() {
        JInternalFrame f = desktop.getSelectedFrame();
        if (f != null && (f.isClosed() || f.getParent() == null)) f = null;
        FileFrame file = activeFile();
        for (Component c : fileCommands) c.setEnabled(file != null);
        String info = f == null ? "No file open"
                : f instanceof FileFrame shown ? String.format("%s  (%,d bytes)", f.getTitle(), shown.getSizeInBytes())
                : f.getTitle();
        if (!info.equals(lastInfo)) {
            lastInfo = info;
            statusBar.setInfo(info);
        }
    }

    private void forEachFrame(Consumer<JInternalFrame> action) {
        for (JInternalFrame f : desktop.getAllFrames()) action.accept(f);
    }

    private static void setIcon(JInternalFrame f, boolean icon) {
        try {
            if (f.isIconifiable() || !icon) f.setIcon(icon);
        } catch (PropertyVetoException ignored) {
        }
    }

    private static void activate(JInternalFrame f) {
        try {
            if (f.isIcon()) f.setIcon(false);
            f.setSelected(true);
            f.toFront();
        } catch (PropertyVetoException ignored) {
        }
    }

    private List<JInternalFrame> visibleFrames() {
        List<JInternalFrame> frames = new ArrayList<>();
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (!f.isIcon()) {
                try {
                    f.setMaximum(false);
                } catch (PropertyVetoException ignored) {
                }
                frames.add(0, f);
            }
        }
        return frames;
    }

    private void cascade() {
        List<JInternalFrame> frames = visibleFrames();
        int w = desktop.getWidth() * 3 / 5, h = desktop.getHeight() * 3 / 5;
        for (int i = 0; i < frames.size(); i++) {
            int offset = (i * 24) % Math.max(24, desktop.getHeight() - h);
            JInternalFrame f = frames.get(i);
            f.setBounds(offset, offset, f.isResizable() ? w : f.getWidth(), f.isResizable() ? h : f.getHeight());
            f.toFront();
        }
    }

    private void tile() {
        List<JInternalFrame> frames = visibleFrames();
        if (frames.isEmpty()) return;
        int cols = (int) Math.ceil(Math.sqrt(frames.size()));
        int rows = (int) Math.ceil(frames.size() / (double) cols);
        int w = desktop.getWidth() / cols, h = desktop.getHeight() / rows;
        for (int i = 0; i < frames.size(); i++) {
            frames.get(i).setBounds((i % cols) * w, (i / cols) * h, w, h);
        }
    }

    private void showWelcome() {
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (f instanceof WelcomeFrame) {
                activate(f);
                return;
            }
        }
        new WelcomeFrame(List.of(
                new WelcomeFrame.Item(HudIcons.NEW, "Create a text file",
                        "Start with an empty text file. Type a message, then encrypt, hash or sign it "
                                + "with the buttons on the toolbar.", () -> newText.doClick()),
                new WelcomeFrame.Item(HudIcons.OPEN, "Open a file",
                        "Open a text file from disk. Binary files and images can be opened from File > Open.\n\n"
                                + "Tip: encrypt an image in ECB mode and look at the result.", () -> openText.doClick()),
                new WelcomeFrame.Item(HudIcons.MONITOR, "Kuznyechik round",
                        "Step through one round of Kuznyechik (GOST R 34.12-2015): the X, S and L "
                                + "transformations applied to a 128-bit block.", () -> kuznyechikRound.doClick()),
                new WelcomeFrame.Item(HudIcons.MONITOR, "Magma round",
                        "Follow one Feistel round of Magma: addition modulo 2^32 with the round key, "
                                + "S-box substitution, a cyclic shift by 11 bits and XOR.", () -> magmaRound.doClick()),
                new WelcomeFrame.Item(HudIcons.HASH, "Streebog hash",
                        "A guided three-stage walkthrough of the Streebog-256 hash function "
                                + "(GOST R 34.11-2012). Create or open a file first: it is the message.",
                        () -> streebogVisual.doClick()),
                new WelcomeFrame.Item(HudIcons.HELP, "Read the ReadMe",
                        "A short introduction to LitoreR. You can open it again at any time with F1.",
                        () -> readme.doClick())
        )).showOn(desktop);
    }

    public void display(int minWidth, int minHeight) {
        setMinimumSize(new Dimension(minWidth, minHeight));
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1440, screen.width * 9 / 10), Math.min(960, screen.height * 9 / 10));
        setLocationRelativeTo(null);
        setVisible(true);
        if (WelcomeFrame.showAtStartup()) {
            SwingUtilities.invokeLater(this::showWelcome);
        }
    }
}
