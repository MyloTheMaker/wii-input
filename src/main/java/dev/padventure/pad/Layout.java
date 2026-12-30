package dev.padventure.pad;

import static dev.padventure.pad.Btn.*;

import java.util.HashMap;
import java.util.Map;

/** A family of controllers: what it's called, its picture, what's printed on its buttons, and what they do unless you change it. */
public enum Layout {
    XBOX("Xbox controller", "pad_xbox", "A B X Y LB RB View Menu Guide LS RS Up Right Down Left LT RT"),
    PLAYSTATION("PlayStation controller", "pad_ps", "Cross Circle Square Triangle L1 R1 Share Options PS L3 R3 Up Right Down Left L2 R2"),
    SWITCH("Switch Pro Controller", "pad_pro", "B A Y X L R Minus Plus Home LS RS Up Right Down Left ZL ZR Shake"),
    JOYCONS("Joy-Con pair", "pad_joycon", "B A Y X L R Minus Plus Home LS RS Up Right Down Left ZL ZR Shake"),
    JOYCON_L("Joy-Con (L), sideways", "pad_joycon", "Left Down Up Right SL SR Capture Minus Home Stick RS Up Right Down Left L ZL Shake"),
    JOYCON_R("Joy-Con (R), sideways", "pad_joycon", "A X B Y SL SR Home Plus Home Stick RS Up Right Down Left R ZR Shake"),
    GAMECUBE("GameCube controller", "pad_gc", "A X B Y Z Z Z Start Start LS RS Up Right Down Left L R"),
    BONGOS("DK Bongos", "pad_drum", "Both X B Y Z Z Z Start Start LS RS Up Right Down Left L R Clap . . Left Right"),
    N64("Nintendo 64 controller", "pad_n64", "A C-Down B C-Up L R C-Left Start Home Stick C-Right Up Right Down Left Z ZR"),
    SNES("SNES controller", "pad_snes", "B A Y X L R Select Start Home LS RS Up Right Down Left ZL ZR"),
    WII("Wii Remote, sideways", "pad_wii", "2 B 1 A L R Minus Plus Home LS RS Up Right Down Left L2 R2 Shake"),
    WII_UP("Wii Remote, upright", "pad_wii", "A 1 B 2 L R Minus Plus Home LS RS Up Right Down Left L2 R2 Shake"),
    NUNCHUK("Wii Remote + Nunchuk", "pad_nunchuk", "A C Z 1 L 2 Minus Plus Home LS RS Up Right Down Left L2 B Shake"),
    CLASSIC("Classic Controller", "pad_classic", "b a y x L R Minus Plus Home LS RS Up Right Down Left ZL ZR Shake"),
    WIIU("Wii U Pro Controller", "pad_pro", "B A Y X L R Minus Plus Home LS RS Up Right Down Left ZL ZR"),
    GUITAR("Guitar", "pad_guitar", "Green Red Yellow Blue Tilt Orange Minus Plus Home Whammy RS Up Right Down Left L2 R2 Swing . . StrumUp StrumDown"),
    DRUMS("Drum kit", "pad_drum", "Pedal Green Yellow Blue L R Minus Plus Home LS RS Up Right Down Left L2 R2 Swing . . Red Orange"),
    TAIKO("Taiko drum", "pad_drum", "RightDrum X LeftDrum Y L R Minus Plus Home LS RS Up Right Down Left L2 R2 Swing . . LeftRim RightRim"),
    STEAM("Steam Controller", "pad_steam", "A B X Y LB RB Back Start Steam Stick RPad Up Right Down Left LT RT . . . LGrip RGrip"),
    MAT("Dance mat", "pad_retro", "A B X Y L R Select Start Home LS RS Up Right Down Left L2 R2"),
    GENERIC("Controller", "pad_retro", ""), KEYS("Keyboard", "pad_keys", ""), KEYS2("Keyboard, right side", "pad_keys", "");

    public final String title, icon;
    private final Map<Integer, String> names = new HashMap<>();
    Layout(String t, String i, String n) { title = t; icon = i; int k = 0; for (String s : n.split(" ")) { if (!s.isEmpty() && !s.equals(".")) names.put(k, s); k++; } }
    public String name(int c) {
        if (c >= KEY) return Keys.name(c - KEY);
        if (c >= AXIS) return "Axis " + ((c - AXIS) / 2 + 1) + ((c & 1) == 0 ? "-" : "+");
        if (c >= RAW) return "Button " + (c - RAW + 1);
        return names.getOrDefault(c, c < 0 ? "-" : "#" + c);
    }

    /** the order of Ctl's buttons */
    public static final String[] ACTIONS = {"Jump", "Run / use power", "Spin", "Spare item", "Pause", "Up", "Down", "Left", "Right", "Menu: OK", "Menu: back", "Menu: extra", "Menu: more", "Page left", "Page right"};
    private static final int[][] USUAL = {{SOUTH, NORTH}, {WEST}, {EAST, R1, R2, SHAKE}, {SELECT, L1, L2}, {START}, {UP}, {DOWN}, {LEFT}, {RIGHT}, {SOUTH}, {EAST}, {WEST}, {NORTH}, {L1, L2}, {R1, R2}};
    private static int[][] with(Object... o) { int[][] m = USUAL.clone(); for (int i = 0; i < o.length; i += 2) m[(Integer) o[i]] = (int[]) o[i + 1]; return m; }
    private static int[] a(int... c) { return c; }
    /** What does what when nobody changed anything. Nintendo's A says yes even though it's on the right. */
    public int[][] usual() {
        return switch (this) {
            case SWITCH, JOYCONS, SNES, CLASSIC, WIIU -> with(9, a(EAST), 10, a(SOUTH));
            case GAMECUBE -> with(0, a(SOUTH, NORTH), 1, a(WEST), 2, a(EAST, R2), 3, a(R1, L2), 10, a(WEST), 11, a(NORTH), 12, a(EAST), 13, a(L2), 14, a(R2));
            case N64 -> with(0, a(SOUTH), 1, a(WEST), 2, a(L2, R1, EAST), 3, a(L1, NORTH, SELECT, R3), 10, a(WEST), 11, a(NORTH), 12, a(EAST), 13, a(L1), 14, a(R1));
            case WII -> with(0, a(SOUTH), 1, a(WEST, EAST), 2, a(SHAKE, NORTH), 3, a(SELECT), 9, a(SOUTH), 10, a(WEST), 11, a(NORTH), 12, a(EAST), 13, a(SELECT), 14, a(NORTH));
            case WII_UP -> with(0, a(SOUTH), 1, a(WEST), 2, a(SHAKE, EAST), 3, a(SELECT, NORTH), 9, a(SOUTH), 10, a(WEST), 11, a(EAST), 12, a(NORTH));
            case NUNCHUK -> with(0, a(SOUTH), 1, a(WEST, R2), 2, a(SHAKE, EAST), 3, a(SELECT, NORTH), 9, a(SOUTH), 10, a(R2), 11, a(EAST), 12, a(WEST), 13, a(NORTH), 14, a(R1));
            case GUITAR -> with(0, a(X1, X2), 1, a(WEST), 2, a(NORTH, L1), 3, a(SELECT), 6, a(DOWN, R1), 7, a(LEFT, SOUTH), 8, a(RIGHT, EAST), 5, a(UP, X1), 9, a(SOUTH), 10, a(EAST), 11, a(WEST), 12, a(NORTH));
            case DRUMS -> with(0, a(SOUTH), 1, a(WEST), 2, a(NORTH), 3, a(SELECT), 6, a(DOWN), 7, a(LEFT, X1), 8, a(RIGHT, EAST, X2), 9, a(EAST), 10, a(X1), 11, a(WEST), 12, a(NORTH));
            case TAIKO -> with(0, a(SOUTH, WEST), 1, a(SELECT), 2, a(SHAKE), 7, a(LEFT, X1), 8, a(RIGHT, X2), 9, a(SOUTH), 10, a(WEST), 3, a());
            case BONGOS -> with(0, a(SOUTH), 1, a(), 2, a(SHAKE), 3, a(R1), 7, a(LEFT, X1), 8, a(RIGHT, X2), 9, a(SOUTH, SHAKE), 10, a(R1), 11, a(), 12, a());
            case STEAM -> with(1, a(WEST, X2), 3, a(SELECT, L1, L2, X1));
            case GENERIC, MAT -> with(0, a(RAW, SOUTH), 1, a(RAW + 1, WEST), 2, a(RAW + 2, RAW + 5, EAST), 3, a(RAW + 3, RAW + 4, NORTH), 4, a(RAW + 7, RAW + 9, START), 9, a(RAW, SOUTH), 10, a(RAW + 1, EAST), 11, a(RAW + 2), 12, a(RAW + 3), 13, a(RAW + 4), 14, a(RAW + 5));
            case KEYS -> new int[][]{k(32, 90), k(340, 88), k(67, 70), k(86, 81), k(80), k(87, 265), k(83, 264), k(65, 263), k(68, 262), k(257, 32), k(259), k(88), k(67), k(81), k(69)};
            case KEYS2 -> new int[][]{k(344, 320), k(47, 321), k(46, 322), k(44, 323), k(259), k(265), k(264), k(263), k(262), k(335, 344), k(259), k(), k(), k(), k()};
            default -> USUAL;
        };
    }
    private static int[] k(int... c) { int[] o = c.clone(); for (int i = 0; i < o.length; i++) o[i] += KEY; return o; }

    /** From what the computer says it is. */
    public static Layout guess(String name, int vendor, int product) {
        String n = name == null ? "" : name.toLowerCase();
        if (vendor == 0x057E) return switch (product) { case 0x2017 -> SNES; case 0x2019 -> N64; case 0x0337 -> GAMECUBE; case 0x2006 -> JOYCON_L; case 0x2007 -> JOYCON_R; case 0x0306 -> WII; case 0x0330 -> WIIU; default -> n.contains("gamecube") ? GAMECUBE : SWITCH; };
        if (n.contains("gamecube") || n.contains("game cube")) return GAMECUBE;
        if (n.contains("n64") || n.contains("nintendo 64")) return N64;
        if (n.contains("snes") || n.contains("super nintendo") || n.contains("nes ") || n.contains("sfc") || n.contains("famicom")) return SNES;
        if (n.contains("joy-con") || n.contains("joycon")) return n.contains("(l)") || n.contains("left") ? JOYCON_L : n.contains("(r)") || n.contains("right") ? JOYCON_R : JOYCONS;
        if (n.contains("wii u")) return WIIU;
        if (vendor == 0x054C || n.contains("playstation") || n.matches(".*\\bps[1-5]\\b.*") || n.contains("dualshock") || n.contains("dualsense") || n.contains("sixaxis")) return PLAYSTATION;
        if (vendor == 0x28DE || n.contains("steam")) return STEAM;
        if (n.contains("switch") || n.contains("pro controller")) return SWITCH;
        if (n.contains("guitar") || n.contains("les paul") || n.contains("stratocaster")) return GUITAR;
        if (n.contains("drum")) return DRUMS;
        if (n.contains("dance") || n.contains("ddr")) return MAT;
        return XBOX;
    }
}
