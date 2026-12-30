package dev.padventure.view;

import dev.padventure.game.Ctl;
import dev.padventure.game.Thing;
import java.util.List;

/** Somebody says something. Lines are "who: text"; "@snow" changes where they are. */
public final class TalkView extends View {
    private final List<String> lines; private final Runnable after; private final boolean stage;
    private int at = -1; private float shown; private String who = "", text = "", theme = ""; private boolean left;
    public TalkView(List<String> lines, Runnable after) { this.lines = lines; this.after = after; stage = !lines.isEmpty() && lines.get(0).startsWith("@"); }
    @Override protected boolean over() { return !stage; }
    @Override protected String music() { return stage ? "story" : app.pads == null ? "" : under; }
    String under = "";
    @Override public void shown() { if (at < 0) next(); }
    static String name(String w) { return switch (w) { case "dot" -> "Dot"; case "gizmo" -> "Gizmo"; case "volta" -> "Volta"; case "unplug" -> "Lord Unplug"; case "surge" -> "Surge"; case "driller" -> "Dusty Driller"; case "clog" -> "Captain Clog"; case "frostbyte" -> "Frostbyte"; case "gearhead" -> "Gearhead"; case "blackout" -> "Madame Blackout"; case "gust" -> "Major Gust"; case "you" -> "You"; default -> w; }; }
    private static int color(String w) { return switch (w) { case "gizmo" -> 0xFFD9824A; case "volta" -> Ui.SKY; case "unplug" -> Ui.GRAPE; case "surge", "driller" -> Ui.SUN; case "clog", "frostbyte" -> 0xFF7FD8FF; case "gearhead" -> 0xFFE08A52; case "blackout" -> 0xFFFF7AC8; case "gust" -> 0xFFD8F0FF; case "you" -> Ui.CORAL; default -> Ui.MINT; }; }
    private void next() {
        while (++at < lines.size()) {
            String l = lines.get(at);
            if (l.startsWith("@")) { theme = l.substring(1).trim(); continue; }
            int c = l.indexOf(':'); String w = c > 0 && c < 11 ? l.substring(0, c).trim() : "dot";
            if (!w.equals(who)) left = !left;
            who = w; text = fill(app, c > 0 && c < 11 ? l.substring(c + 1).trim() : l); shown = 0;
            return;
        }
        end();
    }
    private boolean over;
    private void end() { if (over) return; over = true; Runnable r = after; if (stage) app.go(() -> { app.pop(); if (r != null) r.run(); }); else { app.pop(); if (r != null) r.run(); } }
    /** {JUMP} becomes what that button is called on the controller in use */
    static String fill(App app, String s) { String[] k = {"JUMP", "RUN", "SPIN", "ITEM", "PAUSE", "UP", "DOWN", "LEFT", "RIGHT"}; for (int i = 0; i < k.length; i++) if (s.contains("{" + k[i] + "}")) s = s.replace("{" + k[i] + "}", app.pads.prompt(i)); return s; }
    private void press() { if (time < 12) return; if (shown < text.length()) shown = text.length(); else { app.sound("tick"); next(); } }
    @Override public void tick() {
        if (over) return;
        if (shown < text.length()) { shown += .6f; if ((int) shown % 4 == 0) app.sound("talk", switch (who) { case "unplug" -> .55f; case "surge", "gearhead" -> .7f; case "clog", "driller" -> .62f; case "frostbyte" -> .8f; case "gust" -> 1.1f; case "blackout" -> 1.35f; case "gizmo" -> .85f; case "volta" -> 1.25f; default -> 1.5f; }); }
        Ctl c = app.pads.menu;
        if (c.hit(Ctl.OK) || c.hit(Ctl.JUMP)) press(); else if (c.hit(Ctl.PAUSE)) end();
    }
    @Override protected boolean menus() { return false; }
    @Override public boolean click(float x, float y, int b) { press(); return true; }
    @Override public boolean key(int k, int mods) { if (k == 256) { end(); return true; } return false; }
    @Override public void draw(Gfx g, float a) {
        Mesh m = app.mesh.clear(); float t = time + a, wide = g.w() / (float) g.h();
        if (stage) {
            Stage.backdrop(m, g, theme, 0, 6, t, 0);
            Cam c = new Cam(); c.wide = wide; c.y = 2.1f; c.z = 13; c.pitch = -.08f;
            for (int x = -14; x < 14; x++) { float[] u = Sheet.at("ground_up_" + theme), f = Sheet.at("ground_top_" + theme), s = Sheet.at("ground_side_" + theme); for (int z = -3; z < 3; z++) m.quad(x, 0, z + 1, x + 1, 0, z + 1, x + 1, 0, z, x, 0, z, u[0], u[1], u[2], u[3], -1); m.quad(x, -1, 3, x + 1, -1, 3, x + 1, 0, 3, x, 0, 3, f[0], f[1], f[2], f[3], -1); m.quad(x, -2, 3, x + 1, -2, 3, x + 1, -1, 3, x, -1, 3, s[0], s[1], s[2], s[3], -1); }
            java.util.LinkedHashSet<String> cast = new java.util.LinkedHashSet<>(); cast.add("you"); String th = "";
            for (int i = 0; i <= Math.min(at, lines.size() - 1); i++) { String l = lines.get(i); if (l.startsWith("@")) { cast.clear(); cast.add("you"); continue; } int q = l.indexOf(':'); if (q > 0 && q < 11) cast.add(l.substring(0, q).trim()); }
            int i = 0, n = cast.size();
            for (String w : cast) { float x = n == 1 ? 0 : -4.6f + 9.2f * i / (n - 1); boolean talking = w.equals(who); m.push().move(x, talking ? Math.abs((float) Math.sin(t * .2f)) * (shown < text.length() ? .22f : 0) : 0, 0).scale(1.35f).ry(x < 0 ? .45f : -.45f); Models.who(m, w, t, talking || who.isEmpty() ? -1 : 0xFFB8B8C8); m.pop(); m.tex(0); i++; }
            g.mesh(m, c.matrix());
        } else g.fill(0, 0, g.w(), g.h(), 0x50101630);
        if (text.isEmpty()) return;
        float w = Math.min(g.w() - 40, 380), h = 62, x = (g.w() - w) / 2, y = stage ? g.h() - h - 14 : 26, in = Math.min(1, (time + a) / 9);
        y += (1 - in) * (stage ? 80 : -80);
        app.ui.panel(x, y, w, h, color(who));
        float nw = g.width(name(who)) + 16, nx = left ? x + 10 : x + w - nw - 10;
        g.fill(nx, y - 9, nw, 13, color(who)); g.text(name(who), nx + 8, y - 6, Ui.INK, 1, false);
        float tx = x + 14; if (!stage) { tx += 44; Mesh q = app.hud.clear(); Cam c = new Cam(); c.wide = wide; c.flat = g.h() / 2f; c.x = g.w() / 2f; c.y = -g.h() / 2f; q.push().move(x + 30, -(y + 52), 0).scale(21).ry(.3f); Models.who(q, who, t, -1); q.pop(); g.mesh(q, c.matrix()); }
        String s = text.substring(0, Math.min(text.length(), (int) shown)); int k = 0;
        // broken up by the whole text, so words don't jump to the next line while they're typed
        int left = s.length(); for (String l : app.ui.wrap(text, w - (tx - x) - 14)) { if (left <= 0) break; g.text(l.substring(0, Math.min(left, l.length())), tx, y + 14 + k++ * 11, Ui.CREAM, 1, false); left -= l.length() + 1; }
        if (shown >= text.length() && (int) (t / 16) % 2 == 0) { String b = app.pads.prompt(9); g.text(b, x + w - g.width(b) - 8, y + h - 12, Ui.SUN, 1, false); }
    }
}
