package dev.padventure.game;

public enum Power {
    SMALL("", 0xFFFFFF), BIG("heart", 0x6BE36B), FIRE("fire", 0xFF7A2E), ICE("ice", 0x6FD8FF), WING("wing", 0xFFE066), DRILL("drill", 0xC9A57A), MIMIC("mimic", 0xFF7AC8), BOMB("bomb", 0x8B7BFF), MINI("mini", 0xB8F2FF), ROTOR("rotor", 0xFF5C7A), SEAL("seal", 0x4F6FD8), SHELL("shell", 0x3FBF8F), HAMMER("hammer", 0xE0A030);
    /** the item that gives it, and its colour */
    public final String item; public final int color;
    Power(String i, int c) { item = i; color = c; }
    public static Power by(String item) { for (Power p : values()) if (!p.item.isEmpty() && p.item.equals(item)) return p; return null; }
}
