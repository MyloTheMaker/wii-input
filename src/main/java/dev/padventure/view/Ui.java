package dev.padventure.view;

import dev.padventure.game.Ctl;
import java.util.ArrayList;
import java.util.List;

/** Buttons and the like. They're drawn and answered in one go, and a controller can jump between them. */
public final class Ui {
    public static final int INK = 0xFF141A33, NAVY = 0xF01B2344, LINE = 0xFF33407A, CREAM = 0xFFFFF6E0, SOFT = 0xFFA9B4DE, CORAL = 0xFFFF6B5E, SUN = 0xFFFFC93C, MINT = 0xFF3DDC97, SKY = 0xFF43B5FF, GRAPE = 0xFF9B7BFF;
    private record Spot(String id, float x, float y, float w, float h) {}
    public Gfx g; public App app;
    public float mx, my;
    public boolean clicked, right, down; public float wheel;
    /** controller buttons pressed since the last picture */
    public int press;
    public String focus = "", typing = "";
    public final StringBuilder typed = new StringBuilder(); public int erase;
    private List<Spot> spots = new ArrayList<>(), old = new ArrayList<>();
    private boolean mouse; private float lx = -1, ly;
    private String tip = ""; private int blink;
    /** false while something else is on top */
    public boolean live = true;

    public void begin(Gfx g) {
        this.g = g; blink++; tip = "";
        if (lx >= 0 && (Math.abs(mx - lx) > .6f || Math.abs(my - ly) > .6f)) mouse = true;
        if (press != 0) mouse = false;
        lx = mx; ly = my;
        old = spots; spots = new ArrayList<>();
    }
    /** after everything is drawn: moves the focus and forgets this picture's clicks */
    public void end() {
        if (live && typing.isEmpty()) {
            int dx = (press & Ctl.LEFT) != 0 ? -1 : (press & Ctl.RIGHT) != 0 ? 1 : 0, dy = (press & Ctl.UP) != 0 ? -1 : (press & Ctl.DOWN) != 0 ? 1 : 0;
            if ((dx != 0 || dy != 0) && !spots.isEmpty()) { mouse = false; go(dx, dy); }
            if (spots.stream().noneMatch(s -> s.id.equals(focus)) && !spots.isEmpty() && !mouse) focus = spots.get(0).id;
        }
        if (!tip.isEmpty()) { float w = 0; String[] l = wrap(tip, 190); for (String s : l) w = Math.max(w, g.width(s)); float x = Math.min(g.w() - w - 10, mouse ? mx + 8 : spotX() + 6), y = mouse ? my + 12 : spotY(); y = Math.min(y, g.h() - l.length * 10 - 8); g.fill(x - 4, y - 3, w + 8, l.length * 10 + 5, INK); g.fill(x - 4, y - 3, 2, l.length * 10 + 5, SUN); for (int i = 0; i < l.length; i++) g.text(l[i], x + 1, y + i * 10, CREAM, 1, false); }
        press = 0; clicked = right = false; wheel = 0; typed.setLength(0); erase = 0;
    }
    private Spot spot() { for (Spot s : spots) if (s.id.equals(focus)) return s; return null; }
    private float spotX() { Spot s = spot(); return s == null ? 10 : s.x; }
    private float spotY() { Spot s = spot(); return s == null ? 10 : s.y + s.h + 5; }
    private void go(int dx, int dy) {
        Spot at = spot();
        if (at == null) { focus = spots.get(0).id; return; }
        float cx = at.x + at.w / 2, cy = at.y + at.h / 2, best = 1e9f; Spot to = null;
        for (Spot s : spots) {
            if (s == at) continue;
            float ex = s.x + s.w / 2 - cx, ey = s.y + s.h / 2 - cy, ahead = dx != 0 ? ex * dx : ey * dy;
            if (ahead <= 1.5f) continue;
            float gapA = dx != 0 ? Math.max(0, Math.max(s.x - at.x - at.w, at.x - s.x - s.w)) : Math.max(0, Math.max(s.y - at.y - at.h, at.y - s.y - s.h)), gapB = dx != 0 ? Math.max(0, Math.max(s.y - at.y - at.h, at.y - s.y - s.h)) : Math.max(0, Math.max(s.x - at.x - at.w, at.x - s.x - s.w));
            float d = gapA + gapB * 3 + (dx != 0 ? Math.abs(ey) : Math.abs(ex)) * .3f + ahead * .1f;
            if (d < best) { best = d; to = s; }
        }
        if (to != null) { focus = to.id; app.sound("tick"); }
    }
    public boolean over(float x, float y, float w, float h) { return live && mx >= x && my >= y && mx < x + w && my < y + h; }
    /** something that can be picked: 0 nothing, 1 looked at, 2 pressed, 3 pressed with the other button */
    public int spot(String id, float x, float y, float w, float h) {
        if (!live) return 0;
        spots.add(new Spot(id, x, y, w, h));
        boolean over = over(x, y, w, h);
        if (over && mouse) { if (!focus.equals(id)) focus = id; }
        boolean on = focus.equals(id) && (over || !mouse);
        if (over && clicked) { clicked = false; mouse = true; return 2; }
        if (over && right) { right = false; return 3; }
        if (on && !mouse && typing.isEmpty() && (press & Ctl.OK) != 0) { press &= ~Ctl.OK; return 2; }
        return on ? 1 : 0;
    }
    public void tip(String t) { if (t != null) tip = t; }

    /** A key cap: it sinks in when you're on it. */
    public boolean button(String id, float x, float y, float w, float h, String label, int color) { return button(id, x, y, w, h, label, color, true, null); }
    public boolean button(String id, float x, float y, float w, float h, String label, int color, boolean on, String tip) {
        int s = on ? spot(id, x, y, w, h) : 0;
        boolean hot = s > 0;
        float d = hot ? 1 : 0;
        g.fill(x, y + 2, w, h - 1, hot ? Mesh.shade(color, .55f) : 0xFF0C1126);
        g.fill(x, y + d, w, h - 3, hot ? color : on ? 0xFF2B3668 : 0xFF222A4C);
        g.fill(x, y + d, w, 1, hot ? Mesh.shade(color, 1.35f) : 0xFF40508F);
        if (!hot) g.fill(x, y + d, 2, h - 3, on ? color : 0xFF3A4470);
        label = fit(label, w - 8);
        g.mid(label, x + w / 2 + (hot ? 0 : 1), y + d + (h - 3) / 2 - 4, !on ? 0xFF6673A6 : hot ? dark(color) ? 0xFFFFFFFF : INK : CREAM, 1, !hot || dark(color));
        if (hot) tip(tip);
        if (s == 2) { app.sound("ok"); return true; }
        return false;
    }
    private static boolean dark(int c) { return (c >> 16 & 255) * .3 + (c >> 8 & 255) * .59 + (c & 255) * .11 < 135; }
    /** "Name  < value >": -1 or 1 when somebody changes it */
    public int pick(String id, float x, float y, float w, String label, String value, String tip) {
        int s = spot(id, x, y, w, 16); boolean hot = s > 0;
        g.fill(x, y, w, 15, hot ? 0xFF2F3B73 : 0xFF222B54); if (hot) g.fill(x, y, 2, 15, SUN);
        float half = label.isEmpty() ? 0 : w * .46f;
        if (!label.isEmpty()) g.text(fit(label, half - 8), x + 6, y + 4, hot ? CREAM : SOFT, 1, false);
        String v = fit(value, w - half - 26);
        g.mid(v, x + half + (w - half) / 2, y + 4, CREAM, 1);
        g.text("<", x + half + 4, y + 4, hot ? SUN : 0xFF5C6AA8, 1, false); g.text(">", x + w - 11, y + 4, hot ? SUN : 0xFF5C6AA8, 1, false);
        if (hot) tip(tip);
        if (s == 2) { app.sound("tick"); return over(x, y, w, 16) && mx < x + half + (w - half) / 2 ? -1 : 1; }
        if (hot && (press & (Ctl.LEFT | Ctl.RIGHT)) != 0) { int d = (press & Ctl.LEFT) != 0 ? -1 : 1; press &= ~(Ctl.LEFT | Ctl.RIGHT); app.sound("tick"); return d; }
        if (hot && wheel != 0 && over(x, y, w, 16)) { int d = wheel > 0 ? 1 : -1; wheel = 0; return d; }
        return 0;
    }
    public boolean toggle(String id, float x, float y, float w, String label, boolean v, String tip) { return pick(id, x, y, w, label, v ? "On" : "Off", tip) != 0 ? !v : v; }
    /** Somewhere to type. Gives back what's in it now. */
    public String field(String id, float x, float y, float w, String value, String empty, int most) {
        int s = spot(id, x, y, w, 16); boolean on = typing.equals(id);
        if (s == 2) { typing = id; on = true; } else if (on && (clicked && !over(x, y, w, 16))) { typing = ""; on = false; }
        if (on) { for (int i = 0; i < erase && !value.isEmpty(); i++) value = value.substring(0, value.length() - 1); value += typed; if (value.length() > most) value = value.substring(0, most); typed.setLength(0); erase = 0; }
        g.fill(x, y, w, 15, on ? 0xFF0E1430 : 0xFF1A2146); g.fill(x, y + 14, w, 1, on ? SUN : s > 0 ? SKY : LINE);
        String v = value; while (g.width(v) > w - 12 && !v.isEmpty()) v = v.substring(1);
        if (value.isEmpty() && !on) g.text(fit(empty, w - 8), x + 4, y + 4, 0xFF6673A6, 1, false); else g.text(v + (on && blink / 20 % 2 == 0 ? "_" : ""), x + 4, y + 4, CREAM, 1, false);
        return value;
    }
    public void panel(float x, float y, float w, float h, int color) { g.fill(x + 2, y + 3, w, h, 0x70080C1E); g.fill(x, y, w, h, NAVY); g.fill(x, y, w, 2, color); }
    public String fit(String s, float w) { if (g.width(s) <= w) return s; while (!s.isEmpty() && g.width(s + "..") > w) s = s.substring(0, s.length() - 1); return s + ".."; }
    public String[] wrap(String s, float w) {
        List<String> l = new ArrayList<>(); StringBuilder b = new StringBuilder();
        for (String p : s.split(" ")) { if (b.length() > 0 && g.width(b + " " + p) > w) { l.add(b.toString()); b.setLength(0); } if (b.length() > 0) b.append(' '); b.append(p); }
        l.add(b.toString());
        return l.toArray(new String[0]);
    }
    public void title(String s, int color) { g.fill(0, 0, g.w(), 24, INK); g.fill(0, 24, g.w(), 2, color); g.text(s, 12, 8, CREAM, 1.2f, true); }
    /** what the buttons do, along the bottom */
    public void help(Object... o) {
        float x = 10, y = g.h() - 14;
        g.fill(0, y - 5, g.w(), 19, 0xD0101630);
        for (int i = 0; i + 1 < o.length; i += 2) {
            String b = o[i] instanceof Integer n ? app.pads.prompt(n) : o[i].toString(), t = o[i + 1].toString(); float w = g.width(b) + 8;
            g.fill(x, y - 2, w, 12, CREAM); g.fill(x, y + 9, w, 1, 0xFFB8AC8C); g.text(b, x + 4, y, INK, 1, false);
            g.text(t, x + w + 4, y, SOFT, 1, false); x += w + g.width(t) + 14;
        }
    }
}
