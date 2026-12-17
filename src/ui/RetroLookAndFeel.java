package ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.*;

import static ui.Retro.*;


/**
 * Metal, re-dressed as Windows 95/98: the classic grey theme (no Ocean gradients) plus our
 * own buttons, scroll bars, drop-downs, progress bars and window frames.
 */
public class RetroLookAndFeel extends MetalLookAndFeel {

    public RetroLookAndFeel() {
        MetalLookAndFeel.setCurrentTheme(new Theme());
    }

    @Override
    public String getName() {
        return "LitoreR Classic";
    }

    @Override
    public String getID() {
        return "LitoreRClassic";
    }

    @Override
    public String getDescription() {
        return "Windows 95/98 inspired look for LitoreR";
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

        ColorUIResource face = new ColorUIResource(FACE);
        ColorUIResource white = new ColorUIResource(Color.WHITE);
        ColorUIResource black = new ColorUIResource(Color.BLACK);
        ColorUIResource navy = new ColorUIResource(NAVY);
        ColorUIResource shadow = new ColorUIResource(SHADOW);

        FontUIResource font = new FontUIResource(Retro.font());
        FontUIResource bold = new FontUIResource(Retro.font(Font.BOLD, 12));
        for (Object key : d.keySet().toArray()) {
            if (key instanceof String k && k.endsWith(".font")) d.put(k, font);
        }
        d.put("InternalFrame.titleFont", bold);
        d.put("TitledBorder.font", font);
        d.put("TextArea.font", new FontUIResource(Retro.mono(13)));

        for (String c : new String[]{"Button", "ToggleButton", "Panel", "OptionPane", "Label", "CheckBox", "RadioButton",
                "MenuBar", "ToolBar", "ScrollBar", "ProgressBar", "Slider", "Spinner", "TabbedPane", "SplitPane",
                "InternalFrame", "Viewport", "ScrollPane", "PopupMenu", "Menu", "MenuItem", "CheckBoxMenuItem",
                "RadioButtonMenuItem", "Separator", "ToolTip", "FileChooser", "ColorChooser"}) {
            d.put(c + ".background", face);
        }
        for (String c : new String[]{"TextField", "FormattedTextField", "PasswordField", "TextArea", "TextPane",
                "EditorPane", "List", "Table", "Tree", "ComboBox"}) {
            d.put(c + ".background", white);
            d.put(c + ".foreground", black);
            d.put(c + ".selectionBackground", navy);
            d.put(c + ".selectionForeground", white);
            d.put(c + ".inactiveBackground", face);
        }
        for (String c : new String[]{"Menu", "MenuItem", "CheckBoxMenuItem", "RadioButtonMenuItem"}) {
            d.put(c + ".selectionBackground", navy);
            d.put(c + ".selectionForeground", white);
            d.put(c + ".acceleratorForeground", black);
            d.put(c + ".acceleratorSelectionForeground", white);
            d.put(c + ".foreground", black);
            d.put(c + ".disabledForeground", shadow);
            d.put(c + ".border", new BorderUIResource(new EmptyBorder(3, 4, 3, 4)));
        }
        d.put("Label.foreground", black);
        d.put("Button.foreground", black);
        d.put("Button.textShiftOffset", 1);
        d.put("Button.margin", new InsetsUIResource(3, 12, 3, 12));
        d.put("ToggleButton.margin", new InsetsUIResource(3, 12, 3, 12));
        d.put("Button.border", new Bevel.ButtonBorder());
        d.put("ToggleButton.border", new Bevel.ButtonBorder());
        d.put("Button.select", face);
        d.put("Button.focus", black);
        d.put("ScrollBar.width", 16);
        d.put("ScrollBar.thumb", face);
        d.put("ScrollBar.track", face);

        BorderUIResource field = new BorderUIResource(new CompoundBorder(Bevel.FIELD, new EmptyBorder(1, 3, 1, 3)));
        d.put("TextField.border", field);
        d.put("FormattedTextField.border", field);
        d.put("PasswordField.border", field);
        d.put("ComboBox.border", new BorderUIResource(Bevel.FIELD));
        d.put("ScrollPane.border", new BorderUIResource(Bevel.FIELD));
        d.put("Table.scrollPaneBorder", new BorderUIResource(Bevel.FIELD));
        d.put("List.border", new BorderUIResource(new EmptyBorder(0, 0, 0, 0)));
        d.put("ProgressBar.border", new BorderUIResource(Bevel.STATUS));
        d.put("ProgressBar.repaintInterval", 60);
        d.put("ProgressBar.cycleTime", 1800);
        d.put("PopupMenu.border", new BorderUIResource(new CompoundBorder(Bevel.WINDOW, new EmptyBorder(1, 1, 1, 1))));
        d.put("MenuBar.border", new BorderUIResource(new EmptyBorder(1, 2, 1, 2)));
        d.put("ToolBar.border", new BorderUIResource(new EmptyBorder(2, 2, 2, 2)));
        d.put("TitledBorder.border", new BorderUIResource(Bevel.ETCHED));
        d.put("TitledBorder.titleColor", black);
        d.put("ToolTip.background", new ColorUIResource(INFO));
        d.put("ToolTip.foreground", black);
        d.put("ToolTip.border", new BorderUIResource(new CompoundBorder(new LineBorder(Color.BLACK), new EmptyBorder(1, 3, 1, 3))));
        d.put("Separator.foreground", shadow);
        d.put("Separator.background", white);
        d.put("Separator.highlight", white);
        d.put("Separator.shadow", shadow);
        d.put("PopupMenuSeparator.foreground", shadow);
        d.put("PopupMenuSeparator.background", white);

        d.put("Desktop.background", new ColorUIResource(DESKTOP));
        d.put("InternalFrame.border", new BorderUIResource(new CompoundBorder(Bevel.WINDOW, new EmptyBorder(1, 1, 1, 1))));
        d.put("DesktopIcon.border", new BorderUIResource(new CompoundBorder(Bevel.WINDOW, new EmptyBorder(1, 1, 1, 1))));
        d.put("InternalFrame.activeTitleBackground", navy);
        d.put("InternalFrame.activeTitleForeground", white);
        d.put("InternalFrame.inactiveTitleBackground", shadow);
        d.put("InternalFrame.inactiveTitleForeground", new ColorUIResource(FACE));
        d.put("InternalFrame.closeIcon", new RetroInternalFrameUI.CaptionIcon(RetroInternalFrameUI.CaptionIcon.Kind.CLOSE));
        d.put("InternalFrame.iconifyIcon", new RetroInternalFrameUI.CaptionIcon(RetroInternalFrameUI.CaptionIcon.Kind.MINIMIZE));
        d.put("InternalFrame.maximizeIcon", new RetroInternalFrameUI.CaptionIcon(RetroInternalFrameUI.CaptionIcon.Kind.MAXIMIZE));
        d.put("InternalFrame.minimizeIcon", new RetroInternalFrameUI.CaptionIcon(RetroInternalFrameUI.CaptionIcon.Kind.RESTORE));
        d.put("InternalFrame.icon", PixelIcons.get(PixelIcons.KEY));
        return d;
    }

    private static void ui(UIDefaults d, String id, Class<?> cls) {
        d.put(id, cls.getName());
        d.put(cls.getName(), cls);
    }


    private static class Theme extends DefaultMetalTheme {
        @Override
        public String getName() {
            return "Windows Standard";
        }

        @Override
        protected ColorUIResource getPrimary1() {
            return new ColorUIResource(NAVY);
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return new ColorUIResource(TITLE_ACTIVE_END);
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return new ColorUIResource(NAVY);
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return new ColorUIResource(SHADOW);
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return new ColorUIResource(SHADOW);
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return new ColorUIResource(FACE);
        }

        @Override
        public ColorUIResource getMenuSelectedForeground() {
            return new ColorUIResource(Color.WHITE);
        }

        @Override
        public ColorUIResource getHighlightedTextColor() {
            return new ColorUIResource(Color.WHITE);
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
