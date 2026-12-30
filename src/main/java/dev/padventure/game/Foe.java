package dev.padventure.game;

/** Everybody who's in the way. */
public class Foe extends Ent {
    public boolean wings, lit, ball, big, stunned, awake;
    public Player held;
    public int quiet, frozen, dying, flat, hp = 1, wait, phase, flash, kickedBy = -1;
    public float turn, homeX, homeY, speed = .028f;
    /** which way it was hit */
    public float spinBy;

    public Foe(String type, Spawn f) {
        super(type, f);
        Thing t = Thing.of(type);
        hw = t.w / 2 - .06f; h = t.h - .04f;
        wings = f != null && f.is("wings"); big = f != null && f.is("big");
        left = f == null || !f.get("face").equals("right");
        if (big) { hw *= 2; h *= 2; hp = 3; speed = .02f; }
        if (boss()) hp = most = BOSSES.get(type);
        if (type.equals("roly")) speed = .032f;
        if (type.equals("fizz")) speed = .024f;
        if (type.equals("saw") || type.equals("wheel")) hp = 99;
        More.made(this);
    }
    /** the bosses, and how often they have to be hit */
    public static final java.util.Map<String, Integer> BOSSES = java.util.Map.of("surge", 3, "driller", 4, "clog", 4, "frostbyte", 4, "gearhead", 4, "blackout", 5, "gust", 5, "unplug", 7);
    public int most;
    /** under the ground, or not there at all: can't touch and can't be touched */
    public boolean away;
    /** a trick that only happens once a fight */
    boolean did;
    /** angry, or thrown */
    public boolean lit2;
    boolean kindIs(String k) { return from != null && from.get("kind").equals(k); }
    boolean down() { return from != null && from.get("dir").equals("down"); }
    void walkOn(Sim s) { walk(s); }
    public boolean boss() { return BOSSES.containsKey(type); }
    private boolean soft() { return !type.matches("spiker|eel|peeker|pounder|wheel|saw|nibbler") && !More.SHARP.contains(type) && !boss(); }
    boolean fixed() { return type.matches("pounder|wheel|saw|blaster") || More.FIXED.contains(type); }
    public boolean canHold() { return !boss() && held == null && dying == 0 && flat == 0 && (type.equals("cargo") && !(kindIs("ice") && hw > .8f) || ball && Math.abs(vx) < .02f || lit || frozen > 0 && !big); }
    @Override public boolean stand() { return (frozen > 0 || type.equals("cargo") && !kindIs("spring")) && held == null || type.equals("pounder"); }
    @Override public boolean full() { return type.equals("cargo") && held == null && !kindIs("spring") && Math.abs(vx) < .05f; }
    @Override protected Body carrier() { return held; }
    /** what a mimic gets out of it */
    public String gift() { return switch (type) { case "fizz" -> "bomb"; case "bat" -> "wing"; case "spiker", "roly" -> "drill"; case "tosser", "eel" -> "fire"; case "nibbler", "peeker" -> "ice"; case "stump" -> wings ? "wing" : null; case "blob", "flame", "snapper" -> "fire"; case "squid", "slider", "icicle" -> "ice"; case "crab", "bones" -> "hammer"; case "thrower" -> "wing"; default -> null; }; }

    public void die(Sim s, float dir) {
        if (dying > 0 || flat > 0) return;
        if (held != null) { held.holds = null; held = null; }
        dying = 1; vx = dir * .06f; vy = .2f; spinBy = dir; frozen = 0;
        s.fx("knock", x, y + h / 2, layer);
        s.beaten++;
    }
    void burn(Sim s, Shot by) { if (type.equals("fizz") && !lit) { fuse(s); return; } if (type.equals("stack") && hp > 1) { hp--; flash = 10; y += .02f; s.fx("chips", by.x, by.y, layer); return; } if (type.equals("cargo") && !kindIs("ice") || type.equals("flame") || fixed() || type.equals("peeker")) { s.fx("chips", by.x, by.y, layer); return; } if (boss()) { flash = 10; phase++; if (phase % 6 == 0) harm(s, null); return; } if (--hp > 0) { flash = 10; return; } s.score += 200; die(s, Math.signum(by.vx)); }
    void freeze(Sim s) { if (type.equals("flame") || type.equals("blob")) { gone = true; s.fx("puffsmoke", x, y + .4f, layer); return; } if (type.equals("cargo") || fixed() || boss() || type.equals("peeker") || frozen > 0) return; frozen = 480; vx = 0; vy = 0; lit = false; s.fx("freeze", x, y + h / 2, layer); }
    private void fuse(Sim s) { lit = true; wait = 230; vx = 0; hw = .36f; s.fx("fuse", x, y + .5f, layer); }
    void kick(Sim s, Player p, int d) {
        quiet = 14; kickedBy = p.slot; left = d < 0; wait = Math.max(wait, 200);
        boolean up = p.in.has(Ctl.UP); if (type.equals("cargo")) lit2 = true;
        if (frozen > 0) { vx = d * .2f; vy = .06f; } else if (up) { vx = d * .05f; vy = .42f; } else { vx = d * (ball ? .215f : .19f); vy = lit ? .16f : .03f; }
        s.fx("kick", x, y + .4f, layer);
    }
    private void squash(Sim s, Player p) {
        p.combo++;
        s.score += Math.min(8000, 100 << Math.min(6, p.combo - 1));
        if (p.combo >= 8) { s.lives++; s.fx("life", x, y + h, layer); }
        s.fx("stomp", x, y + h, layer);
        if (wings) { wings = false; vy = 0; return; }
        if (More.stomped(s, this, p)) return;
        if (--hp > 0) { flash = 14; return; }
        switch (type) {
            case "stump" -> { flat = 1; vx = 0; s.beaten++; }
            case "roly" -> { if (ball && Math.abs(vx) < .02f) kick(s, p, p.x < x ? 1 : -1); else { vx = 0; ball = true; hp = 1; wait = 520; } hp = 1; }
            case "fizz" -> { hp = 1; if (!lit) fuse(s); }
            default -> die(s, p.x < x ? 1 : -1);
        }
        quiet = 12;
    }

    @Override protected void tick(Sim s) {
        age++;
        if (quiet > 0) quiet--; if (flash > 0) flash--;
        if (dying > 0) { dying++; if (boss() && dying == 110 && s.done == null) s.finish("normal", -1); vy -= .014f; x += vx; y += vy; if (dying > 120) gone = true; return; }
        if (flat > 0) { if (++flat > 30) gone = true; vy = Math.max(-.3f, vy - .016f); step(s); return; }
        if (held != null) {
            if (!held.live() || held.layer != layer) { held.holds = null; held = null; return; }
            x = held.x + (held.left ? -1 : 1) * (held.hw + hw * .5f + .06f); y = held.y + (held.small() ? .16f : .5f); vx = vy = 0; left = held.left; grounded = false;
            if (lit && --wait <= 0) { held.holds = null; held = null; gone = true; s.blast(x, y + .4f, layer, true); }
            return;
        }
        if (frozen > 0) {
            if (--frozen == 0) s.fx("chips", x, y + h / 2, layer);
            vy = Math.max(-.3f, vy - .014f); vx *= grounded ? .985f : 1; step(s);
            if (Math.abs(vx) > .08f) ram(s);
            if (wall != 0 && Math.abs(vx) < .01f && quiet > 0) { gone = true; s.fx("chips", x, y + h / 2, layer); }
            if (y < -3) gone = true;
            return;
        }
        Player p = s.near(this);
        switch (type) {
            case "stump", "spiker", "roly", "fizz", "windup" -> walk(s);
            case "eel" -> eel(s, p);
            case "peeker" -> {
                if (p == null) return;
                boolean seen = p.left == p.x > x && Math.abs(p.x - x) > .1f;
                awake = !seen;
                float d = (float) Math.max(.01, Math.hypot(p.x - x, p.y + p.h / 2 - y - h / 2)), v = seen ? 0 : big ? .022f : .034f;
                if (d < 16) { vx += ((p.x - x) / d * v - vx) * .06f; vy += ((p.y + p.h / 2 - y - h / 2) / d * v - vy) * .06f; x += vx; y += vy; }
                left = p.x < x;
            }
            case "nibbler" -> {
                if (age == 1) { homeX = x; homeY = y; }
                float r = Math.max(1, from == null ? 4 : from.num("range"));
                vx = left ? -.035f : .035f;
                if (p != null && Math.abs(p.x - x) < 5 && p.swim) homeY += Math.signum(p.y - homeY) * .012f;
                x += vx; y = homeY + (float) Math.sin(age * .05f) * .25f;
                boolean out = !s.wet(layer, (int) Math.floor(x + (left ? -.6f : .6f)), (int) Math.floor(y + .3f));
                if (Math.abs(x - homeX) > r && (x < homeX) == left || out) left = !left;
            }
            case "tosser" -> {
                if (p != null) left = p.x < x;
                vy = Math.max(-.3f, vy - .012f); step(s);
                if (age % 150 == 90 && grounded) vy = .23f;
                if (age % 70 == 0 && p != null && Math.abs(p.x - x) < 11) { Shot w = new Shot("wrench", null); w.at(x, y + 1, layer); w.vx = (left ? -1 : 1) * Math.min(.13f, .03f + Math.abs(p.x - x) * .012f); w.vy = .23f; s.add(w); wait = 14; s.fx("throw", x, y + 1, layer); }
                if (wait > 0) wait--;
            }
            case "bat" -> {
                if (phase == 0) { if (p != null && Math.abs(p.x - x) < 5.5f && p.y < y + 1) { phase = 1; left = p.x < x; vy = -.13f; s.fx("screech", x, y, layer); } }
                else { vx = left ? -.075f : .075f; if (p != null && y < p.y + .8f || phase == 2) { phase = 2; vy += (.012f - vy) * .08f; } x += vx; y += vy + (float) Math.sin(age * .12f) * .02f; if (y < -3 || x < -3 || x > s.here().w + 3) gone = true; }
            }
            case "blaster" -> { int e = Math.max(40, from == null ? 150 : from.whole("every")); if (p != null) { if (age % e == 0 && Math.abs(p.x - x) > 2.2f && Math.abs(p.x - x) < 18) { Shot b = new Shot("bolt", null); b.left = left; b.at(x + (left ? -.4f : .4f), y + .12f, layer); b.vx = left ? -.085f : .085f; s.add(b); wait = 12; s.fx("shoot", x + (left ? -.6f : .6f), y + .5f, layer); } } if (wait > 0) wait--; }
            case "pounder" -> {
                if (age == 1) homeY = y;
                if (phase == 0) { awake = p != null && Math.abs(p.x - x) < 4; if (p != null && Math.abs(p.x - x) < 2.1f && p.y < y) { phase = 1; vy = 0; } }
                else if (phase == 1) { vy = Math.max(-.42f, vy - .02f); step(s); if (grounded) { phase = 2; wait = 55; s.shake = 8; s.fx("slam", x, y, layer); } if (y < -6) gone = true; }
                else if (wait > 0) wait--; else { y += .035f; if (y >= homeY) { y = homeY; phase = 0; } }
            }
            case "wheel" -> {
                turn += from.num("speed") * (left ? -1 : 1) * .01f;
                int arms = Math.max(1, from.whole("arms")), size = Math.max(1, from.whole("size"));
                for (Player q : s.players) if (q.layer == layer && q.live()) for (int a = 0; a < arms; a++) for (int i = 1; i <= size; i++) { double t = turn + Math.PI * 2 * a / arms; float bx = x + (float) Math.cos(t) * i * .62f, by = y + .5f + (float) Math.sin(t) * i * .62f; if (Math.abs(q.x - bx) < q.hw + .2f && by > q.y - .15f && by < q.y + q.h + .1f) q.hurt(s); }
            }
            case "saw" -> { Gadget.follow(this, from.num("speed")); turn += .3f; }
            default -> { if (boss()) Boss.tick(s, this, p); else More.tick(s, this, p); }
        }
        if (y < -4 && !fixed()) gone = true;
    }
    private void walk(Sim s) {
        if (lit) { wait--; if (wait <= 0) { gone = true; s.blast(x, y + .4f, layer, true); return; } vx *= grounded ? .9f : .995f; vy = Math.max(-.3f, vy - .014f); step(s); if (wall != 0) { vx = -vx; } return; }
        if (ball) {
            if (Math.abs(vx) > .02f) { float v = vx; vy = Math.max(-.32f, vy - .016f); step(s); if (wall != 0) { vx = -v; left = vx < 0; s.fx("knock", x, y + .3f, layer); s.side(this, wall); } turn += vx; ram(s); if (y < -3) gone = true; }
            else { vy = Math.max(-.32f, vy - .016f); vx *= .9f; step(s); if (--wait <= 0) ball = false; }
            return;
        }
        vx = (left ? -1 : 1) * (wings && grounded ? 0 : speed) * (s.effect("stampede") ? 2.2f : 1);
        if (wings) { if (grounded) { vy = .2f; } vy = Math.max(-.16f, vy - .0085f); vx = (left ? -1 : 1) * .034f; } else vy = Math.max(-.32f, vy - .016f);
        boolean was = grounded;
        if ((type.matches("roly|windup|bones") || kindIs("paces")) && grounded && !wings) { float e = x + (left ? -hw : hw); boolean ok = s.ground(layer, e, y); if (!ok && slope == 0) { left = !left; vx = -vx; } }
        float v = vx;
        step(s);
        if (wall != 0 && Math.signum(v) == wall) left = !left;
        for (Ent e : s.ents()) if (e != this && e instanceof Foe f && f.type.matches("stump|roly|fizz|spiker|windup|masky|rat") && f.dying == 0 && f.flat == 0 && !f.ball && f.id > id && f.hits(this)) { boolean l = x < f.x; if (left != l) left = l; if (f.left == l) f.left = !l; }
    }
    /** a rolling ball knocks everybody over */
    private void ram(Sim s) {
        for (Ent e : s.ents()) if (e != this && e instanceof Foe f && f.dying == 0 && f.flat == 0 && !f.fixed() && f.hits(this) && f.held == null) { if (f.boss()) { if (f.stunned || type.equals("fizz")) f.harm(s, null); gone = true; s.fx("chips", x, y, layer); return; } f.die(s, Math.signum(vx)); s.score += 200; if (f.ball && Math.abs(f.vx) > .02f) { die(s, -Math.signum(vx)); return; } }
    }
    private void eel(Sim s, Player p) {
        boolean down = from != null && from.get("dir").equals("down");
        if (age == 1) homeY = y;
        int t = (age + (int) (x * 7) % 60) % 260;
        boolean near = p != null && Math.abs(p.x - x) < 1.7f && turn <= .02f;
        if (near && t < 40) { age--; }
        float want = t < 30 ? t / 30f : t < 130 ? 1 : t < 160 ? (160 - t) / 30f : 0;
        turn = want;
        y = homeY + (down ? 1 : -1) * (1 - turn) * 1.7f;
        if (p != null) left = p.x < x;
    }
    public void harm(Sim s, Player p) {
        if (flash > 0 && boss()) return;
        hp--; flash = 90; stunned = away = false; wait = 0; phase = 0; age = 1000;
        s.shake = 12; s.score += 1000;
        s.fx("bosshit", x, y + h, layer);
        if (hp <= 0) { dying = 1; vy = .24f; vx = 0; s.fx("bossdown", x, y + h / 2, layer); s.bossDone(this); }
    }
    @Override protected void touch(Sim s, Player p) {
        if (dying > 0 || flat > 0 || held != null || type.equals("wheel") || type.equals("blaster")) return;
        if (frozen > 0) { if (p.pound && p.vy < -.2f || p.rolling()) { gone = true; s.score += 200; s.fx("chips", x, y + h / 2, layer); } else if (Math.abs(vx) > .1f && quiet == 0) p.hurt(s); return; }
        if (type.equals("eel") && turn < .1f || away) return;
        if (p.mighty() && !boss() && !type.equals("cargo")) { if (type.matches("saw|peekring|roller|chomp|urchin")) return; s.score += 200; die(s, p.x < x ? 1 : -1); return; }
        if (quiet > 0 || More.met(s, this, p)) return;
        boolean above = p.vy < -.005f && p.py >= y + h * .45f && !p.grounded || p.vy < -.005f && p.py >= y + h - .15f;
        if (boss()) {
            if (stunned && (above || p.spin > 6 || p.rolling())) { harm(s, p); p.vy = .36f; p.pound = false; p.safe = Math.max(p.safe, 60); p.vx = p.x < x ? -.16f : .16f; }
            else if (flash == 0) { if (above && type.equals("surge") && !awake) { p.vy = .33f; p.pound = false; s.fx("boing", x, y + h, layer); } else p.hurt(s); }
            return;
        }
        if (ball && Math.abs(vx) < .02f) { if (above) squash(s, p); else kick(s, p, p.x < x ? 1 : -1); if (above) hop(p); return; }
        if (lit) { if (p.grounded && Math.abs(p.vx) > .05f) kick(s, p, p.x < x ? 1 : -1); return; }
        if ((p.rolling() || p.spin > 8 && p.grounded) && !fixed()) { if (type.equals("roly") && !ball) { ball = true; wait = 520; kick(s, p, p.x < x ? 1 : -1); } else if (type.equals("fizz")) { fuse(s); kick(s, p, p.x < x ? 1 : -1); } else if (--hp <= 0) { s.score += 200; die(s, p.x < x ? 1 : -1); } else { flash = quiet = 14; p.vx = -p.vx; } return; }
        if (above) {
            if (soft()) { if (p.pound && !type.equals("roly") && !type.equals("fizz")) { hp = 1; wings = false; squash(s, p); return; } squash(s, p); hop(p); return; }
            if (p.mount != null && !fixed() && !type.equals("stack")) { hop(p); s.fx("boing", x, y + h, layer); return; }
            if (p.power == Power.DRILL && p.pound && !fixed()) { s.score += 400; die(s, p.x < x ? 1 : -1); return; }
            if (p.spin > 0 || p.twirl) { if (type.matches("spiker|saw|pounder|stack|puffer|urchin|snapper|zapper|chomp|roller")) { hop(p); s.fx("boing", p.x, p.y, layer); return; } }
        }
        if (p.swim && p.spin > 6 && type.equals("nibbler")) { die(s, p.x < x ? 1 : -1); return; }
        if (type.equals("pounder") && p.ride == this) return;
        p.hurt(s);
    }
    private static void hop(Player p) { p.vy = p.in.has(Ctl.JUMP) ? .345f : .2f; p.grounded = false; p.pound = false; p.ride = null; p.puffs = 0; p.twirl = false; p.y += .02f; }
}
