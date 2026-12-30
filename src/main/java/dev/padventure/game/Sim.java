package dev.padventure.game;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A level being played: 60 of these steps a second. Knows nothing about screens, sounds or Minecraft; what should be heard or seen ends up in fx. */
public final class Sim implements Serializable {
    /** something to hear and see */
    public record Fx(String what, float x, float y, int layer) implements Serializable {}
    /** a block that was just hit from below */
    public static final class Bump implements Serializable { public int layer, x, y, t; public int tile; }
    /** where to come back to */
    public record Back(int area, float x, float y, int layer) implements Serializable {}

    public transient Level level;
    public int area, time, coins, lives = 5, score, medals, keys, shake, beaten, warpT, coinsGot;
    public float clock;
    public boolean on = true;
    /** null while it's going on, then "normal" or "secret" */
    public String done; public int doneT, height = -1;
    public boolean lost, solo = true;
    public String odd; public int oddT;
    public Back back;
    /** what somebody wants to say: who, and what */
    public List<String[]> talk = new ArrayList<>();
    public final List<Player> players = new ArrayList<>();
    public List<Fx> fx = new ArrayList<>();
    public final List<Bump> bumps = new ArrayList<>();
    public float camX, camY, camZ, oldX, oldY, oldZ, scroll, scrollY;
    public boolean dark;
    public Foe boss; public String bossName;
    public Random dice = new Random(7);
    /** half of what can be seen */
    public static final float WIDE = 13.5f, HIGH = 7.6f;
    public float high() { return zoom; }
    public float wide() { return zoom * WIDE / HIGH; }
    /** half of the height that shows right now */
    public float zoom = HIGH; private float tall() { Area a = here(); return a.high > 0 ? a.high / 2 : HIGH; }
    /** what's been switched on, for each group of rooms; what waits for that; and squares that look like something else now */
    public final boolean[][] sig; private final List<List<Spawn>> waits = new ArrayList<>(); public final java.util.TreeMap<Long, Integer> looks = new java.util.TreeMap<>();
    public static long key(int area, int x, int y) { return (long) area << 40 | (long) y << 20 | x; }
    public boolean on(int n) { return n <= 0 || n < 128 && sig[here().group & 7][n]; }
    public void sets(int n, boolean v) { if (n > 0 && n < 128) sig[here().group & 7][n] = v; }
    public int blue, fruit; public String weather = "";


    private transient int[][][] grid; private transient boolean[][] own;
    private final List<List<Ent>> all = new ArrayList<>();
    private final List<Ent> fresh = new ArrayList<>();
    private transient List<Ent> hills, floors, blobs = List.of();
    private final java.util.TreeMap<Long, int[]> many = new java.util.TreeMap<>(), donuts = new java.util.TreeMap<>();
    private Gadget way; private Spawn exit; private int exitArea, ids;

    public Sim(Level l, Back b, int players) {
        level = l; clock = l.time; sig = new boolean[8][128]; for (boolean[] q : sig) q[127] = true; for (int a = 0; a < l.areas.size(); a++) for (int k = 0; k < 64; k++) if ((l.areas.get(a).signals >> k & 1) != 0) sig[l.areas.get(a).group & 7][k + 1] = true;
        grid = new int[l.areas.size()][][]; own = new boolean[grid.length][];
        for (int a = 0; a < grid.length; a++) { Area q = l.areas.get(a); grid[a] = q.tiles.clone(); own[a] = new boolean[q.layers]; }
        for (int a = 0; a < grid.length; a++) {
            area = a;
            List<Ent> es = new ArrayList<>();
            all.add(es);
            List<Spawn> late = new ArrayList<>(); waits.add(late);
            for (Spawn s : l.areas.get(a).things) { if (s.whole("when") > 0) { late.add(s); continue; } Ent e = make(s); if (e == null) continue; e.id = ids++; e.at(s.x, s.y, s.layer); es.add(e); }
            for (Ent e : es) tie(e, es);
        }
        Spawn s = null; area = 0;
        for (int a = 0; a < l.areas.size() && s == null; a++) for (Spawn q : l.areas.get(a).things) if (q.type.equals("start")) { s = q; area = a; break; }
        float x = s == null ? 3 : s.x, y = s == null ? 8 : s.y; int layer = s == null ? 0 : s.layer;
        if (b != null && b.area < grid.length) { area = b.area; x = b.x; y = b.y; layer = b.layer; back = b; for (Ent e : ents()) if (e.type.equals("check") && Math.abs(e.x - x) < .1f && Math.abs(e.y - y) < .1f) ((Gadget) e).used = true; }
        for (int i = 0; i < players; i++) { Player p = new Player(i, i); p.at(x - i * .7f, y, layer); this.players.add(p); }
        solo = players < 2;
        look(true);
    }
    private static void tie(Ent e, List<Ent> es) { if (e.from == null || e.from.get("link").isEmpty()) return; for (Ent q : es) if (q.type.equals("hub") && q.from.get("id").equals(e.from.get("link"))) { e.hub = q; e.offX = e.from.x - q.from.x; e.offY = e.from.y - q.from.y; return; } }
    /** things that only turn up once something is switched on */
    private void late() {
        List<Spawn> l = waits.get(area); if (l.isEmpty()) return;
        for (int i = 0; i < l.size(); i++) { Spawn s = l.get(i); if (!on(s.whole("when"))) continue; int n = s.whole("again"); if (n > 0) { if (time % n != 0) continue; int k = 0; for (Ent e : ents()) if (e.from == s) k++; if (k >= 4) continue; } else l.remove(i--); Ent e = make(s); if (e == null) continue; e.id = ids++; e.at(s.x, s.y, s.layer); tie(e, ents()); fresh.add(e); fx("puffsmoke", s.x, s.y + .4f, s.layer); }
    }
    private Ent make(Spawn s) {
        Thing t = Thing.of(s.type);
        if (t == null || s.type.equals("start") || t.tab.equals("Scenery")) return null;
        if (t.tab.equals("Enemies") || s.type.equals("cargo")) { if (s.type.equals("blaster") && !s.is("ghost") || s.type.equals("lobber") && s.is("block")) set(s.layer, (int) Math.floor(s.x), (int) Math.floor(s.y), Tile.HARD.ordinal()); return new Foe(s.type, s); }
        if (t.tab.equals("Items")) return new Item(s.type, s);
        if (s.type.equals("pipe")) for (int[] c : pipe(s)) set(s.layer, c[0], c[1], Tile.PIPE.ordinal());
        return new Gadget(s);
    }
    /** the blocks a pipe takes up */
    public static List<int[]> pipe(Spawn s) {
        List<int[]> l = new ArrayList<>(); int n = Math.max(1, s.whole("len")), x = Math.round(s.x), y = Math.round(s.y);
        for (int i = 0; i < n; i++) for (int k = 0; k < 2; k++) l.add(switch (s.get("dir")) { case "up" -> new int[]{x - 1 + k, y - 1 - i}; case "down" -> new int[]{x - 1 + k, y + i}; case "left" -> new int[]{x + i, y + k}; default -> new int[]{x - 1 - i, y + k}; });
        return l;
    }

    // ---------------------------------------------------------------- copies, for the automatic player
    private void writeObject(ObjectOutputStream o) throws IOException { o.defaultWriteObject(); }
    public Sim copy() {
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream(1 << 15);
            try (ObjectOutputStream o = new ObjectOutputStream(b)) { o.writeObject(this); }
            Sim s = (Sim) new ObjectInputStream(new ByteArrayInputStream(b.toByteArray())).readObject();
            s.level = level; s.blobs = List.of(); s.grid = new int[grid.length][][]; s.own = new boolean[own.length][];
            for (int a = 0; a < grid.length; a++) { s.grid[a] = grid[a].clone(); own[a] = new boolean[own[a].length]; s.own[a] = new boolean[own[a].length]; }
            return s;
        } catch (IOException | ClassNotFoundException e) { throw new IllegalStateException(e); }
    }

    // ---------------------------------------------------------------- the grid
    public Area here() { return level.areas.get(area); }
    public int at(int l, int x, int y) { Area a = here(); if (y >= a.h && Tile.of(l < 0 || l >= a.layers || x < 0 || x >= a.w ? 0 : grid[area][l][(a.h - 1) * a.w + x]).solid) y = a.h - 1; /* walls that reach the top go on: no climbing over the edge of the world */ return l < 0 || l >= a.layers || x < 0 || y < 0 || x >= a.w || y >= a.h ? 0 : grid[area][l][y * a.w + x]; }
    /** water, with or without something in it */
    public boolean wet(int l, int x, int y) { if (!blobs.isEmpty()) for (Ent e : blobs) if (e.layer == l && ((Gadget) e).within(x + .5f, y + .5f)) return true; return tile(l, x, y) == Tile.WATER || here().wet(l, x, y) && !solid(l, x, y); }
    public Tile tile(int l, int x, int y) { return Tile.of(at(l, x, y)); }
    public void set(int l, int x, int y, int t) {
        Area a = here();
        if (l < 0 || l >= a.layers || x < 0 || y < 0 || x >= a.w || y >= a.h) return;
        if (!own[area][l]) { grid[area][l] = grid[area][l].clone(); own[area][l] = true; }
        grid[area][l][y * a.w + x] = t == 0 && a.wet[l][y * a.w + x] ? Tile.WATER.ordinal() : t;
    }
    public boolean solid(int l, int x, int y) {
        Area a = here();
        if (x < 0 || x >= a.w) return true;
        Tile t = tile(l, x, y);
        return t == Tile.RED ? on : t == Tile.BLUE ? !on : t == Tile.BEAT_A || t == Tile.BEAT_B ? beat(t == Tile.BEAT_A) : t.solid;
    }
    /** the blocks that take turns: which half is there now */
    public boolean beat(boolean a) { int q = time % (BEAT * 2) - (a ? 0 : BEAT); return q >= 0 && q < BEAT + LATE || q + BEAT * 2 < BEAT + LATE; }
    /** the old ones stay a moment longer, so there's time to land */
    public static final int LATE = 18;
    public static final int BEAT = 110;
    /** is there something to stand on right under that point? */
    public boolean ground(int l, float x, float y) { int c = (int) Math.floor(x), r = (int) Math.floor(y - .1f); if (solid(l, c, r) || tile(l, c, r).oneway || tile(l, c, r).slope || tile(l, c, r + 1).slope) return true; for (Ent e : hills()) if (e.layer == l) { float h = e.height(x); if (!Float.isNaN(h) && Math.abs(h - y) < .6f) return true; } for (Ent e : floors()) if (e.layer == l) { float[] b = e.solids(); for (int i = 0; i < b.length; i += 4) if (x > e.x + b[i] && x < e.x + b[i + 2] && Math.abs(e.y + b[i + 3] - y) < .3f) return true; } return false; }

    private List<Ent> es0() { return ents(); }
    public List<Ent> ents() { return all.get(area); }
    public void add(Ent e) { e.id = ids++; fresh.add(e); }
    List<Ent> hills() { if (hills == null) { hills = new ArrayList<>(); for (Ent e : ents()) if (e.type.matches("hill|seesaw|turner")) hills.add(e); } return hills; }
    List<Ent> floors() { if (floors == null) { floors = new ArrayList<>(); for (Ent e : ents()) if (e.stand()) floors.add(e); } return floors; }
    public void fx(String what, float x, float y, int layer) { if (fx.size() < 200) fx.add(new Fx(what, x, y, layer)); }
    public Player leader() { Player b = null; for (Player p : players) if (p.live() && (b == null || p.slot < b.slot)) b = p; return b; }
    public Player near(Body o) { Player b = null; float d = 1e9f; for (Player p : players) if (p.live() && p.layer == o.layer) { float q = Math.abs(p.x - o.x) + Math.abs(p.y - o.y) * .7f; if (q < d) { d = q; b = p; } } return b; }
    int shots(int slot) { int n = 0; for (Ent e : ents()) if (e instanceof Shot s && s.owner == slot && !s.type.equals("blast")) n++; return n; }
    public boolean effect(String e) { return e.equals(odd) && oddT > 0; }

    // ---------------------------------------------------------------- things players cause
    public void coin(Player p, float x, float y) { int n = p.who == 10 ? 2 : 1; coins += n; coinsGot += n; score += 100; fx("coin", x, y, p.layer); if (coins >= 100) { coins -= 100; lives++; fx("life", x, y + 1, p.layer); } }
    private void bumped(int l, int x, int y) { Bump b = new Bump(); b.layer = l; b.x = x; b.y = y; b.tile = at(l, x, y); bumps.add(b); }
    void nudge(Player p) { bumped(p.layer, (int) Math.floor(p.x), (int) Math.floor(p.y - .5f)); }
    /** somebody's head hits a block */
    void started(int t) { if (flip == 0) swap(); flip = t; blue = t; fx("switch", camX, camY, 0); }
    void bump(Body b, int x, int y) { if (b instanceof Player p) hit(p.layer, x, y, p, false); }
    /** a rolling ball hits a block from the side */
    void side(Foe f, int wall) { int x = (int) Math.floor(f.x + wall * (f.hw + .2f)), y = (int) Math.floor(f.y + .3f); Tile t = tile(f.layer, x, y); if (t == Tile.BRICK || t == Tile.PRIZE || t == Tile.SWITCH || t == Tile.BOOM || t == Tile.FLIP) hit(f.layer, x, y, null, false); }
    /** a player in a shell does too */
    void side(Player p, int wall) { int x = (int) Math.floor(p.x + wall * (p.hw + .2f)), y = (int) Math.floor(p.y + .3f); for (int r = y; r <= y + 1; r++) { Tile t = tile(p.layer, x, r); if (t == Tile.BRICK || t == Tile.PRIZE || t == Tile.SWITCH || t == Tile.BOOM || t == Tile.FLIP || t == Tile.CRACKED) hit(p.layer, x, r, null, false); } }
    void pound(Player p, int x, int y) { hit(p.layer, x, y, p, true); }
    private String within(int l, int x, int y) { return here().inside.get(l).get(y * here().w + x); }

    private void hit(int l, int x, int y, Player p, boolean down) {
        Tile t = tile(l, x, y);
        boolean strong = p == null || !p.small() || p.giant() || p.who == 9;
        String in = within(l, x, y);
        // whoever stands on it feels it
        for (Ent e : ents()) if (!down && e.layer == l && Math.abs(e.x - x - .5f) < .5f + e.hw && Math.abs(e.y - y - 1) < .25f && !e.gone) { if (e instanceof Foe f && !f.boss() && !f.stand()) { score += 100; f.die(this, f.x < x + .5f ? -1 : 1); } else if (e instanceof Item i && !i.still) i.vy = .2f; }
        if (!down && tile(l, x, y + 1) == Tile.COIN && p != null) { set(l, x, y + 1, 0); coin(p, x + .5f, y + 1.5f); }
        switch (t) {
            case PRIZE, HIDDEN -> { bumped(l, x, y); pop(l, x, y, in == null ? "coin" : in, p, down); }
            case BRICK -> { if (in != null) { bumped(l, x, y); pop(l, x, y, in, p, down); } else if (strong) shatter(l, x, y); else { bumped(l, x, y); fx("bump", x + .5f, y, l); } }
            case CRACKED -> { if (p == null || p.giant() || down && (!p.small() || p.who == 9)) shatter(l, x, y); else { bumped(l, x, y); fx("bump", x + .5f, y, l); } }
            case BOOM -> { set(l, x, y, 0); boom(x + .5f, y + .5f, l); }
            case FLIP -> { bumped(l, x, y); set(l, x, y, Tile.USED.ordinal()); if (flip == 0) swap(); flip = 660; fx("switch", x + .5f, y + .5f, l); }
            case SWITCH -> { bumped(l, x, y); on = !on; fx("switch", x + .5f, y + .5f, l); }
            case NOTE -> { bumped(l, x, y); fx("note", x + .5f, y, l); }
            default -> { if (p != null && !down) fx("bump", x + .5f, y, l); }
        }
    }
    /** how long bricks are coins, and coins are bricks */
    public int flip;
    private void swap() {
        Area a = here();
        for (int l = 0; l < a.layers; l++) for (int y = 0; y < a.h; y++) for (int x = 0; x < a.w; x++) {
            Tile t = tile(l, x, y);
            if (t == Tile.BRICK && within(l, x, y) == null) set(l, x, y, Tile.COIN.ordinal());
            else if (t == Tile.COIN) { boolean free = true; for (Player p : players) if (p.layer == l && x + 1 > p.x - p.hw && x < p.x + p.hw && y + 1 > p.y && y < p.y + p.h) free = false; if (free) set(l, x, y, Tile.BRICK.ordinal()); }
        }
    }
    /** a boom block: everything on the ground you can see tumbles, and the coins come down to you */
    void boom(float x, float y, int l) {
        fx("blast", x, y, l); shake = 26;
        for (Ent e : ents()) if (e instanceof Foe f && f.layer == l && f.dying == 0 && Math.abs(f.x - camX) < wide() + 1 && Math.abs(f.y - camY) < high() + 2 && f.held == null) { if (f.boss()) { if (!f.away) f.vy = .2f; } else if (!f.type.matches("wheel|saw|blaster|pounder")) { score += 200; f.die(this, f.x < x ? -1 : 1); } }
        Player p = leader();
        if (p != null) for (int c = (int) (camX - wide()); c <= camX + wide(); c++) for (int r = (int) (camY - high()); r <= camY + high(); r++) if (tile(l, c, r) == Tile.COIN) { set(l, c, r, 0); Item i = new Item("rain", null); i.at(c + .5f, r, l); add(i); }
    }
    public void shatter(int l, int x, int y) { set(l, x, y, 0); score += 50; fx("shatter", x + .5f, y + .5f, l); }
    void crush(int l, int x, int y) { String in = within(l, x, y); Tile t = tile(l, x, y); if (t == Tile.PRIZE || t == Tile.BRICK && in != null) { Player p = leader(); if (p != null) coin(p, x + .5f, y + 1); } shatter(l, x, y); }
    void unlock(int l, int x, int y) { if (tile(l, x, y) != Tile.LOCK) return; set(l, x, y, 0); fx("unlock", x + .5f, y + .5f, l); unlock(l, x + 1, y); unlock(l, x - 1, y); unlock(l, x, y + 1); unlock(l, x, y - 1); }
    void pop(Gadget g, String what, Player p) { if (what.isEmpty()) return; int l = g.layer, x = (int) Math.floor(g.x), y = (int) Math.round(g.y); if (what.equals("coin") || what.equals("coins")) { if (p != null) coin(p, g.x, g.y + 1.4f); Item i = new Item("spark", null); i.at(g.x, g.y + 1, l); i.vy = .25f; add(i); return; } if (Power.by(what) != null && Power.by(what) != Power.MINI && p != null && p.power == Power.SMALL && solo) what = "heart"; Item i = new Item(what, null); i.at(g.x, g.y + g.h - .8f, l); i.rise = .9f; add(i); fx("sprout", g.x, g.y + 1, l); }
    private void pop(int l, int x, int y, String what, Player p, boolean down) {
        long key = (long) area << 40 | (long) l << 32 | (long) y * here().w + x;
        if (what.equals("coin") || what.equals("coins")) {
            boolean last = true;
            if (what.equals("coins")) { int[] n = many.computeIfAbsent(key, k -> new int[]{10, time + 300}); last = --n[0] <= 0 || time > n[1]; }
            if (p == null) p = leader();
            if (p != null) coin(p, x + .5f, y + 1.4f);
            Item i = new Item("spark", null); i.at(x + .5f, y + 1, l); i.vy = .25f; add(i);
            set(l, x, y, last ? Tile.USED.ordinal() : at(l, x, y));
            return;
        }
        set(l, x, y, Tile.USED.ordinal());
        fx("sprout", x + .5f, y + 1, l);
        if (what.equals("vine")) { for (int r = y + 1; r < Math.min(here().h, y + 14) && !solid(l, x, r); r++) set(l, x, r, Tile.VINE.ordinal()); return; }
        // a small player gets a battery first
        if (Power.by(what) != null && Power.by(what) != Power.MINI && p != null && p.power == Power.SMALL && solo && !what.equals("wing") && !what.equals("drill")) what = "heart";
        if (what.equals("spring")) { Gadget g = new Gadget(new Spawn("spring", x + .5f, y + 1, l)); g.at(x + .5f, y + 1, l); add(g); return; }
        int n = what.equals("heart") || Power.by(what) != null ? Math.max(1, players.size()) : 1;
        for (int k = 0; k < n; k++) { Item i = new Item(what, what.equals("key") || what.equals("seed") ? new Spawn(what, x, y, l) : null); i.at(x + .5f + (k - (n - 1) / 2f) * .4f, down ? y - .8f : y + .1f, l); i.rise = down ? .01f : .9f; i.left = p != null && p.x > x + .5f; add(i); }
    }
    /** everything on the ground nearby jumps when somebody pounds it */
    void quake(Player none, Foe by) { for (Player p : players) if (p.live() && p.grounded && p.layer == by.layer && Math.abs(p.x - by.x) < 9 && Math.abs(p.y - by.y) < 2) { p.vx = 0; p.vy = .09f; p.grounded = false; p.roll = false; } }
    void quake(Player p) { for (Ent e : ents()) if (e instanceof Foe f && f.layer == p.layer && f.grounded && Math.abs(f.x - p.x) < (p.giant() ? 9 : 2.1f) && Math.abs(f.y - p.y) < 1 && !f.boss() && f.held == null) { if (p.giant()) f.die(this, f.x < p.x ? -1 : 1); else f.vy = .16f; } }
    public void blast(float x, float y, int l, boolean ours) {
        fx("blast", x, y, l); shake = 14;
        for (int c = (int) Math.floor(x - 1.8f); c <= (int) Math.floor(x + 1.8f); c++) for (int r = (int) Math.floor(y - 1.8f); r <= (int) Math.floor(y + 1.8f); r++) if (Math.hypot(c + .5f - x, r + .5f - y) < 2.2) { Tile t = tile(l, c, r); if (t == Tile.CRACKED || t == Tile.BRICK) shatter(l, c, r); else if (t == Tile.BOOM) { set(l, c, r, 0); boom(c + .5f, r + .5f, l); } }
        for (Ent e : ents()) if (e instanceof Foe f && f.layer == l && Math.hypot(f.x - x, f.y + f.h / 2 - y) < 2.1 + f.hw && f.dying == 0) { if (f.boss()) { if (f.type.equals("gearhead") || !f.away && f.stunned) f.harm(this, null); } else if (f.type.equals("fizz") && !f.lit) { f.lit = true; f.wait = 12; } else if (!f.type.matches("wheel|saw|blaster")) { score += 200; f.die(this, f.x < x ? -1 : 1); } }
        for (Player p : players) if (p.layer == l && p.live() && Math.hypot(p.x - x, p.y + p.h / 2 - y) < 1.9) p.hurt(this);
    }
    void odd(String e) { odd = e; oddT = 60 * 22; fx("odd", camX, camY, 0); shake = 20; if (e.equals("giant")) for (Player p : players) if (p.live()) p.giant = oddT; }
    void check(Gadget g) { back = new Back(area, g.x, g.y, g.layer); }
    void finish(String how, int high) {
        done = how; doneT = 0; height = high;
        int bonus = high >= 8 ? 10000 : high == -2 ? 2000 : 500 * (high + 1);
        score += bonus + (int) clock * 10;
        if (high >= 8) lives++;
        for (Player p : players) if (p.live()) { p.mode = Player.Mode.WIN; p.modeT = 0; p.roll = p.crouch = p.pound = false; p.vx = 0; if (p.holds != null) { p.holds.held = null; p.holds = null; } }
        fx(high < 0 ? "bosswin" : "goal", camX, camY, 0);
    }
    void bossDone(Foe f) { for (Ent e : ents()) if (e != f && (e instanceof Shot || e instanceof Foe g && !g.type.equals("wheel"))) { e.gone = true; fx("puffsmoke", e.x, e.y + .4f, e.layer); } }
    /** should this boss be awake yet? */
    boolean fight(Foe f) { if (boss == f) return true; for (Player p : players) if (p.live() && p.layer == f.layer && Math.abs(p.x - f.x) < 11 && Math.abs(p.y - f.y) < 9) { boss = f; bossName = Thing.of(f.type).title.replace(" (boss)", ""); fx("roar", f.x, f.y + 2, f.layer); return true; } return false; }
    public void say(String who, String text) { talk.add(new String[]{who, text}); }
    void lose(Player p) {
        if (solo) { lost = true; return; }
        boolean any = false;
        for (Player q : players) any |= q.live();
        if (!any) { lost = true; return; }
        if (lives > 1) { lives--; p.mode = Player.Mode.BUBBLE; p.modeT = 0; p.at(camX, camY + 8, leader().layer); }
    }

    // ---------------------------------------------------------------- going places
    private Spawn find(Gadget g, int[] where) {
        String to = g.from.get("to");
        if (to.isEmpty()) return null;
        int a = area; String id = to;
        int c = to.indexOf(':');
        if (c > 0) try { a = Integer.parseInt(to.substring(0, c)); id = to.substring(c + 1); } catch (NumberFormatException e) { return null; }
        for (int k = 0; k < level.areas.size(); k++) { int q = (a + k) % level.areas.size(); if (c > 0 && k > 0) return null; for (Spawn s : level.areas.get(q).things) if (s != g.from && (s.type.equals("pipe") || s.type.equals("door") || s.type.equals("check")) && s.get("id").equals(id)) { where[0] = q; return s; } }
        return null;
    }
    void warp(Player p, Gadget g) {
        int[] w = new int[1];
        Spawn s = find(g, w);
        if (s == null || warpT > 0) { if (s == null) fx("locked", g.x, g.y + 1, g.layer); return; }
        way = g; exit = s; exitArea = w[0]; warpT = 1;
        fx(g.type.matches("pipe|hill") ? "pipe" : "door", p.x, p.y, g.layer);
        for (Player q : players) if (q.mode != Player.Mode.DEAD && q.mode != Player.Mode.BUBBLE) { q.mode = Player.Mode.WARP; q.modeT = 0; q.vx = q.vy = 0; q.roll = q.pound = q.crouch = false; if (q.mount != null) { q.mount.rider = null; q.mount.used = false; q.mount = null; } q.grounded = false; q.drop(this, false); if (q != p) q.at(p.x, p.y, p.layer); }
    }
    private static float[] into(Spawn s) { return !s.type.equals("pipe") && !s.type.equals("hill") ? new float[]{0, 0} : switch (s.get("dir")) { case "up" -> new float[]{0, -1}; case "down" -> new float[]{0, 1}; case "left" -> new float[]{1, 0}; default -> new float[]{-1, 0}; }; }
    private void warping() {
        warpT++;
        float[] d = into(warpT < 40 ? way.from : exit);
        for (Player p : players) if (p.mode == Player.Mode.WARP) {
            p.keep(); p.spin = 0;
            if (warpT < 34) { p.x += d[0] * .05f; p.y += d[1] * .055f; if (d[1] != 0 && way.type.equals("pipe")) p.x += (way.x - p.x) * .2f; }
            else if (warpT == 40) {
                boolean pipe = exit.type.equals("pipe"), hang = exit.get("dir").equals("down"), side = pipe && d[0] != 0;
                p.at(exit.x + (side ? d[0] * 1.3f : 0) + (pipe ? 0 : (p.slot - (players.size() - 1) / 2f) * .4f), pipe && !side ? hang ? exit.y + .4f : exit.y - 1.8f : exit.y, exit.layer);
                if (side) p.left = d[0] > 0;
            } else if (warpT > 44 && exit.type.equals("pipe")) { p.x -= d[0] * .06f; p.y -= d[1] * .065f; }
        }
        if (warpT == 40) { if (flip > 0) { flip = 0; swap(); } area = exitArea; hills = floors = null; scrollY = 0; bumps.clear(); boss = null; look(true); fx(exit.type.equals("pipe") ? "pipe" : "door", exit.x, exit.y, exit.layer); }
        if (warpT >= 74) { warpT = 0; for (Player p : players) if (p.mode == Player.Mode.WARP) { p.mode = Player.Mode.PLAY; p.safe = Math.max(p.safe, 40); if (exit.type.equals("pipe")) { if (exit.get("dir").equals("up")) p.y = exit.y + .02f; else if (exit.get("dir").equals("down")) p.y = exit.y - p.h - .05f; else p.x = exit.x + (exit.get("dir").equals("left") ? -.45f : .45f); } p.keep(); p.vy = 0; } }
        look(false);
    }
    void hop(Player p, Gadget g) {
        int to = Math.max(0, Math.min(here().layers - 1, g.from.whole("to")));
        if (to == p.layer) return;
        float x = p.x, y = g.y;
        String land = g.from.get("land");
        if (land.contains(",")) try { String[] c = land.split(","); x = g.x + Float.parseFloat(c[0]); y = g.y + Float.parseFloat(c[1]); } catch (NumberFormatException e) { /* straight across */ }
        else { int r = (int) Math.floor(y); while (r < here().h - 1 && solid(to, (int) Math.floor(x), r)) r++; while (r > 0 && !solid(to, (int) Math.floor(x), r - 1) && !tile(to, (int) Math.floor(x), r - 1).oneway) r--; y = r == 0 ? g.y : r; x = g.x; }
        p.mode = Player.Mode.HOP; p.modeT = 0; p.fromX = p.x; p.fromY = p.y; p.fromZ = p.z; p.toX = x; p.toY = y; p.layer = to; p.roll = p.pound = p.crouch = false; p.vx = p.vy = 0;
        p.drop(this, false);
        g.wait = 14;
        fx("hop", g.x, g.y, g.layer);
    }

    private boolean beats() { int x = (int) camX, y = (int) camY; for (Player p : players) if (p.live()) for (int c = x - 13; c <= x + 13; c++) for (int r = y - 8; r <= y + 8; r++) { Tile t = tile(p.layer, c, r); if (t == Tile.BEAT_A || t == Tile.BEAT_B) return true; } return false; }

    // ---------------------------------------------------------------- zones
    private boolean inside(Ent z, Body b) { return z.layer == b.layer && b.x > z.x && b.x < z.x + z.from.num("w") && b.y + b.h / 2 > z.y && b.y < z.y + z.from.num("h"); }
    float wind(Player p) { float w = 0; for (Ent e : ents()) if (e.type.equals("zone") && e.from.get("kind").equals("wind") && inside(e, p)) w += .0105f + e.from.num("push"); return w; }
    boolean moonAt(Player p) { for (Ent e : ents()) if (e.type.equals("zone") && e.from.get("kind").equals("moon") && inside(e, p)) return true; return false; }

    // ---------------------------------------------------------------- the moment itself
    public void tick() {
        time++;
        if (time % BEAT == 0 && beats()) fx("switch", camX, camY, 0); else if (time % BEAT > BEAT - 61 && time % 20 == BEAT % 20 && beats()) fx("tick", camX, camY, 0);
        if (shake > 0) shake--;
        oldX = camX; oldY = camY; oldZ = camZ;
        for (int i = bumps.size() - 1; i >= 0; i--) if (++bumps.get(i).t > 14) bumps.remove(i);
        if (warpT > 0) { for (Ent e : ents()) e.keep(); warping(); return; }
        floors = null;
        if (done != null) doneT++;
        else if (level.time > 0) { clock -= 1 / 40f; if (clock <= 0) { clock = 0; if (level.rush > 0) finish("normal", -1); else for (Player p : players) p.die(this); } }
        if (flip > 0) { if (--flip == 0) { swap(); fx("switch", camX, camY, 0); } else if (flip < 200 && flip % 20 == 0 || flip % 40 == 0) fx("tick", camX, camY, 0); }
        blobs = new ArrayList<>(); for (Ent e : es0()) if (e.type.equals("blob_water")) blobs.add(e);
        late(); if (blue > 0 && --blue == 0) fx("switch", camX, camY, 0);
        if (oddT > 0) { oddT--; oddities(); if (oddT == 0) fx("oddend", camX, camY, 0); }
        List<Ent> es = ents();
        for (Ent e : es) e.keep();
        for (Player p : players) p.keep();
        for (int i = 0; i < es.size(); i++) { Ent e = es.get(i); if (e.type.equals("hub")) e.tick(this); } for (Ent e : es) if (e.hub != null) ((Gadget) e.hub).carry(e);
        for (int i = 0; i < es.size(); i++) { Ent e = es.get(i); if (e.gone || e.type.equals("hub")) continue; if (e.stand() || e.type.equals("platform")) e.tick(this); }
        for (int i = 0; i < es.size(); i++) { Ent e = es.get(i); if (e.gone || e.stand() || e.type.equals("platform") || e.type.equals("hub")) continue; if (e.always() || e instanceof Foe f && (f.boss() || f.held != null || f.dying > 0 || f.type.matches("thrower|roller")) || seen(e)) e.tick(this); }
        floors = null; Works.push(this, es);
        for (Player p : players) {
            p.tick(this);
            if (p.mode == Player.Mode.PLAY) for (Ent e : es) if (e instanceof Gadget g) {
                if (g.entering(p, this)) { warp(p, g); break; }
                if (g.type.equals("rail") && p.kicked == 0 && p.vy <= 0 && !p.pound && g.layer == p.layer) board(p, g);
                if (g.type.equals("loop") && p.kicked == 0 && p.grounded && g.layer == p.layer && Math.abs(p.y - g.y) < .4f && Math.abs(p.vx) > .13f && (p.px - g.x) * (p.x - g.x) <= 0 && p.holds == null) { p.mode = Player.Mode.LOOP; p.modeT = 0; p.on = g; p.along = 0; p.speed = Math.max(.2f, Math.abs(p.vx)); p.left = p.vx < 0; p.crouch = false; fx("dash", p.x, p.y, p.layer); }
            }
            if (p.live()) for (int i = 0; i < es.size(); i++) { Ent e = es.get(i); if (!e.gone && e.hits(p)) e.touch(this, p); if (warpT > 0) return; }
        }
        // two players push each other apart, and can jump off each other
        for (Player a : players) for (Player b : players) if (a.slot < b.slot && a.mode == Player.Mode.PLAY && b.mode == Player.Mode.PLAY && a.hits(b)) { Player up = a.y > b.y ? a : b, low = up == a ? b : a; if (up.y > low.y + low.h * .5f && up.vy < 0) { up.vy = up.in.has(Ctl.JUMP) ? .33f : .2f; up.grounded = false; fx("boing", up.x, up.y, up.layer); } }
        zones(es);
        sands();
        es.removeIf(e -> e.gone);
        if (!fresh.isEmpty()) { es.addAll(fresh); fresh.clear(); }
        look(false);
    }
    private boolean seen(Ent e) { for (Player p : players) if (Math.abs(p.x - e.x) < 22 && Math.abs(p.y - e.y) < 17) return true; return Math.abs(e.x - camX) < 18; }
    private void board(Player p, Gadget g) {
        float[] q = g.from.points();
        for (int i = 0; i + 3 < q.length; i += 2) {
            float ax = g.x + q[i], ay = g.y + q[i + 1], bx = g.x + q[i + 2], by = g.y + q[i + 3];
            if (Math.abs(bx - ax) < .01f) continue;
            float t = (p.x - ax) / (bx - ax);
            if (t < 0 || t > 1) continue;
            float y = ay + (by - ay) * t;
            if (p.py >= y - .25f && p.y <= y + .06f && p.y > y - .8f) { p.mode = Player.Mode.RAIL; p.modeT = 0; p.on = g; p.along = i / 2f + t; float v = Math.max(.14f, Math.abs(p.vx)); int d = p.vx == 0 ? p.left ? -1 : 1 : (int) Math.signum(p.vx); p.speed = v * d * Math.signum(bx - ax); p.roll = p.crouch = false; p.drop(this, false); fx("rail", p.x, p.y, p.layer); return; }
        }
    }
    private void zones(List<Ent> es) {
        float want = tall(); weather = here().weather;
        dark = here().dark || boss != null && boss.type.equals("blackout") && boss.hp <= 3 && boss.dying == 0;
        for (Ent e : es) if (e instanceof Gadget g && g.type.equals("zone")) for (Player p : players) if (p.live() && inside(g, p)) switch (g.from.get("kind")) {
            case "dark" -> dark = true;
            case "zoom" -> want = g.from.num("push") / 2;
            case "talk" -> { if (!g.used) { g.used = true; for (String t : g.from.get("text").split("\\|")) { int c = t.indexOf(':'); say(c > 0 && c < 11 ? t.substring(0, c).trim() : "dot", c > 0 && c < 11 ? t.substring(c + 1).trim() : t); } } }
            case "spawn" -> { if (time % 110 == 0) { String who = Thing.of(g.from.get("text")) == null ? "stump" : g.from.get("text"); int n = 0; for (Ent q : es) if (q.type.equals(who) && Math.abs(q.x - g.x - g.from.num("w") / 2) < g.from.num("w") / 2 + 6 && q.layer == g.layer) n++; if (n < (who.equals("fizz") ? 1 : 3)) { Foe f = new Foe(who, null); f.at(Math.min(g.x + g.from.num("w"), camX + wide() + 1), g.y + g.from.num("h"), g.layer); add(f); } } }
            case "scroll" -> { float v = g.from.num("push"); if (scroll == 0) scroll = camX; if (on(g.from.whole("on"))) scroll = Math.max(scroll + v / Math.max(1, players.size()), g.x); }
            default -> { }
        }
        zoom += Math.max(-.06f, Math.min(.06f, want - zoom));
    }
    private void sands() {
        for (Player p : players) if (p.grounded && p.floor == Tile.DONUT.ordinal()) for (int c = (int) Math.floor(p.x - p.hw + .05f); c <= (int) Math.floor(p.x + p.hw - .05f); c++) { int r = (int) Math.floor(p.y - .5f); if (tile(p.layer, c, r) == Tile.DONUT) { long k = (long) area << 40 | (long) p.layer << 32 | (long) r * here().w + c; int[] n = donuts.computeIfAbsent(k, q -> new int[]{0, 0}); n[0] += 2; if (n[0] > 90) { set(p.layer, c, r, 0); n[1] = 260; fx("creak", c + .5f, r + .5f, p.layer); } } }
        for (var i = donuts.entrySet().iterator(); i.hasNext(); ) { var e = i.next(); int[] n = e.getValue(); if ((e.getKey() >> 40) != area) continue; if (n[1] > 0) { if (--n[1] == 0) { int q = (int) (e.getKey() & 0xFFFFFFFFL); set((int) (e.getKey() >> 32 & 255), q % here().w, q / here().w, Tile.DONUT.ordinal()); i.remove(); } } else if (--n[0] <= 0) i.remove(); }
    }
    private void oddities() {
        switch (odd) {
            case "rain" -> { if (oddT % 7 == 0) { Item i = new Item("rain", null); Player l = leader(); i.at(camX + (dice.nextFloat() - .5f) * wide() * 2, camY + high() + 1, l == null ? 0 : l.layer); add(i); } }
            case "stampede" -> { if (oddT % 26 == 0 && oddT > 200) { Player l = leader(); if (l != null) { Foe f = new Foe(dice.nextInt(4) == 0 ? "roly" : "stump", null); f.at(Math.min(here().w - 1, camX + wide() + 1), camY + 5, l.layer); f.wings = dice.nextInt(4) == 0; add(f); } } }
            case "waves" -> { for (Player p : players) if (p.grounded && p.mode == Player.Mode.PLAY && wave(p.x) > .85f) { p.vy = .3f; p.grounded = false; p.y += .05f; fx("boing", p.x, p.y, p.layer); } for (Ent e : ents()) if (e instanceof Foe f && f.grounded && !f.boss() && wave(f.x) > .85f) { f.vy = .22f; f.y += .05f; } }
            default -> { }
        }
    }
    /** how far the ground is lifted there while it makes waves */
    public float wave(float x) { return effect("waves") ? (float) Math.pow(Math.max(0, Math.sin(x * .35f - time * .07f)), 4) : 0; }

    private void look(boolean now) {
        Area a = here();
        float x = 0, y = 0, l = 0; int n = 0; boolean lead = false;
        for (Player p : players) if (p.live()) { float k = solo || p == leader() ? 1 : .6f; x += (p.x + (solo ? Math.max(-1, Math.min(1, p.vx * 9)) * 2.6f : 0)) * k; y += p.y * k; n++; l += k; }
        if (n == 0) return;
        x /= l; y /= l;
        Player q = leader();
        float tx = x, ty = y + 2.2f;
        if (!now && Math.abs(ty - camY) < (q.grounded || q.swim || q.mode != Player.Mode.PLAY ? .4f : 3.2f)) ty = camY;
        if (effect("moon") || q.vy < -.2f) ty = Math.min(ty, y + 1.5f);
        if (scrollY != 0) ty = scrollY; float z = q.mode == Player.Mode.HOP ? q.z : q.layer;
        if (scroll > 0) { tx = scroll; for (Player p : players) if (p.live()) { if (p.x < camX - wide() + p.hw) { p.x = camX - wide() + p.hw; if (solid(p.layer, (int) Math.floor(p.x + p.hw), (int) Math.floor(p.y + .3f))) p.die(this); } if (p.x > camX + wide() - p.hw) p.x = camX + wide() - p.hw; } }
        for (Ent e : ents()) if (e.type.equals("zone") && e.from.get("kind").equals("camera") && inside(e, q)) { float w = e.from.num("w"), h = e.from.num("h"); tx = w <= wide() * 2 ? e.x + w / 2 : Math.max(e.x + wide(), Math.min(e.x + w - wide(), tx)); ty = h <= high() * 2 ? e.y + h / 2 : Math.max(e.y + high(), Math.min(e.y + h - high(), ty)); }
        tx = a.w <= wide() * 2 ? a.w / 2f : Math.max(wide(), Math.min(a.w - wide(), tx));
        ty = a.h <= high() * 2 ? a.h / 2f : Math.max(high() - (a.skin != null ? 0 : .6f), Math.min(a.h - high(), ty));
        if (now) { zoom = tall(); camX = oldX = tx; camY = oldY = ty; camZ = oldZ = z; scroll = 0; return; }
        float dx = (tx - camX) * (solo ? .09f : .07f);
        camX += scroll > 0 ? tx - camX : Math.max(-.6f, Math.min(.6f, dx));
        camY += Math.max(-.5f, Math.min(.5f, (ty - camY) * (q.vy < -.25f ? .16f : .07f)));
        camZ += (z - camZ) * .12f;
        if (!solo && done == null) for (Player p : players) if (p.mode == Player.Mode.PLAY && p != q && (Math.abs(p.x - camX) > wide() + 3 || p.y < camY - high() - 4) && q.grounded) { p.mode = Player.Mode.BUBBLE; p.modeT = 0; }
    }
}
