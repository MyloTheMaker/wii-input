package dev.padventure.view;

/** After the last scene. */
public final class CreditsView extends View {
    private final Session s;
    public CreditsView(Session s) { this.s = s; }
    @Override protected String music() { return "win"; }
    @Override public void back() { app.home(TitleView.class); }
    @Override protected boolean menus() { return time > 120; }
    @Override public void draw(Gfx g, float a) {
        float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "night", t * .05f, 8, t, .6f); Cam c = new Cam(); c.wide = W / H; c.y = 8; c.z = 22; g.mesh(m, c.matrix());
        Mesh h = app.hud.clear(); String n = "THE END"; float z = 5; h.push().move(W / 2 - Letters.wide(n) * z / 2, -90, 0).scale(z); Letters.draw(h, n, t, new int[]{Ui.CORAL, Ui.SUN, Ui.MINT, Ui.SKY, Ui.GRAPE}, true); h.pop();
        for (int i = 0; i < dev.padventure.game.Player.WHO.length; i++) { h.push().move(W / 2 + (i - 5.5f) * 38, -(H - 44) + Math.abs((float) Math.sin(t * .1f + i)) * 12, 0).scale(22).ry(Math.sin(t * .05f + i) * .5); Models.Pose o = Models.stand(t); o.armLz = o.armRz = 2.4f + (float) Math.sin(t * .2f + i) * .3f; Models.person(h, Gfx.YOU + i, i == 0 && g.slim(), o, -1, dev.padventure.game.Power.SMALL, t); h.pop(); h.tex(0); }
        g.mesh(h, PlayView.flat(g).matrix());
        g.mid("Thanks for playing " + s.adv.name + "!", W / 2, 106, Ui.CREAM, 1.3f); int most = 0; for (var l : s.adv.levels.values()) for (var q : l.areas) for (var e : q.things) if (e.type.equals("medal")) most++; g.mid(s.save.medals() + " of " + most + " medals found", W / 2, 124, Ui.SUN);
        if (time > 120) { g.mid("Now make your own: My adventures, in the main menu", W / 2, 138, Ui.SOFT); if (app.ui.button("end", W / 2 - 60, H - 30, 120, 18, "Main menu", Ui.CORAL)) back(); }
    }
}
