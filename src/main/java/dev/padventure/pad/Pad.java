package dev.padventure.pad;

import java.util.TreeSet;

/** One controller, however it's read. */
public class Pad {
    public final String id;
    public volatile Layout layout;
    public volatile String name;
    /** what's down, as Btn codes, and everything pressed since the last look */
    protected final TreeSet<Integer> down = new TreeSet<>(), since = new TreeSet<>();
    public volatile float lx, ly, rx, ry;
    /** 0 to 100, or -1 */
    public volatile int battery = -1;
    /** something worth telling whoever holds it */
    public volatile String note = "";
    /** the furthest this stick has ever been: old ones never reach the edge */
    private float reach = .72f;
    public Pad(String id, Layout l, String name) { this.id = id; layout = l; this.name = name; }
    public synchronized void set(TreeSet<Integer> now, float lx, float ly, float rx, float ry) {
        for (int c : now) if (!down.contains(c)) since.add(c);
        down.clear(); down.addAll(now);
        this.lx = lx; this.ly = ly; this.rx = rx; this.ry = ry;
    }
    public synchronized TreeSet<Integer> take() { TreeSet<Integer> a = new TreeSet<>(down); a.addAll(since); since.clear(); return a; }
    /** the left stick, without the play in the middle and stretched to the edge */
    public float[] stick() {
        float x = lx, y = ly, l = (float) Math.hypot(x, y);
        if (l > reach) reach = Math.min(1, l);
        float dead = .2f;
        if (l < dead) return new float[]{0, 0};
        float k = Math.min(1, (l - dead) / (reach * .92f - dead)) / l;
        return new float[]{x * k, y * k};
    }
    public void buzz(int ms) {}
    /** where its settings are kept: by family, but unknown ones each have their own */
    public String key() { return layout == Layout.GENERIC || layout == Layout.MAT ? id.replaceAll("#\\d+$", "") : layout.name(); }
    public String title() { return layout == Layout.GENERIC || name.isEmpty() ? name : layout.title; }
}
