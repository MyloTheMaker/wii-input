package dev.padventure.view;

import dev.padventure.game.Adventure;
import dev.padventure.game.Ctl;
import dev.padventure.game.J;
import dev.padventure.game.Save;
import dev.padventure.pad.Pads;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** The game from the outside: a stack of views, and what they share. */
public final class App {
    public final Host host; public final Pads pads; public final Config cfg; public final Ui ui = new Ui();
    private final List<View> views = new ArrayList<>();
    public final Mesh mesh = new Mesh(), hud = new Mesh();
    private float fade = 1; private Runnable then; private String playing = null;
    public int ticks; private String toast = ""; private int toastT;
    /** which way the stick has been pushed in a menu, and for how long */
    private int still, dir, hush;

    public App(Host host, Pads pads) { this.host = host; this.pads = pads; ui.app = this; cfg = new Config(host.dir(), pads); host.volume(cfg.music, cfg.sounds); moves(null); }
    /** where the numbers are kept that were read out of somebody's own copy of the Wii game */
    private Path numbers() { return host.dir().resolve("wii-moves.json"); }
    /** Looks for the game's program among those files and folders, or next to the ones brought before, and reads how Mario moves. Says whether it's known now. */
    public boolean moves(List<Path> from) {
        dev.padventure.game.Feel.wanted = cfg.mario; List<Path> l = new ArrayList<>(); if (from != null) l.addAll(from);
        try { if (from == null && Files.exists(numbers())) { dev.padventure.game.Feel.now = dev.padventure.game.Feel.from(J.read(Files.readString(numbers()))); if (dev.padventure.game.Feel.now.beasts) return true; } Path g = host.dir().resolve("wii-game.txt"); if (Files.exists(g)) l.add(Path.of(Files.readString(g).trim())); } catch (IOException | RuntimeException e) { /* look for it again */ }
        for (Path p : l) { Path d = program(p); if (d != null) try { dev.padventure.game.Feel f = dev.padventure.game.Feel.read(Files.readAllBytes(d)); if (f == null) continue; f.meet(Files.readAllBytes(d), rel(d)); dev.padventure.game.Feel.now = f; Config.write(numbers(), J.write(f.json())); host.log("Read how Mario moves out of " + d + ", speeds " + f.speeds + ", jumps and falls " + f.falls); return true; } catch (IOException | RuntimeException e) { host.log("Can't read " + d + ": " + e); } }
        return from != null && Files.exists(numbers());
    }
    /** the other file with enemies in it, somewhere beside the program */
    private static byte[] rel(Path dol) { for (Path r = dol.toAbsolutePath().getParent(), e = r; r != null && e.getNameCount() - r.getNameCount() < 3; r = r.getParent()) for (String s : new String[]{"files/rels/", "rels/", ""}) for (String x : new String[]{"d_enemiesNP.rel", "d_enemiesNP.rel.LZ"}) { Path q = r.resolve(s + x); if (Files.isRegularFile(q)) try { return dev.padventure.wii.Arc.unpack(Files.readAllBytes(q)); } catch (IOException | RuntimeException w) { return null; } } return null; }
    private static Path program(Path p) {
        if (Files.isRegularFile(p)) return p.getFileName().toString().toLowerCase().endsWith(".dol") ? p : null; if (!Files.isDirectory(p)) return null;
        for (Path d = p.toAbsolutePath(); d != null && d.getNameCount() > 0 && p.toAbsolutePath().getNameCount() - d.getNameCount() < 3; d = d.getParent()) for (String s : new String[]{"sys/main.dol", "main.dol", "DATA/sys/main.dol"}) if (Files.isRegularFile(d.resolve(s))) return d.resolve(s);
        try (var w = Files.walk(p, 4)) { return w.filter(q -> q.getFileName().toString().equalsIgnoreCase("main.dol")).findFirst().orElse(null); } catch (IOException | java.io.UncheckedIOException e) { return null; }
    }
    public View top() { return views.isEmpty() ? null : views.get(views.size() - 1); }
    public void open(View v) { v.app = this; views.add(v); ui.focus = ""; ui.typing = ""; v.shown(); }
    /** with a wipe in between */
    public void go(Runnable r) { if (then == null) { then = r; sound("whoosh"); } }
    public void to(View v) { go(() -> open(v)); }
    public void swap(View v) { go(() -> { View o = views.remove(views.size() - 1); o.gone(); open(v); }); }
    public void back() { if (views.size() <= 1) { quit(); return; } if (top().over()) pop(); else go(this::pop); }
    public void pop() { if (views.isEmpty()) return; View v = views.remove(views.size() - 1); v.gone(); ui.focus = ""; ui.typing = ""; if (top() != null) top().shown(); }
    /** back to the last view of that kind */
    public void home(Class<? extends View> c) { go(() -> { while (views.size() > 1 && !c.isInstance(top())) { View v = views.remove(views.size() - 1); v.gone(); } ui.focus = ""; if (top() != null) top().shown(); }); }
    public void quit() { closed(); host.quit(); }
    /** the window went away, however that happened */
    public void closed() { for (View v : views) v.gone(); cfg.save(pads); host.music(""); playing = null; }
    public void reopened() { playing = null; }
    public void sound(String n) { sound(n, 1); }
    public void sound(String n, float pitch) { host.sound(n, 1, pitch); }
    public void toast(String s) { toast = s; toastT = 200; }

    public void tick() {
        ticks++;
        if (toastT > 0) toastT--;
        if (then != null) { fade += .09f; if (fade >= 1) { fade = 1; Runnable r = then; then = null; r.run(); } } else if (fade > 0) fade = Math.max(0, fade - .07f);
        View v = top();
        if (v == null) return;
        String m = v.music(); if (!m.equals(playing)) { playing = m; host.music(m); }
        Ctl c = pads.menu;
        if (then == null && v.menus()) {
            int d = c.held & (Ctl.UP | Ctl.DOWN | Ctl.LEFT | Ctl.RIGHT);
            if (d != 0 && d == dir) { if (++still > 22 && still % 5 == 0) ui.press |= d; } else { still = 0; if (d != 0) ui.press |= d & ~dir | c.pressed & d; dir = d; }
            ui.press |= c.pressed & ~(Ctl.UP | Ctl.DOWN | Ctl.LEFT | Ctl.RIGHT);
            if (c.hit(Ctl.BACK) && ui.typing.isEmpty()) { ui.press &= ~Ctl.BACK; if (!v.key(-1, 0)) { sound("back"); v.back(); } }
        } else { dir = 0; still = 0; }
        if (v.over() && views.size() > 1) views.get(views.size() - 2).time++;
        if (hush > 0) { hush--; ui.press = 0; }
        v.time++;
        v.tick();
        for (Ctl q : pads.ctl) q.seen();
        c.seen();
    }
    public void draw(Gfx g, float a) {
        View v = top();
        if (v == null) return;
        int from = views.size() - 1;
        while (from > 0 && views.get(from).over()) from--;
        for (int i = from; i < views.size(); i++) { boolean on = i == views.size() - 1; ui.live = on && then == null; if (on) ui.begin(g); else { ui.g = g; } int p = ui.press; boolean cl = ui.clicked, r = ui.right; float w = ui.wheel; if (!on) { ui.press = 0; ui.clicked = ui.right = false; ui.wheel = 0; } views.get(i).draw(g, a); if (on) ui.end(); else { ui.press = p; ui.clicked = cl; ui.right = r; ui.wheel = w; } if (top() != v) break; }
        if (toastT > 0) { float w = g.width(toast) + 20, y = Math.min(0, toastT > 180 ? (180 - toastT) : 0) + Math.min(0, toastT - 20); g.fill(g.w() / 2f - w / 2, 28 + y, w, 16, Ui.SUN); g.mid(toast, g.w() / 2f, 32 + y, Ui.INK, 1, false); }
        // stripes that close and open again
        if (fade > 0) { int n = 9; for (int i = 0; i < n; i++) { float k = Math.max(0, Math.min(1, fade * 1.7f - i * .7f / n)), h = g.h() / (float) n + .6f; float w = g.w() * k; g.fill(i % 2 == 0 ? 0 : g.w() - w, i * g.h() / (float) n, w, h, 0xFF141A33); if (k > 0 && k < 1) g.fill(i % 2 == 0 ? w : g.w() - w - 4, i * g.h() / (float) n, 4, h, i % 3 == 0 ? Ui.CORAL : i % 3 == 1 ? Ui.SUN : Ui.SKY); } }
    }
    public boolean key(int k, int mods) {
        View v = top();
        if (v == null) return false;
        if (!ui.typing.isEmpty()) { if (k == 256 || k == 257 || k == 335) { ui.typing = ""; hush = 14; } else if (k == 259) ui.erase++; else if (k == 86 && (mods & 10) != 0) ui.typed.append(host.clipboard(null).replaceAll("[\\p{Cntrl}]", "")); return true; }
        return v.key(k, mods);
    }
    public void typed(char c) { if (!ui.typing.isEmpty() && c >= ' ' && c != 127) ui.typed.append(c); }
    public boolean busy() { return then != null; }

    // ---------------------------------------------------------------- files
    private Adventure demo;
    public Adventure demo() { if (demo == null) try (InputStream in = App.class.getResourceAsStream("/assets/padventure/unplugged.json")) { demo = Adventure.read("unplugged", new String(in.readAllBytes(), StandardCharsets.UTF_8)); } catch (IOException e) { throw new IllegalStateException(e); } return demo; }
    /** somebody dropped files on the window */
    public void dropped(List<Path> l) { if (busy() || top() == null || l.isEmpty()) return; if (top() instanceof ImportView v) { v.read(l); return; } if (top() instanceof TitleView || top() instanceof BrowseView) { ImportView v = new ImportView(); go(() -> { open(v); v.read(l); }); } else toast("Go to My adventures first to import levels"); }
    /** the pictures an imported adventure brought with it */
    public Path pack(String id) { return folder().resolve(id + ".pack"); }
    public void art(Adventure a) {
        shown = a; boolean story = a.id.equals("unplugged"); String k = story && (cfg.dress || cfg.cast > 0) ? look() : null; Art.use(story ? k == null ? null : pack(k) : pack(a.id)); Skins.cast = story ? k == null || cfg.cast == 0 ? 0 : cfg.first : cfg.guests ? cfg.first : 0; wanted = k != null && cfg.dress ? k : ""; Stage.wears = null;
        if (!wanted.isEmpty()) dress(k);
    }
    private Adventure shown; private volatile String wanted = ""; private String known = ""; private dev.padventure.wii.Dress dress; public volatile Thread learning;
    /** the settings for it have changed */
    public void redress() { if (shown != null) art(shown); }
    /** what was imported with pictures of its own */
    public List<String> looks() { List<String> l = mine(); l.removeIf(s -> !Files.exists(pack(s))); return l; }
    /** whose blocks and people the story borrows: the chosen one, or else the newest */
    public String look() { List<String> l = looks(); if (l.contains(cfg.look)) return cfg.look; String best = null; long most = -1; for (String s : l) try { long t = Files.getLastModifiedTime(pack(s)).toMillis(); if (t > most) { most = t; best = s; } } catch (IOException e) { /* the next one */ } return best; }
    /** Finds out how its blocks go together. That takes a second or two, so it's done on the side and kept. */
    private synchronized void dress(String id) {
        Path f = folder().resolve(id + ".json"), keep = host.dir().resolve("wii-look.json"); String mark; try { mark = "1/" + id + "/" + Files.getLastModifiedTime(f).toMillis(); } catch (IOException e) { return; }
        if (known.equals(mark)) { Stage.wears = dress; return; } if (learning != null) return;
        Thread t = new Thread(() -> { dev.padventure.wii.Dress d = null; try { if (Files.exists(keep)) { java.util.Map<String, Object> m = J.map(J.read(Files.readString(keep))); if (J.str(m.get("mark"), "").equals(mark)) d = dev.padventure.wii.Dress.from(m.get("dress")); } if (d == null) { d = dev.padventure.wii.Dress.learn(Adventure.read(id, Files.readString(f))); java.util.Map<String, Object> m = new java.util.LinkedHashMap<>(); m.put("mark", mark); m.put("dress", d.json()); Config.write(keep, J.write(m)); } } catch (IOException | RuntimeException e) { host.log("Can't dress the story: " + e); }
            boolean again; synchronized (this) { dress = d; known = mark; learning = null; again = !wanted.isEmpty() && !wanted.equals(id); if (wanted.equals(id)) Stage.wears = d; } if (again) dress(wanted); }, "Padventure blocks"); t.setDaemon(true); learning = t; t.start();
    }
    public Path folder() { return host.dir().resolve("adventures"); }
    public List<String> mine() {
        List<String> l = new ArrayList<>();
        try { Files.createDirectories(folder()); try (DirectoryStream<Path> d = Files.newDirectoryStream(folder(), "*.json")) { for (Path p : d) l.add(p.getFileName().toString().replaceAll("\\.json$", "")); } } catch (IOException e) { host.log("Can't list adventures: " + e); }
        l.sort(String::compareToIgnoreCase);
        return l;
    }
    /** big ones take a moment to read, so they're kept until their file changes */
    private final java.util.Map<String, Object[]> big = new java.util.HashMap<>();
    public Adventure load(String id) { if (id.equals("unplugged")) return demo(); try { Path f = folder().resolve(id + ".json"); long at = Files.getLastModifiedTime(f).toMillis(); Object[] k = big.get(id); if (k != null && (Long) k[0] == at) return (Adventure) k[1]; Adventure a = Adventure.read(id, Files.readString(f)); if (Files.size(f) > 1 << 20) big.put(id, new Object[]{at, a}); return a; } catch (IOException | RuntimeException e) { host.log("Can't read " + id + ": " + e); toast("Couldn't read \"" + id + "\": " + e.getMessage()); return null; } }
    private java.util.TreeSet<String> won;
    /** what's been won so far, in any save */
    public java.util.TreeSet<String> won() {
        if (won == null) { won = new java.util.TreeSet<>(); try { Path f = host.dir().resolve("won.json"); if (Files.exists(f)) for (Object o : J.list(J.read(Files.readString(f)))) won.add(J.str(o, "")); } catch (IOException | RuntimeException e) { host.log("Can't read what was won: " + e); }
            for (int i = 0; i < 3; i++) { Save s = save(i); if (s != null && s.adventure.equals("unplugged")) dev.padventure.game.Unlock.look(s, won); } }
        return won;
    }
    public void keepWon() { try { Config.write(host.dir().resolve("won.json"), J.write(new ArrayList<Object>(won()))); } catch (IOException e) { toast("Saving didn't work: " + e.getMessage()); } }
    /** Looks what's new, and shows it. */
    public void prizes(Save s, String extra) { List<dev.padventure.game.Unlock> l = s.adventure.equals("unplugged") ? dev.padventure.game.Unlock.look(s, won()) : new ArrayList<>(); if (extra != null && dev.padventure.game.Unlock.of(extra) != null && won().add(extra)) l.add(dev.padventure.game.Unlock.of(extra)); if (l.isEmpty()) return; keepWon(); open(new PrizeView(l)); }
    /** which of an imported adventure's files go with it */
    public boolean store(Adventure a, dev.padventure.wii.Find.Packer p) { try { if (p != null && !p.empty()) p.write(pack(a.id)); } catch (IOException e) { host.log("Can't keep the pictures: " + e); toast("Saving didn't work: " + e.getMessage()); return false; } return store(a); }
    public boolean store(Adventure a) { try { Config.write(folder().resolve(a.id + ".json"), a.write()); return true; } catch (IOException e) { host.log("Can't save: " + e); toast("Saving didn't work: " + e.getMessage()); return false; } }
    public String fresh(String name) { String b = name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", ""); if (b.isEmpty()) b = "adventure"; if (b.equals("unplugged")) b = "my-unplugged"; String s = b; for (int i = 2; Files.exists(folder().resolve(s + ".json")); i++) s = b + "-" + i; return s; }
    public Path own(String id) { return host.dir().resolve("saves").resolve("own-" + id + ".json"); }
    public Save saveOf(String id) { try { Save s = Files.exists(own(id)) ? Save.from(J.read(Files.readString(own(id)))) : null; return s != null && s.adventure.equals(id) ? s : null; } catch (IOException | RuntimeException e) { return null; } }
    public void saveOf(String id, Save s) { try { Config.write(own(id), J.write(s.json())); } catch (IOException e) { toast("Saving didn't work: " + e.getMessage()); } }
    private Path slot(int i) { return host.dir().resolve("saves").resolve("slot" + (i + 1) + ".json"); }
    public Save save(int i) { try { return Files.exists(slot(i)) ? Save.from(J.read(Files.readString(slot(i)))) : null; } catch (IOException | RuntimeException e) { return null; } }
    public void save(int i, Save s) { if (i < 0) return; try { if (s == null) Files.deleteIfExists(slot(i)); else Config.write(slot(i), J.write(s.json())); } catch (IOException e) { toast("Saving didn't work: " + e.getMessage()); } }
}
