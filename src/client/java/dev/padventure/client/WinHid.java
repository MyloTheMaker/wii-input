package dev.padventure.client;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;
import dev.padventure.pad.Hid;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Controllers on Windows without anybody's driver in between, and pairing Wii Remotes. The "PIN" one wants isn't something you can type: it's the six bytes of this computer's own Bluetooth address. So
 * the usual window can't pair it for good, but a program can hand Windows those bytes, and that's what this does.
 */
public final class WinHid {
    public interface Kernel extends StdCallLibrary {
        Pointer CreateFileW(WString name, int access, int share, Pointer security, int how, int flags, Pointer template);
        boolean ReadFile(Pointer h, Pointer buf, int n, Pointer read, Pointer overlapped);
        boolean WriteFile(Pointer h, Pointer buf, int n, Pointer written, Pointer overlapped);
        boolean GetOverlappedResult(Pointer h, Pointer overlapped, IntByReference n, boolean wait);
        boolean CancelIoEx(Pointer h, Pointer overlapped);
        Pointer CreateEventW(Pointer security, boolean manual, boolean on, Pointer name);
        boolean ResetEvent(Pointer e);
        int WaitForSingleObject(Pointer h, int ms);
        boolean CloseHandle(Pointer h);
    }
    public interface Config32 extends StdCallLibrary {
        int CM_Get_Device_Interface_List_SizeW(IntByReference len, Pointer guid, Pointer id, int flags);
        int CM_Get_Device_Interface_ListW(Pointer guid, Pointer id, Pointer out, int len, int flags);
    }
    public interface HidDll extends StdCallLibrary {
        boolean HidD_GetPreparsedData(Pointer h, PointerByReference data);
        boolean HidD_FreePreparsedData(Pointer data);
        int HidP_GetCaps(Pointer data, Pointer caps);
        boolean HidD_SetFeature(Pointer h, Pointer buf, int len);
    }
    private static HidDll hd;
    public interface Bluetooth extends StdCallLibrary {
        Pointer BluetoothFindFirstRadio(Pointer params, PointerByReference radio);
        boolean BluetoothFindNextRadio(Pointer find, PointerByReference radio);
        boolean BluetoothFindRadioClose(Pointer find);
        int BluetoothGetRadioInfo(Pointer radio, Pointer info);
        Pointer BluetoothFindFirstDevice(Pointer params, Pointer info);
        boolean BluetoothFindNextDevice(Pointer find, Pointer info);
        boolean BluetoothFindDeviceClose(Pointer find);
        int BluetoothAuthenticateDevice(Pointer window, Pointer radio, Pointer info, Pointer key, int len);
        int BluetoothEnumerateInstalledServices(Pointer radio, Pointer info, IntByReference n, Pointer guids);
        int BluetoothSetServiceState(Pointer radio, Pointer info, Pointer guid, int flags);
        int BluetoothRemoveDevice(Pointer address);
        int BluetoothGetDeviceInfo(Pointer radio, Pointer info);
    }
    /** for the log file */
    static Consumer<String> log = s -> { };
    private static Kernel k;
    private static Config32 cfg;
    private static Bluetooth bt;
    private static synchronized void load() {
        if (k == null) k = Native.load("kernel32", Kernel.class);
        if (hd == null) hd = Native.load("hid", HidDll.class);
        if (cfg == null) cfg = Native.load("cfgmgr32", Config32.class);
    }
    /** null when this Windows has no Bluetooth at all */
    private static synchronized Bluetooth blue() {
        if (bt == null) try { bt = Native.load(System.getenv("SystemRoot") + "\\System32\\bthprops.cpl", Bluetooth.class); } catch (UnsatisfiedLinkError e) { return null; }
        return bt;
    }
    private static Pointer guid(int a, int b, int c, int... d) { Memory m = new Memory(16); m.setInt(0, a); m.setShort(4, (short) b); m.setShort(6, (short) c); for (int i = 0; i < 8; i++) m.setByte(8 + i, (byte) d[i]); return m; }

    // ---------------------------------------------------------------- finding and reading them

    /** All HID devices Windows knows, connected or not. USB adapters that pass real Wii Remotes on (like the DolphinBar) look like remotes. */
    static List<Hid.Found> found() {
        load();
        List<Hid.Found> out = new ArrayList<>();
        Pointer hid = guid(0x4D1E55B2, 0xF16F, 0x11CF, 0x88, 0xCB, 0, 0x11, 0x11, 0, 0, 0x30);
        IntByReference n = new IntByReference();
        if (cfg.CM_Get_Device_Interface_List_SizeW(n, hid, null, 0) != 0 || n.getValue() < 2) return out;
        Memory m = new Memory(n.getValue() * 2L + 64);
        m.clear();
        if (cfg.CM_Get_Device_Interface_ListW(hid, null, m, n.getValue() + 16, 0) != 0) return out;
        for (long at = 0; at < n.getValue() * 2L; ) { String s = m.getWideString(at); if (s.isEmpty()) break; Hid.Found f = parse(s); if (f != null) out.add(f); at += (s.length() + 1) * 2L; }
        return out;
    }
    private static final java.util.regex.Pattern ID = java.util.regex.Pattern.compile("vid([_&])(?:[0-9a-f]{4}(?=[0-9a-f]{4}))?([0-9a-f]{4}).*?pid[_&]([0-9a-f]{4})");
    /** Cables say vid_057e, Bluetooth says vid&0002057e. */
    static Hid.Found parse(String path) { var m = ID.matcher(path.toLowerCase(java.util.Locale.ROOT)); return m.find() ? new Hid.Found(path, Integer.parseInt(m.group(2), 16), Integer.parseInt(m.group(3), 16), m.group(1).equals("_")) : null; }

    static Hid open(Hid.Found f) throws IOException { load(); return Line.of(f.path(), f.usb()); }

    /** One of them. Reading and writing have to go on at the same time, so neither may wait for the other ("overlapped", in Windows' words). */
    private static final class Line implements Hid {
        private int inLen = 22, outLen = 22; private boolean usb;
        private Pointer h;
        private final Memory in = new Memory(1024), out = new Memory(1024), ir = new Memory(Native.POINTER_SIZE * 4L), iw = new Memory(Native.POINTER_SIZE * 4L);
        private final Pointer er, ew;
        private boolean waiting;
        private final IntByReference n = new IntByReference(), w = new IntByReference();

        static Line of(String path, boolean usb) throws IOException {
            Pointer p = k.CreateFileW(new WString(path), 0xC0000000, 3, null, 3, 0x40000000, null);
            if (p == null || Pointer.nativeValue(p) == -1) throw new IOException("Windows error " + Native.getLastError());
            Line l = new Line(p); l.usb = usb; return l;
        }
        /** how long its reports are: Windows wants every one at full length */
        private void lengths() {
            PointerByReference d = new PointerByReference();
            if (!hd.HidD_GetPreparsedData(h, d)) return;
            Memory c = new Memory(128); c.clear();
            if (hd.HidP_GetCaps(d.getValue(), c) == 0x00110000) { inLen = Math.max(1, Math.min(1024, c.getShort(4) & 0xFFFF)); outLen = Math.min(1024, c.getShort(6) & 0xFFFF); }
            hd.HidD_FreePreparsedData(d.getValue());
        }
        @Override public boolean usb() { return usb; }
        @Override public void feature(byte[] b) throws IOException { synchronized (out) { if (h == null) throw new IOException("closed"); Memory m = new Memory(b.length); m.write(0, b, 0, b.length); if (!hd.HidD_SetFeature(h, m, b.length)) throw new IOException("Windows error " + Native.getLastError()); } }
        Line(Pointer p) {
            h = p;
            lengths();
            er = k.CreateEventW(null, true, false, null);
            ew = k.CreateEventW(null, true, false, null);
        }
        private static void fresh(Memory o, Pointer e) { k.ResetEvent(e); o.clear(); o.setPointer(Native.POINTER_SIZE * 3L, e); }
        @Override public byte[] read(int ms) throws IOException {
            synchronized (in) {
                if (h == null) throw new IOException("closed");
                if (!waiting) {
                    fresh(ir, er);
                    if (!k.ReadFile(h, in, inLen, null, ir)) { int e = Native.getLastError(); if (e != 997) throw new IOException("Windows error " + e); }
                    waiting = true;
                }
                if (k.WaitForSingleObject(er, ms) != 0) return null;
                waiting = false;
                if (!k.GetOverlappedResult(h, ir, n, false)) throw new IOException("Windows error " + Native.getLastError());
                return in.getByteArray(0, Math.min(inLen, n.getValue()));
            }
        }
        @Override public void write(byte[] b) throws IOException {
            synchronized (out) {
                Pointer to = h;
                if (to == null) throw new IOException("closed");
                int len = Math.max(1, outLen); out.clear(Math.max(len, b.length)); out.write(0, b, 0, Math.min(len, b.length));
                fresh(iw, ew);
                if (!k.WriteFile(to, out, len, null, iw)) { int e = Native.getLastError(); if (e != 997) throw new IOException("Windows error " + e); }
                if (k.WaitForSingleObject(ew, 1000) != 0) { k.CancelIoEx(to, iw); k.GetOverlappedResult(to, iw, w, true); throw new IOException("it doesn't take anything"); }
                if (!k.GetOverlappedResult(to, iw, w, false)) throw new IOException("Windows error " + Native.getLastError());
            }
        }
        @Override public void close() {
            synchronized (in) { synchronized (out) {
                if (h == null) return;
                // whatever is still under way has to end before its memory goes
                if (waiting) { k.CancelIoEx(h, ir); k.GetOverlappedResult(h, ir, n, true); waiting = false; }
                k.CloseHandle(h); k.CloseHandle(er); k.CloseHandle(ew);
                h = null;
            } }
        }
    }

    // ---------------------------------------------------------------- connecting

    private static final int INFO = 560;
    private static boolean remote(Pointer info) {
        String name = info.getWideString(64);
        int kind = info.getInt(16);
        return name.startsWith("Nintendo RVL-") || name.isEmpty() && (kind == 0x002504 || kind == 0x000508);
    }
    private interface Each { void see(Pointer info); }
    /** Everything near or remembered. seconds > 0 also looks for new ones, that long. */
    private static void devices(Pointer radio, int seconds, Each f) {
        Memory p = new Memory(40), i = new Memory(INFO);
        p.clear(); i.clear();
        p.setInt(0, 40);
        for (int a = 4; a <= 16; a += 4) p.setInt(a, 1); // known, remembered, new, connected
        p.setInt(20, seconds > 0 ? 1 : 0);
        p.setByte(24, (byte) Math.min(48, Math.ceil(seconds / 1.28)));
        p.setPointer(32, radio);
        i.setInt(0, INFO);
        Pointer find = bt.BluetoothFindFirstDevice(p, i);
        if (find == null) return;
        try { do { Memory one = new Memory(INFO); one.write(0, i.getByteArray(0, INFO), 0, INFO); f.see(one); i.clear(); i.setInt(0, INFO); } while (bt.BluetoothFindNextDevice(find, i)); } finally { bt.BluetoothFindDeviceClose(find); }
    }
    private static List<Pointer> radios() {
        List<Pointer> l = new ArrayList<>();
        if (blue() == null) return l;
        Memory p = new Memory(4);
        p.setInt(0, 4);
        PointerByReference r = new PointerByReference();
        Pointer find = bt.BluetoothFindFirstRadio(p, r);
        if (find == null) return l;
        do l.add(r.getValue()); while (bt.BluetoothFindNextRadio(find, r));
        bt.BluetoothFindRadioClose(find);
        return l;
    }
    /** Is there Bluetooth, and is it on? */
    public static boolean bluetooth() { load(); List<Pointer> l = radios(); l.forEach(k::CloseHandle); return !l.isEmpty(); }

    /** Looks for remotes whose red SYNC button was pressed and pairs them. Gives back how many it could. say = what's going on, for people. */
    public static int connect(int seconds, BooleanSupplier go, Consumer<String> say) {
        load();
        List<Pointer> radios = radios();
        if (radios.isEmpty()) { say.accept("Windows has no Bluetooth here, or it's turned off"); return 0; }
        int[] made = {0};
        java.util.Map<Long, Integer> tried = new java.util.HashMap<>();
        Pointer hid = guid(0x00001124, 0, 0x1000, 0x80, 0, 0, 0x80, 0x5F, 0x9B, 0x34, 0xFB);
        try {
            // half-made pairings from trying it with the PIN window stand in the way
            for (Pointer r : radios) devices(r, 0, i -> { if (remote(i) && i.getInt(24) != 0 && i.getInt(20) == 0 && i.getInt(28) == 0) bt.BluetoothRemoveDevice(i.share(8)); });
            long end = System.nanoTime() + seconds * 1_000_000_000L;
            while (go.getAsBoolean() && made[0] == 0 && System.nanoTime() < end) for (Pointer r : radios) {
                Memory ri = new Memory(520);
                ri.clear();
                ri.setInt(0, 520);
                if (bt.BluetoothGetRadioInfo(r, ri) != 0) continue;
                byte[] mine = ri.getByteArray(8, 6);
                devices(r, 3, i -> {
                    if (!remote(i) || made[0] > 0 || !go.getAsBoolean()) return;
                    long who = i.getLong(8);
                    if (i.getInt(20) != 0 && i.getInt(28) != 0 && ready(r, i, hid)) { if (tried.containsKey(who)) { made[0]++; say.accept("Paired. Press a button on it..."); } return; } // it's there and working
                    if (i.getInt(20) == 0 && i.getInt(28) != 0) { // Windows knows it from before, but it isn't answering
                        // it may just be another one that's off. If nothing else turns up, the old pairing is what's in the way
                        if (tried.merge(who, 1, Integer::sum) >= 3) { bt.BluetoothRemoveDevice(i.share(8)); say.accept("Cleared an old pairing. Press SYNC once more"); }
                        return;
                    }
                    say.accept("Found one! Pairing...");
                    int no = 0;
                    if (i.getInt(28) == 0) no = pair(r, i, mine);
                    bt.BluetoothGetDeviceInfo(r, i); // what Windows thinks of it now: the next call wants to know
                    int e = enable(r, i, hid);
                    if (e == 0) { made[0]++; say.accept("Paired. Windows is setting it up..."); return; }
                    log.accept("Wii Remote: pairing said " + no + ", connecting said " + e + ", connected " + i.getInt(20) + " remembered " + i.getInt(24) + " paired " + i.getInt(28));
                    // what's left of a try that went wrong stands in the way of the next one
                    if (tried.merge(who, 1, Integer::sum) % 2 == 0) bt.BluetoothRemoveDevice(i.share(8));
                    say.accept("Windows didn't take it (error " + (no != 0 ? no + ", " : "") + e + "). Still trying: press SYNC once more");
                });
            }
        } finally { radios.forEach(k::CloseHandle); }
        return made[0];
    }
    /** Does Windows use it as a controller already? */
    private static boolean ready(Pointer radio, Pointer info, Pointer hid) {
        IntByReference n = new IntByReference(32);
        Memory all = new Memory(32 * 16);
        all.clear();
        if (bt.BluetoothEnumerateInstalledServices(radio, info, n, all) != 0) return false;
        byte[] want = hid.getByteArray(0, 16);
        for (int a = 0; a < Math.min(32, n.getValue()); a++) if (java.util.Arrays.equals(want, all.getByteArray(a * 16L, 16))) return true;
        return false;
    }
    /** Tells Windows to use it as a controller. "Error 87" can mean that it does already, or that it has to be switched off first. */
    private static int enable(Pointer radio, Pointer info, Pointer hid) {
        int e = 0;
        for (int go = 0; go < 3; go++) {
            e = bt.BluetoothSetServiceState(radio, info, hid, 1);
            if (e == 0 || info.getInt(28) != 0 && ready(radio, info, hid)) return 0;
            try { Thread.sleep(250); } catch (InterruptedException x) { return e; }
            if (go > 0) bt.BluetoothSetServiceState(radio, info, hid, 0);
            bt.BluetoothGetDeviceInfo(radio, info);
        }
        return e;
    }
    @SuppressWarnings("deprecation")
    private static int pair(Pointer radio, Pointer info, byte[] mine) {
        Memory key = new Memory(14);
        key.clear();
        for (int i = 0; i < 6; i++) key.setShort(i * 2L, (short) (mine[i] & 255)); // already back to front, the way the remote wants it
        int e = bt.BluetoothAuthenticateDevice(null, radio, info, key, 6);
        // asking what it can do is what makes the remote remember this computer
        if (e == 0) bt.BluetoothEnumerateInstalledServices(radio, info, new IntByReference(0), null);
        return e;
    }
    /** Makes Windows forget every Wii Remote, to start over. */
    public static int forget() {
        load();
        int[] n = {0};
        List<Pointer> radios = radios();
        for (Pointer r : radios) { devices(r, 0, i -> { if (remote(i) && i.getInt(24) != 0 && bt.BluetoothRemoveDevice(i.share(8)) == 0) n[0]++; }); k.CloseHandle(r); }
        return n[0];
    }

    private WinHid() {}
}
