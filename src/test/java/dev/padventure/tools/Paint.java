package dev.padventure.tools;

import dev.padventure.view.Gfx;
import dev.padventure.view.Mesh;
import dev.padventure.view.Sheet;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Draws the game into a picture without Minecraft, to look at it while working on it. */
public final class Paint implements Gfx {
    final BufferedImage im; final int w, h, k; final int[] px; final float[] zb;
    final BufferedImage[] tex = new BufferedImage[4]; final int[][] tp = new int[4][];
    final Graphics2D g;
    Paint(int w, int h, int k) throws Exception {
        this.w = w; this.h = h; this.k = k; im = new BufferedImage(w * k, h * k, BufferedImage.TYPE_INT_ARGB); px = ((java.awt.image.DataBufferInt) im.getRaster().getDataBuffer()).getData(); zb = new float[px.length];
        String[] n = {"sheet", "people", "people"};
        for (int i = 0; i < n.length; i++) { BufferedImage a = ImageIO.read(new File("src/main/resources/assets/padventure/textures/" + n[i] + ".png")), b = new BufferedImage(a.getWidth(), a.getHeight(), BufferedImage.TYPE_INT_ARGB); b.getGraphics().drawImage(a, 0, 0, null); if (i == 1) b = b.getSubimage(6 * 64, 0, 64, 64); tex[i] = b; tp[i] = b.getRGB(0, 0, b.getWidth(), b.getHeight(), null, 0, b.getWidth()); }
        g = im.createGraphics(); g.scale(k, k); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("DejaVu Sans Mono", Font.BOLD, 1).deriveFont(8.6f));
    }
    public int w() { return w; } public int h() { return h; }
    public void mesh(Mesh m, float[] v) { java.util.Arrays.fill(zb, 1e9f); for (Mesh.Pile q : m.solid) if (q.tex > 3 || tp[q.tex] != null) pile(q, v, q.tex, false); for (Mesh.Pile q : m.glass) if (q.tex > 3 || tp[q.tex] != null) pile(q, v, q.tex, true); }
    public void still(Still s, float[] v, int tint) { shine = tint; mesh(s.mesh, v); shine = -1; } private int shine = -1;
    private void pile(Mesh.Pile p, float[] v, int t, boolean glass) {
        float[][] c = new float[4][];
        for (int q = 0; q < p.n; q += 4) {
            boolean ok = true;
            for (int i = 0; i < 4; i++) { int o = (q + i) * 5; float x = p.v[o], y = p.v[o + 1], z = p.v[o + 2], cw = v[12] * x + v[13] * y + v[14] * z + v[15]; if (cw < .1f) { ok = false; break; } c[i] = new float[]{((v[0] * x + v[1] * y + v[2] * z + v[3]) / cw * .5f + .5f) * w * k, (.5f - (v[4] * x + v[5] * y + v[6] * z + v[7]) / cw * .5f) * h * k, (v[8] * x + v[9] * y + v[10] * z + v[11]) / cw, 1 / cw, p.v[o + 3] / cw, p.v[o + 4] / cw}; }
            if (!ok) continue;
            tri(c[0], c[1], c[2], p.c[q], p.c[q + 1], p.c[q + 2], t, glass, p.mode); tri(c[0], c[2], c[3], p.c[q], p.c[q + 2], p.c[q + 3], t, glass, p.mode);
        }
    }
    private void tri(float[] a, float[] b, float[] c, int ca, int cb, int cc, int t, boolean glass, int how) {
        float area = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
        if (Math.abs(area) < 1e-6) return;
        int W = w * k, H = h * k, x0 = (int) Math.max(0, Math.floor(Math.min(a[0], Math.min(b[0], c[0])))), x1 = (int) Math.min(W - 1, Math.ceil(Math.max(a[0], Math.max(b[0], c[0])))), y0 = (int) Math.max(0, Math.floor(Math.min(a[1], Math.min(b[1], c[1])))), y1 = (int) Math.min(H - 1, Math.ceil(Math.max(a[1], Math.max(b[1], c[1]))));
        mode = how; dev.padventure.wii.Pic own = t > 3 ? dev.padventure.view.Art.PICS.get(t - 4) : null; int tw = own != null ? own.w : tex[t].getWidth(), th = own != null ? own.h : tex[t].getHeight(); int[] d = own != null ? own.px : tp[t];
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            float px_ = x + .5f, py = y + .5f, wb = ((px_ - a[0]) * (c[1] - a[1]) - (py - a[1]) * (c[0] - a[0])) / area, wc = ((b[0] - a[0]) * (py - a[1]) - (b[1] - a[1]) * (px_ - a[0])) / area, wa = 1 - wb - wc;
            if (wa < 0 || wb < 0 || wc < 0) continue;
            float z = wa * a[2] + wb * b[2] + wc * c[2]; int i = y * W + x;
            if (z < -1 || z >= zb[i]) continue;
            float q = wa * a[3] + wb * b[3] + wc * c[3], u = (wa * a[4] + wb * b[4] + wc * c[4]) / q, v = (wa * a[5] + wb * b[5] + wc * c[5]) / q;
            int s = own != null ? own.at((int) Math.floor(u * tw), (int) Math.floor(v * th)) : d[Math.max(0, Math.min(th - 1, (int) (v * th))) * tw + Math.max(0, Math.min(tw - 1, (int) (u * tw)))];
            int col = ca == cb && cb == cc ? ca : blend(ca, cb, cc, wa, wb, wc);
            s = Mesh.mul(Mesh.mul(s, col), shine);
            int al = s >>> 24;
            if (al < 26) continue;
            if (mode == 0) zb[i] = z;
            px[i] = mode == 2 ? plus(px[i], s, al) : al > 250 ? s | 0xFF000000 : over(px[i], s, al);
        }
    }
    private static int blend(int a, int b, int c, float x, float y, float z) { int o = 0; for (int s = 0; s < 32; s += 8) o |= (int) ((a >>> s & 255) * x + (b >>> s & 255) * y + (c >>> s & 255) * z) << s; return o; }
    private int mode; private static int plus(int d, int s, int al) { int o = 0xFF000000; for (int k = 0; k < 24; k += 8) o |= Math.min(255, (s >> k & 255) * al / 255 + (d >> k & 255)) << k; return o; }
    private static int over(int d, int s, int al) { int o = 0xFF000000; for (int k = 0; k < 24; k += 8) o |= ((s >> k & 255) * al + (d >> k & 255) * (255 - al)) / 255 << k; return o; }
    public void fill(float x, float y, float W, float H, int c) { g.setColor(new Color(c, true)); g.fill(new java.awt.geom.Rectangle2D.Float(x, y, W, H)); }
    public void grad(float x, float y, float W, float H, int a, int b) { g.setPaint(new java.awt.GradientPaint(x, y, new Color(a, true), x, y + H, new Color(b, true))); g.fill(new java.awt.geom.Rectangle2D.Float(x, y, W, H)); }
    public void icon(String n, float x, float y, float W, float H, int c) { float[] t = Sheet.at(n); int u = Math.round(t[0] * 512), v = Math.round(t[1] * 512); BufferedImage o = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB); for (int i = 0; i < 256; i++) o.setRGB(i % 16, i / 16, Mesh.mul(tex[0].getRGB(u + i % 16, v + i / 16), c)); java.awt.geom.AffineTransform q = new java.awt.geom.AffineTransform(W / 16, 0, 0, H / 16, x, y); g.drawImage(o, q, null); }
    public void text(String s, float x, float y, int c, float size, boolean shadow) { java.awt.geom.AffineTransform q = g.getTransform(); g.translate(x, y); g.scale(size, size); if (shadow) { g.setColor(new Color(Mesh.shade(c, .25f), true)); g.drawString(s, 1, 8); } g.setColor(new Color(c, true)); g.drawString(s, 0, 7); g.setTransform(q); }
    public float width(String s) { return (float) g.getFontMetrics().getStringBounds(s, g).getWidth(); }
    public void clip(float x, float y, float W, float H) { g.setClip(new java.awt.geom.Rectangle2D.Float(x, y, W, H)); } public void unclip() { g.setClip(null); }
    public float[] block(String n) { return null; } public boolean slim() { return false; }
    void save(String f) throws Exception { ImageIO.write(im, "png", new File(f)); }
}
