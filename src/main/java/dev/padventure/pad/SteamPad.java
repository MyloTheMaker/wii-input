package dev.padventure.pad;

import static dev.padventure.pad.Btn.*;

import java.io.IOException;
import java.util.TreeSet;

/** The first Steam Controller without Steam. By itself it pretends to be a mouse and keyboard; it has to be told to stop every few seconds. */
public final class SteamPad extends Reader {
    private long told;
    private float px, py;
    public SteamPad(Hid link, String id) { super(link, id); }
    @Override protected void hello() throws IOException { stop(); }
    private void stop() throws IOException { byte[] b = new byte[65]; b[1] = (byte) 0x81; link.feature(b); b = new byte[65]; b[1] = (byte) 0x87; b[2] = 3; b[3] = 8; b[4] = 7; link.feature(b); told = System.nanoTime(); }
    @Override protected void later(long now) throws IOException { if (now - told > 3_000_000_000L) stop(); }
    @Override protected int patience() { return 60_000; }
    @Override protected void take(byte[] q, long now) {
        // Windows puts the report's number, 0, in front
        int o = u(q, 0) == 0 && u(q, 1) == 1 ? 1 : 0;
        if (u(q, o) != 1 || u(q, o + 1) != 0 || u(q, o + 2) != 1 || q.length < o + 24) return;
        int a = u(q, o + 8), b = u(q, o + 9), c = u(q, o + 10); TreeSet<Integer> s = new TreeSet<>();
        bit(s, a, 1, R2); bit(s, a, 2, L2); bit(s, a, 4, R1); bit(s, a, 8, L1); bit(s, a, 16, NORTH); bit(s, a, 32, EAST); bit(s, a, 64, WEST); bit(s, a, 128, SOUTH);
        bit(s, b, 16, SELECT); bit(s, b, 32, HOME); bit(s, b, 64, START); bit(s, b, 128, X1); bit(s, c, 1, X2); bit(s, c, 4, R3); bit(s, c, 64, L3);
        float x = s16(q, o + 16) / 32767f, y = s16(q, o + 18) / 32767f, rx = s16(q, o + 20) / 32767f, ry = s16(q, o + 22) / 32767f;
        boolean pad = (c & 8) != 0;
        if (pad && (c & 2) != 0) { if (Math.abs(x) > Math.abs(y)) s.add(x < 0 ? LEFT : RIGHT); else s.add(y < 0 ? DOWN : UP); }
        if (!pad) { px = x; py = y; }
        if (pads.isEmpty()) pads.add(new Pad(id, Layout.STEAM, "Steam Controller"));
        pads.get(0).set(s, px, py, rx, ry);
    }
}
