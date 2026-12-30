package dev.padventure.view;

import dev.padventure.game.Badge;
import dev.padventure.game.Ctl;
import dev.padventure.game.Ent;
import dev.padventure.game.Foe;
import dev.padventure.game.Gadget;
import dev.padventure.game.Level;
import dev.padventure.game.Player;
import dev.padventure.game.Power;
import dev.padventure.game.Sim;
import dev.padventure.pad.Pad;
import java.util.ArrayList;
import java.util.List;

/** Playing a level. */
public class PlayView extends View {
    protected final Level level; protected final String number; protected final Session who; private final java.util.function.BiConsumer<Sim, String> end;
    public Sim sim; protected final Bits bits = new Bits();
    private int intro = 110, over = -1; private float coins, score; private int coinPop, medalPop; private int hadMedals, best;
    public boolean paused;
    /** instead of players: moves that were recorded, 8 moments each */
    public int[] robot;

    /** end is told "normal", "secret", "leave" or "over" */
    public PlayView(Level level, String number, Session who, int had, Sim.Back from, java.util.function.BiConsumer<Sim, String> end) { this.level = level; this.number = number; this.who = who; this.end = end; hadMedals = had; back = from; }
    private Sim.Back back; private int kept;
    @Override public void shown() { if (sim == null) start(); paused = false; }
    private void start() {
        who.app.art(who.adv); if (Art.now != null) Art.now.ready(level);
        sim = who.start(level, back); bits.clear(); over = -1;
        // medals from before the checkpoint stay
        sim.medals = kept; if (kept != 0) for (Ent e : sim.ents()) if (e.type.equals("medal") && (kept >> e.from.whole("n") - 1 & 1) != 0) e.gone = true;
        coins = sim.coins; score = sim.score;
    }
    @Override protected boolean menus() { return paused || sim != null && sim.done != null && sim.doneT > 150; }
    @Override protected String music() { if (sim == null) return ""; if (sim.lost) return ""; if (sim.done != null) return "win"; if (sim.oddT > 0) return "odd"; for (Player p : sim.players) if (p.star > 0 || p.giant > 0) return "star"; if (sim.boss != null && sim.boss.dying == 0) return sim.boss.type; if (Stage.skinned(sim.here()) && Art.now.sings(sim.here().skin.song)) { String n = sim.here().skin.song; return "own:" + Art.round + ":" + (level.time > 0 && sim.clock < 100 ? Art.now.quick(n) : n); } String m = sim.here().music; return m.isEmpty() ? sim.here().theme : m; }
    @Override public void back() { if (sim.done != null) return; if (paused) { paused = false; app.sound("back"); } else pause(); }
    protected void pause() { if (sim.done == null && !sim.lost) { paused = true; app.ui.focus = "go"; app.sound("pause"); } }
    @Override public boolean key(int k, int mods) { if (k == -1) return !paused; if (k == 256) { back(); return true; } return paused; }
    @Override public void tick() {
        if (paused) { if (app.pads.menu.hit(Ctl.PAUSE)) { paused = false; app.sound("back"); } return; }
        if (intro > 0) { intro--; if (intro > 70 || app.busy()) return; }
        if (app.busy() && over < 0) return;
        if (robot == null) for (Player p : sim.players) { Ctl c = app.pads.ctl[p.slot]; if (c.hit(Ctl.PAUSE)) { pause(); return; } p.in.x = c.x; p.in.y = c.y; p.in.held = c.held; p.in.pressed = c.pressed; }
        else { Player p = sim.players.get(0); int i = sim.time / 8, b = i < robot.length ? robot[i] : 0; if (sim.time % 8 == 0) { p.in.next(b & ~(Ctl.JUMP | Ctl.DOWN | Ctl.SPIN), 0, 0); if (p.vy > .05f && (b & Ctl.JUMP) != 0) p.in.next(b, 0, 0); } else p.in.next(b, 0, 0); }
        sim.tick();
        for (Player p : sim.players) p.in.seen();
        for (Sim.Fx f : sim.fx) { bits.see(f.what(), f.x(), f.y(), f.layer()); hear(f); }
        sim.fx.clear(); bits.tick();
        if (!sim.talk.isEmpty()) { List<String> l = new ArrayList<>(); for (String[] t : sim.talk) l.add(t[0] + ": " + t[1]); sim.talk.clear(); TalkView v = new TalkView(l, null); v.under = music(); if (robot == null) app.open(v); }
        coins += (sim.coins - coins) * .3f; score += (sim.score - score) * .16f; if (coinPop > 0) coinPop--; if (medalPop > 0) medalPop--;
        if (sim.back != null && sim.back != back) { back = sim.back; kept = sim.medals; }
        if (sim.lost && over < 0) { over = 0; sim.lives--; app.sound(sim.lives <= 0 ? "over" : "lost"); }
        if (over >= 0 && ++over == 30) {
            for (Player p : sim.players) { p.power = Power.SMALL; }
            who.keep(sim);
            if (sim.lives <= 0) { who.save.lives = 5; app.go(() -> end.accept(sim, "over")); } else app.go(this::start);
        }
        if (sim.done != null && sim.doneT > 170 && (app.pads.menu.hit(Ctl.OK) || app.pads.menu.hit(Ctl.JUMP) || clicked)) leave(sim.done);
        clicked = false;
    }
    private boolean clicked, left;
    @Override public boolean click(float x, float y, int b) { if (sim.done != null) clicked = true; return false; }
    private void leave(String how) { if (left || app.busy()) return; left = true; if (sim.done != null) sim.medals |= hadMedals; for (Player p : sim.players) if (!p.live()) p.power = Power.SMALL; if (sim.done != null) who.keep(sim); app.go(() -> end.accept(sim, how)); }
    private void hear(Sim.Fx f) {
        String s = f.what(); float p = 1;
        switch (s) {
            case "coin" -> coinPop = 8;
            case "medal" -> medalPop = 40;
            case "stomp" -> { int c = 0; for (Player q : sim.players) c = Math.max(c, q.combo); p = 1 + Math.min(7, Math.max(0, c - 1)) * .12f; }
            case "grind" -> { if (sim.time % 3 != 0) return; }
            case "skid", "skim", "spark" -> { if (sim.time % 2 != 0) return; }
            default -> { }
        }
        app.sound(s, p);
        if (app.cfg.buzz && robot == null && (s.equals("hurt") || s.equals("die") || s.equals("slam") || s.equals("blast") || s.equals("goal") || s.equals("bosshit"))) for (int i = 0; i < 4; i++) { Pad d = app.pads.by(app.pads.seat[i]); if (d == null && i == 0) d = app.pads.last; if (d != null) d.buzz(s.equals("slam") ? 70 : 170); }
    }

    // ---------------------------------------------------------------- what you see
    @Override public void draw(Gfx g, float a) {
        if (sim == null) return;
        if (paused || intro > 70 || app.top() != this) a = 1;
        float wide = g.w() / (float) g.h(), t = sim.time + a;
        Cam c = new Cam(); Stage.look(c, sim, a, wide);
        if (!app.cfg.shake && sim.shake > 0) { int k = sim.shake; sim.shake = 0; Stage.look(c, sim, a, wide); sim.shake = k; }
        Mesh m = app.mesh.clear(); Stage.play(m, g, sim, c, a, g.slim()); bits.draw(m, a);
        float[] v = c.matrix();
        g.mesh(m, v);
        if (sim.dark) night(g, c, a);
        if (sim.effect("moon")) g.fill(0, 0, g.w(), g.h(), 0x182A3CFF);
        if (sim.warpT > 0) iris(g, c, a);
        if (robot == null) words(g, c, a);
        if (robot == null) hud(g, t, a);
        if (intro > 0 && robot == null) card(g, a);
        if (sim.done != null && robot == null) done(g, a);
        if (over >= 0 && sim.lives <= 0) { g.fill(0, 0, g.w(), g.h(), 0xA0101630); big(g, "GAME OVER", g.h() * .42f, 3.4f, t, new int[]{Ui.CORAL}); }
        if (paused) menu(g);
    }
    private static void big(Gfx g, String s, float y, float size, float t, int[] c) { Mesh m = new Mesh(); Cam k = flat(g); m.push().move(g.w() / 2f - Letters.wide(s) * size / 2, -y - 3.5f * size, 0).scale(size); Letters.draw(m, s, t, c, true); m.pop(); g.mesh(m, k.matrix()); }
    /** a camera for things drawn on the glass: x to the right, y down as minus */
    public static Cam flat(Gfx g) { Cam c = new Cam(); c.wide = g.w() / (float) g.h(); c.flat = g.h() / 2f; c.x = g.w() / 2f; c.y = -g.h() / 2f; c.pitch = 0; return c; }
    private float[] spot(Gfx g, Cam c, Player p, float a) { float[] q = c.see(p.px + (p.x - p.px) * a, p.py + (p.y - p.py) * a + p.h / 2, Stage.z(p.z)); return q == null ? new float[]{g.w() / 2f, g.h() / 2f} : new float[]{(q[0] * .5f + .5f) * g.w(), (.5f - q[1] * .5f) * g.h()}; }
    private void night(Gfx g, Cam c, float a) { Player p = sim.leader(); if (p == null) return; float[] s = spot(g, c, p, a); float k = 9; for (float y = 0; y < g.h(); y += k) for (float x = 0; x < g.w(); x += k) { float d = (float) Math.hypot(x + k / 2 - s[0], y + k / 2 - s[1]); int q = (int) Math.max(0, Math.min(225, (d - 46) * 3.4f)); if (q > 0) g.fill(x, y, k, k, q << 24 | 0x060818); } }
    /** closes around you when you go through a pipe or door */
    private void iris(Gfx g, Cam c, float a) {
        float t = sim.warpT + a, k = t < 40 ? Math.max(0, 1 - Math.max(0, t - 16) / 22) : Math.min(1, (t - 42) / 20); if (k >= 1) return; k = Math.max(0, k);
        Player p = sim.leader(); if (p == null) p = sim.players.get(0); float[] s = spot(g, c, p, a); float r = k * k * (float) Math.hypot(g.w(), g.h()) * .75f;
        for (float y = 0; y < g.h(); y += 3) { float dy = y + 1.5f - s[1], hw = Math.abs(dy) >= r ? 0 : (float) Math.sqrt(r * r - dy * dy); g.fill(0, y, Math.max(0, s[0] - hw), 3, 0xFF0A0E22); g.fill(s[0] + hw, y, Math.max(0, g.w() - s[0] - hw), 3, 0xFF0A0E22); }
    }
    /** signs, and what to press */
    private void words(Gfx g, Cam c, float a) {
        for (Ent e : sim.ents()) if (e instanceof Gadget d && d.open > .05f && (d.type.equals("sign") || d.type.equals("npc"))) {
            float[] q = c.see(d.x, d.y + (d.type.equals("npc") ? 2.3f : 1.7f), Stage.z(d.layer)); if (q == null) continue;
            String s = d.type.equals("npc") ? "{UP}: talk" : d.from.get("text"); String[] l = app.ui.wrap(TalkView.fill(app, s), 170); float w = 0; for (String x : l) w = Math.max(w, g.width(x));
            float k = Math.min(1, d.open), h = l.length * 10 + 7, x = Math.max(4, Math.min(g.w() - w - 16, (q[0] * .5f + .5f) * g.w() - w / 2 - 6)), y = Math.max(40, (.5f - q[1] * .5f) * g.h() - h - 4) + (1 - k) * 8;
            g.fill(x + 2, y + 2, w + 12, h, Mesh.fade(0x80080C1E, k)); g.fill(x, y, w + 12, h, Mesh.fade(Ui.CREAM, k)); g.fill(x, y + h - 1, w + 12, 1, Mesh.fade(0xFFB8AC8C, k));
            if (k > .5f) for (int i = 0; i < l.length; i++) g.text(l[i], x + 6, y + 4 + i * 10, Ui.INK, 1, false);
        } else if (e instanceof Gadget d && d.type.equals("door") && app.cfg.hints && robot == null) for (Player p : sim.players) if (p.mode == Player.Mode.PLAY && p.grounded && p.layer == d.layer && Math.abs(p.x - d.x) < .55f && Math.abs(p.y - d.y) < .2f && !d.from.get("to").isEmpty()) { float[] q = c.see(d.x, d.y + 2.7f, Stage.z(d.layer)); if (q != null) g.mid(app.pads.prompt(5), (q[0] * .5f + .5f) * g.w(), (.5f - q[1] * .5f) * g.h(), Ui.SUN); }
    }

    // ---------------------------------------------------------------- the display: everything is plugged into one cord
    private static final int[] SEAT = {Ui.CORAL, Ui.SKY, Ui.MINT, Ui.SUN};
    private void hud(Gfx g, float t, float a) {
        int n = sim.players.size(); float W = g.w();
        // the cord along the top, with a light running through it while you're fast
        Player lead = sim.leader() == null ? sim.players.get(0) : sim.leader();
        g.fill(0, 9, W, 3, 0xFF141A33); g.fill(0, 9, W, 1, 0xFF33407A);
        float run = Math.min(1, lead.dash / 60f); if (run > .15f) for (int i = 0; i < 5; i++) { float x = (t * (1.5f + run * 5) + i * W / 5) % W; g.fill(x, 9, 22 * run, 3, Mesh.fade(run >= 1 ? Ui.SUN : Ui.SKY, .9f)); }
        Mesh m = app.hud.clear();
        for (int i = 0; i < n; i++) {
            Player p = sim.players.get(i); float x = 8 + i * 62, y = 6; int col = SEAT[i];
            // the plug: a socket with your face, and prongs that show what you can still take
            g.fill(x + 2, y + 3, 54, 27, 0x70080C1E); g.fill(x, y, 54, 27, 0xF0141A33); g.fill(x, y, 54, 2, col);
            g.fill(x + 3, y + 5, 20, 19, Mesh.shade(col, .5f));
            m.push().move(x + 13, -(y + 22.5f), 0).scale(12.4f).move(0, -1.35f, 0).ry(.35f + (p.safe > 0 && p.safe < 130 ? Math.sin(t * .9f) * .3f : Math.sin(t * .04f) * .12f));
            head(m, p, t); m.pop(); m.tex(0);
            int cells = p.power == Power.SMALL || p.power == Power.MINI ? 1 : p.power == Power.BIG ? 2 : 3;
            for (int k = 0; k < 3; k++) g.fill(x + 26 + k * 6, y + 5, 5, 8, k < cells && p.live() ? cells == 1 && (int) (t / 12) % 2 == 0 ? Ui.CORAL : Ui.MINT : 0xFF2A3566);
            // the spare
            g.fill(x + 26, y + 15, 11, 10, 0xFF2A3566); if (!p.reserve.isEmpty()) m.thick(p.reserve, x + 31.5f, -(y + 20), 30, 11 + (float) Math.sin(t * .1f) * .6f, 2, -1);
            if (p.power.item.length() > 0 && p.power != Power.BIG) m.thick(p.power.item, x + 47, -(y + 19.5f), 30, 11, 2, -1);
            // the charge
            for (int k = 0; k < 9; k++) { boolean on = p.dash >= (k + 1) * 7; g.fill(x + k * 6, y + 28, 5, 3, on ? p.dash > 60 ? (int) (t / 3) % 2 == 0 ? 0xFFFFFFFF : Ui.SUN : Ui.SKY : 0xB0141A33); }
            int big = Math.max(Math.max(p.star, p.giant), p.blimp); if (big > 0) g.fill(x, y + 33, 54 * Math.min(1, big / 600f), 2, Models.rainbow(t * .02f));
            if (p.rev > 0) g.fill(x, y + 33, 54 * p.rev / 5f, 2, Ui.CORAL);
        }
        float x = 12 + n * 62;
        g.fill(x, 6, 34, 15, 0xF0141A33); m.thick("life", x + 8, -13.5f, 20, 11, 2, -1); g.text("x" + sim.lives, x + 16, 10, Ui.CREAM, 1, false);
        // three sockets for the medals
        float mx = W / 2 - 30;
        g.fill(mx - 4, 4, 68, 20, 0xF0141A33); g.fill(mx - 4, 22, 68, 2, Ui.SUN);
        for (int i = 0; i < 3; i++) { boolean had = (hadMedals >> i & 1) != 0, got = (sim.medals >> i & 1) != 0; g.fill(mx + i * 21 + 1, 6, 16, 14, 0xFF2A3566); g.fill(mx + i * 21 + 5, 10, 2, 5, 0xFF141A33); g.fill(mx + i * 21 + 11, 10, 2, 5, 0xFF141A33); if (got || had) { m.push().move(mx + i * 21 + 9, -13, 20); if (got) m.ry(Math.sin(t * .05f + i) * .5f + (medalPop > 0 ? medalPop * .3f : 0)); m.thick("medal", 0, 0, 0, got && medalPop > 0 ? 17 + medalPop * .2f : 16, 2.4f, got ? -1 : 0xFF7A80A8); m.pop(); } }
        // coins like a counter with wheels, points, and the clock
        float cx = W - 62; g.fill(cx - 4, 4, 62, 37, 0xF0141A33); g.fill(cx - 4, 4, 62, 2, Ui.SKY);
        m.push().move(cx + 5, -14.5f + (coinPop > 0 ? coinPop * .4f : 0), 20).ry(t * .08f).scale(14); Models.coin(m, -1); m.pop();
        wheel(g, cx + 34, 9, coins, 2);
        String sc = String.format("%07d", Math.round(score)); g.text(sc, cx + 54 - g.width(sc), 21, Ui.SOFT, 1, false);
        if (level.time > 0) { int left = (int) Math.ceil(sim.clock); boolean low = left < 60; g.icon("ui_clock", cx + (low ? (float) Math.sin(t) * .6f : 0), 29.5f, 8, 8, low ? Ui.CORAL : -1); String s = String.valueOf(left); g.text(s, cx + 54 - g.width(s), 30, low && (int) (t / 10) % 2 == 0 ? Ui.CORAL : Ui.CREAM, 1, false); }
        if (sim.keys > 0) for (int i = 0; i < sim.keys; i++) m.thick("key", cx - 14 - i * 10, -14, 20, 12, 2, -1);
        if (sim.solo && lead.badge != Badge.NONE) { g.fill(8, 42, g.width(lead.badge.title) + 8, 11, 0xB0141A33); g.text(lead.badge.title, 12, 44, Ui.SOFT, 1, false); }
        if (level.rush > 0) { boolean ok = sim.coinsGot >= level.rush; float w = 150, bx = W / 2 - w / 2; g.fill(bx - 2, 27, w + 4, 15, 0xF0141A33); g.fill(bx, 29, w * Math.min(1, sim.coinsGot / (float) level.rush), 11, ok ? Ui.MINT : Ui.SUN); g.mid(sim.coinsGot + " / " + level.rush + " coins", W / 2, 31, ok ? Ui.INK : Ui.CREAM, 1, false); }
        // the compass: towards the nearest medal nobody has found yet
        if (lead.badge == Badge.SEEKER) { Ent best = null; double d = 1e9; for (Ent e : sim.ents()) if (e.type.equals("medal") && !e.gone && ((sim.medals | hadMedals) >> e.from.whole("n") - 1 & 1) == 0) { double q = Math.hypot(e.x - lead.x, e.y - lead.y) + Math.abs(e.layer - lead.layer) * 8; if (q < d) { d = q; best = e; } } float qx = W / 2, qy = 36; g.fill(qx - 9, qy - 9, 18, 18, 0xF0141A33); if (best == null) g.mid("-", qx, qy - 4, Ui.SOFT); else { double an = Math.atan2(best.y - lead.y, best.x - lead.x); m.push().move(qx, -qy, 20).rz(an); m.box(-6, -1.2f, 0, 3, 1.2f, 1, "medal_dir", -1); for (int i = 0; i < 4; i++) m.box(2 + i, -4 + i, 0, 3 + i, 4 - i, 1, "medal_dir", -1); m.pop(); if (best.layer != lead.layer) g.mid(best.layer > lead.layer ? "behind" : "in front", qx, qy + 11, Ui.SOFT, .8f); } }
        if (sim.oddT > 0) { float w = 150, k = sim.oddT / (22f * 60); g.fill(W / 2 - w / 2 - 2, g.h() - 16, w + 4, 8, 0xF0141A33); for (int i = 0; i < 30 * k; i++) g.fill(W / 2 - w / 2 + i * 5, g.h() - 14, 4, 4, Models.rainbow(t * .01f + i * .03f)); }
        if (sim.boss != null && sim.boss.dying == 0) { Foe b = sim.boss; int most = b.most; float w = most * 18 + 8, bx = W / 2 - w / 2, y = g.h() - 26; g.fill(bx, y, w, 16, 0xF0141A33); g.mid(sim.bossName, W / 2, y - 10, Ui.CREAM); for (int i = 0; i < most; i++) { boolean on = i < b.hp; g.fill(bx + 5 + i * 18, y + 3, 16, 10, on ? b.flash > 0 && b.flash / 4 % 2 == 0 ? 0xFFFFFFFF : Ui.CORAL : 0xFF2A3566); g.fill(bx + 9 + i * 18, y + 6, 2, 4, 0xFF141A33); g.fill(bx + 15 + i * 18, y + 6, 2, 4, 0xFF141A33); } }
        g.mesh(m, flat(g).matrix());
        Pad p = app.pads.last; if (p != null && p.battery >= 0 && p.battery < 15 && (int) (t / 40) % 2 == 0) g.text(p.title() + ": battery low", 8, g.h() - 12, Ui.CORAL, 1, true);
    }
    private void head(Mesh m, Player p, float t) {
        int c = !p.live() ? 0xFF6A6A7A : p.star > 0 ? Mesh.mix(-1, Models.rainbow(t * .02f), .5f) : -1;
        m.push().move(0, 1.35f, 0); if (!Skins.head(m.push().move(0, .65f, 0), p, Stage.skinned(sim.here()), 1.7f, c)) { m.pop().scale(2.6f); Heads.draw(m, Gfx.YOU + p.who, p.power, c); } else m.pop(); m.pop();
    }
    /** digits that roll */
    private static void wheel(Gfx g, float x, float y, float v, int digits) {
        for (int i = 0; i < digits; i++) { float p = (float) Math.pow(10, i), d = v / p; float whole = (float) Math.floor(d), f = i == 0 ? d - whole : Math.max(0, (v % p) / p * 10 - 9); float dx = x + (digits - 1 - i) * 11; g.fill(dx, y, 9, 11, 0xFFFFF6E0); g.clip(dx, y, 9, 11); g.text(String.valueOf((int) whole % 10), dx + 2, y + 2 - f * 11, Ui.INK, 1, false); g.text(String.valueOf((int) (whole + 1) % 10), dx + 2, y + 13 - f * 11, Ui.INK, 1, false); g.unclip(); }
    }
    private void card(Gfx g, float a) {
        float t = 110 - intro + (paused ? 0 : a), in = Math.min(1, t / 12), out = Math.max(0, (t - 78) / 24), y = g.h() * .36f, h = 58; if (out >= 1) return;
        float x = -g.w() * (1 - in) * (1 - in) + g.w() * out * out;
        g.fill(x, y, g.w(), h, Ui.INK); g.fill(x, y, g.w(), 3, Ui.CORAL); g.fill(x, y + h - 3, g.w(), 3, Ui.SUN);
        g.mid(number, x + g.w() / 2f, y + 10, Ui.SUN, 1.5f); g.mid(level.name, x + g.w() / 2f, y + 27, Ui.CREAM, 2); 
    }
    private void done(Gfx g, float a) {
        float t = sim.doneT + a; if (t < 40) return;
        big(g, level.rush > 0 ? sim.coinsGot >= level.rush ? "RICH!" : "TIME'S UP!" : sim.height == -2 ? "CASTLE CLEARED!" : sim.height < 0 ? "PLUGGED IN!" : "ALL CLEAR!", g.h() * .24f - Math.max(0, 60 - (t - 40) * 4), 3, t, new int[]{Ui.CORAL, Ui.SUN, Ui.MINT, Ui.SKY, Ui.GRAPE});
        if (t < 80) return;
        float w = 190, x = g.w() / 2f - w / 2, y = g.h() * .42f; app.ui.panel(x, y, w, 78, sim.done.equals("secret") ? Ui.CORAL : Ui.MINT);
        g.text(sim.done.equals("secret") ? "Secret way out!" : level.name, x + 10, y + 9, sim.done.equals("secret") ? Ui.CORAL : Ui.CREAM, 1, false);
        Mesh m = app.hud.clear();
        for (int i = 0; i < 3; i++) if (t > 90 + i * 14) { boolean got = ((sim.medals | hadMedals) >> i & 1) != 0; float k = Math.min(1, (t - 90 - i * 14) / 10); m.push().move(x + w - 58 + i * 20, -(y + 13), 0).ry((1 - k) * 6); m.thick("medal", 0, 0, 0, 17 * (2 - k), 2.4f, got ? -1 : 0xFF2A3566); m.pop(); }
        g.mesh(m, flat(g).matrix());
        String[] n = {level.rush > 0 ? "Coins for the prize" : sim.height >= 0 ? "Beacon height" : sim.height == -2 ? "Next up" : "Boss beaten", "Coins found", "Knocked over", "Score"}, v = {sim.height >= 8 ? "Top! +1 life" : sim.height >= 0 ? String.valueOf(500 * (sim.height + 1)) : level.rush > 0 ? String.valueOf(level.rush) : sim.height == -2 ? "The boss!" : "Yes!", String.valueOf(sim.coinsGot), String.valueOf(sim.beaten), String.valueOf(sim.score)};
        for (int i = 0; i < n.length; i++) if (t > 96 + i * 10) { g.text(n[i], x + 10, y + 26 + i * 12, Ui.SOFT, 1, false); g.text(v[i], x + w - 10 - g.width(v[i]), y + 26 + i * 12, Ui.CREAM, 1, false); }
        if (t > 170 && (int) (t / 20) % 2 == 0) g.mid(app.pads.prompt(9), g.w() / 2f, y + 84, Ui.SUN);
    }
    private void menu(Gfx g) {
        Ui u = app.ui; g.fill(0, 0, g.w(), g.h(), 0x90101630);
        float w = 170, x = g.w() / 2f - w / 2, y = g.h() / 2f - 78; u.panel(x - 12, y - 14, w + 24, 176, Ui.SUN); g.mid("Paused", g.w() / 2f, y - 4, Ui.CREAM, 1.4f); g.mid(number + "  " + level.name, g.w() / 2f, y + 12, Ui.SOFT);
        if (u.button("go", x, y + 26, w, 20, "Keep going", Ui.MINT)) paused = false;
        if (u.button("again", x, y + 49, w, 20, "Start this level over", Ui.SUN)) { back = null; kept = 0; paused = false; app.go(this::start); }
        if (u.button("pads", x, y + 72, w, 20, "Controllers", Ui.SKY)) app.to(new PadsView());
        if (u.button("opt", x, y + 95, w, 20, "Options", Ui.GRAPE)) app.to(new OptionsView());
        if (u.button("leave", x, y + 118, w, 20, "Leave level", Ui.CORAL)) leave("leave");
    }
}
