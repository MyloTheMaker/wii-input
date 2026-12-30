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
import java.util.stream.Stream;

/** Reads levels from New Super Mario Bros. Wii, out of files people already have: their own copy's files, or levels made with a level editor. The way a level is built comes across, everything in it becomes what Padventure has that's most like it. No pictures or sounds are read. */
public final class Wii {
    private static final int BIG = 1 << 26;
    // ---------------------------------------------------------------- numbers and archives
    private static int u8(byte[] b, int i) { return i < 0 || i >= b.length ? 0 : b[i] & 255; }
    private static int u16(byte[] b, int i) { return u8(b, i) << 8 | u8(b, i + 1); }
    private static int u32(byte[] b, int i) { return u16(b, i) << 16 | u16(b, i + 2); }
    /** what's in an archive: path → file */
    public static Map<String, byte[]> open(byte[] b) throws IOException {
        b = unpack(b);
        if (u32(b, 0) != 0x55AA382D) throw new IOException("that isn't a level or tileset archive");
        int root = u32(b, 4), n = u32(b, root + 8), names = root + n * 12; Map<String, byte[]> m = new LinkedHashMap<>();
        if (n < 1 || n > 100000 || names > b.length) throw new IOException("the archive is damaged");
        String[] dir = new String[64]; int[] end = new int[64]; int d = 0; dir[0] = ""; end[0] = n;
        for (int i = 1; i < n; i++) {
            while (d > 0 && i >= end[d]) d--;
            int q = root + i * 12, at = names + (u32(b, q) & 0xFFFFFF), e = at; while (e < b.length && b[e] != 0) e++; if (at > e) throw new IOException("the archive is damaged");
            String name = new String(b, at, e - at, StandardCharsets.ISO_8859_1); int from = u32(b, q + 4), size = u32(b, q + 8);
            if (b[q] != 0) { if (d > 62) throw new IOException("the archive is damaged"); d++; dir[d] = name.equals(".") ? dir[d - 1] : dir[d - 1] + name + "/"; end[d] = size; }
            else { if (from < 0 || size < 0 || (long) from + size > b.length) throw new IOException("the archive is cut off"); m.put(dir[d] + name, java.util.Arrays.copyOfRange(b, from, from + size)); }
        }
        return m;
    }
    /** undoes the two usual kinds of compression */
    static byte[] unpack(byte[] b) throws IOException {
        int k = u8(b, 0); if (k != 0x10 && k != 0x11) { if (k == 0x40) throw new IOException("it's compressed in a way that can't be read yet. A level editor can save it as .arc"); return b; }
        int size = u8(b, 1) | u8(b, 2) << 8 | u8(b, 3) << 16, i = 4; if (size == 0) { size = u8(b, 4) | u8(b, 5) << 8 | u8(b, 6) << 16 | u8(b, 7) << 24; i = 8; }
        if (size < 0 || size > BIG) throw new IOException("it's far too big");
        byte[] o = new byte[size]; int n = 0;
        while (n < size && i < b.length) {
            int f = u8(b, i++);
            for (int q = 7; q >= 0 && n < size && i < b.length; q--) {
                if ((f >> q & 1) == 0) { o[n++] = b[i++]; continue; }
                int a = u8(b, i++), c = u8(b, i++), len, back;
                if (k == 0x10) { len = (a >> 4) + 3; back = ((a & 15) << 8 | c) + 1; }
                else if (a >> 4 > 1) { len = (a >> 4) + 1; back = ((a & 15) << 8 | c) + 1; }
                else if (a >> 4 == 0) { int e = u8(b, i++); len = ((a & 15) << 4 | c >> 4) + 17; back = ((c & 15) << 8 | e) + 1; }
                else { int e = u8(b, i++), g = u8(b, i++); len = ((a & 15) << 12 | c << 4 | e >> 4) + 273; back = ((e & 15) << 8 | g) + 1; }
                if (back > n) throw new IOException("the compressed part is damaged");
                while (len-- > 0 && n < size) { o[n] = o[n - back]; n++; }
            }
        }
        return o;
    }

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
    private record Made(Tile t, String in) {}
    private static final Made NONE = new Made(Tile.AIR, null);
    private Made square(int t) {
        int slot = t >> 8 & 3, i = (t & 255) * 8; Set s = sets[slot]; if (t == 0 || s == null || i + 7 >= s.chk.length) return NONE;
        int b0 = u8(s.chk, i), b1 = u8(s.chk, i + 1), b2 = u8(s.chk, i + 2), b3 = u8(s.chk, i + 3), b5 = u8(s.chk, i + 5), b7 = u8(s.chk, i + 7);
        if ((b3 & 32) != 0) return new Made(b7 < SLOPES.length ? SLOPES[b7] : Tile.GROUND, null);
        if ((b3 & 64) != 0) return new Made(Tile.GROUND, null);
        if ((b3 & 2) != 0) return new Made(Tile.COIN, null);
        if ((b2 & 16) != 0) return new Made(Tile.SPIKES, null);
        if ((b2 & 4) != 0) return new Made(Tile.VINE, null);
        if ((b3 & 8) != 0) return new Made(Tile.CRACKED, null);
        if ((b3 & 4) != 0) return new Made(Tile.PRIZE, b7 < ASKS.length ? ASKS[b7] : "coin");
        if ((b2 & 128) != 0) return new Made(Tile.PLANK, null);
        if ((b2 & 8) != 0) return b7 == 0 ? NONE : new Made(b7 == 3 ? Tile.PLANK : Tile.HARD, null);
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

    /** What came of it: the level, and what somebody should know about it. */
    public record Got(Level level, List<String> notes) {}
    public static Got level(byte[] arc, String id, String name, Tiles tiles) throws IOException { return new Wii(tiles).read(arc, id, name); }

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
                Area a = new Area(w, h, 2); a.name = "Area " + c + (zones > 1 ? ", room " + (z + 1) : ""); a.theme = theme(ts[1] + ts[0]); l.areas.add(a); where.add(new int[]{c, x, y, w, h});
            }
            for (int q = 2; q > 0; q--) { byte[] o = in.get("course" + c + "_bgdatL" + q + ".bin"); if (o != null) for (int i = 0; i + 9 < o.length && u16(o, i) != 0xFFFF; i += 10) put(l, where, was, q - 1, u16(o, i) >> 12, u16(o, i) & 0xFFF, u16(o, i + 2), u16(o, i + 4), Math.min(1024, u16(o, i + 6)), Math.min(512, u16(o, i + 8))); }
            for (int i = 0; i + 15 < n[7]; i += 16) { int p = at[7] + i; if (u32(b, p) == -1) break; int k = u16(b, p); String s = thing(l, where, was, b, p, k, at[10], n[10]); if (s != null) lost.merge(s, 1, Integer::sum); }
            for (int i = 0; i + 19 < n[6]; i += 20) { int p = at[6] + i; ways.add(new Way(c, u8(b, p + 8), u16(b, p) / 16f, u16(b, p + 2) / 16f, u8(b, p + 9) == 0 ? c : u8(b, p + 9), u8(b, p + 10), u8(b, p + 11), (u16(b, p + 16) & 0x80) == 0)); }
        }
        if (l.areas.isEmpty()) throw new IOException("there's no level in it");
        for (Area a : l.areas) solid(a);
        ways(l, where, ways, first, start);
        for (int i = 0; i < l.areas.size(); i++) { Area a = l.areas.get(i); boolean back = false; for (int t : a.tiles[1]) back |= t != 0; if (!back) a.size(a.w, a.h, 1, 0, 0); }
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
    /** top is the row line above it */
    private void pipe(Area a, int o, int x, int top, int w, int h) {
        String col = o < 73 ? "copper" : o < 79 ? "gold" : "red"; int k = o < 73 ? o - 65 : o < 79 ? o - 73 : o - 79; String dir = switch (k) { case 0 -> "up"; case 1 -> "down"; case 2 -> "left"; case 3 -> "right"; default -> null; };
        if (dir == null) { for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) a.set(0, x + c, top - 1 - r, Tile.HARD); return; }
        pipe(a, dir, x, top, w, h, col);
    }
    private static Spawn pipe(Area a, String dir, int x, int top, int w, int h, String col) { Spawn s = switch (dir) { case "up" -> new Spawn("pipe", x + 1, top, 0).with("len", h); case "down" -> new Spawn("pipe", x + 1, top - h, 0).with("len", h); case "left" -> new Spawn("pipe", x, top - 2, 0).with("len", w); default -> new Spawn("pipe", x + w, top - 2, 0).with("len", w); }; s.with("dir", dir).with("color", col).with("id", ""); a.things.add(s); return s; }
    /** Nothing lies loose inside the ground. */
    private void solid(Area a) { a.things.removeIf(s -> s.x < -2 || s.y < -4 || s.x > a.w + 2 || s.y > a.h + 4); }

    // ---------------------------------------------------------------- everybody and everything in it
    private static float down(Area a, float x, float y) { int c = (int) Math.floor(x), r = (int) Math.floor(y); while (r < a.h && Tile.of(a.get(0, c, r)).solid) r++; int s = r; while (r > 0) { Tile t = Tile.of(a.get(0, c, r - 1)); if (t.solid || t.oneway || t.slope) return r; r--; } return s; }
    private static final Map<Integer, String> FOES = Map.ofEntries(Map.entry(20, "stump"), Map.entry(21, "stump+"), Map.entry(24, "roly"), Map.entry(25, "spiker"), Map.entry(26, "spiker"), Map.entry(57, "roly"), Map.entry(58, "roly+"), Map.entry(60, "spiker"), Map.entry(47, "pounder"), Map.entry(48, "pounder"), Map.entry(61, "peeker*"), Map.entry(131, "peeker"), Map.entry(323, "peeker"), Map.entry(80, "tosser"), Map.entry(94, "tosser"), Map.entry(95, "tosser"), Map.entry(120, "tosser"), Map.entry(272, "tosser"), Map.entry(308, "tosser"), Map.entry(352, "tosser"), Map.entry(105, "tosser"), Map.entry(100, "bat"), Map.entry(134, "bat"), Map.entry(158, "bat"), Map.entry(101, "fizz"), Map.entry(269, "fizz"), Map.entry(111, "nibbler"), Map.entry(112, "nibbler"), Map.entry(115, "nibbler"), Map.entry(150, "nibbler"), Map.entry(151, "nibbler"), Map.entry(180, "nibbler"), Map.entry(196, "nibbler"), Map.entry(233, "nibbler"), Map.entry(334, "nibbler"), Map.entry(335, "nibbler"), Map.entry(395, "nibbler"), Map.entry(118, "roly"), Map.entry(119, "roly"), Map.entry(195, "roly"), Map.entry(232, "roly"), Map.entry(296, "roly"), Map.entry(130, "spiker"), Map.entry(146, "spiker"), Map.entry(230, "spiker"), Map.entry(240, "spiker"), Map.entry(414, "spiker"), Map.entry(170, "stump"), Map.entry(198, "stump*"), Map.entry(199, "stump*"), Map.entry(200, "stump"), Map.entry(303, "stump"), Map.entry(271, "stump"), Map.entry(177, "wheel"));
    private static final Map<Integer, String> BOSSES = Map.ofEntries(Map.entry(189, "driller"), Map.entry(192, "driller"), Map.entry(415, "driller"), Map.entry(340, "frostbyte"), Map.entry(381, "frostbyte"), Map.entry(336, "clog"), Map.entry(375, "clog"), Map.entry(344, "gearhead"), Map.entry(349, "gearhead"), Map.entry(347, "surge"), Map.entry(364, "surge"), Map.entry(337, "blackout"), Map.entry(372, "blackout"), Map.entry(348, "gust"), Map.entry(365, "gust"), Map.entry(363, "surge"), Map.entry(211, "surge"), Map.entry(405, "gust"), Map.entry(406, "driller"), Map.entry(427, "blackout"), Map.entry(383, "blackout"), Map.entry(419, "unplug"), Map.entry(431, "unplug"));
    /** things that only run the original's own machinery */
    private static final java.util.Set<Integer> QUIET = java.util.Set.of(33, 34, 35, 36, 37, 38, 39, 64, 110, 161, 162, 163, 164, 165, 179, 191, 206, 248, 249, 305, 306, 314, 317, 358, 374, 399, 407, 408, 409, 435, 436, 454, 459, 461, 463, 465, 468, 477, 482, 187, 186);
    private static final String[] INSIDE = {"coin", "coin", "fire", "fire", "rotor", "seal", "mini", "star", "star", "wing", "coins", "life", "vine", "spring", "heart", "ice"};

    /** Puts one thing in its room. Gives back what it was called when there's nothing like it. */
    private String thing(Level l, List<int[]> where, int from, byte[] b, int p, int k, int loc, int locs) {
        float X = u16(b, p + 2) / 16f, Y = u16(b, p + 4) / 16f; int i = -1; for (int q = from; q < l.areas.size(); q++) { int[] z = where.get(q); if (X >= z[1] - 1 && X < z[1] + z[3] + 1 && Y >= z[2] - 1 && Y < z[2] + z[4] + 1) i = q; } if (i < 0) return null;
        Area a = l.areas.get(i); int[] z = where.get(i); float x = X - z[1] + .5f, y = z[4] - (Y - z[2]) - 1; int cx = (int) Math.floor(x), cy = (int) Math.floor(y), v = nib(b, p, 12); java.util.function.BiFunction<String, float[], Spawn> add = (t, q) -> { Spawn s = new Spawn(t, q[0], q[1], 0); a.things.add(s); return s; }; float[] here = {x, y};
        String f = FOES.get(k); if (f != null) { String t = f.replaceAll("[+*]", ""); Spawn s = add.apply(t, here); if (f.endsWith("+")) s.with("wings", 1); if (f.endsWith("*")) s.with("big", 1); return null; }
        String big = BOSSES.get(k); if (big != null) { if (a.things.stream().noneMatch(s -> Foe.BOSSES.containsKey(s.type))) add.apply(big, new float[]{x, down(a, x, y)}); return null; }
        switch (k) {
            case 32 -> add.apply("medal", new float[]{x + .5f, y - .6f}).with("n", Math.min(2, nib(b, p, 10)) + 1);
            case 113 -> add.apply("goal", new float[]{x, down(a, x, y)}).with("exit", (nib(b, p, 5) & 1) != 0 ? "secret" : "normal");
            case 188 -> add.apply("check", new float[]{x, down(a, x, y)});
            case 147, 225, 237, 253, 284, 390 -> { if (a.get(0, cx, cy) == 0) a.set(0, cx, cy, Tile.COIN); }
            case 65, 69, 73, 74, 75, 76 -> add.apply("eel", new float[]{x + .5f, y}); case 66, 70 -> add.apply("eel", new float[]{x + .5f, y}).with("dir", "down");
            case 62 -> add.apply("wheel", here).with("arms", (nib(b, p, 11) & 1) + 1).with("size", Math.max(2, v + 2)).with("speed", nib(b, p, 10) == 1 ? 3 : 1.6f);
            case 92, 93, 136, 338 -> { add.apply("blaster", here).with("face", nib(b, p, 10) == 2 ? "right" : "left"); }
            case 104, 193, 194 -> add.apply("saw", here).with("points", "0,0;.1,0"); case 63, 98 -> add.apply("saw", here).with("points", "0,0;-5,0"); case 108, 343 -> add.apply("saw", here).with("points", "0,0;4,0;4,3;0,3;0,0"); case 109 -> add.apply("wheel", here).with("size", 3).with("speed", 1.6f); case 46 -> add.apply("saw", here).with("points", "0,-3;0,5").with("speed", ".12");
            case 148, 78, 223 -> add.apply("spring", here);
            case 156 -> add.apply("ring", here).with("gives", new String[]{"fire", "rotor", "seal", "ice"}[nib(b, p, 11) & 3]);
            case 144, 357, 145 -> { }
            case 207, 175, 255, 402, 433, 208 -> { a.set(0, cx, cy, Tile.PRIZE); a.inside.get(0).put(cy * a.w + cx, INSIDE[v]); } case 209, 256, 403 -> { a.set(0, cx, cy, Tile.BRICK); if (v > 0) a.inside.get(0).put(cy * a.w + cx, INSIDE[v]); } case 221 -> { a.set(0, cx, cy, Tile.HIDDEN); a.inside.get(0).put(cy * a.w + cx, INSIDE[v]); }
            case 176, 422, 423 -> { a.set(0, cx, cy, Tile.PRIZE); a.inside.get(0).put(cy * a.w + cx, new String[]{"fire", "rotor", "ice", "seal"}[v & 3]); }
            case 23, 28, 122 -> { int w = Math.max(3, v + 1); add.apply("platform", new float[]{x + w / 2f - .5f, y + .5f}).with("w", w).with("points", "0,0;" + (nib(b, p, 8) == 1 ? "-" : "") + Math.max(3, nib(b, p, 10)) + ",0"); }
            case 31, 27 -> { int w = Math.max(3, v + 1); add.apply("platform", new float[]{x + w / 2f - .5f, y + .5f}).with("w", w).with("points", "0,0;0," + (nib(b, p, 8) == 1 ? "-" : "") + Math.max(3, nib(b, p, 10))); }
            case 50, 242 -> { int w = Math.max(2, v + 1); add.apply("platform", new float[]{x + w / 2f - .5f, y + .5f}).with("w", w).with("move", "fall"); }
            case 106, 327, 396, 397, 257, 59 -> add.apply("platform", new float[]{x + 1, y + .5f}).with("w", 4).with("move", "ride").with("points", "0,0;8,0"); case 129, 52, 97, 107 -> add.apply("platform", new float[]{x, y}).with("w", 3).with("move", "circle").with("points", "0,0;4,0");
            case 441, 228, 231, 172, 382 -> { int w = Math.max(3, v + 2); for (int c = 0; c < w; c++) if (a.in(0, cx + c, cy) && a.get(0, cx + c, cy) == 0) a.set(0, cx + c, cy, Tile.CLOUD); }
            case 178 -> { add.apply("platform", new float[]{x, y - 2}).with("w", 4).with("points", "0,0;0,3"); add.apply("platform", new float[]{x + 7, y - 2}).with("w", 4).with("points", "0,3;0,0"); }
            case 212, 355, 360 -> { float r = new float[]{2, 9, 16, 25, 32, 5, 7, 10}[Math.min(7, nib(b, p, 7))]; StringBuilder s = new StringBuilder(); for (int q = -6; q <= 6; q++) { double t = q / 6. * Math.PI * .42; s.append(s.isEmpty() ? "" : ";").append(String.format(java.util.Locale.ROOT, "%.1f,%.1f", Math.sin(t) * r, Math.cos(t) * r)); } add.apply("hill", new float[]{x + .5f, y - .5f}).with("points", s.toString()); }
            case 298, 299, 300, 227, 434 -> add.apply("cannon", here).with("aim", new int[]{45, 135, 270, 90}[v & 3]);
            case 386 -> a.set(0, cx, cy, Tile.BOOM); case 41, 44 -> a.set(0, cx, cy, Tile.FLIP); case 40, 42, 43, 45, 478, 479 -> a.set(0, cx, cy, Tile.SWITCH);
            case 393 -> add.apply("rotor", here); case 171 -> add.apply("fire", here); case 416 -> add.apply("life", here); case 77 -> add.apply("key", here); case 310, 143 -> add.apply("arrow", here);
            case 201, 265, 311, 342 -> a.set(0, cx, cy, Tile.SPIKES); case 280, 294, 385 -> a.set(0, cx, cy, Tile.ICE); case 289, 388 -> a.set(0, cx, cy, Tile.WOOD); case 157 -> { for (int q = 0; q < 4; q++) a.set(0, cx + q % 2, cy - q / 2, Tile.BRICK); }
            case 330, 437, 444, 464 -> { for (int r = cy; r > cy - 8 && r >= 0 && a.get(0, cx, r) == 0; r--) a.set(0, cx, r, Tile.VINE); }
            case 339, 377, 450 -> pipe(a, "up", cx, cy + 1, 2, v + 2, colour(nib(b, p, 11))); case 353, 378 -> pipe(a, "down", cx, cy + 1, 2, v + 2, colour(nib(b, p, 11))); case 379 -> pipe(a, "right", cx, cy + 1, v + 2, 2, colour(nib(b, p, 11))); case 380 -> pipe(a, "left", cx, cy + 1, v + 2, 2, colour(nib(b, p, 11)));
            case 182, 259, 276, 277, 278, 452 -> add.apply("door", new float[]{x + .5f, down(a, x + .5f, y)});
            case 274, 286 -> add.apply("gear", here); case 387 -> { if (a.get(0, cx, cy) == 0) a.set(0, cx, cy, Tile.BUSH); } case 424 -> add.apply("tree", new float[]{x, down(a, x, y)}); case 359 -> add.apply("lamp", new float[]{x, down(a, x, y)});
            case 138, 139, 216, 53 -> {
                int x0 = 0, x1 = a.w, y0 = 0, y1 = Math.min(a.h, cy + 1), id = nib(b, p, 11) << 4 | v; if (id > 0 && k != 138) for (int q = 0; q + 11 < locs; q += 12) if (u8(b, loc + q + 8) == id) { x0 = u16(b, loc + q) / 16 - z[1]; x1 = x0 + (u16(b, loc + q + 4) + 15) / 16; y1 = z[4] - (u16(b, loc + q + 2) / 16 - z[2]); y0 = y1 - (u16(b, loc + q + 6) + 15) / 16; }
                int t = (k == 138 ? Tile.WATER : k == 53 ? Tile.SAND : Tile.LAVA).ordinal(); for (int r = Math.max(0, y0); r < Math.min(a.h, y1); r++) for (int c = Math.max(0, x0); c < Math.min(a.w, x1); c++) if (k == 138 || a.get(0, c, r) == 0 || a.get(0, c, r) == Tile.WATER.ordinal()) { if (k != 138) a.set(0, c, r, t); else if (!Tile.of(a.get(0, c, r)).solid && !Tile.of(a.get(0, c, r)).slope) a.put(0, c, r, t); }
                if (k == 138) a.music = "deep";
            }
            default -> { return QUIET.contains(k) ? null : "sprite " + k; }
        }
        return null;
    }
    private static String colour(int c) { return switch (c) { case 1 -> "red"; case 2 -> "gold"; case 3 -> "blue"; default -> "copper"; }; }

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
            if (s == null && dir == null) { if (!door && !used.contains(key)) continue; float dx = x + (door ? 1 : .5f); s = new Spawn("door", dx, down(a, dx, Math.max(0, y - (door ? 2 : 1))), 0); a.things.add(s); }
            else if (s == null) { int px = Math.round(x), top = Math.round(y), len = 1; if (dir.equals("up")) { if (!Tile.of(a.get(0, px, top - 1)).solid) top--; while (top - 1 - len >= 0 && len < 8 && Tile.of(a.get(0, px, top - 1 - len)).solid && Tile.of(a.get(0, px, top - 1 - len)) != Tile.GROUND) len++; } s = pipe(a, dir, px, top, dir.equals("up") || dir.equals("down") ? 2 : 2, dir.equals("up") ? len + 1 : 2, "copper"); }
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
    public static final class Pile { public Adventure adventure; public int good; public final List<String> notes = new ArrayList<>(); }
    /** Reads every level it finds in those files and folders. One level or many, they come back as an adventure with a map. */
    public static Pile pile(List<Path> from, Consumer<String> tell) throws IOException {
        List<Path> all = new ArrayList<>(); Map<String, Path> tiles = new HashMap<>(); List<Path> look = new ArrayList<>(from);
        for (Path p : from) { Path d = Files.isDirectory(p) ? p : p.getParent(); for (int i = 0; i < 3 && d != null; i++, d = d.getParent()) for (String s : new String[]{"Texture", "Tilesets", "Stage/Texture"}) if (Files.isDirectory(d.resolve(s))) look.add(d.resolve(s)); }
        for (Path p : look) try (Stream<Path> s = Files.walk(p, 8)) { for (Path q : (Iterable<Path>) s.limit(60000)::iterator) { String n = q.getFileName() == null ? "" : q.getFileName().toString().toLowerCase(); if (!n.matches(".*\\.arc(\\.lz|\\.lh)?") || !Files.isRegularFile(q) || Files.size(q) > BIG) continue; String b = q.getFileName().toString().replaceAll("(?i)\\.arc.*$", ""); if (b.matches("Pa[0-3].*")) tiles.put(b, q); else if (!all.contains(q)) all.add(q); } }
        all.sort(java.util.Comparator.comparing(p -> p.getFileName().toString())); if (all.isEmpty()) throw new IOException("No levels in there. They're files that end in .arc");
        Map<String, byte[]> had = new HashMap<>(); Tiles t = n -> had.computeIfAbsent(n, k -> { Path p = tiles.get(k); try { return p == null ? null : Files.readAllBytes(p); } catch (IOException e) { return null; } });
        Pile o = new Pile(); Adventure a = o.adventure = new Adventure(); a.name = all.size() == 1 ? "Wii level" : "Wii levels"; TreeMap<Integer, List<String>> worlds = new TreeMap<>(); int i = 0; boolean numbered = all.stream().filter(p -> p.getFileName().toString().matches("\\d\\d-\\d\\d\\..*")).count() > all.size() / 2;
        for (Path p : all) {
            String f = p.getFileName().toString().replaceAll("(?i)\\.arc.*$", ""); tell.accept(f + "  (" + ++i + " of " + all.size() + ")"); int w = 1, n = 0; String name = f;
            if (f.matches("\\d\\d-\\d\\d")) { w = Integer.parseInt(f.substring(0, 2)); n = Integer.parseInt(f.substring(3)); if (all.size() > 1 && (n >= 26 && n <= 29 || n >= 33 && n <= 35 || n >= 40)) continue; name = SPECIAL.containsKey(n) ? SPECIAL.get(n) : "Level " + w + "-" + n; } else if (numbered) w = 99;
            try { byte[] b = Files.readAllBytes(p); if (all.size() > 3 && !open(b).keySet().stream().anyMatch(k -> k.endsWith("course1.bin"))) continue; Got g = level(b, "wii-" + f.toLowerCase().replaceAll("[^a-z0-9]+", "-"), name, t); a.levels.put(g.level.id, g.level); worlds.computeIfAbsent(w, k -> new ArrayList<>()).add(g.level.id); o.good++; if (all.size() <= 3) for (String s : g.notes) o.notes.add(s); }
            catch (IOException | RuntimeException e) { o.notes.add(f + ": " + (e instanceof IOException ? e.getMessage() : "something in it is damaged")); }
        }
        if (o.good == 0) throw new IOException(o.notes.isEmpty() ? "None of those files is a level" : o.notes.get(0));
        if (tiles.isEmpty()) o.notes.add(0, "There was no Texture folder next to the levels, so the ground is a guess. Import them together for the real shapes");
        String[] th = {"meadow", "desert", "snow", "deep", "night", "cave", "sky", "volcano", "neon"};
        for (var e : worlds.entrySet()) a.worlds.add(map(a, e.getValue(), e.getKey() == 99 ? "More" : "World " + e.getKey(), th[(e.getKey() - 1) % th.length]));
        for (int w = 0; w + 1 < a.worlds.size(); w++) { World q = a.worlds.get(w), z = a.worlds.get(w + 1); World.Node out = q.nodes.get(q.nodes.size() - 1); out.to = (w + 1) + ":start"; z.node("start").kind = "pipe"; z.node("start").to = w + ":" + out.id; }
        return o;
    }
    /** a map that winds back and forth, everything open: people came to play one of these, not to earn it */
    public static World map(Adventure a, List<String> ids, String name, String theme) {
        int rows = (ids.size() + 7) / 7; World w = new World(32, Math.max(14, rows * 4 + 5)); w.name = name; w.theme = theme;
        for (int y = 0; y < w.h; y++) for (int x = 0; x < w.w; x++) w.land[y * w.w + x] = x < 1 || y < 1 || x > w.w - 2 || y > w.h - 2 ? '~' : (x * 7 + y * 5) % 11 == 0 && y % 4 != 3 ? '*' : '.';
        World.Node was = node(w, "start", "dot", "", 3, 3);
        for (int i = 0; i < ids.size(); i++) { int k = i + 1, r = k / 7, c = k % 7; World.Node n = node(w, "n" + k, "level", ids.get(i), 3 + (r % 2 == 0 ? c : 6 - c) * 4, 3 + r * 4); path(w, was, n); was = n; }
        int k = ids.size() + 1, r = k / 7, c = k % 7; path(w, was, node(w, "out", "pipe", "", 3 + (r % 2 == 0 ? c : 6 - c) * 4, 3 + r * 4)); return w;
    }
    private static World.Node node(World w, String id, String kind, String level, int x, int y) { World.Node n = new World.Node(); n.id = id; n.kind = kind; n.level = level; n.x = x; n.y = Math.min(w.h - 2, y); w.nodes.add(n); return n; }
    private static void path(World w, World.Node a, World.Node b) { World.Path p = new World.Path(); p.a = a.id; p.b = b.id; p.by = "free"; w.paths.add(p); }
}
