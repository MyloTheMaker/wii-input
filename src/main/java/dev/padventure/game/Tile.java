package dev.padventure.game;

import java.util.HashMap;
import java.util.Map;

/** Everything a level's grid can be made of. Numbers from 1000 on are blocks from Minecraft itself, listed in the level. */
public enum Tile {
    AIR(""), GROUND("s"), BRICK("sb"), PRIZE("sp"), USED("s"), HARD("s"), WOOD("s"), STONE("s"), ICE("s"), CRACKED("sb"), CLOUD("o"), PLANK("o"),
    NOTE("s"), DONUT("s"), BELT_L("s"), BELT_R("s"), SLIME("s"), SPIKES("x"), LAVA("lx"), WATER("w"), SAND(""), VINE("c"), COIN(""), HIDDEN("p"),
    RED("s"), BLUE(""), SWITCH("s"), DASH_R(""), DASH_L(""), LOCK("s"), GLASS("s"), PIPE("s"),
    SLOPE_R("/"), SLOPE_L("/"), GENTLE_R1("/"), GENTLE_R2("/"), GENTLE_L1("/"), GENTLE_L2("/"),
    GRASS("d"), FLOWER("d"), BUSH("d"), FENCE("d"), TORCH("d"), CRYSTAL("d"), CABLE("d"), SCREEN("d"), BEAT_A(""), BEAT_B(""), BOOM("sb"), FLIP("sb"),
    LONG_R1("/"), LONG_R2("/"), LONG_R3("/"), LONG_R4("/"), LONG_L1("/"), LONG_L2("/"), LONG_L3("/"), LONG_L4("/"), STEEP_R1("/"), STEEP_R2("/"), STEEP_L1("/"), STEEP_L2("/"), NET("c"), HALF("/");

    public static final int BLOCKS = 1000;
    private static final Tile[] ALL = values();
    private static final Map<String, Tile> NAMES = new HashMap<>();
    static { for (Tile t : ALL) NAMES.put(t.name().toLowerCase(), t); }
    public final boolean solid, oneway, hurts, slope, deco, breaks, prize, climb;
    Tile(String f) {
        solid = f.contains("s"); oneway = f.contains("o"); hurts = f.contains("x"); slope = f.contains("/"); deco = f.contains("d"); breaks = f.contains("b"); prize = f.contains("p"); climb = f.contains("c");
    }
    public static Tile of(int i) { return i >= BLOCKS ? STONE : i < 0 || i >= ALL.length ? AIR : ALL[i]; }
    public static Tile named(String n) { return NAMES.get(n); }
    public String id() { return name().toLowerCase(); }

    /** How high the ground is at x (0 to 1) inside a slope. */
    public float top(float x) {
        x = Math.max(0, Math.min(1, x));
        return switch (this) { case SLOPE_R -> x; case SLOPE_L -> 1 - x; case GENTLE_R1 -> x / 2; case GENTLE_R2 -> .5f + x / 2; case GENTLE_L1 -> 1 - x / 2; case GENTLE_L2 -> .5f - x / 2;
            case LONG_R1, LONG_R2, LONG_R3, LONG_R4 -> (ordinal() - LONG_R1.ordinal() + x) / 4; case LONG_L1, LONG_L2, LONG_L3, LONG_L4 -> 1 - (ordinal() - LONG_L1.ordinal() + x) / 4; case STEEP_R1 -> Math.min(1, x * 2); case STEEP_R2 -> Math.max(0, x * 2 - 1); case STEEP_L1 -> Math.max(0, 1 - x * 2); case STEEP_L2 -> Math.min(1, 2 - x * 2); case HALF -> .5f; default -> 1; };
    }
    public float lean() { return switch (this) { case SLOPE_R -> 1; case SLOPE_L -> -1; case GENTLE_R1, GENTLE_R2 -> .5f; case GENTLE_L1, GENTLE_L2 -> -.5f; case LONG_R1, LONG_R2, LONG_R3, LONG_R4 -> .25f; case LONG_L1, LONG_L2, LONG_L3, LONG_L4 -> -.25f; case STEEP_R1, STEEP_R2 -> 2; case STEEP_L1, STEEP_L2 -> -2; default -> 0; }; }
}
