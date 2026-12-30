package dev.padventure.view;

import dev.padventure.game.Area;
import dev.padventure.game.Ent;
import dev.padventure.game.Foe;
import dev.padventure.game.Gadget;
import dev.padventure.game.Player;
import dev.padventure.game.Sim;
import dev.padventure.game.Spawn;
import dev.padventure.game.Tile;
import java.util.List;

/** Turns a level into a mesh: ground, hills, blocks, water and what's far behind. */
public final class Stage {
    /** how far the layers are from each other */
    public static final float DEEP = 6;
    public static float z(float layer) { return -layer * DEEP; }
    /** where the tiles come from */
    public interface Grid { int at(int l, int x, int y); }

    private final Mesh m; private final Gfx g; private final Area a; private final Grid grid; private final float t;
    public boolean on = true, editing; public Sim sim;
    /** the blocks our own levels wear, when somebody wants the story to look like what they imported */
    public static volatile dev.padventure.wii.Dress wears;
    private final dev.padventure.wii.Dress worn = wears; private final dev.padventure.wii.Dress.Cut cut;
    private static final java.util.Map<Area, Object[]> LAID = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private final String theme; private int light = -1;
    private java.util.function.IntFunction<String> blocks = i -> "minecraft:stone";
    public Stage(Mesh m, Gfx g, Area a, Grid grid, float time, java.util.function.IntFunction<String> blocks) { this.m = m; this.g = g; this.a = a; this.grid = grid; t = time; theme = a.theme; this.blocks = blocks; cut = worn == null || a.skin != null || Art.now == null ? null : worn.cuts.get(theme); }
    private static final dev.padventure.wii.Cast.Look COIN = new dev.padventure.wii.Cast.Look("obj_coin", "obj_coin", "wait2", "c", -1);
    private int laid(int l, int x, int y) { if (y < 0) return dev.padventure.wii.Dress.fill(cut, x, y); Object[] o = LAID.get(a); if (o == null || o[0] != cut || ((int[][]) o[1]).length != a.layers || ((int[][]) o[1])[0].length != a.w * a.h) { int[][] p = new int[a.layers][]; for (int i = 0; i < p.length; i++) p[i] = dev.padventure.wii.Dress.wear(cut, a, i); LAID.put(a, o = new Object[]{cut, p}); } return ((int[][]) o[1])[l][y * a.w + Math.max(0, Math.min(a.w - 1, x))]; }
    /** do our own people and things show as theirs too? */
    boolean borrows() { return cut != null; }
    /** a pipe out of their squares: they're at the same place in every set */
    private boolean pipe(Spawn s, float x, float y, float z, int c) {
        if (cut == null) return false; String d = s.get("dir"); int col = switch (s.get("color")) { case "gold" -> 5; case "red" -> 10; default -> 0; }, n = Math.max(1, s.whole("len")); boolean up = d.equals("up"), dn = d.equals("down"), left = d.equals("left"); if (Art.now.square(worn.skin(cut), 0x60 + col, t) == 0) return false;
        for (int i = 0; i < n; i++) for (int k = 0; k < 2; k++) { int q = up ? (i == 0 ? 0x60 : 0x70) + k : dn ? (i == 0 ? 0x80 : 0x70) + k : left ? (i == 0 ? 0x62 : 0x63) + k * 16 : (i == 0 ? 0x64 : 0x63) + k * 16; int p = Art.now.square(worn.skin(cut), q + col, t); float[] f = Art.now.uv(); float px = up || dn ? x - 1 + k : left ? x + i : x - 1 - i, py = up ? y - 1 - i : dn ? y + i : y + 1 - k; m.tex(p); for (int e = 0; e < 17; e++) { float b = z + 1.02f - e * .125f; m.quad(px, py, b, px + 1, py, b, px + 1, py + 1, b, px, py + 1, b, f[0], f[1], f[2], f[3], e == 0 ? c : Mesh.shade(c, .88f - e * .02f)); } }
        m.tex(0); return true;
    }
    private boolean open(int l, int x, int y) { Tile k = tile(l, x, y); return k != Tile.GROUND; }
    /** One of our own squares in borrowed blocks. False when there's nothing like it, or it isn't there yet. */
    private boolean dressed(int l, int x, int y, Tile k) {
        if (cut == null) return false; boolean ground = k == Tile.GROUND || k.slope && k != Tile.HALF; int n = ground ? laid(l, x, y) : k == Tile.HARD ? 0x34 : common(k); if (n < 0 || n == 0 && !ground) return false;
        int p = Art.now.square(worn.skin(cut), ground ? n | 256 : n, t); if (p == 0) return false; float[] f = Art.now.uv(); m.tex(p); int c = light;
        if (ground) { m.quad(0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1, 1, f[0], f[1], f[2], f[3], c); if (k != Tile.GROUND || open(l, x, y + 1) || open(l, x - 1, y) || open(l, x + 1, y) || open(l, x, y - 1) && y > 0) for (int i = 1; i < 7; i++) { float z = 1 - i / 3f; m.quad(0, 0, z, 1, 0, z, 1, 1, z, 0, 1, z, f[0], f[1], f[2], f[3], Mesh.shade(c, .94f - i * .03f)); } }
        else m.box(0, 0, -.5f, 1, 1, .5f, f, f, f, c);
        m.tex(0); return true;
    }

    // ---------------------------------------------------------------- far away
    /** sky top, sky bottom, far hills, near hills */
    public static int[] sky(String theme) { return switch (theme) { case "cave" -> new int[]{0xFF10131F, 0xFF27304A, 0xFF1E2538, 0xFF2B344E}; case "desert" -> new int[]{0xFF4FB4F0, 0xFFFFE9B8, 0xFFEBB878, 0xFFD99A58}; case "snow" -> new int[]{0xFF7FB8F0, 0xFFEFF8FF, 0xFFBFD8F2, 0xFF9FC0E4}; case "sky" -> new int[]{0xFF3F8FF0, 0xFFBFE8FF, 0xFFE4F4FF, 0xFFFFFFFF}; case "castle" -> new int[]{0xFF1C0F24, 0xFF5A2340, 0xFF2E1830, 0xFF3E2038}; case "night" -> new int[]{0xFF0B0E2E, 0xFF3A3478, 0xFF1C1E4E, 0xFF272A62}; case "deep" -> new int[]{0xFF0F5FA8, 0xFF1FA0C8, 0xFF1A6FA0, 0xFF17587F}; case "volcano" -> new int[]{0xFF2A0F16, 0xFFD8502A, 0xFF5A1F22, 0xFF3A141A}; case "neon" -> new int[]{0xFF070B24, 0xFF1B2F6E, 0xFF123A5C, 0xFF0E2348}; default -> new int[]{0xFF4FA8F8, 0xFFCFF0FF, 0xFF8FD0A8, 0xFF62B878}; }; }
    public static void backdrop(Mesh m, Gfx g, String theme, float cx, float cy, float t, float odd) {
        int[] c = sky(theme).clone();
        if (odd > 0) for (int i = 0; i < 4; i++) c[i] = Mesh.mix(c[i], Mesh.shade(Models.rainbow(t * .003f + i * .16f), i < 2 ? .85f : .6f), odd * .7f);
        m.tex(0); float[] w = Sheet.at("white");
        m.free(new float[]{cx - 330, cy - 170, -150, cx + 330, cy - 170, -150, cx + 330, cy + 190, -150, cx - 330, cy + 190, -150}, new float[]{w[0], w[1], w[0], w[1], w[0], w[1], w[0], w[1]}, new int[]{c[1], c[1], c[0], c[0]});
        boolean dark = theme.equals("night") || theme.equals("cave") || theme.equals("castle");
        if (theme.equals("night")) { for (int i = 0; i < 70; i++) { float x = ((i * 73.7f) % 260) - 130, y = (i * 37.3f) % 62; m.flat("shine", cx + x, 6 + y, -148, .9f, .9f, Mesh.fade(-1, .4f + .5f * (float) Math.sin(t * .03f + i))); } m.flat("puff", cx + 46, 34, -147, 15, 15, 0xFFFFF4CF); m.flat("puff", cx + 50, 36, -146.5f, 14, 14, Mesh.mix(c[0], c[1], .3f)); }
        if (theme.equals("meadow") || theme.equals("desert") || theme.equals("snow") || theme.equals("sky")) for (int i = -4; i < 9; i++) { float x = (float) Math.floor((cx - 100) / 46) * 46 + i * 46 + (t * .012f) % 46, y = 26 + (i * i * 13 % 17); for (int k = 0; k < 4; k++) m.cube(x + k * 5.5f - 8, y + (k % 2) * 1.8f, -118 + k, 9, 4.4f + (k == 1 || k == 2 ? 3 : 0), 5, "cloud", 0xFFFFFFFF); }
        for (int layer = 0; layer < 2; layer++) {
            float z = layer == 0 ? -96 : -58, step = 3, half = layer == 0 ? 100 : 66;
            float from = (float) Math.floor((cx - half) / step) * step;
            for (float x = from; x < cx + half; x += step) {
                float h0 = ridge(theme, x, layer), h1 = ridge(theme, x + step, layer);
                int top = c[2 + layer], low = Mesh.mix(top, c[1], .55f);
                if (theme.equals("cave") || theme.equals("castle")) { if (layer == 1 && theme.equals("castle")) { h1 = h0; } }
                m.free(new float[]{x, -40, z, x + step, -40, z, x + step, h1, z, x, h0, z}, new float[]{w[0], w[1], w[0], w[1], w[0], w[1], w[0], w[1]}, new int[]{low, low, top, top});
                if (theme.equals("cave")) m.free(new float[]{x, 60 - h0, z, x + step, 60 - h1, z, x + step, 90, z, x, 90, z}, new float[]{w[0], w[1], w[0], w[1], w[0], w[1], w[0], w[1]}, new int[]{top, top, low, low});
            }
        }
        if (theme.equals("deep")) for (int i = 0; i < 26; i++) { float y = ((t * .05f + i * 11.3f) % 60) - 12; m.flat("ring", (float) Math.floor(cx / 50) * 50 + (i * 31.7f) % 110 - 55, y, -40 - i % 3 * 8, 1.2f, 1.2f, 0x60FFFFFF); }
        if (theme.equals("neon")) for (int i = 0; i < 30; i++) { float q = ((t * (.25f + i % 3 * .12f) + i * 17.3f) % 130) - 65; m.flat("chip", (float) Math.floor(cx / 10) * 10 + q, (i * 7.7f) % 34 - 2, -50 - i % 3 * 12, 3.4f, .5f, Mesh.fade(i % 3 == 0 ? 0xFF53F2FF : i % 3 == 1 ? 0xFFFF5CC8 : 0xFFFFE34D, .8f)); }
        if (theme.equals("castle") || theme.equals("volcano")) for (int i = 0; i < 24; i++) { float y = ((t * .06f + i * 9.7f) % 50) - 10; m.flat("puff", (float) Math.floor(cx / 50) * 50 + (i * 29.3f) % 110 - 55 + (float) Math.sin(t * .02f + i) * 2, y, -30 - i % 3 * 8, .5f, .5f, Mesh.fade(0xFFFF8A2E, .8f - y / 60)); }
        if (dark) return;
    }
    private static float ridge(String theme, float x, int layer) {
        double q = layer == 0 ? x * .045 : x * .08 + 2, a = layer == 0 ? 13 : 7, b = layer == 0 ? 9 : 2;
        return (float) switch (theme) { case "volcano" -> b + a * 1.5 * Math.pow(Math.abs(Math.sin(q * .8)), 2.4); case "neon" -> b + (Math.floorMod((int) Math.floor(x / 9) * 7, 5)) * (layer == 0 ? 4 : 2); case "castle" -> b + (Math.floorMod((int) Math.floor(x / 3), 2) == 0 ? 3 : 0) + (Math.floorMod((int) Math.floor(x / 18), 3) == 0 ? 10 : 0); case "snow" -> b + a * 1.2 * Math.abs(Math.asin(Math.sin(q)) / 1.57) + 2 * Math.sin(q * 3.1); case "desert" -> b - 2 + a * .7 * Math.pow(Math.abs(Math.sin(q * .7)), .6); case "sky" -> b - 14 + 3 * Math.abs(Math.sin(q * 2)) + 2 * Math.abs(Math.sin(q * 3.3)); default -> b + a * .5 * (Math.sin(q) + Math.sin(q * 2.3 + 1) * .45 + 1); };
    }

    // ---------------------------------------------------------------- the grid
    private Tile tile(int l, int x, int y) { return Tile.of(grid.at(l, Math.max(0, Math.min(a.w - 1, x)), Math.max(0, y))); }
    /** is there water in that square? */
    private boolean water(int l, int x, int y) { return tile(l, x, y) == Tile.WATER || a.wet(l, Math.max(0, Math.min(a.w - 1, x)), Math.max(0, y)); }
    private float lift(float x) { return sim == null ? 0 : sim.wave(x) * 1.1f; }
    /** Everything of one layer between those blocks. */
    public void layer(int l, int x0, int x1, int y0, int y1, int color) {
        light = color;
        float z = z(l);
        List<Sim.Bump> bumps = sim == null ? List.of() : sim.bumps;
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) {
            int id = y < 0 ? grid.at(l, Math.max(0, Math.min(a.w - 1, x)), 0) : x < 0 || x >= a.w ? grid.at(l, Math.max(0, Math.min(a.w - 1, x)), y) : grid.at(l, x, y);
            if (id == 0) continue;
            Tile k = Tile.of(id);
            if ((x < 0 || x >= a.w || y < 0) && k != Tile.GROUND && k != Tile.LAVA && k != Tile.WATER) continue;
            float up = lift(x + .5f);
            for (Sim.Bump b : bumps) if (b.layer == l && b.x == x && b.y == y) up += (float) Math.sin(b.t / 14f * Math.PI) * .42f;
            m.push().move(x, y + up, z);
            draw(l, x, y, id, k);
            if (k != Tile.WATER && k != Tile.GROUND && a.wet(l, x, y)) draw(l, x, y, Tile.WATER.ordinal(), Tile.WATER);
            m.pop();
        }
    }
    private boolean full(int l, int x, int y) { Tile k = tile(l, x, y); return k == Tile.GROUND; }
    private int depth(int l, int x, int y) { int n = 0; while (n < 5 && (y + n + 1 < a.h || theme.equals("cave") || theme.equals("castle")) && full(l, x, y + n + 1)) { n++; if (y + n + 1 >= a.h) { n = 5; break; } } int s = 0; while (s < 5 && full(l, x - s - 1, y) && full(l, x + s + 1, y) && full(l, x, y - s)) s++; return Math.min(n, s); }
    private void draw(int l, int x, int y, int id, Tile k) {
        int c = light; if (id < Tile.BLOCKS && dressed(l, x, y, k)) return;
        if (id >= Tile.BLOCKS) { float[] f = g.block(blocks.apply(id)); if (f != null) { m.tex(Gfx.BLOCKS); m.box(0, 0, -.5f, 1, 1, .5f, f, f, f, c); m.tex(0); return; } }
        switch (k) {
            case GROUND -> {
                boolean top = !full(l, x, y + 1) && !tile(l, x, y + 1).slope;
                int q = Mesh.shade(c, 1 - depth(l, x, y) * .07f);
                float[] f = Sheet.at((top ? "ground_top_" : "ground_side_") + theme);
                m.quad(0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1, 1, f[0], f[1], f[2], f[3], Mesh.shade(q, Mesh.FRONT));
                if (top) { float[] u = Sheet.at("ground_up_" + theme); m.quad(0, 1, 1, 1, 1, 1, 1, 1, -1, 0, 1, -1, u[0], u[1], u[2], u[3], Mesh.shade(c, Mesh.TOP)); }
                if (!full(l, x - 1, y) && x > 0) m.quad(0, 0, -1, 0, 0, 1, 0, 1, 1, 0, 1, -1, f[0], f[1], f[2], f[3], Mesh.shade(q, Mesh.SIDE));
                if (!full(l, x + 1, y) && x < a.w - 1) m.quad(1, 0, 1, 1, 0, -1, 1, 1, -1, 1, 1, 1, f[0], f[1], f[2], f[3], Mesh.shade(q, Mesh.SIDE));
                if (!full(l, x, y - 1) && y > 0) m.quad(0, 0, -1, 1, 0, -1, 1, 0, 1, 0, 0, 1, f[0], f[1], f[2], f[3], Mesh.shade(q, Mesh.UNDER));
                if (editing) m.quad(1, 0, -1, 0, 0, -1, 0, 1, -1, 1, 1, -1, f[0], f[1], f[2], f[3], Mesh.shade(q, Mesh.BACK));
            }
            case SLOPE_R, SLOPE_L, GENTLE_R1, GENTLE_R2, GENTLE_L1, GENTLE_L2 -> slab(0, 0, 1, k.top(0), k.top(1), c, true);
            case LONG_R1, LONG_R2, LONG_R3, LONG_R4, LONG_L1, LONG_L2, LONG_L3, LONG_L4 -> slab(0, 0, 1, k.top(0), k.top(1), c, true);
            case STEEP_R1, STEEP_R2, STEEP_L1, STEEP_L2 -> { slab(0, 0, .5f, k.top(0), k.top(.5f), c, true); slab(.5f, 0, 1, k.top(.5f), k.top(1), c, true); }
            case PRIZE -> { String f = "prize" + new int[]{0, 0, 0, 1, 2, 3, 2, 1}[(int) (t / 8) % 8]; m.box(0, 0, -.5f, 1, 1, .5f, f, c); }
            case BELT_L, BELT_R -> { int f = (int) (t / 4) % 4; m.push(); if (k == Tile.BELT_L) m.move(1, 0, 0).scale(-1, 1, 1); m.box(0, 0, -.5f, 1, 1, .5f, "belt" + f, "blaster_s", "belt" + f, c); m.pop(); }
            case CLOUD -> { m.box(.02f, .3f, -.62f, .98f, 1, .62f, "cloud", c); m.box(.15f, .12f, -.4f, .85f, .3f, .4f, "cloud", Mesh.shade(c, .93f)); }
            case PLANK -> m.box(0, .72f, -.7f, 1, 1, .7f, Mesh.part("plank", 0, 0, 1, .3f), Mesh.part("plank", 0, 0, 1, .3f), Sheet.at("plank"), c);
            case SPIKES -> { boolean hang = tile(l, x, y + 1).solid && !tile(l, x, y - 1).solid; for (int i = 0; i < 3; i++) for (int n = 0; n < 2; n++) { m.push().move(1 / 6f + i / 3f, hang ? 1 : 0, n * .5f - .25f); if (hang) m.scale(1, -1, 1); for (int s = 0; s < 4; s++) m.cube(0, .12f + s * .22f, 0, .3f - s * .08f, .24f, .3f - s * .08f, "metal", Mesh.shade(c, 1 + s * .08f)); m.pop(); } }
            case LAVA -> { boolean top = tile(l, x, y + 1) != Tile.LAVA; float h0 = top ? .74f + .08f * (float) Math.sin(t * .05f + x * .9f) : 1, h1 = top ? .74f + .08f * (float) Math.sin(t * .05f + (x + 1) * .9f) : 1; float[] f = Sheet.at("lava" + (int) (t / 10) % 4); m.quad(0, 0, .95f, 1, 0, .95f, 1, h1, .95f, 0, h0, .95f, f[0], f[1], f[2], f[3], top ? 0xFFFFFFFF : 0xFFD8D8D8); if (top) { m.quad(0, h0, .95f, 1, h1, .95f, 1, h1, -.95f, 0, h0, -.95f, f[0], f[1], f[2], f[3], 0xFFFFFFC8); if ((x * 7 + (int) (t / 50)) % 9 == 0) m.flat("puff", .5f, .7f + (t % 50) * .012f, .5f, .18f, .18f, Mesh.fade(0xFFFFC84A, 1 - (t % 50) / 50)); } }
            case WATER -> { boolean top = !water(l, x, y + 1) && !tile(l, x, y + 1).solid; float h0 = top ? .82f + .06f * (float) Math.sin(t * .05f + x * .8f) : 1, h1 = top ? .82f + .06f * (float) Math.sin(t * .05f + (x + 1) * .8f) : 1; float[] f = Sheet.at("water" + (int) (t / 14) % 4); int q = 0xE0FFFFFF; m.quad(0, 0, .9f, 1, 0, .9f, 1, h1, .9f, 0, h0, .9f, f[0], f[1], f[2], f[3], q); if (top) { float[] w = Sheet.at("white"); m.quad(0, h0, .9f, 1, h1, .9f, 1, h1, -.9f, 0, h0, -.9f, w[0], w[1], w[2], w[3], 0x9080D0FF); m.quad(0, h0 - .07f, .92f, 1, h1 - .07f, .92f, 1, h1, .92f, 0, h0, .92f, w[0], w[1], w[2], w[3], 0xB0FFFFFF); } }
            case SAND -> { boolean top = tile(l, x, y + 1) != Tile.SAND; m.box(0, 0, -.8f, 1, top ? .85f + .03f * (float) Math.sin(t * .06f + x) : 1, .8f, "sand", Mesh.shade(c, .95f)); }
            case VINE -> m.flat("vine", .5f, 0, 0, 1, 1, c);
            case NET -> { m.flat("net", .5f, 0, -.3f, 1, 1, c); if (tile(l, x, y + 1) != Tile.NET) m.box(0, .9f, -.4f, 1, 1, -.2f, "metal", c); }
            case HALF -> m.box(0, 0, -.7f, 1, .5f, .7f, "slab_half", c);
            case COIN -> { Art.Got o = Art.now == null || cut == null && a.skin == null ? null : Art.now.model(COIN); if (o != null) { m.push().move(.5f, .5f - (o.model().low[1] + o.model().high[1]) / 32, 0); Art.draw(m, o.model(), o.move(), t, c); m.pop(); m.tex(0); return; } m.push().move(.5f, .5f, 0).ry(t * .06f + (editing ? 0 : 0)); Models.coin(m, c); m.pop(); }
            case HIDDEN -> { if (editing) m.box(.02f, .02f, -.48f, .98f, .98f, .48f, "hidden", 0xC0FFFFFF); }
            case RED, BLUE -> { boolean solid = (k == Tile.RED) == (sim == null ? on : sim.on); String n = k == Tile.RED ? "red" : "blue"; if (solid) m.box(0, 0, -.5f, 1, 1, .5f, n, c); else m.box(.02f, .02f, -.46f, .98f, .98f, .46f, n + "_off", 0xB0FFFFFF); }
            case BEAT_A, BEAT_B -> { boolean solid = sim == null ? k == Tile.BEAT_A : sim.beat(k == Tile.BEAT_A); String n = k.id(); int left = sim == null ? 99 : Sim.BEAT - sim.time % Sim.BEAT; if (solid) m.box(0, 0, -.5f, 1, 1, .5f, n, left < 60 && left / 10 % 2 == 0 ? 0xFFFFFFFF & ~0x303030 : c); else m.box(.08f, .08f, -.42f, .92f, .92f, .42f, n + "_off", left < 60 && left / 10 % 2 == 0 ? 0xE0FFFFFF : 0x80FFFFFF); }
            case SWITCH -> m.box(0, 0, -.5f, 1, 1, .5f, (sim == null ? on : sim.on) ? "switch_on" : "switch_off", c);
            case DASH_R, DASH_L -> { m.push(); if (k == Tile.DASH_L) m.move(1, 0, 0).scale(-1, 1, 1); String f = "dash" + (int) (t / 5) % 2; m.box(0, 0, -.8f, 1, .1f, .8f, "metal", "metal", f, c); m.flat(f, .5f, .15f, .3f, .7f, .5f, 0x90FFFFFF); m.pop(); }
            case GLASS -> m.box(0, 0, -.5f, 1, 1, .5f, "glass", c);
            case PIPE -> { }
            case SLIME -> { m.box(0, 0, -.5f, 1, 1, .5f, "slime", 0xE0FFFFFF); m.cube(.5f, .5f, 0, .5f, .5f, .5f, "leaf", c); }
            case GRASS, BUSH, CRYSTAL, CABLE -> { float w = k == Tile.BUSH ? 1.5f : 1.05f; String n = k.id(); int q = k == Tile.GRASS || k == Tile.BUSH ? Mesh.mul(c, leafy()) : c; m.flat(n, .5f, -.03f, .55f, w, w, q); m.flat(n, .5f, -.03f, -.45f, w, w, Mesh.shade(q, .84f)); }
            case FLOWER, TORCH, FENCE, SCREEN -> { m.flat(k.id(), .5f, k == Tile.SCREEN ? 0 : -.02f, k == Tile.TORCH ? .3f : .5f, 1, 1, c); if (k == Tile.TORCH) m.flat("halo", .5f, -.7f, .35f, 2.6f, 2.6f, Mesh.fade(0xFFFFB84A, .42f + .08f * (float) Math.sin(t * .3f + x))); }
            default -> { String n = k == Tile.ICE ? "ice_block" : k.id(); if (Sheet.has(n)) m.box(0, 0, -.5f, 1, 1, .5f, n, c); }
        }
    }
    private int leafy() { return switch (theme) { case "desert" -> 0xFFFFE08A; case "snow" -> 0xFFE8F8FF; case "night" -> 0xFF8FC8E8; case "deep" -> 0xFF8FFFE8; case "castle" -> 0xFFC8A8D8; case "volcano" -> 0xFFFF9A6A; case "neon" -> 0xFF7FF0FF; default -> -1; }; }
    /** a piece of ground whose top goes from h0 to h1 */
    private void slab(float x, float y, float w, float h0, float h1, int c, boolean solid) {
        float[] s = Sheet.at("ground_side_" + theme), u = Sheet.at("ground_up_" + theme), f = Sheet.at("ground_top_" + theme);
        float th = s[3] - s[1], tw = s[2] - s[0], u1 = s[0] + tw * w;
        m.free(new float[]{x, y, 1, x + w, y, 1, x + w, y + h1, 1, x, y + h0, 1}, new float[]{s[0], s[3], u1, s[3], u1, s[3] - th * Math.min(1, h1), s[0], s[3] - th * Math.min(1, h0)}, same(Mesh.shade(c, Mesh.FRONT)));
        fringe(x, y + h0, w, y + h1, c);
        m.quad(x, y + h0, 1, x + w, y + h1, 1, x + w, y + h1, -1, x, y + h0, -1, u[0], u[1], u[2], u[3], Mesh.shade(c, Mesh.TOP));
    }
    private static int[] same(int c) { return new int[]{c, c, c, c}; }
    private void fringe(float x, float h0, float w, float h1, int c) { float[] g0 = Mesh.part("ground_top_" + theme, 0, 0, w, 7 / 16f); m.free(new float[]{x, h0 - 7 / 16f, 1.01f, x + w, h1 - 7 / 16f, 1.01f, x + w, h1, 1.01f, x, h0, 1.01f}, new float[]{g0[0], g0[3], g0[2], g0[3], g0[2], g0[1], g0[0], g0[1]}, same(Mesh.shade(c, Mesh.FRONT))); }
    /** A rolling hill, down to where it starts or the lowest of its points. */
    public void hill(Gadget h, float x0, float x1, int c) {
        float[] s = h.span(); float z = z(h.layer), low = h.y;
        float[] p = h.from.points(); for (int i = 1; i < p.length; i += 2) low = Math.min(low, h.y + p[i]);
        low = (float) Math.floor(low) - (low <= 1 ? 3 : 0);
        m.push().move(0, 0, z).tex(0);
        float[] side = Sheet.at("ground_side_" + theme); float th = side[3] - side[1], tw = side[2] - side[0]; Area.Skin wear = cut == null ? null : worn.skin(cut); int crown = wear == null ? 0 : dev.padventure.wii.Dress.top(cut); if (wear != null && Art.now.square(wear, crown | 256, t) == 0) wear = null;
        for (float x = (float) Math.max(Math.floor(x0 * 2) / 2, s[0]); x < Math.min(x1, s[1]) - .01f; x += .5f) {
            float e = Math.min(x + .5f, s[1] - .001f), a0 = h.height(x + .0005f) + lift(x), a1 = h.height(e) + lift(e), f0 = x - (float) Math.floor(x), top = Math.max(a0, a1), least = Math.min(a0, a1);
            if (Float.isNaN(a0) || Float.isNaN(a1)) continue;
            float u0 = side[0] + tw * f0, u1 = side[0] + tw * Math.min(1, f0 + e - x);
            for (float y = low; y < top; y++) {
                if (wear != null) { m.tex(Art.now.square(wear, dev.padventure.wii.Dress.fill(cut, (int) Math.floor(x), (int) y) | 256, t)); side = Art.now.uv(); th = side[3] - side[1]; tw = side[2] - side[0]; u0 = side[0] + tw * f0; u1 = side[0] + tw * Math.min(1, f0 + e - x); }
                float b0 = Math.min(y + 1, a0), b1 = Math.min(y + 1, a1);
                if (b0 <= y && b1 <= y) break;
                b0 = Math.max(y, b0); b1 = Math.max(y, b1);
                int q = Mesh.shade(c, Mesh.FRONT * (1 - Math.min(5, Math.max(0, least - y - 1)) * .09f));
                m.free(new float[]{x, y, 1, e, y, 1, e, b1, 1, x, b0, 1}, new float[]{u0, side[3], u1, side[3], u1, side[3] - th * (b1 - y), u0, side[3] - th * (b0 - y)}, same(q));
            }
            float[] g0; if (wear != null) { m.tex(Art.now.square(wear, crown | 256, t)); float[] q = Art.now.uv(); float qw = q[2] - q[0], qh = q[3] - q[1]; g0 = new float[]{q[0] + qw * f0, q[1], q[0] + qw * Math.min(1, f0 + e - x), q[1] + qh * 7 / 16}; } else g0 = Mesh.part("ground_top_" + theme, f0, 0, Math.min(1, f0 + e - x), 7 / 16f);
            m.free(new float[]{x, a0 - 7 / 16f, 1.01f, e, a1 - 7 / 16f, 1.01f, e, a1, 1.01f, x, a0, 1.01f}, new float[]{g0[0], g0[3], g0[2], g0[3], g0[2], g0[1], g0[0], g0[1]}, same(Mesh.shade(c, Mesh.FRONT)));
            float[] u = wear != null ? new float[]{g0[0], g0[1] + (g0[3] - g0[1]) * .3f, g0[2], g0[1] + (g0[3] - g0[1]) * .5f} : Mesh.part("ground_up_" + theme, f0, 0, Math.min(1, f0 + e - x), 1);
            float lean = (a1 - a0) / Math.max(.01f, e - x);
            m.quad(x, a0, 1, e, a1, 1, e, a1, -1, x, a0, -1, u[0], u[1], u[2], u[3], Mesh.shade(c, Mesh.TOP - Math.max(-.12f, Math.min(.16f, lean * .1f))));
        }
        m.pop();
    }

    // ---------------------------------------------------------------- levels that brought their own pictures
    public static boolean skinned(Area a) { return a.skin != null && Art.now != null; }
    /** One of the level's own squares, with its bottom left corner there. False while there's no picture for it. */
    boolean square(int k, float x, float y, float z, int c) { int t = Art.now.square(a.skin, k, this.t); if (t == 0) return false; float[] f = Art.now.uv(); m.tex(t).quad(x, y, z, x + 1, y, z, x + 1, y + 1, z, x, y + 1, z, f[0], f[1], f[2], f[3], Mesh.fade(c, .97f)); m.tex(0); return true; }
    private static int common(Tile k) { return switch (k) { case PRIZE -> 0x31; case BRICK, CRACKED -> 0x30; case USED -> 0x32; case STONE -> 0x34; case WOOD -> 0x33; case DONUT -> 0x35; case HARD -> 0x32; default -> 0; }; }
    /** pic: 0 in front, 1 the middle, 2 behind */
    void squares(int pic, int x0, int x1, int y0, int y1, float z, int c) {
        int[] p = a.skin.pic[pic]; for (int y = Math.max(0, y0); y <= Math.min(a.h - 1, y1); y++) for (int x = Math.max(0, x0); x <= Math.min(a.w - 1, x1); x++) {
            int i = y * a.w + x, k = p[i]; float up = 0;
            if (pic == 1) {
                int was = a.tiles[0][i], is = grid.at(0, x, y); Tile n = Tile.of(is); if (sim != null) { for (Sim.Bump b : sim.bumps) if (b.x == x && b.y == y) up = (float) Math.sin(b.t / 14f * Math.PI) * .42f; Integer l = sim.looks.isEmpty() ? null : sim.looks.get(Sim.key(sim.area, x, y)); if (l != null) { square(l, x, y, z, c); continue; } }
                if (k == Area.OURS) { if (is == 0) continue; k = common(n); if (k == 0 || n == Tile.HARD) { m.push().move(x, y + up, z); light = c; draw(0, x, y, is, n); m.pop(); m.tex(0); continue; } }
                else if (is != was && n != Tile.PIPE && !(n == Tile.WATER && was == 0)) k = common(n); else if (k == 0 && is != 0) k = common(n);
                if (is != 0 && k == 0 && n != Tile.GROUND && !n.slope && n != Tile.PIPE && n != Tile.WATER && n != Tile.HIDDEN && n != Tile.NET && n != Tile.LAVA) { m.push().move(x, y + up, z); light = c; draw(0, x, y, is, n); m.pop(); continue; }
            }
            if (k != 0 && k != Area.OURS) square(k, x, y + up, z, c);
        }
    }
    /** water and lava, in front of everything */
    private void wet(int x0, int x1, int y0, int y1, float z) { m.stage(6).tex(0); float[] w = Sheet.at("white"); for (int x = Math.max(0, x0); x <= Math.min(a.w - 1, x1); x++) for (int y = Math.max(0, y0); y <= Math.min(a.h - 1, y1); y++) { Tile k = tile(0, x, y); boolean lava = k == Tile.LAVA, sand = k == Tile.SAND && a.skin.pic[1][y * a.w + x] == 0; if (!lava && !sand && !water(0, x, y)) continue; boolean top = lava ? tile(0, x, y + 1) != Tile.LAVA : sand ? tile(0, x, y + 1) != Tile.SAND : !water(0, x, y + 1) && !tile(0, x, y + 1).solid; float h0 = top ? .8f + .07f * (float) Math.sin(t * .05f + x * .9f) : 1, h1 = top ? .8f + .07f * (float) Math.sin(t * .05f + (x + 1) * .9f) : 1; int c = lava ? 0xF0E8501C : sand ? 0xE0E0B060 : a.weather.contains("poison") ? 0x90903CC8 : 0x603C8CE8; m.free(new float[]{x, y, z, x + 1, y, z, x + 1, y + h1, z, x, y + h0, z}, new float[]{w[0], w[1], w[0], w[1], w[0], w[1], w[0], w[1]}, same(c)); if (lava) { float[] f = Sheet.at("lava" + (int) (t / 10) % 4); m.quad(x, y, z + .01f, x + 1, y, z + .01f, x + 1, y + h1, z + .01f, x, y + h0, z + .01f, f[0], f[1], f[2], f[3], 0xC0FFFFFF); } if (top) m.quad(x, y + h0 - .1f, z + .02f, x + 1, y + h1 - .1f, z + .02f, x + 1, y + h1, z + .02f, x, y + h0, z + .02f, w[0], w[1], w[2], w[3], lava ? 0xFFFFE060 : 0xB0E8F8FF); } m.stage(0); }
    private static void back(Gfx g, Sim s, Cam c, float t) { back(g, s, c, t, s.here().skin); }
    private static void back(Gfx g, Sim s, Cam c, float t, Area.Skin skin) {
        Area a = s.here(); boolean none = skin.back[1].isEmpty() && skin.back[0].isEmpty(), under = a.dark || a.theme.matches("cave|castle|volcano|neon|night"); g.fill(0, 0, g.w(), g.h(), 0xFF000000 | (none && under ? 0x101018 : 0x6890D8)); if (none && !under || !skin.back[1].isEmpty() && Art.now.missing(skin.back[1])) { int[] q = sky(a.theme); g.grad(0, 0, g.w(), g.h(), q[0], q[1]); }
        for (int k = 1; k >= 0; k--) { Art.Back b = Art.now.back(skin.back[k]); if (b == null) continue; float[] r = skin.roll[k]; float z = Math.max(.25f, r[4]); Cam q = new Cam(); q.deep = 1100; q.wide = c.wide; q.flat = c.flat * 16 / z; if (b.still.mesh.solid.isEmpty() && b.still.mesh.glass.isEmpty()) continue; float base = Math.min(a.h / 2f, s.high()); q.y = ((c.y - base) * r[1] - r[3]) * 16 / z; float x = (c.x * r[0] - r[2]) * 16 / z, half = q.flat * q.wide; int n0 = (int) Math.floor((x - half + b.wide / 2) / b.wide), n1 = (int) Math.floor((x + half + b.wide / 2) / b.wide); for (int n = n0; n <= n1; n++) { q.x = x - n * b.wide; g.still(b.still, q.matrix(), a.dark ? 0xFF787890 : -1); } }
    }
    private static void wii(Mesh m, Gfx g, Sim s, Cam c, float a, boolean slim) {
        float t = s.time + a; Area ar = s.here(); back(g, s, c, t); Stage st = new Stage(m, g, ar, s::at, t, i -> s.level.block(i)); st.sim = s; float hh = c.flat + 1, hw = c.flat * c.wide + 1; int x0 = (int) Math.floor(c.x - hw), x1 = (int) Math.ceil(c.x + hw), y0 = (int) Math.floor(c.y - hh), y1 = (int) Math.ceil(c.y + hh); boolean shadow = s.effect("shadow"); int color = ar.dark ? 0xFFB0B0C0 : -1;
        m.stage(1); st.squares(2, x0, x1, y0, y1, -20, color); m.stage(2); st.squares(1, x0, x1, y0, y1, 0, color); m.stage(4); st.squares(0, x0, x1, y0, y1, 22, color); m.stage(0);
        for (Spawn d : ar.things) if (dev.padventure.game.Thing.of(d.type).tab.equals("Scenery") && Math.abs(d.x - c.x) < hw + 8) Skins.scene(m, d, t, color, st);
        for (Ent e : s.ents()) if (!e.type.equals("zone") && Math.abs(e.x - c.x) < hw + (e.type.equals("hill") || e.type.equals("goal") ? 60 : e.type.equals("chunk") ? 34 : 9) && Math.abs(e.y - c.y) < hh + (e.type.matches("hill|goal|chunk|stomper") ? 40 : 10)) { float z = e.type.matches("platform|box|chunk|jet|stomper|hill|goal|check|door|pipe|gear") ? e.type.equals("chunk") ? -2 : e.type.matches("goal|check|door") ? -4 : 1.5f : e instanceof Foe ? 6 : 4; if (Skins.ent(m, e, a, z, t, color, st)) continue; if (e.type.equals("hill")) { m.push().move(0, 0, -1); st.hill((Gadget) e, c.x - hw, c.x + hw, color); m.pop(); continue; } if (e.type.matches("logic|blocks|scroller|leave|hub")) continue; m.stage(3); Models.ent(m, e, a, e.type.equals("eel") ? z - 9 : z, t, color); m.stage(0).tex(0); }
        for (Player p : s.players) { float z = p.mode == Player.Mode.WARP ? -9 : 11 + p.slot * 2; if (!Skins.player(m, p, a, z, t, color)) { m.stage(3); Models.player(m, p, a, z, t, slim, color); m.stage(0).tex(0); } }
        st.wet(x0, x1, y0, y1, 30); weather(m, ar, c, t);
    }
    /** what's in the air */
    private static void weather(Mesh m, Area a, Cam c, float t) {
        if (a.weather.isEmpty()) return; String w = a.weather; boolean snow = w.contains("snow"), leaf = w.contains("leaves"), rose = w.contains("petals"), dust = w.contains("dust"); if (!snow && !leaf && !rose && !dust) return; m.stage(7).tex(0); float hw = c.flat * c.wide + 1, hh = c.flat + 1;
        for (int i = 0; i < 60; i++) { float v = .035f + i % 7 * .006f, px = i * 7.31f + (float) Math.sin(t * .02f + i) * 1.2f + t * (dust ? .01f : .018f), py = dust ? i * 3.7f + (float) Math.sin(t * .01f + i) : -t * v + i * 5.3f, x = c.x - hw + (float) Math.floorMod((long) ((px - c.x * .4f) * 100), (long) (hw * 200)) / 100, y = c.y - hh + (float) Math.floorMod((long) ((py - c.y * .4f) * 100), (long) (hh * 200)) / 100, s = snow ? .16f + i % 3 * .05f : .28f; m.push().move(x, y, 34).rz(snow ? 0 : t * .03f + i).flat(snow ? "puff" : dust ? "shine" : "leaf", 0, -s / 2, 0, s, s, snow ? 0xE0FFFFFF : rose ? 0xE0FFB0D0 : dust ? 0xC0FFF0A0 : i % 3 == 0 ? 0xFFE08030 : i % 3 == 1 ? 0xFFD05020 : 0xFFE8B030); m.pop(); }
        m.stage(0);
    }

    // ---------------------------------------------------------------- all of a game that's running
    public static void look(Cam c, Sim s, float a, float wide) {
        float x = s.oldX + (s.camX - s.oldX) * a, y = s.oldY + (s.camY - s.oldY) * a, l = s.oldZ + (s.camZ - s.oldZ) * a;
        c.wide = wide; c.fov = 40; c.flat = 0; c.yaw = 0;
        if (skinned(s.here())) { c.flat = s.high(); c.pitch = 0; c.x = x; c.y = y; c.z = 0; c.roll = 0; if (s.shake > 0) { c.x += (float) Math.sin(s.time * 2.1f) * s.shake * .012f; c.y += (float) Math.cos(s.time * 2.7f) * s.shake * .012f; } return; }
        float d = Sim.HIGH / (float) Math.tan(Math.toRadians(20)) + 1;
        c.pitch = -.12f;
        c.x = x; c.y = y + d * .12f; c.z = z(l) + d;
        c.roll = 0;
        if (s.shake > 0) { c.x += (float) Math.sin(s.time * 2.1f) * s.shake * .012f; c.y += (float) Math.cos(s.time * 2.7f) * s.shake * .012f; }
        if (s.effect("flip")) { float k = Math.min(1, Math.min((22 * 60 - s.oddT) / 40f, s.oddT / 40f)); c.roll = (float) Math.PI * k * k * (3 - 2 * k); c.y -= d * .24f * k; c.pitch *= 1 - 2 * k; c.y += 0; }
    }
    public static void play(Mesh m, Gfx g, Sim s, Cam c, float a, boolean slim) {
        float t = s.time + a, odd = s.oddT > 0 ? Math.min(1, s.oddT / 60f) : 0;
        Area ar = s.here();
        if (skinned(ar)) { wii(m, g, s, c, a, slim); return; }
        Stage st = new Stage(m, g, ar, s::at, t, i -> s.level.block(i)); st.sim = s;
        // what's far behind comes along with the blocks
        Area.Skin away = st.cut == null || odd > 0 ? null : st.worn.skin(st.cut); if (away != null && (Art.now.back(away.back[0]) != null || Art.now.back(away.back[1]) != null)) { Cam q = new Cam(); q.wide = c.wide; q.flat = Sim.HIGH; q.x = c.x; q.y = c.y - 2; back(g, s, q, t, away); } else backdrop(m, g, ar.theme, c.x, c.y, t, odd);
        float at = s.oldZ + (s.camZ - s.oldZ) * a;
        boolean shadow = s.effect("shadow");
        for (int l = ar.layers - 1; l >= 0; l--) {
            float far = c.z - z(l), hh = far * (float) Math.tan(Math.toRadians(20)) + 2.5f, hw = hh * c.wide + 1, ahead = at - l;
            float my = c.y - far * .12f;
            int color = -1;
            if (ahead < 0) color = Mesh.mix(-1, sky(ar.theme)[1] | 0xFF000000, Math.min(.5f, -ahead * .24f)); // the ones behind get paler
            if (shadow) color = Mesh.mix(color, ahead < -.4f ? 0xFF3A2A5A : 0xFF0A0814, .93f);
            m.see = ahead > .35f; m.tint = ahead > .05f ? Mesh.fade(-1, 1 - Math.min(.78f, ahead * .9f)) : -1;
            for (Ent e : s.ents()) if (e.layer == l && e.type.equals("hill")) st.hill((Gadget) e, c.x - hw, c.x + hw, color);
            for (Spawn d : ar.things) if (d.layer == l && dev.padventure.game.Thing.of(d.type).tab.equals("Scenery") && Math.abs(d.x - c.x) < hw + 3) { m.push().tex(0).move(d.x, d.y + s.wave(d.x), z(l)); Models.scenery(m, d, t, color); m.pop(); }
            // people in a pipe have to disappear behind it
            for (Ent e : s.ents()) if (e.layer == l && !e.type.equals("hill") && !e.type.equals("zone") && Math.abs(e.x - c.x) < hw + 6 && (Math.abs(e.y - my) < hh + 9) && !(st.cut != null && (e.type.equals("pipe") ? st.pipe(e.from, e.x, e.y, z(l), color) : Skins.ent(m, e, a, z(l), t, color, st)))) Models.ent(m, e, a, z(l) + (e.type.equals("eel") ? -.05f : 0), t, color);
            for (Player p : s.players) if (Math.round(p.layer) == l && !(Skins.cast > 0 && Skins.player(m, p, a, z(p.pz + (p.z - p.pz) * a) + p.slot * .08f + .3f, t, shadow ? 0xFF15101F : color))) Models.player(m, p, a, z(p.pz + (p.z - p.pz) * a) + p.slot * .08f + (p.mode == Player.Mode.LOOP ? .1f : 0), t, slim, shadow ? 0xFF15101F : color);
            st.layer(l, (int) Math.floor(c.x - hw), (int) Math.ceil(c.x + hw), Math.max(-3, (int) Math.floor(my - hh)), Math.min(ar.h - 1, (int) Math.ceil(my + hh)), color);
            m.see = false; m.tint = -1;
        }
    }
}
