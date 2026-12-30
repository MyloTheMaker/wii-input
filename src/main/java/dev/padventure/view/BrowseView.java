package dev.padventure.view;

import dev.padventure.game.Adventure;
import dev.padventure.game.Save;
import java.util.ArrayList;
import java.util.List;

/** Adventures of your own, and those you were given. */
public final class BrowseView extends View {
    private List<String> ids = List.of(); private final List<Adventure> all = new ArrayList<>(); private int on, sure = -1; private float scroll;
    @Override public void shown() { all.clear(); ids = new ArrayList<>(app.mine()); ids.removeIf(i -> { Adventure a = app.load(i); if (a != null) all.add(a); return a == null; }); ids.add(0, "unplugged"); all.add(0, app.demo()); on = Math.min(on, all.size() - 1); sure = -1; }
    @Override protected String music() { return "map"; }
    @Override public boolean scroll(float x, float y, float d) { scroll = Math.max(0, Math.min(Math.max(0, all.size() * 26 - 150), scroll - d * 20)); return true; }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "meadow", 0, 6, t, 0); Cam k = new Cam(); k.wide = W / H; k.y = 8; k.z = 22; g.mesh(m, k.matrix());
        u.title("My adventures", Ui.MINT); float lw = W * .5f - 16; g.clip(0, 30, W, H - 50);
        for (int i = 0; i < all.size(); i++) { float y = 34 + i * 26 - scroll; if (y < 10 || y > H - 24) continue; Adventure q = all.get(i); boolean me = i == on; int s = u.spot("a" + i, 10, y, lw, 24); g.fill(10, y, lw, 23, me ? Ui.MINT : s > 0 ? 0xFF33407A : 0xF01B2344); g.text(u.fit(q.name, lw - 14), 17, y + 4, me ? Ui.INK : Ui.CREAM, 1, false); g.text(u.fit((i == 0 ? "The story that comes with the game" : q.author.isEmpty() ? "By you" : "By " + q.author) + ", " + q.levels.size() + (q.levels.size() == 1 ? " level" : " levels"), lw - 14), 17, y + 13, me ? 0xFF1F5A45 : Ui.SOFT, .85f, false); if (s == 2) { on = i; sure = -1; app.sound("tick"); } }
        g.unclip(); float x = lw + 22, w = W - x - 12, y = 34; Adventure q = all.get(on); boolean demo = on == 0; u.panel(x, y, w, H - 54, Ui.MINT); g.text(u.fit(q.name, w - 16), x + 8, y + 9, Ui.CREAM, 1.2f, false); y += 22; x += 8; w -= 16; float bw = (w - 6) / 2;
        if (u.button("play", x, y, w, 19, "Play it", Ui.CORAL)) { if (q.worlds.get(0).nodes.stream().noneMatch(n -> n.kind.equals("level") || n.kind.equals("fort"))) app.toast("Put a level on its map first"); else app.to(demo ? new SlotsView(q) : new RosterView(Session.own(app, q))); } y += 21;
        if (u.button("edit", x, y, w, 19, demo ? "Make a copy to change" : "Change it", Ui.SUN)) { if (demo) copy(q); else app.to(new ProjectView(q)); } y += 21;
        if (u.button("new", x, y, bw, 19, "New", Ui.MINT, true, "Starts with one world and one level")) { String id = app.fresh("My adventure"); Adventure n = Adventure.fresh(id, "My adventure"); n.author = app.cfg.author; if (app.store(n)) app.to(new ProjectView(n)); }
        if (u.button("copy", x + bw + 6, y, bw, 19, "Duplicate", Ui.SKY)) copy(q); y += 21;
        if (u.button("out", x, y, bw, 19, "Copy as text", Ui.GRAPE, true, "Puts the whole adventure on the clipboard, to send to a friend")) { app.host.clipboard(q.write()); app.toast("Copied. A friend can paste it here"); }
        if (u.button("in", x + bw + 6, y, bw, 19, "Paste one", Ui.GRAPE, true, "From text a friend sent you")) { try { String s = app.host.clipboard(null); Adventure n = Adventure.read("x", s); n.id = app.fresh(n.name); if (app.store(n)) { shown(); on = Math.max(0, ids.indexOf(n.id)); app.toast("Added " + n.name); } } catch (RuntimeException e) { app.toast("There's no adventure on the clipboard"); app.sound("bump"); } } y += 21;
        if (u.button("wii", x, y, w, 19, "Import Wii levels and mods", Ui.MINT, true, "For New Super Mario Bros. Wii, with their pictures, models, music and maps, out of files you have")) app.to(new ImportView()); y += 21;
        if (u.button("dir", x, y, bw, 19, "Open folder", Ui.SOFT, true, "Every adventure is one file. Drop others in here")) app.host.folder(app.folder());
        if (u.button("del", x + bw + 6, y, bw, 19, sure == on ? "Really delete?" : "Delete", Ui.CORAL, !demo, null)) { if (sure != on) sure = on; else { try { java.nio.file.Files.deleteIfExists(app.folder().resolve(q.id + ".json")); Art.use(null); java.nio.file.Files.deleteIfExists(app.pack(q.id)); java.nio.file.Files.deleteIfExists(app.own(q.id)); } catch (java.io.IOException e) { app.toast("That didn't work: " + e.getMessage()); } shown(); } }
        u.help(9, "Pick", 10, "Back");
    }
    private void copy(Adventure q) { Adventure n = Adventure.read("x", q.write()); n.name = q.name + " (copy)"; n.id = app.fresh(n.name); try { if (java.nio.file.Files.exists(app.pack(q.id))) { java.nio.file.Files.createDirectories(app.folder()); java.nio.file.Files.copy(app.pack(q.id), app.pack(n.id), java.nio.file.StandardCopyOption.REPLACE_EXISTING); } } catch (java.io.IOException e) { app.toast("Its pictures couldn't be copied: " + e.getMessage()); } if (app.store(n)) { shown(); on = Math.max(0, ids.indexOf(n.id)); } }
}
