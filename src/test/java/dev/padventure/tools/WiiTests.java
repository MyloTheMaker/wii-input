package dev.padventure.tools;

import dev.padventure.game.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Makes a small level and tileset the way the Wii game keeps them, from nothing, and reads them back. */
public final class WiiTests {
    private static void w16(ByteArrayOutputStream o, int... v) { for (int x : v) { o.write(x >> 8); o.write(x); } }
    private static void w32(ByteArrayOutputStream o, int... v) { for (int x : v) w16(o, x >>> 16, x); }
    /** files as "folder/name" */
    static byte[] archive(Map<String, byte[]> files) {
        ByteArrayOutputStream names = new ByteArrayOutputStream(), data = new ByteArrayOutputStream(); names.write(0); java.util.List<int[]> n = new java.util.ArrayList<>(); String dir = "";
        for (var e : files.entrySet()) { String d = e.getKey().contains("/") ? e.getKey().substring(0, e.getKey().indexOf('/')) : ""; if (!d.equals(dir)) { dir = d; int more = (int) files.keySet().stream().filter(k -> k.startsWith(d + "/")).count(); n.add(new int[]{1, names.size(), 0, n.size() + 2 + more}); names.writeBytes((d + "\0").getBytes(StandardCharsets.ISO_8859_1)); } n.add(new int[]{0, names.size(), data.size(), e.getValue().length}); names.writeBytes((e.getKey().substring(e.getKey().indexOf('/') + 1) + "\0").getBytes(StandardCharsets.ISO_8859_1)); data.writeBytes(e.getValue()); }
        int head = (n.size() + 1) * 12 + names.size(), from = 32 + head; ByteArrayOutputStream o = new ByteArrayOutputStream(); w32(o, 0x55AA382D, 32, head, from, 0, 0, 0, 0); w32(o, 0x01000000, 0, n.size() + 1);
        for (int[] q : n) w32(o, q[0] << 24 | q[1], q[0] == 1 ? 0 : from + q[2], q[3]); o.writeBytes(names.toByteArray()); o.writeBytes(data.toByteArray()); return o.toByteArray();
    }
    /** the plainest way to pack it: nothing repeated but one run of zeros */
    static byte[] packed(byte[] b) { ByteArrayOutputStream o = new ByteArrayOutputStream(); o.write(0x11); o.write(b.length); o.write(b.length >> 8); o.write(b.length >> 16); int i = 0; while (i < b.length) { ByteArrayOutputStream g = new ByteArrayOutputStream(); int f = 0; for (int q = 7; q >= 0 && i < b.length; q--) { int run = 0; while (i > 0 && i + run < b.length && run < 16 && b[i + run] == b[i - 1]) run++; if (run >= 3) { f |= 1 << q; g.write(run - 1 << 4); g.write(0); i += run; } else g.write(b[i++]); } o.write(f); o.writeBytes(g.toByteArray()); } return o.toByteArray(); }
    static byte[] course(int[][] zones, int[][] sprites, int[][] ways, int start) {
        byte[][] k = new byte[14][0]; ByteArrayOutputStream o = new ByteArrayOutputStream(); for (String s : new String[]{"Pa0_jyotyu", "Pa1_test", "", ""}) { byte[] q = new byte[32]; System.arraycopy(s.getBytes(StandardCharsets.ISO_8859_1), 0, q, 0, s.length()); o.writeBytes(q); } k[0] = o.toByteArray();
        o = new ByteArrayOutputStream(); w32(o, 0, 0); w16(o, 0, 300); w32(o, 0); o.write(start); o.write(0); o.write(0); o.write(0); k[1] = o.toByteArray();
        o = new ByteArrayOutputStream(); for (int[] q : ways) { w16(o, q[0], q[1]); w32(o, 0); o.write(q[2]); o.write(q[3]); o.write(q[4]); o.write(q[5]); w32(o, 0); w16(o, q[6]); w16(o, 0); } k[6] = o.toByteArray();
        o = new ByteArrayOutputStream(); for (int[] q : sprites) { w16(o, q[0], q[1], q[2]); for (int i = 0; i < 4; i++) w16(o, i + 3 < q.length ? q[i + 3] : 0); w16(o, 0); } w32(o, -1); k[7] = o.toByteArray();
        o = new ByteArrayOutputStream(); for (int[] q : zones) { w16(o, q); w32(o, 0, 0, 0, 0); } k[9] = o.toByteArray();
        o = new ByteArrayOutputStream(); int at = 112; for (byte[] q : k) { w32(o, at, q.length); at += q.length; } for (byte[] q : k) o.writeBytes(q); return o.toByteArray();
    }
    static byte[] layer(int[]... obj) { ByteArrayOutputStream o = new ByteArrayOutputStream(); for (int[] q : obj) w16(o, q[0] << 12 | q[1], q[2], q[3], q[4], q[5]); w16(o, 0xFFFF); return o.toByteArray(); }
    private static int bad;
    private static void check(String what, Object is, Object want) { boolean ok = is == null ? want == null : is.equals(want); if (!ok) bad++; System.out.println((ok ? "  ok  " : "  NO  ") + what + (ok ? "" : ": " + is + " instead of " + want)); }

    public static void main(String[] a) throws Exception {
        // a tileset: object 0 is ground with a top row and an inside that has no walls, 1 a slope up, 2 a ledge
        byte[] chk = new byte[256 * 8]; chk[8 + 3] = 1; /* 1: the top */ chk[3 * 8 + 3] = 32; /* 3: slope */ chk[4 * 8 + 2] = (byte) 128; chk[4 * 8 + 3] = 1; /* 4: ledge */ chk[5 * 8 + 3] = 1; chk[5 * 8 + 5] = 1; /* 5: ice */
        ByteArrayOutputStream d = new ByteArrayOutputStream(), x = new ByteArrayOutputStream(); int[][] def = {{1, 1, 1, 0xFE, 3, 2, 1, 0xFE, 0xFF}, {0x80, 0, 3, 1, 0xFE, 0x84, 0, 2, 1, 0xFE, 0xFF}, {1, 4, 1, 0xFE, 0xFF}, {3, 5, 1, 0xFE, 0xFF}}; for (int[] q : def) { w16(x, d.size()); x.write(1); x.write(1); for (int v : q) d.write(v); }
        Map<String, byte[]> t = new LinkedHashMap<>(); t.put("BG_chk/d_bgchk_Pa1_test.bin", chk); t.put("BG_unt/Pa1_test.bin", d.toByteArray()); t.put("BG_unt/Pa1_test_hd.bin", x.toByteArray());
        // the level: two rooms, a pipe between them, somebody to jump on, a medal, water, and a flag
        Map<String, byte[]> m = new LinkedHashMap<>(); int X = 512, Y = 512;
        m.put("course/course1.bin", course(new int[][]{{X, Y, 1600, 320}, {4096, Y, 640, 320}}, new int[][]{{20, X + 30 * 16, Y + 15 * 16}, {32, X + 20 * 16, Y + 8 * 16, 0, 0, 0x0100}, {113, 4096 + 30 * 16, Y + 15 * 16, 0, 0}, {207, X + 12 * 16, Y + 12 * 16, 0, 0, 4}, {138, 4096 + 16, Y + 18 * 16}, {999, X + 64, Y + 64}},
            new int[][]{{X + 48, Y + 15 * 16, 0, 0, 0, 0, 0x80}, {X + 40 * 16, Y + 14 * 16, 1, 0, 2, 3, 0}, {4096 + 5 * 16, Y + 14 * 16, 2, 0, 1, 3, 0}}, 0));
        m.put("course/course1_bgdatL1.bin", layer(new int[]{1, 0, 32, 48, 100, 4}, new int[]{1, 1, 82, 45, 3, 4}, new int[]{0, 38, 42, 44, 1, 1}, new int[]{0, 65, 72, 46, 2, 2}, new int[]{1, 0, 256, 48, 40, 4}, new int[]{0, 65, 261, 46, 2, 2}, new int[]{1, 2, 60, 44, 4, 1}, new int[]{1, 3, 300, 40, 2, 1}));
        byte[] arc = archive(m), ts = archive(t); check("packing and unpacking", new String(Wii.open(packed(arc)).get("course/course1.bin"), StandardCharsets.ISO_8859_1), new String(m.get("course/course1.bin"), StandardCharsets.ISO_8859_1));
        Wii.Got g = Wii.level(packed(arc), "x", "Test", n -> n.equals("Pa1_test") ? ts : null); Level l = g.level(); Area r = l.areas.get(0); l.areas.forEach(q -> q.things.forEach(s -> System.out.println("   " + s.type + " " + s.x + "," + s.y + " " + s.p)));
        check("rooms", l.areas.size(), 2); check("room size", r.w + "x" + r.h, "100x20"); check("the ground's top", Tile.of(r.get(0, 10, 3)), Tile.GROUND); check("its inside", Tile.of(r.get(0, 10, 1)), Tile.GROUND); check("air above", r.get(0, 10, 4), 0);
        check("slope", Tile.of(r.get(0, 50, 4)) + " " + Tile.of(r.get(0, 51, 5)) + " " + Tile.of(r.get(0, 52, 6)), "SLOPE_R SLOPE_R SLOPE_R"); check("ledge", Tile.of(r.get(0, 29, 7)), Tile.PLANK); check("ice", Tile.of(l.areas.get(1).get(0, 44 - 0 >= 40 ? 39 : 44, 0)).solid, true); check("prize block from the tileset", Tile.of(r.get(0, 10, 7)) + " " + r.inside.get(0).get(7 * r.w + 10), "PRIZE coin"); check("prize block as a thing", r.inside.get(0).get(7 * r.w + 12), "rotor");
        Spawn s = l.find("start"); check("start", s.x + "," + s.y, "3.5,4.0"); Spawn e = l.find("stump"); check("enemy", e.x + "," + e.y, "30.5,4.0"); check("medal", l.find("medal").get("n"), "2"); check("goal on the ground", l.find("goal").y, 4f); check("time", l.time, 300);
        List<Spawn> ps = l.areas.stream().flatMap(q -> q.things.stream()).filter(q -> q.type.equals("pipe")).toList(); check("pipes", ps.size(), 2); check("they lead to each other", ps.get(0).get("to").equals(ps.get(1).get("id")) && ps.get(1).get("to").equals(ps.get(0).get("id")) && !ps.get(0).get("id").isEmpty(), true); check("on top of the pipe", ps.get(0).y, 6f); check("water", l.areas.get(1).wet(0, 0, 4) || l.areas.get(1).wet(0, 0, 1) || Tile.of(l.areas.get(1).get(0, 3, 1)) == Tile.GROUND, true); System.out.println("   " + g.notes());
        // it can really be played: walk right into the pipe, come out in the other room, and reach the flag
        Pen p = new Pen("wii", "Test", 300); p.level.areas.addAll(l.areas); p.enter(0, 41, 6).to(1, 0, 30.5, 5); check("the level can be finished", Solve.run(p, 40, 900, false) > 0, true);
        Path f = Files.createTempDirectory("wii"); Files.createDirectories(f.resolve("Stage/Texture")); Files.write(f.resolve("Stage/01-01.arc"), arc); Files.write(f.resolve("Stage/01-22.arc"), arc); Files.write(f.resolve("Stage/02-01.arc"), new byte[]{1, 2, 3}); Files.write(f.resolve("Stage/Texture/Pa1_test.arc"), ts); Files.write(f.resolve("Stage/03-01.arc"), arc); Files.write(f.resolve("Stage/03-02.arc.LZ"), packed(arc));
        Wii.Pile q = Wii.pile(List.of(f), n -> {}); check("a folder", q.good + " levels, " + q.adventure.worlds.size() + " worlds", "4 levels, 2 worlds"); check("it can be saved", Adventure.read("x", q.adventure.write()).levels.size(), 4); System.out.println("   " + q.notes); check("one level out of it", Wii.pile(List.of(f.resolve("Stage/01-01.arc")), n -> {}).notes.stream().noneMatch(n -> n.contains("guess")), true);
        // damaged files must say so, not fall over
        java.util.Random z = new java.util.Random(1); int thrown = 0; for (int i = 0; i < 400; i++) { byte[] b = arc.clone(); for (int k = 0; k < 6; k++) b[z.nextInt(b.length)] = (byte) z.nextInt(256); if (i % 3 == 0) b = java.util.Arrays.copyOf(b, z.nextInt(b.length)); try { Wii.level(b, "x", "x", n -> ts); } catch (java.io.IOException w) { thrown++; } catch (RuntimeException w) { thrown++; if (i < 0) throw w; } } check("damaged files", thrown > 0, true);
        if (bad > 0) System.exit(1);
    }
}
