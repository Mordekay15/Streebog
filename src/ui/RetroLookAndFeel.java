package ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.*;

import static ui.Retro.*;


/**
 * Metal, re-dressed as the console of an 80s spaceship: a dark theme (which also takes
 * care of the parts we do not draw ourselves, such as the file chooser and dialog title
 * bars) plus our own buttons, scroll bars, drop-downs, gauges, text boxes and windows.
 */
public class RetroLookAndFeel extends MetalLookAndFeel {

    public RetroLookAndFeel() {
        MetalLookAndFeel.setCurrentTheme(new Theme());
    }

    @Override
    public String getName() {
        return "LitoreR HUD";
    }

    @Override
    public String getID() {
        return "LitoreRHud";
    }

    @Override
    public String getDescription() {
        return "Retro-futuristic terminal look for LitoreR";
    }

    @Override
    public boolean getSupportsWindowDecorations() {
        return true;
    }

    @Override
    public UIDefaults getDefaults() {
        UIDefaults d = super.getDefaults();

        ui(d, "ButtonUI", RetroButtonUI.class);
        ui(d, "ToggleButtonUI", RetroButtonUI.class);
        ui(d, "ScrollBarUI", RetroScrollBarUI.class);
        ui(d, "ComboBoxUI", RetroComboBoxUI.class);
        ui(d, "ProgressBarUI", RetroProgressBarUI.class);
        ui(d, "InternalFrameUI", RetroInternalFrameUI.class);
        ui(d, "DesktopIconUI", RetroInternalFrameUI.DesktopIconUI.class);
        ui(d, "DesktopPaneUI", HudDesktopUI.class);
        ui(d, "TextFieldUI", HudText.FieldUI.class);
        ui(d, "TextAreaUI", HudText.AreaUI.class);

        ColorUIResource bg = new ColorUIResource(BG);
        ColorUIResource screen = new ColorUIResource(SCREEN);
        ColorUIResource panel = new ColorUIResource(PANEL);
        ColorUIResource field = new ColorUIResource(FIELD);
        ColorUIResource amber = new ColorUIResource(AMBER);
        ColorUIResource bright = new ColorUIResource(AMBER_BRIGHT);
        ColorUIResource line = new ColorUIResource(LINE);
        ColorUIResource glow = new ColorUIResource(GLOW);
        ColorUIResource dim = new ColorUIResource(DIM);
        ColorUIResource disabled = new ColorUIResource(DISABLED);
        ColorUIResource green = new ColorUIResource(GREEN);
        ColorUIResource selection = new ColorUIResource(new Color(0x6B3A12));
        ColorUIResource selectionText = new ColorUIResource(new Color(0xFFE6C8));

        FontUIResource font = new FontUIResource(Retro.font());
        for (Object key : d.keySet().toArray()) {
            if (key instanceof String k && k.endsWith(".font")) d.put(k, font);
        }
        d.put("InternalFrame.titleFont", new FontUIResource(Retro.font(Font.BOLD, 12)));
        d.put("TextArea.font", new FontUIResource(Retro.mono(13)));
        d.put("TextPane.font", new FontUIResource(Retro.mono(13)));
        d.put("ToolTip.font", new FontUIResource(Retro.font(Font.PLAIN, 11)));

        for (String c : new String[]{"Button", "ToggleButton", "Panel", "OptionPane", "Label", "CheckBox", "RadioButton",
                "ScrollBar", "ProgressBar", "Slider", "Spinner", "TabbedPane", "SplitPane", "InternalFrame",
                "Viewport", "ScrollPane", "FileChooser", "ColorChooser", "RootPane"}) {
            d.put(c + ".background", screen);
        }
        for (String c : new String[]{"MenuBar", "ToolBar", "PopupMenu", "Menu", "MenuItem", "CheckBoxMenuItem",
                "RadioButtonMenuItem", "Separator", "ToolTip"}) {
            d.put(c + ".background", panel);
        }
        for (String c : new String[]{"Label", "CheckBox", "RadioButton", "Button", "ToggleButton", "TitledBorder.title",
                "OptionPane.message", "ToolBar", "ProgressBar", "TabbedPane", "ToolTip"}) {
            d.put(c + (c.contains(".") ? "Color" : ".foreground"), amber);
        }
        d.put("OptionPane.messageForeground", amber);
        d.put("TitledBorder.titleColor", amber);
        d.put("Label.disabledForeground", disabled);
        d.put("CheckBox.disabledText", disabled);
        d.put("RadioButton.disabledText", disabled);

        for (String c : new String[]{"TextField", "FormattedTextField", "PasswordField", "TextArea", "TextPane",
                "EditorPane", "List", "Table", "Tree", "ComboBox"}) {
            d.put(c + ".background", field);
            d.put(c + ".foreground", green);
            d.put(c + ".selectionBackground", selection);
            d.put(c + ".selectionForeground", selectionText);
            d.put(c + ".inactiveBackground", field);
            d.put(c + ".inactiveForeground", dim);
            d.put(c + ".disabledBackground", field);
            d.put(c + ".caretForeground", amber);
        }
        d.put("ComboBox.foreground", amber);
        d.put("ComboBox.selectionBackground", amber);
        d.put("ComboBox.selectionForeground", bg);
        d.put("ComboBox.buttonBackground", field);
        d.put("List.foreground", amber);
        d.put("Tree.textForeground", amber);
        d.put("Tree.textBackground", field);
        d.put("Table.gridColor", line);
        d.put("TableHeader.background", panel);
        d.put("TableHeader.foreground", amber);

        for (String c : new String[]{"Menu", "MenuItem", "CheckBoxMenuItem", "RadioButtonMenuItem"}) {
            d.put(c + ".selectionBackground", amber);
            d.put(c + ".selectionForeground", bg);
            d.put(c + ".acceleratorForeground", dim);
            d.put(c + ".acceleratorSelectionForeground", bg);
            d.put(c + ".foreground", amber);
            d.put(c + ".disabledForeground", disabled);
            d.put(c + ".border", new BorderUIResource(new EmptyBorder(4, 6, 4, 6)));
        }
        d.put("MenuBar.border", new BorderUIResource(new CompoundBorder(new MatteBorder(0, 0, 1, 0, LINE), new EmptyBorder(1, 4, 1, 4))));
        d.put("PopupMenu.border", new BorderUIResource(new CompoundBorder(new Hud.Line(AMBER, 0), new EmptyBorder(2, 1, 2, 1))));
        d.put("Separator.foreground", line);
        d.put("Separator.background", panel);
        d.put("Separator.highlight", panel);
        d.put("Separator.shadow", line);
        d.put("PopupMenuSeparator.foreground", line);
        d.put("PopupMenuSeparator.background", panel);
        d.put("CheckBox.icon", new HudText.ToggleIcon(false));
        d.put("RadioButton.icon", new HudText.ToggleIcon(true));
        d.put("CheckBoxMenuItem.checkIcon", new HudText.ToggleIcon(false));
        d.put("RadioButtonMenuItem.checkIcon", new HudText.ToggleIcon(true));

        d.put("Button.textShiftOffset", 0);
        d.put("Button.margin", new InsetsUIResource(4, 14, 4, 14));
        d.put("ToggleButton.margin", new InsetsUIResource(4, 14, 4, 14));
        d.put("Button.border", new Hud.ButtonBorder());
        d.put("ToggleButton.border", new Hud.ButtonBorder());
        d.put("Button.select", amber);
        d.put("Button.focus", bright);
        d.put("ScrollBar.width", 12);
        d.put("ScrollBar.thumb", glow);
        d.put("ScrollBar.track", screen);

        BorderUIResource fieldBorder = new BorderUIResource(new CompoundBorder(Hud.FIELD, new EmptyBorder(3, 5, 3, 5)));
        d.put("TextField.border", fieldBorder);
        d.put("FormattedTextField.border", fieldBorder);
        d.put("PasswordField.border", fieldBorder);
        d.put("ComboBox.border", new BorderUIResource(Hud.FIELD));
        d.put("ScrollPane.border", new BorderUIResource(Hud.FIELD));
        d.put("Table.scrollPaneBorder", new BorderUIResource(Hud.FIELD));
        d.put("List.border", new BorderUIResource(new EmptyBorder(0, 0, 0, 0)));
        d.put("ProgressBar.border", new BorderUIResource(new Hud.Line(LINE, 0)));
        d.put("ProgressBar.repaintInterval", 60);
        d.put("ProgressBar.cycleTime", 1800);
        d.put("ToolBar.border", new BorderUIResource(new EmptyBorder(3, 4, 3, 4)));
        d.put("TitledBorder.border", new BorderUIResource(Hud.LINE_BORDER));
        d.put("ToolTip.border", new BorderUIResource(new CompoundBorder(new Hud.Line(AMBER, 0), new EmptyBorder(3, 6, 3, 6))));
        d.put("ToolTip.foregroundInactive", amber);
        d.put("ToolTip.backgroundInactive", panel);

        d.put("Desktop.background", bg);
        d.put("InternalFrame.border", new BorderUIResource(new RetroInternalFrameUI.FrameBorder()));
        d.put("DesktopIcon.border", new BorderUIResource(new RetroInternalFrameUI.FrameBorder()));
        d.put("InternalFrame.activeTitleBackground", glow);
        d.put("InternalFrame.activeTitleForeground", bright);
        d.put("InternalFrame.inactiveTitleBackground", panel);
        d.put("InternalFrame.inactiveTitleForeground", dim);
        d.put("InternalFrame.closeIcon", new RetroInternalFrameUI.CaptionIcon(RetroInternalFrameUI.CaptionIcon.Kind.CLOSE));
        d.put("InternalFrame.iconifyIcon", new RetroInternalFrameUI.CaptionIcon(RetroInternalFrameUI.CaptionIcon.Kind.MINIMIZE));
        d.put("InternalFrame.maximizeIcon", new RetroInternalFrameUI.CaptionIcon(RetroInternalFrameUI.CaptionIcon.Kind.MAXIMIZE));
        d.put("InternalFrame.minimizeIcon", new RetroInternalFrameUI.CaptionIcon(RetroInternalFrameUI.CaptionIcon.Kind.RESTORE));
        d.put("InternalFrame.icon", HudIcons.get(HudIcons.KEY));

        // Message boxes: our line icons, and title bars that match the windows.
        d.put("OptionPane.errorIcon", HudIcons.get(HudIcons.ERROR, 2, HOT));
        d.put("OptionPane.warningIcon", HudIcons.get(HudIcons.WARNING, 2, AMBER));
        d.put("OptionPane.informationIcon", HudIcons.get(HudIcons.INFO, 2, AMBER));
        d.put("OptionPane.questionIcon", HudIcons.get(HudIcons.HELP, 2, AMBER));
        d.put("OptionPane.buttonPadding", 8);
        for (String kind : new String[]{"error", "warning", "question", "information"}) {
            String p = "OptionPane." + kind + "Dialog.";
            d.put(p + "titlePane.background", glow);
            d.put(p + "titlePane.foreground", bright);
            d.put(p + "titlePane.shadow", amber);
            d.put(p + "border.background", kind.equals("error") ? new ColorUIResource(HOT) : amber);
        }
        for (String key : new String[]{"frame", "plainDialog", "informationDialog", "errorDialog", "colorChooserDialog",
                "fileChooserDialog", "questionDialog", "warningDialog"}) {
            d.put("RootPane." + key + "Border", new BorderUIResource(new RetroInternalFrameUI.FrameBorder()));
        }
        d.put("activeCaption", glow);
        d.put("activeCaptionText", bright);
        d.put("activeCaptionBorder", amber);
        d.put("inactiveCaption", panel);
        d.put("inactiveCaptionText", dim);
        d.put("inactiveCaptionBorder", line);
        return d;
    }

    private static void ui(UIDefaults d, String id, Class<?> cls) {
        d.put(id, cls.getName());
        d.put(cls.getName(), cls);
    }


    /**
     * A dark Metal theme: "white" is the dark screen and "black" is amber, so whatever Metal
     * still draws (file chooser, dialog title bars, tables) comes out light-on-dark.
     */
    private static class Theme extends DefaultMetalTheme {
        @Override
        public String getName() {
            return "Amber Terminal";
        }

        @Override
        protected ColorUIResource getPrimary1() {
            return new ColorUIResource(AMBER);
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return new ColorUIResource(LINE);
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return new ColorUIResource(GLOW);
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return new ColorUIResource(LINE);
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return new ColorUIResource(LINE_FAINT);
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return new ColorUIResource(SCREEN);
        }

        @Override
        protected ColorUIResource getWhite() {
            return new ColorUIResource(FIELD);
        }

        @Override
        protected ColorUIResource getBlack() {
            return new ColorUIResource(AMBER);
        }

        @Override
        public ColorUIResource getMenuSelectedForeground() {
            return new ColorUIResource(BG);
        }

        @Override
        public ColorUIResource getHighlightedTextColor() {
            return new ColorUIResource(BG);
        }

        @Override
        public ColorUIResource getWindowTitleForeground() {
            return new ColorUIResource(AMBER_BRIGHT);
        }

        @Override
        public ColorUIResource getWindowTitleInactiveForeground() {
            return new ColorUIResource(DIM);
        }

        @Override
        public ColorUIResource getWindowTitleInactiveBackground() {
            return new ColorUIResource(PANEL);
        }

        @Override
        public FontUIResource getControlTextFont() {
            return new FontUIResource(Retro.font());
        }

        @Override
        public FontUIResource getMenuTextFont() {
            return new FontUIResource(Retro.font());
        }

        @Override
        public FontUIResource getSystemTextFont() {
            return new FontUIResource(Retro.font());
        }

        @Override
        public FontUIResource getUserTextFont() {
            return new FontUIResource(Retro.font());
        }

        @Override
        public FontUIResource getWindowTitleFont() {
            return new FontUIResource(Retro.font(Font.BOLD, 12));
        }
    }
}
