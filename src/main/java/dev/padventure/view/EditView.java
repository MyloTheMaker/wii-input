package dev.padventure.view;

import dev.padventure.game.Adventure;
import dev.padventure.game.Area;
import dev.padventure.game.Ctl;
import dev.padventure.game.Gadget;
import dev.padventure.game.Level;
import dev.padventure.game.Save;
import dev.padventure.game.Sim;
import dev.padventure.game.Spawn;
import dev.padventure.game.Thing;
import dev.padventure.game.Tile;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The level editor. Flat from the front, or in 3D with all layers where they really are; everything works the same in both. */
public final class EditView extends View {
    private enum Tool { BRUSH("Brush", "1"), BOX("Box", "2"), FILL("Fill", "3"), ERASE("Erase", "4"), MOVE("Select", "5"), PICK("Pick", "6"); final String title, key; Tool(String t, String k) { title = t; key = k; } }
    private static final String[] TABS = {"Blocks", "Ground", "Danger", "Decor", "Items", "Enemies", "Gadgets", "Works", "Warps", "Scenery", "Minecraft"};
    private static final String[][] TILES = {{"brick", "prize", "hidden", "hard", "used", "wood", "stone", "cracked", "ice", "glass", "cloud", "plank", "note", "donut", "slime", "belt_l", "belt_r", "red", "blue", "switch", "beat_a", "beat_b", "boom", "flip", "lock", "coin", "vine", "net", "half", "dash_l", "dash_r"}, {"ground", "slope_r", "slope_l", "gentle_r1", "gentle_r2", "gentle_l1", "gentle_l2", "long_r1", "long_l1", "steep_r1", "steep_l1", "sand", "water"}, {"spikes", "lava", "water", "sand"}, {"grass", "flower", "bush", "fence", "torch", "crystal", "cable", "screen"}};
    private final Adventure adv; private Level level; private int area, layer; private Tool tool = Tool.BRUSH; private String item = "t:ground"; private int tab = 1;
    private boolean three; private float turn; // 0 flat, 1 all the way round
    private float cx = 12, cy = 8, zoom = 9, yaw = -.5f, pitch = -.42f, dist = 30;
    private Spawn picked; private int[] cell; private int handle = -1; private boolean linking, settings, dirty; private float palScroll;
    private final ArrayDeque<Level> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    private int[] from, hover; private int holding; private float grabX, grabY; private boolean pal, stick; private int stickT; private String find = ""; private List<String> found = List.of(); private String foundFor = null;

    @Override public void shown() { super.shown(); app.art(adv); }
    public EditView(Adventure a, Level l) { adv = a; level = l; Spawn s = l.find("start"); if (s != null) { cx = s.x + 8; cy = s.y + 4; for (int i = 0; i < l.areas.size(); i++) if (l.areas.get(i).things.contains(s)) area = i; layer = s.layer; } }
    private Area area() { area = Math.max(0, Math.min(level.areas.size() - 1, area)); Area a = level.areas.get(area); layer = Math.max(0, Math.min(a.layers - 1, layer)); return a; }
    @Override protected String music() { return "edit"; }
    @Override protected boolean menus() { return pal || settings; }

    // ---------------------------------------------------------------- undo and saving
    private void change() { undo.push(level.copy()); while (undo.size() > 80) undo.removeLast(); redo.clear(); dirty = true; }
    private void swap(ArrayDeque<Level> a, ArrayDeque<Level> b) { if (a.isEmpty()) { app.sound("bump"); return; } b.push(level.copy()); level = a.pop(); adv.levels.put(level.id, level); picked = null; cell = null; dirty = true; app.sound("tick"); }
    private void save() { if (app.store(adv)) { dirty = false; app.toast("Saved"); app.sound("ok"); } }
    @Override public void back() { if (settings) { settings = false; return; } if (pal) { pal = false; return; } if (linking) { linking = false; return; } if (dirty) app.store(adv); app.back(); }
    @Override public void gone() { if (dirty) app.store(adv); }
    private void test(boolean here) {
        app.ui.typing = ""; if (dirty) { app.store(adv); dirty = false; }
        Session s = new Session(app, adv, new Save(), -1); s.save.lives = 99; Sim.Back b = null;
        if (here) { Area a = area(); int x = Math.max(0, Math.min(a.w - 1, Math.round(hover == null ? cx : hover[0]))), y = Math.max(0, Math.min(a.h - 1, hover == null ? (int) cy : hover[1])); while (y < a.h - 1 && Tile.of(a.get(layer, x, y)).solid) y++; b = new Sim.Back(area, x + .5f, y, layer); }
        Level l = level.copy(); app.sound("start"); app.to(new PlayView(l, "Test", s, 0, b, (sim, how) -> app.pop()));
    }

    // ---------------------------------------------------------------- looking around
    private Cam cam(Gfx g) {
        Cam c = new Cam(); c.wide = g.w() / (float) g.h(); float z = Stage.z(layer);
        if (turn <= 0) { c.flat = zoom; c.x = cx; c.y = cy; c.z = z + 40; return c; }
        float k = turn * turn * (3 - 2 * turn), d0 = zoom / (float) Math.tan(Math.toRadians(20)); c.yaw = yaw * k; c.pitch = pitch * k; float d = d0 + (dist - d0) * k;
        c.x = cx + d * (float) (Math.sin(c.yaw) * Math.cos(c.pitch)); c.y = cy - d * (float) Math.sin(c.pitch); c.z = z + d * (float) (Math.cos(c.yaw) * Math.cos(c.pitch)); return c;
    }
    private Gfx last; private float bar = 300;
    /** the place under the mouse, on the layer you're working on */
    private float[] under(float x, float y) { if (last == null) return null; return cam(last).on(x / last.w() * 2 - 1, 1 - y / last.h() * 2, Stage.z(layer) + (turn > 0 ? .5f : 0)); }
    private boolean onPanels(float x, float y) { return y < 22 || x < 96 || y < 41 && x < bar || (picked != null || cell != null) && x > last.w() - 132 || settings || y > last.h() - 16; }

    // ---------------------------------------------------------------- tiles and things
    private int tile(String it) { if (it.startsWith("t:")) { Tile t = Tile.named(it.substring(2)); return t == null ? 0 : t.ordinal(); } return level.block(it.substring(2)); }
    private boolean isTile() { return !item.startsWith("e:"); }
    private void paint(int x, int y, int t) {
        Area a = area(); if (!a.in(layer, x, y)) return;
        a.put(layer, x, y, t);
        // gentle slopes come in twos
        Tile k = Tile.of(t); if (t < Tile.BLOCKS) { if (k == Tile.GENTLE_R1) a.put(layer, x + 1, y, Tile.GENTLE_R2.ordinal()); if (k == Tile.LONG_R1 || k == Tile.LONG_L1) for (int i = 1; i < 4; i++) a.put(layer, x + i, y, t + i); if (k == Tile.STEEP_R1) a.put(layer, x, y + 1, Tile.STEEP_R2.ordinal()); if (k == Tile.STEEP_L1) { a.put(layer, x, y, Tile.STEEP_L2.ordinal()); a.put(layer, x, y + 1, Tile.STEEP_L1.ordinal()); } if (k == Tile.GENTLE_L1) a.put(layer, x + 1, y, Tile.GENTLE_L2.ordinal()); }
    }
    private void line(int x0, int y0, int x1, int y1, int t) { int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)); for (int i = 0; i <= n; i++) paint(n == 0 ? x0 : Math.round(x0 + (x1 - x0) * i / (float) n), n == 0 ? y0 : Math.round(y0 + (y1 - y0) * i / (float) n), t); }
    private void fill(int x, int y, int t) { Area a = area(); int was = a.get(layer, x, y); if (!a.in(layer, x, y) || was == t) return; ArrayDeque<int[]> q = new ArrayDeque<>(); q.add(new int[]{x, y}); int n = 0; boolean[] seen = new boolean[a.w * a.h]; while (!q.isEmpty()) { int[] c = q.poll(); if (!a.in(layer, c[0], c[1]) || seen[c[1] * a.w + c[0]] || a.get(layer, c[0], c[1]) != was) continue; seen[c[1] * a.w + c[0]] = true; a.put(layer, c[0], c[1], t); n++; for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) q.add(new int[]{c[0] + d[0], c[1] + d[1]}); } }
    private static float[] box(Spawn s) {
        Thing t = Thing.of(s.type); float w = t.w, h = t.h;
        switch (s.type) {
            case "pipe" -> { float n = Math.max(1, s.whole("len")); return switch (s.get("dir")) { case "down" -> new float[]{s.x - 1, s.y, s.x + 1, s.y + n}; case "left" -> new float[]{s.x, s.y, s.x + n, s.y + 2}; case "right" -> new float[]{s.x - n, s.y, s.x, s.y + 2}; default -> new float[]{s.x - 1, s.y - n, s.x + 1, s.y}; }; }
            case "platform" -> w = Math.max(1, s.num("w")); case "zone" -> { return new float[]{s.x, s.y, s.x + Math.max(1, s.num("w")), s.y + Math.max(1, s.num("h"))}; }
            case "loop" -> { float r = s.num("size"); return new float[]{s.x - r, s.y, s.x + r, s.y + 2 * r}; }
            case "hill", "rail" -> { float[] p = s.points(); float x0 = 1e9f, x1 = -1e9f, y0 = 1e9f, y1 = -1e9f; for (int i = 0; i < p.length; i += 2) { x0 = Math.min(x0, p[i]); x1 = Math.max(x1, p[i]); y0 = Math.min(y0, p[i + 1]); y1 = Math.max(y1, p[i + 1]); } return new float[]{s.x + x0, s.y + y0 - .4f, s.x + x1, s.y + y1 + .2f}; }
            case "leave", "logic", "blocks" -> { return s.type.equals("logic") && !s.get("kind").matches("zone|beaten") ? new float[]{s.x, s.y, s.x + 1, s.y + 1} : new float[]{s.x, s.y, s.x + Math.max(1, s.num("w")), s.y + Math.max(1, s.num("h"))}; }
            case "box", "chunk" -> { w = Math.max(1, s.num("w")); h = Math.max(1, s.num("h")); }
            case "seesaw", "turner" -> { float r = Math.max(1, s.num("w")) / 2; return new float[]{s.x - r, s.y - 1, s.x + r, s.y + .4f}; }
            case "rope" -> { return new float[]{s.x - .4f, s.y - Math.max(1, s.num("len")), s.x + .4f, s.y + .3f}; }
            case "peekring" -> { float r = s.num("size"); return new float[]{s.x - r, s.y - r, s.x + r, s.y + r}; }
            case "blob_water" -> { float a = s.num("w") / 2, b = s.num("h") / 2; return new float[]{s.x - a, s.y - b, s.x + a, s.y + b}; }
            case "stack" -> h = Math.max(1, s.num("n")) * .9f; case "roller", "urchin" -> w = h = Math.max(.5f, s.num("size"));
            default -> { if (s.is("big")) { w *= 2; h *= 2; } }
        }
        return new float[]{s.x - w / 2, s.y, s.x + w / 2, s.y + h};
    }
    private Spawn thing(float x, float y) { Spawn b = null; float best = 1e9f; for (Spawn s : area().things) if (s.layer == layer) { float[] q = box(s); if (x >= q[0] && x <= q[2] && y >= q[1] && y <= q[3]) { float z = (q[2] - q[0]) * (q[3] - q[1]); if (z < best) { best = z; b = s; } } } return b; }
    private void add(float x, float y) {
        String type = item.substring(2); Thing t = Thing.of(type); Area a = area(); float sx = type.equals("pipe") || type.equals("hop") || t.w >= 1.9f && t.w < 2.1f ? Math.round(x) : (float) Math.floor(x) + .5f, sy = (float) Math.floor(y);
        if (type.equals("hill") || type.equals("rail") || type.equals("zone")) sx = Math.round(x);
        if (type.equals("pipe")) sy = Math.round(y);
        if (type.equals("start")) for (Area q : level.areas) q.things.removeIf(s -> s.type.equals("start"));
        Spawn s = new Spawn(type, sx, sy, layer); if (type.equals("pipe") || type.equals("door")) s.with("id", freeId());
        if (type.equals("medal")) { int n = 1; for (int i = 1; i <= 3; i++) { int k = i; if (level.areas.stream().noneMatch(q -> q.things.stream().anyMatch(e -> e.type.equals("medal") && e.whole("n") == k))) { n = i; break; } } s.with("n", n); }
        if (type.equals("hop")) s.with("to", layer + 1 < a.layers ? layer + 1 : Math.max(0, layer - 1));
        a.things.add(s); select(s); app.sound("tick");
    }
    private String freeId() { for (int i = 1; ; i++) { String n = "w" + i; if (level.areas.stream().noneMatch(a -> a.things.stream().anyMatch(s -> s.get("id").equals(n)))) return n; } }
    private void select(Spawn s) { picked = s; cell = null; handle = -1; }
    private void remove(Spawn s) { change(); area().things.remove(s); if (picked == s) picked = null; app.sound("shatter"); }

    // ---------------------------------------------------------------- the mouse
    @Override public boolean click(float x, float y, int b) {
        if (last == null || onPanels(x, y)) return false;
        app.ui.typing = ""; pal = false; stick = false;
        if (b == 2) { holding = 3; return true; }
        float[] q = under(x, y); if (q == null) return true;
        press(q[0], q[1], b == 1); return true;
    }
    private void press(float x, float y, boolean erase) {
        int cxx = (int) Math.floor(x), cyy = (int) Math.floor(y); from = new int[]{cxx, cyy}; hover = from.clone();
        if (linking) { Spawn t = thing(x, y); if (t != null && t != picked && (t.type.equals("pipe") || t.type.equals("door"))) { change(); if (t.get("id").isEmpty()) t.with("id", freeId()); linkFrom.with("to", (area == linkArea ? "" : area + ":") + t.get("id")); if (t.get("to").isEmpty()) { if (linkFrom.get("id").isEmpty()) linkFrom.with("id", freeId()); t.with("to", (area == linkArea ? "" : linkArea + ":") + linkFrom.get("id")); } app.toast("Linked, both ways"); app.sound("unlock"); linking = false; area = linkArea; layer = linkFrom.layer; select(linkFrom); } else app.sound("bump"); return; }
        if (erase || tool == Tool.ERASE) { Spawn t = thing(x, y); if (t != null && Tile.of(area().get(layer, cxx, cyy)) == (area().wet(layer, cxx, cyy) ? Tile.WATER : Tile.AIR)) { remove(t); holding = 0; return; } change(); holding = 2; paint(cxx, cyy, 0); return; }
        // the handles of what's picked come first
        if (picked != null && picked.layer == layer && Thing.of(picked.type).defaults.containsKey("points")) { float[] p = picked.points(); for (int i = 0; i < p.length; i += 2) if (Math.hypot(picked.x + p[i] - x, picked.y + p[i + 1] - y) < .7) { change(); handle = i; holding = 5; return; } }
        switch (tool) {
            case BRUSH -> { if (!isTile()) { Spawn t = thing(x, y); if (t != null && t.type.equals(item.substring(2))) { select(t); change(); holding = 4; grabX = t.x - x; grabY = t.y - y; return; } change(); add(x, y); holding = 4; grabX = picked.x - x; grabY = picked.y - y; return; } change(); picked = null; cell = null; holding = 1; paint(cxx, cyy, tile(item)); }
            case BOX -> { if (isTile()) { change(); holding = 6; } else { change(); add(x, y); } }
            case FILL -> { if (isTile()) { change(); fill(cxx, cyy, tile(item)); app.sound("tick"); } }
            case PICK -> { Spawn t = thing(x, y); if (t != null) item = "e:" + t.type; else { int id = area().get(layer, cxx, cyy); if (id == 0) return; item = id >= Tile.BLOCKS ? "m:" + level.block(id) : "t:" + Tile.of(id).id(); } tool = Tool.BRUSH; app.sound("tick"); }
            default -> { Spawn t = thing(x, y); if (t != null) { select(t); change(); holding = 4; grabX = t.x - x; grabY = t.y - y; } else { picked = null; Tile k = Tile.of(area().get(layer, cxx, cyy)); cell = k.prize || k == Tile.BRICK ? new int[]{cxx, cyy} : null; } }
        }
    }
    private Spawn linkFrom; private int linkArea;
    @Override public void drag(float x, float y, int b, float dx, float dy) {
        if (last == null) return;
        if (holding == 3) { if (three) { yaw = Math.max(-1.45f, Math.min(1.45f, yaw - dx * .008f)); pitch = Math.max(-1.45f, Math.min(.25f, pitch - dy * .008f)); if (app.host.key(340)) pan(dx, dy); } else pan(dx, dy); return; }
        float[] q = under(x, y); if (q != null) pull(q[0], q[1]);
    }
    private void pan(float dx, float dy) { float k = (three ? dist * .36f : zoom) * 2 / last.h(); cx -= dx * k; cy += dy * k; hold(); }
    private void hold() { Area a = area(); cx = Math.max(-4, Math.min(a.w + 4, cx)); cy = Math.max(-4, Math.min(a.h + 4, cy)); }
    private void pull(float x, float y) {
        int c = (int) Math.floor(x), r = (int) Math.floor(y); int[] was = hover == null ? new int[]{c, r} : hover; hover = new int[]{c, r};
        switch (holding) {
            case 1 -> line(was[0], was[1], c, r, tile(item)); case 2 -> line(was[0], was[1], c, r, 0);
            case 4 -> { if (picked != null) { float nx = Math.round((x + grabX) * 2) / 2f, ny = Math.round((y + grabY) * 2) / 2f; if (app.host.key(342)) { nx = Math.round((x + grabX) * 8) / 8f; ny = Math.round((y + grabY) * 8) / 8f; } if (picked.type.equals("pipe")) { nx = Math.round(nx); ny = Math.round(ny); } picked.x = nx; picked.y = ny; } }
            case 5 -> { if (picked != null && handle >= 0) { float[] p = picked.points(); if (handle + 1 < p.length) { p[handle] = Math.round((x - picked.x) * 2) / 2f; p[handle + 1] = Math.round((y - picked.y) * 2) / 2f; picked.points(p); } } }
            default -> { }
        }
    }
    @Override public void release(float x, float y, int b) { if (holding == 6 && from != null && hover != null) { int t = tile(item); for (int c = Math.min(from[0], hover[0]); c <= Math.max(from[0], hover[0]); c++) for (int r = Math.min(from[1], hover[1]); r <= Math.max(from[1], hover[1]); r++) if (area().in(layer, c, r)) area().put(layer, c, r, t); app.sound("tick"); } holding = 0; }
    @Override public boolean scroll(float x, float y, float d) {
        if (last == null) return false;
        if (x < 96 && y > 22) { palScroll = Math.max(0, palScroll - d * 18); return true; }
        if (onPanels(x, y)) return false;
        if (three) dist = Math.max(8, Math.min(110, dist * (d > 0 ? .88f : 1.14f))); else { float[] was = under(x, y); zoom = Math.max(4, Math.min(45, zoom * (d > 0 ? .88f : 1.14f))); float[] now = under(x, y); if (was != null && now != null) { cx += was[0] - now[0]; cy += was[1] - now[1]; } }
        return true;
    }
    @Override public boolean key(int k, int mods) {
        if (k == -1) return !(pal || settings) && holding != 0;
        boolean ctrl = (mods & 10) != 0;
        if (ctrl) { switch (k) { case 90 -> { if ((mods & 1) != 0) swap(redo, undo); else swap(undo, redo); } case 89 -> swap(redo, undo); case 83 -> save(); case 68 -> { if (picked != null) { change(); Spawn s = picked.copy(); s.x += 2; if (!s.get("id").isEmpty()) s.with("id", freeId()); area().things.add(s); select(s); } } default -> { return false; } } return true; }
        switch (k) {
            case 256 -> { app.sound("back"); back(); } case 258 -> flip(); case 91, 266 -> layer(1); case 93, 267 -> layer(-1); case 294, 80 -> test(false); case 72 -> test(true); case 261, 259 -> { if (picked != null) remove(picked); }
            case 49, 50, 51, 52, 53, 54 -> { tool = Tool.values()[k - 49]; app.sound("tick"); }
            default -> { return false; }
        }
        return true;
    }
    private void flip() { three = !three; app.sound("whoosh"); }
    private void layer(int d) { int was = layer; layer = Math.max(0, Math.min(area().layers - 1, layer + d)); if (was != layer) { picked = null; cell = null; app.sound("hop"); } }

    // ---------------------------------------------------------------- all the time
    @Override public void tick() {
        turn = Math.max(0, Math.min(1, turn + (three ? .045f : -.045f)));
        if (app.ui.typing.isEmpty() && !settings) {
            float v = (three ? dist * .36f : zoom) * .022f * (app.host.key(340) ? 2.4f : 1); boolean ctrl = app.host.key(341) || app.host.key(343);
            if (!ctrl && !pal) { if (app.host.key(65) || app.host.key(263)) cx -= v; if (app.host.key(68) || app.host.key(262)) cx += v; if (app.host.key(87) || app.host.key(265)) cy += v; if (app.host.key(83) || app.host.key(264)) cy -= v; if (three) { if (app.host.key(81)) yaw = Math.max(-1.45f, yaw - .02f); if (app.host.key(69)) yaw = Math.min(1.45f, yaw + .02f); } hold(); }
        }
        pad();
    }
    /** with a controller: the stick moves the square you're on */
    private void pad() {
        dev.padventure.pad.Pad p = app.pads.last; if (p == null || p.layout == dev.padventure.pad.Layout.KEYS || p.layout == dev.padventure.pad.Layout.KEYS2) { stick = false; return; }
        Ctl c = app.pads.menu; if (pal || settings) { if (c.hit(Ctl.ALT)) pal = false; return; }
        if (!stick) { if (c.pressed == 0) return; stick = true; if (hover == null) hover = new int[]{(int) cx, (int) cy}; }
        int dx = c.has(Ctl.LEFT) ? -1 : c.has(Ctl.RIGHT) ? 1 : 0, dy = c.has(Ctl.DOWN) ? -1 : c.has(Ctl.UP) ? 1 : 0;
        if (dx == 0 && dy == 0) stickT = 0; else if (stickT++ == 0 || stickT > 14 && stickT % 3 == 0) { int x = Math.max(0, Math.min(area().w - 1, hover[0] + dx)), y = Math.max(0, Math.min(area().h - 1, hover[1] + dy)); if (holding != 0) pull(x + .5f, y + .5f); hover = new int[]{x, y}; }
        cx += (hover[0] - cx) * .1f; cy += (hover[1] - cy) * .1f;
        if (c.hit(Ctl.OK)) press(hover[0] + .5f, hover[1] + .5f, false); else if (c.hit(Ctl.BACK)) { app.pads.menu.pressed &= ~Ctl.BACK; press(hover[0] + .5f, hover[1] + .5f, true); }
        if (holding != 0 && !c.has(Ctl.OK) && !c.has(Ctl.BACK)) release(0, 0, 0);
        if (c.hit(Ctl.ALT)) { pal = true; app.ui.focus = "i0"; } if (c.hit(Ctl.MORE)) flip(); if (c.hit(Ctl.PREV)) layer(1); if (c.hit(Ctl.NEXT)) layer(-1); if (c.hit(Ctl.PAUSE)) test(true);
    }

    // ---------------------------------------------------------------- drawing it
    @Override public void draw(Gfx g, float a) {
        last = g; float t = time + a; Area ar = area(); Cam c = cam(g); Mesh m = app.mesh.clear();
        float[] tl = c.on(-1, 1, Stage.z(layer)), br = c.on(1, -1, Stage.z(layer));
        if (turn <= 0) { Mesh b = app.hud.clear(); Stage.backdrop(b, g, ar.theme, cx, cy, t, 0); Cam q = new Cam(); q.wide = c.wide; q.x = cx; q.y = cy + 2; q.z = 22; g.mesh(b, q.matrix()); } else { int[] sky = Stage.sky(ar.theme); g.grad(0, 0, g.w(), g.h(), sky[0], sky[1]); }
        Stage st = new Stage(m, g, ar, ar::get, t, i -> level.block(i)); st.editing = true;
        int x0 = 0, x1 = ar.w - 1, y0 = 0, y1 = ar.h - 1; float half = three ? dist * 1.25f + 8 : zoom * c.wide + 2; x0 = Math.max(0, (int) (cx - half)); x1 = Math.min(ar.w - 1, (int) (cx + half)); if (turn <= 0) { y0 = Math.max(0, (int) (cy - zoom - 2)); y1 = Math.min(ar.h - 1, (int) (cy + zoom + 2)); }
        for (int l = ar.layers - 1; l >= 0; l--) {
            float alpha = l == layer ? 1 : l < layer ? .16f : turn > .5f ? 1 : .42f; m.see = alpha < 1; m.tint = Mesh.fade(l == layer ? -1 : 0xFFC8D0F0, alpha);
            for (Spawn s : ar.things) if (s.layer == l && s.type.equals("hill")) { Gadget h = new Gadget(s); h.at(s.x, s.y, l); st.hill(h, x0, x1 + 1, -1); }
            if (l == 0 && turn <= 0 && Stage.skinned(ar)) { float z = Stage.z(0); st.squares(2, x0, x1, y0, y1, z - .8f, 0xFFB8BCD0); st.squares(1, x0, x1, y0, y1, z, -1); st.squares(0, x0, x1, y0, y1, z + .7f, 0xC8FFFFFF); m.tex(0); for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) { Tile k = Tile.of(ar.get(0, x, y)); int p = ar.skin.pic[1][y * ar.w + x]; if (p == 0 && (k.solid || k.slope) || k == Tile.HIDDEN || ar.wet(0, x, y)) m.flat("white", x + .5f, y, z + .72f, 1, 1, ar.wet(0, x, y) ? 0x483C8CE8 : 0x50FFFFFF); } }
            else st.layer(l, x0, x1, y0, y1, -1);
            for (Spawn s : ar.things) if (s.layer == l && !s.type.equals("hill") && s.x > x0 - 8 && s.x < x1 + 8) { if (s.type.equals("zone")) zone(m, s, l); else Models.spawn(m, s, Stage.z(l) + (s.type.equals("eel") ? -.05f : 0), t, -1); }
            m.see = false; m.tint = -1;
        }
        grid(m, ar, g, t); m.see = false;
        g.mesh(m, c.matrix());
        panels(g, t);
    }
    private static void zone(Mesh m, Spawn s, int l) { float w = Math.max(1, s.num("w")), h = Math.max(1, s.num("h")), z = Stage.z(l) + 1.05f; int c = switch (s.get("kind")) { case "wind" -> 0x48BFF0FF; case "dark" -> 0x60101020; case "moon" -> 0x48A890FF; case "talk" -> 0x4860F0A0; case "scroll" -> 0x48FFC060; default -> 0x48FFFFFF; }; m.tex(0); m.flat("white", s.x + w / 2, s.y, z, w, h, c); frame(m, s.x, s.y, s.x + w, s.y + h, z, .06f, c | 0xFF000000); m.flat("ui_plug", s.x + .6f, s.y + h - 1.1f, z, 1, 1, -1); }
    private static void frame(Mesh m, float x0, float y0, float x1, float y1, float z, float w, int c) { m.tex(0); m.box(x0 - w, y0 - w, z - w, x1 + w, y0 + w, z + w, "white", c); m.box(x0 - w, y1 - w, z - w, x1 + w, y1 + w, z + w, "white", c); m.box(x0 - w, y0, z - w, x0 + w, y1, z + w, "white", c); m.box(x1 - w, y0, z - w, x1 + w, y1, z + w, "white", c); }
    private void grid(Mesh m, Area ar, Gfx g, float t) {
        float z = Stage.z(layer) + 1.06f, thin = turn > 0 ? .03f : zoom * .0035f; m.tex(0); frame(m, 0, 0, ar.w, ar.h, z, thin * 2.2f, Ui.SUN);
        if (turn > 0 || zoom < 22) { int half = (int) (three ? dist * .9f : zoom * 2.2f); for (int x = Math.max(0, (int) cx - half); x <= Math.min(ar.w, (int) cx + half); x++) m.box(x - thin / 2, 0, z - .01f, x + thin / 2, ar.h, z, "white", x % 8 == 0 ? 0x70FFFFFF : 0x24FFFFFF); for (int y = 0; y <= ar.h; y++) m.box(Math.max(0, cx - half), y - thin / 2, z - .01f, Math.min(ar.w, cx + half), y + thin / 2, z, "white", y % 8 == 0 ? 0x70FFFFFF : 0x24FFFFFF); }
        if (picked != null && ar.things.contains(picked)) {
            float[] b = box(picked); frame(m, b[0], b[1], b[2], b[3], z + .05f, thin * 2.5f, (int) (t / 12) % 2 == 0 ? Ui.SUN : 0xFFFFFFFF);
            if (Thing.of(picked.type).defaults.containsKey("points")) { float[] p = picked.points(); for (int i = 0; i < p.length; i += 2) { m.cube(picked.x + p[i], picked.y + p[i + 1], z + .1f, .42f, .42f, .42f, "white", i == handle ? Ui.CORAL : Ui.SKY); if (i + 3 < p.length) rod(m, picked.x + p[i], picked.y + p[i + 1], picked.x + p[i + 2], picked.y + p[i + 3], z, thin * 2, 0xC043B5FF); } }
            if (!picked.get("to").isEmpty() && !picked.type.equals("hop")) for (Spawn s : ar.things) if (s != picked && s.get("id").equals(picked.get("to"))) rod(m, picked.x, picked.y + 1, s.x, s.y + 1, z, thin * 2.5f, Ui.MINT);
        }
        if (cell != null) frame(m, cell[0], cell[1], cell[0] + 1, cell[1] + 1, z, thin * 2.5f, Ui.SUN);
        if (hover != null && (stick || !onPanels(app.ui.mx, app.ui.my)) && !settings) {
            if (!stick) { float[] q = under(app.ui.mx, app.ui.my); if (q != null && holding == 0) hover = new int[]{(int) Math.floor(q[0]), (int) Math.floor(q[1])}; }
            int col = tool == Tool.ERASE ? Ui.CORAL : linking ? Ui.MINT : 0xFFFFFFFF, x0 = hover[0], y0 = hover[1], x1 = x0, y1 = y0; if (holding == 6 && from != null) { x0 = Math.min(from[0], hover[0]); x1 = Math.max(from[0], hover[0]); y0 = Math.min(from[1], hover[1]); y1 = Math.max(from[1], hover[1]); }
            frame(m, x0, y0, x1 + 1, y1 + 1, z + .02f, thin * 2, col);
        } else if (hover == null) hover = new int[]{(int) cx, (int) cy};
    }
    private static void rod(Mesh m, float x0, float y0, float x1, float y1, float z, float w, int c) { float l = (float) Math.hypot(x1 - x0, y1 - y0); m.push().move(x0, y0, z).rz(Math.atan2(y1 - y0, x1 - x0)); m.box(0, -w, -w, l, w, w, "white", c); m.pop(); }

    // ---------------------------------------------------------------- the panels around it
    static String icon(String it) {
        String n = it.substring(2); if (it.startsWith("m:")) return "stone";
        if (it.startsWith("t:")) return switch (n) { case "ground" -> "ground_top_meadow"; case "prize" -> "prize0"; case "belt_l" -> "belt0"; case "belt_r" -> "belt2"; case "switch" -> "switch_on"; case "dash_l" -> "dash0"; case "dash_r" -> "dash1"; case "lava" -> "lava0"; case "water" -> "water0"; default -> n; };
        return n;
    }
    private final Mesh pics = new Mesh();
    private void shape(Gfx g, String it, float x, float y, float s) {
        if (it.startsWith("m:")) { g.fill(x, y, s, s, 0xFF55607A); Mesh m = new Mesh(); float[] f = g.block(it.substring(2)); if (f != null) { m.tex(Gfx.BLOCKS).box(x, -y - s, 0, x + s, -y, 1, f, f, f, -1); g.mesh(m, PlayView.flat(g).matrix()); } return; }
        Tile t = it.startsWith("t:") ? Tile.named(it.substring(2)) : null;
        if (t != null && t.slope) { for (int i = 0; i < 8; i++) { float h = t.top((i + .5f) / 8) * s; g.fill(x + i * s / 8, y + s - h, s / 8 + .1f, h, 0xFF8E5B3A); g.fill(x + i * s / 8, y + s - h, s / 8 + .1f, 2, 0xFF63C74D); } return; }
        if (it.startsWith("e:") && Thing.of(it.substring(2)) != null) {
            Thing q = Thing.of(it.substring(2)); if (q.tab.equals("Items") && !q.id.equals("medal")) { g.icon(q.id, x, y, s, s, -1); return; } if (q.id.equals("zone") || q.id.equals("goal") || q.id.equals("start")) { g.icon("i_" + q.id, x, y, s, s, -1); return; }
            Spawn p = new Spawn(q.id, 0, 0, 0); if (q.id.equals("wheel")) p.with("size", 1); if (q.id.equals("platform")) p.with("w", 2); if (q.id.equals("loop")) p.with("size", 1.5f); if (q.id.equals("rail")) p.with("points", "0,0;2,-1;4,1"); if (q.id.equals("pipe")) p.with("len", 1); if (q.tab.equals("Scenery") && !q.id.equals("arrow")) p.with("back", 0);
            float[] b = q.id.equals("wheel") ? new float[]{-1.1f, -.6f, 1.1f, 1.6f} : q.id.equals("rail") ? new float[]{-.2f, -2, 4.2f, 1.2f} : q.id.equals("loop") ? new float[]{-1.9f, -.3f, 1.9f, 3.5f} : q.id.equals("hill") ? new float[]{0, 0, 1, 1} : box(p); float k = s * .94f / Math.max(b[2] - b[0] + .15f, b[3] - b[1] + .15f);
            if (!q.id.equals("hill")) { pics.push().move(x + s / 2, -(y + s / 2), 0).scale(k).move(-(b[0] + b[2]) / 2, -(b[1] + b[3]) / 2, 0); Models.spawn(pics, p, 0, 24, -1); pics.pop(); return; }
        }
        if (it.equals("e:hill")) { for (int i = 0; i < 8; i++) { float h = (float) (Math.sin((i + .5) / 8 * Math.PI) * .75 + .1) * s; g.fill(x + i * s / 8, y + s - h, s / 8 + .1f, h, 0xFF8E5B3A); g.fill(x + i * s / 8, y + s - h, s / 8 + .1f, 2, 0xFF63C74D); } return; }
        g.icon(icon(it), x, y, s, s, -1);
        if (it.equals("t:belt_l") || it.equals("t:dash_l")) g.text("<", x + 1, y + s - 8, -1); if (it.equals("t:belt_r") || it.equals("t:dash_r")) g.text(">", x + s - 6, y + s - 8, -1);
    }
    private static String title(String it) { if (it.startsWith("m:")) return it.substring(2).replace("minecraft:", "").replace('_', ' '); if (it.startsWith("e:")) return Thing.of(it.substring(2)).title; return switch (it.substring(2)) { case "prize" -> "Prize block"; case "hidden" -> "Hidden block"; case "donut" -> "Falling block"; case "note" -> "Bouncy note block"; case "slime" -> "Slime: throws you back up"; case "red" -> "Red: solid while the switch is on"; case "blue" -> "Blue: solid while the switch is off"; case "slope_r" -> "Slope up"; case "slope_l" -> "Slope down"; case "gentle_r1" -> "Gentle slope up (both halves)"; case "gentle_r2" -> "Gentle slope up, second half"; case "gentle_l1" -> "Gentle slope down (both halves)"; case "gentle_l2" -> "Gentle slope down, second half"; case "long_r1" -> "Very gentle slope up (4 wide)"; case "long_l1" -> "Very gentle slope down (4 wide)"; case "steep_r1" -> "Steep slope up (2 high)"; case "steep_l1" -> "Steep slope down (2 high)"; case "sand" -> "Quicksand"; case "beat_a", "beat_b" -> "Beat block: takes turns with the other kind"; case "boom" -> "Boom block: everything you see tumbles"; case "flip" -> "Flip switch: bricks are coins for a while, and coins are bricks"; case "dash_l", "dash_r" -> "Dash pad"; case "belt_l", "belt_r" -> "Conveyor belt"; case "cloud", "plank" -> "Jump up through it"; case "cracked" -> "Cracked: bombs and big pounds break it"; default -> Character.toUpperCase(it.charAt(2)) + it.substring(3).replace('_', ' '); }; }
    private List<String> list() {
        List<String> l = new ArrayList<>();
        if (tab < 4) for (String s : TILES[tab]) l.add("t:" + s); else if (tab < 10) for (Thing t : Thing.in(TABS[tab])) l.add("e:" + t.id); else { if (!find.equals(foundFor)) { foundFor = find; found = app.host.blocks(find); } for (String s : found) l.add("m:" + s); }
        return l;
    }
    private void panels(Gfx g, float t) {
        Ui u = app.ui; Area ar = area(); float W = g.w(), H = g.h();
        // ---------------- along the top
        g.fill(0, 0, W, 22, 0xF5141A33); g.fill(0, 21, W, 1, 0xFF33407A); float x = 3;
        if (u.button("back", x, 3, 30, 17, "Back", Ui.CORAL)) back(); x += 33;
        if (u.button("3d", x, 3, 28, 17, three ? "3D" : "2D", Ui.SUN, true, "Look at it from the front, or in 3D. Tab")) flip(); x += 33;
        int d = step(g, "layer", x, "Layer " + (layer + 1) + "/" + ar.layers, 70, "Which depth you're building on: 1 is the front. [ and ]"); if (d != 0) layer(d); x += 74;
        d = step(g, "area", x, "Area " + (area + 1) + "/" + level.areas.size(), 70, "Places inside this level: " + ar.name); if (d != 0) { area = Math.floorMod(area + d, level.areas.size()); picked = null; cell = null; hold(); Spawn s = area().things.stream().filter(q -> q.type.equals("start") || q.type.equals("pipe") || q.type.equals("door")).findFirst().orElse(null); if (s != null) { cx = s.x; cy = s.y + 3; } } x += 62;
        x = 99; for (Tool q : Tool.values()) { float w = g.width(q.title) + 9; boolean me = tool == q; int s = u.spot("tool" + q, x, 25, w, 14); g.fill(x, 25, w, 14, me ? Ui.SKY : s > 0 ? 0xFF33407A : 0xF0222B54); g.text(q.title, x + 4.5f, 28, me ? Ui.INK : Ui.CREAM, 1, false); if (s == 2) { tool = q; app.sound("tick"); } if (s == 1) u.tip(q.title + ": key " + q.key); x += w + 1; } bar = x;
        float r = W - 3; r -= 32; if (u.button("test", r, 3, 32, 17, "Play", Ui.MINT, true, "From the start: P. From the mouse: H")) test(false); r -= 35; if (u.button("save", r, 3, 32, 17, dirty ? "Save*" : "Save", Ui.SUN)) save(); r -= 39; if (u.button("set", r, 3, 36, 17, "Setup", Ui.GRAPE, true, "Name, theme, size, areas")) settings = !settings; r -= 19; if (u.button("redo", r, 3, 16, 17, ">", Ui.SOFT, !redo.isEmpty(), "Redo: Ctrl+Y")) swap(redo, undo); r -= 18; if (u.button("undo", r, 3, 16, 17, "<", Ui.SOFT, !undo.isEmpty(), "Undo: Ctrl+Z")) swap(undo, redo);
        // ---------------- what to build with
        g.fill(0, 22, 96, H - 22, 0xF0182042); float y = 26;
        d = u.pick("tab", 3, y, 90, "", TABS[tab], "Kinds of things"); if (d != 0) { tab = Math.floorMod(tab + d, TABS.length); palScroll = 0; } y += 19;
        if (tab == 10) { find = u.field("find", 3, y, 90, find, "Find a block", 40); y += 18; }
        List<String> l = list(); int col = 4; float s = 21; float most = Math.max(0, (l.size() + col - 1) / col * s - (H - y - 34)); palScroll = Math.min(palScroll, most);
        g.clip(0, y, 96, H - y - 32); String look = item;
        for (int i = 0; i < l.size(); i++) { float px = 6 + i % col * s, py = y + i / col * s - palScroll; if (py < y - s || py > H - 32) continue; boolean me = l.get(i).equals(item); int q = py < y - 8 || py > H - 46 ? 0 : u.spot("i" + i, px, py, s - 2, s - 2); g.fill(px, py, s - 2, s - 2, me ? Ui.SUN : q > 0 ? 0xFF43538F : 0xFF252F5C); shape(g, l.get(i), px + 1.5f, py + 1.5f, 16); if (q >= 1) look = l.get(i); if (q == 2) { item = l.get(i); if (tool != Tool.BOX && tool != Tool.FILL) tool = Tool.BRUSH; app.sound("tick"); if (pal) pal = false; } }
        g.mesh(pics, PlayView.flat(g).matrix()); pics.clear(); g.unclip(); g.fill(0, H - 32, 96, 32, 0xFF141A33); String[] w = u.wrap(title(look), 88); for (int i = 0; i < Math.min(3, w.length); i++) g.text(w[i], 4, H - 29 + i * 9, Ui.CREAM, .9f, false);
        // ---------------- what's picked
        if (picked != null && !ar.things.contains(picked) && !linking) picked = null;
        if (picked != null) inspect(g, u, W, H); else if (cell != null) { g.fill(W - 132, 22, 132, 62, 0xF0182042); g.text("Inside this block", W - 126, 28, Ui.SUN, 1, false); int k = cell[1] * ar.w + cell[0]; String v = ar.inside.get(layer).getOrDefault(k, Tile.of(ar.get(layer, cell[0], cell[1])) == Tile.BRICK ? "nothing" : "coin"); List<String> o = new ArrayList<>(Arrays.asList(Thing.ITEMS)); if (Tile.of(ar.get(layer, cell[0], cell[1])) == Tile.BRICK) o.add(0, "nothing"); d = u.pick("inside", W - 129, 42, 126, "", nice(v), "What comes out"); if (d != 0) { change(); String n = o.get(Math.floorMod(o.indexOf(v) + d, o.size())); if (n.equals("nothing")) ar.inside.get(layer).remove(k); else ar.inside.get(layer).put(k, n); } if (!v.equals("nothing") && Sheet.has(v.equals("spring") ? "i_spring" : v)) g.icon(v.equals("spring") ? "i_spring" : v, W - 74, 62, 16, 16, -1); }
        if (settings) setup(g, u, ar, W, H);
        if (linking) { g.fill(96, 41, W - 96, 14, Ui.MINT); g.mid("Click the pipe or door it should lead to. You can switch areas and layers first.", 96 + (W - 96) / 2, 44, Ui.INK, 1, false); }
        String hint = stick ? app.pads.prompt(9) + " build  " + app.pads.prompt(10) + " erase  " + app.pads.prompt(11) + " pick a block  " + app.pads.prompt(12) + " 2D/3D  " + app.pads.prompt(4) + " play here" : three ? "Middle mouse: turn   Wheel: closer   Q E: turn   WASD: move   Right: erase" : "Middle mouse or WASD: move   Wheel: closer   Right: erase   Tab: 3D   H: play from here";
        g.fill(96, H - 13, W - 96, 13, 0xC0141A33); g.text(u.fit(hint, W - 180), 101, H - 10, Ui.SOFT, 1, false); if (hover != null) { String p = hover[0] + ", " + hover[1]; g.text(p, W - g.width(p) - 5, H - 10, Ui.CREAM, 1, false); }
    }
    static String nice(String v) { Thing t = Thing.of(v); return t != null ? t.title : v.isEmpty() ? "-" : Character.toUpperCase(v.charAt(0)) + v.substring(1); }
    private int step(Gfx g, String id, float x, String text, float w, String tip) { Ui u = app.ui; g.fill(x, 3, w, 16, 0xFF222B54); int a = u.spot(id + "-", x, 3, w / 2, 16), b = u.spot(id + "+", x + w / 2, 3, w / 2, 16); g.text("<", x + 2, 7, a > 0 ? Ui.SUN : Ui.SOFT, 1, false); g.text(">", x + w - 7, 7, b > 0 ? Ui.SUN : Ui.SOFT, 1, false); g.mid(text, x + w / 2, 7, Ui.CREAM, 1, false); if (a == 1 || b == 1) u.tip(tip); return a == 2 ? -1 : b == 2 ? 1 : 0; }
    private void inspect(Gfx g, Ui u, float W, float H) {
        Spawn s = picked; Thing th = Thing.of(s.type); float x = W - 129, w = 126, y = 27; g.fill(W - 132, 22, 132, H - 22, 0xF0182042); g.text(u.fit(th.title, 100), x + 2, y, Ui.SUN, 1, false); y += 11; for (String l : u.wrap(th.about, w - 4)) { g.text(l, x + 2, y, Ui.SOFT, .9f, false); y += 9; } y += 4;
        List<String> keys = new ArrayList<>(th.defaults.keySet()); if (!th.tab.equals("Scenery") && !th.tab.equals("Warps")) { if (!s.type.equals("hub")) keys.add("link"); if (!th.tab.equals("Works")) keys.add("when"); if (s.type.matches("platform|box|chunk|hub|jet|blocks|scroller|leave|turner") && !keys.contains("on")) keys.add("on"); }
        for (String k : keys) {
            if (k.equals("points")) continue; String v = s.get(k); if (y > H - 60) break;
            boolean warp = k.equals("to") && !s.type.equals("hop"); String[] c = Thing.choices(s.type, k); String id = "p" + k;
            if (warp) { if (u.button(id, x, y, w - 20, 17, v.isEmpty() ? "Link to..." : "Leads to " + v, Ui.MINT, true, "Then click another pipe or door")) { linking = true; linkFrom = s; linkArea = area; } if (!v.isEmpty() && u.button(id + "x", x + w - 18, y, 18, 17, "x", Ui.CORAL)) { change(); s.p.put("to", ""); } y += 20; continue; }
            if (k.equals("id")) { g.text("Its name: " + v, x + 2, y + 2, 0xFF6673A6, 1, false); y += 12; continue; }
            if (c != null) { boolean yes = c.length == 2 && c[0].equals("0"); int i = Math.max(0, Arrays.asList(c).indexOf(v)), d = u.pick(id, x, y, w, nice(k), yes ? i == 1 ? "Yes" : "No" : nice(c[i]), null); if (d != 0) { change(); s.with(k, c[Math.floorMod(i + d, c.length)]); } y += 17; continue; }
            if (k.equals("text") || k.equals("land")) { g.text(k.equals("text") ? "Text" : "Lands at (x,y from here)", x + 2, y, Ui.SOFT, 1, false); y += 9; String n = u.field(id, x, y, w, v, k.equals("text") ? "type here" : "straight across", 400); if (!n.equals(v)) { dirty = true; s.with(k, n); } y += 18; continue; }
            float step = k.equals("speed") && Math.abs(Float.parseFloat(th.defaults.get(k))) < 1 ? .01f : k.equals("power") ? .02f : k.equals("push") ? .001f : k.equals("aim") || k.equals("turn") ? 5 : k.equals("every") ? 10 : k.equals("size") && s.type.equals("loop") ? .5f : 1;
            int d = u.pick(id, x, y, w, nice(k), v, null); if (d != 0) { change(); float n = s.num(k) + d * step; if (k.equals("n")) n = Math.max(1, Math.min(3, n)); if (k.equals("to")) n = Math.max(0, Math.min(area().layers - 1, n)); if (k.matches("w|h|len|size|arms|every")) n = Math.max(1, n); s.with(k, n == Math.rint(n) ? String.valueOf((int) n) : String.format(java.util.Locale.ROOT, "%.3f", n).replaceAll("0+$", "")); } y += 17;
        }
        if (th.defaults.containsKey("points") && y < H - 60) { float[] p = s.points(); if (u.button("pt+", x, y, 62, 17, "Add point", Ui.SKY)) { change(); float[] q = Arrays.copyOf(p, p.length + 2); q[p.length] = p[p.length - 2] + 4; q[p.length + 1] = p[p.length - 1]; s.points(q); } if (u.button("pt-", x + 64, y, 62, 17, "Remove", Ui.CORAL, p.length > 4, null)) { change(); int k = handle >= 0 && handle < p.length ? handle : p.length - 2; float[] q = new float[p.length - 2]; for (int i = 0, n = 0; i < p.length; i += 2) if (i != k) { q[n++] = p[i]; q[n++] = p[i + 1]; } s.points(q); handle = -1; } y += 20; }
        if (y < H - 52) { int d = u.pick("lay", x, y, w, "Layer", String.valueOf(s.layer + 1), "Put it on another layer"); if (d != 0) { change(); s.layer = Math.max(0, Math.min(area().layers - 1, s.layer + d)); layer = s.layer; } }
        if (u.button("del", x, H - 34, w, 17, "Remove it", Ui.CORAL)) remove(s);
    }
    private void setup(Gfx g, Ui u, Area ar, float W, float H) {
        float w = Math.min(300, W - 110), x = 100, y = 44; u.panel(x, y, w + 12, Math.min(H - 48, 214), Ui.GRAPE); x += 6; y += 8; int d;
        g.text("Level", x, y + 4, Ui.SUN, 1, false); String n = u.field("lname", x + 50, y, w - 50, level.name, "Name", 40); if (!n.equals(level.name)) { level.name = n; dirty = true; } y += 18;
        if ((d = u.pick("time", x, y, w, "Time", level.time == 0 ? "No limit" : String.valueOf(level.time), null)) != 0) { change(); level.time = Math.max(0, Math.min(990, level.time + d * 20)); } y += 17; if ((d = u.pick("rush", x, y, w, "Coin rush", level.rush == 0 ? "No" : level.rush + " coins win", "Over when the time is up. For coin rush houses on the map")) != 0) { change(); level.rush = Math.max(0, level.rush + d * 5); } y += 20;
        g.text("This area", x, y + 4, Ui.SUN, 1, false); n = u.field("aname", x + 50, y, w - 50, ar.name, "Name", 30); if (!n.equals(ar.name)) { ar.name = n; dirty = true; } y += 18;
        if ((d = u.pick("theme", x, y, w, "Theme", nice(ar.theme), null)) != 0) { change(); ar = area(); ar.theme = Area.THEMES[Math.floorMod(Arrays.asList(Area.THEMES).indexOf(ar.theme) + d, Area.THEMES.length)]; } y += 17;
        List<String> mu = new ArrayList<>(List.of("")); mu.addAll(Arrays.asList(Area.THEMES)); mu.addAll(dev.padventure.game.Foe.BOSSES.keySet().stream().sorted().toList()); mu.add("star"); mu.add("odd"); if ((d = u.pick("music", x, y, w, "Music", ar.music.isEmpty() ? "Same as theme" : nice(ar.music), null)) != 0) { change(); ar = area(); ar.music = mu.get(Math.floorMod(mu.indexOf(ar.music) + d, mu.size())); } y += 17;
        if ((d = u.pick("aw", x, y, w, "Width", String.valueOf(ar.w), "Shift for bigger steps")) != 0) { change(); area().size(ar.w + d * (app.host.key(340) ? 40 : 4), ar.h, ar.layers, 0, 0); } y += 17;
        if ((d = u.pick("ah", x, y, w, "Height", String.valueOf(ar.h), null)) != 0) { change(); area().size(ar.w, ar.h + d * 2, ar.layers, 0, 0); } y += 17;
        if ((d = u.pick("al", x, y, w, "Layers", String.valueOf(ar.layers), "How many depths. Taking one away removes what's on it (undo brings it back)")) != 0) { change(); area().size(ar.w, ar.h, ar.layers + d, 0, 0); } y += 20; float bw = (w - 8) / 3;
        if (u.button("newa", x, y, bw, 17, "New area", Ui.MINT)) { change(); Area q = new Area(40, 18, 1); q.name = "Area " + (level.areas.size() + 1); q.theme = "cave"; for (int i = 0; i < q.w; i++) for (int k = 0; k < 3; k++) q.set(0, i, k, Tile.GROUND); level.areas.add(q); area = level.areas.size() - 1; cx = 12; cy = 7; picked = null; }
        if (u.button("dela", x + bw + 4, y, bw, 17, "Remove area", Ui.CORAL, level.areas.size() > 1, "Undo brings it back")) { change(); level.areas.remove(area); area = 0; picked = null; }
        if (u.button("ok", x + bw * 2 + 8, y, bw, 17, "Done", Ui.SUN)) settings = false;
    }
}
