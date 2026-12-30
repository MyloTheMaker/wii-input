package dev.padventure.view;

import dev.padventure.game.Wii;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Bringing in levels from New Super Mario Bros. Wii: drop files on the window, or say where they are. */
public final class ImportView extends View {
    private String where = ""; private volatile String doing; private volatile Wii.Pile done; private volatile String wrong; private Wii.Pile shown; private List<String> notes = List.of();
    @Override protected String music() { return "edit"; }
    @Override protected boolean menus() { return doing == null; }
    @Override public void back() { if (doing == null) app.back(); }
    /** where the game's own files were the last time somebody brought them, so a mod can use them later */
    private Path remembered() { return app.host.dir().resolve("wii-game.txt"); }
    private Path game() { try { Path p = Files.exists(remembered()) ? Path.of(Files.readString(remembered()).trim()) : null; return p != null && Files.isDirectory(p.resolve("Object")) ? p : null; } catch (IOException | InvalidPathException e) { return null; } }
    private Path folder() { return app.host.dir().resolve("import"); }
    public void read(List<Path> l) {
        if (l.size() == 1 && l.get(0).toString().toLowerCase().endsWith(".dol")) { app.toast(app.moves(l) ? "Now imported levels move like your game" : "Nothing about moving was found in there"); return; }
        if (doing != null || l.isEmpty()) return; doing = "Looking..."; wrong = null; shown = null;
        Thread t = new Thread(() -> { try { List<Path> from = new ArrayList<>(l); Path game = game(); if (game != null) from.add(game); Wii.Pile p = Wii.pile(from, s -> doing = s, l); if (p.game != null && !p.game.equals(game)) Files.writeString(remembered(), p.game.toString()); p.adventure.id = app.fresh(p.adventure.name); doing = "Keeping its pictures and music..."; if (!app.store(p.adventure, p.pack)) throw new IOException("It couldn't be saved. Is there enough room on the disk?"); p.pack = null; p.notes.add(0, app.moves(from) ? "How Mario moves" + (dev.padventure.game.Feel.now.beasts ? " and how fast his enemies go were" : " was") + " read out of your game" : "The game's program wasn't there, so moving is close to the original, but not exact. Drop sys/main.dol from the extracted disc here"); if (p.sets + p.models + p.songs > 0) p.notes.add(0, "Along with the levels came " + p.sets + " tilesets, " + p.models + " models and " + p.songs + " songs"); if (p.whole) p.notes.add(0, "This is the whole game, sorted into its own worlds"); done = p; } catch (IOException e) { wrong = e.getMessage(); } catch (RuntimeException | OutOfMemoryError e) { app.host.log("Import: " + e); wrong = "Something in there can't be read"; } }, "Padventure import"); t.setDaemon(true); t.start();
    }
    public boolean finished() { return doing == null && (shown != null || wrong != null); }
    @Override public void tick() {
        if (wrong != null && doing != null) { doing = null; app.sound("bump"); }
        if (done != null) { Wii.Pile p = done; done = null; doing = null; shown = p; notes = new ArrayList<>(new java.util.LinkedHashSet<>(p.notes)); app.sound("medal"); }
    }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "sky", 0, 6, t, 0); Cam k = new Cam(); k.wide = W / H; k.y = 8; k.z = 22; g.mesh(m, k.matrix()); u.title("Import the Wii game and its mods", Ui.MINT);
        float w = Math.min(420, W - 24), x = W / 2 - w / 2, y = 34; u.panel(x, y, w, 96, Ui.MINT); float ty = y + 9;
        for (String p : new String[]{"Drop the whole game, taken apart by Dolphin, or a mod for it on this window, as a folder or a .zip. Its levels, pictures, models, music, names and world maps come along. Single .arc levels work too.", "Mods only hold what they change. For the rest, drop your own copy's files once: Dolphin can take them out (the game's properties, Filesystem, Extract Entire Disc). Where they are is remembered for the next mod, and how Mario moves is read out of them.", "What a mod does with its own program code can't come along; its enemies and gadgets turn into what's most like them here."}) { for (String l : u.wrap(p, w - 16)) { g.text(l, x + 8, ty, Ui.CREAM, 1, false); ty += 9.5f; } ty += 3; }
        y = 138; where = u.field("where", x, y, w - 74, where, "...or type where the folder is", 300); if (u.button("read", x + w - 70, y - 1, 70, 18, "Read it", Ui.SUN, doing == null, null)) { try { Path p = Path.of(where.trim().replaceAll("^\"|\"$", "")); if (where.isBlank() || !Files.exists(p)) wrong = "There's nothing there"; else read(List.of(p)); } catch (InvalidPathException e) { wrong = "That isn't a place on this computer"; } }
        y += 22; if (u.button("dir", x, y, w / 2 - 3, 18, "Open the import folder", Ui.SKY)) { try { Files.createDirectories(folder()); } catch (IOException e) { wrong = e.getMessage(); } app.host.folder(folder()); } if (u.button("indir", x + w / 2 + 3, y, w / 2 - 3, 18, "Read what's in it", Ui.SKY, doing == null, null)) { if (Files.isDirectory(folder())) read(List.of(folder())); else wrong = "It's still empty"; }
        y += 26; float h = H - y - 22; u.panel(x, y, w, h, wrong != null ? Ui.CORAL : Ui.SUN);
        if (doing != null) { g.mid(doing, W / 2, y + h / 2 - 8, Ui.CREAM, 1.2f); for (int i = 0; i < 5; i++) g.fill(W / 2 - 24 + i * 10, y + h / 2 + 8 - (float) Math.abs(Math.sin(t * .12 + i * .7)) * 6, 6, 6, i % 2 == 0 ? Ui.CORAL : Ui.SUN); }
        else if (wrong != null) { int n = 0; for (String l : u.wrap(wrong, w - 20)) g.mid(l, W / 2, y + 14 + n++ * 10, Ui.CREAM); }
        else if (shown != null) {
            g.text(shown.good + (shown.good == 1 ? " level" : " levels") + " in \"" + shown.adventure.name + "\"", x + 8, y + 8, Ui.MINT, 1.2f, false); float ny = y + 22; for (String s : notes) { for (String l : u.wrap("- " + s, w - 16)) { if (ny > y + h - 26) break; g.text(l, x + 8, ny, Ui.SOFT, .9f, false); ny += 9; } }
            if (u.button("play", x + w - 156, y + 5, 72, 16, "Play", Ui.CORAL)) app.to(new RosterView(Session.own(app, shown.adventure))); if (u.button("edit", x + w - 80, y + 5, 72, 16, "Change it", Ui.SUN)) app.to(new ProjectView(shown.adventure));
        } else g.mid("Nothing read yet", W / 2, y + h / 2 - 4, Ui.SOFT);
        u.help(9, "Pick", 10, "Back");
    }
}
