package dev.padventure.game;

import java.util.Set;

/** More of those who are in the way, and how each of them moves. */
final class More {
    private More() {}
    /** can't be jumped on */
    static final Set<String> SHARP = Set.of("chomp", "stack", "snapper", "puffer", "zapper", "urchin", "blob", "icicle", "roller", "topper", "peekring", "flame");
    /** nothing moves them, and hardly anything hurts them */
    static final Set<String> FIXED = Set.of("chomp", "zapper", "urchin", "blob", "icicle", "roller", "peekring");
    static final Set<String> SWIM = Set.of("squid", "leaper", "puffer");

    static void made(Foe f) {
        Spawn s = f.from; int n = s == null ? 0 : s.whole("n"); float size = s == null ? 1 : Math.max(.5f, s.num("size"));
        switch (f.type) {
            case "stack" -> { f.hp = Math.max(1, Math.min(9, n)); f.h = f.hp * .9f; f.speed = .012f; }
            case "crab" -> f.hp = 2; case "topper" -> f.hp = 3; case "crawler" -> { f.hp = 99; f.speed = .022f; }
            case "roller", "urchin" -> { f.hw = size / 2 - .06f; f.h = size - .1f; f.hp = 99; }
            case "chomp", "zapper", "blob", "peekring" -> f.hp = 99;
            case "icicle" -> { if (n > 1) f.h = 1.9f; f.hp = 99; }
            case "cargo" -> { String k = s == null ? "" : s.get("kind"); if (k.equals("ice")) { f.hw = Math.max(.45f, size / 2 - .04f); f.h = size; } if (k.equals("barrel")) { f.hw = .5f; f.h = 1.15f; } f.hp = 1; }
            default -> { }
        }
    }
    static String kind(Foe f) { return f.from == null ? "" : f.from.get("kind"); }

    static void tick(Sim s, Foe f, Player p) {
        Spawn q = f.from; if (f.age <= 1) { f.homeX = f.x; f.homeY = f.y; } float dx = p == null ? 99 : p.x - f.x, dy = p == null ? 99 : p.y - f.y; int d = f.left ? -1 : 1;
        switch (f.type) {
            case "chomp" -> {
                int t = f.age % 190; if (t < 130) { if (f.grounded) { f.vy = .13f; if (p != null) f.left = p.x < f.x; f.vx = Math.signum(f.homeX + (f.age / 40 % 2 == 0 ? .9f : -.9f) - f.x) * .02f; } }
                else if (t == 130) { f.vx = f.vy = 0; f.phase = 1; if (p != null) f.left = p.x < f.x; } else if (t == 150) { double a = p == null ? 0 : Math.atan2(Math.max(-.2f, Math.min(2.4f, dy + .6f)), dx); f.vx = (float) Math.cos(a) * .24f; f.vy = (float) Math.sin(a) * .24f + .03f; s.fx("roar", f.x, f.y + 1, f.layer); } else if (t > 172) { f.vx += (f.homeX - f.x) * .012f; f.phase = 0; }
                if (t < 130 || t > 172) f.vy = Math.max(-.3f, f.vy - .014f); else if (t < 150) f.vx = f.vy = 0;
                f.step(s); float r = f.x - f.homeX; if (Math.abs(r) > 4.2f) { f.x = f.homeX + Math.signum(r) * 4.2f; f.vx = 0; } if (f.y > f.homeY + 3.6f) f.vy = Math.min(0, f.vy);
            }
            case "thrower" -> {
                if (p == null) return; float to = s.camX + (float) Math.sin(f.age * .017f) * 6, up = s.camY + s.high() - 2.4f; if (q != null && q.num("w") > 0 && (p.x < q.x - q.num("w") || p.x > q.x + q.num("w"))) to = s.camX + s.wide() + 4;
                f.vx += Math.max(-.006f, Math.min(.006f, (to - f.x) * .004f - f.vx * .06f)); f.vx = Math.max(-.16f, Math.min(.16f, f.vx)); f.x += f.vx; f.y += (up - f.y) * .05f; f.left = dx < 0; if (f.wait > 0) f.wait--;
                if (f.age % 150 == 110 && Math.abs(dx) < 12) { int n = 0; for (Ent e : s.ents()) if (e.type.equals("spiker") && Math.abs(e.x - f.x) < 14) n++; if (n < 5) { Foe k = new Foe("spiker", null); k.at(f.x, f.y + .8f, f.layer); k.left = dx < 0; k.vy = .2f; k.vx = k.left ? -.06f : .06f; k.quiet = 6; s.add(k); f.wait = 20; s.fx("throw", f.x, f.y + 1, f.layer); } }
            }
            case "crawler" -> { f.speed = f.lit2 ? .075f : f.big ? .016f : .022f; f.walkOn(s); if (f.lit2 && f.age % 30 == 0) s.fx("skid", f.x, f.y, f.layer); }
            case "stack" -> { f.h = f.hp * .9f; if (p != null && f.age % 90 == 0) f.left = dx < 0; f.walkOn(s); }
            case "snapper" -> {
                boolean walks = f.kindIs("walks"); if (walks) { if (Math.abs(dx) < 3 && Math.abs(dy) < 3) { f.phase = Math.min(30, f.phase + 1); f.vx = 0; if (p != null) f.left = dx < 0; } else { f.phase = Math.max(0, f.phase - 2); if (f.phase == 0) { if (Math.abs(f.x - f.homeX) > Math.max(2, q == null ? 3 : q.num("range"))) f.left = f.x > f.homeX; f.vx = (f.left ? -1 : 1) * .025f; } } f.vy = Math.max(-.3f, f.vy - .014f); f.step(s); if (f.wall != 0) f.left = f.wall > 0; f.h = 1.35f + f.phase / 30f * .8f; return; }
                if (p != null) f.left = dx < 0;
                if (f.kindIs("spits") && f.age % 110 == 60 && p != null && Math.abs(dx) < 12) { Shot b = new Shot("flare", null); boolean dn = f.down(); b.at(f.x + (f.left ? -.5f : .5f), f.y + (dn ? .1f : f.h - .5f), f.layer); double a = Math.atan2(p.y + p.h / 2 - b.y, p.x - b.x); b.vx = (float) Math.cos(a) * .075f; b.vy = (float) Math.sin(a) * .075f; s.add(b); f.wait = 20; s.fx("shoot", b.x, b.y, f.layer); } if (f.wait > 0) f.wait--;
            }
            case "squid" -> { int t = f.age % 80; if (t == 0 && p != null) { f.vx = Math.signum(dx) * .07f; f.vy = dy > -.5f ? .12f : .05f; } f.vx *= .965f; f.vy += (-.03f - f.vy) * .05f; float ny = f.y + f.vy; if (f.vy > 0 && !s.wet(f.layer, (int) Math.floor(f.x), (int) Math.floor(ny + 1.1f))) { ny = f.y; f.vy = 0; } if (!s.solid(f.layer, (int) Math.floor(f.x), (int) Math.floor(ny))) f.y = ny; if (!s.solid(f.layer, (int) Math.floor(f.x + Math.signum(f.vx) * .5f), (int) Math.floor(f.y + .4f))) f.x += f.vx; }
            case "leaper" -> { if (f.phase == 0) { f.y = f.homeY; if (f.wait > 0) f.wait--; else if (Math.abs(dx) < 9) { f.phase = 1; f.vy = q != null && q.num("power") > 0 ? q.num("power") : .4f; f.vx = q != null && q.get("face").equals("right") ? .055f : q != null && q.get("face").equals("up") ? 0 : dx > 0 ? .055f : -.055f; f.left = f.vx < 0; s.fx("splash", f.x, f.y, f.layer); } } else { f.vy -= .0085f; f.x += f.vx; f.y += f.vy; if (f.y < f.homeY - 1 && f.vy < 0) { f.phase = 0; f.wait = 70; f.x = f.homeX; f.y = f.homeY; } } }
            case "puffer" -> { if (p == null) return; f.vx += Math.max(-.0016f, Math.min(.0016f, dx * .0005f)); f.vx = Math.max(-.085f, Math.min(.085f, f.vx)); f.left = f.vx < 0; float nx = f.x + f.vx; if (s.solid(f.layer, (int) Math.floor(nx + Math.signum(f.vx) * f.hw), (int) Math.floor(f.y + .4f))) f.vx = 0; else f.x = nx; if (f.phase == 0 && Math.abs(dx) < 3.2f && dy > .5f && f.wait == 0) { f.phase = 1; f.vy = .2f; } if (f.phase == 1) { f.vy -= .01f; f.y += f.vy; if (f.y <= f.homeY) { f.y = f.homeY; f.phase = 0; f.wait = 90; s.fx("splash", f.x, f.y, f.layer); } } else { if (f.wait > 0) f.wait--; f.y = f.homeY + (float) Math.sin(f.age * .07f) * .15f; } }
            case "bones" -> { if (f.phase == 1) { f.vx = 0; f.vy = Math.max(-.3f, f.vy - .014f); f.step(s); if (--f.wait <= 0) f.phase = 0; } else f.walkOn(s); }
            case "mole" -> { if (f.phase == 0) { if (Math.abs(dx) < 5.5f && Math.abs(dy) < 6) { f.phase = 1; f.vy = .24f; f.left = dx < 0; s.fx("shatter", f.x, f.y + .5f, f.layer); } return; } if (p != null && f.grounded && f.age % 16 == 0) f.left = dx < 0; f.vx += ((f.left ? -.062f : .062f) - f.vx) * .06f; f.vy = Math.max(-.3f, f.vy - .013f); f.step(s); }
            case "ducker" -> { int t = f.age % 200; f.turn = t < 60 ? 0 : t < 75 ? (t - 60) / 15f : t < 165 ? 1 : Math.max(0, 1 - (t - 165) / 15f); if (p != null && t < 60) f.left = dx < 0; f.h = .3f + f.turn * .9f; if (t == 120 && Math.abs(dx) < 13) { Shot w = new Shot("wrench", null); w.at(f.x, f.y + 1, f.layer); w.vx = d * .1f; w.vy = .12f; s.add(w); f.wait = 14; s.fx("throw", f.x, f.y + 1, f.layer); } if (f.wait > 0) f.wait--; }
            case "zapper" -> { if (q != null && q.p.containsKey("points")) Gadget.follow(f, Math.max(.01f, q.num("speed"))); f.turn += .1f; }
            case "urchin" -> { float r = q == null ? 2 : q.num("range"); if (r > 0) f.y = f.homeY + (float) Math.sin(f.age * .02f) * r; f.turn += .02f; }
            case "blob" -> { int e = Math.max(20, q == null ? 90 : q.whole("every")); if (f.phase == 0) { f.y = f.homeY; if (++f.wait > e) { f.phase = 1; f.wait = 0; float top = q == null ? 6 : Math.max(2, q.num("range")); f.vy = (float) Math.sqrt(2 * .0095f * top); s.fx("splash", f.x, f.y, f.layer); } } else { f.vy -= .0095f; f.y += f.vy; if (f.y <= f.homeY) { f.phase = 0; f.y = f.homeY; } } }
            case "icicle" -> { if (!f.kindIs("falls")) return; if (f.phase == 0) { if (Math.abs(dx) < 1.8f && dy < 0) { f.phase = 1; f.wait = 0; s.fx("creak", f.x, f.y, f.layer); } } else if (++f.wait > 26) { f.vy = Math.max(-.36f, f.vy - .014f); f.step(s); if (f.grounded || f.y < -3) { s.fx("chips", f.x, f.y + .3f, f.layer); f.phase = 0; f.wait = 0; f.vy = 0; f.away = true; f.age = 2; f.at(f.homeX, f.homeY, f.layer); f.quiet = 200; } } if (f.quiet == 0) f.away = false; }
            case "roller" -> {
                if (f.age <= 2) { f.speed = q == null ? .06f : q.num("speed"); f.vx = d * f.speed; }
                if (f.kindIs("still") && f.phase == 0) { if (f.wall != 0 || s.ground(f.layer, f.x, f.y)) { boolean on = false; for (Player o : s.players) on |= o.hits(f); f.vx = 0; if (Math.abs(dx) > 6) return; } f.phase = 1; f.vx = d * .02f; }
                f.vx -= f.slope * .0042f; if (f.grounded && f.slope == 0 && Math.abs(f.vx) < f.speed) f.vx += Math.signum(f.vx == 0 ? d : f.vx) * .001f; f.vx = Math.max(-.2f, Math.min(.2f, f.vx)); f.vy = Math.max(-.34f, f.vy - .014f); float v = f.vx, fell = f.vy; boolean was = f.grounded; f.step(s); f.turn += f.vx / Math.max(.3f, f.hw); if (!was && f.grounded && fell < -.16f) { s.fx("slam", f.x, f.y, f.layer); s.shake = Math.max(s.shake, 5); }
                if (f.wall != 0) { boolean broke = false; for (int r = (int) Math.floor(f.y + .2f); r <= (int) Math.floor(f.y + f.h - .1f); r++) { int c = (int) Math.floor(f.x + f.wall * (f.hw + .2f)); Tile t = s.tile(f.layer, c, r); if (t == Tile.BRICK || t == Tile.CRACKED) { s.crush(f.layer, c, r); broke = true; } } f.vx = broke ? v : -v * .8f; f.left = f.vx < 0; }
                for (Ent e : s.ents()) if (e != f && e instanceof Foe o && !o.boss() && !o.fixed() && o.dying == 0 && o.hits(f)) o.die(s, Math.signum(f.vx)); if (f.y < -4) f.gone = true;
            }
            case "wizard" -> {
                int t = f.phase++; if (t == 0) { f.away = true; if (p != null) for (int k = 0; k < 12; k++) { float nx = p.x + (s.dice.nextFloat() - .5f) * 14; if (Math.abs(nx - p.x) < 2.5f) continue; int c = (int) Math.floor(nx), r = (int) Math.floor(p.y + 4); while (r > 0 && !(s.solid(f.layer, c, r - 1) && !s.solid(f.layer, c, r))) r--; if (r <= 0 || Math.abs(r - p.y) > 6) continue; f.at(c + .5f, r, f.layer); break; } }
                if (p != null) f.left = p.x < f.x; if (t == 40) { f.away = false; s.fx("puffsmoke", f.x, f.y + .6f, f.layer); } if (t == 100 && p != null) { Shot b = new Shot("zap", null); b.at(f.x + (f.left ? -.5f : .5f), f.y + .8f, f.layer); double a = Math.atan2(p.y + p.h / 2 - b.y, p.x - b.x); b.vx = (float) Math.cos(a) * .085f; b.vy = (float) Math.sin(a) * .085f; s.add(b); s.fx("shoot", b.x, b.y, f.layer); } if (t == 170) { f.away = true; s.fx("puffsmoke", f.x, f.y + .6f, f.layer); } if (t > 230) f.phase = 0;
            }
            case "crab" -> { f.vx = (float) Math.signum(Math.sin(f.age * .045f)) * .05f; if (p != null) f.left = dx < 0; if (f.age % 170 == 120 && Math.abs(dx) < 11) { Shot b = new Shot("pebble", null); b.at(f.x + (f.left ? -.7f : .7f), f.y + .2f, f.layer); b.vx = (f.left ? -1 : 1) * .1f; b.vy = .08f; s.add(b); f.wait = 16; s.fx("throw", b.x, b.y, f.layer); } if (f.wait > 0) f.wait--; float e = f.x + Math.signum(f.vx) * f.hw; if (f.grounded && !s.ground(f.layer, e, f.y)) f.vx = 0; f.vy = Math.max(-.3f, f.vy - .014f); f.step(s); }
            case "topper" -> { boolean see = p != null && Math.abs(dy) < 1.6f && Math.abs(dx) < 9; if (see && f.quiet == 0) f.vx += Math.signum(dx) * .004f; else f.vx *= .96f; f.vx = Math.max(-.13f, Math.min(.13f, f.vx)); f.left = f.vx < 0; float v = f.vx; f.vy = Math.max(-.3f, f.vy - .013f); f.step(s); if (f.wall != 0) f.vx = -v; f.turn += .3f; }
            case "slider" -> { f.vx = d * .092f; f.vy = Math.max(-.32f, f.vy - .014f); float v = f.vx; f.step(s); if (f.wall != 0) f.left = v > 0; if (f.age % 9 == 0 && f.grounded) s.fx("skim", f.x, f.y, f.layer); }
            case "rat" -> { f.speed = .062f; f.walkOn(s); if (f.grounded && f.age % 70 == 0 && s.dice.nextInt(3) == 0) f.vy = .13f; }
            case "masky" -> {
                String k = kind(f); switch (k) {
                    case "jumps" -> { f.vy = Math.max(-.3f, f.vy - .012f); f.vx = 0; f.step(s); if (f.grounded && f.age % 60 == 0) f.vy = .26f; if (p != null) f.left = dx < 0; }
                    case "sleeps" -> { f.vx = 0; f.vy = Math.max(-.3f, f.vy - .014f); f.step(s); }
                    case "throws" -> { f.vx = 0; f.vy = Math.max(-.3f, f.vy - .014f); f.step(s); if (p != null) f.left = dx < 0; if (f.age % 140 == 100 && Math.abs(dx) < 11) { Shot b = new Shot("prickle", null); b.at(f.x, f.y + 1, f.layer); b.vx = (f.left ? -1 : 1) * .075f; b.vy = .16f; s.add(b); f.wait = 16; s.fx("throw", b.x, b.y, f.layer); } if (f.wait > 0) f.wait--; }
                    case "floats", "bobs", "circles" -> { float r = Math.max(1, q == null ? 3 : q.num("range")), a = f.age * .025f; if (!k.equals("bobs")) f.x = f.homeX + (float) Math.sin(a) * r; if (!k.equals("floats")) f.y = f.homeY + (float) (k.equals("bobs") ? Math.sin(a) : Math.cos(a)) * r; f.left = Math.cos(a) < 0; }
                    default -> f.walkOn(s);
                }
            }
            case "peekring" -> { int n = Math.max(3, q == null ? 8 : q.whole("n")); float r0 = q == null ? 3 : q.num("range"), r1 = q == null ? 5 : Math.max(r0, q.num("size")), r = r0 + (r1 - r0) * (.5f + .5f * (float) Math.sin(f.age * .015f)); f.turn += q == null ? .01f : q.num("speed"); f.speed = r; for (Player o : s.players) if (o.live() && o.layer == f.layer) for (int i = 0; i < n; i++) { double a = f.turn + Math.PI * 2 * i / (n + (n > 5 ? 2 : 1)); if (Math.hypot(o.x - f.x - Math.cos(a) * r, o.y + o.h / 2 - f.y - .5f - Math.sin(a) * r) < .75f) { o.hurt(s); break; } } }
            case "flame" -> { f.vy = Math.max(-.3f, f.vy - .011f); if (f.grounded) { f.vx = 0; if (++f.wait > 50) { f.wait = 0; f.vy = .22f; f.vx = Math.signum(dx) * .05f; } } f.step(s); }
            case "cargo" -> { f.vy = Math.max(-.32f, f.vy - .015f); boolean ice = f.kindIs("ice"); if (f.grounded) f.vx *= ice ? .995f : .9f; float v = f.vx; boolean was = f.grounded; f.step(s); if (Math.abs(v) > .09f) { for (Ent e : s.ents()) if (e != f && e instanceof Foe o && o.dying == 0 && o.held == null && !o.type.equals("cargo") && !o.fixed() && o.hits(f)) { if (o.boss()) { if (o.stunned) o.harm(s, null); } else { s.score += 200; o.die(s, Math.signum(v)); } if (!ice) broken(s, f); return; } if (f.wall != 0 && f.quiet < 12) broken(s, f); } if (f.kindIs("pow") && !was && f.grounded && f.lit2) broken(s, f); if (f.y < -4) { f.at(f.homeX, f.homeY + 1, f.layer); f.vx = f.vy = 0; } }
            default -> { }
        }
    }
    static void broken(Sim s, Foe f) { String k = kind(f); if (k.equals("rotor") || k.equals("glow") || k.equals("spring") || k.equals("crate")) { f.vx = -f.vx * .3f; return; } f.gone = true; if (k.equals("pow")) s.boom(f.x, f.y + .5f, f.layer); else s.fx(k.equals("ice") ? "chips" : "shatter", f.x, f.y + .5f, f.layer); String in = f.from == null ? "" : f.from.get("in"); if (!in.isEmpty()) { Item i = new Item(in, null); i.at(f.x, f.y + .2f, f.layer); i.vy = .15f; s.add(i); } }

    /** Somebody jumped on one of them. True when that's taken care of. */
    static boolean stomped(Sim s, Foe f, Player p) {
        switch (f.type) {
            case "crawler" -> { f.lit2 = true; f.quiet = 20; return true; }
            case "bones" -> { if (p.pound && p.vy < -.3f && f.big) return false; f.phase = 1; f.wait = 330; f.quiet = 14; s.fx("chips", f.x, f.y + .5f, f.layer); return true; }
            case "windup" -> { if (!f.ball) { f.ball = true; f.vx = 0; f.wait = 420; } f.quiet = 14; return true; }
            default -> { return false; }
        }
    }
    /** Somebody ran into one. True when nothing else should happen. */
    static boolean met(Sim s, Foe f, Player p) {
        switch (f.type) {
            case "topper" -> { if (f.quiet == 0) { float d = Math.signum(p.x - f.x); if (d == 0) d = 1; p.vx = d * .27f; f.vx = -d * .1f; f.quiet = 20; s.fx("clang", (p.x + f.x) / 2, f.y + .5f, f.layer); } return true; }
            case "bones" -> { return f.phase == 1; }
            case "mole" -> { return f.phase == 0; }
            case "ducker" -> { return f.turn < .4f; }
            case "peekring" -> { return true; }
            case "cargo" -> { if (f.kindIs("spring") && p.vy < 0 && p.py > f.y + .5f) { p.vy = .5f; p.grounded = false; p.pound = false; f.quiet = 10; f.wait = 14; s.fx("spring", f.x, f.y + .5f, f.layer); } if (f.kindIs("pow") && p.pound) broken(s, f); return true; }
            default -> { return false; }
        }
    }
}
