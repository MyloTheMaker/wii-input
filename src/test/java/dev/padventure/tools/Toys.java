package dev.padventure.tools;

import dev.padventure.game.*;
import dev.padventure.view.*;
import java.util.List;

/** Everything there is to place, in every kind it comes in, in a small level with somebody running around in it: java Toys [picture.png] */
public final class Toys {
    static Level room(int w) { Level l = new Level(); l.id = "lab"; l.name = "Lab"; l.time = 0; Area a = new Area(w, 24, 2); a.theme = "cave"; l.areas.add(a); for (int x = 0; x < w; x++) for (int y = 0; y < 4; y++) a.put(0, x, y, Tile.GROUND.ordinal()); a.things.add(new Spawn("start", 4.5f, 4, 0)); return l; }
    public static void main(String[] a) throws Exception {
        if (a.length > 0) { picture(a[0]); return; }
        int n = 0, bad = 0;
        for (Thing t : Thing.ALL.values()) {
            if (t.id.equals("start")) continue; String[] kinds = t.defaults.containsKey("kind") ? Thing.choices(t.id, "kind") : null; if (kinds == null) kinds = new String[]{""};
            for (String k : kinds) for (int turn = 0; turn < 2; turn++) try {
                Level l = room(40); Spawn s = new Spawn(t.id, 12.5f, t.id.matches("icicle|rope|platform|box|seesaw|turner") ? 9 : 4, 0); t.defaults.forEach(s::with); if (!k.isEmpty()) s.with("kind", k); if (turn == 1) for (String d : List.of("dir", "face", "move", "big", "wings")) if (t.defaults.containsKey(d)) { String[] c = Thing.choices(t.id, d); if (c != null) s.with(d, c[c.length - 1]); }
                l.areas.get(0).things.add(s); Level back = Level.from("lab", J.read(J.write(l.json()))); Sim m = new Sim(back, null, 2); java.util.Random r = new java.util.Random(n); int keys = 0; Mesh q = new Mesh(); Cam c = new Cam(); Paint p = new Paint(120, 68, 1);
                for (int i = 0; i < 1500; i++) { if (i % 14 == 0) keys = (r.nextInt(3) == 0 ? Ctl.LEFT : Ctl.RIGHT) | (r.nextInt(2) == 0 ? Ctl.JUMP : 0) | (r.nextInt(3) == 0 ? Ctl.UP : 0) | (r.nextInt(2) == 0 ? Ctl.RUN : 0) | (r.nextInt(6) == 0 ? Ctl.DOWN : 0); for (Player o : m.players) o.in.next(keys, 0, 0); m.tick(); for (Player o : m.players) { o.in.seen(); if (Float.isNaN(o.x) || Float.isNaN(o.y)) throw new IllegalStateException("nowhere"); } m.fx.clear(); if (i % 500 == 0) { m = m.copy(); q.clear(); Stage.look(c, m, 1, 120 / 68f); Stage.play(q, p, m, c, 1, false); } }
                n++;
            } catch (Throwable e) { bad++; System.out.println("  FAIL " + t.id + " " + k + ": " + e); StackTraceElement[] z = e.getStackTrace(); for (int i = 0; i < Math.min(4, z.length); i++) System.out.println("       " + z[i]); }
        }
        System.out.println(n + " toys tried, " + bad + " broken"); if (bad > 0) System.exit(1); System.exit(0);
    }
    private static void picture(String f) throws Exception {
        Level l = room(60); Area a = l.areas.get(0); String[][] w = {{"tosser", "kind", "hammer"}, {"tosser", "kind", "boomerang"}, {"tosser", "kind", "fire"}, {"tosser", "kind", "ice", "big", "1"}, {"lobber", "aim", "135", "every", "60"}, {"lobber", "aim", "90", "kind", "fizz", "every", "60"}, {"lobber", "aim", "180", "big", "1", "every", "80"}, {"eel", "dir", "left", "kind", "spits"}, {"blaster", "big", "1", "every", "60"}}; float x = 9; for (String[] q : w) { Spawn s = new Spawn(q[0], x, 4, 0); Thing.of(q[0]).defaults.forEach(s::with); for (int i = 1; i < q.length; i += 2) s.with(q[i], q[i + 1]); a.things.add(s); x += 2.3f; }
        Sim m = new Sim(l, new Sim.Back(0, 16, 12, 0), 1); m.players.get(0).power = Power.BIG; m.players.get(0).star = 9999; for (int i = 0; i < 205; i++) { m.players.get(0).in.next(0, 0, 0); m.tick(); m.fx.clear(); } Paint p = new Paint(480, 270, 3); Cam c = new Cam(); Mesh q = new Mesh(); Stage.look(c, m, 1, 480 / 270f); Stage.play(q, p, m, c, 1, false); p.mesh(q, c.matrix()); p.save(f); System.exit(0);
    }
}
