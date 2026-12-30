package dev.padventure.tools;

import dev.padventure.game.Ctl;
import dev.padventure.pad.*;
import java.util.ArrayDeque;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

/** Made-up controllers that answer the way the real ones are documented to, so the reading of them can be checked without any. */
public final class PadTests {
    static int bad;
    static void is(String what, Object got, Object want) { boolean ok = String.valueOf(got).equals(String.valueOf(want)); if (!ok) bad++; System.out.println((ok ? "ok    " : "WRONG ") + what + (ok ? "" : ": " + got + " instead of " + want)); }
    static class Fake implements Hid {
        final LinkedBlockingQueue<byte[]> in = new LinkedBlockingQueue<>(); final List<byte[]> out = new java.util.concurrent.CopyOnWriteArrayList<>(); BiConsumer<Fake, byte[]> on = (f, b) -> {}; boolean closed;
        public byte[] read(int ms) throws java.io.IOException { if (closed) throw new java.io.IOException("closed"); try { return in.poll(ms, TimeUnit.MILLISECONDS); } catch (InterruptedException e) { return null; } }
        public void write(byte[] b) { out.add(b.clone()); on.accept(this, b); } public void feature(byte[] b) { out.add(b.clone()); on.accept(this, b); } public void close() { closed = true; }
        void say(int... b) { byte[] r = new byte[b.length]; for (int i = 0; i < b.length; i++) r[i] = (byte) b[i]; in.add(r); }
    }
    static Reader run(Fake f, int v, int p) { Reader r = Reader.of(f, new Hid.Found("x", v, p, false), 0, true); Thread t = new Thread(r); t.setDaemon(true); t.start(); return r; }
    static Pad pad(Reader r) throws Exception { for (int i = 0; i < 200 && r.pads.isEmpty(); i++) Thread.sleep(10); if (r.pads.isEmpty()) throw new IllegalStateException("nothing showed up"); return r.pads.get(0); }
    static TreeSet<Integer> after(Pad p) throws Exception { Thread.sleep(60); return p.take(); }

    static int[] sw(int right, int shared, int left, int lx, int ly, int rx, int ry) { int[] b = new int[49]; b[0] = 0x30; b[2] = 0x8E; b[3] = right; b[4] = shared; b[5] = left; b[6] = lx & 255; b[7] = lx >> 8 | (ly & 15) << 4; b[8] = ly >> 4; b[9] = rx & 255; b[10] = rx >> 8 | (ry & 15) << 4; b[11] = ry >> 4; b[18] = 0x10; return b; }
    public static void main(String[] a) throws Exception {
        // ---------------- Wii Remote, sideways, then with a Nunchuk
        Fake w = new Fake(); boolean[] chuk = {false};
        w.on = (f, b) -> { switch (b[0]) { case 0x15 -> f.say(0x20, 0, 0, chuk[0] ? 2 : 0, 0, 0, 180); case 0x16 -> f.say(0x22, 0, 0, 0x16, 0); case 0x17 -> f.say(0x21, 0, 0, 0x50, 0, 0xFA, 0, 0, 0xA4, 0x20, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0); default -> { } } };
        Reader r = run(w, 0x057E, 0x0306); w.say(0x31, 0, 0, 128, 128, 154); Pad p = pad(r); Thread.sleep(300);
        w.say(0x31, 0x08, 0x01, 128, 128, 154); is("Wii sideways: up is left, 2 jumps", after(p), "[" + Btn.SOUTH + ", " + Btn.LEFT + "]"); is("Wii layout", p.layout, Layout.WII); is("Wii battery", p.battery, 90);
        w.say(0x31, 0, 0, 255 - 1, 128, 154); w.say(0x31, 0, 0, 128, 128, 154); is("Wii shake", after(p).contains(Btn.SHAKE), true);
        chuk[0] = true; w.say(0x20, 0, 0, 2, 0, 0, 180); Thread.sleep(500); w.say(0x35, 0, 0, 128, 128, 154, 128, 128, 128, 128, 128, 3); Thread.sleep(50); w.say(0x35, 0, 8, 128, 128, 154, 218, 128, 128, 128, 128, 2);
        is("Nunchuk: Z and A", after(p), "[" + Btn.SOUTH + ", " + Btn.WEST + "]"); is("Nunchuk layout", p.layout, Layout.NUNCHUK); is("Nunchuk stick", p.lx > .9f, true); r.close();
        // ---------------- Joy-Cons and the Pro Controller
        Fake s = new Fake(); r = run(s, 0x057E, 0x2006); s.say(sw(0, 0, 0, 2048, 2048, 0, 0)); p = pad(r); Thread.sleep(500); is("Joy-Con is asked for everything", s.out.stream().anyMatch(b -> b[0] == 1 && b[10] == 3 && b[11] == 0x30), true);
        s.say(sw(0, 0, 0x08, 2048, 3398, 0, 0)); is("Joy-Con (L) sideways: left button jumps", after(p), "[" + Btn.SOUTH + "]"); is("Joy-Con (L) stick up is left", Math.round(p.lx) + "," + Math.round(p.ly), "-1,0"); r.close();
        s = new Fake(); r = run(s, 0x057E, 0x2007); s.say(sw(0x08, 2, 0, 0, 0, 2048, 3398)); p = pad(r); is("Joy-Con (R) sideways: A jumps, plus pauses", after(p), "[" + Btn.SOUTH + ", " + Btn.START + "]"); is("Joy-Con (R) stick up is right", Math.round(p.lx) + "," + Math.round(p.ly), "1,0"); r.close();
        s = new Fake(); r = run(s, 0x057E, 0x2009); s.say(sw(0x84, 1, 0x06, 698, 2048, 2048, 2048)); p = pad(r); is("Switch Pro", after(p), "[0, 6, 11, 12, 16]"); is("Switch Pro stick", Math.round(p.lx), -1); is("Switch battery", p.battery, 100); r.close();
        // ---------------- GameCube adapter: a controller in port 1, bongos in port 3
        Fake g = new Fake(); r = run(g, 0x057E, 0x0337); int[] c = new int[37]; c[0] = 0x21; for (int i : new int[]{0, 2}) { c[1 + i * 9] = 0x10; for (int k = 0; k < 4; k++) c[4 + i * 9 + k] = 128; c[8 + i * 9] = c[9 + i * 9] = 30; }
        g.say(c); pad(r); Thread.sleep(50); is("GameCube adapter is woken up", g.out.get(0)[0], 0x13); is("GameCube ports", r.pads.size(), 2);
        c = c.clone(); c[2] = 1 | 32; c[3] = 2; c[4] = 213; g.say(c); p = r.pads.get(0); is("GameCube: A, right, Z", after(p), "[0, 5, 12]"); is("GameCube stick reaches the edge", p.lx, 1f);
        CubeAdapter.bongos = 4; c = c.clone(); c[20] = 1 | 2; g.say(c); is("Bongos: both at once", after(r.pads.get(1)).contains(Btn.SOUTH), true); is("Bongos layout", r.pads.get(1).layout, Layout.BONGOS); r.close();
        // ---------------- PlayStation 3 and Steam
        Fake d = new Fake(); r = run(d, 0x054C, 0x0268); int[] q = new int[49]; q[0] = 1; q[2] = 0x20; q[3] = 0x40; q[6] = 250; q[7] = 128; q[8] = q[9] = 128; d.say(q); p = pad(r); is("PS3 is woken up", d.out.get(0)[0] & 255, 0xF4); is("PS3: cross, right", after(p), "[0, 12]"); r.close();
        Fake t = new Fake(); r = run(t, 0x28DE, 0x1102); q = new int[65]; q[1] = 1; q[3] = 1; q[4] = 0x3C; q[9] = 0x80; q[10] = 0x40; q[18] = 0x7F; q[17] = 0xFF; t.say(q); p = pad(r); is("Steam: A, start", after(p), "[0, 7]"); is("Steam stick", p.lx, 1f); r.close();
        // ---------------- who does what
        Pads all = new Pads(); Pad one = new Pad("a", Layout.WII, ""), two = new Pad("b", Layout.GENERIC, "Some pad"); one.set(new TreeSet<>(List.of(Btn.SOUTH)), 0, 0, 0, 0); all.look(List.of(one, two)); is("Nobody seated: anything plays", all.ctl[0].hit(Ctl.JUMP), true); is("prompt", all.prompt(0), "2");
        all.set(two, 0, Btn.RAW + 9); is("Taking a button away from another", all.map(two)[1].length + "," + all.map(two)[0][0], "2,109"); var j = all.json(); Pads again = new Pads(); again.read(dev.padventure.game.J.map(dev.padventure.game.J.read(dev.padventure.game.J.write(j)))); is("Settings come back", again.map(two)[0][0], 109);
        all.seat[0] = "a"; all.seat[1] = "b"; two.set(new TreeSet<>(List.of(Btn.RAW + 9)), 0, 0, 0, 0); one.set(new TreeSet<>(), .6f, 0, 0, 0); all.look(List.of(one, two)); is("Second player", all.ctl[1].hit(Ctl.JUMP) + "," + all.ctl[0].has(Ctl.JUMP) + "," + all.ctl[0].has(Ctl.RIGHT), "true,false,true");
        if (bad > 0) { System.out.println(bad + " wrong"); System.exit(1); }
        System.exit(0);
    }
}
