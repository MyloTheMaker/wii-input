package dev.padventure.tools;

import dev.padventure.game.*;
import dev.padventure.view.*;
import java.nio.file.Files;
import java.nio.file.Path;

/** Pictures of levels that were brought in: java WiiShots adventure.json out/ level,area,x,y[,steps] ... */
public final class WiiShots {
    public static void main(String[] a) throws Exception {
        Path j = Path.of(a[0]); Adventure v = Adventure.read("x", Files.readString(j)); Art.use(Path.of(a[0].replaceAll("json$", "pack"))); Art.now.wait = true; Files.createDirectories(Path.of(a[1]));
        for (int i = 2; i < a.length; i++) {
            String[] q = a[i].split(","); Level l = v.levels.get("wii-" + q[0]); if (l == null) { System.out.println("no " + q[0]); continue; } int area = q.length > 1 ? Integer.parseInt(q[1]) : 0; Spawn st = l.find("start"); Sim.Back b = q.length > 3 ? new Sim.Back(area, Float.parseFloat(q[2]), Float.parseFloat(q[3]), 0) : null; Sim s = new Sim(l, b, 1); s.players.get(0).power = Power.BIG; int n = q.length > 4 ? Integer.parseInt(q[4]) : 40; for (int k = 0; k < n; k++) { if (b != null) { Player p = s.players.get(0); p.safe = 0; p.star = 0; p.vx = p.vy = 0; p.x = p.px = b.x(); p.y = p.py = b.y(); if (p.mode == Player.Mode.DEAD) p.mode = Player.Mode.PLAY; } s.tick(); }
            Paint p = new Paint(480, 270, 2); Cam c = new Cam(); Mesh m = new Mesh(); Stage.look(c, s, 1, 480 / 270f); Stage.play(m, p, s, c, 1, false); p.mesh(m, c.matrix()); int t = 0; for (Mesh.Pile z : m.solid) t += z.n / 4; for (Mesh.Pile z : m.glass) t += z.n / 4; String f = a[1] + "/" + a[i].replace(',', '_') + ".png"; p.save(f); System.out.println(f + " " + l.name + " areas " + l.areas.size() + " " + s.here().w + "x" + s.here().h + " high " + s.high() * 2 + " player " + s.players.get(0).x + "," + s.players.get(0).y + " pieces " + t);
        }
        System.exit(0);
    }
}
