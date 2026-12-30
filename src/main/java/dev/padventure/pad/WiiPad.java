package dev.padventure.pad;

import static dev.padventure.pad.Btn.*;

import java.util.Map;
import java.util.TreeSet;

/** A Wii Remote with whatever is plugged into it, or a Wii U Pro Controller. */
public final class WiiPad extends Reader {
    /** "sideways" or "upright", for remotes with nothing plugged in */
    public static volatile String hold = "sideways";
    private final Remote r;
    private static final Map<Integer, Integer>
        SIDE = Map.of(Remote.UP, LEFT, Remote.DOWN, RIGHT, Remote.LEFT, DOWN, Remote.RIGHT, UP, Remote.TWO, SOUTH, Remote.ONE, WEST, Remote.A, NORTH, Remote.B, EAST),
        HAND = Map.of(Remote.UP, UP, Remote.DOWN, DOWN, Remote.LEFT, LEFT, Remote.RIGHT, RIGHT, Remote.A, SOUTH, Remote.B, WEST, Remote.ONE, EAST, Remote.TWO, NORTH),
        CHUK = Map.of(Remote.UP, UP, Remote.DOWN, DOWN, Remote.LEFT, LEFT, Remote.RIGHT, RIGHT, Remote.A, SOUTH, Remote.B, R2, Remote.ONE, NORTH, Remote.TWO, R1, Remote.C, EAST, Remote.Z, WEST),
        REST = Map.ofEntries(Map.entry(Remote.PLUS, START), Map.entry(Remote.MINUS, SELECT), Map.entry(Remote.HOME, HOME),
            Map.entry(Remote.CA, EAST), Map.entry(Remote.CB, SOUTH), Map.entry(Remote.CX, NORTH), Map.entry(Remote.CY, WEST), Map.entry(Remote.CL, L1), Map.entry(Remote.CR, R1), Map.entry(Remote.CZL, L2), Map.entry(Remote.CZR, R2), Map.entry(Remote.CPLUS, START), Map.entry(Remote.CMINUS, SELECT), Map.entry(Remote.CHOME, HOME), Map.entry(Remote.CUP, UP), Map.entry(Remote.CDOWN, DOWN), Map.entry(Remote.CLEFT, LEFT), Map.entry(Remote.CRIGHT, RIGHT),
            Map.entry(Remote.GREEN, SOUTH), Map.entry(Remote.RED, EAST), Map.entry(Remote.YELLOW, WEST), Map.entry(Remote.BLUE, NORTH), Map.entry(Remote.ORANGE, R1), Map.entry(Remote.STRUM_UP, X1), Map.entry(Remote.STRUM_DOWN, X2), Map.entry(Remote.TILT, L1), Map.entry(Remote.WHAMMY, L3),
            Map.entry(Remote.DRED, X1), Map.entry(Remote.DYELLOW, WEST), Map.entry(Remote.DBLUE, NORTH), Map.entry(Remote.DORANGE, X2), Map.entry(Remote.DGREEN, EAST), Map.entry(Remote.BASS, SOUTH),
            Map.entry(Remote.RIM_L, X1), Map.entry(Remote.RIM_R, X2), Map.entry(Remote.DON_L, WEST), Map.entry(Remote.DON_R, SOUTH));
    private final java.util.Map<Integer, Long> hits = new java.util.HashMap<>();

    public WiiPad(Hid link, String id, int slot) { super(link, id); r = new Remote(link, slot); }
    @Override protected void hello() {}
    @Override protected void take(byte[] b, long now) {}
    @Override public void run() {
        Thread t = new Thread(() -> { while (open && r.open) { try { Thread.sleep(4); } catch (InterruptedException e) { return; } look(); } }, "Wii Remote pad");
        t.setDaemon(true); t.start();
        r.run();
        lost = r.lost;
        close();
    }
    private void look() {
        if (!r.alive) return;
        Remote.Way w = r.way(hold);
        Layout l = r.ext == Remote.Ext.PRO ? Layout.WIIU : switch (w) { case SIDEWAYS -> Layout.WII; case UPRIGHT -> Layout.WII_UP; case NUNCHUK -> Layout.NUNCHUK; case CLASSIC -> Layout.CLASSIC; case GUITAR -> Layout.GUITAR; case DRUMS -> Layout.DRUMS; case TAIKO -> Layout.TAIKO; };
        Pad p;
        if (pads.isEmpty()) { p = new Pad(id, l, l.title) { @Override public void buzz(int ms) { r.buzz(ms); } }; pads.add(p); r.buzz(160); } else p = pads.get(0);
        p.layout = l; p.name = l.title; p.battery = r.battery;
        TreeSet<Integer> s = new TreeSet<>(); long now = System.nanoTime();
        for (int c : r.take()) {
            if (c >= Remote.SWING && c < Remote.TILT) { s.add(SHAKE); continue; }
            Integer k = (w == Remote.Way.SIDEWAYS ? SIDE : w == Remote.Way.NUNCHUK ? CHUK : HAND).get(c); if (k == null) k = REST.get(c);
            if (k != null) s.add(k);
        }
        // a drum hit is over at once: keep it long enough to walk a step
        if (w == Remote.Way.DRUMS || w == Remote.Way.TAIKO) { for (int c : s) hits.put(c, now); s.clear(); for (var e : hits.entrySet()) if (now - e.getValue() < 260_000_000L) s.add(e.getKey()); }
        p.set(s, r.lx, r.ly, r.rx, r.ry);
    }
    public static boolean remote(Layout l) { return l == Layout.WII || l == Layout.WII_UP; }
    @Override public void close() { super.close(); r.close(); }
}
