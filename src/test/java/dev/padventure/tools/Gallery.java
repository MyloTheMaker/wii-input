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
        // the newer ones, large enough to see
        p = new Paint(640, 360, 2); p.fill(0, 0, 640, 360, 0xFF5A6EA8); h.clear(); i = 0; java.util.List<Spawn> l = new java.util.ArrayList<>();
        for (String n : "chomp thrower crawler stack snapper squid leaper puffer bones mole ducker zapper urchin blob icicle roller wizard crab windup topper slider rat masky peekring flame mount switch jet stomper rope seesaw turner bubble blob_water palm bush prop hub logic blocks chunk leave".split(" ")) l.add(new Spawn(n, 0, 0, 0)); for (String k : "crate barrel ice rotor glow pow spring".split(" ")) l.add(new Spawn("cargo", 0, 0, 0).with("kind", k)); for (String k : "metal wood brick prize wings roulette talk signal ice".split(" ")) l.add(new Spawn("box", 0, 0, 0).with("kind", k)); l.add(new Spawn("masky", 0, 0, 0).with("kind", "floats").with("color", "blue")); l.add(new Spawn("switch", 0, 0, 0).with("kind", "p")); l.add(new Spawn("snapper", 0, 0, 0).with("kind", "spits"));
        for (Spawn s : l) { Thing t = Thing.of(s.type); float k = 34 / Math.max(1, Math.max(t.w, t.h)); if (s.type.matches("peekring|blob_water|stomper|seesaw|turner|rope|jet|blocks|chunk")) k = 8; h.push().move(34 + i % 12 * 52, -(50 + i / 12 * 62), 0).scale(k); if (s.type.equals("mole")) { Foe f = new Foe("mole", s); f.phase = 1; Models.foe(h, f, 20, -1); } else if (s.type.equals("blob")) { Foe f = new Foe("blob", s); f.phase = 1; f.vy = .1f; Models.foe(h, f, 20, -1); } else if (s.type.equals("ducker")) { Foe f = new Foe("ducker", s); f.turn = 1; Models.foe(h, f, 20, -1); } else Models.spawn(h, s, 0, 24, -1); h.pop(); h.tex(0).stage(0); i++; }
        i = 0; for (String n : "coin bluecoin spincoin fruit feather".split(" ")) h.thick(n, 30 + i++ * 40, -345, 0, 26, 3, -1); p.mesh(h, PlayView.flat(p).matrix()); p.save(a[0] + "/extras.png");
    }
}
