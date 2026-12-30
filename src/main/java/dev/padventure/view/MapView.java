package dev.padventure.view;

import dev.padventure.game.Badge;
import dev.padventure.game.Ctl;
import dev.padventure.game.Level;
import dev.padventure.game.Power;
import dev.padventure.game.Save;
import dev.padventure.game.World;
import java.util.ArrayList;
import java.util.List;

/** The overworld. */
public final class MapView extends View {
    private final Session s; private World w; private World.Node at; private List<int[]> walk; private float step; private World.Node to; private float ax, ay, yaw = .4f; private int stepT; private float cx, cy; private boolean menu; private List<World.Path> news = new ArrayList<>(); private int newT = -1;
    public MapView(Session s) { this.s = s; }
    @Override public void shown() { if (w != s.world()) land(s.save.place); }
    private void land(String place) { w = s.world(); at = w.node(place); if (at == null) at = w.node("start"); if (at == null && !w.nodes.isEmpty()) at = w.nodes.get(0); if (at == null) { at = new World.Node(); at.id = "start"; at.kind = "dot"; } s.save.place = at.id; ax = cx = at.x; ay = cy = at.y; walk = null; time = 0; }
    @Override protected boolean menus() { return menu; }
    @Override protected String music() { return "map"; }
    @Override public void back() { if (menu) menu = false; else { menu = true; app.ui.focus = "m0"; } }
    @Override public boolean key(int k, int mods) { if (k == -1) return !menu; if (k == 256) { back(); app.sound("pause"); return true; } return false; }
    private List<World.Path> ways() { List<World.Path> l = new ArrayList<>(); for (World.Path p : w.paths) if ((p.a.equals(at.id) || p.b.equals(at.id)) && s.save.open(s.save.world, p) && !(newT >= 0 && news.contains(p))) l.add(p); return l; }
    private List<int[]> points(World.Path p) { List<int[]> q = new ArrayList<>(w.points(p)); if (!p.a.equals(at.id)) java.util.Collections.reverse(q); return q; }
    @Override public void tick() {
        cx += (ax - cx) * .08f; cy += (ay - cy) * .08f;
        if (app.busy() || menu) return;
        if (at.id.equals("start") && s.save.world == 0 && !s.adv.intro.isEmpty() && s.adv.scenes.containsKey(s.adv.intro) && s.save.seen.add(s.adv.intro)) { s.store(); app.to(new TalkView(s.adv.scenes.get(s.adv.intro), null)); return; }
        if (newT >= 0) { if (newT % 12 == 0 && newT < 60) app.sound("path", 1 + newT * .012f); if (++newT > 80) { newT = -1; news.clear(); } return; }
        Ctl c = app.pads.ctl[0];
        if (walk != null) {
            step += .075f; stepT += 9; int i = 0; float left = step;
            while (i + 1 < walk.size()) { int[] a = walk.get(i), b = walk.get(i + 1); float l = Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]); if (left <= l && l > 0) { ax = a[0] + (b[0] - a[0]) * left / l; ay = a[1] + (b[1] - a[1]) * left / l; float want = (float) Math.atan2(b[0] - a[0], b[1] - a[1]), d = want - yaw; yaw += (float) Math.atan2(Math.sin(d), Math.cos(d)) * .3f; return; } left -= l; i++; }
            at = to; ax = at.x; ay = at.y; walk = null; s.save.place = at.id; app.sound("step"); return;
        }
        if (c.hit(Ctl.PAUSE)) { back(); app.sound("pause"); return; }
        if (c.hit(Ctl.SPIN)) { int i = s.badge(0).ordinal(); do i = (i + 1) % Badge.values().length; while (!s.has("badge", i)); Session.at(s.save.badge, 0, Badge.values()[i].name(), "NONE"); app.sound("tick"); app.toast(Badge.values()[i].title + ": " + Badge.values()[i].about); }
        if (c.hit(Ctl.JUMP) || c.hit(Ctl.OK)) { enter(); return; }
        int dx = c.has(Ctl.LEFT) ? -1 : c.has(Ctl.RIGHT) ? 1 : 0, dy = c.has(Ctl.UP) ? -1 : c.has(Ctl.DOWN) ? 1 : 0;
        if (dx == 0 && dy == 0) return;
        World.Path best = null; float most = .4f;
        for (World.Path p : ways()) { List<int[]> q = points(p); if (q.size() < 2) continue; int[] a = q.get(0), b = q.get(1); if (a[0] == b[0] && a[1] == b[1] && q.size() > 2) b = q.get(2); float l = (float) Math.hypot(b[0] - a[0], b[1] - a[1]); if (l == 0) continue; float k = ((b[0] - a[0]) * dx + (b[1] - a[1]) * dy) / l; if (k > most) { most = k; best = p; } }
        if (best == null) { if (c.hit(Ctl.LEFT) || c.hit(Ctl.RIGHT) || c.hit(Ctl.UP) || c.hit(Ctl.DOWN)) app.sound("bump"); return; }
        World.Node n = w.node(best.a.equals(at.id) ? best.b : best.a);
        if (n.medals > s.save.medals()) { if (c.pressed != 0) { app.sound("locked"); app.toast(n.name.isEmpty() ? "This way takes " + n.medals + " medals" : n.name + " takes " + n.medals + " medals"); } return; }
        walk = points(best); to = n; step = 0;
    }
    private void enter() {
        switch (at.kind) {
            case "level", "fort", "badge", "rush" -> {
                Level l = s.adv.levels.get(at.level); if (l == null) { app.toast("There's no level here yet"); return; }
                app.sound("start"); s.lent = null; if (at.kind.equals("badge")) for (Badge b : Badge.values()) if (at.prize.equals("badge:" + b.name())) s.lent = b; Runnable r = () -> app.to(new PlayView(l, s.adv.number(s.save.world, at), s, s.save.bits(at.level) >> 2, null, this::over));
                if (!at.before.isEmpty() && s.adv.scenes.containsKey(at.before) && s.save.seen.add(at.before)) app.to(new TalkView(s.adv.scenes.get(at.before), r)); else r.run();
            }
            case "pipe" -> { int c = at.to.indexOf(':'); if (c < 0) return; int k; try { k = Integer.parseInt(at.to.substring(0, c)); } catch (NumberFormatException e) { return; } if (k < 0 || k >= s.adv.worlds.size()) { app.toast("This pipe goes nowhere yet"); return; } String id = at.to.substring(c + 1); app.sound("pipe"); app.go(() -> { s.save.world = k; land(id); s.store(); }); }
            case "hut" -> app.to(new HutView(s));
            case "shop" -> app.to(new ShopView(s));
            default -> app.sound("bump");
        }
    }
    private void over(dev.padventure.game.Sim sim, String how) {
        app.pop(); s.lent = null;
        if (how.equals("over")) { app.toast("Out of lives. Here are five new ones"); s.store(); return; }
        if (how.equals("leave")) { s.store(); return; }
        int had = s.save.bits(at.level), now = had | (how.equals("secret") ? 2 : 1) | (sim.medals & 7) << 2; s.save.did.put(at.level, now);
        news = s.save.won(s.adv, s.save.world, at.id, how); if (!news.isEmpty()) newT = 0;
        boolean rich = !at.kind.equals("rush") || sim.coinsGot >= s.adv.levels.get(at.level).rush; if (at.kind.equals("rush")) s.save.best.merge(at.level, sim.coinsGot, Math::max);
        boolean end = at.after.equals(s.adv.ending) && !at.after.isEmpty(); if (end) s.save.finished = true;
        s.store();
        app.prizes(s.save, rich && !at.prize.isEmpty() ? at.prize : null);
        if (!at.after.isEmpty() && s.adv.scenes.containsKey(at.after) && s.save.seen.add(at.after)) { TalkView t = new TalkView(s.adv.scenes.get(at.after), end ? () -> app.to(new CreditsView(s)) : null); app.open(t); }
    }

    @Override public void draw(Gfx g, float a) {
        if (w == null) return;
        float t = time + a, W = g.w(), H = g.h(); Mesh m = app.mesh.clear(); Cam c = new Cam(); c.wide = W / H; c.fov = 34; c.pitch = -.92f; c.x = Math.max(9, Math.min(w.w - 9, cx)); c.y = 15.5f; c.z = cy + 12.4f;
        ground(m, g, w, t, c.x, cy);
        for (World.Path p : w.paths) { boolean open = s.save.open(s.save.world, p); if (!open && !news.contains(p)) continue; List<int[]> q = w.points(p); if (!p.a.equals(at.id) && newT >= 0) java.util.Collections.reverse(q); path(m, w, q, newT >= 0 && news.contains(p) ? newT / 5f : 1e9f, p.by.equals("secret") ? 0xFFFFA0A8 : -1); }
        for (World.Node n : w.nodes) node(m, n, t, s.save.bits(n.level), n == at, s.save.medals());
        for (int i = 0; i < s.players; i++) { float x = ax - i * .5f, z = ay + .1f + i * .12f; m.push().move(x, World.high(w.at(Math.round(ax), Math.round(ay))) + (walk == null ? .22f : .08f), z).scale(.62f).ry(walk == null ? .35f : yaw); Models.Pose o = Models.stand(t); if (walk != null) { float k = (float) Math.sin(stepT * .035f); o.legL = k; o.legR = -k; o.armL = -k; o.armR = k; } int who = s.who(i); Models.person(m, Gfx.YOU + who, who == 0 && g.slim(), o, -1, s.power(i), t, s.hat(i)); m.pop(); m.tex(0); }
        g.mesh(m, c.matrix());
        Ui u = app.ui; g.fill(0, 0, W, 22, 0xF0141A33); g.fill(0, 22, W, 2, w.theme.equals("snow") ? Ui.SKY : Ui.MINT); g.text(s.adv.id.equals("unplugged") && s.save.world > 7 ? "Secret" : "World " + (s.save.world + 1), 10, 7, Ui.SUN, 1, false); g.text(w.name, 60, 7, Ui.CREAM, 1, false);
        Mesh h = app.hud.clear(); h.thick("medal", W - 118, -11, 0, 13, 2, -1); h.thick("life", W - 72, -11, 0, 12, 2, -1); h.push().move(W - 34, -11, 0).ry(t * .06f).scale(14); Models.coin(h, -1); h.pop();
        g.text(String.valueOf(s.save.medals()), W - 109, 7, Ui.CREAM, 1, false); g.text(String.valueOf(s.save.lives), W - 63, 7, Ui.CREAM, 1, false); g.text(String.valueOf(s.save.coins), W - 25, 7, Ui.CREAM, 1, false);
        if (walk == null && !menu) {
            Level l = s.adv.levels.get(at.level); String n = l != null && at.plays() ? at.kind.equals("badge") || at.kind.equals("rush") ? l.name : s.adv.number(s.save.world, at) + "  " + l.name : !at.name.isEmpty() ? at.name : "";
            if (!n.isEmpty()) { float bw = Math.max(150, g.width(n) + 74), x = W / 2 - bw / 2, y = H - 52; u.panel(x, y, bw, 26, at.kind.equals("fort") ? Ui.CORAL : Ui.SUN); g.text(n, x + 10, y + 10, Ui.CREAM, 1, false); if (at.kind.equals("badge") || at.kind.equals("rush")) { dev.padventure.game.Unlock q = dev.padventure.game.Unlock.of(at.prize); if (q != null) { boolean won = q.free() || app.won().contains(q.id); g.text((won ? "Won: " : at.kind.equals("rush") ? l.rush + " coins win: " : "Wins: ") + q.title, x + 10, y + 19, won ? Ui.MINT : Ui.SUN, .8f, false); h.push().move(x + bw - 22, -(y + 13), 0); PrizeView.show(h, g, q, t, .24f); h.pop(); } if (at.kind.equals("rush") && s.save.best.containsKey(at.level)) g.text("Best: " + s.save.best.get(at.level), x + 10, y - 10, Ui.CREAM, 1, true); } else if (l != null) for (int i = 0; i < 3; i++) h.thick("medal", x + bw - 48 + i * 16, -(y + 14), 0, 14, 2, (s.save.bits(at.level) >> 2 + i & 1) != 0 ? -1 : 0xFF2A3566); }
        }
        g.mesh(h, PlayView.flat(g).matrix());
        if (!menu) u.help(9, "Go in", 2, "Badge: " + s.badge(0).title, 4, "Menu");
        else {
            g.fill(0, 0, W, H, 0x80101630); float bw = 170, x = W / 2 - bw / 2, y = H / 2 - 78; u.panel(x - 12, y - 16, bw + 24, 171, Ui.SUN); g.mid("Map", W / 2, y - 7, Ui.CREAM, 1.4f);
            if (u.button("m0", x, y + 12, bw, 20, "Back to the map", Ui.MINT)) menu = false;
            if (u.button("m1", x, y + 35, bw, 20, "Players and badges", Ui.SKY)) { s.store(); app.swap(new RosterView(s)); }
            if (u.button("m5", x, y + 127, bw, 20, "Collection", Ui.GRAPE)) app.to(new CollectionView());
            if (u.button("m2", x, y + 58, bw, 20, "Controllers", Ui.GRAPE)) app.to(new PadsView());
            if (u.button("m3", x, y + 81, bw, 20, "Options", Ui.SUN)) app.to(new OptionsView());
            if (u.button("m4", x, y + 104, bw, 20, "Save and quit", Ui.CORAL)) { s.store(); app.home(s.slot < 0 ? BrowseView.class : TitleView.class); }
        }
    }
    @Override public void gone() { s.store(); java.util.Arrays.fill(app.pads.seat, null); }

    // ---------------------------------------------------------------- what a world looks like, for the editor too
    static void ground(Mesh m, Gfx g, World w, float t, float cx, float cz) {
        m.tex(0); float[] q = Sheet.at("water" + (int) (t / 14) % 4), wh = Sheet.at("white"); boolean snow = w.theme.equals("snow");
        int sea = switch (w.theme) { case "castle", "volcano" -> 0xFFE0521E; case "neon" -> 0xFF16245E; case "cave" -> 0xFF2A4A6A; case "sky" -> 0xFFD8ECFF; case "deep" -> 0xFF1F8FC8; case "night" -> 0xFF27307A; case "desert" -> 0xFF38B8D8; default -> 0xFF3F9FE8; };
        for (int z = (int) cz - 26; z < cz + 14; z++) for (int x = (int) cx - 24; x < cx + 24; x++) {
            char c = w.at(x, z);
            if (c == '~') { m.quad(x - .5f, -.35f, z + .5f, x + .5f, -.35f, z + .5f, x + .5f, -.35f, z - .5f, x - .5f, -.35f, z - .5f, wh[0], wh[1], wh[2], wh[3], Mesh.shade(sea, .94f + .05f * (float) Math.sin(t * .04f + x * .7f + z * .9f))); if ((x * 7 + z * 13 + (int) (t / 40)) % 11 == 0) m.quad(x - .5f, -.33f, z + .5f, x + .5f, -.33f, z + .5f, x + .5f, -.33f, z - .5f, x - .5f, -.33f, z - .5f, q[0], q[1], q[2], q[3], 0xF0FFFFFF); continue; }
            float h = World.high(c); String th = c == ',' ? "desert" : c == 'o' ? "snow" : c == '#' ? "cave" : w.theme.equals("snow") ? "snow" : w.theme;
            boolean front = World.high(w.at(x, z + 1)) < h, l = World.high(w.at(x - 1, z)) < h, r = World.high(w.at(x + 1, z)) < h;
            float[] u = Sheet.at("ground_up_" + th), f = Sheet.at("ground_top_" + th); int k = (x + z) % 2 == 0 ? -1 : 0xFFF2F2F2;
            m.quad(x - .5f, h, z + .5f, x + .5f, h, z + .5f, x + .5f, h, z - .5f, x - .5f, h, z - .5f, u[0], u[1], u[2], u[3], k);
            float low = -1; if (front) for (float y = h; y > low; y--) { float[] v = y == h ? f : Sheet.at("ground_side_" + th); m.quad(x - .5f, y - 1, z + .5f, x + .5f, y - 1, z + .5f, x + .5f, y, z + .5f, x - .5f, y, z + .5f, v[0], v[1], v[2], v[3], 0xFFDCDCDC); }
            if (l) for (float y = h; y > low; y--) { float[] v = y == h ? f : Sheet.at("ground_side_" + th); m.quad(x - .5f, y - 1, z - .5f, x - .5f, y - 1, z + .5f, x - .5f, y, z + .5f, x - .5f, y, z - .5f, v[0], v[1], v[2], v[3], 0xFFB8B8B8); }
            if (r) for (float y = h; y > low; y--) { float[] v = y == h ? f : Sheet.at("ground_side_" + th); m.quad(x + .5f, y - 1, z + .5f, x + .5f, y - 1, z - .5f, x + .5f, y, z - .5f, x + .5f, y, z + .5f, v[0], v[1], v[2], v[3], 0xFFB8B8B8); }
            if (c == '*' && !near(w, x, z)) { m.push().move(x, h, z).scale(.34f); Models.scenery(m, new dev.padventure.game.Spawn(snow || (x + z) % 3 == 0 ? "pine" : "tree", 0, 0, 0).with("back", 0), t + x * 9, -1); m.pop(); }
            if (c == '#') { m.push().move(x, h, z).scale(.42f); Models.scenery(m, new dev.padventure.game.Spawn("rock", 0, 0, 0).with("back", 0), t, -1); m.pop(); }
        }
    }
    private static boolean near(World w, int x, int z) { for (World.Node n : w.nodes) if (Math.abs(n.x - x) <= 1 && Math.abs(n.y - z) <= 1) return true; return false; }
    static void path(Mesh m, World w, List<int[]> q, float upTo, int c) { float all = 0; for (int i = 0; i + 1 < q.size(); i++) { int[] a = q.get(i), b = q.get(i + 1); float l = Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1])); for (float k = 0; k <= l; k += .5f) { if (all + k > upTo) return; float x = a[0] + (b[0] - a[0]) * (l == 0 ? 0 : k / l), z = a[1] + (b[1] - a[1]) * (l == 0 ? 0 : k / l), h = Math.max(World.high(w.at(Math.round(x), Math.round(z))), -.1f); boolean wet = w.at(Math.round(x), Math.round(z)) == '~'; m.box(x - .17f, h, z - .17f, x + .17f, h + .07f, z + .17f, wet ? "map_bridge" : "map_path", c); } all += l; } }
    static void node(Mesh m, World.Node n, float t, int bits, boolean here, int medals) {
        m.push().tex(0).move(n.x, 0, n.y); boolean done = (bits & 1) != 0 || (bits & 2) != 0;
        switch (n.kind) {
            case "level" -> { m.box(-.44f, 0, -.44f, .44f, .14f, .44f, "map_spot", -1); m.box(-.34f, .14f, -.34f, .34f, .22f, .34f, "white", done ? 0xFF3DDC97 : (int) (t / 24) % 2 == 0 ? 0xFFFF6B5E : 0xFFFF9084); if ((bits & 2) != 0) m.cube(0, .32f, 0, .2f, .2f, .2f, "white", 0xFFFF8A98); }
            case "fort" -> { int c = done ? 0xFF9AA0B8 : -1; m.box(-.8f, 0, -.9f, .8f, 1.2f, -.1f, "ground_side_castle", c); for (int k = -1; k <= 1; k += 2) { m.box(k * .8f - .28f, 0, -.8f, k * .8f + .28f, 1.7f, -.2f, "ground_side_castle", c); m.box(k * .8f - .34f, 1.7f, -.86f, k * .8f + .34f, 1.95f, -.14f, "ground_up_castle", c); } m.box(-.24f, 0, -.12f, .24f, .6f, -.06f, "white", 0xFF14101E); m.box(-.03f, 1.2f, -.5f, .03f, 2.1f, -.44f, "map_spot", c); m.box(.03f, 1.75f, -.48f, .5f, 2.08f, -.46f, "white", done ? 0xFF3DDC97 : 0xFFFF6B5E); m.box(-.4f, 0, -.05f, .4f, .1f, .44f, "map_spot", -1); m.box(-.3f, .1f, 0, .3f, .16f, .38f, "white", done ? 0xFF3DDC97 : 0xFFFF6B5E); }
            case "hut" -> { boolean shut = n.medals > medals; int c = shut ? 0xFF9098B0 : -1; m.box(-.55f, 0, -.6f, .55f, .7f, .1f, "house_hut", c); for (int i = 0; i < 4; i++) m.box(-.72f + i * .18f, .7f + i * .16f, -.75f, .72f - i * .18f, .86f + i * .16f, .25f, i % 2 == 0 ? "roof_hut" : "white", c); m.box(-.16f, 0, .1f, .16f, .45f, .14f, "white", 0xFF3A2414); m.box(-.3f, 0, .2f, .3f, .08f, .5f, "white", 0xFFFFC93C); if (shut) m.thick("medal", 0, 1.7f, 0, .6f, .1f, -1); }
            case "badge" -> { int c = done ? 0xFFB8F0D0 : -1; m.box(-.6f, 0, -.65f, .6f, .75f, .1f, "house_badge", c); m.box(-.75f, .75f, -.8f, .75f, .95f, .25f, "roof_badge", c); m.box(-.5f, .95f, -.6f, .5f, 1.15f, .05f, "roof_badge", c); m.box(-.15f, 0, .1f, .15f, .45f, .14f, "white", 0xFF14203A); String b = n.prize.startsWith("badge:") ? "badge_" + n.prize.substring(6).toLowerCase() : "badge_none"; m.push().move(0, 1.75f, -.2f).ry(t * .03f); m.thick(b, 0, 0, 0, .9f, .14f, -1); m.pop(); m.box(-.3f, 0, .2f, .3f, .08f, .5f, "white", done ? 0xFF3DDC97 : 0xFF43B5FF); }
            case "rush" -> { m.box(-.5f, 0, -.6f, .5f, .3f, .3f, "house_rush", -1); for (int i = 0; i < 9; i++) { double q = i * 2.4; float r = .36f - i * .035f; m.push().move((float) Math.cos(q) * r, .38f + i * .09f, -.15f + (float) Math.sin(q) * r).scale(.62f).ry(q + t * .02f); Models.coin(m, -1); m.pop(); } m.box(-.3f, 0, .3f, .3f, .08f, .55f, "white", done ? 0xFF3DDC97 : 0xFFFFC93C); }
            case "shop" -> { m.box(-.65f, 0, -.7f, .65f, .85f, 0, "house_shop", -1); for (int i = 0; i < 5; i++) m.box(-.75f + i * .3f, .85f, -.8f, -.45f + i * .3f, 1, .35f, i % 2 == 0 ? "roof_shop" : "white", -1); m.push().move(0, 1.5f, -.2f).ry(t * .03f); m.thick("medal", 0, 0, 0, .8f, .14f, -1); m.pop(); m.box(-.45f, 0, .05f, .45f, .35f, .3f, "house_shop", 0xFFFFE0B0); }
            case "pipe" -> { m.push().scale(.5f).move(0, 1.4f, 0); Models.pipe(m, new dev.padventure.game.Spawn("pipe", 0, 0, 0).with("len", 1).with("color", "copper"), -1); m.pop(); }
            default -> { m.box(-.3f, 0, -.3f, .3f, .1f, .3f, "map_spot", -1); }
        }
        m.pop();
    }
}
