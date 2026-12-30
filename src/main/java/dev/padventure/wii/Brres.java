package dev.padventure.wii;

import static dev.padventure.wii.Arc.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The Wii's bundles of models, pictures and movements. Only what's needed to show them. */
public final class Brres {
    private final byte[] b;
    private final Map<String, Map<String, Integer>> all = new LinkedHashMap<>();
    private final Map<String, Pic> pics = new HashMap<>();
    /** other bundles that may hold a picture or movement */
    public final List<Brres> more = new ArrayList<>();
    public Brres(byte[] b) { this.b = b; if (u32(b, 0) != 0x62726573) throw new IllegalArgumentException("not a model bundle"); for (var e : dict(u16(b, 12) + 8).entrySet()) all.put(e.getKey(), dict(e.getValue())); }
    private String name(int at) { int n = u32(b, at - 4); return at < 4 || n < 0 || n > 256 || at + n > b.length ? "" : new String(b, at, n, java.nio.charset.StandardCharsets.ISO_8859_1); }
    private Map<String, Integer> dict(int o) { Map<String, Integer> m = new LinkedHashMap<>(); int n = u32(b, o + 4); if (n < 0 || n > 4096) return m; for (int i = 1; i <= n; i++) { int e = o + 8 + i * 16; m.put(name(o + u32(b, e + 8)), o + u32(b, e + 12)); } return m; }
    private Map<String, Integer> folder(String f) { return all.getOrDefault(f, Map.of()); }
    public java.util.Set<String> models() { return folder("3DModels(NW4R)").keySet(); }
    public java.util.Set<String> moves() { return folder("AnmChr(NW4R)").keySet(); }
    public java.util.Set<String> pictures() { return folder("Textures(NW4R)").keySet(); }

    public Pic pic(String n) {
        if (pics.containsKey(n)) return pics.get(n); Pic p = null; Integer o = folder("Textures(NW4R)").get(n);
        if (o != null) { int kind = u32(b, o + 32); int[] c = null; if (kind >= 8 && kind <= 10) { Integer q = folder("Palettes(NW4R)").get(n); if (q != null) { int f = u32(b, q + 24), k = u16(b, q + 28), at = q + u32(b, q + 16); c = new int[k]; for (int i = 0; i < k; i++) { int v = u16(b, at + i * 2); c[i] = f == 0 ? Pic.ia(v & 255, v >> 8) : f == 1 ? Pic.rgb565(v) : Pic.rgb5a3(v); } } } p = Pic.read(b, o + u32(b, o + 16), kind, u16(b, o + 28), u16(b, o + 30), c); }
        else for (Brres q : more) if (p == null && q != this) p = q.folder("Textures(NW4R)").containsKey(n) ? q.pic(n) : null;
        pics.put(n, p); return p;
    }

    // ---------------------------------------------------------------- models
    public static final class Joint { public String name; int parent = -1, face; /** what its parent does to its own size stays there */ boolean apart; final float[] s = new float[3], r = new float[3], t = new float[3], inv = new float[12]; boolean seen = true; }
    /** triangles that share a picture */
    public static final class Part { public String tex, mat; public boolean soft; public Pic pic; public float[] pos, uv, nrm; public int[] col, bone; public int n, joint, order, ws = 1, wt = 1; Brres in; private Map<String, Pic> others;
        /** the same with a picture whose name ends differently */
        public Pic other(String end) { if (tex == null || !tex.matches(".*\\.\\d+")) return pic; if (others == null) others = new HashMap<>(); return others.computeIfAbsent(end, k -> { Pic p = in.pic(tex.replaceAll("\\.\\d+$", "") + k); return p == null ? pic : shown(p.edges(ws, wt)); }); } Mix mix;
        /** how it covers what's behind it: 0 all of it, 1 as see-through as its picture, 2 it shines on it */
        public int mode; int least = -1;
        Pic shown(Pic p) { p = mix == null ? p : mix.over(p); return mode > 0 ? p : least >= 0 ? p.cut(least) : p.full(); } }
    /** How a material colours its picture: the first step of what the graphics chip would do with it. */
    private static final class Mix {
        final int[][] c = new int[4][4], k = new int[4][4]; int rgb = -1, al = -1; boolean plain = true, solid;
        Mix(byte[] b, int a, int cmd) {
            for (int i = cmd; i < cmd + 0x180; ) { int q = u8(b, i); if (q == 0x61) { int r = u8(b, i + 1), v = u8(b, i + 2) << 16 | u16(b, i + 3); if (r >= 0xE0 && r <= 0xE7) { int[] t = ((v >> 23 & 1) != 0 ? k : c)[(r - 0xE0) / 2]; int lo = v << 21 >> 21, hi = v >> 12 << 21 >> 21; if (r % 2 == 0) { t[0] = lo; t[3] = hi; } else { t[2] = lo; t[1] = hi; } } i += 5; } else if (q == 0x10) i += 5 + (u16(b, i + 1) + 1) * 4; else if (q == 8) i += 6; else i++; }
            int t = a + u32(b, a + 40); if (u32(b, a + 40) == 0) return; for (int i = t + 32; i < t + 512 && (rgb < 0 || al < 0); i++) if (u8(b, i) == 0x61) { int r = u8(b, i + 1), v = u8(b, i + 2) << 16 | u16(b, i + 3); if (r == 0xC0) { rgb = v; i += 4; } else if (r == 0xC1) { al = v; i += 4; } }
            // twice as bright, of something lit half as bright
            if (rgb >= 0 && (rgb & 0xFFFF) == 0xF8AF) rgb &= ~(3 << 20);
            if (rgb < 0 || al < 0) return; for (int s = 0; s < 16; s += 4) { int v = rgb >> s & 15; if (v >= 2 && v <= 7 || v == 14 || v == 9) plain = false; } for (int s = 4; s < 16; s += 3) { int v = al >> s & 7; if (v >= 1 && v <= 3 || v == 6) plain = false; } if ((rgb >> 20 & 3) != 0 || (rgb >> 16 & 3) != 0) plain = false;
        }
        private int in(int v, int ch, int px) { int t = px >> 16 - ch * 8 & 255, e = px >>> 24; return switch (v) { case 2 -> c[1][ch]; case 3 -> c[1][3]; case 4 -> c[2][ch]; case 5 -> c[2][3]; case 6 -> c[3][ch]; case 7 -> c[3][3]; case 8 -> t; case 9 -> e; case 10, 11, 12 -> 255; case 13 -> 128; case 14 -> k[0][ch] | k[1][ch] | k[2][ch]; default -> 0; }; }
        private int seen(int v, int px) { return switch (v) { case 1 -> c[1][3]; case 2 -> c[2][3]; case 3 -> c[3][3]; case 4 -> px >>> 24; case 5 -> 255; case 6 -> Math.max(k[0][3], Math.max(k[1][3], k[2][3])); default -> 0; }; }
        private static int put(int a, int b, int c, int d, int how) { int v = a * (255 - c) / 255 + b * c / 255; v = (how >> 18 & 1) != 0 ? d - v : d + v; int s = how >> 16 & 3; v += s == 1 ? 128 : s == 2 ? -128 : 0; s = how >> 20 & 3; v = s == 1 ? v * 2 : s == 2 ? v * 4 : s == 3 ? v / 2 : v; return Math.max(0, Math.min(255, v)); }
        @Override public String toString() { return String.format("%06x %06x", rgb, al); }
        private final Map<Pic, Pic> done = new HashMap<>();
        Pic over(Pic p) { return done.computeIfAbsent(p, q -> { Pic o = new Pic(q.w, q.h); o.clampX = q.clampX; o.clampY = q.clampY; for (int i = 0; i < q.px.length; i++) { int x = q.px[i], v = put(seen(al >> 13 & 7, x), seen(al >> 10 & 7, x), seen(al >> 7 & 7, x), seen(al >> 4 & 7, x), al); if (solid) v = 255; for (int ch = 0; ch < 3; ch++) v = v << 8 | put(in(rgb >> 12 & 15, ch, x), in(rgb >> 8 & 15, ch, x), in(rgb >> 4 & 15, ch, x), in(rgb & 15, ch, x), rgb); o.px[i] = v; } return even(o) && !even(q) || dark(o) && !dark(q) || light(o) == 0 && light(q) > 0 ? q : o; }); }
        /** colours that only the game itself would have filled in: better the plain picture, then */
        private static boolean dark(Pic p) { long s = 0; int n = 0; for (int x : p.px) if ((x >>> 24) > 40) { s += (x >> 16 & 255) + (x >> 8 & 255) + (x & 255); n++; } return n > 0 && s / n < 26; }
        private static boolean even(Pic p) { for (int x : p.px) if (x != p.px[0]) return false; return true; }
        private static int light(Pic p) { int n = 0; for (int x : p.px) if ((x >>> 24) > 20) n++; return n; }
    }
    public static final class Model {
        public String name; public final List<Joint> joints = new ArrayList<>(); public final List<Part> parts = new ArrayList<>();
        /** for each number a point can carry: which joints pull at it, and how much */
        final List<int[]> who = new ArrayList<>(); final List<float[]> much = new ArrayList<>();
        public float[] low = new float[3], high = new float[3];
        private final Map<String, float[][]> poses = new LinkedHashMap<>(64, .7f, true) { @Override protected boolean removeEldestEntry(Map.Entry<String, float[][]> e) { return size() > 160; } };
        /** Every point where a movement puts it, for each part. */
        public float[][] pose(Move a, float frame) {
            int f = a == null ? 0 : Math.round(frame * 2); String k = (a == null ? "" : a.name) + f; float[][] o = poses.get(k); if (o != null) return o;
            float[][] w = world(a, f / 2f), skin = new float[who.size()][]; for (int i = 0; i < skin.length; i++) { int[] j = who.get(i); if (j.length == 1) { skin[i] = w[j[0]]; continue; } float[] sum = new float[12]; for (int q = 0; q < j.length; q++) { float[] z = mul(w[j[q]], joints.get(j[q]).inv); for (int e = 0; e < 12; e++) sum[e] += z[e] * much.get(i)[q]; } skin[i] = sum; }
            o = new float[parts.size()][]; for (int i = 0; i < o.length; i++) { Part p = parts.get(i); float[] v = new float[p.n * 3]; for (int q = 0; q < p.n; q++) { float[] m = skin[Math.max(0, Math.min(skin.length - 1, p.bone[q]))]; float x = p.pos[q * 3], y = p.pos[q * 3 + 1], z = p.pos[q * 3 + 2]; for (int e = 0; e < 3; e++) v[q * 3 + e] = m[e * 4] * x + m[e * 4 + 1] * y + m[e * 4 + 2] * z + m[e * 4 + 3]; } o[i] = v; }
            poses.put(k, o); return o;
        }
        /** where each joint is */
        public float[][] world(Move a, float f) { float[][] w = new float[joints.size()][]; for (int i = 0; i < w.length; i++) world(i, w, a, f, 0); return w; }
        private float[] world(int i, float[][] w, Move a, float f, int deep) { if (w[i] != null) return w[i]; Joint j = joints.get(i); float[] s = j.s, r = j.r, t = j.t; Move.Track k = a == null ? null : a.tracks.get(j.name); if (k != null) { s = k.at(0, f, s); r = k.at(1, f, r); t = k.at(2, f, t); } float[] m = srt(s, r, t); if (j.apart && j.parent >= 0 && j.parent != i) { Joint h = joints.get(j.parent); float[] q = h.s; Move.Track z = a == null ? null : a.tracks.get(h.name); if (z != null) q = z.at(0, f, q); for (int e = 0; e < 3; e++) { float v = Math.abs(q[e]) < 1e-4f ? 1 : 1 / q[e]; for (int g = 0; g < 3; g++) m[e * 4 + g] *= v; } } return w[i] = j.parent < 0 || j.parent == i || deep > 200 ? m : mul(world(j.parent, w, a, f, deep + 1), m); }
        public int joint(String n) { for (int i = 0; i < joints.size(); i++) if (joints.get(i).name.equals(n)) return i; return -1; }
        void measure() { java.util.Arrays.fill(low, 1e9f); java.util.Arrays.fill(high, -1e9f); for (float[] v : pose(null, 0)) for (int i = 0; i < v.length; i++) { low[i % 3] = Math.min(low[i % 3], v[i]); high[i % 3] = Math.max(high[i % 3], v[i]); } if (low[0] > high[0]) { low = new float[3]; high = new float[3]; } }
    }
    static float[] mul(float[] a, float[] b) { float[] o = new float[12]; for (int i = 0; i < 3; i++) for (int j = 0; j < 4; j++) o[i * 4 + j] = a[i * 4] * b[j] + a[i * 4 + 1] * b[4 + j] + a[i * 4 + 2] * b[8 + j] + (j == 3 ? a[i * 4 + 3] : 0); return o; }
    static float[] srt(float[] s, float[] r, float[] t) {
        double x = Math.toRadians(r[0]), y = Math.toRadians(r[1]), z = Math.toRadians(r[2]), a = Math.cos(x), b = Math.sin(x), c = Math.cos(y), d = Math.sin(y), e = Math.cos(z), f = Math.sin(z);
        return new float[]{(float) (c * e) * s[0], (float) (b * d * e - a * f) * s[1], (float) (a * d * e + b * f) * s[2], t[0], (float) (c * f) * s[0], (float) (b * d * f + a * e) * s[1], (float) (a * d * f - b * e) * s[2], t[1], (float) -d * s[0], (float) (b * c) * s[1], (float) (a * c) * s[2], t[2]};
    }
    private final Map<String, Model> built = new HashMap<>();
    public Model model(String n) { return built.computeIfAbsent(n, k -> { Integer o = folder("3DModels(NW4R)").get(k); if (o == null) return null; try { return build(k, o); } catch (RuntimeException e) { return null; } }); }
    private static float num(byte[] b, int at, int kind, float div) { return switch (kind) { case 0 -> u8(b, at) / div; case 1 -> (byte) u8(b, at) / div; case 2 -> u16(b, at) / div; case 3 -> s16(b, at) / div; default -> f32(b, at); }; }
    private static int wide(int kind) { return kind < 2 ? 1 : kind < 4 ? 2 : 4; }
    private static int color(byte[] b, int at, int kind) { return switch (kind) { case 0 -> Pic.rgb565(u16(b, at)); case 1, 2 -> 0xFF000000 | u8(b, at) << 16 | u8(b, at + 1) << 8 | u8(b, at + 2); case 3 -> { int v = u16(b, at); yield (v & 15) * 17 << 24 | (v >> 12) * 17 << 16 | (v >> 8 & 15) * 17 << 8 | (v >> 4 & 15) * 17; } case 4 -> { int v = u8(b, at) << 16 | u8(b, at + 1) << 8 | u8(b, at + 2); yield (v & 63) * 4 << 24 | (v >> 18) * 4 << 16 | (v >> 12 & 63) * 4 << 8 | (v >> 6 & 63) * 4; } default -> u8(b, at + 3) << 24 | u8(b, at) << 16 | u8(b, at + 1) << 8 | u8(b, at + 2); }; }

    private Model build(String n, int o) {
        Model m = new Model(); m.name = n; List<List<Integer>> sec = new ArrayList<>(); List<Map<String, Integer>> names = new ArrayList<>(); List<List<String>> called = new ArrayList<>();
        for (int i = 0; i < 14; i++) { int d = u32(b, o + 16 + i * 4); Map<String, Integer> q = d == 0 ? Map.of() : dict(o + d); names.add(q); List<Integer> all = new ArrayList<>(); if (i > 0) for (int k = 1, c = d == 0 ? 0 : Math.min(4096, u32(b, o + d + 4)); k <= c; k++) all.add(o + d + u32(b, o + d + 8 + k * 16 + 12)); else all.addAll(q.values()); sec.add(all); List<String> l = new ArrayList<>(); if (i == 1 || i == 8) for (int k = 1; k <= all.size(); k++) l.add(name(o + d + u32(b, o + d + 8 + k * 16 + 8))); called.add(l); }
        List<Integer> js = sec.get(1); List<String> jn = called.get(1);
        for (int i = 0; i < js.size(); i++) { int j = js.get(i); Joint q = new Joint(); q.name = jn.get(i); q.seen = (u32(b, j + 20) >> 8 & 1) != 0; q.apart = (u32(b, j + 20) & 0x20) != 0; q.face = u32(b, j + 24); for (int e = 0; e < 3; e++) { q.s[e] = f32(b, j + 32 + e * 4); q.r[e] = f32(b, j + 44 + e * 4); q.t[e] = f32(b, j + 56 + e * 4); } for (int e = 0; e < 12; e++) q.inv[e] = f32(b, j + 160 + e * 4); int p = u32(b, j + 92); if (p != 0) q.parent = js.indexOf(j + p); m.joints.add(q); }
        if (m.joints.isEmpty()) { Joint q = new Joint(); q.name = "root"; java.util.Arrays.fill(q.s, 1); q.inv[0] = q.inv[5] = q.inv[10] = 1; m.joints.add(q); }
        int count = Math.max(1, Math.min(4096, u32(b, o + 140))); for (int i = 0; i < count; i++) { int j = u32(b, o + 144 + i * 4); m.who.add(new int[]{j < 0 || j >= m.joints.size() ? 0 : j}); m.much.add(new float[]{1}); }
        int[][] draws = new int[sec.get(10).size()][]; int order = 0;
        for (var e : names.get(0).entrySet()) for (int at = e.getValue(), guard = 0; guard < 20000; guard++) {
            int c = u8(b, at++); if (c == 2 || c == 5) at += 4;
            else if (c == 3) { int d = u16(b, at), k = u8(b, at + 2); at += 3; int[] w = new int[k]; float[] f = new float[k]; for (int i = 0; i < k; i++, at += 6) { int q = u16(b, at); w[i] = q < m.who.size() ? m.who.get(q)[0] : 0; f[i] = f32(b, at + 2); } if (d < m.who.size() && k > 0) { m.who.set(d, k == 1 ? new int[]{w[0], w[0]} : w); m.much.set(d, k == 1 ? new float[]{1, 0} : f); } }
            else if (c == 4) { int mesh = u16(b, at + 2); if (mesh < draws.length) draws[mesh] = new int[]{u16(b, at), u16(b, at + 4), e.getKey().contains("Xlu") ? 1 : 0, u8(b, at + 6) * 1000 + order++}; at += 7; }
            else break;
        }
        for (int i = 0; i < draws.length; i++) if (draws[i] != null) { Part p = part(m, sec, sec.get(10).get(i), draws[i][0], called.get(8)); if (p != null) { p.joint = draws[i][1]; p.order = draws[i][3]; p.soft = p.mode > 0; if (p.joint >= m.joints.size() || m.joints.get(p.joint).seen) m.parts.add(p); } }
        m.parts.sort(java.util.Comparator.comparingInt(p -> (p.soft ? 1 << 24 : 0) + p.order)); m.measure(); return m;
    }
    private Part part(Model m, List<List<Integer>> sec, int o, int mat, List<String> mats) {
        Part p = new Part(); float[] look = {1, 1, 0, 0, 0}; int set = 0, flat = -1, paint = 0, see = 0; boolean paints = false, sees = false;
        if (mat < sec.get(8).size()) {
            int a = sec.get(8).get(mat), n = Math.min(8, u32(b, a + 44)), list = a + u32(b, a + 48), cmd = a + u32(b, a + 60); p.mat = mats.get(mat); int pick = -1; String[] t = new String[n]; for (int i = 0; i < n; i++) { int q = list + i * 52; t[i] = u32(b, q) == 0 ? "" : name(q + u32(b, q)); boolean uv = u8(b, a + 592 + i * 52 + 2) == 0; if (pick < 0 && uv && !t[i].startsWith("lm_")) pick = i; } if (pick < 0) for (int i = 0; i < n; i++) if (pick < 0 && !t[i].startsWith("lm_")) pick = i;
            if (pick >= 0) { p.tex = t[pick]; Pic q = pic(p.tex); int q0 = list + pick * 52; if (q != null) { int ws = u32(b, q0 + 24), wt = u32(b, q0 + 28); q = q.edges(ws, wt); p.ws = ws; p.wt = wt; p.in = this; look[0] = ws == 2 ? .5f : 1; look[1] = wt == 2 ? .5f : 1; } p.pic = q; int s = a + 432 + pick * 20; float sx = f32(b, s), sy = f32(b, s + 4), tx = f32(b, s + 12), ty = f32(b, s + 16); if (sx != 0 && sy != 0 && Math.abs(sx) < 1000 && Math.abs(sy) < 1000) look = new float[]{sx * look[0], sy * look[1], tx, ty, 0}; if (sx == 1 && sy == 1 && tx == 0 && ty == 0) look[2] = look[3] = 0;
                // which of the point's places on the picture it uses
                for (int i = cmd + 224; i < cmd + 384; ) { int c = u8(b, i); if (c == 0x10) { int len = u16(b, i + 1) + 1, reg = u16(b, i + 3); for (int k = 0; k < len; k++) if (reg + k == 0x1040 + pick) { int row = u32(b, i + 5 + k * 4) >> 7 & 31; if (row >= 5 && row < 13) set = row - 5; } i += 5 + len * 4; } else if (c == 0x08) i += 6; else if (c == 0x61) i += 5; else i++; } }
            else { int l = a + 1008; int c = u32(b, l + 4); flat = c >>> 8 | c << 24 | 0xFF000000; }
            for (int i = cmd; i < cmd + 32; ) { if (u8(b, i) != 0x61) { i++; continue; } int r = u8(b, i + 1), v = u8(b, i + 2) << 16 | u16(b, i + 3); i += 5;
                if (r == 0xF3) { int c0 = v >> 16 & 7, c1 = v >> 19 & 7, r0 = v & 255; p.least = (c0 == 6 || c0 == 4) && (c1 != 7 || (v >> 22 & 3) == 0) ? Math.max(1, r0) : (c1 == 6 || c1 == 4) && c0 == 7 && (v >> 22 & 3) == 0 ? Math.max(1, v >> 8 & 255) : -1; }
                if (r == 0x41) p.mode = (v & 1) == 0 ? 0 : (v >> 5 & 7) == 1 ? 2 : (v >> 8 & 7) == 2 && (v >> 5 & 7) == 0 ? 0 : 1; }
            if (p.pic != null) { p.mix = new Mix(b, a, cmd); p.mix.solid = p.mode == 0 && p.least < 0; if (p.mix.plain) p.mix = null; p.pic = p.shown(p.pic); } int l = a + 1008, c = u32(b, l + 4); if ((u32(b, l + 12) & 1) == 0) { paint = c >>> 8; paints = (paint >> 16 & 255) + (paint >> 8 & 255) + (paint & 255) > 200; } if ((u32(b, l + 16) & 1) == 0) { see = c & 255; sees = see > 0; }
        }
        // how its points are written down
        int lo = 0, hi = 0; for (int i = o + 24 + u32(b, o + 32), e = i + u32(b, o + 24); i < e && i < b.length; ) { int c = u8(b, i); if (c == 0x08) { int r = u8(b, i + 1); if (r == 0x50) lo = u32(b, i + 2); if (r == 0x60) hi = u32(b, i + 2); i += 6; } else if (c == 0x10) i += 5 + (u16(b, i + 1) + 1) * 4; else if (c == 0x61) i += 5; else i++; }
        int[] g = new int[12]; for (int i = 0; i < 12; i++) g[i] = s16(b, o + 72 + i * 2); int vp = pool(sec, 2, g[0]), vn = pool(sec, 3, g[1]), vc = pool(sec, 4, g[2]), vt = pool(sec, 5, g[4 + set]); if (vt < 0) { vt = pool(sec, 5, g[4]); set = 0; } if (vp < 0) return null;
        List<float[]> out = new ArrayList<>(); int single = u32(b, o + 8); int[] slot = new int[16];
        for (int i = o + 36 + u32(b, o + 44), e = Math.min(b.length, i + u32(b, o + 36)); i < e; ) {
            int c = u8(b, i++); if (c == 0) continue; if (c == 0x20 || c == 0x28 || c == 0x30 || c == 0x38) { if (c == 0x20) { int q = (u16(b, i + 2) & 0xFFF) / 12; if (q < 16) slot[q] = u16(b, i); } i += 4; continue; } if ((c & 0x80) == 0) break;
            int n = u16(b, i), kind = c & 0xF8; i += 2; float[][] v = new float[n][];
            for (int k = 0; k < n; k++) {
                float[] q = new float[10]; q[3] = single >= 0 ? single : 0; if ((lo & 1) != 0) { int z = u8(b, i++) / 3; if (single < 0) q[3] = slot[Math.min(15, z)]; } for (int z = 1; z < 9; z++) if ((lo >> z & 1) != 0) i++;
                int[] idx = new int[12]; java.util.Arrays.fill(idx, -1); for (int z = 0; z < 12; z++) { int how = z < 4 ? lo >> 9 + z * 2 & 3 : hi >> (z - 4) * 2 & 3; if (how == 2) idx[z] = u8(b, i++); else if (how == 3) { idx[z] = u16(b, i); i += 2; } }
                float[] a = fetch(vp, idx[0], 3); q[0] = a[0]; q[1] = a[1]; q[2] = a[2]; if (vn >= 0 && idx[1] >= 0) { a = fetch(vn, idx[1], 3); q[4] = a[0]; q[5] = a[1]; q[6] = a[2]; } q[7] = Float.intBitsToFloat(-1); int col = -1; if (vc >= 0 && idx[2] >= 0) { int kd = u32(b, vc + 24), st = u8(b, vc + 29); col = color(b, vc + u32(b, vc + 8) + idx[2] * st, kd); } q[7] = col;
                if (vt >= 0 && idx[4 + set] >= 0) { a = fetch(vt, idx[4 + set], 2); q[8] = a[0] * look[0] + look[2] * -look[0]; q[9] = a[1] * look[1] + look[3] * look[1]; } v[k] = new float[]{q[0], q[1], q[2], q[3], q[4], q[5], q[6], Float.intBitsToFloat(0), q[8], q[9], col >>> 16, col & 0xFFFF};
            }
            for (int k = 2; k < n; k++) switch (kind) { case 0x80 -> { if (k % 4 == 2) { out.add(v[k - 2]); out.add(v[k - 1]); out.add(v[k]); if (k + 1 < n) { out.add(v[k - 2]); out.add(v[k]); out.add(v[k + 1]); } } } case 0x90 -> { if (k % 3 == 2) { out.add(v[k - 2]); out.add(v[k - 1]); out.add(v[k]); } } case 0x98 -> { out.add(v[k - 2]); out.add(v[k % 2 == 0 ? k - 1 : k]); out.add(v[k % 2 == 0 ? k : k - 1]); } case 0xA0 -> { out.add(v[0]); out.add(v[k - 1]); out.add(v[k]); } default -> { } }
        }
        if (out.isEmpty()) return null; p.n = out.size(); p.pos = new float[p.n * 3]; p.nrm = new float[p.n * 3]; p.uv = new float[p.n * 2]; p.col = new int[p.n]; p.bone = new int[p.n];
        for (int i = 0; i < p.n; i++) { float[] q = out.get(i); for (int e = 0; e < 3; e++) { p.pos[i * 3 + e] = q[e]; p.nrm[i * 3 + e] = q[4 + e]; } p.bone[i] = (int) q[3]; p.uv[i * 2] = q[8]; p.uv[i * 2 + 1] = q[9]; int c = (int) q[10] << 16 | (int) q[11]; if (paints) c = c & 0xFF000000 | paint; if (sees) c = c & 0xFFFFFF | see << 24; p.col[i] = p.pic == null && flat != -1 ? flat : c; }
        if (p.mode == 0) for (int i = 0; i < p.n; i++) p.col[i] |= 0xFF000000;
        // one dark grey all over is a lamp setting, not paint
        if (p.pic != null) { int f = p.col[0], r = f >> 16 & 255, gr = f >> 8 & 255, bl = f & 255; boolean same = Math.max(r, Math.max(gr, bl)) < 100 && Math.abs(r - gr) < 6 && Math.abs(gr - bl) < 6; for (int c : p.col) if ((c & 0xFFFFFF) != (f & 0xFFFFFF)) { same = false; break; } if (same) for (int i = 0; i < p.n; i++) p.col[i] |= 0xFFFFFF; }
        return p;
    }
    private static int pool(List<List<Integer>> sec, int s, int i) { return i < 0 || i >= sec.get(s).size() ? -1 : sec.get(s).get(i); }
    private float[] fetch(int g, int i, int n) { float[] o = new float[3]; int comp = u32(b, g + 20), kind = u32(b, g + 24), st = u8(b, g + 29), at = g + u32(b, g + 8) + Math.max(0, i) * st; float div = 1 << (u8(b, g + 28) & 31); int have = Math.min(n, st / wide(kind)); for (int k = 0; k < have; k++) o[k] = num(b, at + k * wide(kind), kind, div); return o; }

    // ---------------------------------------------------------------- movements
    public static final class Move {
        public String name; public int length; public boolean loops; final Map<String, Track> tracks = new HashMap<>();
        /** for each of size, turn and place: three lists of moment, value and slope; null leaves the model's own */
        static final class Track { final float[][][] k = new float[3][][]; float[] at(int w, float f, float[] own) { float[][] q = k[w]; if (q == null) return own; float[] o = new float[3]; for (int i = 0; i < 3; i++) o[i] = value(q[i], f); return o; } }
        static float value(float[] q, float f) { int n = q.length / 3; if (n == 1 || f <= q[0]) return q[1]; if (f >= q[n * 3 - 3]) return q[n * 3 - 2]; int i = 0; while (i < n - 2 && q[i * 3 + 3] <= f) i++; float d = q[i * 3 + 3] - q[i * 3], t = d == 0 ? 0 : (f - q[i * 3]) / d, u = t - 1; return q[i * 3 + 1] + (f - q[i * 3]) * u * (u * q[i * 3 + 2] + t * q[i * 3 + 5]) + t * t * (3 - 2 * t) * (q[i * 3 + 4] - q[i * 3 + 1]); }
    }
    private final Map<String, Move> known = new HashMap<>();
    public Move move(String n) {
        return known.computeIfAbsent(n, k -> { Integer o = folder("AnmChr(NW4R)").get(k); if (o == null) { for (Brres q : more) if (q != this && q.moves().contains(k)) return q.move(k); return null; }
            Move m = new Move(); m.name = k; m.length = Math.max(1, u16(b, o + 32)); m.loops = u8(b, o + 39) != 0; int d = u32(b, o + 16); if (d <= 0) return m;
            for (var e : dict(o + d).entrySet()) { int a = e.getValue(), c = u32(b, a + 4), at = a + 8; Move.Track t = new Move.Track(); int[] fmt = {c >> 25 & 3, c >> 27 & 7, c >>> 30};
                for (int w = 0; w < 3; w++) { boolean iso = (c >> 4 + w & 1) != 0, own = (c >> 7 + w & 1) != 0, has = (c >> 22 + w & 1) != 0; if (own) continue; float[][] q = new float[3][]; if (!has) { for (int i = 0; i < 3; i++) q[i] = new float[]{0, w == 0 ? 1 : 0, 0}; t.k[w] = q; continue; } for (int i = 0; i < (iso ? 1 : 3); i++, at += 4) q[i] = (c >> 13 + w * 3 + i & 1) != 0 ? new float[]{0, f32(b, at), 0} : keys(a + u32(b, at), fmt[w], m.length); if (iso) q[1] = q[2] = q[0]; t.k[w] = q; }
                m.tracks.put(e.getKey(), t); }
            return m; });
    }
    private float[] keys(int o, int kind, int length) {
        if (kind == 0) return new float[]{0, 0, 0};
        if (kind <= 3) { int n = Math.max(1, Math.min(4000, u16(b, o))); float[] q = new float[n * 3]; float step = f32(b, o + 8), base = f32(b, o + 12); for (int i = 0; i < n; i++) if (kind == 1) { int v = u32(b, o + 16 + i * 4); q[i * 3] = v >>> 24; q[i * 3 + 1] = base + step * (v >> 12 & 0xFFF); int s = v & 0xFFF; q[i * 3 + 2] = (s > 2047 ? s - 4096 : s) / 32f; } else if (kind == 2) { int a = o + 16 + i * 6; q[i * 3] = u16(b, a) / 32f; q[i * 3 + 1] = base + step * u16(b, a + 2); q[i * 3 + 2] = s16(b, a + 4) / 256f; } else { int a = o + 8 + i * 12; q[i * 3] = f32(b, a); q[i * 3 + 1] = f32(b, a + 4); q[i * 3 + 2] = f32(b, a + 8); } return q; }
        int n = length + 1; float[] q = new float[n * 3]; for (int i = 0; i < n; i++) { q[i * 3] = i; q[i * 3 + 1] = kind == 6 ? f32(b, o + i * 4) : f32(b, o + 4) + f32(b, o) * (kind == 4 ? u8(b, o + 8 + i) : u16(b, o + 8 + i * 2)); } for (int i = 0; i < n; i++) { int l = Math.max(0, i - 1), r = Math.min(n - 1, i + 1); q[i * 3 + 2] = r == l ? 0 : (q[r * 3 + 1] - q[l * 3 + 1]) / (r - l); } return q;
    }
}
