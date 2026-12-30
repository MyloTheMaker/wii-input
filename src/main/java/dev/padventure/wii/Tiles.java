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
        // some squares only have a picture so level makers can see them: flowers and grass on one plain colour. That colour goes
        byte[] chk = null; for (var e : arc.entrySet()) if (e.getKey().startsWith("BG_chk/")) chk = e.getValue();
        if (p != null && chk != null) for (int i = 0; i < 256 && i * 8 + 7 < chk.length; i++) { long c = 0; for (int k = 0; k < 8; k++) c |= chk[i * 8 + k]; if (c == 0) plain(p, i % 32 * CELL, i / 32 * CELL); }
        pic = p;
    }
    private static void plain(Pic p, int x, int y) {
        Map<Integer, Integer> n = new java.util.HashMap<>(); int most = 0, col = 0; for (int j = RIM; j < RIM + SIZE; j++) for (int i = RIM; i < RIM + SIZE; i++) { int c = p.px[(y + j) * p.w + x + i], k = n.merge(c, 1, Integer::sum); if (k > most) { most = k; col = c; } }
        int a = col >>> 24, r = col >> 16 & 255, g = col >> 8 & 255, b = col & 255; if (a < 16 || most < SIZE * SIZE / 7 || most > SIZE * SIZE * 97 / 100 || Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) > 10 || r > 150) return;
        int top = 0; for (int i = RIM; i < RIM + SIZE; i++) if (p.px[(y + RIM) * p.w + x + i] == col) top++; if (top < SIZE * 2 / 5) return;
        int near = 0, green = 0, bloom = 0; for (int j = RIM; j < RIM + SIZE; j++) for (int i = RIM; i < RIM + SIZE; i++) { int c = p.px[(y + j) * p.w + x + i], cr = c >> 16 & 255, cg = c >> 8 & 255, cb = c & 255; if (c != col && Math.abs(cr - r) < 12 && Math.abs(cg - g) < 12 && Math.abs(cb - b) < 12) near++; if (cg > cr + 40 && cg > cb + 40) green++; else if (Math.max(cr, Math.max(cg, cb)) - Math.min(cr, Math.min(cg, cb)) > 60) bloom++; }
        if (near > SIZE || green < SIZE * SIZE / 16 || r < 40 && bloom < 10) return;
        // only what's joined to its top edge: the dark middle of something stays
        java.util.ArrayDeque<int[]> q = new java.util.ArrayDeque<>(); for (int i = 0; i < CELL; i++) q.add(new int[]{i, 0}); for (int i = 0; i < CELL; i++) q.add(new int[]{i, RIM}); for (int j = 0; j < CELL; j++) { q.add(new int[]{0, j}); q.add(new int[]{CELL - 1, j}); q.add(new int[]{RIM, j}); q.add(new int[]{CELL - 1 - RIM, j}); }
        while (!q.isEmpty()) { int[] c = q.poll(); if (c[0] < 0 || c[1] < 0 || c[0] >= CELL || c[1] >= CELL) continue; int i = (y + c[1]) * p.w + x + c[0], v = p.px[i]; if (v >>> 24 == 0 || Math.abs((v >> 16 & 255) - r) > 8 || Math.abs((v >> 8 & 255) - g) > 8 || Math.abs((v & 255) - b) > 8) continue; p.px[i] = 0; q.add(new int[]{c[0] + 1, c[1]}); q.add(new int[]{c[0] - 1, c[1]}); q.add(new int[]{c[0], c[1] + 1}); q.add(new int[]{c[0], c[1] - 1}); }
    }
    /** where square i is on the picture: left, top, right, bottom */
    public static float[] at(int i) { float x = i % 32 * CELL + RIM, y = i / 32 * CELL + RIM; return new float[]{x / 1024, y / 256, (x + SIZE) / 1024, (y + SIZE) / 256}; }
    public static float[] frame(Pic p, int i) { int n = p.h / 32, k = Math.floorMod(i, n); return new float[]{4 / 32f, (k * 32 + 4f) / p.h, 28 / 32f, (k * 32 + 28f) / p.h}; }
}
