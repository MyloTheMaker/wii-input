package dev.padventure.view;

import dev.padventure.game.Adventure;
import dev.padventure.game.Ctl;
import dev.padventure.game.World;
import java.util.ArrayList;
import java.util.List;

/** The editor for overworlds: paint land, put places on it, and join them up. From above or in 3D. */
public final class WorldView extends View {
    private static final String[] LAND = {"Sea", "Grass", "Sand", "Hill", "Rocks", "Trees", "Snow"}; private static final int[] COL = {0xFF3F9FE8, 0xFF63C74D, 0xFFF4D27A, 0xFF3F9A3A, 0xFF7C8CA6, 0xFF2F7A3A, 0xFFF4FAFF};
    private final Adventure adv; private final World w; private int brush = -1; private float cx, cy, dist = 24, turn; private boolean three; private World.Node on; private World.Path road; private boolean join, down; private Gfx last; private int[] hover;
    public WorldView(Adventure a, World w) { adv = a; this.w = w; cx = w.w / 2f; cy = w.h / 2f; }
    @Override protected String music() { return "edit"; }
    @Override public void gone() { app.store(adv); }
    private Cam cam(Gfx g) { Cam c = new Cam(); c.wide = g.w() / (float) g.h(); c.fov = 40; float k = turn * turn * (3 - 2 * turn); c.pitch = -1.5f + k * .72f; c.x = cx; c.y = -(float) Math.sin(c.pitch) * dist; c.z = cy + (float) Math.cos(c.pitch) * dist; return c; }
    private float[] under(float x, float y) { if (last == null) return null; float[] r = cam(last).ray(x / last.w() * 2 - 1, 1 - y / last.h() * 2); if (r[4] >= -1e-4) return null; float t = -r[1] / r[4]; return new float[]{r[0] + r[3] * t, r[2] + r[5] * t}; }
    private boolean panel(float x, float y) { return x < 96 || y < 24 || x > last.w() - 132 && (on != null || road != null) || y > last.h() - 14; }
    private World.Node at(float x, float y) { World.Node b = null; double d = .8; for (World.Node n : w.nodes) { double q = Math.hypot(n.x - x, n.y - y); if (q < d) { d = q; b = n; } } return b; }
    private World.Path near(float x, float y) { World.Path b = null; double d = .5; for (World.Path p : w.paths) { List<int[]> q = w.points(p); for (int i = 0; i + 1 < q.size(); i++) { float ax = q.get(i)[0], ay = q.get(i)[1], bx = q.get(i + 1)[0], by = q.get(i + 1)[1], l = (bx - ax) * (bx - ax) + (by - ay) * (by - ay), t = l == 0 ? 0 : Math.max(0, Math.min(1, ((x - ax) * (bx - ax) + (y - ay) * (by - ay)) / l)); double e = Math.hypot(ax + (bx - ax) * t - x, ay + (by - ay) * t - y); if (e < d) { d = e; b = p; } } } return b; }
    @Override public boolean click(float x, float y, int b) {
        if (last == null || panel(x, y)) return false; float[] q = under(x, y); if (q == null) return true; down = true;
        World.Node n = at(q[0], q[1]); int c = Math.round(q[0]), r = Math.round(q[1]);
        if (b == 2) { hover = null; return true; }
        if (b == 1) { if (n != null && !n.id.equals("start")) { w.nodes.remove(n); w.paths.removeIf(p -> p.a.equals(n.id) || p.b.equals(n.id)); on = null; app.sound("shatter"); } else { World.Path p = near(q[0], q[1]); if (p != null) { w.paths.remove(p); road = null; app.sound("shatter"); } } down = false; return true; }
        if (join && on != null) { if (n != null && n != on) { World.Node o = on; if (w.paths.stream().noneMatch(p -> p.a.equals(o.id) && p.b.equals(n.id) || p.b.equals(o.id) && p.a.equals(n.id))) { World.Path p = new World.Path(); p.a = on.id; p.b = n.id; p.by = on.kind.equals("level") || on.kind.equals("fort") || on.kind.equals("boss") ? "normal" : "free"; w.paths.add(p); road = p; } on = null; join = false; app.sound("unlock"); } down = false; return true; }
        if (brush >= 0) { paint(c, r); return true; }
        if (n != null) { on = n; road = null; app.sound("tick"); return true; }
        World.Path p = near(q[0], q[1]); if (p != null) { road = p; on = null; down = false; app.sound("tick"); return true; }
        if (c >= 0 && r >= 0 && c < w.w && r < w.h && on == null && road == null) { World.Node k = new World.Node(); k.id = w.free(); k.x = c; k.y = r; for (String l : adv.levels.keySet()) if (adv.worlds.stream().noneMatch(v -> v.nodes.stream().anyMatch(e -> e.level.equals(l)))) { k.level = l; break; } w.nodes.add(k); on = k; app.sound("tick"); } else { on = null; road = null; }
        return true;
    }
    private void paint(int x, int y) { if (x >= 0 && y >= 0 && x < w.w && y < w.h && brush >= 0) w.land[y * w.w + x] = "~.,^#*o".charAt(brush); }
    @Override public void drag(float x, float y, int b, float dx, float dy) { if (b == 2) { cx -= dx * dist * .0027f; cy -= dy * dist * .0027f; return; } if (!down) return; float[] q = under(x, y); if (q == null) return; if (brush >= 0) paint(Math.round(q[0]), Math.round(q[1])); else if (on != null) { on.x = Math.max(0, Math.min(w.w - 1, Math.round(q[0]))); on.y = Math.max(0, Math.min(w.h - 1, Math.round(q[1]))); } }
    @Override public void release(float x, float y, int b) { down = false; }
    @Override public boolean scroll(float x, float y, float d) { if (panel(x, y)) return false; dist = Math.max(8, Math.min(60, dist * (d > 0 ? .88f : 1.14f))); return true; }
    @Override public boolean key(int k, int mods) { switch (k) { case 256 -> { app.sound("back"); if (join) join = false; else if (on != null || road != null) { on = null; road = null; } else back(); } case 258 -> { three = !three; app.sound("whoosh"); } default -> { return false; } } return true; }
    @Override public void tick() { turn = Math.max(0, Math.min(1, turn + (three ? .05f : -.05f))); if (!app.ui.typing.isEmpty()) return; float v = dist * .014f; if (app.host.key(65)) cx -= v; if (app.host.key(68)) cx += v; if (app.host.key(87)) cy -= v; if (app.host.key(83)) cy += v; cx = Math.max(0, Math.min(w.w, cx)); cy = Math.max(0, Math.min(w.h, cy)); }
    private static <T> T next(List<T> l, T v, int d) { return l.get(Math.floorMod(l.indexOf(v) + d, l.size())); }
    @Override public void draw(Gfx g, float a) {
        last = g; Ui u = app.ui; float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); MapView.ground(m, g, w, t, cx, cy); for (World.Path p : w.paths) MapView.path(m, w, w.points(p), 1e9f, p == road ? 0xFFFFE066 : p.by.equals("secret") ? 0xFFFF8A98 : p.by.equals("free") ? 0xFFB8E8FF : -1);
        for (World.Node n : w.nodes) { MapView.node(m, n, t, 0, n == on, 999, MapView.boss(adv, n)); if (n == on) for (int i = 0; i < 4; i++) { double q = t * .06 + i * Math.PI / 2; m.cube(n.x + (float) Math.cos(q) * .8f, .3f, n.y + (float) Math.sin(q) * .8f, .16f, .16f, .16f, "white", join ? Ui.MINT : Ui.SUN); } }
        g.fill(0, 0, W, H, 0xFF20508A); g.mesh(m, cam(g).matrix());
        g.fill(0, 0, W, 22, 0xF5141A33); if (u.button("back", 3, 3, 30, 17, "Back", Ui.CORAL)) back(); if (u.button("3d", 36, 3, 28, 17, three ? "3D" : "2D", Ui.SUN, true, "Tab")) three = !three; w.name = u.field("name", 70, 3, 110, w.name, "Name", 30); int d = u.pick("theme", 186, 3, 130, "Theme", EditView.nice(w.theme), null); if (d != 0) w.theme = next(List.of(dev.padventure.game.Area.THEMES), w.theme, d);
        if (u.button("save", W - 40, 3, 36, 17, "Save", Ui.SUN) && app.store(adv)) app.toast("Saved");
        g.fill(0, 22, 96, H - 22, 0xF0182042); float y = 28; g.text("Paint land", 5, y, Ui.SUN, 1, false); y += 12; for (int i = 0; i < LAND.length; i++) { boolean me = brush == i; int s = u.spot("l" + i, 4, y, 88, 15); g.fill(4, y, 88, 14, me ? Ui.SUN : s > 0 ? 0xFF43538F : 0xFF252F5C); g.fill(6, y + 2, 10, 10, COL[i]); g.text(LAND[i], 21, y + 3, me ? Ui.INK : Ui.CREAM, 1, false); if (s == 2) { brush = me ? -1 : i; on = null; road = null; app.sound("tick"); } y += 16; }
        y += 4; if (u.button("places", 4, y, 88, 18, "Places", brush < 0 ? Ui.SUN : Ui.SOFT, true, "Click empty land for a new place, drag to move it, right-click to remove")) brush = -1; y += 22;
        if ((d = u.pick("w", 4, y, 88, "Wide", String.valueOf(w.w), null)) != 0) size(w.w + d * 2, w.h); y += 17; if ((d = u.pick("h", 4, y, 88, "High", String.valueOf(w.h), null)) != 0) size(w.w, w.h + d * 2);
        if (on != null) place(g, u, W, H); else if (road != null) { g.fill(W - 132, 22, 132, 90, 0xF0182042); g.text("Path", W - 126, 28, Ui.SUN, 1, false); if ((d = u.pick("by", W - 129, 40, 126, "Opens", switch (road.by) { case "secret" -> "Secret exit"; case "free" -> "Always"; default -> "When beaten"; }, "What opens it")) != 0) road.by = next(List.of("normal", "secret", "free"), road.by, d); if (u.button("bend", W - 129, 58, 126, 17, road.way.isEmpty() ? "Bend the other way" : "Straighten", Ui.SKY)) { if (!road.way.isEmpty()) road.way.clear(); else { World.Node p = w.node(road.a), q = w.node(road.b); road.way.add(new int[]{p.x, q.y}); } } if (u.button("cut", W - 129, 78, 126, 17, "Remove it", Ui.CORAL)) { w.paths.remove(road); road = null; } }
        g.fill(96, H - 13, W - 96, 13, 0xC0141A33); g.text(join ? "Click the place this path goes to" : "Drag places around. Middle mouse or WASD: move. Wheel: closer. Tab: 3D", 101, H - 10, join ? Ui.MINT : Ui.SOFT, 1, false);
    }
    private void size(int nw, int nh) { nw = Math.max(12, Math.min(80, nw)); nh = Math.max(10, Math.min(60, nh)); char[] n = new char[nw * nh]; for (int y = 0; y < nh; y++) for (int x = 0; x < nw; x++) n[y * nw + x] = w.at(x, y); w.land = n; w.w = nw; w.h = nh; for (World.Node q : w.nodes) { q.x = Math.min(q.x, nw - 1); q.y = Math.min(q.y, nh - 1); } }
    private void place(Gfx g, Ui u, float W, float H) {
        float x = W - 129, w = 126, y = 28; int d; g.fill(W - 132, 22, 132, H - 22, 0xF0182042); g.text(on.id.equals("start") ? "The start" : "Place", x + 2, y, Ui.SUN, 1, false); y += 12;
        if ((d = u.pick("kind", x, y, w, "Kind", switch (on.kind) { case "level" -> "Level"; case "fort" -> "Castle"; case "boss" -> "Boss"; case "hut" -> "Prize hut"; case "badge" -> "Badge house"; case "rush" -> "Coin rush"; case "shop" -> "Medal shop"; case "pipe" -> "Pipe"; default -> "Just a spot"; }, null)) != 0) on.kind = next(List.of(World.KINDS), on.kind, d); y += 17;
        if (on.kind.equals("badge") || on.kind.equals("rush")) { List<String> l = new ArrayList<>(List.of("")); for (dev.padventure.game.Unlock q : dev.padventure.game.Unlock.ALL) if (!q.free() && (on.kind.equals("rush") || q.kind.equals("badge"))) l.add(q.id); dev.padventure.game.Unlock v = dev.padventure.game.Unlock.of(on.prize); if ((d = u.pick("prz", x, y, w, "Prize", v == null ? "-" : v.title, on.kind.equals("badge") ? "The badge they get to use, and keep" : "For enough coins. Set how many with Coin rush in the level's setup")) != 0) on.prize = next(l, on.prize, d); y += 17; }
        if (on.plays()) { List<String> l = new ArrayList<>(List.of("")); l.addAll(adv.levels.keySet()); String v = adv.levels.containsKey(on.level) ? adv.levels.get(on.level).name : "None yet"; if ((d = u.pick("lev", x, y, w, "Level", v, v)) != 0) on.level = next(l, on.level, d); y += 17; if (adv.levels.containsKey(on.level) && u.button("ed", x, y, w, 17, "Edit this level", Ui.MINT)) app.to(new EditView(adv, adv.levels.get(on.level))); y += 20;
            List<String> s = new ArrayList<>(List.of("")); s.addAll(adv.scenes.keySet()); if ((d = u.pick("bef", x, y, w, "Before", on.before.isEmpty() ? "-" : on.before, "A scene, the first time")) != 0) on.before = next(s, on.before, d); y += 17; if ((d = u.pick("aft", x, y, w, "After", on.after.isEmpty() ? "-" : on.after, "A scene, the first time it's beaten")) != 0) on.after = next(s, on.after, d); y += 17; }
        else { on.name = u.field("nn", x, y, w, on.name, "Name", 30); y += 18; }
        if (on.kind.equals("pipe")) { List<String> l = new ArrayList<>(List.of("")); for (int i = 0; i < adv.worlds.size(); i++) for (World.Node n : adv.worlds.get(i).nodes) if (n != on && (n.kind.equals("pipe") || n.id.equals("start"))) l.add(i + ":" + n.id); if ((d = u.pick("pto", x, y, w, "Leads to", on.to.isEmpty() ? "-" : on.to, "World and place")) != 0) on.to = next(l, on.to, d); y += 17; }
        if ((d = u.pick("med", x, y, w, "Medals", String.valueOf(on.medals), "How many it takes to get here")) != 0) on.medals = Math.max(0, on.medals + d); y += 21;
        if (u.button("join", x, y, w, 17, join ? "Click where to..." : "New path from here", Ui.SKY)) join = !join; y += 20;
        if (!on.id.equals("start") && u.button("rem", x, y, w, 17, "Remove it", Ui.CORAL)) { World.Node n = on; this.w.nodes.remove(n); this.w.paths.removeIf(p -> p.a.equals(n.id) || p.b.equals(n.id)); on = null; }
    }
}
