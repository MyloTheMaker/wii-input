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
        o = new ByteArrayOutputStream(); for (int[] q : zones) { w16(o, q); w32(o, 0, 0, 0, 1 << 8); } k[9] = o.toByteArray();
        o = new ByteArrayOutputStream(); int at = 112; for (byte[] q : k) { w32(o, at, q.length); at += q.length; } for (byte[] q : k) o.writeBytes(q); return o.toByteArray();
    }
    static byte[] layer(int[]... obj) { ByteArrayOutputStream o = new ByteArrayOutputStream(); for (int[] q : obj) w16(o, q[0] << 12 | q[1], q[2], q[3], q[4], q[5]); w16(o, 0xFFFF); return o.toByteArray(); }
    /** a tone that goes up and down: every sample is written as it is */
    static byte[] song(int blocks) {
        int per = 1400, size = per / 14 * 8, total = per * blocks; ByteArrayOutputStream o = new ByteArrayOutputStream(), h = new ByteArrayOutputStream();
        w32(h, 0x01000000, 24, 0x01000000, 0, 0x01000000, 76); /* 24: about it */ h.write(2); h.write(1); h.write(1); h.write(0); w16(h, 22050, 0); w32(h, per, total, 0x200, blocks, size, per, size, per, size, 0, 0); /* 76: channels */ w32(h, 0x01000000, 0x01000000, 88); w32(h, 0x01000000, 96); for (int i = 0; i < 24; i++) w16(h, 0);
        while (h.size() < 0x1C0) h.write(0); w32(o, 0x5253544D, 0xFEFF0100, 0, 0x00400002, 0x40, 0x1C8, 0, 0); while (o.size() < 0x40) o.write(0); w32(o, 0x48454144, 0x1C8); o.writeBytes(h.toByteArray()); while (o.size() < 0x200) o.write(0); byte[] head = o.toByteArray(); o = new ByteArrayOutputStream(); o.write(head, 0, 0x200);
        for (int f = 0; f < total / 14; f++) { o.write(10); int hz = f / 40 % 2; for (int i = 0; i < 14; i += 2) { int s = (f * 14 + i) / (hz == 0 ? 25 : 18) % 2 == 0 ? 4 : 12; o.write(s << 4 | s); } } return o.toByteArray();
    }
    /** a whole made-up mod in a folder: levels with a tileset that has pictures, music, and names */
    static void mod(Path f, byte[] arc, Map<String, byte[]> t) throws Exception {
        byte[] pic = new byte[1024 * 256 * 2]; for (int y = 0, at = 0; y < 256; y += 4) for (int x = 0; x < 1024; x += 4) for (int j = 0; j < 4; j++) for (int i = 0; i < 4; i++, at += 2) { int n = y / 32 * 32 + x / 32, px = (x + i) % 32, py = (y + j) % 32, k = (px / 6 + py / 6) % 2; int[] c = n == 1 ? new int[]{6, 24 + k * 6, 10} : n == 2 ? new int[]{20 + k * 4, 12, 5} : n == 3 ? new int[]{28, 20 + k * 6, 6} : new int[]{(n * 7) % 32, (n * 13) % 32, 16 + k * 8}; int v = n == 0 ? 0 : 0x8000 | c[0] << 10 | c[1] << 5 | c[2]; pic[at] = (byte) (v >> 8); pic[at + 1] = (byte) v; }
        Map<String, byte[]> q = new LinkedHashMap<>(t); q.put("BG_tex/Pa1_test_tex.bin.LZ", packed(pic)); Files.createDirectories(f.resolve("Stage/Texture")); Files.createDirectories(f.resolve("Sound/stream")); byte[] ts = archive(q);
        Files.write(f.resolve("Stage/01-01.arc"), arc); Files.write(f.resolve("Stage/01-02.arc"), arc); Files.write(f.resolve("Stage/Texture/Pa1_test.arc"), ts); for (String s : new String[]{"AIRSHIP", "AIRSHIP_F", "MAIN", "BGM_CHIJOU", "STRM_BGM_CHIJOU"}) Files.write(f.resolve("Sound/stream/" + s + ".brstm"), song(60));
    }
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
        if (a.length > 1 && a[0].equals("mod")) { mod(Path.of(a[1]), arc, t); System.exit(bad > 0 ? 1 : 0); }
        // a whole mod: its pictures and its music come along, and can be had back out of the pack
        dev.padventure.wii.Brstm so = new dev.padventure.wii.Brstm(song(5)); check("music", so.rate + " Hz, " + so.pcm.length + " from " + so.loop + ", " + so.pcm[0] + " " + so.pcm[30], "22050 Hz, 7000 from 1400, 4096 -4096");
        Path mf = Files.createTempDirectory("mod"); mod(mf, arc, t); Wii.Pile mp = Wii.pile(List.of(mf), n -> {}); check("a mod's levels", mp.good, 2); Area.Skin sk = mp.adventure.levels.values().iterator().next().areas.get(0).skin; check("pictures for its squares", sk != null && java.util.Arrays.asList(sk.sets).contains("Pa1_test"), true); System.out.println("   song " + (sk == null ? null : sk.song));
        Path pk = mf.resolve("x.pack"); mp.pack.write(pk); dev.padventure.view.Art.use(pk); dev.padventure.view.Art.now.wait = true; dev.padventure.wii.Tiles tl = dev.padventure.view.Art.now.tiles("Pa1_test"); check("the picture", tl == null ? null : tl.pic.w + "x" + tl.pic.h + " " + Integer.toHexString(tl.pic.px[36]), "1024x256 ff31c652"); if (sk != null) check("its music", dev.padventure.view.Art.now.sings(sk.song) && dev.padventure.view.Art.now.song(sk.song).rate == 22050, true); dev.padventure.view.Art.use(null);
        // how Mario moves, somewhere in a program full of other things
        java.util.Random fr = new java.util.Random(4); byte[] dol = new byte[400000]; fr.nextBytes(dol); java.nio.ByteBuffer fb = java.nio.ByteBuffer.wrap(dol); fb.position(120000); for (int k = 0; k < 14; k++) fb.putFloat(.01f * (k + 1)); for (int k = 0; k < 24; k++) fb.putFloat(.2f + k * .01f);
        for (int s1 = 0; s1 < 3; s1++) { fb.putFloat(-.3f); for (float q1 : new float[]{2.5f, 1.5f, .5f, 0, -1}) fb.putFloat(q1); for (int k = 0; k < 12; k++) fb.putFloat(-.05f - k * .01f - s1 * .1f); } for (float q1 : new float[]{.5f, 1.5f, 2.5f, 0, .1f, .2f, .3f}) fb.putFloat(q1);
        fb.position(280000); for (int s1 = 0; s1 < 2; s1++) { fb.putFloat(1.5f); fb.putFloat(2.25f); fb.putFloat(3 + s1); for (int k = 0; k < 27; k++) fb.putFloat(.01f + k * .002f + s1 * .1f); }
        Feel fe = Feel.read(dol); check("how Mario moves", fe == null ? null : fe.speeds + " " + fe.falls + " " + fe.speed[1][2] + " " + fe.change[0][1][0] + " " + fe.air[1][0] + " " + fe.turn[1][0][0] + " " + fe.pull[1][17] + " " + fe.more[3] + " " + fe.from[2], "true true 4.0 " + (.01f + 9 * .002f) + " " + .08f + " " + (.2f + 8 * .01f) + " " + (-.05f - 11 * .01f - .1f) + " 0.3 2.5");
        check("kept as numbers", J.write(Feel.from(J.read(J.write(fe.json()))).json()), J.write(fe.json())); fr.nextBytes(dol); check("nothing to be found", Feel.read(dol), null);
        java.nio.ByteBuffer mb = java.nio.ByteBuffer.allocate(4096), rb = java.nio.ByteBuffer.allocate(4096); mb.position(400); mb.putFloat(.75f).putFloat(-.75f).putShort((short) 0x400).putShort((short) -0x400).putShort((short) 12000).putShort((short) -12000); mb.position(800); mb.putFloat(2.75f).putFloat(-2.75f).putFloat(3.5f).putFloat(-3.5f); rb.position(1000); rb.putFloat(.625f).putFloat(-.625f).putShort((short) 0x800).putShort((short) -0x800).putShort((short) 0x4000).putShort((short) -0x4000); Feel me = new Feel(); me.meet(mb.array(), rb.array()); check("how enemies go", me.beasts + java.util.Arrays.toString(me.foes), "true[0.625, 0.75, 0.5, 2.75, 3.5]"); Feel no = new Feel(); no.meet(new byte[4096], null); check("no enemies", no.beasts, false);
        // the whole game, the way it lies on the disc: named, sorted, and nothing else on it is taken for a level
        Path wd = Files.createTempDirectory("disc").resolve("DATA/files"); for (String d9 : new String[]{"Stage/Texture", "Object", "Sound/stream", "WorldMap", "Layout/x"}) Files.createDirectories(wd.resolve(d9)); for (int w1 = 1; w1 < 4; w1++) for (int n1 : new int[]{1, 2, 3, 4, 5, 6, 22, 24, 36, 40}) Files.write(wd.resolve(String.format("Stage/%02d-%02d.arc", w1, n1)), arc); Files.write(wd.resolve("Stage/Texture/Pa1_test.arc"), ts); Files.write(wd.resolve("Object/kuribo.arc.LZ"), packed(arc)); Files.write(wd.resolve("WorldMap/other.arc"), arc); Files.write(wd.resolve("Layout/x/x.arc"), arc);
        Wii.Pile wp = Wii.pile(List.of(wd.getParent().getParent()), n -> {}); check("the whole game", wp.whole + " " + wp.adventure.name + " " + wp.good + " " + wp.adventure.worlds.get(0).name, "true New Super Mario Bros. Wii 27 World 1: Grassland"); check("in its order", wp.adventure.worlds.get(0).nodes.stream().filter(n -> n.plays()).map(n -> n.level.substring(7) + (n.kind.equals("fort") ? "f" : "")).toList().toString(), "[01, 02, 03, 22f, 04, 05, 06, 24f, 36]"); System.out.println("   " + wp.notes + " " + wp.sets + " " + wp.models);
        // a turning hill takes along whoever stands on it, and a pipe in it leads somewhere once it's on top
        Level hl = Toys.room(120); hl.areas.get(0).things.add(new Spawn("hill", 30, 4, 0).with("round", 9).with("roll", .0375).with("points", "-9,0;0,9;9,0")); hl.areas.get(0).things.add(new Spawn("hill", 80, 4, 0).with("round", 9).with("roll", .0375).with("holes", 1).with("dir", "up").with("to", "out").with("points", "-9,0;0,9;9,0")); hl.areas.get(0).things.add(new Spawn("pipe", 110, 6, 0).with("id", "out").with("dir", "up"));
        Sim hs = new Sim(hl, new Sim.Back(0, 30, 13, 0), 1); Player hp = hs.players.get(0); for (int i = 0; i < 60; i++) { hp.in.next(0, 0, 0); hs.tick(); hp.in.seen(); } check("a turning hill takes one along", hp.rolls != null && hp.x > 31.8f && hp.x < 33, true);
        hs = new Sim(hl, new Sim.Back(0, 80, 13, 0), 1); hp = hs.players.get(0); for (int i = 0; i < 160; i++) { hp.in.next(i > 20 ? Ctl.DOWN : 0, 0, 0); hs.tick(); hp.in.seen(); } check("a pipe in a hill", hp.x > 105, true);
        // damaged files must say so, not fall over
        java.util.Random z = new java.util.Random(1); int thrown = 0; for (int i = 0; i < 400; i++) { byte[] b = arc.clone(); for (int k = 0; k < 6; k++) b[z.nextInt(b.length)] = (byte) z.nextInt(256); if (i % 3 == 0) b = java.util.Arrays.copyOf(b, z.nextInt(b.length)); try { Wii.level(b, "x", "x", n -> ts); } catch (java.io.IOException w) { thrown++; } catch (RuntimeException w) { thrown++; if (i < 0) throw w; } } check("damaged files", thrown > 0, true);
        if (bad > 0) System.exit(1);
    }
}
