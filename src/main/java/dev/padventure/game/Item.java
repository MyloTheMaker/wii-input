package dev.padventure.game;

/** Things to pick up. */
public final class Item extends Ent {
    /** coming out of a block: how much is left */
    public float rise;
    public boolean still, dropped;
    public Item(String type, Spawn from) { super(type, from); hw = .38f; h = .76f; still = from != null; if (type.equals("medal")) { hw = .6f; h = 1.2f; } }
    @Override protected void tick(Sim s) {
        age++;
        if (rise > 0) { float d = Math.min(rise, .045f); y += d; rise -= d; if (rise <= 0 && (type.equals("heart") || type.equals("life"))) vx = .055f * (left ? -1 : 1); if (rise <= 0 && type.equals("star")) { vx = .06f * (left ? -1 : 1); vy = .25f; } return; }
        if (type.equals("spark")) { vy -= .012f; x += vx; y += vy; if (vy < -.12f) gone = true; return; }
        if (type.equals("rain")) { y -= .09f; if (y < -2) gone = true; }
        if (dropped) { y -= .035f; if (age > 900) gone = true; }
        if (type.equals("rain")) for (Player p : s.players) if (p.badge == Badge.MAGNET && p.live() && p.layer == layer && Math.hypot(p.x - x, p.y - y) < 4) { x += (p.x - x) * .12f; y += (p.y - y) * .12f; }
        if (still || dropped || type.equals("rain")) return;
        vy = Math.max(-.3f, vy - .014f);
        int dir = left ? -1 : 1;
        if (type.equals("heart") || type.equals("life") || type.equals("star")) vx = Math.abs(vx) * dir;
        float want = vx;
        step(s);
        if (wall != 0) { left = wall > 0; vx = -want; }
        if (grounded && type.equals("star")) vy = .25f;
        if (y < -3) gone = true;
    }
    @Override protected void touch(Sim s, Player p) {
        if (rise > .3f || type.equals("spark") || gone) return;
        if (type.equals("key") && still && age < 0) return;
        gone = true;
        switch (type) {
            case "rain" -> s.coin(p, x, y + .4f);
            case "medal" -> { int n = from == null ? 1 : Math.max(1, Math.min(3, from.whole("n"))); s.medals |= 1 << (n - 1); s.fx("medal", x, y + .6f, layer); s.score += 1000; }
            case "key" -> { s.keys++; s.fx("key", x, y + .4f, layer); }
            case "life" -> { s.lives++; s.fx("life", x, y + .6f, layer); }
            case "seed" -> s.odd(from == null ? "moon" : from.get("effect"));
            default -> p.take(s, type);
        }
    }
}
