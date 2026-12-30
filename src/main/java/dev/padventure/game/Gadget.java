package dev.padventure.game;

/** Pipes, doors, springs, platforms, hills and everything else that isn't out to get you. */
public final class Gadget extends Ent {
    public int wait, got;
    public float open, turn;
    public boolean used, going;
    private int seg; private boolean back; private float homeX, homeY;
    int count; public float part, along, spin; public Player rider;
    /** out, for the one you ride: how much longer */
    public int tongue() { return type.equals("mount") ? count : 0; }
    void lick() { if (count == 0) count = 30; }

    public Gadget(Spawn f) {
        super(f.type, f);
        Thing t = Thing.of(type);
        hw = t.w / 2; h = t.h;
        if (type.equals("platform")) { hw = Math.max(1, f.num("w")) / 2; h = .5f; }
        if (type.matches("box|chunk|stomper|leave|logic|blocks")) { hw = Math.max(.1f, f.num("w")) / 2; h = Math.max(.1f, f.num("h")); }
        if (type.equals("switch") && f.is("big")) { hw = 1.4f; h = 1.6f; }
        homeX = f.x; homeY = f.y;
    }
    @Override public boolean stand() { return type.equals("platform") && !used || full(); }
    @Override public boolean full() { return type.equals("box") && !(from.get("kind").equals("prize") && from.is("hidden") && !used) || type.equals("chunk") && !from.get("kind").equals("ghost") || type.equals("stomper"); }
    @Override public float[] boxes() {
        if (type.equals("chunk")) { if (parts == null) { String[] c = from.get("parts").split(","); parts = c.length < 4 ? NOBOX : new float[c.length / 4 * 4]; for (int i = 0; i < parts.length; i++) parts[i] = Float.parseFloat(c[i]); } return parts; }
        if (type.equals("stomper")) { int[] w = Works.way(from.get("dir")); float a = -40, b = open; return w[0] == 0 ? w[1] > 0 ? new float[]{-hw, a, hw, b} : new float[]{-hw, -b, hw, -a} : w[0] > 0 ? new float[]{a, -hw, b, hw} : new float[]{-b, -hw, -a, hw}; }
        return null;
    }
    private transient float[] parts;
    /** water that hangs in the air */
    boolean within(float px, float py) { float a = (px - x) / Math.max(1, from.num("w") / 2), b = (py - y) / Math.max(1, from.num("h") / 2); return a * a + b * b < 1; }
    /** takes something along that hangs on it */
    void carry(Ent e) { float c = (float) Math.cos(turn), s = (float) Math.sin(turn); e.x = x + e.offX * c - e.offY * s; e.y = y + e.offX * s + e.offY * c; if (e.type.matches("coin|medal|heart|box|chunk") && !from.get("kind").matches("line|path")) { float m = e.h / 2, ox = e.offX, oy = e.offY + m; e.x = x + ox * c - oy * s; e.y = y + ox * s + oy * c - m; } }
    @Override protected boolean always() { return type.matches("platform|hub|logic|blocks|scroller|chunk|leave|jet|stomper|mount") || hub != null; }
    public float angle() { float t = from.num("turn"); return from.num("aim") + (t == 0 ? 0 : (float) Math.sin(turn) * t); }

    // ---------------------------------------------------------------- hills
    private transient float[] pts, lean;
    private void shape() {
        float[] q = from.points();
        int n = q.length / 2;
        Integer[] o = new Integer[n];
        for (int i = 0; i < n; i++) o[i] = i;
        java.util.Arrays.sort(o, (a, b) -> Float.compare(q[a * 2], q[b * 2]));
        float[] p = new float[n * 2];
        for (int i = 0; i < n; i++) { p[i * 2] = q[o[i] * 2]; p[i * 2 + 1] = q[o[i] * 2 + 1]; }
        lean = new float[n];
        // tangents that never overshoot, so a hill is never higher than its points
        for (int i = 1; i < n - 1; i++) { float a = (p[i * 2 + 1] - p[i * 2 - 1]) / Math.max(.01f, p[i * 2] - p[i * 2 - 2]), b = (p[i * 2 + 3] - p[i * 2 + 1]) / Math.max(.01f, p[i * 2 + 2] - p[i * 2]); lean[i] = a * b <= 0 ? 0 : 2 * a * b / (a + b); }
        pts = p;
    }
    /** How high the ground is there, or NaN beside it. */
    @Override public float height(float at) {
        if (type.equals("seesaw") || type.equals("turner")) { double t = Math.IEEEremainder(turn, Math.PI); if (Math.abs(t) > 1) return Float.NaN; float half = from.num("w") / 2 * (float) Math.cos(t), q = at - x; return Math.abs(q) > half ? Float.NaN : y + q * (float) Math.tan(t) + (type.equals("turner") ? .25f : 0); }
        if (!type.equals("hill")) return Float.NaN;
        float r = round(); if (r > 0) { float q = at - x; return Math.abs(q) > r * .985f ? Float.NaN : y + (float) Math.sqrt(r * r - q * q); }
        if (pts == null) shape();
        float q = at - x; int n = lean.length;
        if (q < pts[0] || q > pts[n * 2 - 2]) return Float.NaN;
        int i = 0;
        while (i < n - 2 && q > pts[i * 2 + 2]) i++;
        float a = pts[i * 2], w = Math.max(.01f, pts[i * 2 + 2] - a), t = (q - a) / w, t2 = t * t, t3 = t2 * t;
        return y + (2 * t3 - 3 * t2 + 1) * pts[i * 2 + 1] + (t3 - 2 * t2 + t) * w * lean[i] + (3 * t2 - 2 * t3) * pts[i * 2 + 3] + (t3 - t2) * w * lean[i + 1];
    }
    /** how big it is from the middle, when it's a whole ball, or 0 */
    public float round() { return from.num("round"); }
    /** how far its edge goes round in a moment, to the right on top, and how far round it is by then */
    public float roll() { return from.num("roll"); }
    public double spun(double time) { float r = round(); return r <= 0 ? 0 : Math.toRadians(from.num("begin")) + roll() * time / r; }
    public float[] span() { if (pts == null) shape(); return new float[]{x + pts[0], x + pts[pts.length - 2]}; }

    // ---------------------------------------------------------------- moving along points
    static void follow(Ent e, float speed) {
        float[] q = e.from.points(); int n = q.length / 2;
        double all = 0; for (int i = 0; i + 1 < n; i++) all += Math.hypot(q[i * 2 + 2] - q[i * 2], q[i * 2 + 3] - q[i * 2 + 1]);
        if (all < .01) return;
        boolean ring = n > 2 && Math.hypot(q[0] - q[n * 2 - 2], q[1] - q[n * 2 - 1]) < .3;
        double at = e.age * (double) speed; at = ring ? at % all : at % (2 * all); if (at > all) at = 2 * all - at;
        for (int i = 0; i + 1 < n; i++) { double l = Math.hypot(q[i * 2 + 2] - q[i * 2], q[i * 2 + 3] - q[i * 2 + 1]); if (at <= l || i + 2 == n) { float t = l == 0 ? 0 : (float) Math.min(1, at / l); e.x = e.from.x + q[i * 2] + (q[i * 2 + 2] - q[i * 2]) * t; e.y = e.from.y + q[i * 2 + 1] + (q[i * 2 + 3] - q[i * 2 + 1]) * t; return; } at -= l; }
    }

    @Override protected void tick(Sim s) {
        if (wait > 0) wait--;
        if (Thing.of(type).tab.equals("Works") || type.matches("mount|bubble|box|seesaw|turner|rope|switch|jet|stomper")) { Works.tick(s, this); return; }
        if (type.equals("platform") && !s.on(from.whole("on"))) return;
        switch (type) {
            case "platform" -> {
                boolean on = false; for (Player p : s.players) on |= p.ride == this && p.grounded;
                if (age == 0 && from.whole("late") > 0) age = from.whole("late");
                if (on && from.is("bouncy")) for (Player p : s.players) if (p.ride == this && p.grounded && p.mode == Player.Mode.PLAY) { p.vy = p.in.has(Ctl.JUMP) ? .46f : .27f; p.y += .05f; p.grounded = false; p.ride = null; p.air = 8; p.coyote = 0; s.fx("spring", x, y, layer); }
                switch (from.get("move")) {
                    case "fall" -> { if (on && !going) { going = true; wait = 26; s.fx("creak", x, y, layer); } if (going && wait == 0) { vy = Math.max(-.3f, vy - .008f); y += vy; if (y < -4) { going = false; used = true; wait = 120; vy = 0; } } if (used && wait == 0) { used = false; x = px = homeX; y = py = homeY; } }
                    case "scale" -> { Gadget mate = null; for (Ent e : s.ents()) if (e != this && e instanceof Gadget g && g.type.equals("platform") && g.from.get("move").equals("scale") && g.from.get("mate").equals(from.get("mate"))) mate = g; if (mate == null) return; boolean other = false; for (Player p : s.players) other |= p.ride == mate && p.grounded; float[] q = from.points(); float most = q.length < 4 ? 3 : Math.abs(q[3]); if (on && !other && along < most) { along = Math.min(most, along + .035f); mate.along = -along; } y = homeY - along; }
                    case "circle" -> { age++; float r = Math.max(1, (float) Math.hypot(from.points()[2], from.points()[3])); double a = age * from.num("speed") / r; x = homeX + (float) Math.cos(a) * r; y = homeY + (float) Math.sin(a) * r; }
                    case "ride" -> { if (on) going = true; if (going) { age++; float[] q = from.points(); double all = 0; for (int i = 0; i + 3 < q.length; i += 2) all += Math.hypot(q[i + 2] - q[i], q[i + 3] - q[i + 1]); if (age * from.num("speed") >= all) { age--; if (!on) { if (++wait > 240) { age = 0; going = false; wait = 0; } else wait++; } } follow(this, from.num("speed")); } }
                    default -> { age++; follow(this, from.num("speed")); }
                }
            }
            case "cannon" -> { turn += .02f; }
            case "ring" -> { age++; if (used && got < 8 && wait == 0) used = false; }
            case "goal", "check", "pipe", "door", "sign", "npc", "hop", "zone" -> { age++; open = Math.max(0, open - .05f); }
            default -> age++;
        }
        if (type.equals("spring")) for (Ent e : s.ents()) if (e instanceof Foe f && f.dying == 0 && f.held == null && f.hits(this) && f.vy <= 0 && from.get("dir").equals("up")) { f.vy = from.num("power") * .8f; f.grounded = false; f.y += .1f; wait = 14; }
    }
    @Override protected void touch(Sim s, Player p) {
        if (p.mode != Player.Mode.PLAY && !(type.equals("goal") || type.equals("check"))) return;
        switch (type) {
            case "switch", "bubble", "mount" -> Works.touch(s, this, p);
            case "spring" -> {
                String d = from.get("dir"); float v = from.num("power");
                if (d.equals("up") && p.vy <= 0 && p.py > y + .15f) { p.vy = v; p.y = Math.max(p.y, y + h * .6f); p.grounded = false; p.pound = p.roll = false; p.air = 8; p.coyote = 0; p.puffs = 0; p.twirl = false; }
                else if (d.equals("left") || d.equals("right")) { int k = d.equals("left") ? -1 : 1; if (p.vx * k > v * .8f) return; p.vx = v * k; p.left = k < 0; p.dash = 90; }
                else if (d.equals("down") && p.vy > 0) p.vy = -v; else return;
                wait = 14; s.fx("spring", x, y + .4f, layer);
            }
            case "check" -> { if (!used) { for (Ent e : s.ents()) if (e instanceof Gadget g && g.type.equals("check")) g.used = false; used = true; s.check(this); s.fx("check", x, y + 1.4f, layer); if (p.power == Power.SMALL) p.take(s, "heart"); } }
            case "ring" -> { if (!used) { used = true; wait = 560; got = 0; s.fx("ring", x, y + 1, layer); float[] q = from.points(); for (int i = 0; i < 8; i++) { int k = Math.min(q.length / 2 - 1, i); Item c = new Item("red", null); c.still = true; c.ring = this; float cx = x + q[k * 2] + (i - k) * 1.6f, cy = y + q[k * 2 + 1]; for (int u = 0; u < 8 && (s.solid(layer, (int) Math.floor(cx), (int) Math.floor(cy + .3f)) || s.tile(layer, (int) Math.floor(cx), (int) Math.floor(cy + .3f)).slope); u++) cy++; c.at(cx, cy, layer); s.add(c); } } }
            case "goal" -> { if (s.done == null && p.mode != Player.Mode.DEAD && Math.abs(p.x - x) < .55f) { int high = Math.max(0, Math.min(8, (int) (p.y - y))); s.finish(from.get("exit").equals("secret") ? "secret" : "normal", high); p.x = x; } }
            case "door" -> { if (p.in.hit(Ctl.UP) && p.grounded && Math.abs(p.x - x) < .55f) { if (from.is("lock") && !used) { if (s.keys <= 0) { s.fx("locked", x, y + 1, layer); return; } s.keys--; used = true; s.fx("unlock", x, y + 1, layer); } open = 1.6f; if (from.is("ends")) { if (s.done == null) { s.fx("door", x, y, layer); s.finish("normal", -2); } } else s.warp(p, this); } }
            case "hop" -> { if (p.grounded && Math.abs(p.x - x) < 1 || p.vy < 0) s.hop(p, this); }
            case "sign" -> open = Math.min(1, open + .15f);
            case "npc" -> { open = Math.min(1, open + .15f); if (p.in.hit(Ctl.UP) && p.grounded) s.say(from.get("who"), from.get("text")); }
            case "cannon" -> { if (wait == 0 && p.kicked == 0 && p.holds == null) { p.mode = Player.Mode.CANNON; p.modeT = 0; p.on = this; p.roll = p.pound = p.crouch = false; s.fx("load", x, y, layer); } }
            default -> { }
        }
    }
    /** pipes: is somebody pushing into its mouth? */
    boolean entering(Player p, Sim s) {
        if (type.equals("hill") && from.whole("holes") > 0 && p.rolls == this && p.grounded && (p.in.held & Ctl.DOWN) != 0 && p.holds == null && !from.get("to").isEmpty()) { double at = Math.atan2(p.x - x, p.y - y), one = Math.PI * 2 / from.whole("holes"); return Math.abs(at) < .7 && Math.abs(Math.IEEEremainder(at - spun(s.time), one)) * round() < .8; }
        if (!type.equals("pipe") || from.get("to").isEmpty() || p.layer != layer || p.holds != null) return false;
        float dx = p.x - x; int c = p.in.held;
        return switch (from.get("dir")) {
            case "up" -> p.grounded && (c & Ctl.DOWN) != 0 && Math.abs(dx) < .62f && Math.abs(p.y - y) < .15f;
            case "down" -> (c & Ctl.UP) != 0 && Math.abs(dx) < .62f && p.y + p.h > y - .35f && p.y < y;
            case "left" -> (c & Ctl.RIGHT) != 0 && p.grounded && Math.abs(p.y - y) < .2f && Math.abs(p.x + p.hw - x) < .16f;
            default -> (c & Ctl.LEFT) != 0 && p.grounded && Math.abs(p.y - y) < .2f && Math.abs(p.x - p.hw - x) < .16f;
        };
    }
}
