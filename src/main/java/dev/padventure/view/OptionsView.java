package dev.padventure.view;

public final class OptionsView extends View {
    @Override protected String music() { return "map"; }
    @Override public void gone() { app.cfg.save(app.pads); }
    private static float move(float v, int d) { return Math.max(0, Math.min(1, Math.round(v * 10 + d) / 10f)); }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; Config c = app.cfg; float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "deep", 0, 6, t, 0); Cam k = new Cam(); k.wide = W / H; k.y = 8; k.z = 22; g.mesh(m, k.matrix());
        u.title("Options", Ui.GRAPE); float w = Math.min(300, W - 40), x = W / 2 - w / 2, y = 42; u.panel(x - 10, y - 8, w + 20, 196, Ui.GRAPE); int d;
        if ((d = u.pick("music", x, y, w, "Music", Math.round(c.music * 100) + "%", null)) != 0) { c.music = move(c.music, d); app.host.volume(c.music, c.sounds); }
        if ((d = u.pick("sounds", x, y + 20, w, "Sounds", Math.round(c.sounds * 100) + "%", null)) != 0) { c.sounds = move(c.sounds, d); app.host.volume(c.music, c.sounds); app.sound("coin"); }
        c.shake = u.toggle("shake", x, y + 40, w, "Shaking picture", c.shake, "When something heavy lands");
        c.buzz = u.toggle("buzz", x, y + 60, w, "Rumble", c.buzz, "On controllers this mod reads directly: Wii, Switch, GameCube adapter");
        c.hints = u.toggle("hints", x, y + 80, w, "Hints at doors", c.hints, null);
        c.direct = u.toggle("direct", x, y + 100, w, "Read controllers directly", c.direct, "Needed for Wii Remotes, Joy-Cons, the GameCube adapter and others. Turn it off if another program should have them");
        c.mario = u.toggle("mario", x, y + 120, w, "Mario's own moves", c.mario, "In imported levels: speeds, jumps and slopes of the Wii game. Exact when its own files were imported. Off: Padventure's own way"); dev.padventure.game.Feel.wanted = c.mario;
        boolean f = app.host.fullscreen(), n = u.toggle("full", x, y + 140, w, "Whole screen", f, null); if (n != f) app.host.fullscreen(n);
        if (u.button("looks", x, y + 162, w / 2 - 4, 18, "Mario's looks", Ui.CORAL, true, "Play the story with Mario's blocks, or as Mario, or both")) app.to(new LooksView());
        if (u.button("sys", x + w / 2 + 4, y + 162, w / 2 - 4, 18, "Picture and window", Ui.SKY, true, "Resolution, frame rate, vsync, sound device")) app.host.system();
        u.help(9, "Change", 10, "Back");
    }
}
