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
    public static final class Node { public String id, kind = "level", level = "", to = "", before = "", after = "", name = "", prize = ""; public boolean plays() { return kind.equals("level") || kind.equals("fort") || kind.equals("boss") || kind.equals("badge") || kind.equals("rush"); } public int x, y, medals; }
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
    Map<String, Object> json() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name); m.put("theme", theme); if (!art.isEmpty()) m.put("art", art); if (!song.isEmpty()) m.put("song", song);
        List<Object> rows = new ArrayList<>(); for (int y = 0; y < h; y++) rows.add(new String(land, y * w, w)); m.put("land", rows);
        List<Object> n = new ArrayList<>();
        for (Node q : nodes) { Map<String, Object> o = new LinkedHashMap<>(); o.put("id", q.id); o.put("kind", q.kind); o.put("x", q.x); o.put("y", q.y); for (String[] e : new String[][]{{"level", q.level}, {"to", q.to}, {"before", q.before}, {"after", q.after}, {"name", q.name}, {"prize", q.prize}}) if (!e[1].isEmpty()) o.put(e[0], e[1]); if (q.medals > 0) o.put("medals", q.medals); n.add(o); }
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
        for (Object q : J.list(m.get("places"))) { Map<String, Object> n = J.map(q); Node k = new Node(); k.id = J.str(n.get("id"), w.free()); k.kind = J.str(n.get("kind"), "level"); k.x = J.whole(n.get("x"), 0); k.y = J.whole(n.get("y"), 0); k.level = J.str(n.get("level"), ""); k.to = J.str(n.get("to"), ""); k.before = J.str(n.get("before"), ""); k.after = J.str(n.get("after"), ""); k.name = J.str(n.get("name"), ""); k.prize = J.str(n.get("prize"), ""); k.medals = J.whole(n.get("medals"), 0); w.nodes.add(k); }
        for (Object q : J.list(m.get("paths"))) { Map<String, Object> n = J.map(q); Path p = new Path(); p.a = J.str(n.get("a"), ""); p.b = J.str(n.get("b"), ""); p.by = J.str(n.get("by"), "normal"); p.id = J.str(n.get("id"), ""); p.speed = (float) J.num(n.get("speed"), 0); p.how = J.whole(n.get("how"), 0); for (String c : J.str(n.get("way"), "").split(";")) { String[] e = c.split(","); if (e.length == 2) p.way.add(new int[]{(int) J.num(e[0], 0), (int) J.num(e[1], 0)}); } if (w.node(p.a) != null && w.node(p.b) != null) w.paths.add(p); }
        return w;
    }
}
