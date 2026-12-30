package dev.padventure.pad;

import static dev.padventure.pad.Btn.*;

import java.io.IOException;
import java.util.TreeSet;

/** The PlayStation 3 controller on a cable. It stays silent until somebody sends it this. */
public final class Dual3 extends Reader {
    public Dual3(Hid link, String id) { super(link, id); }
    @Override protected void hello() throws IOException { link.feature(new byte[]{(byte) 0xF4, 0x42, 0x0C, 0, 0}); }
    @Override protected void take(byte[] r, long now) {
        if (u(r, 0) != 1 || r.length < 10) return;
        int a = u(r, 2), b = u(r, 3); TreeSet<Integer> s = new TreeSet<>();
        bit(s, a, 1, SELECT); bit(s, a, 2, L3); bit(s, a, 4, R3); bit(s, a, 8, START); bit(s, a, 16, UP); bit(s, a, 32, RIGHT); bit(s, a, 64, DOWN); bit(s, a, 128, LEFT);
        bit(s, b, 1, L2); bit(s, b, 2, R2); bit(s, b, 4, L1); bit(s, b, 8, R1); bit(s, b, 16, NORTH); bit(s, b, 32, EAST); bit(s, b, 64, SOUTH); bit(s, b, 128, WEST); bit(s, u(r, 4), 1, HOME);
        if (pads.isEmpty()) pads.add(new Pad(id, Layout.PLAYSTATION, "PlayStation 3 controller"));
        pads.get(0).set(s, (u(r, 6) - 128) / 122f, (128 - u(r, 7)) / 122f, (u(r, 8) - 128) / 122f, (128 - u(r, 9)) / 122f);
    }
}
