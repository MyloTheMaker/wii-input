package dev.padventure.game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** An overworld map: a little landscape with places on it and paths between them. */
public final class World {
    /** level: a level. fort: a castle. boss: a fight, after the castle. hut: a prize hut. badge: a short trial that wins something. rush: a coin rush. shop: spend medals. pipe: leads to another world. start and dot: just places. */
    public static final String[] KINDS = {"level", "fort", "boss", "hut", "badge", "rush", "shop", "pipe", "dot"};
    public static final String LAND = "~.,^#o*";
    public static final class Node { public String id, kind = "level", level = "", to = "", before = "", after = "", name = "", prize = "", /** which way starts to the left, right, up and down, when the map says so: their ids with commas between */ exits = ""; public boolean plays() { return kind.equals("level") || kind.equals("fort") || kind.equals("boss") || kind.equals("badge") || kind.equals("rush"); } public int x, y, medals; }
    /** by: what opens it, "normal", "secret" or "free" */
    public static final class Path { public String a, b, by = "normal", id = ""; /** dots a moment, and how you go */ public float speed; public int how; public List<int[]> way = new ArrayList<>(); }
    public String name = "World", theme = "meadow";
    /** a map with pictures of its own, and its music. Places are measured in dots there */
    public String art = "", song = "";
    public int w = 28, h = 18;
    /** what each square is (a letter of LAND: sea, grass, sand, hill, rock, forest, snow) */
    public char[] land;
    public List<Node> nodes = new ArrayList<>();
    public List<Path> paths = new ArrayList<>();

    public World(int w, int h) { this.w = w; this.h = h; land = new char[w * h]; java.util.Arrays.fill(land, '.'); }
    public char at(int x, int y) { return x < 0 || y < 0 || x >= w || y >= h ? '~' : land[y * w + x]; }
    public static float high(char c) { return switch (c) { case '~' -> -.35f; case '^' -> .9f; case '#' -> 1.7f; default -> 0; }; }
    public Node node(String id) { for (Node n : nodes) if (n.id.equals(id)) return n; return null; }
    public String free() { for (int i = 1; ; i++) if (node("n" + i) == null) return "n" + i; }
    /** The corners of a path: from one place to the other, first sideways. */
    public List<int[]> points(Path p) {
        List<int[]> l = new ArrayList<>(); Node a = node(p.a), b = node(p.b);
        if (a == null || b == null) return l;
        l.add(new int[]{a.x, a.y}); l.addAll(p.way);
        int[] q = l.get(l.size() - 1);
        if (q[0] != b.x && q[1] != b.y) l.add(new int[]{b.x, q[1]});
        l.add(new int[]{b.x, b.y});
        return l;
    }
    /** to the left, right, up, down, and between those for places with more than four ways */
    public static final int[][] SIDES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
    /** where a way starts from a place, and where it ends up */
    private float[] heads(Node n, Path p) {
        List<int[]> q = new ArrayList<>(points(p)); if (q.isEmpty()) return null; if (!p.a.equals(n.id)) java.util.Collections.reverse(q);
        float[] r = new float[4]; int[] a = q.get(0), z = q.get(q.size() - 1); for (int[] b : q) { float x = b[0] - a[0], y = b[1] - a[1], l = (float) Math.hypot(x, y); if (l > 0) { r[0] = x / l; r[1] = y / l; break; } }
        float x = z[0] - a[0], y = z[1] - a[1], l = (float) Math.hypot(x, y); if (l > 0) { r[2] = x / l; r[3] = y / l; } return r;
    }
    /** Which side each of these ways is taken with. Every way gets a side of its own, even when two of them start out the same way. */
    public Path[] sides(Node n, List<Path> open) {
        Path[] out = new Path[SIDES.length]; List<Path> rest = new ArrayList<>(open); String[] told = n.exits.split(",", -1);
        for (int i = 0; i < 4 && i < told.length; i++) if (!told[i].isEmpty()) for (Path p : open) if (p.id.equals(told[i]) && rest.remove(p)) out[i] = p;
        rest.removeIf(p -> heads(n, p) == null); while (rest.size() > SIDES.length - (open.size() - rest.size())) rest.remove(rest.size() - 1);
        if (rest.isEmpty()) return out;
        int most = open.size() > 4 ? SIDES.length : 4; float[][] at = new float[rest.size()][most];
        for (int i = 0; i < at.length; i++) { float[] h = heads(n, rest.get(i)); for (int k = 0; k < most; k++) { float l = k < 4 ? 1 : 1.4142f; at[i][k] = (SIDES[k][0] * (h[0] + h[2] * .4f) + SIDES[k][1] * (h[1] + h[3] * .4f)) / l - (k < 4 ? 0 : .5f); } }
        int[] pick = new int[at.length], best = new int[at.length]; float[] top = {-1e9f}; deal(at, 0, 0, out, new boolean[most], pick, best, top);
        if (top[0] > -1e8f) for (int i = 0; i < best.length; i++) out[best[i]] = rest.get(i);
        return out;
    }
    private static void deal(float[][] at, int i, float sum, Path[] gone, boolean[] used, int[] pick, int[] best, float[] top) {
        if (i == at.length) { if (sum > top[0]) { top[0] = sum; System.arraycopy(pick, 0, best, 0, pick.length); } return; }
        for (int k = 0; k < used.length; k++) if (!used[k] && gone[k] == null) { used[k] = true; pick[i] = k; deal(at, i + 1, sum + at[i][k], gone, used, pick, best, top); used[k] = false; }
    }
    /** The way to take from there when somebody presses that direction, or null. */
    public Path towards(Node n, List<Path> open, int dx, int dy) {
        Path[] s = sides(n, open); for (int k = 0; k < s.length; k++) if (s[k] != null && SIDES[k][0] == dx && SIDES[k][1] == dy) return s[k];
        // nothing lies exactly there: whatever starts out closest to it
        Path best = null; float most = .4f; double l = Math.hypot(dx, dy);
        for (int k = 0; k < s.length; k++) { float v = s[k] == null ? 0 : (float) ((SIDES[k][0] * dx + SIDES[k][1] * dy) / l / Math.hypot(SIDES[k][0], SIDES[k][1])); if (v > most) { most = v; best = s[k]; } }
        if (best == null) for (Path p : open) { float[] h = heads(n, p); float v = h == null ? 0 : (float) ((h[0] * dx + h[1] * dy) / l); if (v > most) { most = v; best = p; } }
        return best;
    }
    Map<String, Object> json() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name); m.put("theme", theme); if (!art.isEmpty()) m.put("art", art); if (!song.isEmpty()) m.put("song", song);
        List<Object> rows = new ArrayList<>(); for (int y = 0; y < h; y++) rows.add(new String(land, y * w, w)); m.put("land", rows);
        List<Object> n = new ArrayList<>();
        for (Node q : nodes) { Map<String, Object> o = new LinkedHashMap<>(); o.put("id", q.id); o.put("kind", q.kind); o.put("x", q.x); o.put("y", q.y); for (String[] e : new String[][]{{"level", q.level}, {"to", q.to}, {"before", q.before}, {"after", q.after}, {"name", q.name}, {"prize", q.prize}, {"exits", q.exits}}) if (!e[1].isEmpty()) o.put(e[0], e[1]); if (q.medals > 0) o.put("medals", q.medals); n.add(o); }
        m.put("places", n);
        List<Object> ps = new ArrayList<>();
        for (Path q : paths) { Map<String, Object> o = new LinkedHashMap<>(); o.put("a", q.a); o.put("b", q.b); o.put("by", q.by); if (!q.id.isEmpty()) o.put("id", q.id); if (q.speed > 0) o.put("speed", q.speed); if (q.how > 0) o.put("how", q.how); if (!q.way.isEmpty()) { StringBuilder b = new StringBuilder(); for (int[] c : q.way) b.append(b.isEmpty() ? "" : ";").append(c[0]).append(',').append(c[1]); o.put("way", b.toString()); } ps.add(o); }
        m.put("paths", ps);
        return m;
    }
    static World from(Object o) {
        Map<String, Object> m = J.map(o); List<Object> rows = J.list(m.get("land"));
        World w = new World(rows.isEmpty() ? 28 : Math.max(8, Math.min(80, J.str(rows.get(0), "").length())), Math.max(8, Math.min(60, rows.size())));
        w.name = J.str(m.get("name"), "World"); w.theme = J.str(m.get("theme"), "meadow"); w.art = J.str(m.get("art"), ""); w.song = J.str(m.get("song"), "");
        for (int y = 0; y < rows.size() && y < w.h; y++) { String r = J.str(rows.get(y), ""); for (int x = 0; x < r.length() && x < w.w; x++) w.land[y * w.w + x] = LAND.indexOf(r.charAt(x)) < 0 ? '.' : r.charAt(x); }
        for (Object q : J.list(m.get("places"))) { Map<String, Object> n = J.map(q); Node k = new Node(); k.id = J.str(n.get("id"), w.free()); k.kind = J.str(n.get("kind"), "level"); k.x = J.whole(n.get("x"), 0); k.y = J.whole(n.get("y"), 0); k.level = J.str(n.get("level"), ""); k.to = J.str(n.get("to"), ""); k.before = J.str(n.get("before"), ""); k.after = J.str(n.get("after"), ""); k.name = J.str(n.get("name"), ""); k.prize = J.str(n.get("prize"), ""); k.exits = J.str(n.get("exits"), ""); k.medals = J.whole(n.get("medals"), 0); w.nodes.add(k); }
        for (Object q : J.list(m.get("paths"))) { Map<String, Object> n = J.map(q); Path p = new Path(); p.a = J.str(n.get("a"), ""); p.b = J.str(n.get("b"), ""); p.by = J.str(n.get("by"), "normal"); p.id = J.str(n.get("id"), ""); p.speed = (float) J.num(n.get("speed"), 0); p.how = J.whole(n.get("how"), 0); for (String c : J.str(n.get("way"), "").split(";")) { String[] e = c.split(","); if (e.length == 2) p.way.add(new int[]{(int) J.num(e[0], 0), (int) J.num(e[1], 0)}); } if (w.node(p.a) != null && w.node(p.b) != null) w.paths.add(p); }
        return w;
    }
}
