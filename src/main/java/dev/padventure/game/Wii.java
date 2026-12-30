package dev.padventure.game;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/** Reads levels from New Super Mario Bros. Wii, out of files people already have: their own copy's files, or levels made with a level editor. The way a level is built comes across, everything in it becomes what Padventure has that's most like it. When the pictures and models are there too, the level keeps the names of the ones it uses and which square shows what. */
public final class Wii {
    // ---------------------------------------------------------------- numbers and archives
    private static int u8(byte[] b, int i) { return i < 0 || i >= b.length ? 0 : b[i] & 255; }
    private static int u16(byte[] b, int i) { return u8(b, i) << 8 | u8(b, i + 1); }
    private static int u32(byte[] b, int i) { return u16(b, i) << 16 | u16(b, i + 2); }
    /** what's in an archive: path → file */
    public static Map<String, byte[]> open(byte[] b) throws IOException { return dev.padventure.wii.Arc.open(b); }

    // ---------------------------------------------------------------- tilesets: which squares an object is made of, and how each square behaves
    private static final class Set { byte[] chk = {}, def = {}, idx = {}; }
    private static final int[][] NOTHING = {{0}};
    private int[][] object(int slot, int n, int w, int h) {
        Set s = sets[slot]; int[][] o = new int[h][w]; if (s == null || n * 4 + 3 >= s.idx.length) return null;
        List<List<int[]>> rows = new ArrayList<>(); List<int[]> row = new ArrayList<>(); int i = u16(s.idx, n * 4);
        while (i < s.def.length) { int c = u8(s.def, i); if (c == 0xFF) break; if (c == 0xFE) { rows.add(row); row = new ArrayList<>(); i++; } else if ((c & 0x80) != 0) { row.add(new int[]{c, 0}); i++; } else { row.add(new int[]{c, u8(s.def, i + 1) | (u8(s.def, i + 2) & 3) << 8}); i += 3; } }
        if (rows.isEmpty() || rows.get(0).isEmpty()) return null;
        if ((rows.get(0).get(0)[0] & 0x80) != 0) { slope(o, rows, w, h); return o; }
        List<List<int[]>> a = new ArrayList<>(), m = new ArrayList<>(), z = new ArrayList<>();
        for (List<int[]> r : rows) { if (r.isEmpty()) continue; if ((r.get(0)[0] & 2) != 0) m.add(r); else (m.isEmpty() ? a : z).add(r); }
        for (int y = 0; y < h; y++) { List<int[]> r = pick(a, m, z, y, h); if (r != null) line(o[y], r, w); }
        return o;
    }
    private static <T> T pick(List<T> a, List<T> m, List<T> z, int i, int n) { if (m.isEmpty()) return a.isEmpty() ? null : a.get(i % a.size()); if (i < a.size()) return a.get(i); if (i >= n - z.size()) return z.get(i - n + z.size()); return m.get((i - a.size()) % m.size()); }
    private static void line(int[] o, List<int[]> r, int w) { List<int[]> a = new ArrayList<>(), m = new ArrayList<>(), z = new ArrayList<>(); for (int[] t : r) if ((t[0] & 1) != 0) m.add(t); else (m.isEmpty() ? a : z).add(t); for (int x = 0; x < w; x++) { int[] t = pick(a, m, z, x, w); if (t != null) o[x] = t[1]; } }
    private static void slope(int[][] o, List<List<int[]>> rows, int w, int h) {
        List<List<int[]>> parts = new ArrayList<>(); List<int[]> cur = null; int kind = rows.get(0).get(0)[0];
        for (List<int[]> r : rows) { if (r.isEmpty()) continue; if ((r.get(0)[0] & 0x80) != 0) { cur = new ArrayList<>(); parts.add(cur); } if (cur == null) return; cur.add(r.stream().filter(t -> (t[0] & 0x80) == 0).mapToInt(t -> t[1]).toArray()); }
        List<int[]> main = parts.get(0), sub = parts.size() > 1 ? parts.get(1) : List.of(); int mw = main.stream().mapToInt(r -> r.length).max().orElse(0), mh = main.size(), sw = sub.stream().mapToInt(r -> r.length).max().orElse(0), sh = sub.size(); if (mw == 0 || mh == 0) return;
        boolean left = (kind & 1) != 0, down = (kind & 2) != 0; int x = 0, y, dy;
        if (!left && !down) { y = h - mh - sh; dy = -mh; } else if (left && !down) { y = 0; dy = mh; } else if (!left) { y = sh; dy = mh; } else { y = h - mh; dy = -mh; }
        for (int i = Math.min(h / mh, w / mw); i > 0; i--, x += mw, y += dy) { block(o, main, x, y); if (sh > 0) block(o, sub, left ? x + mw - sw : x, down ? y - sh : y + mh); }
    }
    private static void block(int[][] o, List<int[]> b, int x, int y) { for (int r = 0; r < b.size(); r++) for (int c = 0; c < b.get(r).length; c++) if (y + r >= 0 && y + r < o.length && x + c >= 0 && x + c < o[0].length) o[y + r][x + c] = b.get(r)[c]; }

    // ---------------------------------------------------------------- what a square turns into
    private static final Tile[] SLOPES = {Tile.SLOPE_R, Tile.SLOPE_L, Tile.GENTLE_R1, Tile.GENTLE_R2, Tile.GENTLE_L1, Tile.GENTLE_L2, Tile.STEEP_R1, Tile.STEEP_R2, Tile.STEEP_L1, Tile.STEEP_L2, Tile.GROUND, Tile.LONG_R1, Tile.LONG_R2, Tile.LONG_R3, Tile.LONG_R4, Tile.LONG_L1, Tile.LONG_L2, Tile.LONG_L3, Tile.LONG_L4};
    private static final String[] ASKS = {"fire", "star", "coin", "vine", "life", "mini", "rotor", "seal", "ice"};
    record Made(Tile t, String in) {}
    private static final Made NONE = new Made(Tile.AIR, null);
    Made square(int t) {
        int slot = t >> 8 & 3, i = (t & 255) * 8; Set s = sets[slot]; if (t == 0 || s == null || i + 7 >= s.chk.length) return NONE;
        int b0 = u8(s.chk, i), b1 = u8(s.chk, i + 1), b2 = u8(s.chk, i + 2), b3 = u8(s.chk, i + 3), b5 = u8(s.chk, i + 5), b7 = u8(s.chk, i + 7);
        if ((b3 & 32) != 0) return new Made(b7 < SLOPES.length ? (b2 & 128) != 0 && SLOPES[b7] == Tile.GROUND ? Tile.AIR : SLOPES[b7] : Tile.GROUND, null);
        if ((b3 & 64) != 0) return new Made(Tile.GROUND, null);
        if ((b3 & 2) != 0) return new Made(Tile.COIN, null);
        if ((b2 & 16) != 0) return new Made(Tile.SPIKES, null);
        if ((b2 & 4) != 0) return new Made(Tile.NET, null); if (b5 == 6) return new Made(Tile.NET, null); if (b5 == 9 && (b3 & 1) == 0 && (b2 & 128) == 0) return new Made(Tile.VINE, null);
        if ((b3 & 8) != 0) return new Made(Tile.CRACKED, null);
        if ((b3 & 4) != 0) return new Made(Tile.PRIZE, b7 < ASKS.length ? ASKS[b7] : "coin");
        if ((b2 & 128) != 0) return new Made(Tile.PLANK, null);
        if ((b2 & 8) != 0) return b7 == 0 ? NONE : new Made(b7 <= 3 ? Tile.PLANK : b7 == 4 || b7 == 8 || b7 == 12 ? Tile.HALF : Tile.HARD, null);
        if (b5 == 3) return new Made(Tile.SAND, null);
        if ((b1 & 2) != 0) return new Made(Tile.DONUT, null);
        if ((b3 & 16) != 0) return new Made(Tile.BRICK, null);
        if ((b3 & 1) != 0 || (b1 & 1) != 0) return new Made((b1 & 1) != 0 ? Tile.HARD : switch (b5) { case 1 -> Tile.ICE; case 4 -> Tile.BELT_R; case 5 -> Tile.BELT_L; default -> (b0 & 2) != 0 ? Tile.ICE : Tile.GROUND; }, null);
        return NONE;
    }
    /** The ordinary blocks are the same everywhere, and known by number. */
    private static final String[] BRICKS = {null, "coin", "coins", "fire", "star", "life", "vine", "mini", "rotor", "seal", "wing", "ice"}, PRIZES = {"coin", "fire", "star", "star", "vine", "spring", "mini", "rotor", "seal", "wing", "ice"}, HIDES = {"coin", "fire", "star", "life", "vine", "mini", "rotor", "seal", "ice"};
    private Made standard(int o, int x, int y, int w, int h) {
        if (o >= 17 && o <= 25) return new Made(Tile.HIDDEN, HIDES[o - 17]);
        if (o >= 26 && o <= 37) return new Made(Tile.BRICK, BRICKS[o - 26]);
        if (o >= 38 && o <= 48) return new Made(Tile.PRIZE, PRIZES[o - 38]);
        if (o >= 65 && o <= 94) return new Made(Tile.HARD, null);
        int up = h - 1 - y; // rows from the bottom
        return new Made(switch (o) {
            case 1, 6, 7, 10, 11, 14, 15 -> Tile.GLASS; case 2, 55 -> Tile.PLANK; case 3, 56 -> Tile.GLASS;
            case 4 -> x == up ? Tile.SLOPE_R : x > up ? Tile.GROUND : Tile.AIR; case 5 -> w - 1 - x == up ? Tile.SLOPE_L : w - 1 - x > up ? Tile.GROUND : Tile.AIR;
            case 8 -> x / 2 == up ? x % 2 == 0 ? Tile.GENTLE_R1 : Tile.GENTLE_R2 : x / 2 > up ? Tile.GROUND : Tile.AIR; case 9 -> (w - 1 - x) / 2 == up ? (w - 1 - x) % 2 == 0 ? Tile.GENTLE_L2 : Tile.GENTLE_L1 : (w - 1 - x) / 2 > up ? Tile.GROUND : Tile.AIR;
            case 12 -> x / 4 == up ? Tile.values()[Tile.LONG_R1.ordinal() + x % 4] : x / 4 > up ? Tile.GROUND : Tile.AIR; case 13 -> (w - 1 - x) / 4 == up ? Tile.values()[Tile.LONG_L4.ordinal() - (w - 1 - x) % 4] : (w - 1 - x) / 4 > up ? Tile.GROUND : Tile.AIR;
            case 49, 98 -> Tile.USED; case 50 -> Tile.WOOD; case 51 -> Tile.STONE; case 52 -> Tile.DONUT; case 53, 54 -> Tile.HARD; case 57 -> Tile.BLUE; case 58, 63, 64 -> Tile.COIN; case 59 -> x % 2 == 0 ? Tile.COIN : Tile.AIR; case 60 -> y % 2 == 0 ? Tile.COIN : Tile.AIR; case 61, 62 -> (x + y) % 2 == 0 ? Tile.COIN : Tile.AIR; case 96 -> Tile.SPIKES; default -> Tile.AIR;
        }, null);
    }

    // ---------------------------------------------------------------- one level
    private final Set[] sets = new Set[4]; private final Tiles files; private int guessed;
    /** finds a tileset by its name, or gives null */
    public interface Tiles { byte[] get(String name); }
    private Wii(Tiles t) { files = t; }
    private static int nib(byte[] b, int at, int n) { int v = u8(b, at + 6 + (n - 1) / 2); return n % 2 == 1 ? v >> 4 : v & 15; }
    private record Way(int course, int id, float x, float y, int to, int toId, int type, boolean open) {}

    /** how the room looks, besides its squares: what's far behind it, how close the camera is, and what plays */
    private static void skin(Area a, byte[] b, int[] at, int[] n, int p, String[] ts) {
        Area.Skin s = a.skin = new Area.Skin(a.w * a.h); for (int i = 0; i < 4; i++) s.sets[i] = ts[i]; if (n[9] < 24) return; int mode = CAM[u8(b, p + 14) & 7], zoom = u8(b, p + 15); a.high = TALL[mode][Math.min(zoom, TALL[mode].length - 1)]; s.song = String.valueOf(u8(b, p + 22)); a.dark = (u8(b, p + 17) & 0x30) == 0x20;
        for (int k = 0; k < 2; k++) for (int q = 0; q + 23 < n[4 + k]; q += 24) { int e = at[4 + k] + q; if (u8(b, e + 1) != u8(b, p + 18 + k)) continue; int id = u16(b, e + 10); for (int o = 12; o < 16 && id < 16; o += 2) if (u16(b, e + o) >= 16) id = u16(b, e + o); s.back[k] = id < 16 ? "" : String.format("bg%c_%04X", k == 0 ? 'A' : 'B', id); s.roll[k] = new float[]{RATE[Math.max(0, Math.min(13, (short) u16(b, e + 2)))], RATE[Math.max(0, Math.min(13, (short) u16(b, e + 4)))], (short) u16(b, e + 8) / 16f, (short) u16(b, e + 6) / 16f, new float[]{1, 1.25f, 1.5f, 2}[u8(b, e + 19) & 3]}; }
    }
    /** red coins belong to the ring with the same number */
    private static void rings(Area a, int[] z, byte[] b, int at, int n) {
        for (int i = 0; i + 15 < n; i += 16) { int p = at + i; if (u16(b, p) != 156) continue; float x = u16(b, p + 2) / 16f - z[1] + .5f, y = z[4] - (u16(b, p + 4) / 16f - z[2]) - 1; if (x < -1 || y < -1 || x > a.w + 1 || y > a.h + 1) continue; int id = nib(b, p, 12); StringBuilder o = new StringBuilder(); int c = 0;
            for (int j = 0; j + 15 < n; j += 16) { int q = at + j; if (u16(b, q) != 144 || nib(b, q, 12) != id) continue; float cx = u16(b, q + 2) / 16f - z[1] + .5f, cy = z[4] - (u16(b, q + 4) / 16f - z[2]) - 1; if (cx < 0 || cx > a.w || cy < 0 || cy > a.h || c++ >= 8) continue; o.append(o.isEmpty() ? "" : ";").append(cx - x).append(',').append(cy - y); }
            Spawn s = new Spawn("ring", x, y, 0).with("gives", new String[]{"fire", "rotor", "seal", "ice"}[nib(b, p, 11) & 3]); if (c > 1) s.with("points", o); if (c > 0) s.with("coins", c); if (a.skin != null) s.with("wii", 156); a.things.add(s); }
    }
    /** Things that run on wires: the wires are squares of the level itself. Follows them from square to square. */
    private void lines(Area a, int[] z, Map<String, byte[]> in, int c) {
        if (a.skin == null) return; for (Spawn s : a.things) { if (!s.is("wire") && !(s.type.equals("zapper"))) continue; int x = (int) Math.floor(s.x), y = (int) Math.floor(s.y + .25f), px = -99, py = -99; int[] best = null; for (int r = 0; r < 4 && best == null; r++) for (int j = -r; j <= r && best == null; j++) for (int i = -r; i <= r; i++) if (wire(a, x + i, y + j)) { best = new int[]{x + i, y + j}; break; } if (best == null) continue;
            java.util.List<int[]> l = new ArrayList<>(); java.util.Set<Long> seen = new java.util.HashSet<>(); int[] at = best; boolean ring = false; while (at != null && l.size() < 400) { l.add(at); seen.add((long) at[1] << 32 | at[0]); int[] next = null; int score = -9; for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++) { if (i == 0 && j == 0 || !wire(a, at[0] + i, at[1] + j)) continue; if (at[0] + i == best[0] && at[1] + j == best[1] && l.size() > 4) ring = true; if (seen.contains((long) (at[1] + j) << 32 | (at[0] + i))) continue; int w = (i == 0 || j == 0 ? 2 : 0) + (px != -99 ? (i == at[0] - px ? 1 : 0) + (j == at[1] - py ? 1 : 0) + (i == 1 && px == -99 ? 1 : 0) : i); if (w > score) { score = w; next = new int[]{at[0] + i, at[1] + j}; } } px = at[0]; py = at[1]; at = next; }
            if (l.size() < 2) continue; if (ring) l.add(best); float ox = best[0] + .5f, oy = best[1]; StringBuilder o = new StringBuilder(); for (int i = 0; i < l.size(); i++) { if (i > 0 && i + 1 < l.size()) { int[] p = l.get(i - 1), q = l.get(i), n = l.get(i + 1); if (q[0] - p[0] == n[0] - q[0] && q[1] - p[1] == n[1] - q[1]) continue; } o.append(o.isEmpty() ? "" : ";").append(l.get(i)[0] - best[0]).append(',').append(l.get(i)[1] - best[1]); } s.x = ox; s.y = oy; s.with("points", o); }
    }
    private boolean wire(Area a, int x, int y) { if (!a.in(0, x, y)) return false; for (int l = 1; l < 3; l++) { int t = a.skin.pic[l][y * a.w + x]; if (t == 0) continue; Set s = sets[t >> 8 & 3]; int i = (t & 255) * 8; if (s == null || i + 7 >= s.chk.length) continue; int b7 = u8(s.chk, i + 7); if (u8(s.chk, i + 3) == 0 && u8(s.chk, i + 2) == 0 && u8(s.chk, i + 1) == 0 && u8(s.chk, i + 5) == 0 && b7 >= 1 && b7 <= 0x22) return true; } return false; }

    /** What came of it: the level, and what somebody should know about it. */
    public record Got(Level level, List<String> notes) {}
    public static Got level(byte[] arc, String id, String name, Tiles tiles) throws IOException { return level(arc, id, name, tiles, false, Map.of()); }
    /** pictures: keep what every square looks like, says: what message boxes say, by number */
    public static Got level(byte[] arc, String id, String name, Tiles tiles, boolean pictures, Map<Integer, String[]> says) throws IOException { Wii w = new Wii(tiles); w.drawn = pictures; w.says = says; return w.read(arc, id, name); }
    private Map<Integer, String[]> says = Map.of();
    private static final float[] RATE = {0, .125f, .25f, .375f, .5f, .625f, .75f, .875f, 1, 0, 1.2f, 1.5f, 2, 4}; private static final int[][] TALL = {{14, 14, 14, 20, 19, 17, 17, 17, 14, 17, 17}, {14, 14, 14, 19, 19, 19, 17, 17}, {14, 19, 24, 28, 17, 20, 16, 28, 14, 14}}; private static final int[] CAM = {0, 0, 1, 2, 2, 2, 0, 0};

    private Got read(byte[] arc, String id, String name) throws IOException {
        Map<String, byte[]> in = new HashMap<>(); for (var e : open(arc).entrySet()) in.put(e.getKey().substring(e.getKey().lastIndexOf('/') + 1), e.getValue());
        Level l = new Level(); l.id = id; l.name = name; List<String> notes = new ArrayList<>(); TreeMap<String, Integer> lost = new TreeMap<>(); int start = 0, first = 0; boolean boss = false;
        List<Way> ways = new ArrayList<>(); List<int[]> where = new ArrayList<>(); // where: course, zone's left, top, width, height
        for (int c = 1; c <= 4; c++) {
            byte[] b = in.get("course" + c + ".bin"); if (b == null || b.length < 112) continue;
            int[] at = new int[14], n = new int[14]; for (int i = 0; i < 14; i++) { at[i] = u32(b, i * 8); n[i] = u32(b, i * 8 + 4); if (at[i] < 0 || n[i] < 0 || (long) at[i] + n[i] > b.length) n[i] = 0; }
            String[] ts = new String[4]; for (int i = 0; i < 4; i++) { int p = at[0] + i * 32, e = p; while (e < p + 32 && u8(b, e) != 0) e++; ts[i] = new String(b, Math.min(p, b.length), Math.max(0, Math.min(e, b.length) - p), StandardCharsets.ISO_8859_1); sets[i] = load(ts[i], notes); }
            if (c == 1 || l.areas.isEmpty()) { l.time = Math.min(990, u16(b, at[1] + 10)); first = c; start = u8(b, at[1] + 16); if (l.time == 0) l.time = 500; }
            int zones = n[9] / 24, was = l.areas.size();
            for (int z = 0; z < Math.max(1, zones); z++) {
                int p = at[9] + z * 24, x = 0, y = 0, w = 200, h = 40; if (zones > 0) { x = u16(b, p) / 16; y = u16(b, p + 2) / 16; w = (u16(b, p) + u16(b, p + 4) + 15) / 16 - x; h = (u16(b, p + 2) + u16(b, p + 6) + 15) / 16 - y; }
                if (w > Area.WIDEST || h > Area.TALLEST) notes.add("A room was too big, so its far end is missing"); w = Math.max(16, Math.min(Area.WIDEST, w)); h = Math.max(10, Math.min(Area.TALLEST, h));
                Area a = new Area(w, h, 2); a.name = "Area " + c + (zones > 1 ? ", room " + (z + 1) : ""); a.theme = theme(ts[1] + ts[0]); a.group = c - 1; a.signals = (long) u32(b, at[1] + 4) & 0xFFFFFFFFL | (long) u32(b, at[1]) << 32; if (drawn) skin(a, b, at, n, p, ts); l.areas.add(a); where.add(new int[]{c, x, y, w, h});
            }
            // nothing behind any of its rooms: then it's written down in a way that isn't known here, and any background it mentions is better than none
            if (drawn && l.areas.size() > was && l.areas.subList(was, l.areas.size()).stream().allMatch(a -> a.skin == null || a.skin.back[0].isEmpty() && a.skin.back[1].isEmpty())) for (int k = 0; k < 2; k++) { int found = 0; for (int q = 0; q + 23 < n[4 + k] && found == 0; q += 24) for (int o = 6; o < 24 && found == 0; o += 2) { int v = u16(b, at[4 + k] + q + o); if ((v & 255) >= 2 && (v & 255) <= 5 && v >> 8 > 0 && v >> 8 < 0x60) found = v; } if (found != 0) for (Area a : l.areas.subList(was, l.areas.size())) if (a.skin != null) a.skin.back[k] = String.format("bg%c_%04X", k == 0 ? 'A' : 'B', found); }
            for (int q = 2; q >= (drawn ? 0 : 1); q--) { byte[] o = in.get("course" + c + "_bgdatL" + q + ".bin"); if (o != null) for (int i = 0; i + 9 < o.length && u16(o, i) != 0xFFFF; i += 10) put(l, where, was, q - 1, u16(o, i) >> 12, u16(o, i) & 0xFFF, u16(o, i + 2), u16(o, i + 4), Math.min(1024, u16(o, i + 6)), Math.min(512, u16(o, i + 8))); }
            WiiCast cast = new WiiCast(l, where, was, b, at, n, drawn, says); cast.cast = this;
            for (int i = 0; i + 15 < n[7]; i += 16) { int p = at[7] + i; if (u32(b, p) == -1) break; String s = cast.put(p); if (s != null) lost.merge(s, 1, Integer::sum); }
            for (int i = was; i < l.areas.size(); i++) { rings(l.areas.get(i), where.get(i), b, at[7], n[7]); lines(l.areas.get(i), where.get(i), in, c); WiiCast.after(l.areas.get(i), null); }
            for (int i = 0; i + 19 < n[6]; i += 20) { int p = at[6] + i; ways.add(new Way(c, u8(b, p + 8), u16(b, p) / 16f, u16(b, p + 2) / 16f, u8(b, p + 9) == 0 ? c : u8(b, p + 9), u8(b, p + 10), u8(b, p + 11), (u16(b, p + 16) & 0x80) == 0)); }
        }
        if (l.areas.isEmpty()) throw new IOException("there's no level in it");
        for (Area a : l.areas) { solid(a); a.things.removeIf(s -> !s.get("link").isEmpty() && s.type.equals("coin") && a.things.stream().noneMatch(q -> q.type.equals("hub") && q.get("id").equals(s.get("link"))) && s.p.remove("link") == null); }
        ways(l, where, ways, first, start);
        for (Area a : l.areas) WiiCast.after(a, l.areas);
        for (int i = 0; i < l.areas.size(); i++) { Area a = l.areas.get(i); boolean back = false; for (int t : a.tiles[1]) back |= t != 0; if (!back || drawn) a.size(a.w, a.h, 1, 0, 0); }
        finish(l, notes);
        if (guessed > 0) notes.add(0, "The ground is a guess: its tileset wasn't there. Import it together with the Texture folder");
        if (!lost.isEmpty()) { StringBuilder s = new StringBuilder("Left out, because there's nothing like it here: "); int k = 0; for (var e : lost.entrySet()) { if (k++ == 5) { s.append(" and more"); break; } if (k > 1) s.append(", "); s.append(e.getValue() > 1 ? e.getValue() + "x " : "").append(e.getKey()); } notes.add(s.toString()); }
        return new Got(l, notes);
    }
    private final Map<String, Set> known = new HashMap<>();
    private Set load(String n, List<String> notes) {
        if (n.isEmpty()) return null;
        return known.computeIfAbsent(n, k -> { byte[] b = files.get(k); if (b == null) return null; try { Map<String, byte[]> m = open(b); Set s = new Set(); for (var e : m.entrySet()) { String q = e.getKey(); byte[] v = e.getValue(); if (q.endsWith("d_bgchk_" + k + ".bin")) s.chk = v; else if (q.endsWith(k + "_hd.bin")) s.idx = v; else if (q.contains("BG_unt/") && q.endsWith(k + ".bin")) s.def = v; } return s.idx.length == 0 ? null : s; } catch (IOException | RuntimeException e) { notes.add("Couldn't read the tileset " + k); return null; } });
    }
    private static String theme(String n) { n = n.toLowerCase(); String[][] k = {{"yougan", "volcano"}, {"chika", "cave"}, {"sabaku", "desert"}, {"yuki", "snow"}, {"setsugen", "snow"}, {"koori", "snow"}, {"suichu", "deep"}, {"kaigan", "deep"}, {"umi", "deep"}, {"obake", "night"}, {"yoru", "night"}, {"shiro", "castle"}, {"toride", "castle"}, {"koopa", "castle"}, {"kuppa", "castle"}, {"sora", "sky"}, {"kumo", "sky"}, {"hikousen", "sky"}, {"kinoko", "sky"}, {"gake", "sky"}, {"iwa", "cave"}}; for (String[] q : k) if (n.contains(q[0])) return q[1]; return "meadow"; }

    /** an object from a level's layer, wherever it shows */
    private void put(Level l, List<int[]> where, int from, int layer, int slot, int o, int x, int y, int w, int h) {
        if (slot < 4 && sets[slot] != null && drawn) { shown(l, where, from, layer, slot, o, x, y, w, h); return; }
        if (layer < 0) return;
        if (slot > 3 || w == 0 || h == 0) return; boolean std = slot == 0; int[][] m = std ? null : object(slot, o, w, h); if (!std && m == null) { if (sets[slot] == null) guessed++; else return; }
        for (int i = from; i < l.areas.size(); i++) {
            int[] z = where.get(i); if (x >= z[1] + z[3] || y >= z[2] + z[4] || x + w <= z[1] || y + h <= z[2]) continue; Area a = l.areas.get(i);
            if (std && layer == 0 && o >= 65 && o <= 84) { pipe(a, o, x - z[1], z[4] - (y - z[2]), w, h); continue; }
            if (std && o == 95) { if (layer == 0) a.things.add(new Spawn("door", x - z[1] + w / 2f, z[4] - (y - z[2]) - h, 0)); continue; }
            for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) {
                int ax = x + c - z[1], ay = z[4] - 1 - (y + r - z[2]); if (!a.in(layer, ax, ay)) continue;
                Made q; if (std) q = standard(o, c, r, w, h); else if (m == null) q = w * h > 2 && layer == 0 ? new Made(Tile.GROUND, null) : NONE; else { q = square(m[r][c]); if (q == NONE && m[r][c] != 0) for (int u = r - 1; u >= 0; u--) { Tile t = square(m[u][c]).t; if (t == Tile.GROUND || t.slope || t == Tile.ICE) { q = new Made(Tile.GROUND, null); break; } if (m[u][c] == 0) break; } /* the inside of the ground has no walls of its own */ }
                if (layer > 0 && !(q.t.solid || q.t.slope)) continue; if (layer > 0) q = new Made(q.t.slope ? q.t : Tile.GROUND, null);
                if (q.t == Tile.AIR) { if (m != null && m[r][c] == 0) continue; if (std) continue; continue; }
                a.set(layer, ax, ay, q.t.ordinal()); a.inside.get(layer).remove(ay * a.w + ax); if (q.in != null) a.inside.get(layer).put(ay * a.w + ax, q.in);
            }
        }
    }
    /** with its tileset at hand: every square exactly as it is, and in the front layer how it behaves too */
    private void shown(Level l, List<int[]> where, int from, int layer, int slot, int o, int x, int y, int w, int h) {
        if (w == 0 || h == 0) return; int[][] m = object(slot, o, w, h); if (m == null) return;
        for (int i = from; i < l.areas.size(); i++) {
            int[] z = where.get(i); if (x >= z[1] + z[3] || y >= z[2] + z[4] || x + w <= z[1] || y + h <= z[2]) continue; Area a = l.areas.get(i);
            for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) {
                int t = m[r][c], ax = x + c - z[1], ay = z[4] - 1 - (y + r - z[2]); if (t == 0 || !a.in(0, ax, ay)) continue; int n = ay * a.w + ax;
                Made q = slot == 0 && o >= 17 && o <= 48 ? standard(o, c, r, w, h) : square(t); a.skin.pic[layer + 1][n] = q.t == Tile.HIDDEN ? 0 : t;
                if (outline(t)) { a.skin.pic[layer + 1][n] = 0; if (layer == 0 && a.things.stream().noneMatch(s -> s.type.equals("coin") && s.x == ax + .5f && s.y == ay)) a.things.add(new Spawn("coin", ax + .5f, ay, 0).with("blue", 1).with("wii", 237)); continue; }
                if (layer != 0) continue;
                if (q == NONE) for (int u = r - 1; u >= 0; u--) { Tile k = m[u][c] == 0 ? Tile.AIR : square(m[u][c]).t; if (k == Tile.GROUND || k.slope || k == Tile.ICE) { q = new Made(Tile.GROUND, null); break; } if (m[u][c] == 0) break; } // the inside of the ground has no walls of its own
                a.set(0, ax, ay, q.t.ordinal()); if (q.in != null) a.inside.get(0).put(n, q.in);
            }
        }
    }
    /** the dotted places where blue coins are while a P switch runs: nobody sees them before that */
    private boolean outline(int t) { int i = (t & 255) * 8; Set s = sets[t >> 8 & 3]; if (s == null || i + 7 >= s.chk.length || (s.chk[i + 7] & 255) != 0x28) return false; for (int k = 0; k < 7; k++) if (s.chk[i + k] != 0) return false; return true; }
    /** are the pictures there too? */
    private boolean drawn;
    /** top is the row line above it */
    private void pipe(Area a, int o, int x, int top, int w, int h) {
        String col = o < 73 ? "copper" : o < 79 ? "gold" : "red"; int k = o < 73 ? o - 65 : o < 79 ? o - 73 : o - 79; String dir = switch (k) { case 0 -> "up"; case 1 -> "down"; case 2 -> "left"; case 3 -> "right"; default -> null; };
        if (dir == null) { for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) a.set(0, x + c, top - 1 - r, Tile.HARD); return; }
        pipe(a, dir, x, top, w, h, col);
    }
    static Spawn pipe(Area a, String dir, int x, int top, int w, int h, String col) { Spawn s = switch (dir) { case "up" -> new Spawn("pipe", x + 1, top, 0).with("len", h); case "down" -> new Spawn("pipe", x + 1, top - h, 0).with("len", h); case "left" -> new Spawn("pipe", x, top - 2, 0).with("len", w); default -> new Spawn("pipe", x + w, top - 2, 0).with("len", w); }; s.with("dir", dir).with("color", col).with("id", ""); a.things.add(s); return s; }
    /** Nothing lies loose inside the ground. */
    private void solid(Area a) { a.things.removeIf(s -> !s.type.matches("hill|hub") && !s.p.containsKey("around") && (s.x < -2 || s.y < -4 || s.x > a.w + 2 || s.y > a.h + 4)); }

    static float down(Area a, float x, float y) { int c = (int) Math.floor(x), r = (int) Math.floor(y); while (r < a.h && Tile.of(a.get(0, c, r)).solid) r++; int s = r; while (r > 0) { Tile t = Tile.of(a.get(0, c, r - 1)); if (t.solid || t.oneway || t.slope) return r; r--; } return s; }

    // ---------------------------------------------------------------- ways in and out
    private void ways(Level l, List<int[]> where, List<Way> ways, int first, int start) {
        Map<String, Spawn> made = new HashMap<>(); java.util.Set<String> used = new java.util.HashSet<>(); used.add(first + ":" + start); for (Way w : ways) if (w.open && w.toId != 0) used.add(w.to + ":" + w.toId);
        for (Way w : ways) {
            int i = -1; for (int q = 0; q < where.size(); q++) { int[] z = where.get(q); if (z[0] == w.course && w.x >= z[1] - 1 && w.x < z[1] + z[3] + 1 && w.y >= z[2] - 1 && w.y < z[2] + z[4] + 1) i = q; } if (i < 0) continue;
            int[] z = where.get(i); Area a = l.areas.get(i); float x = w.x - z[1], y = z[4] - (w.y - z[2]); String key = w.course + ":" + w.id; boolean begin = key.equals(first + ":" + start);
            String dir = switch (w.type) { case 3, 16 -> "up"; case 4, 17 -> "down"; case 5, 18 -> "left"; case 6, 19 -> "right"; default -> null; }; boolean door = w.type == 2 || w.type == 27;
            if (begin) { float sx = x + (dir != null ? 1 : .5f), sy = dir != null && dir.equals("up") ? y + .1f : y - 1; l.areas.get(i).things.add(new Spawn("start", sx, down(a, sx, Math.max(0, sy)), 0)); }
            if (!used.contains(key) && !(w.open && w.toId != 0) || begin && !w.open) continue;
            Spawn s = null; String kind = dir != null ? "pipe" : "door";
            for (Spawn q : a.things) if (q.type.equals(kind) && !made.containsValue(q) && (dir == null || q.get("dir").equals(dir)) && Math.abs(q.x - x - (dir != null ? 1 : .5f)) < 2.6f && Math.abs(q.y - y) < 3.2f) { s = q; break; }
            for (Spawn q : a.things) if (s == null && (q.type.equals("pipe") || q.type.equals("check")) && q.get("id").equals("e" + w.course + "x" + w.id)) s = q;
            if (s == null && dir == null) { if (!door && !used.contains(key)) continue; float dx = x + (door ? 1 : .5f); s = new Spawn("door", dx, down(a, dx, Math.max(0, y - (door ? 2 : 1))), 0); a.things.add(s); if (drawn) s.with("bare", 1); }
            else if (s == null) { int px = Math.round(x), top = Math.round(y), len = 1; if (dir.equals("up")) { if (!Tile.of(a.get(0, px, top - 1)).solid) top--; while (top - 1 - len >= 0 && len < 8 && Tile.of(a.get(0, px, top - 1 - len)).solid && Tile.of(a.get(0, px, top - 1 - len)) != Tile.GROUND) len++; } s = pipe(a, dir, px, top, dir.equals("up") || dir.equals("down") ? 2 : 2, dir.equals("up") ? len + 1 : 2, "copper"); if (drawn) s.with("bare", 1); }
            made.put(key, s); s.with("id", "e" + w.course + "x" + w.id);
        }
        for (Way w : ways) { Spawn s = made.get(w.course + ":" + w.id); if (s != null && w.open && w.toId != 0 && made.containsKey(w.to + ":" + w.toId)) s.with("to", "e" + w.to + "x" + w.toId); }
    }
    /** It has to have a start and an end, whatever was in the file. */
    private static void finish(Level l, List<String> notes) {
        for (Area a : l.areas) { int n = 0; for (Spawn s : new ArrayList<>(a.things)) if (s.type.equals("start") && n++ > 0) a.things.remove(s); }
        if (l.find("start") == null) { Area a = l.areas.get(0); float y = 0; int x = 3; for (; x < a.w - 1; x++) { y = down(a, x + .5f, a.h - 1); if (y > 0 && y < a.h - 2) break; } a.things.add(new Spawn("start", x + .5f, Math.min(a.h - 2, y), 0)); notes.add("It had no clear beginning, so check the start"); }
        boolean end = l.find("goal") != null; for (Area a : l.areas) for (Spawn s : a.things) end |= Foe.BOSSES.containsKey(s.type);
        if (!end) { Area a = l.areas.get(l.areas.size() - 1); for (Area q : l.areas) if (q.w > a.w) a = q; float y = 0; int x = a.w - 6; for (; x > 4; x--) { y = down(a, x + .5f, a.h - 2); if (y > 0 && y < a.h - 3) break; } a.things.add(new Spawn("goal", x + .5f, y, 0)); notes.add("It had no goal, so there's one at the end now"); }
    }

    // ---------------------------------------------------------------- a whole pile of files
    private static final Map<Integer, String> SPECIAL = Map.of(20, "Ghost house", 21, "Ghost house", 22, "Tower", 23, "Tower", 24, "Castle", 25, "Castle", 36, "Warp cannon", 38, "Airship");
    public static final class Pile { public Adventure adventure; public dev.padventure.wii.Find.Packer pack; public Path game; public int good, sets, models, songs; public boolean whole; public final List<String> notes = new ArrayList<>(); }
    /** the messages in a mod's own list of them */
    static Map<Integer, String[]> says(byte[] b) { Map<Integer, String[]> m = new HashMap<>(); if (b == null || b.length < 16) return m; int n = u32(b, 0); if (n < 0 || n > 5000) return m; for (int i = 0; i < n; i++) m.put(u32(b, 4 + i * 12), new String[]{wide(b, u32(b, 8 + i * 12)), wide(b, u32(b, 12 + i * 12))}); return m; }
    private static String wide(byte[] b, int at) { StringBuilder s = new StringBuilder(); for (int i = at; i >= 0 && i + 1 < b.length; i += 2) { char c = (char) u16(b, i); if (c == 0) break; s.append(c < ' ' ? ' ' : c == '|' ? '/' : c); } return s.toString().replaceAll("[^\\x20-\\u024F\\u2010-\\u2027]", "").replaceAll("\\s+", " ").trim(); }
    /** the names in a mod's list of levels: "1-2" (as the files count) to the name and what the map calls it */
    static Map<String, String[]> names(byte[] b) { Map<String, String[]> m = new HashMap<>(); if (b == null || u32(b, 0) != 0x4E575270) return m; int n = Math.min(64, u32(b, 4)); for (int i = 0; i < n; i++) { int s = u32(b, 8 + i * 4), c = Math.min(200, u32(b, s)); for (int k = 0; k < c; k++) { int e = s + 4 + k * 12; StringBuilder q = new StringBuilder(); for (int j = 0; j < u8(b, e + 4); j++) { char ch = (char) (u8(b, u32(b, e + 8) + j) - 0xD0 & 255); if (ch >= ' ') q.append(ch); } if (!q.isEmpty() && u8(b, e + 1) < 100) m.putIfAbsent((u8(b, e) + 1) + "-" + (u8(b, e + 1) + 1), new String[]{q.toString(), u8(b, e + 2) + "-" + u8(b, e + 3)}); } } return m; }
    /** Reads every level it finds in those files, with a mod's pictures, models and music. One level or many, they come back as an adventure with a map. */
    public static Pile pile(List<Path> from, Consumer<String> tell) throws IOException { return pile(from, tell, from); }
    /** only what's in main becomes levels, unless there's nothing in it; the rest helps with pictures and models */
    public static Pile pile(List<Path> from, Consumer<String> tell, List<Path> main) throws IOException {
        try (dev.padventure.wii.Find f = new dev.padventure.wii.Find(from)) {
            var K = dev.padventure.wii.Find.Kind.LEVEL; Map<String, Path> all = new TreeMap<>(f.all(K)); if (main.size() < from.size()) { List<Path> roots = main.stream().map(Path::toAbsolutePath).toList(); Map<String, Path> own = new TreeMap<>(); all.forEach((n, p) -> { if (p.getFileSystem() != java.nio.file.FileSystems.getDefault() || roots.stream().anyMatch(r -> p.toAbsolutePath().startsWith(r))) own.put(n, p); }); if (!own.isEmpty()) all = own; } if (all.isEmpty()) throw new IOException("No levels in there. They're files that end in .arc");
            Pile o = new Pile(); o.game = f.game; Adventure a = o.adventure = new Adventure(); var pack = o.pack = new dev.padventure.wii.Find.Packer(f); boolean whole = f.game != null && f.name.isEmpty() && all.values().stream().filter(p -> p.startsWith(f.game)).count() > all.size() / 2 && all.size() > 20; o.whole = whole; a.name = !f.name.isEmpty() ? f.name : whole ? "New Super Mario Bros. Wii" : all.size() == 1 ? "Wii level" : "Wii levels"; TreeMap<Integer, List<String>> worlds = new TreeMap<>(); int i = 0; boolean numbered = all.keySet().stream().filter(n -> n.matches("\\d\\d-\\d\\d")).count() > all.size() / 2;
            java.util.Set<String> far = new java.util.TreeSet<>();
            var T = dev.padventure.wii.Find.Kind.TILES; Map<Integer, String[]> says = says(f.get(dev.padventure.wii.Find.Kind.DATA, "Messages.bin")); Map<String, String[]> names = names(f.get(dev.padventure.wii.Find.Kind.DATA, "LevelInfo.bin")); Map<String, Boolean> drawable = new HashMap<>(); boolean plain = false; java.util.Set<Integer> cast = new java.util.TreeSet<>(); boolean mapped = !f.all(dev.padventure.wii.Find.Kind.MAP).isEmpty();
            for (var p : all.entrySet()) {
                String n0 = p.getKey(); tell.accept(n0 + "  (" + ++i + " of " + all.size() + ")"); int w = 1, n = 0; String name = n0;
                if (n0.matches("\\d\\d-\\d\\d")) { w = Integer.parseInt(n0.substring(0, 2)); n = Integer.parseInt(n0.substring(3)); String[] own = names.get(w + "-" + n); if (all.size() > 1 && names.isEmpty() && (n >= 26 && n <= 29 || n >= 33 && n <= 35 || n >= 40)) continue; if (!names.isEmpty() && own == null) continue; name = own != null ? own[0] : SPECIAL.containsKey(n) ? SPECIAL.get(n) : "Level " + w + "-" + n; } else if (numbered) w = 99;
                try {
                    byte[] b = Files.readAllBytes(p.getValue()); Map<String, byte[]> in = open(b); if (all.size() > 3 && in.keySet().stream().noneMatch(k -> k.endsWith("course1.bin"))) continue;
                    boolean pics = false; byte[] c1 = in.entrySet().stream().filter(e -> e.getKey().endsWith("course1.bin")).map(Map.Entry::getValue).findFirst().orElse(null); if (c1 != null) for (int s = 0; s < 4; s++) { StringBuilder t = new StringBuilder(); for (int q = u32(c1, 0) + s * 32; u8(c1, q) != 0 && t.length() < 32; q++) t.append((char) u8(c1, q)); String key = t.toString(); if (!key.isEmpty() && s > 0) pics |= drawable.computeIfAbsent(key, q -> { byte[] d = f.get(T, q); if (d == null) return false; try { return open(d).keySet().stream().anyMatch(e -> e.contains("_tex.bin")); } catch (IOException | RuntimeException e) { return false; } }); }
                    Got g = level(b, "wii-" + n0.toLowerCase().replaceAll("[^a-z0-9]+", "-"), name, t -> f.get(T, t), pics, says); plain |= !pics; a.levels.put(g.level.id, g.level); if (n < 26 || n == 36 || n == 38 || w == 99 || !names.isEmpty()) worlds.computeIfAbsent(w, k -> new ArrayList<>()).add(g.level.id); o.good++; if (all.size() <= 3) for (String s : g.notes) o.notes.add(s);
                    for (Area q : g.level.areas) { for (Spawn s : q.things) if (s.whole("wii") > 0) cast.add(s.whole("wii")); if (q.skin != null) { for (String s : q.skin.sets) if (!s.isEmpty()) pack.want(T, s); for (String s : q.skin.back) if (!s.isEmpty() && !pack.want(dev.padventure.wii.Find.Kind.OBJECT, s)) far.add(s); String song = song(f, q.skin.song); q.skin.song = song; if (!song.isEmpty()) pack.want(dev.padventure.wii.Find.Kind.MUSIC, song); } }
                } catch (IOException | RuntimeException e) { o.notes.add(n0 + ": " + (e instanceof IOException ? e.getMessage() : "something in it is damaged")); }
            }
            if (o.good == 0) throw new IOException(o.notes.isEmpty() ? "None of those files is a level" : o.notes.get(0));
            if (names.isEmpty()) for (var e : worlds.entrySet()) if (e.getKey() < 10) { String w = String.format("%02d-", e.getKey()); e.getValue().sort(java.util.Comparator.comparingInt((String s) -> { int n = Integer.parseInt(s.substring(s.length() - 2)); int q = ORDER[Math.max(1, e.getKey())].indexOf("," + n + ","); return q < 0 ? 1000 + n : q; })); }
            if (f.all(T).isEmpty()) o.notes.add(0, "There was no Texture folder next to the levels, so the ground is a guess. Import them together for the real shapes"); else if (plain) o.notes.add("Some tilesets were missing, so those levels look like Padventure's own. The game's Stage/Texture folder has them");
            if (!far.isEmpty() && !pack.empty()) o.notes.add(far.size() + " backgrounds weren't there (" + String.join(", ", far.stream().limit(4).toList()) + (far.size() > 4 ? "..." : "") + "). They're in the game's Object folder");
            int models = 0; for (String s : dev.padventure.wii.Cast.files(cast)) if (pack.want(dev.padventure.wii.Find.Kind.OBJECT, s)) models++; for (String s : new String[]{"AnimTiles.bin", "RandTiles.bin"}) pack.want(dev.padventure.wii.Find.Kind.DATA, s);
            if (!pack.empty() && models < 12) o.notes.add("Most of the game's models weren't there, so many of the enemies are Padventure's own. The game's Object folder has them");
            String[] th = {"meadow", "desert", "snow", "deep", "night", "cave", "sky", "volcano", "neon"};
            if (mapped) try { tell.accept("World maps"); dev.padventure.wii.Maps.read(f, pack, a, names); } catch (IOException | RuntimeException e) { a.worlds.clear(); o.notes.add("The world maps couldn't be read, so these are plain ones"); }
            if (a.worlds.isEmpty()) { for (var e : worlds.entrySet()) { int w = e.getKey(); a.worlds.add(map(a, e.getValue(), w == 99 ? "More" : "World " + w + (whole && w < LANDS.length ? ": " + LANDS[w][0] : ""), whole && w < LANDS.length ? LANDS[w][1] : th[(w - 1) % th.length])); }
                for (int w = 0; w + 1 < a.worlds.size(); w++) { World q = a.worlds.get(w), y = a.worlds.get(w + 1); World.Node out = q.nodes.get(q.nodes.size() - 1); out.to = (w + 1) + ":start"; y.node("start").kind = "pipe"; y.node("start").to = w + ":" + out.id; } }
            o.sets = pack.count(T); o.models = models; o.songs = pack.count(dev.padventure.wii.Find.Kind.MUSIC); return o;
        }
    }
    private static final String[] ORDER = {"", ",1,2,3,22,4,5,6,24,", ",1,2,3,22,4,5,6,24,", ",1,2,3,21,22,4,5,24,", ",1,2,3,22,4,21,5,24,38,", ",1,2,3,22,4,21,5,24,", ",1,2,3,4,22,5,6,24,38,", ",1,2,3,22,21,4,5,6,24,", ",1,2,3,22,4,5,6,7,38,24,", ",1,2,3,4,5,6,7,8,"};
    private static final String[][] LANDS = {{"", "meadow"}, {"Grassland", "meadow"}, {"Desert", "desert"}, {"Ice", "snow"}, {"Beach", "deep"}, {"Forest", "night"}, {"Mountains", "cave"}, {"Sky", "sky"}, {"Volcano", "volcano"}, {"Rainbow", "neon"}};
    /** which file a room's music number stands for */
    private static String song(dev.padventure.wii.Find f, String n) { int id = Integer.parseInt(n.isEmpty() ? "0" : n); String want = dev.padventure.wii.Cast.song(id); if (want.isEmpty()) return ""; for (String s : f.all(dev.padventure.wii.Find.Kind.MUSIC).keySet()) if (s.matches("(?i)" + want) && !s.matches("(?i).*(fast|_f)([_.].*)?")) return s; return ""; }
    /** a map that winds back and forth, everything open: people came to play one of these, not to earn it */
    public static World map(Adventure a, List<String> ids, String name, String theme) {
        int rows = (ids.size() + 7) / 7; World w = new World(32, Math.max(14, rows * 4 + 5)); w.name = name; w.theme = theme;
        for (int y = 0; y < w.h; y++) for (int x = 0; x < w.w; x++) w.land[y * w.w + x] = x < 1 || y < 1 || x > w.w - 2 || y > w.h - 2 ? '~' : (x * 7 + y * 5) % 11 == 0 && y % 4 != 3 ? '*' : '.';
        World.Node was = node(w, "start", "dot", "", 3, 3);
        for (int i = 0; i < ids.size(); i++) { int k = i + 1, r = k / 7, c = k % 7; World.Node n = node(w, "n" + k, ids.get(i).matches("wii-\\d\\d-2[2-5]") ? "fort" : "level", ids.get(i), 3 + (r % 2 == 0 ? c : 6 - c) * 4, 3 + r * 4); path(w, was, n); was = n; }
        int k = ids.size() + 1, r = k / 7, c = k % 7; path(w, was, node(w, "out", "pipe", "", 3 + (r % 2 == 0 ? c : 6 - c) * 4, 3 + r * 4)); return w;
    }
    private static World.Node node(World w, String id, String kind, String level, int x, int y) { World.Node n = new World.Node(); n.id = id; n.kind = kind; n.level = level; n.x = x; n.y = Math.min(w.h - 2, y); w.nodes.add(n); return n; }
    private static void path(World w, World.Node a, World.Node b) { World.Path p = new World.Path(); p.a = a.id; p.b = b.id; p.by = "free"; w.paths.add(p); }
}
