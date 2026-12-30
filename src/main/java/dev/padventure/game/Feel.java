package dev.padventure.game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** How the player moves in levels that came from the Wii game. Speeds are in the original's dots a moment, sixteen to a block. */
public final class Feel implements Serializable {
    /** what's used, or null for Padventure's own way of moving */
    public static volatile Feel now = new Feel();
    public static volatile boolean wanted = true;
    static Feel on(Sim s) { return wanted && now != null && s.here().skin != null ? now : null; }

    /** walking, in between, running; first as usual, then with a star */
    public float[][] speed = {{1.5f, 2.25f, 3}, {1.5f, 2.25f, 3.5f}};
    /** how fast that changes, on ordinary ground, ice and snow: letting go while fast, letting go, letting go while turning, turning, from standing, slow, slow with run held, middling, fast */
    public float[][][] change = {{normal(), ice(), snow()}, {normal(), ice(), snow()}};
    private static float[] normal() { return new float[]{.0375f, .035f, .1f, .15f, .06f, .045f, .06f, .045f, .0325f}; }
    private static float[] ice() { return new float[]{.01f, .008f, .02f, .04f, .02f, .025f, .03f, .03f, .025f}; }
    private static float[] snow() { return new float[]{.025f, .02f, .06f, .09f, .04f, .04f, .05f, .04f, .03f}; }
    /** in the air: letting go, from standing, slow, slow with run held, middling, fast, turning */
    public float[][] air = {{.01f, .06f, .05f, .06f, .05f, .03f, .12f}, {.01f, .06f, .05f, .06f, .05f, .03f, .12f}};
    /** braking on flat ground, uphill, downhill and in the air: for ordinary ground, ice and snow, each without and with a star */
    public float[][][] turn = {{{.12f, .15f, .09f, .08f}, {.12f, .15f, .09f, .08f}}, {{.045f, .06f, .035f, .08f}, {.045f, .06f, .035f, .08f}}, {{.08f, .1f, .06f, .08f}, {.08f, .1f, .06f, .08f}}};
    /** falling: on the ground, five speeds, what pulls above each of them and below the last with the button up, and the same with it held. For everybody, and for the mini one */
    public float[][] pull = {{-.34f, 2.5f, 1.5f, .5f, -.5f, -1.5f, -.36f, -.34f, -.3f, -.25f, -.25f, -.3f, -.1f, -.1f, -.09f, -.085f, -.13f, -.2f}, {-.2f, 2, 1, .4f, -.4f, -1, -.2f, -.18f, -.15f, -.1f, -.1f, -.12f, -.075f, -.07f, -.06f, -.05f, -.06f, -.08f}};
    /** a run up makes a jump higher: from these speeds on, by so much */
    public float[] from = {.5f, 1.5f, 2.9f}, more = {0, .1f, .2f, .35f};
    /** which of it was read out of the game itself */
    public boolean speeds, falls;

    /** the enemies: how fast koopas, spinies and everybody else who just walks go, a shell that was kicked, and one that hit nothing yet */
    public float[] foes = {.5f, .5f, .5f, 2.5f, 3};
    public boolean beasts;
    /** falling, the most of that, under water, and being knocked out: up, down, aside */
    static final float DROP = -.1875f, DEEP = -.0625f, SINK = -1.5f, OUT = 3.9f, OUTFALL = 1.3f * -.1875f, ASIDE = 1.5f, BOUNCE = 3.628f + .2815f;
    /** how long a shell lies still */
    static final int ASLEEP = 511;
    static Feel foe(Ent e) { return wanted && now != null && e.from != null && e.from.p.containsKey("wii") ? now : null; }
    float walks(String type) { return foes[type.matches("roly|bones|windup") ? 0 : type.equals("spiker") ? 1 : 2] / 16; }

    // the rest is the same in every version of the game
    static final float JUMP = 3.628f, WALL_UP = 3.5f, WALL_OUT = 2.25f, FALL = -4, WALL = -2, POUND = -6, SLIDE = 4, SWIM = 1.125f, WADE = .5625f;
    /** by how steep it is: how fast one gets down, up and along it, how that slows down and speeds up */
    static final float[][] MOST = {{1, 1, 1}, {1.25f, .6875f, 1}, {1.25f, .6875f, 1}, {1.44f, .5f, 1}, {1.62f, .3f, 1}}, STOP = {{.035f, .035f, .035f}, {.0315f, .046f, .035f}, {.028f, .06f, .035f}, {.021f, .123f, .035f}, {.014f, .175f, .035f}}, GO = {{.1f, .03f, .03f}, {.04f, .03f, .03f}, {.05f, .045f, .03f}, {.07f, .12f, .03f}, {.17f, .17f, .03f}};
    static final float[] KEY = {1.1f, .9f, 1}, SLIP = {0, 0, .2f, .4f, .4f};
    static int steep(float slope) { float a = Math.abs(slope); return a < .05f ? 0 : a <= .3f ? 1 : a <= .6f ? 2 : a <= 1.1f ? 3 : 4; }
    /** 0 down, 1 up, 2 neither */
    static int way(float slope, float dir) { return Math.abs(slope) < .05f || dir == 0 ? 2 : slope * dir > 0 ? 1 : 0; }
    float jump(float v, boolean star, boolean third, boolean mini) { v = Math.abs(v); float j = JUMP + (v >= speed[star ? 1 : 0][2] - .001f ? more[3] : v < from[0] ? more[0] : v < from[1] ? more[1] : v < from[2] ? more[2] : more[3]); return j * (mini ? .8125f : 1) * (third ? 1.05f : 1); }
    float fall(float v, boolean held, boolean mini) { float[] g = pull[mini ? 1 : 0]; int k = held ? 12 : 6; for (int i = 0; i < 5; i++) if (v > g[1 + i]) return g[k + i]; return g[k + 5]; }

    // ---------------------------------------------------------------- kept as numbers
    private static List<Object> list(float[] a) { List<Object> l = new ArrayList<>(); for (float f : a) l.add((double) f); return l; }
    private static void fill(Object o, float[] a) { List<Object> l = J.list(o); if (l.size() == a.length) for (int i = 0; i < a.length; i++) a[i] = (float) J.num(l.get(i), a[i]); }
    private Map<String, float[]> all() { Map<String, float[]> m = new LinkedHashMap<>(); for (int s = 0; s < 2; s++) { m.put("speed" + s, speed[s]); m.put("air" + s, air[s]); m.put("pull" + s, pull[s]); for (int k = 0; k < 3; k++) { m.put("change" + s + k, change[s][k]); m.put("turn" + s + k, turn[k][s]); } } m.put("foes", foes); m.put("from", from); m.put("more", more); return m; }
    public Map<String, Object> json() { Map<String, Object> m = new LinkedHashMap<>(); m.put("speeds", speeds); m.put("falls", falls); m.put("beasts", beasts); all().forEach((k, v) -> m.put(k, list(v))); return m; }
    public static Feel from(Object o) { Map<String, Object> m = J.map(o); Feel f = new Feel(); f.speeds = J.yes(m.get("speeds"), false); f.falls = J.yes(m.get("falls"), false); f.beasts = J.yes(m.get("beasts"), false); f.all().forEach((k, v) -> fill(m.get(k), v)); return f; }

    // ---------------------------------------------------------------- read out of the game
    private static float at(byte[] b, int i) { return Float.intBitsToFloat((b[i] & 255) << 24 | (b[i + 1] & 255) << 16 | (b[i + 2] & 255) << 8 | b[i + 3] & 255); }
    private static boolean in(float v, float a, float b) { return v >= a && v <= b; }
    private static boolean pulls(byte[] b, int i) { if (!in(at(b, i), -2, -.02f)) return false; for (int k = 1; k < 6; k++) { if (!in(at(b, i + k * 4), -6, 6)) return false; if (k > 1 && at(b, i + k * 4) >= at(b, i + k * 4 - 4)) return false; } for (int k = 6; k < 18; k++) if (!in(at(b, i + k * 4), -2, -.004f)) return false; return true; }
    private static boolean runs(byte[] b, int i) { float l = at(b, i), m = at(b, i + 4), h = at(b, i + 8); if (!in(l, .5f, 3) || !in(h, 1.5f, 8) || !(l < h) || !(m >= l && m <= h)) return false; for (int k = 3; k < 30; k++) if (!in(at(b, i + k * 4), .0002f, 2)) return false; return true; }
    /** The game keeps what it knows about moving in two tables. They're recognised by what's in them, so it doesn't matter which country's game it is, or whether somebody changed it. Null when they aren't there. */
    public static Feel read(byte[] b) {
        Feel f = new Feel(); int n = b.length & ~3;
        for (int i = 38 * 4; i + (18 * 3 + 7) * 4 <= n && !f.falls; i += 4) {
            if (!pulls(b, i) || !pulls(b, i + 72)) continue; boolean ok = true; for (int k = 1; k <= 38 && ok; k++) ok = in(at(b, i - k * 4), 0, 4); if (!ok) continue;
            int t = i - 38 * 4; for (int s = 0; s < 2; s++) for (int k = 0; k < 7; k++) f.air[s][k] = at(b, t + (s * 7 + k) * 4); for (int g = 0; g < 3; g++) for (int s = 0; s < 2; s++) for (int k = 0; k < 4; k++) f.turn[g][s][k] = at(b, t + (14 + g * 8 + s * 4 + k) * 4);
            for (int s = 0; s < 2; s++) for (int k = 0; k < 18; k++) f.pull[s][k] = at(b, i + (s * 18 + k) * 4);
            int j = i + 54 * 4; float x = at(b, j), y = at(b, j + 4), z = at(b, j + 8); if (in(x, 0, 6) && x < y && y < z && in(z, 0, 8)) { boolean up = true; for (int k = 0; k < 4; k++) up &= in(at(b, j + 12 + k * 4), -1.5f, 2.5f); if (up) { f.from = new float[]{x, y, z}; for (int k = 0; k < 4; k++) f.more[k] = at(b, j + 12 + k * 4); } }
            f.falls = true;
        }
        // the first pair of them is Mario's: as usual, and with a star
        int best = -1; for (int i = 0; i + 240 <= n; i += 4) if (runs(b, i) && runs(b, i + 120) && at(b, i + 128) >= at(b, i + 8) - .001f) { if (best < 0) best = i; if (at(b, i + 8) == 3) { best = i; break; } }
        boolean two = best >= 0; if (best < 0) for (int i = 0; i + 120 <= n; i += 4) if (runs(b, i) && at(b, i + 8) == 3) { best = i; break; }
        if (best >= 0) { f.speeds = true; for (int s = 0; s < 2; s++) { int i = best + (two ? s * 120 : 0); for (int k = 0; k < 3; k++) f.speed[s][k] = at(b, i + k * 4); for (int g = 0; g < 3; g++) for (int k = 0; k < 9; k++) f.change[s][g][k] = at(b, i + (3 + g * 9 + k) * 4); } }
        return f.speeds || f.falls ? f : null;
    }
    private static int half(byte[] b, int i) { return (short) ((b[i] & 255) << 8 | b[i + 1] & 255); }
    /** walking speed to both sides, how fast it turns to both sides, and where it looks then: that's how everybody who walks is written down */
    private static float walk(byte[] b, boolean koopa) {
        for (int i = 0; i + 16 <= b.length; i += 4) { float v = at(b, i); if (!in(v, .05f, 6) || at(b, i + 4) != -v) continue; int t = half(b, i + 8), a = half(b, i + 12); if (t < 64 || t > 0x2000 || half(b, i + 10) != -t || a < 0x1000 || a > 0x5000 || half(b, i + 14) != -a) continue; if (!koopa || t == 0x800 && a == 0x4000) return v; }
        return 0;
    }
    /** The enemies are partly in the main program and partly in another file, which may not be there. */
    public void meet(byte[] main, byte[] more) {
        float v = walk(main, false); if (v > 0) { foes[1] = v; beasts = true; } v = more == null ? 0 : walk(more, true); if (v > 0) { foes[0] = v; beasts = true; }
        int found = -1, n = 0; for (int i = 0; i + 16 <= (main.length & ~3); i += 4) { float a = at(main, i), c = at(main, i + 8); if (in(a, 1.5f, 6) && at(main, i + 4) == -a && c > a && c <= a * 1.5f && at(main, i + 12) == -c) { n++; found = i; if (a == 2.5f && c == 3) { n = 1; break; } } } if (n == 1) { foes[3] = at(main, found); foes[4] = at(main, found + 8); beasts = true; }
    }
}
