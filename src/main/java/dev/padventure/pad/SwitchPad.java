package dev.padventure.pad;

import static dev.padventure.pad.Btn.*;

import java.io.IOException;
import java.util.TreeSet;

/** Joy-Cons, the Pro Controller and the Switch Online ones. Until they're told to, they only say half of what they know, so they're told to. */
public final class SwitchPad extends Reader {
    /** two halves in two hands, one player */
    public static volatile boolean together;
    private final int product, slot;
    private int count, step;
    private long said, buzzOff;
    private final float[][] zero = {{2048, 2048}, {2048, 2048}}, more = {{1350, 1350}, {1350, 1350}}, less = {{1350, 1350}, {1350, 1350}};
    private boolean full, shaking; private long shakeOff;
    /** as they are, before anybody turns them sideways */
    public volatile TreeSet<Integer> plain = new TreeSet<>(); public volatile float[] sticks = new float[4];
    private static final byte[] QUIET = {0, 1, 0x40, 0x40, 0, 1, 0x40, 0x40};
    public SwitchPad(Hid link, String id, int product, int slot) { super(link, id); this.product = product; this.slot = slot; }
    public boolean left() { return product == 0x2006; }
    public boolean right() { return product == 0x2007; }

    private synchronized void ask(int what, int... args) throws IOException { byte[] b = new byte[49]; b[0] = 1; b[1] = (byte) (count++ & 15); System.arraycopy(QUIET, 0, b, 2, 8); b[10] = (byte) what; for (int i = 0; i < args.length; i++) b[11 + i] = (byte) args[i]; link.write(b); }
    @Override protected void hello() throws IOException {
        if (link.usb()) for (int c : new int[]{2, 3, 2, 4}) { byte[] b = new byte[64]; b[0] = (byte) 0x80; b[1] = (byte) c; link.write(b); link.read(60); }
        said = 0;
    }
    @Override protected void later(long now) throws IOException {
        // one thing at a time, and again until it listens
        if (now - said > (step < 5 ? 70_000_000L : 1_500_000_000L) && (step < 5 || !full)) {
            said = now;
            switch (step++) { case 0 -> ask(0x10, 0x3D, 0x60, 0, 0, 18); case 1 -> ask(0x40, 1); case 2 -> ask(0x48, 1); case 3 -> ask(0x30, 1 << (slot & 3)); case 4 -> ask(3, 0x30); default -> { step = 4; } }
        }
        if (buzzOff != 0 && now > buzzOff) { buzzOff = 0; rumble(false); }
    }
    private synchronized void rumble(boolean on) throws IOException { byte[] b = new byte[49]; b[0] = 0x10; b[1] = (byte) (count++ & 15); byte[] r = on ? new byte[]{0x04, 0x48, 0x60, 0x60, 0x04, 0x48, 0x60, 0x60} : QUIET; System.arraycopy(r, 0, b, 2, 8); link.write(b); }
    private static int lo(byte[] r, int i) { return u(r, i) | (u(r, i + 1) & 15) << 8; }
    private static int hi(byte[] r, int i) { return u(r, i + 1) >> 4 | u(r, i + 2) << 4; }
    private float axis(int stick, int k, int v) { float d = v - zero[stick][k]; return Math.max(-1, Math.min(1, d / (d > 0 ? more : less)[stick][k])); }
    @Override protected void take(byte[] r, long now) throws IOException {
        int kind = u(r, 0);
        if (kind == 0x21 && u(r, 14) == 0x10 && u(r, 15) == 0x3D && u(r, 16) == 0x60) numbers(r);
        if (kind != 0x30 && kind != 0x21) return;
        if (kind == 0x30) full = true;
        int a = u(r, 3), b = u(r, 4), c = u(r, 5);
        TreeSet<Integer> s = new TreeSet<>();
        bit(s, a, 1, WEST); bit(s, a, 2, NORTH); bit(s, a, 4, SOUTH); bit(s, a, 8, EAST); bit(s, a, 0x40, R1); bit(s, a, 0x80, R2);
        bit(s, b, 1, SELECT); bit(s, b, 2, START); bit(s, b, 4, R3); bit(s, b, 8, L3); bit(s, b, 16, HOME); bit(s, b, 32, X6);
        bit(s, c, 1, DOWN); bit(s, c, 2, UP); bit(s, c, 4, RIGHT); bit(s, c, 8, LEFT); bit(s, c, 0x40, L1); bit(s, c, 0x80, L2);
        if (((a | c) & 0x20) != 0) s.add(X1); if (((a | c) & 0x10) != 0) s.add(X2);
        float[] t = {axis(0, 0, lo(r, 6)), axis(0, 1, hi(r, 6)), axis(1, 0, lo(r, 9)), axis(1, 1, hi(r, 9))};
        if (kind == 0x30 && r.length >= 19) { double x = s16(r, 13) / 4096.0, y = s16(r, 15) / 4096.0, z = s16(r, 17) / 4096.0, g = Math.sqrt(x * x + y * y + z * z); if (g > 2.6 && !shaking) { shaking = true; shakeOff = now + 90_000_000L; } else if (g < 1.6) shaking = false; }
        if (shakeOff != 0) { if (now < shakeOff) s.add(SHAKE); else shakeOff = 0; }
        plain = s; sticks = t;
        Layout l = left() ? Layout.JOYCON_L : right() ? Layout.JOYCON_R : product == 0x2017 ? Layout.SNES : product == 0x2019 ? Layout.N64 : Layout.SWITCH;
        if (pads.isEmpty()) pads.add(new Pad(id, l, l.title) { @Override public void buzz(int ms) { try { rumble(true); buzzOff = System.nanoTime() + ms * 1_000_000L; } catch (IOException e) { /* gone */ } } });
        Pad p = pads.get(0);
        p.battery = Math.min(100, (u(r, 2) >> 5) * 25);
        if (left() || right()) { TreeSet<Integer> o = new TreeSet<>(); for (int q : s) { int k = turned(left(), q); if (k >= 0) o.add(k); } if (left()) p.set(o, -t[1], t[0], 0, 0); else p.set(o, t[3], -t[2], 0, 0); }
        else if (product == 0x2019) { TreeSet<Integer> o = new TreeSet<>(); for (int q : s) o.add(switch (q) { case EAST -> SOUTH; case SOUTH -> WEST; case WEST -> NORTH; case R2 -> EAST; case NORTH -> SELECT; case SELECT -> R3; case L3 -> R2; default -> q; }); p.set(o, t[0], t[1], 0, 0); }
        else p.set(s, t[0], t[1], t[2], t[3]);
    }
    /** what a button is once the Joy-Con lies sideways */
    static int turned(boolean left, int c) {
        if (left) return switch (c) { case LEFT -> SOUTH; case DOWN -> EAST; case UP -> WEST; case RIGHT -> NORTH; case X1 -> L1; case X2 -> R1; case SELECT -> START; case X6 -> SELECT; case L1 -> L2; case L2 -> R2; case L3, SHAKE -> c; default -> -1; };
        return switch (c) { case EAST -> SOUTH; case NORTH -> EAST; case SOUTH -> WEST; case WEST -> NORTH; case X1 -> L1; case X2 -> R1; case START -> START; case HOME -> SELECT; case R1 -> L2; case R2 -> R2; case R3 -> L3; case SHAKE -> c; default -> -1; };
    }
    /** the middle and the edges of its sticks, measured in the factory */
    private void numbers(byte[] r) {
        int[] v = new int[12];
        for (int i = 0; i < 6; i++) { v[i * 2] = lo(r, 20 + i * 3); v[i * 2 + 1] = hi(r, 20 + i * 3); }
        for (int k = 0; k < 2; k++) {
            if (v[2 + k] > 1200 && v[2 + k] < 2900 && v[k] > 400 && v[k] < 2400 && v[4 + k] > 400 && v[4 + k] < 2400) { zero[0][k] = v[2 + k]; more[0][k] = v[k]; less[0][k] = v[4 + k]; }
            if (v[6 + k] > 1200 && v[6 + k] < 2900 && v[8 + k] > 400 && v[8 + k] < 2400 && v[10 + k] > 400 && v[10 + k] < 2400) { zero[1][k] = v[6 + k]; less[1][k] = v[8 + k]; more[1][k] = v[10 + k]; }
        }
    }
    /** A left and a right one held as a pair. */
    public static void join(Pad p, SwitchPad l, SwitchPad r) { TreeSet<Integer> s = new TreeSet<>(l.plain); s.addAll(r.plain); s.removeIf(c -> c == X1 || c == X2 || c == X6); float[] a = l.sticks, b = r.sticks; p.battery = 100; for (Pad q : l.pads) p.battery = Math.min(p.battery, q.battery); for (Pad q : r.pads) p.battery = Math.min(p.battery, q.battery); p.set(s, a[0], a[1], b[2], b[3]); }
}
