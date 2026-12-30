package dev.padventure.wii;

import static dev.padventure.wii.Arc.*;

import dev.padventure.game.Adventure;
import dev.padventure.game.World;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** World maps made with Koopatlas: layers of picture squares and loose pictures, with places and ways on them. */
public final class Maps {
    /** a layer of squares, or of loose pictures */
    public static final class Layer { public Pic pic; public int left, top, right, bottom, sl, st, stride; public int[] sectors; public List<Doodad> loose; public String way = ""; public int texture = -1; }
    public static final class Doodad { public float x, y, w, h, angle; public Pic pic; public int[][] moves; int tex; }
    public final List<Layer> layers = new ArrayList<>(); public short[] sectors; private final byte[] b; private int sectorAt; public final List<String> textures = new ArrayList<>();
    private int at(int i) { int v = u32(b, i); return v == -1 ? 0 : v; }

    /** the pictures of a map, from its file; the squares' own pictures come from others next to it */
    public Maps(byte[] b, java.util.function.Function<String, byte[]> files) {
        this.b = b; if (u32(b, 0) != 0x4B505F6D) throw new IllegalArgumentException("not a map"); sectorAt = at(28); int n = u32(b, 16), ts = at(20); Map<Integer, Integer> tile = new HashMap<>(); List<Pic> pics = new ArrayList<>();
        for (int i = 0; i < n; i++) { int e = ts + i * 32; tile.put(e, i); String name = text(b, u32(b, e + 12) - 0x10000000); textures.add(name); Pic p = null; if (files != null) { byte[] t = files.apply(name); if (t != null) try { t = unpack(t); p = Pic.read(t, 0, name.contains("RGBA8") ? 6 : 5, 896, 448, null); } catch (IOException | RuntimeException x) { p = null; } } pics.add(p); }
        Map<Integer, String> owner = new HashMap<>(); int count = u32(b, 8), ls = at(12); for (int i = 0; i < count; i++) { int l = at(ls + i * 4); if (u32(b, l) == 2) { int pc = u32(b, l + 16), ps = at(l + 20); for (int k = 0; k < pc; k++) { int p = at(ps + k * 4); for (int q = 8; q < 16; q += 4) if (at(p + q) != 0) owner.put(at(p + q), "p" + k); } int nc = u32(b, l + 8), ns = at(l + 12); for (int k = 0; k < nc; k++) { int p = at(ns + k * 4); for (int q = 20; q < 28; q += 4) if (at(p + q) != 0) owner.put(at(p + q), "n" + k); } } }
        int most = 0; Map<Integer, Pic> loose = new HashMap<>();
        for (int i = count - 1; i >= 0; i--) {
            int l = at(ls + i * 4), type = u32(b, l); Layer o = new Layer(); o.way = owner.getOrDefault(l, "");
            if (type == 0) { o.texture = tile.getOrDefault(at(l + 8), -1); o.pic = o.texture < 0 ? null : pics.get(o.texture); o.sl = u32(b, l + 12); o.st = u32(b, l + 16); int sr = u32(b, l + 20), sb = u32(b, l + 24); o.left = u32(b, l + 28); o.top = u32(b, l + 32); o.right = u32(b, l + 36); o.bottom = u32(b, l + 40); o.stride = sr - o.sl + 1; int c = Math.max(0, Math.min(1 << 16, o.stride * (sb - o.st + 1))); o.sectors = new int[c]; for (int k = 0; k < c; k++) { o.sectors[k] = u16(b, l + 44 + k * 2); if (o.sectors[k] != 0xFFFF) most = Math.max(most, o.sectors[k] + 1); } layers.add(o); }
            else if (type == 1) { o.loose = new ArrayList<>(); int c = u32(b, l + 8); for (int k = 0; k < c && k < 4000; k++) { int d = at(l + 12 + k * 4); Doodad q = new Doodad(); q.x = f32(b, d); q.y = f32(b, d + 4); q.w = f32(b, d + 8); q.h = f32(b, d + 12); q.angle = f32(b, d + 16); q.tex = at(d + 20); int ac = Math.max(0, Math.min(40, u32(b, d + 24))); q.moves = new int[ac][8]; for (int e = 0; e < ac; e++) for (int f = 0; f < 8; f++) q.moves[e][f] = u32(b, d + 28 + e * 40 + f * 4); if (files != null) q.pic = loose.computeIfAbsent(q.tex, this::picture); o.loose.add(q); } layers.add(o); }
        }
        sectors = new short[most * 256]; for (int i = 0; i < sectors.length; i++) sectors[i] = (short) u16(b, sectorAt + i * 2);
    }
    private Pic picture(int t) { int size = u32(b, t + 8), w = (size & 1023) + 1, h = (size >> 10 & 1023) + 1, f = u32(b, t + 20), data = u32(b, t + 12) & 0x0FFFFFFF; if (f < 0 || f > 14) f = size >> 20 & 15; if (data <= 0 || data >= b.length) return null; Pic p = Pic.read(b, data, f == 0 ? size >> 20 & 15 : f, w, h, null); p.clampX = p.clampY = true; return p; }
    /** which square shows there, or -1 */
    public int square(Layer l, int x, int y) { if (x < l.left || y < l.top || x > l.right || y > l.bottom) return -1; int i = ((y >> 4) - l.st) * l.stride + (x >> 4) - l.sl; if (i < 0 || i >= l.sectors.length || l.sectors[i] == 0xFFFF) return -1; return sectors[l.sectors[i] * 256 + (y & 15) * 16 + (x & 15)]; }
    public static float[] cell(int t) { float x = (t & 31) * 28 + 2, y = (t >> 5 & 15) * 28 + 2; return new float[]{x / 896, y / 448, (x + 24) / 896, (y + 24) / 448}; }

    // ---------------------------------------------------------------- places and ways
    private static final String[] KIND = {"bend", "dot", "level", "pipe", "dot"};
    /** what has to be done before a way opens, in letters that a save can check */
    private static int condition(byte[] b, int i, StringBuilder o) {
        int c = u8(b, i++), k = c >> 6; if (k == 0) { int q = c & 63; if (q < 4) { o.append((u8(b, i) & 128) != 0 ? 'u' : 't').append("=!<>".charAt(q)).append((u8(b, i) & 127) << 8 | u8(b, i + 1)); return i + 2; } o.append(q == 15 ? "yes" : "no"); return i; }
        if (k == 1) { o.append('l').append(String.format("%02d-%02d", (c & 15) + 1, u8(b, i++) + 1)).append((c & 16) != 0 ? "s" : "n"); return i; }
        o.append(k == 2 ? "&(" : "|("); for (int n = (c & 63) + 1, q = 0; q < n; q++) { if (q > 0) o.append(','); i = condition(b, i, o); } o.append(')'); return i;
    }
    public static void read(Find f, Find.Packer pack, Adventure a, Map<String, String[]> names) throws IOException {
        Map<String, byte[]> maps = new LinkedHashMap<>(); List<String> order = new ArrayList<>(f.all(Find.Kind.MAP).keySet().stream().filter(n -> n.toLowerCase().endsWith(".kpbin")).toList()); Map<String, Integer> index = new HashMap<>(); List<Object[]> gates = new ArrayList<>();
        // the one with the first level in it comes first
        Map<String, Integer> low = new HashMap<>(); for (String n : order) { byte[] b = f.get(Find.Kind.MAP, n); if (b == null || u32(b, 0) != 0x4B505F6D) continue; maps.put(n, b); int best = 9999; int[] pl = paths(b); if (pl == null) continue; for (int i = 0; i < pl[0]; i++) { int p = u32(b, pl[1] + i * 4); if (u8(b, p + 31) == 2 && u8(b, p + 41) < 90) best = Math.min(best, u8(b, p + 40) * 100 + u8(b, p + 41)); } low.put(n, best); }
        order.removeIf(n -> !low.containsKey(n)); order.sort(java.util.Comparator.comparingInt(low::get));
        for (String n : order) {
            byte[] b = maps.get(n); int[] pl = paths(b); World w = new World(8, 8); w.art = n; w.name = n.replaceAll("\\.[^.]*$", "").replaceAll("([a-z])([A-Z])", "$1 $2"); w.theme = "meadow"; Map<Integer, World.Node> node = new HashMap<>(); int wd = u32(b, 36), wc = u32(b, 40); if (u32(b, 4) >= 2 && wc > 0 && wd > 0) { String t = text(b, u32(b, wd)).replaceAll("[^\\x20-\\x7E]", "").trim(); if (!t.isEmpty()) w.name = t; w.song = "map" + u8(b, wd + 33); }
            for (int i = 0; i < pl[0]; i++) { int p = u32(b, pl[1] + i * 4), t = Math.min(4, u8(b, p + 31)); World.Node q = new World.Node(); q.id = "n" + i; q.x = s16(b, p); q.y = s16(b, p + 2); q.kind = KIND[t]; if (t == 2) { int lw = u8(b, p + 40), ln = u8(b, p + 41); String id = String.format("wii-%02d-%02d", lw, ln); if (a.levels.containsKey(id)) q.level = id; else q.kind = "dot"; q.name = names.containsKey(lw + "-" + ln) ? names.get(lw + "-" + ln)[1] : lw + "-" + ln; } if (t == 3) gates.add(new Object[]{w, q, text(b, u32(b, p + 40)).replaceAll(".*/", ""), u8(b, p + 44), u8(b, p + 45)}); w.nodes.add(q); node.put(p, q); }
            Map<Integer, Integer> number = new HashMap<>(); List<World.Path> ways = new ArrayList<>(); for (int i = 0; i < pl[2]; i++) { int p = u32(b, pl[3] + i * 4); number.put(p, i); World.Path q = new World.Path(); World.Node s = node.get(u32(b, p)), e = node.get(u32(b, p + 4)); if (s == null || e == null) { ways.add(null); continue; } q.a = s.id; q.b = e.id; q.id = "p" + i; q.by = u8(b, p + 16) == 3 ? "free" : "?no"; q.speed = f32(b, p + 20); q.how = u32(b, p + 24); ways.add(q); w.paths.add(q); }
            for (var e : node.entrySet()) { StringBuilder o = new StringBuilder(); for (int i = 0; i < 4; i++) { Integer k = number.get(u32(b, e.getKey() + 4 + i * 4)); o.append(i > 0 ? "," : "").append(k == null || ways.get(k) == null ? "" : "p" + k); } if (o.length() > 3) e.getValue().exits = o.toString(); }
            int u = u32(b, 24); for (int guard = 0; u > 0 && u < b.length && guard < 2000 && u8(b, u) != 0; guard++) { StringBuilder o = new StringBuilder("?"); u = condition(b, u, o); int c = u8(b, u++); for (int i = 0; i < c; i++, u += 2) { int k = u16(b, u); if (k < ways.size() && ways.get(k) != null) ways.get(k).by = o.toString(); } }
            pack.add(Find.Kind.MAP, n, b); for (String t : new Maps(b, null).textures) { String k = t.toLowerCase().replaceAll("^/?maps/", ""); if (!pack.want(Find.Kind.MAP, k + ".lh")) pack.want(Find.Kind.MAP, k); } if (!w.song.isEmpty()) pack.want(Find.Kind.MUSIC, w.song); index.put(n.toLowerCase(), a.worlds.size()); a.worlds.add(w);
        }
        for (Object[] g : gates) { Integer to = index.get(((String) g[2]).toLowerCase()); World.Node q = (World.Node) g[1]; if (to == null) { q.kind = "dot"; continue; } for (Object[] h : gates) if (h[0] == a.worlds.get(to) && ((Integer) h[3]).equals(g[4])) q.to = to + ":" + ((World.Node) h[1]).id; if (q.to.isEmpty()) q.kind = "dot"; }
        if (a.worlds.isEmpty()) return; World w = a.worlds.get(0); World.Node first = null; for (World.Node n : w.nodes) if (n.kind.equals("level") && (first == null || n.level.compareTo(first.level) < 0)) first = n; if (first != null) { World.Node best = first; for (World.Path p : w.paths) if (p.by.equals("free") && (p.a.equals(first.id) || p.b.equals(first.id))) { World.Node o = w.node(p.a.equals(first.id) ? p.b : p.a); if (!o.kind.equals("level")) best = o; } String old = best.id; best.id = "start"; for (World v : a.worlds) for (World.Node n : v.nodes) if (n.to.equals("0:" + old)) n.to = "0:start"; for (World.Path p : w.paths) { if (p.a.equals(old)) p.a = "start"; if (p.b.equals(old)) p.b = "start"; } }
    }
    private static int[] paths(byte[] b) { int c = u32(b, 8), ls = u32(b, 12); for (int i = 0; i < c && i < 1000; i++) { int l = u32(b, ls + i * 4); if (u32(b, l) == 2) return new int[]{u32(b, l + 8), u32(b, l + 12), u32(b, l + 16), u32(b, l + 20)}; } return null; }
}
