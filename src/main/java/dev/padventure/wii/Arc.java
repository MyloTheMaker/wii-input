package dev.padventure.wii;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Wii archives, and the ways the files in them are squeezed. */
public final class Arc {
    static final int BIG = 1 << 27;
    public static int u8(byte[] b, int i) { return i < 0 || i >= b.length ? 0 : b[i] & 255; }
    public static int u16(byte[] b, int i) { return u8(b, i) << 8 | u8(b, i + 1); }
    public static int s16(byte[] b, int i) { return (short) u16(b, i); }
    public static int u32(byte[] b, int i) { return u16(b, i) << 16 | u16(b, i + 2); }
    public static float f32(byte[] b, int i) { return Float.intBitsToFloat(u32(b, i)); }
    static String text(byte[] b, int at) { int e = at; while (e >= 0 && e < b.length && b[e] != 0) e++; return at < 0 || at >= b.length ? "" : new String(b, at, e - at, StandardCharsets.ISO_8859_1); }

    /** what's in an archive: path → file */
    public static Map<String, byte[]> open(byte[] b) throws IOException {
        b = unpack(b);
        if (u32(b, 0) != 0x55AA382D) throw new IOException("that isn't a level or tileset archive");
        int root = u32(b, 4), n = u32(b, root + 8), names = root + n * 12; Map<String, byte[]> m = new LinkedHashMap<>();
        if (n < 1 || n > 100000 || names < 0 || names > b.length) throw new IOException("the archive is damaged");
        String[] dir = new String[64]; int[] end = new int[64]; int d = 0; dir[0] = ""; end[0] = n;
        for (int i = 1; i < n; i++) {
            while (d > 0 && i >= end[d]) d--;
            int q = root + i * 12, at = names + (u32(b, q) & 0xFFFFFF); if (at > b.length) throw new IOException("the archive is damaged");
            String name = text(b, at); int from = u32(b, q + 4), size = u32(b, q + 8);
            if (b[q] != 0) { if (d > 62) throw new IOException("the archive is damaged"); d++; dir[d] = name.equals(".") ? dir[d - 1] : dir[d - 1] + name + "/"; end[d] = size; }
            else { if (from < 0 || size < 0 || (long) from + size > b.length) throw new IOException("the archive is cut off"); m.put(dir[d] + name, java.util.Arrays.copyOfRange(b, from, from + size)); }
        }
        return m;
    }
    /** undoes the usual kinds of compression */
    public static byte[] unpack(byte[] b) throws IOException {
        int k = u8(b, 0); if (k != 0x10 && k != 0x11 && k != 0x40 || b.length < 8) return b;
        int size = u8(b, 1) | u8(b, 2) << 8 | u8(b, 3) << 16, i = 4; if (size == 0) { size = u8(b, 4) | u8(b, 5) << 8 | u8(b, 6) << 16 | u8(b, 7) << 24; i = 8; }
        if (size < 0 || size > BIG) throw new IOException("it's far too big");
        byte[] o = new byte[size]; int n = 0;
        if (k == 0x40) { lh(b, i, o); return o; }
        while (n < size && i < b.length) {
            int f = u8(b, i++);
            for (int q = 7; q >= 0 && n < size && i < b.length; q--) {
                if ((f >> q & 1) == 0) { o[n++] = b[i++]; continue; }
                int a = u8(b, i++), c = u8(b, i++), len, back;
                if (k == 0x10) { len = (a >> 4) + 3; back = ((a & 15) << 8 | c) + 1; }
                else if (a >> 4 > 1) { len = (a >> 4) + 1; back = ((a & 15) << 8 | c) + 1; }
                else if (a >> 4 == 0) { int e = u8(b, i++); len = ((a & 15) << 4 | c >> 4) + 17; back = ((c & 15) << 8 | e) + 1; }
                else { int e = u8(b, i++), g = u8(b, i++); len = ((a & 15) << 12 | c << 4 | e >> 4) + 273; back = ((e & 15) << 8 | g) + 1; }
                n = again(o, n, len, back);
            }
        }
        return o;
    }
    private static int again(byte[] o, int n, int len, int back) throws IOException { if (back > n) throw new IOException("the compressed part is damaged"); while (len-- > 0 && n < o.length) { o[n] = o[n - back]; n++; } return n; }

    /** bits, highest first */
    private static final class Bits { final byte[] b; int i, left, v; Bits(byte[] b, int i) { this.b = b; this.i = i; } int one() throws IOException { if (left == 0) { if (i >= b.length) throw new IOException("the compressed part is cut off"); v = b[i++] & 255; left = 8; } return v >> --left & 1; } }
    /** a code tree: entries of a few bits each, packed one after the other */
    private static int[] tree(byte[] b, int at, int wide, int[] next) { int size = wide > 8 ? u8(b, at) | u8(b, at + 1) << 8 : u8(b, at), head = wide > 8 ? 2 : 1; size = size + 1 << 2; int[] t = new int[(1 << wide + 1) + 2]; int n = 1, have = 0, v = 0; for (int i = at + head; i < at + size; ) { while (have < wide && i < at + size) { v = v << 8 | u8(b, i++); have += 8; } if (have < wide) break; if (n < 1 << wide + 1) t[n++] = v >> have - wide & (1 << wide) - 1; have -= wide; v &= (1 << have) - 1; } next[0] = at + size; return t; }
    private static int read(Bits s, int[] t, int wide) throws IOException {
        int at = 1, top = 1 << wide - 1, mask = (1 << wide - 2) - 1;
        while (at < t.length) { int bit = s.one(), v = t[at], go = (at & ~1) + ((v & mask) + 1 << 1) + bit; if (go >= t.length) break; if ((v & top >> bit) != 0) return t[go]; at = go; }
        throw new IOException("the compressed part is damaged");
    }
    private static void lh(byte[] b, int i, byte[] o) throws IOException {
        int[] next = {i}, len = tree(b, i, 9, next), dist = tree(b, next[0], 5, next); Bits s = new Bits(b, next[0]); int n = 0;
        while (n < o.length) { int v = read(s, len, 9); if (v < 256) { o[n++] = (byte) v; continue; } int bits = read(s, dist, 5), back = 0; if (bits > 0) { back = 1; while (--bits > 0) back = back << 1 | s.one(); } n = again(o, n, (v & 255) + 3, back + 1); }
    }
    private Arc() {}
}
