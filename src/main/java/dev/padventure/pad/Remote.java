package dev.padventure.pad;

import java.io.IOException;
import java.util.TreeSet;

/**
 * A Wii Remote and whatever is plugged into it: Nunchuk, Classic Controller, the Guitar Hero guitar and drums, the Taiko drum, and the
 * Wii U Pro Controller, which talks the same way. Nothing in here knows how the bytes get here (see Hid) or about the game.
 */
public final class Remote {
    /** the sticks, -1 to 1, up is 1. The second one is a Classic or Pro Controller's */
    public volatile float lx, ly, rx, ry;
    /** what each button is called here; the numbers start where those of other controllers end */
    public static final int BASE = 300, UP = 300, DOWN = 301, LEFT = 302, RIGHT = 303, A = 304, B = 305, ONE = 306, TWO = 307, PLUS = 308, MINUS = 309, HOME = 310,
        C = 311, Z = 312, NL = 313, NR = 314, NU = 315, ND = 316,
        CA = 317, CB = 318, CX = 319, CY = 320, CL = 321, CR = 322, CZL = 323, CZR = 324, CPLUS = 325, CMINUS = 326, CHOME = 327, CUP = 328, CDOWN = 329, CLEFT = 330, CRIGHT = 331, SL = 332, SR = 333, SU = 334, SD = 335, TL = 336, TR = 337, TU = 338, TD = 339,
        GREEN = 340, RED = 341, YELLOW = 342, BLUE = 343, ORANGE = 344, STRUM_UP = 345, STRUM_DOWN = 346, WHAMMY = 347, GL = 348, GR = 349,
        DRED = 350, DYELLOW = 351, DBLUE = 352, DORANGE = 353, DGREEN = 354, BASS = 355,
        RIM_L = 356, DON_L = 357, DON_R = 358, RIM_R = 359, SWING = 360, TILT = 364;
    private static final String[] NAMES = {"D-pad up", "D-pad down", "D-pad left", "D-pad right", "A", "B", "1", "2", "+", "-", "Home", "C", "Z", "Stick left", "Stick right", "Stick up", "Stick down",
        "a", "b", "x", "y", "L", "R", "ZL", "ZR", "+", "-", "Home", "D-pad up", "D-pad down", "D-pad left", "D-pad right", "Stick left", "Stick right", "Stick up", "Stick down", "R-stick left", "R-stick right", "R-stick up", "R-stick down",
        "Green", "Red", "Yellow", "Blue", "Orange", "Strum up", "Strum down", "Whammy", "Stick left", "Stick right", "Red pad", "Yellow cymbal", "Blue pad", "Orange cymbal", "Green pad", "Pedal",
        "Left rim", "Left drum", "Right drum", "Right rim", "Swing", "Swing remote 2", "Swing remote 3", "Swing remote 4", "Tilt"};
    private static final String[] SHORT = {"Up", "Down", "Left", "Right", "A", "B", "1", "2", "+", "-", "Home", "C", "Z", "SL", "SR", "SU", "SD", "a", "b", "x", "y", "L", "R", "ZL", "ZR", "+", "-", "Home", "Up", "Down", "Left", "Right", "SL", "SR", "SU", "SD", "RL", "RR", "RU", "RD",
        "Green", "Red", "Yell.", "Blue", "Oran.", "St.U", "St.D", "Wham", "SL", "SR", "Red", "Yell.", "Blue", "Oran.", "Green", "Pedal", "RimL", "DrumL", "DrumR", "RimR", "Swing", "Sw. 2", "Sw. 3", "Sw. 4", "Tilt"};
    public static boolean ours(int c) { return c >= BASE && c < BASE + NAMES.length; }
    public static String name(int c) { return ours(c) ? NAMES[c - BASE] : "-"; }
    public static String brief(int c) { return ours(c) ? SHORT[c - BASE] : "-"; }

    /** How it's held or what it's plugged into. */
    public enum Way {
        SIDEWAYS("Sideways"), UPRIGHT("Upright"), NUNCHUK("With Nunchuk"), CLASSIC("Classic Controller"), GUITAR("Guitar"), DRUMS("Drums"), TAIKO("Taiko drum");
        public final String title;
        Way(String t) { title = t; }
    }
    public enum Ext { NONE, WAITING, NUNCHUK, CLASSIC, GUITAR, DRUMS, TAIKO, PRO, UNKNOWN }

    // ---------------------------------------------------------------- aiming with it

    /** Off until somebody wants to aim: a MotionPlus that's running gets in the way of a guitar or a Classic Controller. */
    private enum Plus { OFF, LOOKING, STARTING, ON, NONE }
    private volatile Plus plus = Plus.OFF;
    private volatile boolean aiming;
    private int through;
    private long plusAt, turnedAt, between;
    /** what it says when it lies still, for slow and for fast turning, and how much a degree a second is: right, roll, up. Every one knows its own numbers. */
    private final double[][] zero = {{8192, 8192, 8192}, {8192, 8192, 8192}}, unit = {{270 / 4352., 270 / 4352., 270 / 4352.}, {1200 / 4352., 1200 / 4352., 1200 / 4352.}};
    /** how far off that is by now: it wanders with the warmth of a hand */
    private final double[] rest = new double[3], sum = new double[3], low = new double[3], high = new double[3];
    private int calm;
    /** how often it went quiet: then tilting has to do */
    private int fell;
    private boolean known;
    private double aimX, aimY, lean, tiltX, tiltY;
    public void aim(boolean on) { aiming = on; }
    /** is a MotionPlus telling us how it turns? */
    public boolean gyro() { return plus == Plus.ON; }
    /** there's no MotionPlus in or on this one */
    public boolean noGyro() { return plus == Plus.NONE; }
    /** How far it turned since the last time somebody asked, in degrees: to the right, and up. However it's rolled in the hand. */
    public double[] turned() { synchronized (rest) { double[] d = {aimX, aimY}; aimX = aimY = 0; return d; } }
    /** Without a MotionPlus: which way it's tilted, in degrees, to the right and up. */
    public double[] tilt() { return new double[]{tiltX, tiltY}; }

    private void poke6(int at, int v) throws IOException { send(0x16, 4, 0xA6, 0, at, 1, v); }
    /** The steps of waking one up and sending it to sleep. It answers at one address while it sleeps and at the extension's while it's awake. */
    private void plus(long now) throws IOException {
        boolean fits = ext == Ext.NONE || ext == Ext.NUNCHUK;
        if (plus == Plus.ON && (!aiming || !fits)) { sleep(now); return; }
        if (!aiming) { fell = 0; if (plus == Plus.NONE) plus = Plus.OFF; return; }
        if (!alive || step != 0 || !fits) return;
        switch (plus) {
            case OFF -> { if (now - plusAt > 400_000_000L) { plus = Plus.LOOKING; plusAt = now; send(0x17, 4, 0xA6, 0, 0xFE, 0, 1); } }
            case LOOKING -> { if (now - plusAt > 700_000_000L) { plus = Plus.NONE; plusAt = now; } }
            case STARTING -> { if (now - plusAt > 2_500_000_000L) { plus = ++fell > 3 ? Plus.NONE : Plus.OFF; plusAt = now; send(0x15, 0); } }
            case NONE -> { if (now - plusAt > 6_000_000_000L) { plus = Plus.OFF; plusAt = now; } } // one may have been put on since
            case ON -> { if (now - turnedAt > 1_500_000_000L) { plus = ++fell > 3 ? Plus.NONE : Plus.OFF; plusAt = now; plugged = false; send(0x15, 0); } }
        }
    }
    private void sleep(long now) throws IOException { plus = Plus.OFF; plusAt = now + 600_000_000L; plugged = false; poke(0xF0, 0x55); wake = now + 350_000_000L; }
    private long wake;

    /** Six bytes from a MotionPlus: three speeds, each either fine or fast. */
    private void turn(byte[] r, int at, long now) {
        int a = u(r, at + 3), b = u(r, at + 4), c = u(r, at + 5);
        double[] v = {u(r, at) | (a & 0xFC) << 6, u(r, at + 1) | (b & 0xFC) << 6, u(r, at + 2) | (c & 0xFC) << 6};
        boolean[] fine = {(a & 2) != 0, (b & 2) != 0, (a & 1) != 0};
        double dt = turnedAt == 0 ? 0 : Math.min(.04, (now - turnedAt) / 1e9);
        turnedAt = now;
        for (int i = 0; i < 3; i++) v[i] -= zero[fine[i] ? 0 : 1][i];
        // lying still tells what zero really is. Once that's known, only a little at a time: somebody may be following something slow
        boolean still = fine[0] && fine[1] && fine[2];
        for (int i = 0; i < 3 && still; i++) { if (calm == 0) low[i] = high[i] = v[i]; low[i] = Math.min(low[i], v[i]); high[i] = Math.max(high[i], v[i]); if (high[i] - low[i] > (known ? 60 : 110) || Math.abs(v[i] - rest[i]) > (known ? 90 : 420)) still = false; }
        if (!still) { calm = 0; java.util.Arrays.fill(sum, 0); }
        else { calm++; for (int i = 0; i < 3; i++) sum[i] += v[i]; if (calm >= (known ? 100 : 40)) { for (int i = 0; i < 3; i++) { rest[i] = sum[i] / calm; sum[i] = 0; } calm = 0; known = true; } }
        double[] deg = new double[3];
        for (int i = 0; i < 3; i++) { double q = (v[i] - rest[i]) * unit[fine[i] ? 0 : 1][i]; deg[i] = Math.abs(q) < .35 ? 0 : q; }
        double cos = Math.cos(lean), sin = Math.sin(lean);
        synchronized (rest) { aimX += (deg[0] * cos - deg[2] * sin) * dt; aimY += (deg[0] * sin + deg[2] * cos) * dt; }
    }

    /** The numbers it was given in the factory: first those for fast turning, then those for slow. */
    private void numbers(byte[] r, int k) {
        double full = u(r, 18) * 6;
        for (int i = 0; i < 3; i++) {
            double z = (u(r, 6 + i * 2) << 8 | u(r, 7 + i * 2)) / 4.0, w = (u(r, 12 + i * 2) << 8 | u(r, 13 + i * 2)) / 4.0 - z;
            if (z > 5000 && z < 11400 && Math.abs(w) > 1500 && full >= 90 && full <= 3000) { zero[k][i] = z; unit[k][i] = full / w; }
        }
        calm = 0;
    }

    // ---------------------------------------------------------------- reading it

    private final Hid link;
    public final int slot;
    /** a battery from 0 to 100, or -1 while it hasn't said */
    public volatile int battery = -1;
    public volatile Ext ext = Ext.NONE;
    public volatile boolean open = true;
    /** has it said anything at all? */
    public volatile boolean alive;
    public volatile long heard = System.nanoTime();
    private final TreeSet<Integer> held = new TreeSet<>(), since = new TreeSet<>();
    private int step, tries, idle;
    private long modeAt, stepAt, swingAt, swingOff, tiltAt, askedAt;
    private volatile boolean wanted;
    private boolean plugged, shaking, tilted, rumble;
    private double cx = 128, cy = 128;
    private boolean centred;

    public Remote(Hid link, int slot) { this.link = link; this.slot = slot; }

    public Way way(String hold) {
        return switch (ext) { case NUNCHUK -> Way.NUNCHUK; case CLASSIC, PRO -> Way.CLASSIC; case GUITAR -> Way.GUITAR; case DRUMS -> Way.DRUMS; case TAIKO -> Way.TAIKO; default -> "upright".equals(hold) ? Way.UPRIGHT : Way.SIDEWAYS; };
    }
    /** What's down now, and everything that was pressed since the last time somebody asked, however short: a drum hit is over before the next picture. */
    public TreeSet<Integer> take() { synchronized (held) { TreeSet<Integer> all = new TreeSet<>(held); all.addAll(since); since.clear(); return all; } }

    /** Until it's gone. */
    public void run() {
        try {
            send(0x15, 0);
            while (open) {
                byte[] r = link.read(100);
                long now = System.nanoTime();
                if (r != null && r.length > 0) { idle = 0; heard = now; alive = true; take(r, now); }
                else if (now - heard > 3_000_000_000L) { // is it still there?
                    if (++idle > 4) throw new IOException("it doesn't answer");
                    heard = now - 2_000_000_000L;
                    send(0x15, 0);
                }
                later(now);
            }
        } catch (IOException | RuntimeException e) { lost = e.getMessage() == null ? e.toString() : e.getMessage(); }
        close();
    }
    public volatile String lost = "";
    public void close() { if (!open) return; open = false; synchronized (held) { held.clear(); } link.close(); }

    private synchronized void send(int kind, int... b) throws IOException {
        if (kind == 0x15) wanted = true;
        byte[] r = new byte[22];
        r[0] = (byte) kind;
        for (int i = 0; i < b.length; i++) r[i + 1] = (byte) b[i];
        if (rumble) r[1] |= 1; // every report says whether it buzzes
        link.write(r);
    }
    private void poke(int at, int v) throws IOException { send(0x16, 4, 0xA4, 0, at, 1, v); }
    /** Which of the four lights is on. */
    private void light() throws IOException { send(0x11, 0x10 << (slot & 3)); }
    public void buzz(int ms) {
        Thread t = new Thread(() -> { try { rumble = true; light(); Thread.sleep(ms); } catch (Exception e) { /* gone, or going */ } finally { rumble = false; try { if (open) light(); } catch (IOException e) { /* gone */ } } }, "Wii Remote buzz");
        t.setDaemon(true);
        t.start();
    }
    /** What it should keep telling us: buttons and movement, and the bytes of what's plugged in. */
    private int kind() { return ext == Ext.PRO ? 0x34 : ext == Ext.NONE && plus != Plus.ON ? 0x31 : 0x35; }
    private void mode() throws IOException { modeAt = System.nanoTime(); send(0x12, 4, kind()); }

    private void ask(int s, long now) throws IOException {
        step = s;
        stepAt = now;
        switch (s) {
            case 1 -> poke(0xF0, 0x55); // no encryption, please
            case 2 -> poke(0xFB, 0);
            case 3 -> send(0x17, 4, 0xA4, 0, 0xFA, 0, 6); // who are you?
            case 4 -> poke(0xFE, 1); // the plain format, for newer Classic Controllers
            default -> { }
        }
    }
    private void later(long now) throws IOException {
        if (wake != 0 && now > wake) { wake = 0; send(0x15, 0); }
        plus(now);
        if (step > 0 && now - stepAt > 350_000_000L) {
            if (++tries > 12) { step = 0; ext = Ext.UNKNOWN; mode(); } else ask(tries % 4 == 0 ? 1 : step, now);
        }
        if (alive && step == 0 && now - askedAt > 60_000_000_000L) { askedAt = now; send(0x15, 0); } // the battery, once a minute
        synchronized (held) { if (swingOff != 0 && now > swingOff) { swingOff = 0; held.remove(SWING + (slot & 3)); } }
    }

    private static int u(byte[] r, int i) { return i < r.length ? r[i] & 255 : 0; }
    private void take(byte[] r, long now) throws IOException {
        int kind = u(r, 0);
        if (kind < 0x20 || kind > 0x37 && kind != 0x3E && kind != 0x3F) return;
        // another program (Steam, Dolphin, Linux itself) may have told it something else
        if (kind >= 0x30 && kind != kind() && now - modeAt > 250_000_000L) mode();
        TreeSet<Integer> n = new TreeSet<>();
        if (ext != Ext.PRO) core(r, n);
        switch (kind) {
            case 0x20 -> { lx = ly = rx = ry = 0; // how it is: also comes by itself when something is plugged in or out, and then it waits to be told the mode again
                battery = Math.min(100, u(r, 6) * 100 / 200);
                boolean in = (u(r, 3) & 2) != 0;
                askedAt = now;
                if (plus == Plus.STARTING) { // it has just moved to the extension's address: ask who's there, but don't tell it to stop scrambling, that would put it to sleep
                    plugged = in; wanted = false; light(); mode(); put(n, null);
                    if (in) send(0x17, 4, 0xA4, 0, 0xFA, 0, 6);
                    return;
                }
                if (plus == Plus.ON && in) { wanted = false; light(); mode(); put(n, null); return; }
                if (plus == Plus.ON) { plus = Plus.OFF; plusAt = now; }
                if (!in) { ext = Ext.NONE; step = 0; } else if (!plugged || ext == Ext.UNKNOWN || ext == Ext.NONE || !wanted && step == 0) { ext = Ext.WAITING; tries = 0; centred = false; ask(1, now); }
                plugged = in;
                wanted = false;
                light();
                mode();
                put(n, null);
            }
            case 0x22 -> { if (u(r, 3) == 0x16 && step > 0) { if (u(r, 4) != 0) return; if (step == 1) ask(2, now); else if (step == 2) ask(3, now); else if (step == 4) { step = 0; ext = Ext.CLASSIC; mode(); } } }
            case 0x21 -> {
                if (plus == Plus.LOOKING && u(r, 4) == 0 && u(r, 5) == 0xFE) {
                    if ((u(r, 3) & 15) != 0) { plus = Plus.NONE; plusAt = now; return; }
                    through = ext == Ext.NUNCHUK ? 5 : 4; // 5 lets a Nunchuk's bytes through in between
                    plus = Plus.STARTING; plusAt = now;
                    poke6(0xF0, 0x55); poke6(0xFE, through);
                    return;
                }
                if (plus == Plus.STARTING && u(r, 4) == 0 && u(r, 5) == 0xFA && (u(r, 3) & 15) == 0) {
                    if (u(r, 11) == 5) { plus = Plus.ON; turnedAt = now; between = now; calm = 0; known = false; java.util.Arrays.fill(rest, 0); mode(); send(0x17, 4, 0xA4, 0, 0x20, 0, 32); }
                    return;
                }
                if (plus == Plus.ON && u(r, 4) == 0 && (u(r, 5) == 0x20 || u(r, 5) == 0x30)) { if (u(r, 3) == 0xF0) numbers(r, u(r, 5) == 0x20 ? 1 : 0); return; }
                if (step == 3 && u(r, 4) == 0 && u(r, 5) == 0xFA) { if ((u(r, 3) & 15) != 0) return; who(r, now); } }
            case 0x30 -> put(n, null);
            case 0x31 -> { move(r, now); put(n, null); }
            case 0x34 -> { more(r, 3, n); put(n, r); }
            case 0x35 -> {
                move(r, now);
                if (plus == Plus.ON) {
                    int c = u(r, 11);
                    boolean nothing = u(r, 6) == 0xFF && u(r, 7) == 0xFF && c == 0xFF;
                    if (!nothing && (c & 2) != 0) {
                        turn(r, 6, now);
                        // a Nunchuk was plugged in while it only spoke for itself: start over, and let it through this time
                        if (through == 4 && (u(r, 10) & 1) != 0) { if (now - between > 700_000_000L) sleep(now); } else between = now;
                        put(n, null);
                    } else if (!nothing && through == 5) { r = r.clone(); r[11] = (byte) (c >> 2 & 3 | 0xFC); more(r, 6, n); put(n, r); } else put(n, null);
                    return;
                }
                more(r, 6, n); put(n, r);
            }
            default -> { }
        }
    }
    private void who(byte[] r, long now) throws IOException {
        int a = u(r, 6), f = u(r, 10), t = u(r, 11);
        if (f == 0xFF && t == 0xFF) return; // not ready yet
        if (t == 1 && f != 1) { ask(4, now); return; }
        ext = f == 0 && t == 0 ? Ext.NUNCHUK : t == 1 ? Ext.CLASSIC : t == 3 && a == 0 ? Ext.GUITAR : t == 3 && a == 1 ? Ext.DRUMS : t == 0x11 ? Ext.TAIKO : t == 0x20 ? Ext.PRO : Ext.UNKNOWN;
        step = 0;
        mode();
    }
    private static void bit(TreeSet<Integer> s, int v, int mask, int code) { if ((v & mask) != 0) s.add(code); }
    private static void core(byte[] r, TreeSet<Integer> s) {
        int a = u(r, 1), b = u(r, 2);
        bit(s, a, 1, LEFT); bit(s, a, 2, RIGHT); bit(s, a, 4, DOWN); bit(s, a, 8, UP); bit(s, a, 16, PLUS);
        bit(s, b, 1, TWO); bit(s, b, 2, ONE); bit(s, b, 4, B); bit(s, b, 8, A); bit(s, b, 16, MINUS); bit(s, b, 128, HOME);
    }
    private static float f(double v) { return (float) Math.max(-1, Math.min(1, v)); }

    private void more(byte[] r, int at, TreeSet<Integer> s) {
        boolean nothing = true;
        for (int i = 0; i < 6; i++) if (u(r, at + i) != 0xFF) nothing = false;
        if (nothing) { synchronized (held) { for (int c : held) if (c >= C && c < SWING) s.add(c); } return; } // it skipped one: as before
        int e = ~u(r, at + 4) & 255, f = ~u(r, at + 5) & 255; // pressed is 0
        switch (ext) {
            case NUNCHUK -> {
                double x = u(r, at), y = u(r, at + 1);
                if (!centred) { centred = true; cx = x > 90 && x < 166 ? x : 128; cy = y > 90 && y < 166 ? y : 128; }
                lx = f((x - cx) / 90); ly = f((y - cy) / 90);
                bit(s, f, 1, Z); bit(s, f, 2, C);
            }
            case CLASSIC -> {
                int a = u(r, at), b = u(r, at + 1), c = u(r, at + 2);
                lx = f(((a & 63) - 32) / 24.0); ly = f(((b & 63) - 32) / 24.0);
                rx = f(((a >> 3 & 0x18 | b >> 5 & 6 | c >> 7) - 16) / 12.0); ry = f(((c & 31) - 16) / 12.0);
                bit(s, e, 128, CRIGHT); bit(s, e, 64, CDOWN); bit(s, e, 32, CL); bit(s, e, 16, CMINUS); bit(s, e, 8, CHOME); bit(s, e, 4, CPLUS); bit(s, e, 2, CR);
                bit(s, f, 128, CZL); bit(s, f, 64, CB); bit(s, f, 32, CY); bit(s, f, 16, CA); bit(s, f, 8, CX); bit(s, f, 4, CZR); bit(s, f, 2, CLEFT); bit(s, f, 1, CUP);
            }
            case PRO -> {
                double[] v = new double[4];
                for (int i = 0; i < 4; i++) v[i] = ((u(r, at + i * 2) | u(r, at + i * 2 + 1) << 8) - 2048) / 1100.0;
                lx = f(v[0]); rx = f(v[1]); ly = f(v[2]); ry = f(v[3]);
                e = ~u(r, at + 8) & 255; f = ~u(r, at + 9) & 255;
                bit(s, e, 128, CRIGHT); bit(s, e, 64, CDOWN); bit(s, e, 32, CL); bit(s, e, 16, CMINUS); bit(s, e, 8, CHOME); bit(s, e, 4, CPLUS); bit(s, e, 2, CR);
                bit(s, f, 128, CZL); bit(s, f, 64, CB); bit(s, f, 32, CY); bit(s, f, 16, CA); bit(s, f, 8, CX); bit(s, f, 4, CZR); bit(s, f, 2, CLEFT); bit(s, f, 1, CUP);
            }
            case GUITAR -> {
                lx = f(((u(r, at) & 63) - 32) / 24.0); ly = f(((u(r, at + 1) & 63) - 32) / 24.0);
                bit(s, e, 64, STRUM_DOWN); bit(s, e, 16, MINUS); bit(s, e, 4, PLUS);
                bit(s, f, 128, ORANGE); bit(s, f, 64, RED); bit(s, f, 32, BLUE); bit(s, f, 16, GREEN); bit(s, f, 8, YELLOW); bit(s, f, 1, STRUM_UP);
                if ((u(r, at + 3) & 31) > 24) s.add(WHAMMY);
                if (tilted) s.add(TILT);
            }
            case DRUMS -> {
                bit(s, e, 16, MINUS); bit(s, e, 4, PLUS);
                bit(s, f, 128, DORANGE); bit(s, f, 64, DRED); bit(s, f, 32, DYELLOW); bit(s, f, 16, DGREEN); bit(s, f, 8, DBLUE); bit(s, f, 4, BASS);
            }
            case TAIKO -> { bit(s, f, 64, DON_L); bit(s, f, 32, RIM_L); bit(s, f, 16, DON_R); bit(s, f, 8, RIM_R); }
            default -> { }
        }
    }
    /** Swinging it is a button too: once for every knock, until it has calmed down. */
    private void move(byte[] r, long now) {
        double x = (u(r, 3) - 128) / 26.0, y = (u(r, 4) - 128) / 26.0, z = (u(r, 5) - 128) / 26.0, g = Math.sqrt(x * x + y * y + z * z);
        if (u(r, 3) == 0 && u(r, 4) == 0 && u(r, 5) == 0 || u(r, 3) == 255 && u(r, 4) == 255 && u(r, 5) == 255) return;
        if (g > 2.7 && !shaking && now - swingAt > 130_000_000L) { shaking = true; swingAt = now; swingOff = now + 90_000_000L; }
        else if (g < 1.7) shaking = false;
        if (g > .7 && g < 1.35) { // gravity tells how it's rolled and tilted
            double roll = Math.atan2(-x, z), d = roll - lean;
            if (Math.hypot(x, z) > .35) lean += Math.atan2(Math.sin(d), Math.cos(d)) * .12;
            tiltX += (Math.toDegrees(-Math.atan2(-x, Math.max(.2, z))) - tiltX) * .22; tiltY += (Math.toDegrees(Math.atan2(-y, Math.hypot(x, z))) - tiltY) * .22;
        }
        // a guitar held up: the remote inside stands on end
        if (Math.abs(y) > .78 && g < 1.5) { if (tiltAt == 0) tiltAt = now; tilted = now - tiltAt > 120_000_000L; } else if (Math.abs(y) < .6) { tiltAt = 0; tilted = false; }
    }
    /** r = the report with something plugged in, or null when this one doesn't say anything about that. */
    private void put(TreeSet<Integer> n, byte[] r) {
        synchronized (held) {
            if (r == null && ext != Ext.NONE) for (int c : held) if (c >= C && c < SWING || c == TILT || (ext == Ext.GUITAR || ext == Ext.DRUMS) && (c == PLUS || c == MINUS)) n.add(c);
            if (swingOff != 0) n.add(SWING + (slot & 3));
            for (int c : n) if (!held.contains(c)) since.add(c);
            held.clear();
            held.addAll(n);
        }
    }
}
