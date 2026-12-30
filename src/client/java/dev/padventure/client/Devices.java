package dev.padventure.client;

import dev.padventure.Padventure;
import dev.padventure.pad.Btn;
import dev.padventure.pad.Hid;
import dev.padventure.pad.Layout;
import dev.padventure.pad.Pad;
import dev.padventure.pad.Pads;
import dev.padventure.pad.Reader;
import dev.padventure.pad.SwitchPad;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

/** Finds everything with buttons: the keyboard, what GLFW can read, and what has to be read directly. */
final class Devices {
    private static final String OS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
    static final boolean WINDOWS = OS.contains("win"), LINUX = OS.contains("linux");
    private final Pads pads; private final Pad keys = new Pad("keys", Layout.KEYS, "Keyboard"), keys2 = new Pad("keys2", Layout.KEYS2, "Keyboard, right side"), pair = new Pad("joycons", Layout.JOYCONS, "Joy-Con pair");
    private final Map<String, Pad> known = new HashMap<>(); private final Map<String, float[]> rest = new HashMap<>(), most = new HashMap<>();
    /** by where they are */
    private final Map<String, Reader> readers = new ConcurrentHashMap<>(); private final Map<String, Hid.Found> what = new ConcurrentHashMap<>(); private final Map<String, Long> later = new ConcurrentHashMap<>();
    private volatile Thread finder; private volatile boolean broken, denied, pairing; private volatile String said = "";
    Devices(Pads p) { pads = p; }

    // ---------------------------------------------------------------- every moment
    List<Pad> poll() {
        List<Pad> l = new ArrayList<>(); keyboard();
        List<SwitchPad> left = new ArrayList<>(), right = new ArrayList<>(); TreeSet<Integer> ours = new TreeSet<>();
        for (var e : readers.entrySet()) { Reader r = e.getValue(); if (r.pads.isEmpty()) continue; Hid.Found f = what.get(e.getKey()); if (f != null) ours.add(f.vendor() << 16 | f.product()); if (r instanceof SwitchPad s && SwitchPad.together && (s.left() || s.right())) { (s.left() ? left : right).add(s); continue; } l.addAll(r.pads); }
        if (!left.isEmpty() && !right.isEmpty()) { SwitchPad.join(pair, left.remove(0), right.remove(0)); l.add(pair); }
        for (SwitchPad s : left) l.addAll(s.pads); for (SwitchPad s : right) l.addAll(s.pads);
        l.sort((a, b) -> a.id.compareTo(b.id));
        Map<String, Integer> same = new HashMap<>();
        for (int j = 0; j <= GLFW.GLFW_JOYSTICK_LAST; j++) {
            if (!GLFW.glfwJoystickPresent(j)) continue;
            String guid = String.valueOf(GLFW.glfwGetJoystickGUID(j)), n = GLFW.glfwGetJoystickName(j); if (n == null) n = "Controller";
            int vendor = hex(guid, 8), product = hex(guid, 16); boolean game = GLFW.glfwJoystickIsGamepad(j);
            if (ours.contains(vendor << 16 | product) || !ours.isEmpty() && n.startsWith("Nintendo Wii Remote")) continue; // we read those ourselves, and better
            // some keyboards, mice and headsets call themselves joysticks
            if (!game && n.toLowerCase(Locale.ROOT).matches(".*(keyboard|mouse|headset|touchpad|consumer|system control|virtual device|motion sensors|accelerometer|gyro| imu).*")) continue;
            String id = guid + "#" + same.merge(guid, 1, Integer::sum); String title = game && GLFW.glfwGetGamepadName(j) != null ? GLFW.glfwGetGamepadName(j) : n;
            Pad p = known.get(id); Layout lay = !game ? title.toLowerCase(Locale.ROOT).contains("dance") ? Layout.MAT : Layout.GENERIC : Layout.guess(title + " " + n, vendor, product);
            if (p == null || p.layout != lay) { p = new Pad(id, lay, title); known.put(id, p); Padventure.LOG.info("Controller: {} ({}) as {}", title, guid, lay); }
            if (game) gamepad(j, p); else raw(j, id, p);
            l.add(p);
        }
        l.add(keys); if (pads.by(pads.seat[0]) == keys || pads.seat(keys) >= 0 || pads.seat(keys2) >= 0 || Arrays.stream(pads.seat).anyMatch(s -> s != null) || pressed2) l.add(keys2);
        return l;
    }
    private static int hex(String g, int at) { try { return Integer.parseInt(g.substring(at + 2, at + 4) + g.substring(at, at + 2), 16); } catch (RuntimeException e) { return 0; } }
    private boolean pressed2;
    private void keyboard() {
        long w = Minecraft.getInstance().getWindow().getWindow(); TreeSet<Integer> a = new TreeSet<>(), b = new TreeSet<>(), first = codes(keys), second = codes(keys2); boolean two = pads.seat(keys2) >= 0;
        for (int k = 32; k <= 348; k++) {
            if (k > 96 && k < 256 || GLFW.glfwGetKey(w, k) != GLFW.GLFW_PRESS) continue;
            int c = Btn.KEY + k; boolean s = second.contains(c), f = first.contains(c);
            // with two people on one keyboard the arrows belong to the second one
            if (two && s) b.add(c); else if (s && !f) b.add(c); else a.add(c);
        }
        if ("keys2".equals(pads.wild)) { b.addAll(a); a.clear(); }
        pressed2 |= !b.isEmpty(); keys.set(a, 0, 0, 0, 0); keys2.set(b, 0, 0, 0, 0);
    }
    private TreeSet<Integer> codes(Pad p) { TreeSet<Integer> s = new TreeSet<>(); for (int[] m : pads.map(p)) for (int c : m) s.add(c); return s; }
    private static void gamepad(int j, Pad p) {
        try (GLFWGamepadState g = GLFWGamepadState.calloc()) {
            if (!GLFW.glfwGetGamepadState(j, g)) return;
            TreeSet<Integer> s = new TreeSet<>(); for (int i = 0; i <= 14; i++) if (g.buttons(i) != 0) s.add(i);
            if (g.axes(4) > -.2f) s.add(Btn.L2); if (g.axes(5) > -.2f) s.add(Btn.R2);
            p.set(s, g.axes(0), -g.axes(1), g.axes(2), -g.axes(3));
        }
    }
    /** Nobody knows its layout: buttons and axes by number, the hat as a d-pad. */
    private void raw(int j, String id, Pad p) {
        ByteBuffer b = GLFW.glfwGetJoystickButtons(j), h = GLFW.glfwGetJoystickHats(j); FloatBuffer a = GLFW.glfwGetJoystickAxes(j); TreeSet<Integer> s = new TreeSet<>();
        int hats = h == null ? 0 : h.remaining(); // they're listed again among the buttons
        if (b != null) for (int i = 0; i < b.remaining() - hats * 4 && i < 90; i++) if (b.get(i) != 0) s.add(Btn.RAW + i);
        for (int i = 0; i < hats; i++) { int v = h.get(i); if ((v & 1) != 0) s.add(Btn.UP); if ((v & 2) != 0) s.add(Btn.RIGHT); if ((v & 4) != 0) s.add(Btn.DOWN); if ((v & 8) != 0) s.add(Btn.LEFT); }
        float x = 0, y = 0;
        if (a != null) {
            float[] r = rest.get(id), m = most.get(id);
            // some axes rest at one end, and old sticks never get near the other: learn both
            if (r == null || r.length != a.remaining()) { r = new float[a.remaining()]; m = new float[r.length]; Arrays.fill(m, .62f); for (int i = 0; i < r.length; i++) r[i] = Math.abs(a.get(i)) > .8f ? Math.signum(a.get(i)) : Math.abs(a.get(i)) < .25f ? a.get(i) : 0; rest.put(id, r); most.put(id, m); }
            for (int i = 0; i < r.length && i < 30; i++) { float v = a.get(i) - r[i]; m[i] = Math.max(m[i], Math.min(1, Math.abs(v))); v = Math.max(-1, Math.min(1, v / m[i])); if (i == 0 && Math.abs(r[0]) < .5f) x = v; else if (i == 1 && Math.abs(r[1]) < .5f) y = -v; else { if (v < -.55f) s.add(Btn.AXIS + i * 2); if (v > .55f) s.add(Btn.AXIS + i * 2 + 1); } }
        }
        p.set(s, x, y, 0, 0);
    }

    // ---------------------------------------------------------------- the ones that have to be read directly
    boolean on() { return finder != null || !(WINDOWS || LINUX); }
    void start() {
        if (finder != null || !(WINDOWS || LINUX)) return;
        broken = false; later.clear();
        Thread t = new Thread(() -> { while (finder == Thread.currentThread()) { look(); try { Thread.sleep(pairing ? 700 : 2000); } catch (InterruptedException e) { return; } } }, "Padventure controllers"); t.setDaemon(true); finder = t; t.start();
    }
    void stop() { finder = null; pairing = false; readers.values().forEach(Reader::close); readers.clear(); what.clear(); }
    private void look() {
        if (broken) return;
        try {
            boolean no = false;
            for (Hid.Found f : WINDOWS ? WinHid.found() : files()) {
                if (!Reader.wants(f.vendor(), f.product(), WINDOWS) || readers.containsKey(f.path()) || later.getOrDefault(f.path(), 0L) > System.nanoTime()) continue;
                Hid link; try { link = WINDOWS ? WinHid.open(f) : new File(f); } catch (IOException e) { if (LINUX) no = true; wait(f.path()); continue; }
                int slot = 0; while (taken(slot)) slot++;
                Reader r = Reader.of(link, f, slot, WINDOWS); if (r == null) { link.close(); continue; }
                slots.put(r, slot); what.put(f.path(), f); readers.put(f.path(), r);
                Thread t = new Thread(() -> { r.run(); readers.remove(f.path(), r); slots.remove(r); wait(f.path()); if (!r.lost.isEmpty()) Padventure.LOG.info("Controller {}:{} is gone: {}", Integer.toHexString(f.vendor()), Integer.toHexString(f.product()), r.lost); }, "Padventure pad"); t.setDaemon(true); t.start();
                if (finder != Thread.currentThread()) r.close();
            }
            denied = no;
        } catch (Throwable e) { broken = true; Padventure.LOG.warn("Can't read controllers directly: {}", e.toString()); }
    }
    private final Map<Reader, Integer> slots = new ConcurrentHashMap<>();
    private boolean taken(int s) { return slots.containsValue(s); }
    private void wait(String p) { later.put(p, System.nanoTime() + (pairing ? 1_000_000_000L : 4_000_000_000L)); }
    /** Linux gives every such device a file. */
    private static List<Hid.Found> files() throws IOException {
        List<Hid.Found> l = new ArrayList<>(); Path d = Path.of("/sys/class/hidraw"); if (!Files.isDirectory(d)) return l; var id = java.util.regex.Pattern.compile("HID_ID=(\\w+):0*(\\w+):0*(\\w+)");
        try (DirectoryStream<Path> s = Files.newDirectoryStream(d)) { for (Path p : s) try { var m = id.matcher(Files.readString(p.resolve("device/uevent"))); if (m.find()) l.add(new Hid.Found("/dev/" + p.getFileName(), Integer.parseInt(m.group(2), 16), Integer.parseInt(m.group(3), 16), m.group(1).endsWith("3"))); } catch (IOException | NumberFormatException e) { /* it just went away */ } }
        return l;
    }
    private static final class File implements Hid {
        private final RandomAccessFile f; private final boolean usb; private final LinkedBlockingQueue<byte[]> q = new LinkedBlockingQueue<>(400); private volatile IOException gone;
        File(Hid.Found w) throws IOException {
            f = new RandomAccessFile(w.path(), "rw"); usb = w.usb();
            Thread t = new Thread(() -> { byte[] b = new byte[512]; try { while (true) { int n = f.read(b); if (n <= 0) throw new IOException("closed"); byte[] r = Arrays.copyOf(b, n); if (!q.offer(r)) { q.poll(); q.offer(r); } } } catch (IOException e) { gone = e; } }, "Padventure reader"); t.setDaemon(true); t.start();
        }
        @Override public byte[] read(int ms) throws IOException { try { byte[] b = q.poll(ms, TimeUnit.MILLISECONDS); if (b == null && gone != null) throw gone; return b; } catch (InterruptedException e) { throw new IOException("stopped"); } }
        @Override public void write(byte[] b) throws IOException { f.write(b); }
        @Override public boolean usb() { return usb; }
        @Override public void close() { try { f.close(); } catch (IOException e) { /* fine */ } }
    }

    // ---------------------------------------------------------------- pairing, and what to say about it
    List<String> news() {
        List<String> l = new ArrayList<>(); if (!said.isEmpty()) l.add(said);
        if (denied) l.add("Linux won't let programs read one of your controllers directly. The README has the line that allows it");
        if (!(WINDOWS || LINUX)) l.add("On this system only controllers it knows by itself work");
        return l;
    }
    void pair() {
        if (pairing) { pairing = false; said = ""; return; }
        if (!(WINDOWS || LINUX)) { said = "Pair it in the system's own Bluetooth settings"; return; }
        start(); pairing = true; said = "Looking... press the red SYNC button now"; int had = readers.size();
        Thread t = new Thread(() -> {
            try {
                WinHid.log = Padventure.LOG::info; int n = WINDOWS ? WinHid.connect(40, () -> pairing && readers.size() <= had, s -> said = s) : linux(); later.clear();
                for (int i = 0; i < 200 && pairing && n > 0 && readers.size() <= had; i++) Thread.sleep(100); // the first time, Windows takes a while to set it up
                if (readers.size() > had) said = "Connected! Next time just press any button on it"; else if (n > 0) said = "It's paired, but doesn't answer yet. Press a button on it"; else if (said.startsWith("Looking")) said = "Didn't find one. Are its four lights blinking? Press SYNC and try again";
            } catch (Throwable e) { said = "That didn't work: " + e.getMessage(); Padventure.LOG.warn("Pairing: {}", e.toString()); }
            pairing = false;
        }, "Padventure pairing"); t.setDaemon(true); t.start();
    }
    private int linux() throws IOException, InterruptedException {
        for (int k = 0; k < 4 && pairing; k++) {
            ctl("--timeout", "8", "scan", "on");
            for (String l : ctl("devices").split("\n")) { var m = java.util.regex.Pattern.compile("Device ((?:[0-9A-F]{2}:){5}[0-9A-F]{2}) Nintendo RVL-").matcher(l); if (!m.find()) continue; said = "Found one! Pairing..."; ctl("--timeout", "15", "pair", m.group(1)); ctl("trust", m.group(1)); ctl("--timeout", "10", "connect", m.group(1)); if (ctl("info", m.group(1)).contains("Connected: yes")) return 1; }
        }
        return 0;
    }
    private static String ctl(String... a) throws IOException, InterruptedException {
        List<String> c = new ArrayList<>(List.of("bluetoothctl")); c.addAll(List.of(a)); Path out = Files.createTempFile("padventure", ".txt");
        try { Process p = new ProcessBuilder(c).redirectErrorStream(true).redirectInput(new java.io.File("/dev/null")).redirectOutput(out.toFile()).start(); if (!p.waitFor(25, TimeUnit.SECONDS)) p.destroyForcibly(); return Files.readString(out); } finally { Files.deleteIfExists(out); }
    }
}
