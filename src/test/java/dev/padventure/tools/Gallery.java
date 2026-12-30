package dev.padventure.tools;

import dev.padventure.game.*;
import dev.padventure.view.*;

/** Everybody in every suit and hat, and every thing, in one picture: java Gallery out/ */
public final class Gallery {
    private static void one(Mesh h, int x, int y, int who, Power p, int hat, double turn, float s) { h.push().move(x, -y, 0).scale(s).ry(turn); Models.person(h, Gfx.YOU + who, false, Models.stand(0), -1, p, 10, hat); h.pop(); h.tex(0); }
    public static void main(String[] a) throws Exception {
        Paint p = new Paint(640, 360, 2); p.fill(0, 0, 640, 360, 0xFF5A6EA8); Mesh h = new Mesh(); int i = 0;
        for (Power q : Power.values()) { one(h, 30 + i * 47, 70, 0, q, 0, .4, 34); one(h, 30 + i * 47, 145, 0, q, 0, 2.7, 34); i++; }
        for (i = 0; i < Player.WHO.length; i++) one(h, 30 + i * 47, 220, i, Power.SMALL, i < 10 ? i : 0, .35, 34);
        i = 0; for (Unlock u : Unlock.in("badge")) { if (u.number > 0) h.thick("badge_" + Badge.values()[u.number].name().toLowerCase(), 24 + i * 34, -245, 0, 28, 3, -1); i++; }
        p.mesh(h, PlayView.flat(p).matrix()); h.clear(); i = 0;
        for (Thing t : Thing.ALL.values()) if (t.tab.equals("Gadgets") || t.tab.equals("Enemies") || t.tab.equals("Scenery") || t.tab.equals("Warps")) { if (t.id.matches("zone|hill|goal|loop|wheel|rail")) continue; Spawn s = new Spawn(t.id, 0, 0, 0); float k = 30 / Math.max(t.w, t.h); h.push().move(18 + i % 20 * 32, -(296 + i / 20 * 36), 0).scale(k); Models.spawn(h, s, 0, 24, -1); h.pop(); i++; }
        p.mesh(h, PlayView.flat(p).matrix()); p.save(a[0] + "/gallery.png");
    }
}
