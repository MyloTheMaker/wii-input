package dev.padventure.wii;

import dev.padventure.game.Adventure;
import dev.padventure.game.Area;
import dev.padventure.game.J;
import dev.padventure.game.Level;
import dev.padventure.game.Tile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Lets Padventure's own levels wear the blocks of an adventure that was brought in. Nothing says which picture belongs where,
 * but every imported level shows it: this looks at all of them, and remembers which squares of a set stand on top, at the edges,
 * in corners and on slopes, and which ones come next to each other.
 */
public final class Dress {
    /** what's known about one set of squares */
    public static final class Cut {
        public String set = ""; public String[] back = {"", ""}; public float[][] roll = {{.25f, .25f, 0, 0, 1}, {.125f, .125f, 0, 0, 1}};
        /** place in the ground (see key) to square to how often; and which square is how often to the right of, and below, another */
        final Map<Integer, Map<Integer, Integer>> at = new HashMap<>(), right = new HashMap<>(), below = new HashMap<>(); int seen;
        private int[] fill; private Area.Skin skin;
    }
    public final Map<String, Cut> cuts = new TreeMap<>();
    /** the set with the blocks every level has */
    public String common = "Pa0_jyotyu";
    /** a set as something a level wears, to look its pictures up with */
    public Area.Skin skin(Cut c) { if (c.skin == null) { c.skin = new Area.Skin(0); c.skin.sets = new String[]{common, c.set, "", ""}; c.skin.back = c.back; c.skin.roll = c.roll; } return c.skin; }

    // ---------------------------------------------------------------- where a square is
    /** 0 open, 1 ground, 2 a slope */
    private static int side(Tile t) { return t == Tile.GROUND ? 1 : t.slope && t != Tile.HALF ? 2 : 0; }
    private static Tile at(Area a, int l, int x, int y) { return Tile.of(a.get(l, Math.max(0, Math.min(a.w - 1, x)), Math.max(0, Math.min(a.h - 1, y)))); }
    /** Slopes go by themselves. Ground goes by what's around it; corners only count between two sides that are both filled. */
    private static int key(Area a, int l, int x, int y) {
        Tile t = at(a, l, x, y); if (side(t) == 2) return 1 << 20 | t.ordinal(); int u = side(at(a, l, x, y + 1)), d = side(at(a, l, x, y - 1)), w = side(at(a, l, x - 1, y)), e = side(at(a, l, x + 1, y));
        int k = u * 27 + d * 9 + w * 3 + e; int c = 0; if (u == 1 && w == 1 && side(at(a, l, x - 1, y + 1)) == 0) c |= 1; if (u == 1 && e == 1 && side(at(a, l, x + 1, y + 1)) == 0) c |= 2; if (d == 1 && w == 1 && side(at(a, l, x - 1, y - 1)) == 0) c |= 4; if (d == 1 && e == 1 && side(at(a, l, x + 1, y - 1)) == 0) c |= 8;
        return (u == 2 ? 1 + at(a, l, x, y + 1).ordinal() : 0) << 12 | k << 4 | c;
    }
    /** the same place, seen less and less exactly */
    private static List<Integer> keys(int k) {
        List<Integer> l = new ArrayList<>(); l.add(k); if (k >> 20 != 0) return l; int c = k & 15, q = k >> 4 & 255, u = q / 27, d = q / 9 % 3, w = q / 3 % 3, e = q % 3;
        l.add(q << 4 | c); u = Math.min(1, u); d = Math.min(1, d); w = Math.min(1, w); e = Math.min(1, e); l.add(one(u, d, w, e, c)); for (int b = 1; b < 16; b <<= 1) if ((c & b) != 0) l.add(one(u, d, w, e, b)); if (c != 0) l.add(one(u, d, w, e, 0));
        if (u == 0) { l.add(one(0, 1, w, e, 0)); if (w == 0 && e == 0) l.add(one(0, 1, 0, 1, 0)); l.add(one(0, 1, 1, 1, 0)); } else { if (d == 0) l.add(one(1, 1, w, e, 0)); if (w == 0) l.add(one(1, 1, 0, 1, 0)); if (e == 0) l.add(one(1, 1, 1, 0, 0)); if (d == 0) l.add(one(1, 0, 1, 1, 0)); }
        l.add(one(1, 1, 1, 1, 0)); return l;
    }
    private static int one(int u, int d, int w, int e, int c) { return (u * 27 + d * 9 + w * 3 + e) << 4 | c; }
    private static final int FULL = one(1, 1, 1, 1, 0);

    // ---------------------------------------------------------------- learning
    private static void more(Map<Integer, Map<Integer, Integer>> m, int k, int v) { m.computeIfAbsent(k, q -> new HashMap<>()).merge(v, 1, Integer::sum); }
    public static Dress learn(Adventure from) {
        Map<String, Cut> sets = new LinkedHashMap<>(); Map<String, Map<String, Integer>> themes = new HashMap<>(); Map<String, Map<String, Object[]>> backs = new HashMap<>(); Map<String, Integer> first = new HashMap<>();
        for (Level v : from.levels.values()) for (Area a : v.areas) {
            if (a.skin == null) continue; if (!a.skin.sets[0].isEmpty()) first.merge(a.skin.sets[0], 1, Integer::sum); int[] p = a.skin.pic[1]; Map<String, Integer> here = new HashMap<>();
            for (int y = 1; y < a.h - 1; y++) for (int x = 1; x < a.w - 1; x++) {
                int i = y * a.w + x, k = p[i]; if (k < 256 || k >= 1024 || side(Tile.of(a.tiles[0][i])) == 0) continue; String n = a.skin.sets[k >> 8]; if (n.isEmpty()) continue; int s = k >> 8, q = k & 255; Cut c = sets.computeIfAbsent(n, z -> new Cut()); c.set = n; c.seen++; here.merge(n, 1, Integer::sum);
                more(c.at, key(a, 0, x, y), q); int r = p[i + 1], d = p[i - a.w]; if (r >> 8 == s && side(Tile.of(a.tiles[0][i + 1])) != 0) more(c.right, q, r & 255); if (d >> 8 == s && side(Tile.of(a.tiles[0][i - a.w])) != 0) more(c.below, q, d & 255);
            }
            for (var e : here.entrySet()) { themes.computeIfAbsent(a.theme, z -> new HashMap<>()).merge(e.getKey(), e.getValue(), Integer::sum); if (!a.skin.back[0].isEmpty() || !a.skin.back[1].isEmpty()) backs.computeIfAbsent(e.getKey(), z -> new HashMap<>()).merge(a.skin.back[0] + ";" + a.skin.back[1], new Object[]{e.getValue(), a.skin}, (o, z) -> new Object[]{(Integer) o[0] + (Integer) z[0], o[1]}); }
        }
        Dress d = new Dress(); int many = 0; for (var e : first.entrySet()) if (e.getValue() > many) { many = e.getValue(); d.common = e.getKey(); }
        for (String t : Area.THEMES) {
            Cut best = null; float most = 0;
            for (String n : plain(t)) { if (best != null) break; for (Cut c : sets.values()) { float whole = whole(c); if (whole > .8f && c.set.toLowerCase().replaceFirst("^pa\\d_", "").matches(n) && c.seen > most) { most = c.seen; best = c; } } }
            if (best == null) for (var e : themes.getOrDefault(t, Map.of()).entrySet()) { Cut c = sets.get(e.getKey()); float whole = whole(c), v = Math.min(4000, e.getValue()) * whole * whole * whole; if (whole > .6f && v > most) { most = v; best = c; } }
            if (best == null) continue; Object[] b = null; for (Object[] q : backs.getOrDefault(best.set, Map.of()).values()) if (b == null || (Integer) q[0] > (Integer) b[0]) b = q; if (b != null) { Area.Skin s = (Area.Skin) b[1]; best.back = s.back.clone(); best.roll = s.roll; } d.cuts.put(t, best);
        }
        if (d.cuts.isEmpty()) { Cut best = null; float most = 0; for (Cut c : sets.values()) if (whole(c) * c.seen > most) { most = whole(c) * c.seen; best = c; } if (best != null) d.cuts.put("meadow", best); }
        // a world nobody has seen there takes what's closest to it
        for (String[] q : new String[][]{{"neon", "night", "castle", "cave"}, {"night", "castle", "cave"}, {"volcano", "castle", "cave"}, {"castle", "cave"}, {"deep", "cave"}, {"cave", "castle"}, {"sky", "meadow"}, {"snow", "meadow"}, {"desert", "meadow"}, {"meadow", "sky", "desert", "cave", "castle"}}) for (int i = 1; i < q.length && !d.cuts.containsKey(q[0]); i++) if (d.cuts.containsKey(q[i])) d.cuts.put(q[0], d.cuts.get(q[i]));
        if (!d.cuts.isEmpty()) for (String t : Area.THEMES) d.cuts.putIfAbsent(t, d.cuts.values().iterator().next());
        return d;
    }
    /** what sets for a place like that are called, the plainest first */
    private static String[] plain(String t) { return (switch (t) { case "meadow" -> "nohara;.*nohara.*;green_grass;.*grass.*"; case "cave" -> "chika;chika.*;.*chika.*"; case "desert" -> "sabaku;sabaku_?\\d?;des+ert.*;(?!.*chika).*sabaku.*"; case "snow" -> "setsugen;(yuki|koori|kori).*;.*snow.*;.*setsugen.*"; case "sky" -> "sora;gake;kumo;.*(cloud|heaven|haven).*;athletic.*;.*gake.*"; case "castle" -> "shiro;toride;toride_shiro;shiro_[^k].*;.*castle.*"; case "night" -> "obake;obake.*;.*ghost.*"; case "deep" -> "suichu;suichu.*;kaigan.*"; case "volcano" -> "yougan;kazan;kazan.*;.*lava.*;.*volcan.*"; case "neon" -> ".*(disco|neon).*;.*(space|starroad).*"; default -> "-"; }).split(";"); }
    /** how much of what a hill of ground needs is known */
    private static float whole(Cut c) { int n = 0; int[] k = {FULL, one(0, 1, 1, 1, 0), one(0, 1, 0, 1, 0), one(0, 1, 1, 0, 0), one(1, 1, 0, 1, 0), one(1, 1, 1, 0, 0), one(1, 0, 1, 1, 0), one(1, 0, 0, 1, 0), one(1, 0, 1, 0, 0), one(1, 1, 1, 1, 1), one(1, 1, 1, 1, 2)}; for (int q : k) if (c.at.containsKey(q)) n++; return n / (float) k.length; }

    // ---------------------------------------------------------------- dressing
    /** Which square stands where: one number for each place in that layer, -1 where there's nothing to dress. */
    public static int[] wear(Cut c, Area a, int l) {
        int[] o = new int[a.w * a.h]; java.util.Arrays.fill(o, -1);
        for (int y = a.h - 1; y >= 0; y--) for (int x = 0; x < a.w; x++) { if (side(Tile.of(a.tiles[l][y * a.w + x])) == 0) continue; int w = x > 0 ? o[y * a.w + x - 1] : -1, u = y < a.h - 1 ? o[(y + 1) * a.w + x] : -1; o[y * a.w + x] = pick(c, key(a, l, x, y), w, u); }
        return o;
    }
    /** the one that's right for that place and goes best with the ones to the left of it and above */
    private static int pick(Cut c, int key, int w, int u) {
        Map<Integer, Integer> m = null; for (int k : keys(key)) if ((m = c.at.get(k)) != null) break; if (m == null) return -1;
        int all = 0; for (int n : m.values()) all += n; int best = -1; double most = -1e9; List<Integer> ks = new ArrayList<>(m.keySet()); Collections.sort(ks);
        for (int q : ks) { double v = Math.log((m.get(q) + .01) / all) + near(c.right, w, q) + near(c.below, u, q); if (v > most) { most = v; best = q; } } return best;
    }
    private static double near(Map<Integer, Map<Integer, Integer>> m, int from, int to) { if (from < 0) return 0; Map<Integer, Integer> q = m.get(from); if (q == null) return -3; int all = 0; for (int n : q.values()) all += n; return 2 * Math.log((q.getOrDefault(to, 0) + .02) / (all + .02)); }
    /** what fills a hill at that place */
    public static int fill(Cut c, int x, int y) { if (c.fill == null) { Area a = new Area(40, 40, 1); java.util.Arrays.fill(a.tiles[0], Tile.GROUND.ordinal()); c.fill = wear(c, a, 0); } return c.fill[(12 + Math.floorMod(y, 16)) * 40 + 12 + Math.floorMod(x, 16)]; }
    /** what lies on top of one */
    public static int top(Cut c) { return pick(c, one(0, 1, 1, 1, 0), -1, -1); }

    // ---------------------------------------------------------------- kept, because learning takes a moment
    private static Object json(Map<Integer, Map<Integer, Integer>> m) { Map<String, Object> o = new LinkedHashMap<>(); m.forEach((k, v) -> { StringBuilder b = new StringBuilder(); v.forEach((q, n) -> b.append(b.isEmpty() ? "" : " ").append(q).append(':').append(n)); o.put(String.valueOf(k), b.toString()); }); return o; }
    private static void from(Object o, Map<Integer, Map<Integer, Integer>> m) { J.map(o).forEach((k, v) -> { Map<Integer, Integer> q = new HashMap<>(); for (String s : J.str(v, "").split(" ")) { String[] e = s.split(":"); if (e.length == 2) q.put(Integer.parseInt(e[0]), Integer.parseInt(e[1])); } m.put(Integer.parseInt(k), q); }); }
    public Map<String, Object> json() { Map<String, Object> o = new LinkedHashMap<>(); cuts.forEach((t, c) -> { Map<String, Object> m = new LinkedHashMap<>(); m.put("set", c.set); m.put("back", String.join(";", c.back)); StringBuilder b = new StringBuilder(); for (float[] r : c.roll) for (float f : r) b.append(b.isEmpty() ? "" : ";").append(f); m.put("roll", b.toString()); m.put("at", json(c.at)); m.put("right", json(c.right)); m.put("below", json(c.below)); o.put(t, m); }); o.put("common", common); return o; }
    public static Dress from(Object o) { Dress d = new Dress(); d.common = J.str(J.map(o).get("common"), d.common); J.map(o).forEach((t, v) -> { if (t.equals("common")) return; Map<String, Object> m = J.map(v); Cut c = new Cut(); c.set = J.str(m.get("set"), ""); String[] q = J.str(m.get("back"), "").split(";", -1); for (int i = 0; i < 2 && i < q.length; i++) c.back[i] = q[i]; q = J.str(m.get("roll"), "").split(";"); for (int i = 0; i < 10 && i < q.length; i++) c.roll[i / 5][i % 5] = (float) J.num(q[i], c.roll[i / 5][i % 5]); from(m.get("at"), c.at); from(m.get("right"), c.right); from(m.get("below"), c.below); d.cuts.put(t, c); }); return d; }
}
