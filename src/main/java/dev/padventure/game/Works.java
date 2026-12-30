package dev.padventure.game;

import java.util.List;

/** The machinery: switches and what they set off, boxes, flames, ropes, seesaws, and things that turn around others. */
final class Works {
    private Works() {}
    private static final int[][] WAY = {{0, 1}, {0, -1}, {-1, 0}, {1, 0}};
    static int[] way(String d) { return WAY[d.equals("down") ? 1 : d.equals("left") ? 2 : d.equals("right") ? 3 : 0]; }
    private static boolean at(Spawn f, Body b) { return b.x > f.x && b.x < f.x + f.num("w") && b.y + .1f >= f.y - .2f && b.y < f.y + f.num("h"); }
    private static float len(float[] q) { double a = 0; for (int i = 0; i + 3 < q.length; i += 2) a += Math.hypot(q[i + 2] - q[i], q[i + 3] - q[i + 1]); return (float) a; }

    static void tick(Sim s, Gadget g) {
        Spawn f = g.from; boolean go = s.on(f.whole("on")); g.age++; Player near = s.near(g);
        switch (g.type) {
            case "hub" -> {
                float v = f.num("speed");
                switch (f.get("kind")) {
                    case "sway" -> { g.part += v; float was = g.turn; g.turn = (float) (Math.sin(g.part) * Math.toRadians(f.num("arc"))) * (f.is("back") ? -1 : 1); }
                    case "line" -> { float d = Math.max(.1f, f.num("far")); int out = Math.max(1, Math.round(d / Math.max(.01f, v))), a = f.whole("wait"), b = f.whole("rest"); if (!go) { if (g.along > 0) g.along = Math.max(0, g.along - v); g.wait = a; } else if (b >= 900) { if (g.wait == 0) g.along = Math.min(d, g.along + v); } else { int t = Math.floorMod(g.count++, out * 2 + a + b); g.along = t < a ? 0 : t < a + out ? (t - a) * d / out : t < a + out + b ? d : d - (t - a - out - b) * d / out; } int[] w = way(f.get("dir")); g.x = f.x + w[0] * g.along; g.y = f.y + w[1] * g.along; }
                    case "hill" -> g.turn = -v * s.time;
                    case "path" -> { if (go) g.along += v; float[] q = f.points(); float all = len(q), at = g.along; boolean ring = f.is("loop"); if (ring && all > 0) at %= all; else if (f.is("drop") && at > all) { g.y -= Math.min(.3f, (at - all) * .2f); return; } else at = Math.min(at, all); for (int i = 0; i + 3 < q.length; i += 2) { float l = (float) Math.hypot(q[i + 2] - q[i], q[i + 3] - q[i + 1]); if (at <= l || i + 5 >= q.length) { float t = l == 0 ? 0 : Math.min(1, at / l); g.x = f.x + q[i] + (q[i + 2] - q[i]) * t; g.y = f.y + q[i + 1] + (q[i + 3] - q[i + 1]) * t; break; } at -= l; } }
                    default -> { String m = f.get("move"); if (m.equals("once")) { float to = (float) Math.toRadians(go ? f.num("arc") : 0) * Math.signum(v), d = to - g.turn; g.turn += Math.max(-Math.abs(v), Math.min(Math.abs(v), d)); } else if (go) g.turn += v; }
                }
            }
            case "logic" -> {
                int a = f.whole("a"), b = f.whole("b"), c = f.whole("c"), d = f.whole("d"), to = f.whole("sets"), late = f.whole("wait"); boolean now = false; String k = f.get("kind"), m = f.get("mode");
                switch (k) {
                    case "zone", "here" -> { for (Player p : s.players) if (p.live() && at(f, p)) { String w = f.get("needs"); now |= switch (w) { case "ground" -> p.grounded; case "air" -> !p.grounded; case "climb" -> p.mode == Player.Mode.CLIMB; case "" -> true; default -> p.power.item.equals(w) || w.equals("small") && p.small() || w.equals("star") && p.star > 0; }; } }
                    case "beaten" -> { boolean any = false; for (Ent e : s.ents()) if (e instanceof Foe q && q.dying == 0 && q.flat == 0 && !q.fixed() && at(f, q)) any = true; if (any) g.used = true; now = !any && (g.used || g.age > 30); }
                    case "coins" -> now = s.coinsGot >= Math.max(1, late) ;
                    case "any" -> now = a > 0 && s.on(a) || b > 0 && s.on(b) || c > 0 && s.on(c) || d > 0 && s.on(d);
                    case "chance" -> { if (s.on(a)) { if (!g.used) { g.used = true; int n = Math.max(0, f.whole("b") - to); s.sets(to + s.dice.nextInt(n + 1), true); } } else g.used = false; return; }
                    case "loop" -> { if (s.on(a)) { int n = Math.max(1, b - to + 1), t = Math.max(1, late), i = g.count++ / t % n; for (int q = 0; q < n; q++) s.sets(to + q, q == i); } else if (g.count > 0) { g.count = 0; for (int q = to; q <= b; q++) s.sets(q, false); } return; }
                    case "row" -> { if (!s.on(a)) { g.count = 0; return; } int n = b - to, t = Math.max(1, late); if (g.count % t == 0 && g.count / t <= n) s.sets(to + g.count / t, true); g.count++; return; }
                    default -> now = s.on(a) && (b == 0 || s.on(b)) && (c == 0 || s.on(c)) && (d == 0 || s.on(d));
                }
                if (k.equals("coins")) late = 0;
                if (m.equals("once") && g.used && g.count < 0) return;
                if (now) { g.used = true; if (g.count >= 0 && ++g.count > late) { s.sets(to, true); if (m.equals("once")) g.count = -1; } } else { if (g.count > late && m.equals("while")) s.sets(to, false); if (g.count >= 0) g.count = 0; }
            }
            case "blocks" -> {
                boolean on = go; if (g.age == 1) { g.going = on && f.whole("on") > 0; if (!g.going) return; } else if (on == g.going) return; g.going = on;
                int x = (int) Math.floor(f.x), y = (int) Math.floor(f.y), w = f.whole("w"), h = f.whole("h"), look = f.whole("look"); String p = f.get("kind"); Tile t = Tile.named(f.get("tile")); if (t == null) t = Tile.HARD;
                for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) { if (p.equals("checks") && (r + c) % 2 != 0 || p.equals("odd") && (r + c) % 2 == 0) continue; int n = on ? t.ordinal() : 0; s.set(g.layer, x + c, y + r, n); long key = Sim.key(s.area, x + c, y + r); if (on) s.looks.put(key, look); else s.looks.remove(key); if (w * h < 40 || (r + c) % 4 == 0) s.fx(on ? "puffsmoke" : "chips", x + c + .5f, y + r + .5f, g.layer); }
                if (on) for (Player q : s.players) if (q.live() && q.layer == g.layer && t.solid) for (int i = 0; i < 12 && s.solid(q.layer, (int) Math.floor(q.x), (int) Math.floor(q.y + .1f)); i++) q.y = (float) Math.floor(q.y) + 1;
            }
            case "leave" -> { if (go && f.whole("on") > 0 && f.num("w") <= 0 && s.done == null) s.finish(f.get("exit").equals("secret") ? "secret" : "normal", -1); else if (f.num("w") > 0) for (Player p : s.players) if (s.done == null && p.live() && at(f, p)) { s.finish(f.get("exit").equals("secret") ? "secret" : "normal", -1); return; } }
            case "scroller" -> { if (!go || s.done != null) return; if (g.count == 0) { g.count = 1; g.along = 0; } g.along += f.num("speed"); float[] q = f.points(); float at = Math.min(g.along, len(q)); if (g.along > len(q) + 2) { if (f.whole("sets") > 0) s.sets(f.whole("sets"), true); s.scroll = 0; s.scrollY = 0; g.gone = true; return; } for (int i = 0; i + 3 < q.length; i += 2) { float l = (float) Math.hypot(q[i + 2] - q[i], q[i + 3] - q[i + 1]); if (at <= l || i + 5 >= q.length) { float t = l == 0 ? 0 : Math.min(1, at / l); s.scroll = Math.max(.01f, f.x + q[i] + (q[i + 2] - q[i]) * t); s.scrollY = Math.max(.01f, f.y + q[i + 1] + (q[i + 3] - q[i + 1]) * t); break; } at -= l; } }
            case "switch" -> { if (f.get("kind").equals("p") && g.used && f.whole("sets") > 0 && s.flip == 1) { s.sets(f.whole("sets"), false); g.used = false; } if (f.is("falls")) { float w = g.vy; g.vy = Math.max(-.3f, g.vy - .014f); g.step(s); } }
            case "box" -> { if (f.get("kind").equals("roulette") || f.get("kind").equals("wings")) g.part += .1f; if (g.hub == null && f.p.containsKey("points") && go) { g.count++; int a = g.age; g.age = g.count; Gadget.follow(g, Math.max(.01f, f.num("speed"))); g.age = a; } if (g.wait == 1 && f.get("kind").equals("roulette")) g.used = true; }
            case "chunk" -> { if (!go || f.whole("on") > 0 && g.count > 1 << 20) return; g.count++; if (f.p.containsKey("points") && g.hub == null) { float all = len(f.points()), v = Math.max(.005f, f.num("speed")); if (f.is("stay") && g.count * v > all) g.count = (int) Math.ceil(all / v); int a = g.age; g.age = g.count; Gadget.follow(g, v); g.age = a; } }
            case "stomper" -> { int out = Math.max(1, f.whole("wait")), back = Math.max(1, f.whole("rest")); float reach = Math.max(1, f.num("far")), v = Math.max(.1f, f.num("speed")); int a = Math.round(reach / v), b = Math.round(reach / v * 2.5f), t = Math.floorMod(g.age + f.whole("late"), out + a + back + b); float was = g.open; g.open = t < out ? (t > out - 24 ? .15f * (float) Math.abs(Math.sin(t)) : 0) : t < out + a ? (t - out) * reach / a : t < out + a + back ? reach : reach - (t - out - a - back) * reach / b; g.going = t >= out && t < out + a; if (t == out + a) { s.shake = Math.max(s.shake, 8); int[] w = way(f.get("dir")); s.fx("slam", g.x + w[0] * reach, g.y + w[1] * reach, g.layer); } }
            case "jet" -> {
                String k = f.get("kind"); int e = Math.max(30, f.whole("every")), t = Math.floorMod(g.age + f.whole("late"), e * 2); g.open = k.equals("steady") || k.equals("turn") ? 1 : k.equals("wire") ? (t < e ? 1 : 0) : t < e ? Math.min(1, t / 10f) : Math.max(0, 1 - (t - e) / 8f); if (!go) g.open = 0; if (k.equals("turn")) g.turn += f.num("speed");
                if (g.open < .6f) return; float l = Math.max(1, f.num("len")) * g.open, wide = k.equals("geyser") ? .95f : k.equals("wire") ? .18f : .34f; int[] w = way(f.get("dir")); double a = Math.atan2(w[1], w[0]) + g.turn; float cx = (float) Math.cos(a), cy = (float) Math.sin(a);
                for (Player p : s.players) if (p.live() && p.layer == g.layer) for (int i = 0; i < 3; i++) { float px = p.x - g.x, py = p.y + p.h * (.15f + i * .35f) - g.y, along = px * cx + py * cy, side = Math.abs(px * cy - py * cx); if (along > .1f && along < l && side < wide + p.hw * .7f) { p.hurt(s); break; } }
            }
            case "rope" -> { float a = f.num("arc"); g.turn = (float) (Math.toRadians(a) * Math.sin(g.age * .035f + g.part)); boolean held = false; for (Player p : s.players) held |= p.mode == Player.Mode.ROPE && p.on == g; }
            case "seesaw" -> { float push = 0; for (Player p : s.players) if (p.live() && p.grounded && p.tilts == g) push += (p.x - g.x) * .0011f * (p.giant() ? 3 : p.small() ? 1 : 1.3f); g.spin += push - g.turn * -.0016f * -1; g.spin *= .94f; float most = (float) Math.toRadians(Math.max(5, f.num("arc"))); g.turn = Math.max(-most, Math.min(most, g.turn - g.spin)); if (Math.abs(g.turn) >= most) g.spin = 0; }
            case "turner" -> { if (go) g.turn += f.num("speed"); }
            case "blob_water" -> { if (g.hub == null && f.num("far") > 0) g.x = f.x + (float) Math.sin(g.age * .012f) * f.num("far"); }
            case "mount" -> mount(s, g);
            case "bubble" -> { g.y = f.y + (float) Math.sin(g.age * .04f) * .3f; if (near != null && f.is("drifts")) g.x -= .01f; }
            case "geyser" -> { }
            default -> { }
        }
        // whoever is on it when it goes: things that hurt
        if (g.type.equals("stomper") && g.open > .3f) { int[] w = way(f.get("dir")); float half = f.num("w") / 2, tip = g.open; for (Player p : s.players) if (p.live() && p.layer == g.layer) { float px = p.x - g.x, py = p.y + p.h / 2 - g.y, along = px * w[0] + py * w[1], side = Math.abs(px * w[1] - py * w[0]), r = w[0] == 0 ? p.h / 2 : p.hw; if (side < half - .1f && along > tip - .35f && along < tip + r + .12f) { p.hurt(s); if (g.going && p.mode == Player.Mode.PLAY && s.solid(p.layer, (int) Math.floor(p.x + w[0] * (p.hw + .3f)), (int) Math.floor(p.y + (w[1] > 0 ? p.h + .2f : w[1] < 0 ? -.2f : .4f)))) p.die(s); } } }
    }
    /** a moving solid thing takes along whoever is beside or above it */
    static void push(Sim s, List<Ent> es) {
        for (int k = 0; k < es.size(); k++) { Ent e = es.get(k); if (!e.full() || e.gone || e.x == e.px && e.y == e.py && !e.type.equals("stomper")) continue; float[] b = e.solids();
            for (Player p : s.players) if (p.live() && p.layer == e.layer && p.ride != e && (p.mode == Player.Mode.PLAY || p.mode == Player.Mode.CLIMB)) for (int i = 0; i < b.length; i += 4) {
                float l = e.x + b[i], d = e.y + b[i + 1], r = e.x + b[i + 2], u = e.y + b[i + 3]; if (p.x + p.hw <= l || p.x - p.hw >= r || p.y + p.h <= d || p.y >= u) continue;
                float toL = p.x + p.hw - l, toR = r - p.x + p.hw, toU = u - p.y, toD = p.y + p.h - d, m = Math.min(Math.min(toL, toR), Math.min(toU, toD)); if (m > .9f) continue;
                float nx = p.x + (m == toL ? -toL : m == toR ? toR : 0), ny = p.y + (m == toU ? toU : m == toD ? -toD : 0); boolean stuck = s.solid(p.layer, (int) Math.floor(nx + (m == toL ? -p.hw : m == toR ? p.hw : 0)), (int) Math.floor(ny + p.h * .5f)) || m == toU && s.solid(p.layer, (int) Math.floor(nx), (int) Math.floor(ny + p.h));
                if (stuck) { if (m > .25f || m == toU) { if (e.y != e.py || Math.abs(e.x - e.px) > .001f) p.die(s); } } else { p.x = nx; p.y = ny; if (m == toU) { p.vy = Math.max(p.vy, 0); p.grounded = true; } else if (m == toD) p.vy = Math.min(p.vy, 0); }
            } }
    }
    /** somebody's head hits it from below */
    static void bump(Sim s, Gadget g, Player p) {
        if (!g.type.equals("box") || g.used) { if (g.type.equals("box")) s.fx("bump", g.x, g.y, g.layer); return; }
        Spawn f = g.from; String k = f.get("kind"), in = f.get("in"); g.wait = 14; int e = f.whole("sets"); if (e > 0) s.sets(e, !(s.on(e) && f.is("flips"))); if (f.whole("also") > 0) s.sets(f.whole("also"), true);
        for (Ent o : s.ents()) if (o instanceof Foe q && !q.boss() && q.layer == g.layer && q.ride == g) q.die(s, q.x < g.x ? -1 : 1);
        switch (k) {
            case "brick" -> { if (!in.isEmpty()) { more(s, g, in, p); } else if (!p.small() || p.who == 9) { g.gone = true; s.score += 50; s.fx("shatter", g.x, g.y + .5f, g.layer); } else s.fx("bump", g.x, g.y, g.layer); }
            case "prize", "wings" -> more(s, g, in.isEmpty() ? "coin" : in, p);
            case "roulette" -> { String[] l = {"heart", "fire", f.get("in").isEmpty() ? "ice" : f.get("in"), "star"}; g.used = true; s.pop(g, l[(int) (g.part / 4) % l.length], p); }
            case "talk" -> { for (String t : f.get("text").split("\\|")) if (!t.isBlank()) s.say("sign", t.trim()); s.fx("bump", g.x, g.y, g.layer); }
            case "signal" -> s.fx("switch", g.x, g.y + .5f, g.layer);
            default -> s.fx("bump", g.x, g.y, g.layer);
        }
    }
    private static void more(Sim s, Gadget g, String in, Player p) { if (in.equals("coins")) { if (g.count == 0) g.count = 10; s.pop(g, "coin", p); if (--g.count <= 0) g.used = true; } else { g.used = true; s.pop(g, in, p); } }

    static void touch(Sim s, Gadget g, Player p) {
        Spawn f = g.from;
        switch (g.type) {
            case "switch" -> { if (g.used || g.wait > 0) return; boolean down = f.is("down"); if (down ? p.vy > 0 : p.vy <= 0 && p.py >= g.y + g.h * .5f) { g.used = true; g.wait = 30; p.pound = false; if (!down) { p.vy = .12f; p.grounded = false; } else p.vy = -.05f; s.shake = 6; s.fx("switch", g.x, g.y + .4f, g.layer); if (f.whole("sets") > 0) s.sets(f.whole("sets"), !(f.is("flips") && s.on(f.whole("sets")))); if (f.is("flips")) { g.used = false; g.wait = 40; } if (f.get("kind").equals("p")) s.started(600); } }
            case "rope" -> { }
            case "bubble" -> { g.gone = true; s.fx("pop", g.x, g.y + .5f, g.layer); Item i = new Item(f.get("in"), null); i.at(g.x, g.y, g.layer); if (f.get("in").equals("coins")) { for (int k = 0; k < 5; k++) s.coin(p, g.x, g.y); } else { i.vx = .05f; s.add(i); } }
            case "mount" -> { if (g.wait == 0 && p.mount == null && g.used == false && p.vy < 0 && p.py > g.y + .55f && p.holds == null && p.giant() == false && p.mode == Player.Mode.PLAY) { p.mount = g; g.used = true; g.rider = p; p.pound = p.roll = p.crouch = false; p.vy = .08f; s.fx("grab", p.x, p.y, p.layer); s.fx("boing", p.x, p.y, p.layer); } }
            default -> { }
        }
    }
    private static void mount(Sim s, Gadget g) {
        Player p = g.rider;
        if (p != null) { if (!p.live() || p.mount != g || p.mode == Player.Mode.CANNON) { if (p.mount == g) p.mount = null; g.rider = null; g.used = false; g.wait = 40; return; } g.x = p.x; g.y = p.y; g.left = p.left; g.layer = p.layer; g.vx = p.vx; g.grounded = p.grounded; if (g.count > 0) { g.count--; if (g.count > 12) lick(s, g, p); } return; }
        g.used = false; g.vy = Math.max(-.3f, g.vy - .014f); if (g.going) { g.vx = g.left ? -.09f : .09f; if (g.grounded && g.wall != 0) g.left = !g.left; } else g.vx = 0; g.step(s); if (g.y < -3) g.gone = true;
    }
    /** the tongue is out: whoever it finds is gone */
    private static void lick(Sim s, Gadget g, Player p) {
        float reach = (30 - g.count) * .2f, d = p.left ? -1 : 1; if (g.count < 21) reach = (g.count - 12) * .35f;
        for (Ent e : s.ents()) { if (e.gone || e.layer != p.layer) continue; float dx = (e.x - p.x) * d; if (dx < 0 || dx > .5f + reach || Math.abs(e.y + e.h / 2 - p.y - .9f) > .9f) continue;
            if (e instanceof Foe f && !f.boss() && !f.big && f.dying == 0 && !f.fixed()) { f.gone = true; s.score += 200; s.coin(p, f.x, f.y + .5f); s.fx("swallow", p.x + d, p.y + 1, p.layer); g.count = 12; return; }
            if (e instanceof Item i && i.type.matches("fruit|heart|fire|ice|wing|rotor|seal|shell|hammer|life|star|coin")) { i.touch(s, p); g.count = 12; s.fx("swallow", p.x + d, p.y + 1, p.layer); return; } }
    }
}
