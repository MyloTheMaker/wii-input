package dev.padventure.wii;

/** A picture: 0xAARRGGBB, a row after the other. */
public final class Pic {
    public final int w, h; public final int[] px;
    /** what it is to whoever draws it, 0 when it isn't known there yet */
    public int id; public int from = -1;
    /** its edges go on instead of starting over */
    public boolean clampX, clampY;
    public Pic(int w, int h) { this.w = w; this.h = h; px = new int[w * h]; }
    public int at(int x, int y) { return px[(clampY ? Math.max(0, Math.min(h - 1, y)) : Math.floorMod(y, h)) * w + (clampX ? Math.max(0, Math.min(w - 1, x)) : Math.floorMod(x, w))]; }
    private Pic[] kinds;
    /** the same picture with other edges: 0 goes on, 1 starts over, 2 turns around */
    public Pic edges(int s, int t) { if (s == 1 && t == 1) return this; if (kinds == null) kinds = new Pic[9]; int k = Math.floorMod(s, 3) * 3 + Math.floorMod(t, 3); if (kinds[k] != null) return kinds[k]; Pic o = s == 2 || t == 2 ? mirror(s == 2, t == 2) : mirror(false, false); o.clampX = s == 0; o.clampY = t == 0; return kinds[k] = o; }
    /** some of it is only partly see-through */
    public boolean soft() { int n = 0; for (int p : px) { int a = p >>> 24; if (a > 24 && a < 230) n++; } return n > px.length / 50; }
    private Pic full, cut;
    /** for things that aren't see-through at all, whatever the picture says about it */
    public Pic full() { if (full != null) return full; boolean same = true; for (int p : px) if (p >>> 24 != 255) { same = false; break; } if (same) return full = this; Pic o = new Pic(w, h); o.clampX = clampX; o.clampY = clampY; for (int i = 0; i < px.length; i++) o.px[i] = px[i] | 0xFF000000; return full = o; }
    /** there or not there, nothing in between */
    public Pic cut(int from) { if (cut != null) return cut; boolean same = true; for (int p : px) { int a = p >>> 24; if (a != 0 && a != 255) { same = false; break; } } if (same) return cut = this; Pic o = new Pic(w, h); o.clampX = clampX; o.clampY = clampY; for (int i = 0; i < px.length; i++) o.px[i] = (px[i] >>> 24) < from ? px[i] & 0xFFFFFF : px[i] | 0xFF000000; return cut = o; }
    /** The colours, ready to be smoothed: what can't be seen takes the colour of what's next to it, so edges don't get a dark rim. */
    public int[] bled() {
        int[] o = px.clone(); boolean any = false; for (int p : o) if (p >>> 24 < 8) { any = true; break; } if (!any) return o; boolean[] ok = new boolean[o.length]; for (int i = 0; i < o.length; i++) ok[i] = o[i] >>> 24 >= 8;
        for (int round = 0; round < 3; round++) { boolean[] was = ok.clone(); for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) { int i = y * w + x; if (was[i]) continue; int r = 0, g = 0, b = 0, n = 0; for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) { int u = x + dx, v = y + dy; if (u < 0 || v < 0 || u >= w || v >= h) continue; int k = v * w + u; if (!was[k]) continue; int c = o[k]; r += c >> 16 & 255; g += c >> 8 & 255; b += c & 255; n++; } if (n > 0) { o[i] = o[i] & 0xFF000000 | r / n << 16 | g / n << 8 | b / n; ok[i] = true; } } }
        return o;
    }
    /** so that repeating it looks like a mirror */
    public Pic mirror(boolean x, boolean y) { Pic o = new Pic(x ? w * 2 : w, y ? h * 2 : h); o.clampX = clampX; o.clampY = clampY; for (int j = 0; j < o.h; j++) for (int i = 0; i < o.w; i++) o.px[j * o.w + i] = px[(j < h ? j : h * 2 - 1 - j) * w + (i < w ? i : w * 2 - 1 - i)]; return o; }

    private static int x4(int v) { return v * 17; }
    private static int x5(int v) { return v << 3 | v >> 2; }
    static int rgb565(int v) { return 0xFF000000 | x5(v >> 11) << 16 | ((v >> 5 & 63) << 2 | (v >> 5 & 63) >> 4) << 8 | x5(v & 31); }
    static int rgb5a3(int v) { if ((v & 0x8000) != 0) return 0xFF000000 | x5(v >> 10 & 31) << 16 | x5(v >> 5 & 31) << 8 | x5(v & 31); int a = v >> 12 & 7; return (a << 5 | a << 2 | a >> 1) << 24 | x4(v >> 8 & 15) << 16 | x4(v >> 4 & 15) << 8 | x4(v & 15); }
    static int ia(int i, int a) { return a << 24 | i * 0x10101; }
    /** The graphics chip's own kinds of pictures: 0 I4, 1 I8, 2 IA4, 3 IA8, 4 RGB565, 5 RGB5A3, 6 RGBA8, 8 CI4, 9 CI8, 10 CI14, 14 CMPR. They're stored in little blocks. */
    public static Pic read(byte[] b, int at, int kind, int w, int h, int[] colors) {
        if (w < 1 || h < 1 || (long) w * h > 1 << 24) return new Pic(1, 1);
        Pic p = new Pic(w, h); int bw = kind == 0 || kind == 8 || kind == 14 || kind == 1 || kind == 2 || kind == 9 ? 8 : 4, bh = kind == 0 || kind == 8 || kind == 14 ? 8 : 4;
        for (int y = 0; y < h; y += bh) for (int x = 0; x < w; x += bw) {
            if (kind == 14) { for (int s = 0; s < 4; s++, at += 8) four(p, b, at, x + s % 2 * 4, y + s / 2 * 4); continue; }
            if (kind == 6) { for (int i = 0; i < 16; i++) set(p, x + i % 4, y + i / 4, Arc.u16(b, at + i * 2) << 16 | Arc.u16(b, at + 32 + i * 2)); at += 64; continue; }
            for (int j = 0; j < bh; j++) for (int i = 0; i < bw; i++) {
                int c; switch (kind) {
                    case 0, 8 -> { int v = Arc.u8(b, at + (j * bw + i) / 2); v = i % 2 == 0 ? v >> 4 : v & 15; c = kind == 0 ? ia(x4(v), x4(v)) : pal(colors, v); }
                    case 1 -> { int v = Arc.u8(b, at + j * bw + i); c = ia(v, v); } case 9 -> c = pal(colors, Arc.u8(b, at + j * bw + i));
                    case 2 -> { int v = Arc.u8(b, at + j * bw + i); c = ia(x4(v & 15), x4(v >> 4)); }
                    case 3 -> { int v = Arc.u16(b, at + (j * bw + i) * 2); c = ia(v & 255, v >> 8); } case 4 -> c = rgb565(Arc.u16(b, at + (j * bw + i) * 2)); case 5 -> c = rgb5a3(Arc.u16(b, at + (j * bw + i) * 2)); case 10 -> c = pal(colors, Arc.u16(b, at + (j * bw + i) * 2) & 0x3FFF);
                    default -> c = 0xFFFF00FF;
                }
                set(p, x + i, y + j, c);
            }
            at += 32;
        }
        return p;
    }
    private static int pal(int[] c, int i) { return c == null || i >= c.length ? 0 : c[i]; }
    private static void set(Pic p, int x, int y, int c) { if (x < p.w && y < p.h) p.px[y * p.w + x] = c; }
    private static int mix(int a, int b, int x, int y) { int o = 0xFF000000; for (int s = 0; s < 24; s += 8) o |= ((a >> s & 255) * x + (b >> s & 255) * y) / (x + y) << s; return o; }
    private static void four(Pic p, byte[] b, int at, int x, int y) { int c0 = Arc.u16(b, at), c1 = Arc.u16(b, at + 2), v = Arc.u32(b, at + 4), a = rgb565(c0), d = rgb565(c1); int[] c = c0 > c1 ? new int[]{a, d, mix(a, d, 2, 1), mix(a, d, 1, 2)} : new int[]{a, d, mix(a, d, 1, 1), 0}; for (int i = 0; i < 16; i++) set(p, x + i % 4, y + i / 4, c[v >>> 30 - i * 2 & 3]); }
}
