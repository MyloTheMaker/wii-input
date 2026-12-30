package dev.padventure.game;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/** Something placed in a level that isn't part of the grid. x is its middle, y its feet. */
public final class Spawn implements Serializable {
    public String type;
    public float x, y;
    public int layer;
    public TreeMap<String, String> p = new TreeMap<>();
    public Spawn(String type, float x, float y, int layer) { this.type = type; this.x = x; this.y = y; this.layer = layer; }
    public Spawn with(String k, Object v) { p.put(k, String.valueOf(v)); return this; }
    public String get(String k) { String v = p.get(k); if (v != null) return v; Thing t = Thing.of(type); return t == null ? "" : t.defaults.getOrDefault(k, ""); }
    public float num(String k) { try { return Float.parseFloat(get(k)); } catch (NumberFormatException e) { return 0; } }
    public int whole(String k) { return Math.round(num(k)); }
    public boolean is(String k) { String v = get(k); return v.equals("1") || v.equals("yes") || v.equals("true"); }
    /** "x,y;x,y;...", measured from where it stands */
    public float[] points() {
        String[] a = get("points").split(";");
        float[] o = new float[a.length * 2];
        try { for (int i = 0; i < a.length; i++) { String[] c = a[i].split(","); o[i * 2] = Float.parseFloat(c[0]); o[i * 2 + 1] = Float.parseFloat(c[1]); } } catch (RuntimeException e) { return new float[]{0, 0, 4, 0}; }
        return o.length < 4 ? new float[]{0, 0, 4, 0} : o;
    }
    public void points(float[] o) { StringBuilder b = new StringBuilder(); for (int i = 0; i + 1 < o.length; i += 2) { if (i > 0) b.append(';'); b.append(round(o[i])).append(',').append(round(o[i + 1])); } p.put("points", b.toString()); }
    private static String round(float f) { float r = Math.round(f * 4) / 4f; return r == Math.rint(r) ? String.valueOf((int) r) : String.valueOf(r); }
    public Spawn copy() { Spawn s = new Spawn(type, x, y, layer); s.p.putAll(p); return s; }
    Map<String, Object> json() { Map<String, Object> m = new LinkedHashMap<>(); m.put("type", type); m.put("x", x); m.put("y", y); if (layer != 0) m.put("layer", layer); m.putAll(p); return m; }
    static Spawn from(Object o) {
        Map<String, Object> m = J.map(o);
        Spawn s = new Spawn(J.str(m.get("type"), "stump"), (float) J.num(m.get("x"), 0), (float) J.num(m.get("y"), 0), Math.max(0, J.whole(m.get("layer"), 0)));
        for (var e : m.entrySet()) if (!e.getKey().matches("type|x|y|layer")) s.p.put(e.getKey(), J.str(e.getValue(), ""));
        return s;
    }
}
