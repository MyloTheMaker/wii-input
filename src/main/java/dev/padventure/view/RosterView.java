package dev.padventure.view;

import dev.padventure.game.Badge;
import dev.padventure.game.Ctl;
import dev.padventure.game.Player;
import dev.padventure.game.Power;
import dev.padventure.pad.Pad;
import dev.padventure.pad.Pads;

/** Who's playing: press jump on a controller to join, then pick who you are and a badge. */
public final class RosterView extends View {
    private final Session s; private final boolean[] ready = new boolean[4]; private final int[] row = new int[4]; private int go;
    private static final int[] SEAT = {Ui.CORAL, Ui.SKY, Ui.MINT, Ui.SUN};
    public RosterView(Session s) { this.s = s; }
    @Override protected boolean menus() { return false; }
    @Override public void shown() { java.util.Arrays.fill(app.pads.seat, null); for (int i = 0; i < 4; i++) ready[i] = false; }
    @Override public void tick() {
        if (app.busy()) return;
        Pads p = app.pads;
        if (go > 0) { if (++go > 24) { go = -1; s.players = Math.max(1, count()); compact(); app.swap(new MapView(s)); } return; }
        for (Pad d : p.all) {
            int[][] m = p.map(d); int seat = p.seat(d); boolean jump = hit(d, m, 0) || hit(d, m, 9), back = hit(d, m, 10);
            if (seat < 0) {
                if (jump && time > 10) { for (int i = 0; i < 4; i++) if (p.seat[i] == null) { p.seat[i] = d.id; ready[i] = false; row[i] = 0; d.buzz(120); app.sound("join", 1 + i * .12f); for (Pad q : p.all) p.fresh.getOrDefault(q.id, new java.util.TreeSet<>()).clear(); break; } }
                else if (back && count() == 0) { app.sound("back"); app.back(); return; }
                continue;
            }
            Ctl c = p.ctl[seat];
            if (jump) { ready[seat] = true; app.sound("ok"); boolean all = true; for (int i = 0; i < 4; i++) if (p.seat[i] != null && !ready[i]) all = false; if (all) go = 1; }
            else if (back) { if (ready[seat]) ready[seat] = false; else p.seat[seat] = null; app.sound("back"); }
            else if (!ready[seat]) {
                if (c.hit(Ctl.UP) || c.hit(Ctl.DOWN)) { row[seat] = Math.floorMod(row[seat] + (c.hit(Ctl.UP) ? -1 : 1), 4); app.sound("tick"); }
                int dx = c.hit(Ctl.LEFT) ? -1 : c.hit(Ctl.RIGHT) ? 1 : 0;
                if (dx != 0) { app.sound("tick"); switch (row[seat]) { case 0 -> Session.at(s.save.who, seat, next("who", s.who(seat), dx, Player.WHO.length), 0); case 1 -> Session.at(s.save.badge, seat, Badge.values()[next("badge", s.badge(seat).ordinal(), dx, Badge.values().length)].name(), "NONE"); case 2 -> Session.at(s.save.hat, seat, next("hat", s.hat(seat), dx, dev.padventure.game.Unlock.HATS.length), 0); default -> Session.at(s.save.trail, seat, next("trail", s.trail(seat), dx, dev.padventure.game.Unlock.TRAILS.length), 0); } }
            }
        }
        for (int i = 0; i < 4; i++) if (p.seat[i] != null && p.by(p.seat[i]) == null) p.seat[i] = null;
    }
    /** the next one that's yours already */
    private int next(String kind, int v, int d, int n) { do v = Math.floorMod(v + d, n); while (!s.has(kind, v)); return v; }
    private boolean hit(Pad d, int[][] m, int a) { java.util.TreeSet<Integer> f = app.pads.fresh.get(d.id); if (f != null) for (int c : m[a]) if (f.contains(c)) return true; return false; }
    private int count() { int n = 0; for (String q : app.pads.seat) if (q != null) n++; return n; }
    /** no empty seats in between */
    private void compact() { String[] q = app.pads.seat; int k = 0; for (int i = 0; i < 4; i++) if (q[i] != null) { if (k != i) { q[k] = q[i]; q[i] = null; Session.at(s.save.who, k, s.who(i), 0); Session.at(s.save.badge, k, s.badge(i).name(), "NONE"); Session.at(s.save.hat, k, s.hat(i), 0); Session.at(s.save.trail, k, s.trail(i), 0); } k++; } }
    @Override public boolean key(int k, int mods) { if (k == 256) { if (count() == 0) app.back(); else { shown(); } return true; } return false; }
    @Override public boolean click(float x, float y, int b) { if (count() == 0 && time > 10) { for (Pad p : app.pads.all) if (p.layout == dev.padventure.pad.Layout.KEYS) { app.pads.seat[0] = p.id; app.sound("join"); } } else for (int i = 0; i < 4; i++) if (app.pads.seat[i] != null) { ready[i] = true; go = 1; } return true; }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; float t = time + a, W = g.w(), H = g.h();
        Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "sky", t * .03f, 6, t, 0); Cam c = new Cam(); c.wide = W / H; c.y = 8; c.z = 22; g.mesh(m, c.matrix());
        u.title("Who's playing?", Ui.SKY); Mesh h = app.hud.clear(); float w = Math.min(108, (W - 40) / 4), x0 = W / 2 - w * 2 - 9;
        for (int i = 0; i < 4; i++) {
            float x = x0 + i * (w + 6), y = 32, ht = H - 60; Pad p = app.pads.by(app.pads.seat[i]);
            g.fill(x, y, w, ht, p == null ? 0xA0141A33 : 0xF01B2344); g.fill(x, y, w, 3, p == null ? 0xFF33407A : SEAT[i]);
            if (p == null) { g.mid("P" + (i + 1), x + w / 2, y + ht / 2 - 18, 0xFF5C6AA8, 2); String[] l = u.wrap("Press jump to join", w - 16); for (int k = 0; k < l.length; k++) g.mid(l[k], x + w / 2, y + ht / 2 + 6 + k * 10, (int) (t / 30) % 2 == 0 ? Ui.CREAM : Ui.SOFT); continue; }
            int who = s.who(i); Badge b = s.badge(i);
            h.push().move(x + w / 2, -(y + 84), 0).scale(34).ry(.3 + Math.sin(t * .03f + i) * .25 + (ready[i] ? 0 : 0)); Models.Pose o = Models.stand(t + i * 30); if (ready[i]) { o.armR = -2.8f; o.headX = -.2f; } Models.person(h, Gfx.YOU + who, who == 0 && g.slim(), o, -1, Power.SMALL, t, s.hat(i)); h.pop(); h.tex(0); int tr = s.trail(i); if (tr > 0) for (int q = 0; q < 6; q++) { String[] n = Models.TRAIL[tr]; double an = t * .03 + q; h.flat(n[q % n.length], x + w / 2 + (float) Math.cos(an) * 34, -(y + 62) + (float) Math.sin(an * 1.3) * 26, -20, 9, 9, tr == 6 ? Models.rainbow(q / 6f) : -1); } h.tex(0);
            g.icon(p.layout.icon, x + w / 2 - 8, y + 7, 16, 16, SEAT[i]);
            float py = y + 88; String[] v = {Player.WHO[who], b.title, dev.padventure.game.Unlock.HATS[s.hat(i)], dev.padventure.game.Unlock.TRAILS[s.trail(i)]}; for (int r = 0; r < 4; r++) { boolean on = row[i] == r && !ready[i]; g.fill(x + 5, py + r * 14, w - 10, 13, on ? SEAT[i] : 0xFF2B3668); g.mid((on ? "< " : "") + v[r] + (on ? " >" : ""), x + w / 2, py + 3 + r * 14, on ? Ui.INK : Ui.CREAM, 1, false); }
            String tell = switch (row[i]) { case 0 -> Player.TRAIT[who]; case 1 -> b.about; case 2 -> "Only for looks"; default -> "Shows when you run"; }; String[] tl = u.wrap(tell, (w - 8) * 1.2f); for (int k = 0; k < Math.min(2, tl.length); k++) g.mid(tl[k], x + w / 2, py + 58 + k * 8, Ui.SOFT, .8f, false);
            if (ready[i]) { g.fill(x + 5, y + ht - 20, w - 10, 14, Ui.MINT); g.mid("Ready!", x + w / 2, y + ht - 17, Ui.INK, 1, false); } else g.mid(app.pads.prompt(p, 9) + ": ready", x + w / 2, y + ht - 17, SEAT[i]);
        }
        g.mesh(h, PlayView.flat(g).matrix());
        u.help(0, "Join / ready", 10, "Leave", 5, "/ down: character, badge, hat, trail");
    }
    @Override protected String music() { return "map"; }
}
