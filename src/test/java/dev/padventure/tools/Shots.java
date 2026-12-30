package dev.padventure.tools;

import dev.padventure.game.*;
import dev.padventure.view.*;

/** Pictures of levels: level x y layer area. */
public final class Shots {
    public static void main(String[] a) throws Exception {
        Adventure v = Demo.all(); int n = 0;
        for (String q : a) {
            String[] c = q.split(","); Level l = v.levels.get(c[0]);
            Sim s = new Sim(l, new Sim.Back(c.length > 4 ? Integer.parseInt(c[4]) : 0, Float.parseFloat(c[1]), Float.parseFloat(c[2]), c.length > 3 ? Integer.parseInt(c[3]) : 0), 1);
            s.players.get(0).power = c.length > 5 ? Power.valueOf(c[5]) : Power.BIG;
            int f = c.length > 6 ? Integer.parseInt(c[6]) : 40, keys = c.length > 7 ? Integer.parseInt(c[7]) : 0;
            Bits b = new Bits();
            for (int i = 0; i < f; i++) { s.players.get(0).in.next(keys, 0, 0); s.tick(); s.players.get(0).in.seen(); for (Sim.Fx e : s.fx) b.see(e.what(), e.x(), e.y(), e.layer()); s.fx.clear(); b.tick(); }
            Paint p = new Paint(480, 270, 2); Mesh m = new Mesh(); Cam cam = new Cam();
            Stage.look(cam, s, 1, 480 / 270f); Stage.play(m, p, s, cam, 1, false); b.draw(m, 1);
            int quads = 0; for (Mesh.Pile zz : m.solid) quads += zz.n / 4; for (Mesh.Pile zz : m.glass) quads += zz.n / 4;
            p.mesh(m, cam.matrix()); p.save("/tmp/s" + n++ + ".png"); System.out.println(q + " " + quads + " quads");
        }
    }
}
