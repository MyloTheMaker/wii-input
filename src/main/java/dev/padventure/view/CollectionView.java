package dev.padventure.view;

import dev.padventure.game.Ctl;
import dev.padventure.game.Unlock;
import java.util.List;

/** Everything there is to win, what you have, and how to get the rest. */
public final class CollectionView extends View {
    private static final String[] KIND = {"who", "badge", "hat", "trail"}, NAME = {"Characters", "Badges", "Hats", "Trails"}; private static final int[] COL = {Ui.CORAL, Ui.SKY, Ui.SUN, Ui.GRAPE};
    private int tab, at;
    @Override protected String music() { return "map"; }
    @Override protected boolean menus() { return false; }
    @Override public void tick() {
        if (app.busy()) return; Ctl c = app.pads.menu; int n = Unlock.in(KIND[tab]).size(), was = at + tab * 100;
        if (c.hit(Ctl.LEFT)) at--; if (c.hit(Ctl.RIGHT)) at++; if (c.hit(Ctl.DOWN)) { if (at + 6 < n) at += 6; else { tab = (tab + 1) % 4; at = 0; } } if (c.hit(Ctl.UP)) { if (at >= 6) at -= 6; else { tab = (tab + 3) % 4; at = 0; } }
        n = Unlock.in(KIND[tab]).size(); at = Math.floorMod(at, n); if (was != at + tab * 100) app.sound("tick"); if (c.hit(Ctl.BACK)) { app.sound("back"); app.back(); }
    }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "night", t * .02f, 6, t, .2f); Cam c = new Cam(); c.wide = W / H; c.y = 8; c.z = 22; g.mesh(m, c.matrix()); u.title("Collection", Ui.SUN);
        long all = Unlock.ALL.stream().filter(q -> !q.free()).count(), got = Unlock.ALL.stream().filter(q -> !q.free() && app.won().contains(q.id)).count(); String s = got + " of " + all; g.text(s, W - g.width(s) - 12, 9, Ui.CREAM, 1, false);
        for (int i = 0; i < 4; i++) if (u.button("k" + i, 12 + i * 78, 31, 74, 17, NAME[i], i == tab ? COL[i] : Ui.SOFT)) { tab = i; at = 0; }
        List<Unlock> l = Unlock.in(KIND[tab]); Mesh h = app.hud.clear(); float s0 = 46;
        for (int i = 0; i < l.size(); i++) {
            Unlock q = l.get(i); float x = 12 + i % 6 * (s0 + 4), y = 54 + i / 6 * (s0 + 4); boolean have = q.free() || app.won().contains(q.id); int hit = u.spot("c" + i, x, y, s0, s0); if (hit > 0 && at != i) at = i;
            g.fill(x, y, s0, s0, i == at ? COL[tab] : 0xFF33407A); g.fill(x + 1.5f, y + 1.5f, s0 - 3, s0 - 3, have ? 0xFF252F5C : 0xFF171E3E);
            if (have) { h.push().move(x + s0 / 2, -(y + s0 / 2), 0); PrizeView.show(h, g, q, t + i * 9, .42f); h.pop(); } else g.mid("?", x + s0 / 2, y + 14, 0xFF46549A, 2);
        }
        Unlock q = l.get(Math.min(at, l.size() - 1)); boolean have = q.free() || app.won().contains(q.id); float x = 12 + 6 * (s0 + 4) + 6, w = W - x - 12; u.panel(x, 54, w, H - 80, COL[tab]);
        if (have) { h.push().move(x + w / 2, -108, 0); PrizeView.show(h, g, q, t, .85f); h.pop(); } else g.mid("?", x + w / 2, 92, 0xFF46549A, 4);
        float y = 158; for (String e : u.wrap(have || q.kind.equals("badge") ? q.title : "Not found yet", w - 12)) { g.mid(e, x + w / 2, y, Ui.CREAM, 1.1f, false); y += 11; } y += 3; for (String e : u.wrap(have || q.kind.equals("badge") ? PrizeView.about(q) : "", w - 12)) { g.mid(e, x + w / 2, y, Ui.SOFT, .9f, false); y += 9; } y += 4; if (!q.free()) for (String e : u.wrap(q.how + (q.price > 0 ? ": " + q.price + " medals" : ""), w - 12)) { g.mid(e, x + w / 2, y, have ? Ui.MINT : Ui.SUN, .9f, false); y += 9; }
        g.mesh(h, PlayView.flat(g).matrix()); u.help(5, "/ others: look around", 10, "Back");
    }
}
