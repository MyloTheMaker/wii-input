package dev.padventure.view;

import dev.padventure.game.Adventure;
import dev.padventure.game.Level;
import dev.padventure.game.Save;
import dev.padventure.game.Sim;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** The main menu, with somebody playing behind it. */
public final class TitleView extends View {
    private PlayView show; private int which; private static List<String[]> runs;
    private static final int[] LOGO = {Ui.CORAL, Ui.SUN, Ui.MINT, Ui.SKY, Ui.GRAPE};
    private static List<String[]> runs() {
        if (runs == null) { runs = new ArrayList<>(); try (InputStream in = TitleView.class.getResourceAsStream("/assets/padventure/attract.txt")) { if (in != null) for (String l : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) if (!l.isBlank()) runs.add(l.trim().split(" ")); } catch (IOException e) { /* then nobody plays */ } }
        return runs;
    }
    private void start() {
        List<String[]> r = runs(); if (r.isEmpty()) return;
        String[] q = r.get(which++ % r.size()); Level l = app.demo().levels.get(q[0]); if (l == null) return;
        int[] moves = new int[q.length - 1]; for (int i = 0; i < moves.length; i++) moves[i] = Integer.parseInt(q[i + 1]);
        Session s = new Session(app, app.demo(), new Save(), -1); s.save.power.add("BIG");
        show = new PlayView(l, "", s, 0, null, (a, b) -> {}); show.app = quiet; show.robot = moves; show.shown();
    }
    /** the demo must not make noise */
    private App quiet;
    @Override public void shown() { if (quiet == null) { Host h = app.host; quiet = new App(new Host() {
        public void sound(String n, float v, float p) {} public void music(String n) {} public void volume(float a, float b) {} public java.nio.file.Path dir() { return h.dir(); } public void quit() {} public void folder(java.nio.file.Path p) {} public String clipboard(String s) { return ""; } public boolean key(int k) { return false; } public List<String> blocks(String f) { return List.of(); } public List<String> news() { return List.of(); } public void pair() {} public void log(String s) {}
    }, new dev.padventure.pad.Pads()); } if (show == null) start(); }
    @Override public void tick() { if (show == null) return; show.tick(); quiet.ui.press = 0; if (show.sim.done != null && show.sim.doneT > 60 || show.sim.lost || show.sim.time > (show.robot.length + 20) * 8) start(); }
    @Override public boolean key(int k, int mods) { if (k == 256) { back(); return true; } return k == -1; }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; float t = time + a, W = g.w(), H = g.h();
        if (show != null) { show.draw(g, a); } else { Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "meadow", 0, 6, t, 0); Cam c = new Cam(); c.wide = W / H; c.y = 6; c.z = 22; g.mesh(m, c.matrix()); }
        // a slanted panel on the left, like the side of a cabinet
        float pw = Math.min(190, W * .42f); for (int i = 0; i < 30; i++) { float y = i * H / 30; g.fill(0, y, pw - i * .9f, H / 30 + .6f, 0xE8141A33); g.fill(pw - i * .9f, y, 3, H / 30 + .6f, i % 10 < 5 ? Ui.CORAL : Ui.SUN); }
        Mesh m = app.hud.clear(); String n = "PADVENTURE"; float s = Math.min(4.4f, (W - 40) / Letters.wide(n)), in = Math.min(1, t / 40); in = 1 - (1 - in) * (1 - in) * (1 - in);
        m.push().move(16, -14 - 7 * s + (1 - in) * 90, 0).scale(s); Letters.draw(m, n, t, LOGO, true); m.pop(); g.mesh(m, PlayView.flat(g).matrix());
        List<String> name = new ArrayList<>(List.of("Play the story", "My adventures", "Collection", "Controllers", "Options")), about = new ArrayList<>(List.of("Unplugged: eight worlds, and a door that wants 80 medals", "Build your own, play a friend's, or import Wii levels", app.won().size() + " of " + dev.padventure.game.Unlock.ALL.stream().filter(q -> !q.free()).count() + " found", "Set up anything with buttons", "Sound, picture, hints and more")); if (app.host.encore()) { name.add("Encore Edition"); about.add("The rhythm game"); } name.add("Quit"); about.add(""); int n0 = name.size();
        int[] col = {Ui.CORAL, Ui.MINT, Ui.SUN, Ui.SKY, Ui.GRAPE, n0 > 6 ? Ui.CORAL : Ui.SOFT, Ui.SOFT}; float y = Math.max(16 + 7 * s + 18, H * .3f), step = Math.min(27, (H - y - 16) / n0);
        for (int i = 0; i < n0; i++) { float x = 14 + Math.max(0, 1 - (t - 10 - i * 5) / 14) * -200; if (u.button("t" + i, x, y + i * step, pw - 46, step - 4, name.get(i), col[i])) pick(name.get(i)); if (u.focus.equals("t" + i) && !about.get(i).isEmpty()) g.text(about.get(i), pw + 8, H - 16, Ui.CREAM, 1, true); }
        String p = app.pads.last == null ? app.pads.all.isEmpty() ? "No controller yet: the keyboard works too" : app.pads.all.size() == 1 ? app.pads.all.get(0).title() : app.pads.all.size() + " things to play with" : app.pads.last.title();
        if (!u.focus.startsWith("t") || u.focus.equals("t" + (n0 - 1))) { g.icon(app.pads.last == null ? "pad_retro" : app.pads.last.layout.icon, pw + 8, H - 20, 14, 14, -1); g.text(p, pw + 26, H - 16, Ui.CREAM, 1, true); }
    }
    private void pick(String s) { switch (s) { case "Play the story" -> app.to(new SlotsView(app.demo())); case "My adventures" -> app.to(new BrowseView()); case "Collection" -> app.to(new CollectionView()); case "Controllers" -> app.to(new PadsView()); case "Options" -> app.to(new OptionsView()); case "Encore Edition" -> app.host.openEncore(); default -> app.quit(); } }
    @Override public void back() { app.ui.focus = "t" + (app.host.encore() ? 6 : 5); }
}
