package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Map;


/**
 * 16x16 pixel-art icons in the 16-colour VGA palette, drawn from character maps so the
 * project needs no image files. {@link #get(String[], int)} scales them up with hard
 * pixel edges (2x gives the 32x32 icons of the Welcome screen).
 */
public final class PixelIcons {
    private static final Map<Character, Color> PALETTE = Map.ofEntries(
            Map.entry('k', new Color(0x000000)), Map.entry('w', new Color(0xFFFFFF)),
            Map.entry('g', new Color(0xC0C0C0)), Map.entry('d', new Color(0x808080)),
            Map.entry('n', new Color(0x000080)), Map.entry('b', new Color(0x0000FF)),
            Map.entry('m', new Color(0x800000)), Map.entry('r', new Color(0xFF0000)),
            Map.entry('e', new Color(0x008000)), Map.entry('G', new Color(0x00FF00)),
            Map.entry('t', new Color(0x008080)), Map.entry('c', new Color(0x00FFFF)),
            Map.entry('o', new Color(0x808000)), Map.entry('y', new Color(0xFFFF00)),
            Map.entry('p', new Color(0x800080)), Map.entry('l', new Color(0xDFDFDF)));

    public static final String[] NEW = {
            "................",
            "..kkkkkkkkk.....",
            "..kwwwwwwwkk....",
            "..kwwwwwwwkwk...",
            "..kwwwwwwwkkkk..",
            "..kwwwwwwwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kkkkkkkkkkkk..",
            "................"};

    public static final String[] TEXT = {
            "................",
            "..kkkkkkkkk.....",
            "..kwwwwwwwkk....",
            "..kwwwwwwwkwk...",
            "..kwkkkkwwkkkk..",
            "..kwwwwwwwwwwk..",
            "..kwkkkkkkkwwk..",
            "..kwwwwwwwwwwk..",
            "..kwkkkkkkwwwk..",
            "..kwwwwwwwwwwk..",
            "..kwkkkkkkkkwk..",
            "..kwwwwwwwwwwk..",
            "..kwkkkkkwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kkkkkkkkkkkk..",
            "................"};

    public static final String[] BINARY = {
            "................",
            "..kkkkkkkkk.....",
            "..kwwwwwwwkk....",
            "..kwwwwwwwkwk...",
            "..kwnwwnnwkkkk..",
            "..kwnwnwwnwwwk..",
            "..kwnwnwwnwwwk..",
            "..kwnwwnnwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kwnnwwnwwwwk..",
            "..kwnwnwnwwwwk..",
            "..kwnwnwnwwwwk..",
            "..kwnnwwnwwwwk..",
            "..kwwwwwwwwwwk..",
            "..kkkkkkkkkkkk..",
            "................"};

    public static final String[] IMAGE = {
            "................",
            ".kkkkkkkkkkkkkkk",
            ".kcccccccccccyck",
            ".kccccccccccyyyk",
            ".kccwwcccccccyck",
            ".kcwwwwcccccccck",
            ".kccccccccccccck",
            ".kccccccceccccck",
            ".kcccccceeecccck",
            ".kccecceeeeeccck",
            ".kceeeeeeeeeeeck",
            ".keeeeeeeeeeeeek",
            ".keeeeeeeeeeeeek",
            ".kkkkkkkkkkkkkkk",
            "................",
            "................"};

    public static final String[] OPEN = {
            "................",
            "................",
            "..kkkk..........",
            ".kyyyyk.........",
            "kywyywykkkkkkk..",
            "kwyyyyyyyyyyyk..",
            "kyyykkkkkkkkkkkk",
            "kyykoooooooooook",
            "kykoooooooooook.",
            "kykooooooooooko.",
            "kkoooooooooook..",
            "kkoooooooooook..",
            "kkkkkkkkkkkkk...",
            "................",
            "................",
            "................"};

    public static final String[] SAVE = {
            "................",
            ".kkkkkkkkkkkkkk.",
            ".knkwwwwwwwwknk.",
            ".knkwwwwwwwwknk.",
            ".knkwwwwwwwwknk.",
            ".knkwwwwwwwwknk.",
            ".knnkkkkkkkknnk.",
            ".knnnnnnnnnnnnk.",
            ".knnggggggggnnk.",
            ".knnggkkggggnnk.",
            ".knnggkkggggnnk.",
            ".knnggkkggggnnk.",
            ".knnggggggggnnk.",
            ".kkkkkkkkkkkkkk.",
            "................",
            "................"};

    public static final String[] LOCK = {
            "................",
            ".....kkkkkk.....",
            "....kddddddk....",
            "...kdk....kdk...",
            "...kdk....kdk...",
            "...kdk....kdk...",
            "..kkkkkkkkkkkk..",
            "..kyyyyyyyyyyk..",
            "..kywyyyyyyyok..",
            "..kyyyykkyyyok..",
            "..kyyyykkyyyok..",
            "..kyyyyykyyyok..",
            "..kyyyyyyyyyok..",
            "..kooooooooook..",
            "..kkkkkkkkkkkk..",
            "................"};

    public static final String[] UNLOCK = {
            "........kkkkkk..",
            ".......kddddddk.",
            "......kdk....kdk",
            "......kdk....kdk",
            "......kdk.......",
            "......kdk.......",
            "..kkkkkkkkkkkk..",
            "..kyyyyyyyyyyk..",
            "..kywyyyyyyyok..",
            "..kyyyykkyyyok..",
            "..kyyyykkyyyok..",
            "..kyyyyykyyyok..",
            "..kyyyyyyyyyok..",
            "..kooooooooook..",
            "..kkkkkkkkkkkk..",
            "................"};

    public static final String[] HASH = {
            "................",
            ".....nn...nn....",
            ".....nn...nn....",
            "..nnnnnnnnnnnn..",
            "..nnnnnnnnnnnn..",
            "....nn...nn.....",
            "....nn...nn.....",
            "....nn...nn.....",
            "...nn...nn......",
            ".nnnnnnnnnnnn...",
            ".nnnnnnnnnnnn...",
            "...nn...nn......",
            "...nn...nn......",
            "..nn...nn.......",
            "................",
            "................"};

    public static final String[] SIGN = {
            "................",
            ".kkkkkkkkkkkkk..",
            ".kwwwwwwwwwwwk..",
            ".kwnnnnnnnnwwk..",
            ".kwwwwwwwwwwwk..",
            ".kwkkkkkkkwwwk..",
            ".kwwwwwwwwwwwk..",
            ".kwkkkkkwwwwwk..",
            ".kwwwwwwwrrrwk..",
            ".kwwwwwwrrrrrk..",
            ".kwwwwwwrrwrrk..",
            ".kwwwwwwrrrrrk..",
            ".kkkkkkkkrrrkk..",
            ".........r.r....",
            ".........r.r....",
            "................"};

    public static final String[] MONITOR = {
            "................",
            ".kkkkkkkkkkkkkk.",
            ".kwlllllllllldk.",
            ".klkkkkkkkkkkdk.",
            ".klknnnnnnnnkdk.",
            ".klknGnnnnnnkdk.",
            ".klknGnnnGnnkdk.",
            ".klknGnGnGnnkdk.",
            ".klknGnGnGnGkdk.",
            ".klkkkkkkkkkkdk.",
            ".klllllllllllek.",
            ".kddddddddddddk.",
            ".kkkkkkkkkkkkkk.",
            ".....kddddk.....",
            "...kkkkkkkkkk...",
            "................"};

    public static final String[] HELP = {
            "................",
            ".....kkkkkk.....",
            "...kknnnnnnkk...",
            "..knnnwwwwnnnk..",
            "..knnwwnnwwnnk..",
            ".knnnnnnnwwnnnk.",
            ".knnnnnnwwnnnnk.",
            ".knnnnnwwnnnnnk.",
            ".knnnnnwwnnnnnk.",
            ".knnnnnnnnnnnnk.",
            "..knnnnwwnnnnk..",
            "..knnnnwwnnnnk..",
            "...kknnnnnnkk...",
            ".....kkkkkk.....",
            "................",
            "................"};

    public static final String[] KEY = {
            "................",
            "................",
            "................",
            "..kkkk..........",
            ".kyyyyk.........",
            "kyykkyyk........",
            "kyk..kykkkkkkkk.",
            "kyk..kyyyyyyyyyk",
            "kyykkyyooooooook",
            ".kyyyyokkkokkokk",
            "..kkkk....k..k..",
            "................",
            "................",
            "................",
            "................",
            "................"};

    public static final String[] HOURGLASS = {
            "................",
            "...kkkkkkkkkk...",
            "...kooooooook...",
            "....kwwwwwwk....",
            "....kwyyyywk....",
            ".....kwyywk.....",
            "......kyyk......",
            ".......kk.......",
            "......kwwk......",
            ".....kwwywk.....",
            "....kwwyywwk....",
            "....kwyyyywk....",
            "...kooooooook...",
            "...kkkkkkkkkk...",
            "................",
            "................"};

    private PixelIcons() {
    }

    public static Image image(String[] art, int scale) {
        BufferedImage img = new BufferedImage(16 * scale, 16 * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        for (int y = 0; y < art.length; y++) {
            String row = art[y];
            for (int x = 0; x < row.length(); x++) {
                Color c = PALETTE.get(row.charAt(x));
                if (c != null) {
                    g.setColor(c);
                    g.fillRect(x * scale, y * scale, scale, scale);
                }
            }
        }
        g.dispose();
        return img;
    }

    public static Icon get(String[] art, int scale) {
        return new ImageIcon(image(art, scale));
    }

    public static Icon get(String[] art) {
        return get(art, 1);
    }
}
