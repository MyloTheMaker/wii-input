package dev.padventure.game;

/** Things that fly: thrown by players and by enemies. */
public final class Shot extends Ent {
    public final int owner;
    public Shot(String type, Player by) { super(type, null); owner = by == null ? -1 : by.slot; hw = .2f; h = .4f; if (type.equals("bolt")) { hw = .45f; h = .7f; } if (type.equals("blast")) { hw = 1.7f; h = 3.4f; } if (type.equals("wave")) { hw = .4f; h = .8f; } if (type.equals("ball")) { hw = .36f; h = .72f; } }
    private static boolean bad(String t) { return t.equals("bolt") || t.equals("wrench") || t.equals("wave") || t.equals("zap") || t.equals("icicle") || t.equals("blast") || t.equals("flare") || t.equals("pebble") || t.equals("prickle") || t.equals("boomer") || t.equals("spark") || t.equals("snow") || t.equals("ball"); }
    @Override protected void tick(Sim s) {
        age++;
        switch (type) {
            case "ember", "frost" -> {
                vy = Math.max(-.22f, vy - .016f); step(s);
                if (grounded) vy = .15f;
                if (wall != 0 || age > 150 || y < -2) { gone = true; s.fx(type.equals("ember") ? "puffsmoke" : "chips", x, y + .2f, layer); return; }
                for (Ent e : s.ents()) if (e instanceof Foe f && !f.gone && f.hits(this) && f.held == null) { if (f.type.equals("peeker")) continue; gone = true; if (type.equals("ember")) f.burn(s, this); else f.freeze(s); return; }
            }
            case "hammer" -> { vy = Math.max(-.4f, vy - .013f); x += vx; y += vy; if (y < -3 || age > 240) gone = true; for (Ent e : s.ents()) if (e instanceof Foe f && !f.gone && f.dying == 0 && f.held == null && f.hits(this)) { gone = true; if (f.boss()) f.burn(s, this); else if (f.type.matches("wheel|saw|blaster")) s.fx("chips", x, y, layer); else { s.score += 200; f.die(s, Math.signum(vx)); } return; } }
            case "bomb" -> {
                vy = Math.max(-.3f, vy - .014f); step(s);
                if (grounded) vx *= .93f;
                if (age > 75 || wall != 0 && age > 75) { gone = true; s.blast(x, y + .2f, layer, true); }
            }
            case "blast" -> { if (age > 12) gone = true; }
            case "bolt" -> { x += vx; if (s.solid(layer, (int) Math.floor(x + Math.signum(vx) * hw), (int) Math.floor(y + .4f)) && age > 20) { gone = true; s.fx("puffsmoke", x, y + .3f, layer); } if (age > 400) gone = true; }
            case "wrench" -> { vy -= .012f; x += vx; y += vy; if (y < -3) gone = true; }
            case "flare" -> { x += vx; y += vy; if (age > 260) gone = true; }
            case "pebble", "prickle" -> { vy = Math.max(-.3f, vy - .012f); float v = vx; step(s); if (grounded && type.equals("pebble") && age < 200) vy = .1f; if (wall != 0 || age > 260 || y < -3) { gone = true; s.fx("chips", x, y + .2f, layer); } else vx = v; }
            case "spark", "snow" -> { vy = Math.max(-.2f, vy - .011f); float v = vx; step(s); if (grounded) vy = type.equals("spark") ? .14f : .11f; if (wall != 0 || age > 200 || y < -3) { gone = true; s.fx(type.equals("spark") ? "puffsmoke" : "chips", x, y + .2f, layer); } else vx = v; }
            case "boomer" -> { float k = left ? -1 : 1, t = age / 60f; vx = k * .14f * (float) Math.cos(Math.min(Math.PI, t * Math.PI / 1.3)); vy = age < 78 ? .012f * (float) Math.sin(t * 4) - .004f : 0; x += vx; y += vy; if (age > 240) gone = true; }
            case "ball" -> { vy = Math.max(-.32f, vy - .009f); float v = vx, fall = vy; step(s); if (grounded && fall < -.1f && age < 400) vy = -fall * .45f; if (wall != 0 || age > 520 || y < -4) { gone = true; s.fx("chips", x, y + h / 2, layer); s.fx("puffsmoke", x, y + h / 2, layer); } else vx = v; }
            case "wave" -> { vy = -.1f; step(s); if (wall != 0 || age > 140 || !grounded && age > 10) gone = true; }
            case "icicle" -> { if (age > 24) { vy = Math.max(-.34f, vy - .013f); step(s); if (grounded || y < -3) { gone = true; s.fx("chips", x, y + .2f, layer); } } }
            case "zap" -> { x += vx; y += vy; if (age > 240) gone = true; }
            default -> { }
        }
    }
    @Override protected boolean always() { return true; }
    @Override protected void touch(Sim s, Player p) {
        if (!bad(type)) return;
        if (p.mighty()) { if (!type.equals("blast")) gone = true; return; }
        if (type.equals("bolt") && p.vy < 0 && p.py > y + h * .4f && !p.swim) { gone = true; p.vy = p.in.has(Ctl.JUMP) ? .33f : .2f; s.fx("stomp", x, y + .4f, layer); s.score += 100; return; }
        if (type.equals("wave") && !p.grounded) return;
        if (type.equals("ball") && p.vy < 0 && p.py > y + h * .55f && !p.swim) { gone = true; p.vy = p.in.has(Ctl.JUMP) ? .33f : .2f; s.fx("stomp", x, y + .4f, layer); s.score += 100; return; }
        p.hurt(s);
    }
}
