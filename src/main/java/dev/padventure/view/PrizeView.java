package dev.padventure.view;

import dev.padventure.game.Ctl;
import dev.padventure.game.Unlock;
import java.util.List;

/** Something new! One at a time. */
public final class PrizeView extends View {
    private final List<Unlock> l; private int at; private float since;
    public PrizeView(List<Unlock> l) { this.l = l; }
    @Override protected boolean over() { return true; }
    @Override protected boolean menus() { return false; }
    @Override protected String music() { return "win"; }
    @Override public void shown() { since = time; app.sound("prize"); }
    @Override public void tick() { Ctl c = app.pads.menu; if (time - since > 40 && (c.hit(Ctl.OK) || c.hit(Ctl.JUMP) || c.hit(Ctl.BACK))) next(); }
    @Override public boolean click(float x, float y, int b) { if (time - since > 20) next(); return true; }
    @Override public boolean key(int k, int mods) { if (k == 256 || k == -1) { if (k == 256) next(); return true; } return false; }
    private void next() { if (++at >= l.size()) { at = l.size() - 1; app.pop(); } else { since = time; app.sound("prize"); } }
    @Override public void draw(Gfx g, float a) {
        Unlock u = l.get(at); float W = g.w(), H = g.h(), t = time + a, s = time - since + a, k = 1 - (float) Math.pow(1 - Math.min(1, s / 22), 3); g.fill(0, 0, W, H, 0xC0101630);
        for (int i = 0; i < 16; i++) { double q = t * .008 + i * Math.PI / 8; float r = 150 * k; for (int n = 0; n < 9; n++) g.fill(W / 2 + (float) Math.cos(q) * r * n / 9 - 4 - n, H * .42f + (float) Math.sin(q) * r * n / 9 - 4 - n, 8 + n * 2, 8 + n * 2, Mesh.fade(i % 2 == 0 ? Ui.SUN : Ui.CORAL, .22f)); }
        Mesh m = app.hud.clear(); m.push().move(W / 2, -H * .42f, 40).scale(k); show(m, g, u, t, 1); m.pop(); g.mesh(m, PlayView.flat(g).matrix());
        g.mid(what(u), W / 2, H * .68f, Ui.SUN, 1.2f); g.mid(u.title, W / 2, H * .74f, Ui.CREAM, 2); g.mid(about(u), W / 2, H * .83f, Ui.SOFT); if (s > 40 && (int) (t / 20) % 2 == 0) g.mid(app.pads.prompt(9), W / 2, H * .91f, Ui.SUN);
    }
    static String what(Unlock u) { return switch (u.kind) { case "who" -> "Somebody new to play as!"; case "badge" -> "A new badge!"; case "hat" -> "A new hat!"; default -> "A new trail!"; }; }
    static String about(Unlock u) { return switch (u.kind) { case "who" -> dev.padventure.game.Player.TRAIT[u.number]; case "badge" -> dev.padventure.game.Badge.values()[u.number].about; case "hat" -> "Wear it from the screen where players join"; default -> "Follows you when you're fast"; }; }
    /** a picture of it, about 90 points high */
    static void show(Mesh m, Gfx g, Unlock u, float t, float size) {
        m.push().scale(size);
        switch (u.kind) {
            case "who" -> { m.move(0, -44, 0).scale(48).ry(Math.sin(t * .04f) * .6); Models.Pose o = Models.stand(t); o.armR = -2.8f; Models.person(m, Gfx.YOU + u.number, u.number == 0 && g.slim(), o, -1, dev.padventure.game.Power.SMALL, t); m.tex(0); }
            case "badge" -> { m.ry(Math.sin(t * .05f) * .5); m.thick("badge_" + dev.padventure.game.Badge.values()[u.number].name().toLowerCase(), 0, 0, 0, 62, 8, -1); }
            case "hat" -> { m.move(0, -26, 0).scale(64).ry(t * .03f); if (u.number == 0) m.box(-.25f, 0, -.25f, .25f, .5f, .25f, "hidden", -1); else Models.hat(m, u.number, t, -1); }
            default -> { for (int i = 0; i < 7; i++) { String[] q = Models.TRAIL[u.number]; float k = (t * .012f + i / 7f) % 1; m.flat(u.number == 0 ? "hidden" : q[i % q.length], (k - .5f) * 96, (float) Math.sin(k * 7 + i) * 16 - 9, i, 20, 20, u.number == 6 ? Models.rainbow(k) : -1); } }
        }
        m.pop();
    }
}
