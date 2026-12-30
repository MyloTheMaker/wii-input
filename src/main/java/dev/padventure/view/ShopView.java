package dev.padventure.view;

import dev.padventure.game.Ctl;
import dev.padventure.game.Unlock;
import java.util.ArrayList;
import java.util.List;

/** The medal shop: badges, hats and trails for medals, and something for the road for coins. */
public final class ShopView extends View {
    private final Session s; private final List<Unlock> goods = new ArrayList<>(); private static final String[] ROAD = {"life", "heart", "rotor", "seal", "shell", "hammer"}; private static final int[] COST = {40, 10, 25, 25, 25, 25}; private int at; private String said = "gizmo: Medals for the shiny things, coins for the rest. No haggling.";
    public ShopView(Session s) { this.s = s; for (Unlock u : Unlock.ALL) if (u.price > 0) goods.add(u); }
    @Override protected String music() { return "map"; }
    @Override protected boolean menus() { return false; }
    private int count() { return goods.size() + ROAD.length; }
    @Override public void tick() { if (app.busy()) return; Ctl c = app.pads.menu; int w = at; if (c.hit(Ctl.LEFT)) at--; if (c.hit(Ctl.RIGHT)) at++; if (c.hit(Ctl.UP)) at -= 7; if (c.hit(Ctl.DOWN)) at += 7; at = Math.floorMod(at, count()); if (at != w) app.sound("tick"); if (c.hit(Ctl.OK) || c.hit(Ctl.JUMP)) buy(); if (c.hit(Ctl.BACK)) { app.sound("back"); s.store(); app.back(); } }
    private void no(String t) { app.sound("locked"); said = "gizmo: " + t; }
    private void buy() {
        if (at < goods.size()) { Unlock u = goods.get(at); if (app.won().contains(u.id)) { no("You've got that one already. Suits you."); return; } if (s.save.purse() < u.price) { no("That's " + u.price + " medals. You've got " + s.save.purse() + " to spend."); return; } s.save.spent += u.price; s.save.bought.add(u.id); s.store(); app.won().add(u.id); app.keepWon(); said = "gizmo: Pleasure doing business!"; app.open(new PrizeView(List.of(u))); return; }
        int i = at - goods.size(); if (s.save.coins < COST[i]) { no("That's " + COST[i] + " coins. You've got " + s.save.coins + "."); return; } s.save.coins -= COST[i]; app.sound("grow"); if (i == 0) s.save.lives++; else for (int p = 0; p < s.players; p++) Session.at(s.save.reserve, p, ROAD[i], ""); said = i == 0 ? "gizmo: One more life. Don't spend it all at once." : "gizmo: It's in your spare slot. {ITEM} drops it."; s.store();
    }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "cave", 0, 6, t, .3f); Cam c = new Cam(); c.wide = W / H; c.y = 8; c.z = 22; g.mesh(m, c.matrix()); u.title("Medal shop", Ui.GRAPE);
        Mesh h = app.hud.clear(); h.thick("medal", W - 100, -12, 0, 14, 2, -1); g.text(String.valueOf(s.save.purse()), W - 90, 8, Ui.CREAM, 1, false); h.push().move(W - 46, -12, 0).ry(t * .06f).scale(14); Models.coin(h, -1); h.pop(); g.text(String.valueOf(s.save.coins), W - 36, 8, Ui.CREAM, 1, false);
        float z = 50, x0 = W / 2 - z * 3.5f; for (int i = 0; i < count(); i++) { float x = x0 + i % 7 * z, y = 34 + i / 7 * 66; boolean good = i < goods.size(), have = good && app.won().contains(goods.get(i).id); int hit = u.spot("g" + i, x, y, z - 4, 60); if (hit > 0 && at != i) at = i; if (hit == 2) buy(); g.fill(x, y, z - 4, 60, i == at ? Ui.GRAPE : 0xFF33407A); g.fill(x + 1.5f, y + 1.5f, z - 7, 57, 0xFF252F5C); int cost = good ? goods.get(i).price : COST[i - goods.size()];
            h.push().move(x + z / 2 - 2, -(y + 24), 0); if (good) PrizeView.show(h, g, goods.get(i), t + i * 7, .4f); else { h.ry(Math.sin(t * .04f + i) * .4); h.thick(ROAD[i - goods.size()], 0, 0, 0, 26, 4, -1); } h.pop(); g.mid(have ? "Yours" : cost + (good ? " medals" : " coins"), x + z / 2 - 2, y + 49, have ? Ui.MINT : good ? Ui.SUN : Ui.CREAM, .8f, false); }
        String n = at < goods.size() ? goods.get(at).title + ": " + PrizeView.about(goods.get(at)) : dev.padventure.game.Thing.of(ROAD[at - goods.size()]).title + ": " + dev.padventure.game.Thing.of(ROAD[at - goods.size()]).about; g.mid(u.fit(n, W - 20), W / 2, 170, Ui.CREAM);
        float y = H - 72; u.panel(20, y, W - 40, 44, Ui.GRAPE); h.push().move(42, -(y + 40), 0).scale(19).ry(.4); Models.who(h, "gizmo", t, -1); h.pop(); h.tex(0); int k = 0; for (String l : u.wrap(TalkView.fill(app, said.substring(7)), W - 120)) g.text(l, 68, y + 13 + k++ * 10, Ui.CREAM, 1, false);
        g.mesh(h, PlayView.flat(g).matrix()); u.help(9, "Buy", 10, "Leave");
    }
}
