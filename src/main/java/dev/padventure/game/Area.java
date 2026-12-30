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
    public String name = "Main", theme = "meadow", music = "", weather = "";
    /** how many blocks of it show from top to bottom, 0 for as usual; rooms with the same group share their switches */
    public float high; public int group; public long signals; public boolean dark;
    /** the pictures it came with, when it was brought in from somewhere else */
    public Skin skin;
    /** pic: which square of which set shows where, in front, in the middle and behind; slot * 256 + square, 0 for nothing */
    public static final class Skin implements Serializable { public String[] sets = {"", "", "", ""}, back = {"", ""}; public int[][] pic; public float[][] roll = {{.25f, .25f, 0, 0, 1}, {.125f, .125f, 0, 0, 1}}; public String song = ""; public Skin(int n) { pic = new int[3][n]; } }
    public int w, h, layers;
    /** in place of a mod's picture: a block of ours */
    public static final int OURS = 0xFFFF;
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
        if (skin != null && l == 0) skin.pic[1][y * w + x] = t == 0 ? 0 : OURS;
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
        if (skin != null) { Skin k = new Skin(nw * nh); k.sets = skin.sets; k.back = skin.back; k.roll = skin.roll; k.song = skin.song; for (int l = 0; l < 3; l++) for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (o.in(0, x + dx, y + dy)) k.pic[l][(y + dy) * nw + x + dx] = skin.pic[l][y * w + x]; skin = k; }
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
        m.put("layers", all); if (high > 0) m.put("high", high); if (group > 0) m.put("group", group); if (signals != 0) m.put("signals", Long.toHexString(signals)); if (dark) m.put("dark", 1); if (!weather.isEmpty()) m.put("weather", weather);
        if (skin != null) {
            Map<String, Object> k = new LinkedHashMap<>(); k.put("sets", String.join(";", skin.sets)); k.put("back", String.join(";", skin.back)); k.put("song", skin.song); StringBuilder q = new StringBuilder(); for (float[] r : skin.roll) for (float f : r) q.append(q.isEmpty() ? "" : ";").append(f); k.put("roll", q.toString()); List<Object> ps = new ArrayList<>();
            for (int[] p : skin.pic) { StringBuilder b = new StringBuilder(); for (int i = 0; i < p.length; ) { int n = 1, step = i + 1 < p.length && p[i] > 0 && p[i + 1] == p[i] + 1 ? 1 : 0; while (i + n < p.length && p[i + n] == p[i] + n * step) n++; b.append(b.isEmpty() ? "" : " ").append(Integer.toHexString(p[i])); if (n > 1) b.append(step == 1 ? '+' : '*').append(n); i += n; } ps.add(b.toString()); }
            k.put("pic", ps); m.put("skin", k);
        }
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
        a.high = (float) J.num(m.get("high"), 0); a.group = J.whole(m.get("group"), 0); a.dark = J.whole(m.get("dark"), 0) != 0; a.weather = J.str(m.get("weather"), ""); try { a.signals = Long.parseUnsignedLong(J.str(m.get("signals"), "0"), 16); } catch (NumberFormatException e) { /* nothing's on */ }
        if (m.containsKey("skin")) {
            Map<String, Object> k = J.map(m.get("skin")); Skin s = a.skin = new Skin(a.w * a.h); String[] q = J.str(k.get("sets"), "").split(";", -1); for (int i = 0; i < 4 && i < q.length; i++) s.sets[i] = q[i]; q = J.str(k.get("back"), "").split(";", -1); for (int i = 0; i < 2 && i < q.length; i++) s.back[i] = q[i]; s.song = J.str(k.get("song"), ""); q = J.str(k.get("roll"), "").split(";"); for (int i = 0; i < 10 && i < q.length; i++) s.roll[i / 5][i % 5] = (float) J.num(q[i], 0);
            List<Object> ps = J.list(k.get("pic")); for (int l = 0; l < 3 && l < ps.size(); l++) { int i = 0; for (String c : J.str(ps.get(l), "").split(" ")) { if (c.isEmpty()) continue; int up = c.indexOf('+'), x = Math.max(up, c.indexOf('*')); try { int t = Integer.parseInt(x < 0 ? c : c.substring(0, x), 16), n = x < 0 ? 1 : Integer.parseInt(c.substring(x + 1)); for (int z = 0; z < n && i < a.w * a.h; z++) s.pic[l][i++] = up > 0 ? t + z : t; } catch (NumberFormatException e) { break; } } }
        }
        List<Object> ws = J.list(m.get("wet"));
        for (int l = 0; l < a.layers && l < ws.size(); l++) for (String q : J.str(ws.get(l), "").split(" ")) { String[] c = q.split("\\+"); if (c.length == 2) { int i = (int) J.num(c[0], -1), n = (int) J.num(c[1], 0); for (int k = 0; k < n && i >= 0 && i + k < a.w * a.h; k++) a.wet[l][i + k] = true; } }
        for (Object e : J.list(m.get("inside"))) { List<Object> q = J.list(e); if (q.size() == 4) { int l = J.whole(q.get(0), 0), x = J.whole(q.get(1), 0), y = J.whole(q.get(2), 0); if (a.in(l, x, y)) a.inside.get(l).put(y * a.w + x, J.str(q.get(3), "coin")); } }
        for (Object e : J.list(m.get("things"))) { Spawn s = Spawn.from(e); if (Thing.of(s.type) != null && s.layer < a.layers) a.things.add(s); }
        return a;
    }
}
