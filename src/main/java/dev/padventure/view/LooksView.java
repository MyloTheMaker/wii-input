package dev.padventure.view;

import dev.padventure.wii.Find;
import dev.padventure.wii.Pack;
import java.io.IOException;
import java.util.List;

/** What the story borrows from the Wii game: its blocks, its people, or both. */
public final class LooksView extends View {
    private static final String[] WHO = {"Padventure's own", "Mario", "Luigi", "Toad", "The other Toad"}, FILE = {"", "Mario", "Luigi", "Kinopio", "Kinopio"};
    private List<String> all = List.of(); private String at = ""; private final boolean[] have = new boolean[5];
    @Override protected String music() { return "map"; }
    @Override public void shown() { all = app.looks(); look(); }
    @Override public void gone() { app.cfg.save(app.pads); app.redress(); }
    private void look() { String s = app.look(); at = s == null ? "" : s; java.util.Arrays.fill(have, false); have[0] = true; if (s != null) try (Pack p = new Pack(app.pack(s))) { boolean moves = p.has(Find.Kind.OBJECT, "P_rcha"); for (int i = 1; i < 5; i++) have[i] = moves && p.has(Find.Kind.OBJECT, FILE[i]); } catch (IOException e) { /* then there's nobody in it */ } }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; Config c = app.cfg; float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "meadow", 0, 6, t, 0); Cam k = new Cam(); k.wide = W / H; k.y = 8; k.z = 22; g.mesh(m, k.matrix());
        u.title("Mario's looks", Ui.CORAL); float w = Math.min(320, W - 40), x = W / 2 - w / 2, y = 46;
        if (all.isEmpty()) { u.panel(x - 10, y - 8, w + 20, 84, Ui.CORAL); g.mid("The story can wear Mario's blocks, and you can play it as Mario.", W / 2, y + 6, Ui.CREAM, 1, false); g.mid("That needs your own Wii game or a mod for it, imported first.", W / 2, y + 20, Ui.CREAM, 1, false); if (u.button("import", x + 40, y + 42, w - 80, 20, "Import the Wii game", Ui.SUN)) app.to(new ImportView()); u.help(9, "Pick", 10, "Back"); return; }
        u.panel(x - 10, y - 8, w + 20, 104, Ui.CORAL); int d;
        c.dress = u.toggle("dress", x, y, w, "Mario's blocks in the story", c.dress, "Ground, blocks, coins and what's far behind. The levels stay the same");
        if ((d = u.pick("cast", x, y + 24, w, "Play the story as", WHO[c.cast], "Other players take the next ones in line")) != 0) c.cast = Math.floorMod(c.cast + d, 5);
        if ((d = u.pick("from", x, y + 48, w, "Taken from", at, "Everything you imported that has pictures of its own")) != 0) { c.look = all.get(Math.floorMod(all.indexOf(at) + d, all.size())); look(); }
        if (!have[c.cast]) g.mid(have[1] ? WHO[c.cast] + " didn't come along. Import it again, until then it's Mario" : "There's nobody to play as in this one", W / 2, y + 76, Ui.SUN, 1, false);
        u.help(9, "Change", 10, "Back");
    }
}
