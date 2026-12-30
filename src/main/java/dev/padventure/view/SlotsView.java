package dev.padventure.view;

import dev.padventure.game.Adventure;
import dev.padventure.game.Save;

/** Which saved game. */
public final class SlotsView extends View {
    private final Adventure adv; private final Save[] s = new Save[3]; private int wipe = -1;
    public SlotsView(Adventure a) { adv = a; }
    @Override public void shown() { for (int i = 0; i < 3; i++) s[i] = app.save(i); }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; float t = time + a, W = g.w(), H = g.h();
        Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "night", t * .02f, 6, t, 0); Cam c = new Cam(); c.wide = W / H; c.y = 8; c.z = 22; g.mesh(m, c.matrix());
        u.title("Pick a save", Ui.CORAL); g.text(adv.name, W - g.width(adv.name) - 12, 9, Ui.SOFT, 1, false);
        float w = Math.min(130, (W - 60) / 3), x0 = W / 2 - w * 1.5f - 12; Mesh h = app.hud.clear();
        for (int i = 0; i < 3; i++) {
            float x = x0 + i * (w + 12), y = 52, ht = 130; Save q = s[i]; int col = new int[]{Ui.CORAL, Ui.SUN, Ui.MINT}[i];
            int hit = u.spot("s" + i, x, y, w, ht); boolean on = hit > 0; if (on) y -= 4;
            // a cartridge
            g.fill(x + 3, y + 5, w, ht, 0x80080C1E); g.fill(x, y, w, ht, on ? 0xFF3A477F : 0xFF2B3668); for (int k = 0; k < 7; k++) g.fill(x + 12 + k * (w - 24) / 7, y, (w - 24) / 14, 9, 0xFF1B2344);
            g.fill(x + 8, y + 16, w - 16, 58, col); g.fill(x + 8, y + 16, w - 16, 3, Mesh.shade(col, 1.25f)); g.fill(x + 26, y + ht - 5, w - 52, 5, 0xFFFFC93C);
            g.text(String.valueOf(i + 1), x + 13, y + 22, Ui.INK, 1.6f, false);
            if (q == null) { g.mid("New game", x + w / 2, y + 88, Ui.CREAM); g.mid(adv.name, x + w / 2, y + 101, Ui.SOFT); }
            else {
                h.push().move(x + w / 2 + 8, -(y + 74), 0).scale(26).ry(.35 + Math.sin(t * .03f + i) * .2); Models.person(h, Gfx.YOU + (q.who.isEmpty() ? 0 : q.who.get(0)), g.slim(), Models.stand(t + i * 40), -1, dev.padventure.game.Power.SMALL, t, q.hat.isEmpty() ? 0 : q.hat.get(0)); h.pop(); h.tex(0);
                Adventure o = q.adventure.equals(adv.id) ? adv : null; String where = o == null ? q.adventure : q.finished ? "Finished!" : o.worlds.get(Math.min(o.worlds.size() - 1, q.world)).name;
                g.mid(u.fit(where, w - 8), x + w / 2, y + 82, Ui.CREAM); g.mid((o == null ? "" : q.percent(o) + "%   ") + q.medals() + " medals", x + w / 2, y + 94, Ui.SUN); g.mid(q.lives + " lives   " + q.coins + " coins", x + w / 2, y + 106, Ui.SOFT);
            }
            if (hit == 2) { Save v = q != null && q.adventure.equals(adv.id) ? q : null; if (q != null && v == null) { app.toast("This save is from another adventure. Clear it first"); } else { if (v == null) v = new Save(); app.sound("ok"); app.to(new RosterView(new Session(app, adv, v, i))); } }
            if (q != null && u.button("d" + i, x + 20, 52 + ht + 10, w - 40, 17, wipe == i ? "Really?" : "Clear", Ui.SOFT)) { if (wipe == i) { app.save(i, null); wipe = -1; shown(); } else wipe = i; }
        }
        g.mesh(h, PlayView.flat(g).matrix());
        u.help(9, "Pick", 10, "Back");
    }
}
