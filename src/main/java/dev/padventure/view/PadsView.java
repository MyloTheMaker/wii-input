package dev.padventure.view;

import dev.padventure.pad.Btn;
import dev.padventure.pad.CubeAdapter;
import dev.padventure.pad.Layout;
import dev.padventure.pad.Pad;
import dev.padventure.pad.SwitchPad;
import dev.padventure.pad.WiiPad;
import java.util.List;
import java.util.TreeSet;

/** Everything about controllers: what's there, what it's pressing, and what the buttons do. */
public final class PadsView extends View {
    private String on = ""; private int catching = -1, wait, setup = -1; private float scroll;
    /** what the set-up asks for, one after another */
    private static final int[] ASK = {0, 1, 2, 3, 4, 5, 6, 7, 8};
    @Override protected String music() { return "map"; }
    @Override public void gone() { app.pads.wild = null; app.cfg.save(app.pads); }
    @Override protected boolean menus() { return catching < 0 && wait == 0; }
    @Override public boolean key(int k, int mods) { if (catching >= 0 && k == 256) { catching = setup = -1; return true; } if (k == 256) { back(); return true; } return catching >= 0; }
    @Override public void tick() {
        app.pads.wild = catching >= 0 ? on : null;
        if (wait > 0) wait--;
        if (catching < 0 || wait > 0) return;
        Pad p = app.pads.by(on); if (p == null) { catching = setup = -1; return; }
        TreeSet<Integer> f = app.pads.fresh.get(p.id); if (f == null || f.isEmpty()) return;
        app.pads.set(p, ASK[catching], f.first()); app.sound("ok");
        // set-up fills the menu too, so an unknown controller can use it afterwards
        if (setup >= 0) { if (catching == 0) app.pads.set(p, 9, f.first()); if (catching == 1) app.pads.set(p, 10, f.first()); if (++setup < ASK.length) { catching = setup; wait = 14; } else { catching = setup = -1; wait = 14; app.toast("All set up"); } }
        else { catching = -1; wait = 14; }
    }
    @Override public boolean scroll(float x, float y, float d) { scroll = Math.max(0, scroll - d * 20); return false; }
    @Override public void draw(Gfx g, float a) {
        Ui u = app.ui; float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Stage.backdrop(m, g, "cave", 0, 6, t, 0); Cam k = new Cam(); k.wide = W / H; k.y = 8; k.z = 22; g.mesh(m, k.matrix());
        u.title("Controllers", Ui.SKY); List<Pad> all = app.pads.all; float lw = Math.min(150, W * .33f), y = 34;
        if (app.pads.by(on) == null) on = app.pads.last != null ? app.pads.last.id : all.isEmpty() ? "" : all.get(0).id;
        for (Pad p : all) { boolean me = p.id.equals(on); int s = u.spot("p" + p.id, 10, y, lw, 22); g.fill(10, y, lw, 21, me ? Ui.SKY : s > 0 ? 0xFF33407A : 0xE01B2344); TreeSet<Integer> d = app.pads.down.get(p.id); boolean live = d != null && !d.isEmpty() || Math.hypot(p.lx, p.ly) > .4; g.icon(p.layout.icon, 13, y + 2, 17, 17, live ? Ui.SUN : me ? Ui.INK : Ui.CREAM); g.text(u.fit(p.title(), lw - 28), 34, y + (p.battery >= 0 ? 3 : 7), me ? Ui.INK : Ui.CREAM, 1, false); if (p.battery >= 0) g.text(p.battery + "%", 34, y + 12, me ? Ui.INK : Ui.SOFT, .8f, false); if (s == 2) { on = p.id; app.sound("tick"); } y += 24; if (y > H - 90) break; }
        if (u.button("pair", 10, H - 46, lw, 18, "Pair a Wii Remote", Ui.MINT, true, "Press the red SYNC button under its battery cover, then this")) app.host.pair();
        int ny = 0; for (String n : app.host.news()) for (String l : u.wrap(n, lw)) if (y + 4 + ny * 10 < H - 58) g.text(l, 10, y + 4 + ny++ * 10, Ui.SUN, 1, true);
        Pad p = app.pads.by(on); float x = lw + 22, w = W - x - 10;
        if (p == null) { g.text("Connect one, or use the keyboard.", x, 40, Ui.CREAM, 1, true); u.help(10, "Back"); return; }
        u.panel(x, 34, w, H - 58, Ui.SKY); g.text(p.title(), x + 10, 42, Ui.CREAM, 1.2f, false); if (!p.name.equals(p.title())) g.text(u.fit(p.name, w - 120), x + 10, 55, Ui.SOFT, 1, false);
        // what it says right now
        float sx = x + w - 34; stick(g, sx, 53, p.lx, p.ly); stick(g, sx - 34, 53, p.rx, p.ry); StringBuilder b = new StringBuilder(); TreeSet<Integer> d = app.pads.down.get(p.id); if (d != null) for (int c : d) b.append(b.isEmpty() ? "" : " + ").append(p.layout.name(c)); g.text(u.fit(b.isEmpty() ? "Press anything to test it" : b.toString(), w - 90), x + 10, 66, b.isEmpty() ? 0xFF6673A6 : Ui.SUN, 1, false);
        float by = 78; int col = w > 300 ? 2 : 1; float cw = (w - 20 - (col - 1) * 8) / col; int[][] map = app.pads.map(p); int rows = 0;
        for (int i = 0; i < 9; i++) { float bx = x + 10 + i % col * (cw + 8), yy = by + i / col * 16; rows = i / col + 1; boolean me = catching >= 0 && ASK[catching] == i; int s = catching < 0 ? u.spot("b" + i, bx, yy, cw, 15) : 0; g.fill(bx, yy, cw, 15, me ? Ui.CORAL : s > 0 ? 0xFF33407A : 0xFF222B54); g.text(Layout.ACTIONS[i], bx + 5, yy + 4, me ? Ui.INK : Ui.SOFT, 1, false); StringBuilder v = new StringBuilder(); for (int c : map[i]) if (named(p, c)) v.append(v.isEmpty() ? "" : ", ").append(p.layout.name(c)); String q = me ? "press it now" : u.fit(v.isEmpty() ? i > 4 ? "stick" : "-" : v.toString(), cw * .56f); g.text(q, bx + cw - g.width(q) - 5, yy + 4, me ? Ui.INK : Ui.CREAM, 1, false); if (s == 2) { catching = i; wait = 14; app.sound("tick"); } }
        by += rows * 16 + 3; float bw = (w - 28) / 3;
        if (u.button("all", x + 10, by, bw, 17, "Set up all", Ui.SUN, catching < 0, "Asks for one button after another. For controllers nobody has heard of")) { setup = 0; catching = 0; wait = 14; }
        if (u.button("std", x + 14 + bw, by, bw, 17, "Reset", Ui.CORAL, app.pads.own.containsKey(p.key()), null)) app.pads.reset(p);
        String special = null, tip = null;
        if (WiiPad.remote(p.layout)) { special = "Held: " + WiiPad.hold; tip = "With nothing plugged in. Sideways: 2 jumps, 1 runs, shake to spin"; } else if (p.layout == Layout.JOYCON_L || p.layout == Layout.JOYCON_R || p.layout == Layout.JOYCONS) { special = SwitchPad.together ? "Joy-Cons: pair" : "Joy-Cons: apart"; tip = "One player with both, or two players with one each"; } else if (p.id.startsWith("057e:0337/")) { special = p.layout == Layout.BONGOS ? "It's bongos" : "It's a controller"; tip = "The adapter can't tell bongos from a controller. Left and right walk, both jump, clap to spin"; }
        if (special != null && u.button("sp", x + 18 + bw * 2, by, bw, 17, special, Ui.MINT, true, tip)) { if (WiiPad.remote(p.layout)) WiiPad.hold = WiiPad.hold.equals("upright") ? "sideways" : "upright"; else if (p.id.startsWith("057e:0337/")) CubeAdapter.bongos ^= 1 << p.id.charAt(10) - '1'; else SwitchPad.together = !SwitchPad.together; }
        if (!p.note.isEmpty()) { int i = 0; for (String l : u.wrap(p.note, w - 20)) g.text(l, x + 10, by + 22 + i++ * 10, Ui.SUN, 1, false); }
        if (catching >= 0) u.help("Esc", "Stop"); else u.help(9, "Change a button", 10, "Back");
    }
    private static boolean named(Pad p, int c) { return p.layout == Layout.GENERIC || p.layout == Layout.MAT ? c >= Btn.RAW || c >= Btn.UP && c <= Btn.LEFT : !p.layout.name(c).startsWith("#"); }
    private static void stick(Gfx g, float x, float y, float vx, float vy) { g.fill(x - 13, y - 13, 26, 26, 0xFF141A33); g.fill(x - 13, y, 26, 1, 0xFF2A3566); g.fill(x, y - 13, 1, 26, 0xFF2A3566); g.fill(x + vx * 11 - 2, y - vy * 11 - 2, 5, 5, Math.hypot(vx, vy) > .2 ? Ui.SUN : Ui.SOFT); }
}
