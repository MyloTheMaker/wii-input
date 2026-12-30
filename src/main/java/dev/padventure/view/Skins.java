package dev.padventure.view;

import dev.padventure.game.Ent;
import dev.padventure.game.Foe;
import dev.padventure.game.Gadget;
import dev.padventure.game.Item;
import dev.padventure.game.Player;
import dev.padventure.game.Power;
import dev.padventure.game.Spawn;
import dev.padventure.game.Thing;
import dev.padventure.game.Tile;
import dev.padventure.wii.Brres;
import dev.padventure.wii.Cast;
import dev.padventure.wii.Pic;

/** Shows everybody in an imported level the way they looked there, when their model came along. What didn't come along looks like Padventure's own. */
final class Skins {
    private Skins() {}
    private static final float PI = (float) Math.PI;
    private static final Cast.Look SHELL = new Cast.Look("nokonokoA", "nokonoko_shell", "", "c", -1), BUZZY = new Cast.Look("met", "met_shell", "", "c", -1), RED = new Cast.Look("nokonokoB", "nokonokoB", "walkA", "s", -1), PLANT = new Cast.Look("pakkun", "pakkun", "wait", "f", -1), BILL = new Cast.Look("killer", "killer", "", "s", -1), HAMMER = new Cast.Look("bros", "bros_hammer", "", "c", -1), BOOMERANG = new Cast.Look("bros", "bros_boomerang", "", "c", -1), HEAD = new Cast.Look("sanbo", "sanbo_head", "", "s", -1), HEAD2 = new Cast.Look("sanbo", "sanbo_head_orange", "", "s", -1), BODY2 = new Cast.Look("sanbo", "sanbo_orange", "", "s", -1), FORT = new Cast.Look("goal_set", "toride_std", "", "f", -1), BASE = new Cast.Look("goal_set", "baseA", "", "f", -1), FIRE = new Cast.Look("fire_cannon", "fire_effect1x3_right", "", "f", -1), MOON = new Cast.Look("mrsun", "Moon", "", "c", -1), RIDE = new Cast.Look("yoshi", "yoshi", "wait", "s", -1);

    /** who stands in for one of our own */
    private static Cast.Look story(Ent e) {
        String kind = e.from == null ? "" : e.from.get("kind"); if (e instanceof Foe o) kind = o.boss() ? "none" : o.big ? "big" : o.wings ? "wings" : kind; if (e instanceof Foe o && o.boss() || e.type.equals("platform") && e.from != null && e.from.num("w") <= 0) return null;
        return Cast.story(e instanceof dev.padventure.game.Shot ? "shot " + e.type : e.type, kind, s -> Art.now.pack.has(dev.padventure.wii.Find.Kind.OBJECT, s));
    }
    /** true when it has been drawn, or shouldn't be */
    static boolean ent(Mesh m, Ent e, float a, float z, float t, int c, Stage st) {
        Art art = Art.now; Spawn f = e.from; boolean ours = st.borrows(); Cast.Look other = ours ? story(e) : null; if (ours && other == null) return false; int wii = f == null || ours ? 0 : f.whole("wii"); String type = e.type; float x = e.px + (e.x - e.px) * a, y = e.py + (e.y - e.py) * a;
        if (f != null && f.p.containsKey("around")) z = -1;
        if (type.equals("chunk")) { chunk(m, (Gadget) e, x, y, z, t, c, st); return true; }
        if (f != null && f.is("bare")) return true;
        if (type.equals("spincoin") || e instanceof Item i && i.hidden) return true;
        if (type.matches("logic|blocks|scroller|leave|hub")) return true;
        if (type.equals("box") && f != null) { int s = switch (f.get("kind")) { case "prize", "wings", "roulette", "signal", "talk" -> ((Gadget) e).used ? 0x32 : 0x31; case "brick" -> ((Gadget) e).used ? 0x32 : 0x30; case "wood" -> 0x33; default -> f.num("w") * f.num("h") > 1 ? 0 : 0x34; }; if (f.is("hidden") && !((Gadget) e).used) return true; if (s == 0) return false; Gadget g = (Gadget) e; float up = g.wait > 0 && g.wait <= 14 ? (float) Math.sin((14 - g.wait) / 14f * PI) * .4f : 0, w = f.num("w"), h = f.num("h"); for (int r = 0; r < h; r++) for (int q = 0; q < w; q++) if (!st.square(s, x - w / 2 + q, y + r + up, z, c)) return false; if (f.get("kind").equals("wings") && !g.used) { m.stage(3).flat("wing", x - .9f, y + .2f, z, .8f, .8f + (float) Math.sin(t * .4f) * .3f, c); m.push().move(x + .9f, y + .2f, z).scale(-1, 1, 1).flat("wing", 0, 0, 0, .8f, .8f + (float) Math.sin(t * .4f) * .3f, c); m.pop(); m.stage(0); } return true; }
        if (type.equals("platform") && f != null && f.p.get("wii") != null && (wii == 441 || wii == 382 || wii == 172 || wii == 228)) return mushroom(m, art, x, y, z, f.num("w"), c, t);
        Cast.Look l = ours ? other : e instanceof dev.padventure.game.Shot ? Cast.story("shot " + type, "", s -> art.pack.has(dev.padventure.wii.Find.Kind.OBJECT, s)) : Art.now.look(wii, type); if (l == null || !art.has(l)) return false;
        if (type.equals("hill") && !f.get("look").isEmpty()) { String[] q = f.get("look").split(":"); Cast.Look n = new Cast.Look(q[0], q[1], "", "h", Integer.parseInt(q[2])); if (art.has(n)) l = n; else if (f.num("holes") > 0 && art.has(new Cast.Look("circle_ground", "circle_ground_L", "", "h", 0))) l = new Cast.Look("circle_ground", "circle_ground_L", "", "h", 0); else return false; }
        if (type.equals("stack")) return stack(m, art, (Foe) e, x, y, z, t, c);
        if (e instanceof Foe q && q.type.equals("roly") && q.ball) l = wii == 24 || wii == 296 ? BUZZY : SHELL; else if (f != null && f.get("color").equals("red") && l.file().equals("nokonokoA") && art.has(RED)) l = RED;
        if (type.equals("eel") && f != null) return plant(m, art, l, (Foe) e, x, y, ours ? z + 3 : z, t, c);
        if (type.equals("snapper") && !art.has(l)) l = PLANT;
        Art.Got g = art.model(l); if (g == null) return art.has(l) && art.busy();
        Brres.Model q = g.model(); m.push().move(x, y, z).stage(3); float frame = t; int tint = c;
        if (e instanceof Foe o) {
            if (o.away) { m.pop().stage(0); return true; } if (o.flash > 0 && o.flash % 6 < 3) tint = Mesh.mul(tint, 0xFFFF9090); if (o.dying > 0) m.move(0, o.h / 2, 0).rz(-o.spinBy * o.dying * .12f).move(0, -o.h / 2, 0); if (o.flat > 0) m.scale(1.1f, .3f, 1.1f); if (o.frozen > 0) frame = 0; if (o.type.equals("bones") && o.phase == 1) { m.scale(1.1f, .35f, 1.1f); frame = 0; }
            if (o.type.equals("ducker") || o.type.equals("mole") && o.phase == 0) { if (o.type.equals("mole") && o.phase == 0) { m.pop().stage(0); return true; } m.move(0, (o.turn - 1) * 1.1f, 0); }
        }
        float size = 1; if (type.equals("roller")) size = f.num("size") * 16 / (q.high[0] - q.low[0]); if (type.equals("urchin") && l.file().equals("uni")) size = f.num("size") / 1.5f; if (wii == 198) size = .72f; if (wii == 200) size = .5f; if (wii == 61) size = 3; if (wii == 334) size = 2; if (e instanceof Foe o && o.big && l.file().matches("karon|hanachan")) size = 2;
        // an original model that's far off from what it stands for: a mod's own size, or one the game itself scales
        if (e instanceof Foe o && size == 1 && !type.matches("roller|wheel|blob|urchin|stack|peekring|chomp|thrower|saw|snapper|eel|icicle")) { float tall = (q.high[1] - q.low[1]) / 16, k = tall / Math.max(.2f, o.h); if (o.boss()) size = 1.25f / Math.max(.05f, k); else if (k < .62f) size = .95f / k; else if (k > 2.6f) size = 1.5f / k; }
        String how = l.how(); float turn = e instanceof Foe o ? o.left ? -1 : 1 : e.vx < 0 ? -1 : 1;
        switch (how) {
            case "s" -> m.ry(turn * 1.15f); case "i" -> m.ry(Math.sin(t * .05f) * .5f); case "g" -> { m.move(0, e.h / 2, 0).rz(t * .012f); m.move(0, -e.h / 2, 0); }
            case "h" -> { float r = f.num("round"); m.move(0, 0, -1.6f - f.num("back") * .3f).rz((float) -((Gadget) e).spun(t)); size = r * 32 / (q.high[0] - q.low[0]); }
            case "x" -> { float w = f.num("w") * 16; if (l.file().equals("lift_zen")) { plank(m, g, f.num("w"), c); m.pop().stage(0).tex(0); return true; } float k = w / Math.max(1, q.high[0] - q.low[0]); m.move(0, e.h - (q.high[1]) / 16, 0).scale(k, 1, 1); }
            default -> { }
        }
        if (how.equals("c") || q.low[1] < -(q.high[1] - q.low[1]) * .3f && !how.equals("h") && !how.equals("x") && !type.equals("goal")) { float mid = (q.low[1] + q.high[1]) / 32; m.move(0, e.h / 2 - mid * size, 0); }
        if (e instanceof Foe o && (type.equals("roller") || type.equals("roly") && o.ball && Math.abs(o.vx) > .02f)) { m.move(0, (q.low[1] + q.high[1]) / 32 * size, 0); if (type.equals("roly")) m.ry(t * .5f); else m.rz(-o.turn); m.move(0, -(q.low[1] + q.high[1]) / 32 * size, 0); }
        if (wii == 109 || type.equals("wheel")) { m.pop().stage(0); return false; }
        if (type.equals("peekring") && e instanceof Foe o) { int n = Math.max(3, f.whole("n")); float r = o.speed; m.move(0, -.5f, 0); for (int i = 0; i < n; i++) { double b = o.turn + PI * 2 * i / (n + (n > 5 ? 2 : 1)); m.push().move((float) Math.cos(b) * r, .5f + (float) Math.sin(b) * r, 0).ry(Math.cos(b) > 0 ? -1 : 1); Art.draw(m, q, g.move(), t + i * 7, tint); m.pop(); } m.pop().stage(0); return true; }
        if (type.equals("goal")) { m.pop().stage(0); goal(m, art, g, x, y, z, t, c); return true; }
        if (type.equals("switch")) { Gadget o = (Gadget) e; if (f.is("down")) m.move(0, e.h, 0).scale(1, -1, 1); if (o.used) m.scale(1, .35f, 1); }
        if (type.equals("box") && l.file().equals("pumpkin")) size = f.num("w") * 16 / 64f;
        if (type.equals("cargo") && l.file().equals("block_slide")) size = f.num("size");
        if (type.equals("jet")) { jet(m, art, (Gadget) e, g, t, c); m.pop().stage(0); return true; }
        if (type.equals("check")) { Gadget o = (Gadget) e; Art.draw(m, q, g.move(), t, tint, o.used ? ".1" : ".0"); m.pop().stage(0); return true; }
        if (size != 1) m.scale(size); Art.draw(m, q, g.move(), frame * (e instanceof Foe o && o.lit2 ? 2 : 1), tint);
        m.pop().stage(0);
        if (e instanceof Foe o && o.frozen > 0) m.cube(x, y + e.h / 2, z, e.hw * 2.3f, e.h * 1.15f, e.hw * 2.3f, "ice_block", 0xA0FFFFFF);
        if (e instanceof Foe o && o.wings && !type.equals("roly")) for (int d = -1; d <= 1; d += 2) { m.push().move(x + d * .5f, y + .45f, z - .1f).scale(d, 1, 1).rz(Math.sin(t * .4f) * .5f).flat("wing", .35f, -.2f, 0, .8f, .8f, c); m.pop(); }
        return true;
    }
    /** a piece of the level that moves */
    private static void chunk(Mesh m, Gadget g, float x, float y, float z, float t, int c, Stage st) { String[] q = g.from.get("look").split(","); int w = Math.max(1, g.from.whole("w")), i = 0; for (String s : q) { int k; try { k = Integer.parseInt(s.trim()); } catch (NumberFormatException e) { k = 0; } if (k != 0) st.square(k, x - w / 2f + i % w, y + g.from.whole("h") - 1 - i / w, z, c); i++; } }
    private static boolean mushroom(Mesh m, Art a, float x, float y, float z, float w, int c, float t) {
        boolean big = w >= 4; Art.Got[] p = new Art.Got[3]; for (int i = 0; i < 3; i++) { p[i] = a.model(new Cast.Look("obj_kinoko", "obj_kinoko_" + (big ? "" : "s_") + "LMR".charAt(i), "", "x", -1)); if (p[i] == null) return a.busy(); } float u = big ? 2 : 1; int n = Math.max(2, Math.round(w / u)); for (int i = 0; i < n; i++) { Art.Got g = p[i == 0 ? 0 : i == n - 1 ? 2 : 1]; m.push().move(x - w / 2 + (i + .5f) * w / n, y + .5f - u / 2, z).scale(w / n / u, 1, 1).stage(2); Art.draw(m, g.model(), null, 0, c); m.pop().stage(0); } return true;
    }
    /** how much of a picture's top has nothing on it, 0 to .5: feet belong on what can be seen */
    private static float blank(Pic p) { for (int y = 0; y < p.h / 2; y++) { int n = 0; for (int x = 0; x < p.w; x++) if (p.px[y * p.w + x] >>> 24 > 128) n++; if (n > p.w / 2) return y / (float) p.h; } return 0; }
    private static void plank(Mesh m, Art.Got g, float w, int c) { int n = Math.max(2, Math.round(w)); m.stage(3); for (int i = 0; i < n; i++) { Pic p = g.from().pic("z_lift_" + (i == 0 ? 'A' : i == n - 1 ? 'C' : 'B')); if (p == null) return; float k = w / n, l = -w / 2 + i * k, up = blank(p); m.tex(Art.id(p)).quad(l, up - .5f, 0, l + k, up - .5f, 0, l + k, up + .5f, 0, l, up + .5f, 0, 0, 0, 1, 1, c); } }
    private static boolean stack(Mesh m, Art a, Foe f, float x, float y, float z, float t, int c) { boolean o = a.model(new Cast.Look("sanbo", "sanbo_orange", "", "s", -1)) != null && false; Art.Got h = a.model(HEAD), b = a.model(Art.now.look(105, "")); if (h == null || b == null) return a.busy(); m.stage(3); for (int i = 0; i < f.hp; i++) { m.push().move(x + (float) Math.sin(t * .06f + i * .9f) * .12f, y + .5f + i * .9f, z).ry(f.left ? -1 : 1); if (f.dying > 0) m.rz(f.dying * .1f); Art.draw(m, (i == f.hp - 1 ? h : b).model(), null, 0, c); m.pop(); } m.stage(0); return true; }
    /** the ones in pipes */
    private static boolean plant(Mesh m, Art a, Cast.Look l, Foe f, float x, float y, float z, float t, int c) { Art.Got g = a.model(l); if (g == null) return a.busy(); if (f.turn <= .02f) return true; String d = f.from.get("dir"); m.push().move(x, y, z - 3).stage(1); if (d.equals("down")) m.move(0, 1.6f, 0).scale(1, -1, 1); else if (d.equals("left")) m.move(0, .8f, 0).rz(PI / 2); else if (d.equals("right")) m.move(0, .8f, 0).rz(-PI / 2); Art.draw(m, g.model(), g.move(), t, c); m.pop().stage(0); return true; }
    private static void goal(Mesh m, Art a, Art.Got flag, float x, float y, float z, float t, int c) { Art.Got f = a.model(FORT), b = a.model(BASE); m.stage(2); if (f != null) { m.push().move(x + 10, y, z - 4); Art.draw(m, f.model(), null, 0, c); m.pop(); } if (b != null) { m.push().move(x, y, z - 1); Art.draw(m, b.model(), null, 0, c); m.pop(); } m.push().move(x, y + 72 / 16f + .9f, z - .5f); Art.draw(m, flag.model(), flag.move(), t, c); m.pop().stage(0); }
    private static void jet(Mesh m, Art a, Gadget g, Art.Got gun, float t, int c) { String d = g.from.get("dir"); float turn = (d.equals("up") ? PI / 2 : d.equals("left") ? PI : d.equals("down") ? -PI / 2 : 0) + g.turn; m.push().move(0, .5f, 0).rz(turn); Art.draw(m, gun.model(), null, 0, c); Art.Got f = a.model(FIRE); if (g.open > .1f) { if (f != null) { float k = g.from.num("len") * 16 / Math.max(1, f.model().high[0] - f.model().low[0]) * g.open; m.push().move(.5f, 0, .3f).scale(k, 1 + .1f * (float) Math.sin(t), 1).move(-f.model().low[0] / 16, 0, 0); Art.draw(m, f.model(), null, 0, c); m.pop(); } else Models.flame(m, g.from.num("len") * g.open, t); } m.pop(); }

    static void scene(Mesh m, Spawn d, float t, int c, Stage st) {
        int k = d.whole("wii"), size = d.whole("size"); Cast.Look l = Art.now.look(k, d.type); if (k == 387) l = new Cast.Look("fruits_kusa", "fruits_kusa_" + new String[]{"S", "M", "L", "LL"}[size & 3], "", "f", -1); if (k == 274 || k == 286) l = new Cast.Look("obj_Hgear", "obj_Hgear_" + (size <= 4 ? "S" : size <= 6 ? "M" : "L"), "", "g", -1);
        if (l != null && Art.now.has(l)) { Art.Got g = Art.now.model(l); if (g == null) return; m.push().move(d.x, d.y, -6).stage(1); if (l.how().equals("g")) m.move(0, 1.5f, 0).rz(t * .012f); Art.draw(m, g.model(), g.move(), t, c); m.pop().stage(0); return; }
        m.push().tex(0).move(d.x, d.y, -5).stage(1); Models.scenery(m, d, t, c); m.pop().stage(0).tex(0);
    }

    /** the player on a map with its own pictures */
    static boolean walker(Mesh m, float x, float y, float t, boolean go, float yaw) {
        Art art = Art.now; if (cast == 0 || !art.pack.has(dev.padventure.wii.Find.Kind.OBJECT, "Mario") || !art.pack.has(dev.padventure.wii.Find.Kind.OBJECT, "P_rcha")) return false; Art.Got b = art.model(new Cast.Look(four(0), four(0).charAt(0) + "B_model", "", "s", -1)), h = art.model(new Cast.Look(four(0), four(0).charAt(0) + "H_model", "", "s", -1)); if (b == null || h == null) return art.busy(); Brres.Move w = art.move("P_rcha", go ? "run" : "wait"); float f = w == null ? 0 : t * (go ? 1.4f : 1) % Math.max(1, w.length);
        m.push().move(x, y, 5).scale(.95f).rx(.3f).ry(go ? yaw : 0); Art.draw(m, b.model(), w, f, -1, "." + coat(0, 0)); int j = b.model().joint("face_1"); if (j >= 0) { m.push().under(b.model().world(w, f)[j]); Art.draw(m, h.model(), null, 0, -1, "." + coat(0, 0)); m.pop(); } m.pop(); return true;
    }

    // ---------------------------------------------------------------- the one who's playing
    /** who the first player is, 1 to 4, and the others after that; 0 for our own people */
    static volatile int cast; private static final String[] FOUR = {"Mario", "Luigi", "Kinopio", "Kinopio"};
    /** the one in that place, as far as they came along */
    private static String four(int slot) { String w = FOUR[Math.floorMod((cast > 0 ? cast - 1 : 0) + slot, 4)]; return Art.now.pack.has(dev.padventure.wii.Find.Kind.OBJECT, w) ? w : "Mario"; }
    private static int coat(int slot, int suit) { int k = Math.floorMod((cast > 0 ? cast - 1 : 0) + slot, 4); return suit + (k == 3 && four(slot).equals("Kinopio") ? 3 : 0); }
    /** just the head, for the corner of the screen, in a square of that size around where the mesh stands */
    static boolean head(Mesh m, Player p, float size, int c) {
        Art art = Art.now; if (art == null || cast == 0 || !art.pack.has(dev.padventure.wii.Find.Kind.OBJECT, "Mario")) return false; String who = four(p.slot), b = who.substring(0, 1), suit = p.power == Power.ROTOR ? "PL" : p.power == Power.SEAL ? "P" : ""; Art.Got q = art.model(new Cast.Look(who, suit + b + "B_model", "", "s", -1)), h = art.model(new Cast.Look(who, suit + b + "H_model", "", "s", -1)); if (q == null || h == null) return art.busy(); int j = q.model().joint("face_1"); if (j < 0) return false;
        float[] w = q.model().world(null, 0)[j].clone(); w[3] = w[7] = w[11] = 0; String look = suit.isEmpty() ? "." + coat(p.slot, p.power == Power.FIRE ? 1 : p.power == Power.ICE ? 2 : 0) : who.equals("Kinopio") ? "." + coat(p.slot, 0) / 3 : ""; float wide = Math.max(h.model().high[1] - h.model().low[1], Math.max(h.model().high[0] - h.model().low[0], h.model().high[2] - h.model().low[2])) / 16; m.push().scale(size / wide).ry(.35f).under(w); m.move(-(h.model().low[0] + h.model().high[0]) / 32, -(h.model().low[1] + h.model().high[1]) / 32, -(h.model().low[2] + h.model().high[2]) / 32); Art.draw(m, h.model(), null, 0, c, look); m.pop(); return true;
    }
    /** standing or walking on the story's map, where the mesh stands */
    static boolean figure(Mesh m, int slot, float t, boolean go) {
        Art art = Art.now; if (cast == 0 || art == null || !art.pack.has(dev.padventure.wii.Find.Kind.OBJECT, "P_rcha")) return false; String who = four(slot), b = who.substring(0, 1); Art.Got q = art.model(new Cast.Look(who, b + "B_model", "", "s", -1)), h = art.model(new Cast.Look(who, b + "H_model", "", "s", -1)); if (q == null || h == null) return art.busy(); Brres.Move w = art.move("P_rcha", go ? "run" : "wait"); float f = w == null ? 0 : t * (go ? 1.4f : 1) % Math.max(1, w.length); String look = "." + coat(slot, 0);
        Art.draw(m, q.model(), w, f, -1, look); int j = q.model().joint("face_1"); if (j >= 0) { m.push().under(q.model().world(w, f)[j]); Art.draw(m, h.model(), null, 0, -1, look); m.pop(); } return true;
    }
    static boolean player(Mesh m, Player p, float a, float z, float t, int c) {
        Art art = Art.now; if (art == null || cast == 0) return false; String who = four(p.slot), b = who.substring(0, 1); if (p.mode == Player.Mode.CANNON) return true; if ( !art.pack.has(dev.padventure.wii.Find.Kind.OBJECT, who) || !art.pack.has(dev.padventure.wii.Find.Kind.OBJECT, "P_rcha")) return false; if (p.mode == Player.Mode.BUBBLE) { float bx = p.px + (p.x - p.px) * a, by = p.py + (p.y - p.py) * a; m.push().move(bx, by + .15f, z).scale(.8f); boolean ok = figure(m, p.slot, t, false); m.pop().tex(0); if (ok) Models.bubble(m, bx, by + .8f, z, 1.15f, t); return ok; } if (p.safe > 0 && p.mode == Player.Mode.PLAY && p.safe / 3 % 2 == 0) return true;
        String suit = p.power == Power.ROTOR ? "PL" : p.power == Power.SEAL ? "P" : p.small() ? "S" : ""; Art.Got body = art.model(new Cast.Look(who, suit + b + "B_model", "", "s", -1)), head = art.model(new Cast.Look(who, suit + b + "H_model", "", "s", -1)); if (body == null || head == null) return art.busy();
        String mv; float f = t, v = Math.abs(p.vx); boolean once = false;
        switch (p.mode) { case CLIMB -> { mv = p.vy == 0 && p.y == p.py && p.x == p.px ? "net_wait" : "net_walk1"; f = p.step * .12f; } case ROPE -> mv = "rope_swing"; case WIN -> mv = p.grounded ? v > .02f ? "walk" : "goal_glad" : "goal_pose"; case DEAD -> { mv = "dead"; f = p.modeT; once = true; } case WARP -> mv = "wait"; default -> {
            if (p.mount != null) mv = "ride_wait"; else if (p.pound) { mv = "hipat"; f = p.air; once = true; } else if (p.swim && !p.grounded) mv = p.landT == 0 ? "swim" : "swim_wait"; else if (p.crouch) mv = "stoop"; else if (p.roll) { mv = "slip"; } else if (p.slide) mv = "wsld"; else if (p.spin > 0 || p.twirl) { mv = "spin_jump"; f = t * 1.3f; } else if (!p.grounded) { mv = p.chain == 3 && p.vy > -.1f ? "roll_jump" : p.vy > 0 ? "jump" : "jump2"; f = p.air; once = true; } else if (p.holds != null) { mv = v > .02f ? "carry_walk" : "carry_wait"; f = v > .02f ? p.step * .09f : t; } else if (p.skid > 0) mv = "turn"; else if (v > .185f) { mv = "b_dash"; f = p.step * .055f; } else if (v > .1f) { mv = "run"; f = p.step * .075f; } else if (v > .012f) { mv = "walk"; f = p.step * .11f; } else mv = "wait"; } }
        Brres.Move w = art.move("P_rcha", mv); if (w == null) w = art.move("P_rcha", "wait"); if (once && w != null) f = Math.min(f, w.length - 1); float x = p.px + (p.x - p.px) * a, y = p.py + (p.y - p.py) * a; int tint = c; if (p.star > 0) tint = Mesh.mix(-1, Models.rainbow(t * .03f), .55f); float s = p.giant > 0 ? 2.6f * Math.min(1, p.giant / 30f + .4f) : p.power == Power.MINI ? .45f : p.small() ? .8f : 1;
        m.push().move(x, y + (p.mount != null ? .72f : 0), z).scale(s).stage(3).ry(p.mode == Player.Mode.CLIMB || p.mode == Player.Mode.WIN && !p.grounded || p.mode == Player.Mode.DEAD ? p.mode == Player.Mode.CLIMB ? PI : 0 : p.left ? -1.3f : 1.3f); String look = "." + coat(p.slot, p.power == Power.FIRE ? 1 : p.power == Power.ICE ? 2 : 0), dressed = suit.equals("P") || suit.equals("PL") ? who.equals("Kinopio") ? "." + coat(p.slot, 0) / 3 : "" : look; if (cast > 0 && p.tilt() != 0) m.ry(p.left ? 1.3f : -1.3f).rz(p.tilt()).ry(p.left ? -1.3f : 1.3f);
        if (w != null) f = f % Math.max(1, w.length); Art.draw(m, body.model(), w, f, tint, dressed); int j = body.model().joint("face_1"); if (j >= 0) { m.push().under(body.model().world(w, f)[j]); Art.draw(m, head.model(), null, 0, tint, dressed); m.pop(); } m.pop().stage(0); return true;
    }
}
