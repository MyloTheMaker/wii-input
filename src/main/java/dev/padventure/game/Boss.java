package dev.padventure.game;

/** What the two bosses do. phase is the step they're at, wait how long it still takes. */
final class Boss {
    static void tick(Sim s, Foe f, Player p) {
        if (p == null || !s.fight(f)) return;
        if (f.homeX == 0) { f.homeX = f.x; f.homeY = f.y; f.wait = 70; }
        if (f.type.equals("surge")) surge(s, f, p); else unplug(s, f, p);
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
        boolean angry = f.hp <= 3;
        if (f.wait > 0) f.wait--;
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
    private Boss() {}
}
