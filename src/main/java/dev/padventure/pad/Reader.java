package dev.padventure.pad;

import java.io.IOException;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.CopyOnWriteArrayList;

/** Keeps talking to one device until it's gone. What it reads shows up as pads: an adapter can have four of them. */
public abstract class Reader implements Runnable {
    public final List<Pad> pads = new CopyOnWriteArrayList<>();
    public volatile boolean open = true;
    public volatile String lost = "";
    protected final Hid link; protected final String id;
    protected Reader(Hid link, String id) { this.link = link; this.id = id; }
    protected abstract void hello() throws IOException;
    protected abstract void take(byte[] r, long now) throws IOException;
    /** between reports */
    protected void later(long now) throws IOException {}
    /** how long it may say nothing, in ms */
    protected int patience() { return 6000; }
    @Override public void run() {
        long heard = System.nanoTime();
        try {
            hello();
            while (open) { byte[] r = link.read(100); long now = System.nanoTime(); if (r != null && r.length > 0) { heard = now; take(r, now); } else if (now - heard > patience() * 1_000_000L) throw new IOException("it doesn't answer"); later(now); }
        } catch (IOException | RuntimeException e) { lost = String.valueOf(e.getMessage()); }
        close();
    }
    public void close() { open = false; pads.clear(); link.close(); }
    protected static int u(byte[] r, int i) { return i < r.length ? r[i] & 255 : 0; }
    protected static int s16(byte[] r, int i) { return (short) (u(r, i) | u(r, i + 1) << 8); }
    protected static void bit(TreeSet<Integer> s, int v, int mask, int code) { if ((v & mask) != 0) s.add(code); }

    /** The right one for a device, or null when it needs none. */
    public static Reader of(Hid link, Hid.Found f, int slot, boolean windows) {
        String id = String.format("%04x:%04x", f.vendor(), f.product()) + "#" + slot;
        if (f.vendor() == 0x057E) return switch (f.product()) { case 0x0306, 0x0330 -> new WiiPad(link, id, slot); case 0x2006, 0x2007, 0x2009, 0x200E, 0x2017, 0x2019, 0x201E -> new SwitchPad(link, id, f.product(), slot); case 0x0337 -> new CubeAdapter(link, id); default -> null; };
        if (windows && f.vendor() == 0x054C && f.product() == 0x0268) return new Dual3(link, id);
        if (windows && f.vendor() == 0x28DE && (f.product() == 0x1102 || f.product() == 0x1142)) return new SteamPad(link, id);
        return null;
    }
    public static boolean wants(int vendor, int product, boolean windows) {
        return vendor == 0x057E && (product == 0x0306 || product == 0x0330 || product == 0x2006 || product == 0x2007 || product == 0x2009 || product == 0x200E || product == 0x2017 || product == 0x2019 || product == 0x201E || product == 0x0337)
            || windows && (vendor == 0x054C && product == 0x0268 || vendor == 0x28DE && (product == 0x1102 || product == 0x1142));
    }
}
