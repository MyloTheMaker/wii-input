package dev.padventure.view;

import dev.padventure.game.Area;
import dev.padventure.game.Level;
import dev.padventure.wii.Brres;
import dev.padventure.wii.Brstm;
import dev.padventure.wii.Cast;
import dev.padventure.wii.Find;
import dev.padventure.wii.Maps;
import dev.padventure.wii.Pack;
import dev.padventure.wii.Pic;
import dev.padventure.wii.Tiles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The pictures and models of an adventure that was brought in, out of the pack next to it. Read when they're needed, in the background. */
public final class Art {
    /** the one that belongs to what's being played, or null */
    public static Art now;
    /** every picture that has a number: 4 is the first, the ones before that are the game's own */
    public static final List<Pic> PICS = new java.util.concurrent.CopyOnWriteArrayList<>(); public static volatile int round;
    public static int id(Pic p) { if (p.from == round) return p.id; synchronized (PICS) { if (p.from != round) { p.id = PICS.size() + 4; PICS.add(p); p.from = round; } return p.id; } }

    public final Pack pack; public boolean wait; private volatile boolean shut;
    private final Map<String, Object> have = new ConcurrentHashMap<>(); private static final Object NONE = new Object(), COMING = new Object();
    private final java.util.concurrent.LinkedBlockingQueue<Runnable> todo = new java.util.concurrent.LinkedBlockingQueue<>();
    private final Map<Integer, List<Object[]>> moving = new HashMap<>();
    public Art(Pack p) {
        pack = p; Thread t = new Thread(() -> { while (!shut) try { todo.take().run(); } catch (InterruptedException e) { return; } catch (Throwable e) { /* that one stays missing */ } }, "Padventure pictures"); t.setDaemon(true); t.start();
        byte[] b = p.get(Find.Kind.DATA, "AnimTiles.bin"); if (b != null) try { anims(b); } catch (RuntimeException e) { moving.clear(); }
    }
    /** Changes over to the pack of that adventure, or to none. */
    public static void use(Path f) { if (now != null && f != null && now.pack.at.equals(f)) return; if (now != null) { now.shut = true; now.todo.add(() -> { }); now.pack.close(); synchronized (PICS) { PICS.clear(); round++; } now = null; } if (f != null && Files.exists(f)) try { now = new Art(new Pack(f)); } catch (java.io.IOException e) { now = null; } }
    @SuppressWarnings("unchecked") private <T> T get(String key, java.util.function.Supplier<T> make) {
        Object o = have.get(key); if (o == NONE || o == COMING) return null; if (o != null) return (T) o; Runnable r = () -> { T t = null; try { t = make.get(); } catch (RuntimeException e) { /* damaged */ } have.put(key, t == null ? NONE : t); };
        if (wait) { r.run(); o = have.get(key); return o == NONE ? null : (T) o; } have.put(key, COMING); todo.add(r); return null;
    }
    /** gets everything ready that a level is going to need */
    public void ready(Level l) { for (Area a : l.areas) { if (a.skin == null) continue; for (String s : a.skin.sets) if (!s.isEmpty()) tiles(s); for (int i = 0; i < 2; i++) back(a.skin.back[i]); for (dev.padventure.game.Spawn s : a.things) { Cast.Look q = look(s.whole("wii"), s.type); if (q != null) model(q); } } }
    public boolean busy() { return !todo.isEmpty(); }

    // ---------------------------------------------------------------- squares
    public Tiles tiles(String set) { return set.isEmpty() ? null : get("t:" + set, () -> { try { Tiles t = new Tiles(pack.arc(Find.Kind.TILES, set)); return t.pic == null ? null : t; } catch (java.io.IOException e) { return null; } }); }
    /** a mod's own list of squares that move: set, square, pictures, how long each shows */
    private void anims(byte[] b) { int n = dev.padventure.wii.Arc.u32(b, 4); for (int i = 0; i < n && i < 2000; i++) { int e = 8 + i * 8; int no = dev.padventure.wii.Arc.u16(b, e), d = dev.padventure.wii.Arc.u16(b, e + 2); StringBuilder s = new StringBuilder(); for (int k = no; k < b.length && b[k] != 0; k++) s.append((char) b[k]); List<Integer> t = new ArrayList<>(); for (int k = d; k < b.length && b[k] != 0; k++) t.add(b[k] & 255); moving.computeIfAbsent(dev.padventure.wii.Arc.u8(b, e + 6) << 8 | dev.padventure.wii.Arc.u16(b, e + 4) & 255, k -> new ArrayList<>()).add(new Object[]{s.toString(), t, dev.padventure.wii.Arc.u8(b, e + 7) != 0}); } }
    private float[] uv; private int tex;
    /** Finds the picture for a square: what texture it's on (0 when there's none yet), and uv() says where. */
    int square(Area.Skin s, int t, float time) {
        Tiles q = tiles(s.sets[t >> 8 & 3]); if (q == null) return 0; int slot = t >> 8 & 3, i = t & 255; Pic m = null; int f = 0;
        if (slot == 0) { if (i == 0x30) { m = q.moving.get("block_anime.bin"); f = (int) (time / 6); if (f % 24 < 20) f = 0; } else if (i == 0x31) { m = q.moving.get("hatena_anime.bin"); f = (int) (time / 4); } else if (i == 0x1E || i == 0x1F || i == 0x2E) { m = i == 0x1E ? q.moving.get("tuka_coin_anime.bin") : null; f = (int) (time / 6); } }
        if (m == null) { List<Object[]> l = moving.get(slot << 8 | i); if (l != null) for (Object[] o : l) { m = q.moving.get((String) o[0]); if (m == null) continue; @SuppressWarnings("unchecked") List<Integer> d = (List<Integer>) o[1]; int all = 0; for (int k : d) all += Math.max(1, k); if (all == 0) { m = null; continue; } int at = (int) time % ((Boolean) o[2] ? all * 2 : all); if (at >= all) at = all * 2 - 1 - at; f = 0; while (f < d.size() - 1 && at >= Math.max(1, d.get(f))) at -= Math.max(1, d.get(f++)); break; } }
        if (m != null && m.h >= 32) { uv = Tiles.frame(m, f); return id(m); } uv = Tiles.at(i); return id(q.pic);
    }
    float[] uv() { return uv; }

    // ---------------------------------------------------------------- what's far away
    public static final class Back { public Gfx.Still still; public float wide, low, high; }
    public Back back(String n) { return n.isEmpty() ? null : get("b:" + n, () -> {
        Brres b = bundle(pack.arc(Find.Kind.OBJECT, n), null); if (b == null) return null; Back o = new Back(); Mesh m = new Mesh(); o.wide = 720; boolean any = false; float lo = 1e9f, hi = -1e9f; List<Brres.Model> l = new ArrayList<>(); for (String k : b.models()) { Brres.Model q = b.model(k); if (q != null) l.add(q); }
        for (Brres.Model q : l) { float[][] v = q.pose(null, 0); int st = 0; for (int i = 0; i < v.length; i++) { Brres.Part p = q.parts.get(i); m.tex(p.pic == null ? 0 : id(p.pic)); if (p.pic == null) { float[] w = Sheet.at("white"); for (int k = 0; k < p.uv.length; k += 2) { p.uv[k] = w[0]; p.uv[k + 1] = w[1]; } } m.stage(p.mode > 0 ? ++st : 0); for (int k = 0; k + 2 < p.n; k += 3) m.tri(v[i], k * 3, p.uv, k * 2, new int[]{p.col[k], p.col[k + 1], p.col[k + 2]}, p.mode); any = true; } lo = Math.min(lo, q.low[1]); hi = Math.max(hi, q.high[1]); }
        if (!any) return null; o.low = lo; o.high = hi; o.still = new Gfx.Still(m); return o; }); }

    /** it isn't in the pack at all */
    boolean missing(String n) { return !pack.has(Find.Kind.OBJECT, n); }

    // ---------------------------------------------------------------- models
    private static Brres bundle(Map<String, byte[]> arc, String model) { Brres first = null; List<Brres> all = new ArrayList<>(); for (var e : arc.entrySet()) if (e.getKey().endsWith(".brres")) try { Brres b = new Brres(dev.padventure.wii.Arc.unpack(e.getValue())); all.add(b); if (first == null && (model == null || b.models().contains(model))) first = b; } catch (java.io.IOException | RuntimeException x) { /* the next one, then */ } if (first == null) return null; for (Brres b : all) if (b != first) first.more.add(b); return first; }
    /** only the one with that number, where a mod put several looks into one file */
    private static Map<String, byte[]> numbered(Map<String, byte[]> arc, int n) { Map<String, byte[]> m = new java.util.HashMap<>(); for (var e : arc.entrySet()) if (e.getKey().endsWith(String.format("t%02d.brres", n))) m.put(e.getKey(), e.getValue()); return m; }
    public record Got(Brres.Model model, Brres.Move move, Brres from) {}
    Cast.Look look(int sprite, String type) { return Cast.of(sprite, type, f -> pack.has(Find.Kind.OBJECT, f)); }
    public Got model(Cast.Look l) { return get("m:" + l.file() + "/" + l.model() + "/" + l.move() + "/" + l.which(), () -> {
        Map<String, byte[]> arc = pack.arc(Find.Kind.OBJECT, l.file()); Brres b = l.which() < 0 ? null : bundle(numbered(arc, l.which()), l.model()); if (b == null) b = bundle(arc, l.model()); String n = l.model(); boolean person = l.file().matches("Mario|Luigi|Kinopio");
        if (b == null && !person) { b = bundle(arc, null); if (b != null) n = like(b, l); } if (b == null || n == null) return null;
        Brres.Model m = b.model(n); if (m == null && !b.more.isEmpty()) for (Brres q : b.more) if (m == null) m = q.model(n); if (m == null || m.parts.isEmpty()) return null; Brres.Move a = l.move().isEmpty() ? null : b.move(l.move()); if (a == null && !l.move().isEmpty()) a = b.move(moving(b, l.move()));
        return new Got(m, a, b); }); }
    /** its name isn't the one that was expected: the one that's most like it, or else the biggest */
    private static String like(Brres b, Cast.Look l) {
        String best = null; float most = -1e9f; List<Brres> all = new ArrayList<>(b.more); all.add(0, b); java.util.Set<String> want = new java.util.HashSet<>(List.of((l.model() + "_" + l.file()).toLowerCase().split("_")));
        for (Brres q : all) for (String s : q.models()) { Brres.Model m = q.model(s); if (m == null || m.parts.isEmpty()) continue; float v = 0; for (String t : s.toLowerCase().split("_")) v += want.contains(t) ? 10 : -3; if (s.toLowerCase().matches(".*(shadow|kage|effect|light|kira|aura|hit).*")) v -= 40; int n = 0; for (Brres.Part p : m.parts) n += p.n; v += Math.min(8, n / 300f); if (v > most) { most = v; best = s; } }
        return best;
    }
    private static String moving(Brres b, String want) { List<String> l = new ArrayList<>(b.moves()); for (Brres q : b.more) l.addAll(q.moves()); String w = want.replaceAll("[_\\d].*", ""); for (String s : l) if (s.toLowerCase().startsWith(w)) return s; for (String s : l) if (s.toLowerCase().contains(w)) return s; for (String s : l) if (s.toLowerCase().matches(".*(wait|walk|idle|swim|move|run|fly).*")) return s; for (String s : l) if (!s.toLowerCase().matches(".*(die|dead|damage|down|press|hit|end).*")) return s; return ""; }
    /** a movement by itself, out of a file that has nothing else */
    public Brres.Move move(String file, String name) { Brres b = get("a:" + file, () -> { Map<String, byte[]> m = pack.arc(Find.Kind.OBJECT, file); for (var e : m.entrySet()) if (e.getKey().endsWith(".brres")) return new Brres(e.getValue()); return null; }); return b == null ? null : b.move(name); }
    public boolean has(Cast.Look l) { return l != null && pack.has(Find.Kind.OBJECT, l.file()); }
    /** Draws a model where the mesh stands. A dot of the original is a sixteenth of a block. */
    static void draw(Mesh m, Brres.Model q, Brres.Move a, float frame, int tint) { draw(m, q, a, frame, tint, ""); }
    /** variant: pictures that end in another number, like ".1", when there are any */
    static void draw(Mesh m, Brres.Model q, Brres.Move a, float frame, int tint, String variant) {
        if (a != null) frame = a.loops || true ? frame % Math.max(1, a.length) : Math.min(frame, a.length); float[][] v = q.pose(a, frame); m.push().scale(1 / 16f); int was = m.tint; m.tint = Mesh.mul(was, tint);
        for (int i = 0; i < v.length; i++) { Brres.Part p = q.parts.get(i); if (p.pic == null) continue; boolean who = p.tex != null && p.tex.startsWith("player_"); m.tex(id(variant.isEmpty() || who && p.tex.startsWith("player_eye") ? p.pic : p.other(variant))); int[] c = new int[3]; for (int k = 0; k + 2 < p.n; k += 3) { for (int e = 0; e < 3; e++) { float ny = p.nrm[(k + e) * 3 + 1], nz = p.nrm[(k + e) * 3 + 2]; int was2 = p.col[k + e]; if (who && (was2 >> 16 & 255) == (was2 >> 8 & 255) && (was2 & 255) == (was2 >> 8 & 255)) was2 |= 0xFFFFFF; c[e] = Mesh.shade(was2, Math.min(1, .84f + ny * .16f + Math.max(0, nz) * .06f)); } m.tri(v[i], k * 3, p.uv, k * 2, c, p.mode); } }
        m.tint = was; m.pop().tex(0);
    }

    // ---------------------------------------------------------------- maps and music
    public Maps map(String n) { return get("w:" + n, () -> new Maps(pack.get(Find.Kind.MAP, n), t -> { String k = t.toLowerCase().replaceAll("^/?maps/", ""); byte[] b = pack.get(Find.Kind.MAP, k + ".lh"); return b != null ? b : pack.get(Find.Kind.MAP, k); })); }
    /** a piece of music by the name it has in the pack */
    public Brstm song(String n) { byte[] b = pack.get(Find.Kind.MUSIC, n); return b == null ? null : new Brstm(b); }
    /** the faster one, when there is one */
    public String quick(String n) { for (String s : Cast.fast(n)) if (!s.equals(n) && sings(s)) return s; return n; }
    public boolean sings(String n) { return !n.isEmpty() && pack.has(Find.Kind.MUSIC, n); }
}
