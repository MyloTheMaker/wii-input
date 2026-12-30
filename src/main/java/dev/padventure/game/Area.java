package dev.padventure.game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** One place inside a level: up to four layers of tiles, one behind the other, all of them playable. Row 0 is at the bottom, layer 0 is the front one. */
public final class Area implements Serializable {
    public static final String[] THEMES = {"meadow", "cave", "desert", "snow", "sky", "castle", "night", "deep", "volcano", "neon"};
    public static final int LAYERS = 4, WIDEST = 600, TALLEST = 100;
    public String name = "Main", theme = "meadow", music = "";
    public int w, h, layers;
    public int[][] tiles;
    /** squares with water around whatever is in them */
    public boolean[][] wet;
    public List<TreeMap<Integer, String>> inside = new ArrayList<>();
    public List<Spawn> things = new ArrayList<>();

    public Area(int w, int h, int layers) { this.w = w; this.h = h; this.layers = layers; tiles = new int[layers][w * h]; wet = new boolean[layers][w * h]; for (int i = 0; i < layers; i++) inside.add(new TreeMap<>()); }
    public boolean in(int l, int x, int y) { return l >= 0 && l < layers && x >= 0 && y >= 0 && x < w && y < h; }
    public int get(int l, int x, int y) { return in(l, x, y) ? tiles[l][y * w + x] : 0; }
    public void set(int l, int x, int y, int t) { if (in(l, x, y)) { tiles[l][y * w + x] = t; if (t != Tile.PRIZE.ordinal() && t != Tile.HIDDEN.ordinal() && t != Tile.BRICK.ordinal()) inside.get(l).remove(y * w + x); } }
    /** is there water in it, alone or around something? */
    public boolean wet(int l, int x, int y) { return in(l, x, y) && (wet[l][y * w + x] || tiles[l][y * w + x] == Tile.WATER.ordinal()); }
    /** Builds something there and leaves the water alone. Taking it away again leaves just the water; taking that away leaves nothing. */
    public void put(int l, int x, int y, int t) {
        if (!in(l, x, y)) return;
        int i = y * w + x, was = tiles[l][i], water = Tile.WATER.ordinal(); boolean in = wet(l, x, y); Tile k = Tile.of(was), n = Tile.of(t);
        if (t == water) { if (was == 0 || was == water || k.solid || k == Tile.LAVA || k == Tile.SAND) { set(l, x, y, water); wet[l][i] = false; } else wet[l][i] = true; return; }
        if (t == 0) { set(l, x, y, was != water && in ? water : 0); wet[l][i] = false; return; }
        set(l, x, y, t); wet[l][i] = in && n != Tile.LAVA && n != Tile.SAND;
    }
    public void set(int l, int x, int y, Tile t) { set(l, x, y, t.ordinal()); }
    /** Changes the size. dx and dy move what's there. */
    public void size(int nw, int nh, int nl, int dx, int dy) {
        nw = Math.max(16, Math.min(WIDEST, nw)); nh = Math.max(10, Math.min(TALLEST, nh)); nl = Math.max(1, Math.min(LAYERS, nl));
        Area o = new Area(nw, nh, nl);
        for (int l = 0; l < Math.min(nl, layers); l++) for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { o.set(l, x + dx, y + dy, tiles[l][y * w + x]); if (wet[l][y * w + x] && o.in(l, x + dx, y + dy)) o.wet[l][(y + dy) * nw + x + dx] = true; String s = inside.get(l).get(y * w + x); if (s != null && o.in(l, x + dx, y + dy)) o.inside.get(l).put((y + dy) * nw + x + dx, s); }
        w = nw; h = nh; layers = nl; tiles = o.tiles; wet = o.wet; inside = o.inside;
        for (Spawn s : things) { s.x += dx; s.y += dy; }
        int most = nl;
        things.removeIf(s -> s.layer >= most);
    }
    public Area copy() { return from(json(List.of()), new ArrayList<>()); }

    /** Each layer as rows from top to bottom, "3x12 0x5 ...": which tile, how often. */
    Map<String, Object> json(List<String> blocks) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name); m.put("theme", theme); if (!music.isEmpty()) m.put("music", music); m.put("w", w); m.put("h", h);
        List<Object> all = new ArrayList<>();
        for (int l = 0; l < layers; l++) {
            List<Object> rows = new ArrayList<>();
            for (int y = h - 1; y >= 0; y--) {
                StringBuilder b = new StringBuilder();
                for (int x = 0; x < w; ) { int t = tiles[l][y * w + x], n = 1; while (x + n < w && tiles[l][y * w + x + n] == t) n++; if (!b.isEmpty()) b.append(' '); b.append(t >= Tile.BLOCKS ? "#" + (t - Tile.BLOCKS) : Tile.of(t).id()); if (n > 1) b.append('*').append(n); x += n; }
                rows.add(b.toString());
            }
            all.add(rows);
        }
        m.put("layers", all);
        List<Object> ws = new ArrayList<>(); boolean any = false;
        for (int l = 0; l < layers; l++) { StringBuilder b = new StringBuilder(); for (int i = 0; i < w * h; ) { if (!wet[l][i]) { i++; continue; } int n = 1; while (i + n < w * h && wet[l][i + n]) n++; b.append(b.isEmpty() ? "" : " ").append(i).append('+').append(n); i += n; any = true; } ws.add(b.toString()); }
        if (any) m.put("wet", ws);
        List<Object> in = new ArrayList<>();
        for (int l = 0; l < layers; l++) for (var e : inside.get(l).entrySet()) in.add(List.of(l, e.getKey() % w, e.getKey() / w, e.getValue()));
        m.put("inside", in);
        List<Object> t = new ArrayList<>();
        for (Spawn s : things) t.add(s.json());
        m.put("things", t);
        return m;
    }
    static Area from(Object o, List<String> blocks) {
        Map<String, Object> m = J.map(o);
        List<Object> ls = J.list(m.get("layers"));
        Area a = new Area(Math.max(16, Math.min(WIDEST, J.whole(m.get("w"), 60))), Math.max(10, Math.min(TALLEST, J.whole(m.get("h"), 20))), Math.max(1, Math.min(LAYERS, ls.size())));
        a.name = J.str(m.get("name"), "Main"); a.theme = J.str(m.get("theme"), "meadow"); a.music = J.str(m.get("music"), "");
        for (int l = 0; l < a.layers && l < ls.size(); l++) {
            List<Object> rows = J.list(ls.get(l));
            for (int r = 0; r < rows.size() && r < a.h; r++) {
                int x = 0;
                for (String q : J.str(rows.get(r), "").split(" ")) {
                    String[] c = q.split("\\*");
                    int n = c.length > 1 ? (int) J.num(c[1], 1) : 1, t = 0;
                    if (c[0].startsWith("#")) t = Tile.BLOCKS + (int) J.num(c[0].substring(1), 0); else { Tile k = Tile.named(c[0]); if (k != null) t = k.ordinal(); }
                    for (int i = 0; i < n && x < a.w; i++) a.tiles[l][(a.h - 1 - r) * a.w + x++] = t;
                }
            }
        }
        List<Object> ws = J.list(m.get("wet"));
        for (int l = 0; l < a.layers && l < ws.size(); l++) for (String q : J.str(ws.get(l), "").split(" ")) { String[] c = q.split("\\+"); if (c.length == 2) { int i = (int) J.num(c[0], -1), n = (int) J.num(c[1], 0); for (int k = 0; k < n && i >= 0 && i + k < a.w * a.h; k++) a.wet[l][i + k] = true; } }
        for (Object e : J.list(m.get("inside"))) { List<Object> q = J.list(e); if (q.size() == 4) { int l = J.whole(q.get(0), 0), x = J.whole(q.get(1), 0), y = J.whole(q.get(2), 0); if (a.in(l, x, y)) a.inside.get(l).put(y * a.w + x, J.str(q.get(3), "coin")); } }
        for (Object e : J.list(m.get("things"))) { Spawn s = Spawn.from(e); if (Thing.of(s.type) != null && s.layer < a.layers) a.things.add(s); }
        return a;
    }
}
