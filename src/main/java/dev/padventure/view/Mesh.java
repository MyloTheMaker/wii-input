package dev.padventure.view;

import java.util.ArrayDeque;
import java.util.Arrays;

/** A pile of textured quads, with a place to stand while adding them. Right is x, up is y, towards you is z. */
public final class Mesh {
    public static final int TEX = 9;
    /** five numbers a corner: x y z u v; and one colour */
    public static final class Pile { public float[] v = new float[4096]; public int[] c = new int[1024]; public int n; void need() { if (n * 5 + 20 > v.length) v = Arrays.copyOf(v, v.length * 2); if (n + 4 > c.length) c = Arrays.copyOf(c, c.length * 2); } }
    public final Pile[] solid = new Pile[TEX], glass = new Pile[TEX];
    private int tex;
    private float[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
    private final ArrayDeque<float[]> stack = new ArrayDeque<>();
    /** everything added is multiplied by this */
    public int tint = 0xFFFFFFFF;
    public boolean see;
    public Mesh() { for (int i = 0; i < TEX; i++) { solid[i] = new Pile(); glass[i] = new Pile(); } }
    public Mesh clear() { for (int i = 0; i < TEX; i++) solid[i].n = glass[i].n = 0; stack.clear(); m = new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0}; tint = -1; see = false; tex = 0; return this; }
    public Mesh tex(int t) { tex = t; return this; }

    public Mesh push() { stack.push(m.clone()); return this; }
    public Mesh pop() { m = stack.pop(); return this; }
    public Mesh move(float x, float y, float z) { for (int i = 0; i < 12; i += 4) m[i + 3] += m[i] * x + m[i + 1] * y + m[i + 2] * z; return this; }
    public Mesh scale(float x, float y, float z) { for (int i = 0; i < 12; i += 4) { m[i] *= x; m[i + 1] *= y; m[i + 2] *= z; } return this; }
    public Mesh scale(float s) { return scale(s, s, s); }
    private Mesh turn(int a, int b, double r) { float c = (float) Math.cos(r), s = (float) Math.sin(r); for (int i = 0; i < 12; i += 4) { float p = m[i + a], q = m[i + b]; m[i + a] = p * c + q * s; m[i + b] = q * c - p * s; } return this; }
    public Mesh rx(double r) { return turn(1, 2, r); }
    public Mesh ry(double r) { return turn(2, 0, r); }
    public Mesh rz(double r) { return turn(0, 1, r); }

    public static int mul(int a, int b) { if (b == -1) return a; if (a == -1) return b; int o = 0; for (int s = 0; s < 32; s += 8) o |= ((a >>> s & 255) * (b >>> s & 255) / 255) << s; return o; }
    public static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    public static int fade(int c, float a) { return (int) ((c >>> 24) * Math.max(0, Math.min(1, a))) << 24 | c & 0xFFFFFF; }
    public static int mix(int a, int b, float t) { int o = 0; for (int s = 0; s < 32; s += 8) { int p = a >>> s & 255, q = b >>> s & 255; o |= (int) (p + (q - p) * t) << s; } return o; }

    private void corner(Pile p, float x, float y, float z, float u, float v, int c) {
        int i = p.n * 5;
        p.v[i] = m[0] * x + m[1] * y + m[2] * z + m[3]; p.v[i + 1] = m[4] * x + m[5] * y + m[6] * z + m[7]; p.v[i + 2] = m[8] * x + m[9] * y + m[10] * z + m[11]; p.v[i + 3] = u; p.v[i + 4] = v;
        p.c[p.n++] = c;
    }
    /** Corners go: bottom left, bottom right, top right, top left. */
    public void quad(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u0, float v0, float u1, float v1, int c) {
        c = mul(c, tint);
        Pile p = (c >>> 24) < 250 || see ? glass[tex] : solid[tex];
        p.need();
        corner(p, ax, ay, az, u0, v1, c); corner(p, bx, by, bz, u1, v1, c); corner(p, cx, cy, cz, u1, v0, c); corner(p, dx, dy, dz, u0, v0, c);
    }
    /** four corners, each with its own place on the picture and colour */
    public void free(float[] xyz, float[] uv, int[] col) { Pile p = see || (col[0] >>> 24) < 250 ? glass[tex] : solid[tex]; p.need(); for (int i = 0; i < 4; i++) corner(p, xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2], uv[i * 2], uv[i * 2 + 1], mul(col[i], tint)); }

    public static final float FRONT = .94f, SIDE = .76f, TOP = 1.08f, UNDER = .55f, BACK = .7f;
    /** A box from one corner to the other. */
    public void box(float x0, float y0, float z0, float x1, float y1, float z1, float[] front, float[] side, float[] top, int c) {
        float[] f = front, s = side, t = top;
        quad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, f[0], f[1], f[2], f[3], shade(c, FRONT));
        quad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, s[0], s[1], s[2], s[3], shade(c, BACK));
        quad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, s[0], s[1], s[2], s[3], shade(c, SIDE));
        quad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, s[0], s[1], s[2], s[3], shade(c, SIDE));
        quad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, t[0], t[1], t[2], t[3], shade(c, TOP));
        quad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, t[0], t[1], t[2], t[3], shade(c, UNDER));
    }
    public void box(float x0, float y0, float z0, float x1, float y1, float z1, String front, String side, String top, int c) { box(x0, y0, z0, x1, y1, z1, Sheet.at(front), Sheet.at(side), Sheet.at(top), c); }
    public void box(float x0, float y0, float z0, float x1, float y1, float z1, String all, int c) { box(x0, y0, z0, x1, y1, z1, all, all, all, c); }
    /** a box around a point */
    public void cube(float x, float y, float z, float w, float h, float d, String front, String side, String top, int c) { box(x - w / 2, y - h / 2, z - d / 2, x + w / 2, y + h / 2, z + d / 2, front, side, top, c); }
    public void cube(float x, float y, float z, float w, float h, float d, String all, int c) { cube(x, y, z, w, h, d, all, all, all, c); }
    /** a flat picture facing you */
    public void flat(String name, float x, float y, float z, float w, float h, int c) { float[] t = Sheet.at(name); quad(x - w / 2, y, z, x + w / 2, y, z, x + w / 2, y + h, z, x - w / 2, y + h, z, t[0], t[1], t[2], t[3], c); }
    /** The part of a sheet picture from (a, b) to (c, d), each 0 to 1, top left first. */
    public static float[] part(String name, float a, float b, float c, float d) { float[] t = Sheet.at(name); float w = t[2] - t[0], h = t[3] - t[1]; return new float[]{t[0] + w * a, t[1] + h * b, t[0] + w * c, t[1] + h * d}; }
    /** A picture with thickness, like an item in your hand. */
    public void thick(String name, float x, float y, float z, float s, float d, int c) { float[] t = Sheet.at(name); for (int i = 0; i < 5; i++) { float q = z - d / 2 + d * i / 4; quad(x - s / 2, y - s / 2, q, x + s / 2, y - s / 2, q, x + s / 2, y + s / 2, q, x - s / 2, y + s / 2, q, t[0], t[1], t[2], t[3], i == 4 ? c : shade(c, i == 0 ? .8f : .62f)); } }
}
