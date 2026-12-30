package dev.padventure.game;

/** What the two bosses do. phase is the step they're at, wait how long it still takes. */
final class Boss {
    static void tick(Sim s, Foe f, Player p) {
        if (p == null || !s.fight(f)) return;
        if (f.homeX == 0) { f.homeX = f.x; f.homeY = f.y; f.wait = 70; }
        switch (f.type) { case "surge" -> surge(s, f, p); case "driller" -> driller(s, f, p); case "clog" -> clog(s, f, p); case "frostbyte" -> frostbyte(s, f, p); case "gearhead" -> gearhead(s, f, p); case "blackout" -> blackout(s, f, p); case "gust" -> gust(s, f, p); default -> unplug(s, f, p); }
    }
    private static void fall(Sim s, Foe f, float g) { f.vy = Math.max(-.45f, f.vy - g); f.step(s); }

    /** Runs at you, crackling. Runs into the wall, and sits there. */
    private static void surge(Sim s, Foe f, Player p) {
        float hard = 1 + (3 - f.hp) * .22f;
        if (f.wait > 0) f.wait--;
        switch (f.phase) {
            case 0 -> { f.awake = false; f.stunned = false; f.vx = 0; f.left = p.x < f.x; fall(s, f, .014f); if (f.wait == 0) { f.phase = f.hp < 3 && s.dice.nextInt(3) == 0 ? 3 : 1; f.wait = (int) (50 / hard); s.fx("charge", f.x, f.y + 1, f.layer); } }
            case 1 -> { f.awake = true; f.vx = 0; fall(s, f, .014f); if (f.wait == 0) { f.phase = 2; f.left = p.x < f.x; } }
            case 2 -> { f.vx = (f.left ? -1 : 1) * .15f * hard; fall(s, f, .014f); if (s.time % 6 == 0) s.fx("spark", f.x, f.y, f.layer); if (f.wall != 0) { f.phase = 5; f.wait = 130; f.stunned = true; f.awake = false; f.vx = -f.wall * .05f; f.vy = .16f; s.shake = 12; s.fx("slam", f.x, f.y, f.layer); } }
            case 3 -> { f.vy = .36f; f.vx = Math.max(-.12f, Math.min(.12f, (p.x - f.x) / 55)); f.awake = true; f.phase = 4; fall(s, f, 0); }
            case 4 -> { float v = f.vx; fall(s, f, .013f); if (!f.grounded) f.vx = v; if (f.grounded) { f.phase = 0; f.wait = 60; s.shake = 10; s.fx("slam", f.x, f.y, f.layer); for (int d = -1; d <= 1; d += 2) wave(s, f, d); } }
            default -> { f.vx *= f.grounded ? .8f : 1; fall(s, f, .014f); if (f.wait == 0) { f.phase = 0; f.wait = 30; } }
        }
        if (f.y < -2) { f.at(f.homeX, f.homeY + 3, f.layer); f.vy = 0; }
    }
    private static void wave(Sim s, Foe f, int d) { Shot w = new Shot("wave", null); w.at(f.x + d * f.hw, f.y + .1f, f.layer); w.vx = d * .11f; w.left = d < 0; w.grounded = true; s.add(w); }

    /** Jumps above you and slams down: his prongs get stuck in the floor. Later he throws sparks and bombs, and hides one layer back. */
    private static void unplug(Sim s, Foe f, Player p) {
        boolean angry = f.hp <= 4;
        if (f.hp == 3 && !f.did) { f.did = true; s.odd("moon"); } // he pulls the plug on gravity, too
        if (f.wait > 0) f.wait--;
        f.drop = true; // too heavy for planks: he always ends up on the floor, where you can get at him
        switch (f.phase) {
            case 0 -> { f.stunned = false; f.awake = true; f.vx = 0; f.left = p.x < f.x; fall(s, f, .014f);
                if (f.wait == 0) { f.turn++; int k = (int) f.turn % (angry ? 4 : 3); if (k == 0) { f.phase = 4; f.wait = 100; } else if (k == 3) { f.phase = 6; f.wait = 60; } else { f.phase = 1; f.wait = 34; } s.fx("charge", f.x, f.y + 2, f.layer); } }
            case 1 -> { fall(s, f, .014f); if (f.wait == 0) { f.phase = 2; f.vy = .52f; s.fx("jump3", f.x, f.y, f.layer); } }
            case 2 -> { f.vx = Math.max(-.2f, Math.min(.2f, (p.x - f.x) * .06f)); f.vy -= .0125f; float v = f.vx; f.step(s); if (f.wall == 0) f.vx = v; if (f.vy < .02f) { f.phase = 3; f.wait = angry ? 16 : 26; f.vx = 0; f.vy = 0; } }
            case 3 -> { if (f.wait > 0) return; f.vx = 0; fall(s, f, .035f); if (f.grounded) { f.phase = 5; f.wait = angry ? 130 : 170; f.stunned = true; f.awake = false; s.shake = 20; s.fx("slam", f.x, f.y, f.layer); wave(s, f, -1); wave(s, f, 1); } if (f.y < -2) { f.at(f.homeX, f.homeY + 4, f.layer); f.vy = 0; f.phase = 0; } }
            case 4 -> { f.vx = 0; fall(s, f, .014f); if (f.wait % (angry ? 25 : 34) == 10) { Shot z = new Shot("zap", null); float d = (float) Math.hypot(p.x - f.x, p.y - f.y - 1.4f); z.at(f.x, f.y + 1.6f, f.layer); z.vx = (p.x - f.x) / d * .095f; z.vy = (p.y + .4f - f.y - 1.6f) / d * .095f; s.add(z); s.fx("zap", z.x, z.y, f.layer); } if (f.wait == 0) { f.phase = 0; f.wait = 30; } }
            case 5 -> { f.vx = 0; fall(s, f, .02f); if (f.wait == 0) { f.stunned = false; f.phase = 0; f.wait = 40; } }
            default -> { f.vx = 0; fall(s, f, .014f); if (f.wait == 30) for (int d = -1; d <= 1; d += 2) { Foe b = new Foe("fizz", null); b.at(f.x + d * 2, f.y + 3, f.layer); b.left = d < 0; b.vy = .1f; s.add(b); } if (f.wait == 0) { f.phase = 0; f.wait = 50; } }
        }
    }
    private static float hard(Foe f) { return 1 + (f.most - f.hp) * .14f; }
    private static Shot zap(Sim s, Foe f, Player p, float up, float v) { Shot z = new Shot("zap", null); float d = (float) Math.max(.1, Math.hypot(p.x - f.x, p.y + .4f - f.y - up)); z.at(f.x, f.y + up, f.layer); z.vx = (p.x - f.x) / d * v; z.vy = (p.y + .4f - f.y - up) / d * v; s.add(z); s.fx("zap", z.x, z.y, f.layer); return z; }

    /** Goes under, follows your steps, and bursts out. Then his drill is stuck in the air for a while. turn: how far down he is. */
    private static void driller(Sim s, Foe f, Player p) {
        if (f.wait > 0) f.wait--;
        switch (f.phase) {
            case 0 -> { f.stunned = false; f.awake = true; f.left = p.x < f.x; f.y = f.homeY; if (f.wait == 0) { f.phase = 1; f.wait = 40; s.fx("charge", f.x, f.y, f.layer); } }
            case 1 -> { f.y -= .07f; if (s.time % 5 == 0) s.fx("skid", f.x, f.homeY, f.layer); if (f.wait == 0) { f.away = true; f.phase = 2; f.wait = (int) (130 / hard(f)); } }
            case 2 -> { f.y = f.homeY - 2.8f; float d = p.x - f.x; f.x += Math.max(-.085f, Math.min(.085f, d * .05f)) * hard(f); f.x = Math.max(f.homeX - 13, Math.min(f.homeX + 13, f.x)); if (s.time % 4 == 0) s.fx("skid", f.x, f.homeY, f.layer); if (f.wait == 0) { f.phase = 3; f.wait = 30; } }
            case 3 -> { if (s.time % 3 == 0) s.fx("land", f.x + (s.time % 2 - .5f), f.homeY, f.layer); if (f.wait == 0) { f.phase = 4; f.away = false; f.y = f.homeY - 1.5f; f.vy = .4f; s.shake = 10; s.fx("shatter", f.x, f.homeY, f.layer); } }
            case 4 -> { f.y += f.vy; f.vy -= .017f; if (f.vy < 0 && f.y <= f.homeY) { f.y = f.homeY; f.vy = 0; f.phase = 5; f.wait = 140; f.stunned = true; f.awake = false; s.fx("slam", f.x, f.y, f.layer); } }
            default -> { if (f.wait == 0) { f.phase = 0; f.wait = 30; } }
        }
    }
    /** Lives in water. Lines up with you and charges; blows bubbles that sting. */
    private static void clog(Sim s, Foe f, Player p) {
        if (f.wait > 0) f.wait--;
        boolean front = s.solid(f.layer, (int) Math.floor(f.x + (f.left ? -1 : 1) * (f.hw + .15f)), (int) Math.floor(f.y + 1));
        switch (f.phase) {
            case 0 -> { f.stunned = false; f.awake = true; f.left = p.x < f.x; f.y += Math.max(-.045f, Math.min(.045f, (p.y - .4f - f.y) * .04f)); f.x += Math.max(-.02f, Math.min(.02f, (f.homeX - f.x) * .02f)); low(s, f); if (f.wait == 0) { f.phase = ++f.quiet % 3 == 2 ? 3 : 1; f.wait = f.phase == 3 ? 80 : 40; s.fx("charge", f.x, f.y + 1, f.layer); } }
            case 1 -> { f.x += f.left ? .012f : -.012f; if (f.wait == 0) { f.phase = 2; f.wait = 240; } }
            case 2 -> { f.x += (f.left ? -.15f : .15f) * hard(f); if (s.time % 5 == 0) s.fx("swim", f.x, f.y + 1, f.layer); if (front || f.wait == 0) { f.phase = 5; f.wait = 150; f.stunned = true; f.awake = false; s.shake = 12; s.fx("slam", f.x, f.y, f.layer); } }
            case 3 -> { if (f.wait % 26 == 5) zap(s, f, p, 1, .07f); if (f.wait == 0) { f.phase = 0; f.wait = 40; } }
            default -> { f.y -= .025f; low(s, f); if (f.wait == 0) { f.phase = 0; f.wait = 50; } }
        }
        f.quiet = f.quiet % 300;
    }
    private static void low(Sim s, Foe f) { int r = (int) Math.floor(f.y); if (s.solid(f.layer, (int) Math.floor(f.x), r)) f.y = r + 1; if (!s.wet(f.layer, (int) Math.floor(f.x), (int) Math.floor(f.y + f.h))) f.y -= .06f; }
    /** Curls up and rolls from wall to wall. Every bounce shakes something loose. */
    private static void frostbyte(Sim s, Foe f, Player p) {
        if (f.wait > 0) f.wait--;
        switch (f.phase) {
            case 0 -> { f.ball = f.stunned = false; f.awake = true; f.vx = 0; f.left = p.x < f.x; fall(s, f, .014f); if (f.wait == 0) { f.phase = 1; f.wait = 45; s.fx("charge", f.x, f.y + 1, f.layer); } }
            case 1 -> { fall(s, f, .014f); if (f.wait == 0) { f.phase = 2; f.ball = true; f.left = p.x < f.x; f.age = 0; f.wait = 600; } }
            case 2 -> {
                f.vx = (f.left ? -.135f : .135f) * hard(f); f.turn += f.vx; if (f.grounded && f.hp <= 2) f.vy = .24f; fall(s, f, .014f);
                if (f.wall != 0) { f.left = f.wall > 0; s.shake = 12; s.fx("slam", f.x, f.y, f.layer); f.spinBy++; for (int i = -1; i <= 1; i++) { Shot c = new Shot("icicle", null); c.at(p.x + i * 3.2f, f.homeY + 8, f.layer); s.add(c); } if (f.spinBy >= 3 || f.wait == 0) { f.spinBy = 0; f.phase = 5; f.wait = 150; f.ball = false; f.stunned = true; f.awake = false; f.vx = -f.wall * .05f; f.vy = .15f; } }
            }
            default -> { f.vx *= f.grounded ? .8f : 1; fall(s, f, .014f); if (f.wait == 0) { f.phase = 0; f.wait = 30; } }
        }
    }
    /** Walks at you with a saw blade on his head, and keeps throwing Fizzlers. They work on him just as well. */
    private static void gearhead(Sim s, Foe f, Player p) {
        if (f.wait > 0) f.wait--;
        f.awake = true; f.left = p.x < f.x; f.turn += .2f;
        float d = Math.abs(p.x - f.x); f.vx = f.flash > 40 ? 0 : (f.left ? -.024f : .024f) * hard(f) * (d < 1.5f ? .3f : 1);
        fall(s, f, .014f);
        if (f.wait == 0) {
            int n = 0; for (Ent e : s.ents()) if (e instanceof Foe q && q.type.equals("fizz") && q.dying == 0) n++;
            if (n < 2) { Foe b = new Foe("fizz", null); b.at(f.x + (f.left ? -1.6f : 1.6f), f.y + 2, f.layer); b.left = f.left; b.vy = .2f; s.add(b); s.fx("throw", b.x, b.y, f.layer); f.phase = 1; }
            f.wait = (int) (150 / hard(f));
        } else if (f.wait < 120) f.phase = 0;
        if (f.hp <= 2 && s.time % 190 == 0 && f.grounded) { f.vy = .3f; f.y += .02f; f.grounded = false; }
    }
    /** Appears where she likes, shoots until her bulb burns out, and has to come down to change it. */
    private static void blackout(Sim s, Foe f, Player p) {
        if (f.wait > 0) f.wait--;
        switch (f.phase) {
            case 0 -> { f.away = true; f.stunned = false; f.awake = false; if (f.wait == 0) { float x = p.x + (s.dice.nextBoolean() ? 5 : -5); if (Math.abs(x - f.homeX) > 9) x = p.x - (x - p.x); f.x = f.px = Math.max(f.homeX - 11, Math.min(f.homeX + 11, x)); f.y = f.py = f.homeY + 3.4f; f.phase = 1; f.wait = 44; s.fx("hop", f.x, f.y + 1, f.layer); } }
            case 1 -> { f.left = p.x < f.x; if (f.wait < 22) f.away = false; if (f.wait == 0) { f.awake = true; f.phase = 2; f.wait = (int) (100 / hard(f)); } }
            case 2 -> { f.left = p.x < f.x; f.y = f.homeY + 3.4f + (float) Math.sin(s.time * .08f) * .3f; if (f.wait % (f.hp <= 2 ? 22 : 32) == 12) zap(s, f, p, 1.8f, .085f); if (f.wait == 0) { f.phase = 3; f.awake = false; f.vy = 0; s.fx("pop", f.x, f.y + 2, f.layer); } }
            case 3 -> { f.vx = 0; f.stunned = true; fall(s, f, .012f); if (f.grounded) { f.phase = 4; f.wait = 125; s.fx("land", f.x, f.y, f.layer); } }
            default -> { f.vx = 0; fall(s, f, .012f); if (f.wait == 0) { f.phase = 0; f.wait = 50; s.fx("puffsmoke", f.x, f.y + 1, f.layer); } }
        }
        if (f.flash == 88) { f.phase = 0; f.wait = 60; s.fx("puffsmoke", f.x, f.y + 1, f.layer); }
    }
    /** Hangs in the air and blows, then dives. */
    private static void gust(Sim s, Foe f, Player p) {
        if (f.wait > 0) f.wait--;
        float top = f.homeY + 5;
        switch (f.phase) {
            case 0 -> { f.stunned = false; f.awake = true; f.vy = 0; f.y += Math.max(-.08f, Math.min(.08f, (top - f.y) * .06f)); f.x += Math.max(-.05f, Math.min(.05f, (f.homeX + (f.left ? 7 : -7) - f.x) * .03f)); if (f.wait == 0 && Math.abs(f.y - top) < .5f) { f.phase = 1; f.wait = 130; s.fx("whoosh", f.x, f.y, f.layer); } }
            case 1 -> { f.left = p.x < f.x; f.y = top + (float) Math.sin(s.time * .07f) * .4f; int d = f.left ? -1 : 1; for (Player q : s.players) if (q.live() && q.layer == f.layer && !q.crouch) q.vx += d * .0028f * hard(f); if (s.time % 6 == 0) s.fx("skid", f.x + d * (2 + s.time % 40 * .15f), f.y - s.time % 40 * .1f, f.layer); if (f.wait == 0) { f.phase = 2; f.wait = 30; s.fx("charge", f.x, f.y, f.layer); } }
            case 2 -> { f.y += .02f; if (f.wait == 0) { f.phase = 3; f.wait = 300; f.vx = Math.max(-.2f, Math.min(.2f, (p.x - f.x) / 38)); f.vy = -.12f; s.fx("screech", f.x, f.y, f.layer); } }
            case 3 -> { float v = f.vx; fall(s, f, .0035f); if (f.wall != 0) v = -v; f.vx = v; if (f.grounded || f.wait == 0) { f.phase = 5; f.wait = 140; f.stunned = true; f.awake = false; s.shake = 10; s.fx("slam", f.x, f.y, f.layer); } }
            default -> { f.vx *= .9f; fall(s, f, .014f); if (f.wait == 0) { f.phase = 0; f.wait = 50; f.left = !f.left; } }
        }
    }
    private Boss() {}
}
