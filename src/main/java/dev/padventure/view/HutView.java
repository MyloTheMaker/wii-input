package dev.padventure.view;

import dev.padventure.game.Ctl;
import dev.padventure.game.Power;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The prize hut: remember where things were before the blocks turned over. */
public final class HutView extends View {
    private final Session s; private final List<String> in = new ArrayList<>(List.of("heart", "fire", "ice", "wing", "life", "coins", "drill", "bomb")); private int at, picks = 2; private final boolean[] open = new boolean[8]; private int t0 = 0;
    public HutView(Session s) { this.s = s; for (int i = 1; i < 8; i++) { List<String> all = List.of("fire", "ice", "wing", "life", "coins", "drill", "bomb", "rotor", "seal", "shell", "hammer", "mimic"); String p; do p = all.get((int) (Math.random() * all.size())); while (in.indexOf(p) >= 0 && in.indexOf(p) < i); in.set(i, p); } Collections.shuffle(in); }
    @Override protected boolean menus() { return false; }
    @Override protected String music() { return "map"; }
    private boolean showing() { return t0 < 150; }
    @Override public void tick() {
        if (app.busy()) return; t0++; Ctl c = app.pads.ctl[0];
        if (showing()) return;
        if (picks == 0) { if (t0 > 100000 + 80 || t0 < 100000) { if (t0 < 100000) t0 = 100000; else { s.store(); app.back(); } } return; }
        int dx = c.hit(Ctl.LEFT) ? -1 : c.hit(Ctl.RIGHT) ? 1 : 0; if (dx != 0) { at = at / 4 * 4 + Math.floorMod(at % 4 + dx, 4); app.sound("tick"); } if (c.hit(Ctl.UP) || c.hit(Ctl.DOWN)) { at = (at + 4) % 8; app.sound("tick"); }
        if (c.hit(Ctl.JUMP) || c.hit(Ctl.OK)) pick();
    }
    private void pick() {
        if (open[at] || picks == 0 || showing()) return; open[at] = true; picks--; String p = in.get(at); app.sound("medal");
        switch (p) { case "life" -> s.save.lives++; case "coins" -> { s.save.coins += 30; if (s.save.coins >= 100) { s.save.coins -= 100; s.save.lives++; } }
            default -> { for (int i = 0; i < s.players; i++) if (s.power(i) == Power.SMALL || s.power(i) == Power.BIG && !p.equals("heart")) Session.at(s.save.power, i, Power.by(p).name(), "SMALL"); else Session.at(s.save.reserve, i, p, ""); } }
    }
    @Override public boolean click(float x, float y, int b) { for (int i = 0; i < 8; i++) { float[] q = where(i, W, H); if (Math.abs(x - q[0]) < 22 && Math.abs(y - q[1]) < 22) { at = i; pick(); } } return true; }
    private float W, H;
    private static float[] where(int i, float W, float H) { return new float[]{W / 2 + (i % 4 - 1.5f) * 58, H * .4f + (i / 4) * 62}; }
    @Override public boolean key(int k, int mods) { if (k == 256 || k == -1) { if (!app.busy()) { s.store(); app.back(); } return true; } return false; }
    @Override public void draw(Gfx g, float a) {
        W = g.w(); H = g.h(); float t = time + a; Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "desert", 0, 6, t, .5f); Cam c = new Cam(); c.wide = W / H; c.y = 8; c.z = 22; g.mesh(m, c.matrix());
        app.ui.title("Prize hut", Ui.SUN); g.mid(showing() ? "Look closely..." : picks > 0 ? "Where was what? " + picks + (picks == 1 ? " try" : " tries") + " left" : "Enjoy!", W / 2, 38, Ui.CREAM, 1.4f);
        Mesh h = app.hud.clear();
        for (int i = 0; i < 8; i++) { float[] q = where(i, W, H); float turn = showing() ? Math.max(0, Math.min(1, (t0 - 118 + a - i * 2) / 16)) : 1; boolean see = open[i] || turn < .5f; h.push().move(q[0], -q[1] + (i == at && !showing() && picks > 0 ? 3 + (float) Math.sin(t * .15f) * 2 : 0), 0).ry(turn * Math.PI + Math.PI + Math.sin(t * .03f + i) * .1); if (see) { if (in.get(i).equals("coins")) { h.push().scale(34); Models.coin(h, -1); h.pop(); } else h.thick(in.get(i), 0, 0, 0, 34, 6, -1); } else h.cube(0, 0, 0, 34, 34, 34, "prize0", i == at ? -1 : 0xFFD8D8E8); h.pop(); }
        g.mesh(h, PlayView.flat(g).matrix()); app.ui.help(0, "Pick", 10, "Leave");
    }
}
