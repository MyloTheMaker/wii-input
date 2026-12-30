package dev.padventure.wii;

import java.io.IOException;
import java.util.Map;

/** The pictures of one set of squares: 256 of them, 24 dots wide each, with a rim of 4 so nothing shows between two of them. */
public final class Tiles {
    public static final int CELL = 32, RIM = 4, SIZE = 24;
    public final Pic pic; public final Map<String, Pic> moving = new java.util.HashMap<>();
    public Tiles(Map<String, byte[]> arc) throws IOException {
        Pic p = null;
        for (var e : arc.entrySet()) if (e.getKey().startsWith("BG_tex/")) { String n = e.getKey().substring(7); byte[] b = Arc.unpack(e.getValue()); if (n.contains("_tex.bin")) { if (b.length >= 1024 * 256 * 2) p = Pic.read(b, 0, 5, 1024, 256, null); } else if (n.endsWith(".bin") && b.length >= 2048) moving.put(n, Pic.read(b, 0, 5, 32, b.length / 2 / 32, null)); }
        pic = p;
    }
    /** where square i is on the picture: left, top, right, bottom */
    public static float[] at(int i) { float x = i % 32 * CELL + RIM, y = i / 32 * CELL + RIM; return new float[]{x / 1024, y / 256, (x + SIZE) / 1024, (y + SIZE) / 256}; }
    public static float[] frame(Pic p, int i) { int n = p.h / 32, k = Math.floorMod(i, n); return new float[]{4 / 32f, (k * 32 + 4f) / p.h, 28 / 32f, (k * 32 + 28f) / p.h}; }
}
