package dev.padventure.view;

import dev.padventure.game.Adventure;
import dev.padventure.game.Level;
import dev.padventure.game.World;
import java.util.ArrayList;
import java.util.List;

/** One adventure being made: its levels, worlds and scenes. */
public final class ProjectView extends View {
    private final Adventure a; private int tab; private String sure = ""; private float scroll; private boolean dirty; private String scene = null;
    public ProjectView(Adventure a) { this.a = a; }
    @Override protected String music() { return "edit"; }
    @Override public void gone() { app.store(a); app.cfg.author = a.author; }
    @Override public void back() { if (scene != null) scene = null; else app.back(); }
    @Override public boolean scroll(float x, float y, float d) { scroll = Math.max(0, scroll - d * 20); return true; }
    private boolean delete(String id, float x, float y) { if (app.ui.button("x" + id, x, y, 44, 18, sure.equals(id) ? "Sure?" : "Delete", Ui.CORAL)) { if (sure.equals(id)) { sure = ""; return true; } sure = id; } return false; }
    @Override public void draw(Gfx g, float p) {
        Ui u = app.ui; float t = time + p, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "sky", 0, 6, t, 0); Cam k = new Cam(); k.wide = W / H; k.y = 8; k.z = 22; g.mesh(m, k.matrix());
        u.title("Making: " + a.name, Ui.SUN); float x = 12, w = W - 24, y = 32; u.panel(x - 4, y - 3, w + 8, 21, Ui.SUN); g.text("Name", x + 2, y + 5, Ui.SOFT, 1, false); a.name = u.field("name", x + 32, y + 1, w / 2 - 40, a.name, "Name", 40); g.text("By", x + w / 2, y + 5, Ui.SOFT, 1, false); a.author = u.field("author", x + w / 2 + 16, y + 1, w / 2 - 20, a.author, "Your name", 30); y += 24;
        String[] tabs = {"Levels (" + a.levels.size() + ")", "Worlds (" + a.worlds.size() + ")", "Scenes (" + a.scenes.size() + ")"}; for (int i = 0; i < 3; i++) if (u.button("tab" + i, x + i * (w / 3), y, w / 3 - 4, 18, tabs[i], tab == i ? Ui.SKY : Ui.SOFT)) { tab = i; scroll = 0; scene = null; } g.fill(x + tab * (w / 3), y + 18, w / 3 - 4, 2, Ui.SKY); y += 25;
        float top = y, low = H - 42; int n = 0;
        if (scene != null) { lines(g, u, x, y, w, low); u.help(10, "Back"); return; }
        List<Runnable> later = new ArrayList<>(); g.clip(0, top, W, low - top + 2);
        if (tab == 0) for (Level l : a.levels.values()) { float yy = y + n++ * 21 - scroll; if (yy < top - 4 || yy > low - 16) continue; g.fill(x, yy, w, 19, 0xF01B2344); g.text(u.fit(l.name, w - 200), x + 6, yy + 6, Ui.CREAM, 1, false); if (u.button("e" + l.id, x + w - 184, yy, 40, 18, "Edit", Ui.MINT)) app.to(new EditView(a, l)); if (u.button("c" + l.id, x + w - 142, yy, 48, 18, "Copy", Ui.SKY)) later.add(() -> { String id = a.freeLevel(); Level c = Level.from(id, l.json()); c.name = l.name + " 2"; a.levels.put(id, c); }); if (delete(l.id, x + w - 46, yy)) later.add(() -> a.levels.remove(l.id)); boolean on = a.worlds.stream().anyMatch(q -> q.nodes.stream().anyMatch(e -> e.level.equals(l.id))); g.text(on ? "on map" : "not on a map", x + w - 92, yy + 6, on ? Ui.SOFT : Ui.CORAL, .7f, false); }
        if (tab == 1) for (int i = 0; i < a.worlds.size(); i++) { World v = a.worlds.get(i); float yy = y + n++ * 21 - scroll; if (yy < top - 4 || yy > low - 16) continue; int q = i; g.fill(x, yy, w, 19, 0xF01B2344); g.text((i + 1) + "", x + 6, yy + 6, Ui.SUN, 1, false); v.name = u.field("w" + i, x + 18, yy + 1, w - 170, v.name, "Name", 30); if (u.button("ew" + i, x + w - 142, yy, 60, 18, "Edit map", Ui.MINT, v.art.isEmpty(), v.art.isEmpty() ? null : "This map came with the mod, drawn as one piece. It can be played, not changed")) app.to(new WorldView(a, v)); if (a.worlds.size() > 1 && delete("w" + i, x + w - 46, yy)) later.add(() -> a.worlds.remove(q)); }
        if (tab == 2) { for (String s : new ArrayList<>(a.scenes.keySet())) { float yy = y + n++ * 21 - scroll; if (yy < top - 4 || yy > low - 16) continue; g.fill(x, yy, w, 19, 0xF01B2344); List<String> l = a.scenes.get(s); g.text(u.fit(s + "   " + (l.size() > 1 ? l.get(1) : ""), w - 300), x + 6, yy + 6, Ui.CREAM, 1, false); if (u.button("si" + s, x + w - 288, yy, 48, 18, a.intro.equals(s) ? "First *" : "First", Ui.SUN, true, "Shown when the adventure starts")) a.intro = a.intro.equals(s) ? "" : s; if (u.button("sl" + s, x + w - 238, yy, 48, 18, a.ending.equals(s) ? "Last *" : "Last", Ui.SUN, true, "After it, the credits. Set it as \"after\" of a level on a map")) a.ending = a.ending.equals(s) ? "" : s; if (u.button("ss" + s, x + w - 188, yy, 44, 18, "Watch", Ui.SKY)) app.to(new TalkView(l, null)); if (u.button("es" + s, x + w - 142, yy, 44, 18, "Edit", Ui.MINT)) { scene = s; scroll = 0; } if (delete("s" + s, x + w - 46, yy)) later.add(() -> a.scenes.remove(s)); } }
        g.unclip(); later.forEach(Runnable::run); scroll = Math.min(scroll, Math.max(0, n * 21 - (low - top)));
        if (u.button("new", x, H - 40, 130, 18, tab == 0 ? "New level" : tab == 1 ? "New world" : "New scene", Ui.MINT)) { if (tab == 0) { String id = a.freeLevel(); a.levels.put(id, Level.fresh(id, "Level " + (a.levels.size() + 1))); } else if (tab == 1) { World v = Adventure.fresh("", "").worlds.get(0); v.name = "World " + (a.worlds.size() + 1); v.nodes.removeIf(q -> !q.id.equals("start")); v.paths.clear(); a.worlds.add(v); } else { int i = 1; while (a.scenes.containsKey("scene" + i)) i++; a.scenes.put("scene" + i, new ArrayList<>(List.of("@meadow", "dot: Hello!"))); } }
        if (u.button("save", x + w - 90, H - 40, 90, 18, "Save", Ui.SUN)) { if (app.store(a)) app.toast("Saved"); } u.help(9, "Pick", 10, "Back");
    }
    private static final String[] WHO = {"dot", "gizmo", "volta", "surge", "driller", "clog", "frostbyte", "gearhead", "blackout", "gust", "unplug", "you"};
    private void lines(Gfx g, Ui u, float x, float y, float w, float low) {
        List<String> l = new ArrayList<>(a.scenes.get(scene)); a.scenes.put(scene, l); int most = (int) ((low - y - 4) / 19), from = Math.min((int) (scroll / 19), Math.max(0, l.size() - most)); scroll = from * 19;
        for (int i = from; i < Math.min(l.size(), from + most); i++) {
            float yy = y + (i - from) * 19; String s = l.get(i); boolean place = s.startsWith("@"); int c = s.indexOf(':'); String who = place ? "@" : c > 0 ? s.substring(0, c) : "dot", text = place ? s.substring(1) : c > 0 ? s.substring(c + 1).trim() : s;
            if (place) { int d = u.pick("l" + i, x, yy, w - 22, "Place", EditView.nice(text), null); if (d != 0) { java.util.List<String> th = java.util.Arrays.asList(dev.padventure.game.Area.THEMES); l.set(i, "@" + th.get(Math.floorMod(th.indexOf(text) + d, th.size()))); } }
            else { if (u.button("q" + i, x, yy, 62, 17, TalkView.name(who), Ui.SKY)) { java.util.List<String> q = java.util.Arrays.asList(WHO); who = q.get(Math.floorMod(q.indexOf(who) + 1, q.size())); } text = u.field("l" + i, x + 66, yy, w - 90, text, "What they say", 300); l.set(i, who + ": " + text); }
            if (u.button("r" + i, x + w - 18, yy, 18, 17, "x", Ui.CORAL)) { l.remove(i); break; }
        }
        float by = g.h() - 40; if (u.button("addl", x, by, 100, 18, "Add a line", Ui.MINT)) { l.add("dot: "); scroll = 1e6f; } if (u.button("addp", x + 104, by, 100, 18, "Change place", Ui.SKY)) { l.add("@meadow"); scroll = 1e6f; } if (u.button("watch", x + 208, by, 70, 18, "Watch", Ui.SUN)) app.to(new TalkView(l, null)); if (u.button("done", x + w - 80, by, 80, 18, "Done", Ui.CORAL)) scene = null;
    }
}
