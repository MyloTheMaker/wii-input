package dev.padventure.game;

/** Somebody playing. */
public final class Player extends Body {
    public enum Mode { PLAY, WARP, HOP, CLIMB, RAIL, LOOP, CANNON, ROPE, BUBBLE, DEAD, WIN }
    /** who it is: 0 is you, the others come with the mod. Each moves a little differently. */
    public static final String[] WHO = {"You", "Pip", "Moss", "Cinder", "Juno", "Volta", "Gizmo", "Tock", "Nimbus", "Socket", "Goldie", "Glitch"};
    public static final String[] TRAIT = {"Good at everything", "Falls slowly", "Jumps high, stops slowly", "Runs fast", "Never slips", "Up to full speed in no time", "Throws one more", "Safe for longer after a hit", "One more jump in the air", "Breaks blocks, however small", "Every coin counts twice", "Spin in the air: blinks ahead"};
    public final int slot;
    public int who, hat, trail;
    public Mode mode = Mode.PLAY;
    public Power power = Power.SMALL;
    public Badge badge = Badge.NONE;
    public String reserve = "";
    public Ctl in = new Ctl();
    /** rolling along in a shell */
    public boolean shell;
    public int blimp;
    public boolean left, crouch, roll, swim, slide, pound, twirl, puffed, saved;
    public int safe, star, giant, coyote, buffer, spin, spinWait, rev, shot, modeT, throwT, puffs, chain, combo, dead, air, step, skid, landT, dash, groundT, climbT, wallT, kicked;
    public Foe holds;
    /** who you're riding on, and how long it can still flutter */
    public Gadget mount; public int flutter;
    public Spawn warp; public int warpArea;
    public Ent on;
    public float along, speed, turn, fromX, fromY, toX, toY, fromZ;
    private float jumpHold;
    /** in the original's way of moving: off a wall and not steering yet, and how long the propeller still pulls */
    private boolean off; private int prop;

    public Player(int slot, int who) { this.slot = slot; this.who = who; player = true; hw = .3f; h = .9f; }
    public boolean live() { return mode != Mode.DEAD && mode != Mode.BUBBLE; }
    public boolean small() { return power == Power.SMALL || power == Power.MINI; }
    public boolean giant() { return giant > 0; }
    public float scale() { return giant > 0 ? 2.6f * Math.min(1, Math.min(giant, 30) / 30f * .6f + .4f) : power == Power.MINI ? .5f : power == Power.SMALL ? .72f : 1.02f; }
    private float tall() { return mount != null ? 1.62f + (small() ? 0 : .5f) : giant > 0 ? 4.2f : power == Power.MINI ? .5f : power == Power.SMALL ? .92f : crouch || roll || shell ? .92f : 1.72f; }
    private boolean fits(Sim s, float h) { for (int c = (int) Math.floor(x - hw + .03f); c <= (int) Math.floor(x + hw - .03f); c++) for (int r = (int) Math.floor(y + .4f); r <= (int) Math.floor(y + h - .02f); r++) if (s.solid(layer, c, r)) return false; return true; }
    private void size(Sim s) { hw = giant > 0 ? 1.1f : power == Power.MINI ? .2f : .3f; h = tall(); }
    /** going fast enough to knock things over */
    public boolean rolling() { return (roll || shell) && Math.abs(vx) > .06f; }
    public boolean mighty() { return star > 0 || giant > 0; }

    /** An item: takes it now, or keeps it for later. */
    public void take(Sim s, String item) {
        s.score += 1000;
        if (item.equals("star")) { star = 600; s.fx("star", x, y + .8f, layer); return; }
        if (item.equals("giant")) { giant = 540; size(s); s.fx("grow", x, y + .8f, layer); return; }
        if (item.equals("balloon")) { blimp = 560; roll = crouch = pound = false; s.fx("grow", x, y + .8f, layer); return; }
        Power n = Power.by(item);
        if (n == null) return;
        if (n == Power.BIG && power != Power.SMALL && power != Power.MINI) { if (reserve.isEmpty()) reserve = "heart"; s.fx("keep", x, y + .8f, layer); return; }
        if (!small() && power != Power.BIG && n != power) reserve = power.item; else if (power == Power.BIG && reserve.isEmpty()) reserve = "heart";
        power = n;
        size(s);
        if (!fits(s, h)) { crouch = true; size(s); }
        safe = Math.max(safe, 40);
        s.fx("grow", x, y + .8f, layer);
    }
    public void hurt(Sim s) {
        if (safe > 0 || star > 0 || giant > 0 || mode != Mode.PLAY && mode != Mode.CLIMB && mode != Mode.RAIL) return;
        if (mount != null) { Gadget g = mount; mount = null; g.rider = null; g.used = false; g.going = true; g.wait = 60; g.vy = .15f; g.left = !left; safe = 100; vy = .22f; s.fx("hurt", x, y + .8f, layer); size(s); return; }
        if (power == Power.SHELL && (crouch && grounded || shell)) { if (kicked == 0) s.fx("clang", x, y + .4f, layer); kicked = 12; return; }
        drop(s, false); blimp = 0; shell = false;
        if (small()) { die(s); return; }
        power = power == Power.BIG ? Power.SMALL : Power.BIG;
        safe = who == 7 ? 240 : 130;
        s.fx("hurt", x, y + .8f, layer);
        size(s);
    }
    public void die(Sim s) {
        if (mode == Mode.DEAD || mode == Mode.WIN || s.done != null) return;
        drop(s, false);
        mode = Mode.DEAD; modeT = 0; mount = null; vx = 0; vy = .3f; power = Power.SMALL; star = giant = blimp = 0; shell = false; size(s);
        s.fx("die", x, y + .5f, layer);
    }
    void drop(Sim s, boolean kick) {
        if (holds == null) return;
        Foe f = holds; holds = null; f.held = null; f.y = Math.max(f.y, y + .02f);
        f.x = x;
        if (kick) { f.kick(s, this, left ? -1 : 1); throwT = 14; }
        else { f.vx = 0; f.vy = 0; }
    }

    void tick(Sim s) {
        if (in == null) in = new Ctl();
        if (safe > 0) safe--; if (star > 0) star--; if (spin > 0) spin--; if (spinWait > 0) spinWait--; if (shot > 0) shot--; if (throwT > 0) throwT--; if (landT > 0) landT--; if (kicked > 0) kicked--;
        if (giant > 0) { giant--; if (giant == 0) { size(s); safe = 90; } }
        modeT++;
        z += (layer - z) * (mode == Mode.HOP ? 0 : .25f);
        if (in.hit(Ctl.ITEM) && !reserve.isEmpty() && live() && mode != Mode.WIN) { Item i = new Item(reserve, null); i.dropped = true; i.at(s.camX, s.camY + 6, layer); s.add(i); reserve = ""; s.fx("keep", i.x, i.y, layer); }
        switch (mode) {
            case PLAY -> play(s);
            case WARP -> { }
            case HOP -> {
                float t = Math.min(1, modeT / 46f), q = t * t * (3 - 2 * t);
                x = fromX + (toX - fromX) * q; y = fromY + (toY - fromY) * q + (float) Math.sin(t * Math.PI) * 5; z = fromZ + (layer - fromZ) * q;
                if (t >= 1) { mode = Mode.PLAY; vy = 0; vx = 0; safe = Math.max(safe, 30); landT = 8; s.fx("land", x, y, layer); }
            }
            case CLIMB -> climb(s);
            case ROPE -> rope(s);
            case RAIL -> rail(s);
            case LOOP -> loop(s);
            case CANNON -> {
                Gadget g = (Gadget) on;
                x = g.x; y = g.y; vx = vy = 0;
                if (in.hit(Ctl.JUMP) || in.hit(Ctl.OK) || modeT > 600) { double a = Math.toRadians(g.angle()); float p = g.from.num("power"); vx = (float) Math.cos(a) * p; vy = (float) Math.sin(a) * p; dash = 40; mode = Mode.PLAY; grounded = false; air = 30; left = vx < 0; g.age = 1; g.wait = 30; s.fx("cannon", x, y + .5f, layer); }
            }
            case BUBBLE -> {
                Player l = s.leader();
                if (l != null) { layer = l.layer; x += Math.max(-.16f, Math.min(.16f, (l.x + (slot - 1.5f) * 1.6f - x) * .04f)); y += Math.max(-.16f, Math.min(.16f, (l.y + 2.4f + (float) Math.sin(modeT * .06f) * .7f - y) * .04f)); if (in.has(Ctl.JUMP)) { x += (l.x - x) * .05f; y += (l.y + .5f - y) * .05f; }
                    if (modeT > 50 && Math.hypot(l.x - x, l.y + .5f - y) < 1.15f) { mode = Mode.PLAY; safe = 120; vx = vy = 0; at(l.x, l.y + .05f, l.layer); s.fx("pop", x, y + .5f, layer); } }
            }
            case DEAD -> { if (modeT > 24) { vy -= .014f; y += vy; } if (modeT == 100) s.lose(this); }
            case WIN -> { vy = Math.max(-.3f, vy - .02f); vx = modeT > 50 && s.boss == null ? .07f : 0; if (vx != 0) left = false; step(s); }
        }
        if (vx != 0) this.step += Math.max(1, Math.round(Math.abs(vx) * 100));
    }

    private boolean under(Sim s, Tile t) { return s.tile(layer, (int) Math.floor(x), (int) Math.floor(y + h * .45f)) == t; }

    private void play(Sim s) {
        boolean jump = in.hit(Ctl.JUMP), run = in.has(Ctl.RUN);
        int col = (int) Math.floor(x);
        Tile here = s.tile(layer, col, (int) Math.floor(y + h * .45f)), feet = s.tile(layer, col, (int) Math.floor(y + .08f));
        boolean wet = s.wet(layer, col, (int) Math.floor(y + h * .45f));
        if (wet != swim) { swim = wet; s.fx("splash", x, y + .4f, layer); pound = false; if (!wet && vy > 0 && in.has(Ctl.JUMP)) vy = Math.max(vy, .27f); }
        boolean sunk = feet == Tile.SAND;
        if (blimp > 0) {
            blimp--; swim = wet; roll = crouch = pound = shell = false; grounded = false; size(s);
            vx += (in.x * .11f - vx) * .06f; vy += ((in.has(Ctl.UP) || in.has(Ctl.JUMP) ? .1f : in.has(Ctl.DOWN) ? -.1f : (float) Math.sin(blimp * .08f) * .012f) - vy) * .07f;
            if (Math.abs(in.x) > .1f) left = in.x < 0;
            step(s); grounded = false; grid(s); if (y < -2.2f) die(s); if (blimp == 0) { s.fx("pop", x, y + .6f, layer); vy = Math.max(vy, .1f); }
            return;
        }
        float low = s.effect("moon") || s.moonAt(this) ? .45f : 1;
        // ------------------------------------------------ down: crouch, roll, slide
        boolean down = in.has(Ctl.DOWN) && holds == null && mount == null;
        Feel feel = giant > 0 ? null : Feel.on(s);
        if (feel != null && grounded && !wet) {
            boolean belly = power == Power.SEAL && Math.abs(vx) > .08f;
            if (down && !roll && (slope != 0 || belly && !crouch)) { roll = true; crouch = false; s.fx("roll", x, y, layer); } else if (!roll) crouch = down;
            if (roll && slope == 0 && (!down || Math.abs(vx) < .03f)) { roll = false; crouch = down; }
        } else if (grounded && !wet) {
            if (down && !crouch && !roll) { if (Math.abs(vx) > .13f || slope != 0) { roll = true; if (slope != 0 && Math.abs(vx) < .05f) vx = -Math.signum(slope) * .06f; s.fx("roll", x, y, layer); } else crouch = true; }
            if (crouch && slope != 0 && down) { crouch = false; roll = true; }
            if (roll && (Math.abs(vx) < .025f && slope == 0)) { roll = false; crouch = down; }
            if (roll && !down && Math.abs(vx) < .15f && slope == 0) roll = false;
            if (crouch && !down) { crouch = false; if (rev > 0) { roll = true; vx = (left ? -1 : 1) * (.2f + Math.min(rev, 5) * .055f); dash = 30; rev = 0; s.fx("dash", x, y, layer); } }
            if (crouch && in.hit(Ctl.SPIN)) { rev = Math.min(5, rev + 1); spinWait = 4; s.fx("rev", x, y, layer); }
        } else if (wet) { crouch = false; roll = false; }
        else if (!down && crouch) crouch = false;
        // the shell suit: fast enough, and in you go
        if (power == Power.SHELL && !shell && dash > 60 && run && grounded && !wet && !roll && !crouch && holds == null) { shell = true; vx = Math.signum(vx) * .23f; s.fx("roll", x, y, layer); }
        if (shell && (!run || wet || power != Power.SHELL)) shell = false;
        float full = tall();
        if (full > h && !fits(s, full)) { crouch = power != Power.SMALL; } 
        size(s);
        // ------------------------------------------------ sideways
        float most = .095f, more = .0042f;
        if (run) { most = .165f; more = .0052f; }
        if (who == 3) most *= 1.09f;
        if (grounded && run && Math.abs(vx) > .155f) dash = Math.min(90, dash + (badge == Badge.DASH ? 3 : who == 5 ? 2 : 1)); else if (grounded && dash > 0 && Math.abs(vx) < .14f) dash = Math.max(0, dash - 4);
        if (run && dash > 60) most = badge == Badge.DASH ? .24f : .212f;
        if (power == Power.MINI) most *= .92f;
        if (giant > 0) most = Math.min(most, .15f);
        boolean seal = power == Power.SEAL;
        if (wet) { most = seal ? .17f : Math.min(most, .11f); more = seal ? .008f : .0032f; }
        if (sunk) most = .04f;
        boolean slippy = grounded && floor == Tile.ICE.ordinal() && who != 4 && !seal;
        if (slippy) more *= .45f;
        float stick = crouch && grounded ? 0 : in.x;
        if (feel != null && !shell) side(s, feel, stick, run, wet, sunk, grounded && floor == Tile.ICE.ordinal() && !seal);
        else if (shell) { float d = vx < 0 ? -1 : 1; vx = d * .23f; left = d < 0; dash = 90; }
        else if (roll && grounded) {
            vx -= slope * .0062f; // hills push
            vx *= slope == 0 ? seal ? .998f : .994f : .999f;
            if (stick * vx < 0) vx *= .97f;
        } else {
            if (grounded && slope != 0) vx -= slope * (Math.abs(stick) > .1f ? .0011f : Math.abs(slope) > .8f ? .0008f : 0);
            if (Math.abs(stick) > .1f) {
                float want = stick * most;
                if (vx * stick < 0 && grounded) { vx += Math.signum(stick) * (slippy ? .0035f : .0125f); if (Math.abs(vx) > .07f) { skid = 6; if (age++ % 6 == 0) s.fx("skid", x, y, layer); } }
                else if (Math.abs(vx) < Math.abs(want)) { vx += Math.signum(stick) * more * (vx * stick < 0 ? 2 : Math.abs(vx) < .05f ? 1.5f : 1); if (Math.abs(vx) > Math.abs(want) && Math.signum(vx) == Math.signum(want)) vx = want; }
                else if (Math.abs(vx) > Math.abs(want) + .002f) vx *= grounded ? (slope * vx < 0 ? .998f : .985f) : .997f;
                if (grounded || !(spin > 0)) left = stick < 0;
            } else if (grounded) { float stop = slippy ? .0012f : who == 2 ? .0035f : .0065f; vx = Math.abs(vx) < stop ? 0 : vx - Math.signum(vx) * stop; }
            else vx *= .993f;
        }
        if (skid > 0) skid--;
        vx = Math.max(-.56f, Math.min(.56f, vx));
        if (feet == Tile.DASH_R || feet == Tile.DASH_L) { int d = feet == Tile.DASH_R ? 1 : -1; if (vx * d < .4f) s.fx("dash", x, y, layer); vx = d * .42f; left = d < 0; dash = 90; }
        float push = grounded && floor == Tile.BELT_R.ordinal() ? .05f : grounded && floor == Tile.BELT_L.ordinal() ? -.05f : 0;
        // ------------------------------------------------ jumping
        if (grounded) { coyote = 7; air = 0; puffs = 0; twirl = false; puffed = false; groundT++; if (groundT > 14) chain = 0; combo = roll ? combo : 0; } else { if (coyote > 0) coyote--; air++; groundT = 0; }
        if (jump) buffer = 8; else if (buffer > 0) buffer--;
        slide = false;
        if (wallT != 0) wallT -= Integer.signum(wallT);
        if (wet) {
            if (jump) { vy = feel != null ? grounded ? 1.25f / 16 : Math.min(1.8f / 16, vy + 1 / 16f) : in.has(Ctl.UP) ? .15f : .115f; s.fx("swim", x, y + .5f, layer); landT = 0; }
            if (seal) { float to = in.has(Ctl.UP) || in.has(Ctl.JUMP) ? .13f : in.has(Ctl.DOWN) ? -.13f : 0; vy += (to - vy) * .16f + .0035f; }
            boolean top = !s.wet(layer, col, (int) Math.floor(y + h * .45f + .6f));
            if (jump && top) vy = .3f;
            vy = Math.max(in.has(Ctl.DOWN) ? -.12f : -.055f, vy - .0035f);
        } else if (sunk) { vy = Math.max(-.012f, vy - .004f); if (jump) { vy = .16f; s.fx("jump", x, y, layer); } }
        else {
            drop = dropT > 0; if (dropT > 0) dropT--;
            if (jump && crouch && grounded && Tile.of(floor).oneway && badge != Badge.LEAP) { dropT = 9; drop = true; buffer = 0; coyote = 0; crouch = false; }
            if (feel != null) up(s, feel, jump, low);
            else {
            if (buffer > 0 && coyote > 0) {
                boolean leap = badge == Badge.LEAP && crouch;
                chain = Math.abs(vx) > .11f && groundT < 12 && chain < 3 ? chain + 1 : 1;
                vy = .285f + Math.min(.035f, Math.abs(vx) * .16f) + (chain == 3 ? .05f : 0) + (who == 2 ? .018f : 0) + (power == Power.MINI ? -.01f : 0);
                if (leap) { vy = .42f; vx = 0; }
                if (ride != null) vy += Math.max(0, ride.y - ride.py) * .6f;
                if (roll) vy = Math.max(vy, .29f);
                if (slope != 0) vy += Math.max(0, slope * vx) * .5f;
                coyote = buffer = 0; grounded = false; ride = null; rev = 0;
                y += .02f;
                s.fx(chain == 3 ? "jump3" : power == Power.MINI ? "jumpmini" : "jump", x, y, layer);
            } else if (jump && !grounded && !pound) {
                // off a wall
                int w = wallAt(s);
                if (w != 0 && holds == null && giant == 0) { boolean up = badge == Badge.CLIMB && !puffed && in.x * w > 0; vy = up ? .33f : .285f; vx = up ? 0 : -w * .135f; if (!up) { left = w > 0; wallT = 9; } else puffed = true; buffer = 0; roll = false; s.fx("walljump", x + w * hw, y + .5f, layer); }
                else if (power == Power.WING && holds == null && puffs < 4) { vy = .19f; puffs++; s.fx("flap", x, y + .5f, layer); buffer = 0; }
                else if (who == 8 && !puffed && power != Power.WING) { vy = .27f; puffed = true; s.fx("puff", x, y, layer); buffer = 0; }
                else if (badge == Badge.PUFF && puffs < 3) { vy = .22f - puffs * .02f; puffs++; s.fx("puff", x, y, layer); buffer = 0; }
            }
            // ------------------------------------------------ in the air
            boolean hold = in.has(Ctl.JUMP);
            if (mount != null) { if (grounded) flutter = 46; else if (hold && vy < 0 && flutter > 0) { flutter--; vy += .021f; if (flutter % 8 == 0) s.fx("flap", x, y, layer); } }
            boolean lifts = holds != null && holds.kindIs("rotor");
            float g = vy > 0 ? hold ? .0103f : .026f : .0155f, fall = -.36f;
            if (Math.abs(vy) < .03f && hold) g *= .6f;
            if (power == Power.MINI) { g *= .72f; fall = -.2f; }
            if (who == 1 && vy < 0) { fall = -.26f; g *= .85f; }
            if (pound) { g = .05f; fall = -.5f; if (landT > 0) { g = 0; vy = 0; } }
            else if (hold && vy < 0 && (lifts || badge == Badge.FLOAT || power == Power.WING || power == Power.ROTOR)) { fall = -.075f; twirl = true; }
            else if (spin > 0 && !grounded) { fall = -.06f; }
            int w = wallAt(s);
            if (!grounded && vy < 0 && w != 0 && in.x * w > .3f && !pound && holds == null && giant == 0) { slide = true; fall = Math.max(fall, -.075f); left = w > 0; if (air % 7 == 0) s.fx("skid", x + w * hw, y + .2f, layer); }
            float blow = s.wind(this);
            if (blow != 0) g -= blow;
            vy = Math.max(fall * (low < 1 ? .6f : 1), vy - g * low);
            if (vy < fall && !pound) vy = fall;
            vy = Math.min(vy, .75f);
            }
            // ------------------------------------------------ straight down
            if (in.hit(Ctl.DOWN) && !grounded && !pound && holds == null && air > 6 && !roll) { pound = true; landT = 13; vx = 0; vy = 0; spin = 0; s.fx("pound", x, y + .5f, layer); }
            if (pound && in.has(Ctl.UP)) pound = false;
        }
        // ------------------------------------------------ the spin
        if (in.hit(Ctl.SPIN) && holds != null && holds.kindIs("rotor") && !wet && puffs == 0) { vy = .5f; puffs = 1; grounded = false; coyote = 0; ride = null; y += .02f; spin = 22; s.fx("rotor", x, y + 1, layer); }
        if (in.hit(Ctl.SPIN) && mount != null) { Gadget g = mount; mount = null; g.rider = null; g.used = false; g.wait = 40; vy = .3f; grounded = false; spinWait = 10; size(s); s.fx("jump", x, y, layer); }
        if (mount != null && in.hit(Ctl.RUN)) { mount.lick(); s.fx("gulp", x, y + .8f, layer); }
        if (in.hit(Ctl.SPIN) && spinWait == 0 && !crouch && !pound && holds == null && mount == null) {
            if (power == Power.ROTOR && !wet && puffs == 0) { if (feel != null) prop = 38; vy = feel != null ? .5f / 16 : .47f; puffs = 1; grounded = false; coyote = 0; ride = null; y += .02f; roll = false; s.fx("rotor", x, y + 1, layer); }
            if (who == 11 && !grounded && !twirl) { float d = left ? -1 : 1, to = x; for (float q = .2f; q <= 3; q += .2f) { boolean ok = true; for (int r = (int) Math.floor(y + .05f); r <= (int) Math.floor(y + h - .05f); r++) if (s.solid(layer, (int) Math.floor(x + d * (q + hw)), r)) ok = false; if (!ok) break; to = x + d * q; } s.fx("blink", x, y + .5f, layer); x = to; s.fx("blink", x, y + .5f, layer); }
            boolean hop = feel != null && grounded && !wet; spin = feel == null || wet ? 22 : hop ? 30 : 14; spinWait = grounded ? 26 : 34; if (hop) { vy = (Feel.JUMP - .4f) / 16; grounded = false; coyote = 0; ride = null; y += .02f; } s.fx("spin", x, y + .5f, layer);
            if (feel == null && !grounded && !wet && !twirl) { vy = Math.max(vy, .115f); twirl = true; }
            if (wet) vx = (left ? -1 : 1) * .2f;
        }
        if (pound && landT > 0) { vx = 0; }
        // ------------------------------------------------ hands
        if (in.hit(Ctl.RUN) && holds == null && !crouch && mount == null) use(s);
        if (holds != null) { if (!in.has(Ctl.RUN)) drop(s, !in.has(Ctl.DOWN)); else if (holds.gone) holds = null; }

        boolean was = grounded;
        float fell = vy, before = y;
        boolean mini = power == Power.MINI || seal && rolling() || rolling() && Math.abs(vx) > .3f;
        if (push != 0) { float v = vx; vx += push; step(s); if (vx != 0 || wall == 0) vx = v; } else step(s);
        if (shell && wall != 0) { int d = wall; s.side(this, d); s.fx("clang", x + d * hw, y + .4f, layer); vx = -d * .23f; left = d > 0; }
        // light or fast enough to stay on top of the water
        if (mini && !wet && !grounded && vy <= 0 && Math.abs(vx) > .07f) { int r = (int) Math.floor(y); if (s.wet(layer, (int) Math.floor(x), r) && before >= r + .98f) { y = r + 1; vy = 0; grounded = true; if (age++ % 5 == 0) s.fx("skim", x, y, layer); } }
        if (!was && grounded) {
            if (pound) { land(s); }
            else { if (fell < -.12f) s.fx("land", x, y, layer); if (floor == Tile.SLIME.ordinal()) { vy = Math.min(.44f, Math.max(.16f, -fell * (in.has(Ctl.JUMP) ? 1.12f : .85f))); grounded = false; s.fx("boing", x, y, layer); } landT = 6; }
            if (roll && !in.has(Ctl.DOWN) && slope == 0) roll = false;
        }
        if (grounded && floor == Tile.NOTE.ordinal()) { vy = in.has(Ctl.JUMP) ? .43f : .24f; grounded = false; coyote = 0; s.nudge(this); s.fx("note", x, y, layer); }
        if (grounded && floor == Tile.FLIP.ordinal()) { for (int c = (int) Math.floor(x - hw + .05f); c <= (int) Math.floor(x + hw - .05f); c++) if (s.tile(layer, c, (int) Math.floor(y - .1f)) == Tile.FLIP) s.pound(this, c, (int) Math.floor(y - .1f)); vy = .16f; grounded = false; }
        if (pound && wet) pound = false;
        // ------------------------------------------------ the grid
        grid(s);
        if (y < -2.2f) {
            if (badge == Badge.GUARD && !saved) { saved = true; vy = .62f; y = -2; s.fx("boing", x, y, layer); }
            else die(s);
        }
        // ------------------------------------------------ ways in
        if (mode == Mode.PLAY && s.done == null) {
            if (climbT == 0 && holds == null && mount == null && !crouch) for (Ent e : s.ents()) if (e.type.equals("rope") && e.layer == layer && ((Gadget) e).wait == 0 && !grounded) { Gadget g = (Gadget) e; float l = g.from.num("len"); for (float k = 1; k <= l; k += .4f) if (Math.abs(g.x + Math.sin(g.turn) * k - x) < .4f && Math.abs(g.y - Math.cos(g.turn) * k - y - h * .7f) < .4f) { mode = Mode.ROPE; modeT = 0; on = g; along = k; g.part += 0; vx = vy = 0; pound = roll = false; s.fx("grab", x, y + .6f, layer); return; } }
            if (in.has(Ctl.UP) && (under(s, Tile.VINE) || under(s, Tile.NET)) && holds == null && mount == null && climbT == 0) { mode = Mode.CLIMB; modeT = 0; vx = vy = 0; roll = pound = crouch = false; }
            if (climbT > 0) climbT--;
        }
    }
    /** the original's way of running: a speed to get to, and how fast it's got to */
    private void side(Sim s, Feel f, float stick, boolean run, boolean wet, boolean sunk, boolean ice) {
        int st = star > 0 ? 1 : 0, d = stick > .3f ? 1 : stick < -.3f ? -1 : 0, on = ice ? 1 : 0, steep = grounded ? Feel.steep(slope) : 0; float v = vx * 16, a = Math.abs(v), low = f.speed[st][0], mid = f.speed[st][1], high = f.speed[st][2], want, by; float going = Math.signum(v);
        if (grounded || wet) { off = false; dash = 0; }
        if (sunk) { want = d * .5f; by = 1; if (a > .5f || v * d < 0) v = want; }
        else if (wet) { boolean seal = power == Power.SEAL; want = d * (grounded && !seal ? Feel.WADE : seal ? 2 : Feel.SWIM) * (run && !seal ? 1.2f : 1); by = seal ? .08f : .04f; }
        else if (off) { want = v; by = 0; }
        else if (dash > 0 && a > high) { want = v; by = 0; } // shot out of a cannon
        else if (roll && grounded) {
            boolean belly = power == Power.SEAL && slope == 0; want = belly ? going * (high + 1) : steep == 0 ? 0 : -Math.signum(slope) * Feel.SLIDE; by = belly ? .1f : steep == 0 ? .09f : Feel.GO[steep][Feel.way(slope, going == 0 ? -slope : going)] * (d == 0 ? 1 : Feel.KEY[Feel.way(slope, d)]); if (ice) by *= .375f;
        } else if (grounded && d == 0) {
            float[] c = f.change[st][on]; want = ice && steep > 0 ? -Math.signum(slope) * Feel.SLIP[steep] : 0; by = steep > 0 ? Feel.STOP[steep][Feel.way(slope, going)] : v * (left ? -1 : 1) < 0 ? c[2] : a < low ? c[1] : c[0]; if (ice && steep > 0) by *= .375f; if (ice && a < .5f) by = .004f;
        } else if (grounded) {
            float[] c = f.change[st][on]; want = d * (run ? high : low) * Feel.MOST[steep][Feel.way(slope, d)];
            if (v * d < 0) { by = f.turn[on][st][steep == 0 ? 0 : Feel.way(slope, going) == 1 ? 1 : 2]; if (a > 1) { skid = 6; if (age++ % 6 == 0) s.fx("skid", x, y, layer); } }
            else if (steep > 0) { by = Feel.GO[steep][Feel.way(slope, d)] * Feel.KEY[Feel.way(slope, d)]; if (ice) by *= .375f; }
            else { float w = Math.abs(want); by = a > high ? .75f : a < .5f ? c[4] : a < low ? run ? c[6] : c[5] : a < mid ? w < mid ? c[0] : c[7] : w < mid ? c[0] : c[8]; }
        } else if (d != 0) {
            float[] c = f.air[st]; want = a >= high || run ? d * high : a > low ? d * a : d * low; by = v * d < 0 ? c[6] : a < .5f ? c[1] : a < low ? run ? c[3] : c[2] : a < mid ? c[4] : c[5];
        } else { want = 0; by = f.air[st][0]; }
        v = v < want ? Math.min(v + by, want) : Math.max(v - by, want); if (!grounded && !wet && dash == 0 && !off) v = Math.max(-high, Math.min(high, v)); vx = v / 16;
        if (d != 0 && !off && (grounded || spin <= 0)) left = d < 0;
    }
    /** and its way of jumping and falling */
    private void up(Sim s, Feel f, boolean jump, float low) {
        boolean mini = power == Power.MINI, hold = in.has(Ctl.JUMP); float v = vx * 16;
        if (grounded) prop = 0;
        if (buffer > 0 && coyote > 0) {
            chain = groundT <= 8 && chain > 0 && chain < 3 && holds == null && Math.abs(v) >= Math.min(3, f.speed[star > 0 ? 1 : 0][2]) - .02f ? chain + 1 : 1; if (roll) roll = false;
            vy = f.jump(v, star > 0, chain == 3, mini) / 16; if (ride != null) { vy += Math.max(0, ride.y - ride.py); } coyote = buffer = 0; grounded = false; ride = null; rev = 0; y += .02f; s.fx(chain == 3 ? "jump3" : mini ? "jumpmini" : "jump", x, y, layer);
        } else if (jump && !grounded && !pound) {
            int w = wallAt(s); if (w != 0 && holds == null) { vy = Feel.WALL_UP * (mini ? .8125f : 1) / 16; vx = -w * Feel.WALL_OUT / 16; left = w > 0; off = true; wallT = 9; buffer = 0; roll = false; prop = 0; s.fx("walljump", x + w * hw, y + .5f, layer); }
            else if (power == Power.WING && holds == null && puffs < 4) { vy = .19f; puffs++; s.fx("flap", x, y + .5f, layer); buffer = 0; }
        }
        if (grounded) { vy = Math.max(Feel.FALL / 16, vy + f.pull[mini ? 1 : 0][0] / 16); return; }
        if (vy <= 0) off = false;
        if (mount != null && hold && vy < 0 && flutter > 0) { flutter--; vy += .021f; if (flutter % 8 == 0) s.fx("flap", x, y, layer); } 
        float u = vy * 16, fall = mini ? -2.5f : Feel.FALL, g = f.fall(u, hold, mini);
        if (prop > 0) { prop--; u += Math.max(-.7f, Math.min(.7f, 3 - u)); g = 0; twirl = true; if (vy <= 0 && prop < 36) { prop = 0; u = 0; } }
        else if (pound) { g = landT > 0 ? 0 : -1.2f; fall = Feel.POUND; if (landT > 0) u = 0; }
        else if (power == Power.ROTOR && puffs > 0 || holds != null && holds.kindIs("rotor") && hold && u < 0) { twirl = true; g = u > 0 ? -.25f : -.1f; fall = hold ? -.75f : -1.5f; }
        else if (spin > 0 && u < 0) { float k = Math.max(.1f, Math.min(1, Math.abs(u * .15f))); u = Math.min(0, u + k); g = 0; }
        else if (hold && u < 0 && power == Power.WING) { fall = -1.2f; twirl = true; }
        int w = wallAt(s); if (vy < 0 && w != 0 && in.x * w > .3f && !pound && prop == 0 && holds == null) { slide = true; fall = Math.max(fall, mini ? -.75f : Feel.WALL); left = w > 0; if (air % 7 == 0) s.fx("skid", x + w * hw, y + .2f, layer); }
        g += s.wind(this) * 16; u += g * low; if (u < fall) u = pound ? fall : Math.min(fall, u + .75f); vy = Math.min(u, 12) / 16;
    }
    private int wallAt(Sim s) {
        if (grounded) return 0;
        for (int d = -1; d <= 1; d += 2) { int c = (int) Math.floor(x + d * (hw + .09f)); if (s.solid(layer, c, (int) Math.floor(y + .15f)) && s.solid(layer, c, (int) Math.floor(y + h * .7f)) && c >= 0 && c < s.here().w) return d; }
        return 0;
    }
    /** a ground pound arrives */
    private void land(Sim s) {
        s.fx("slam", x, y, layer);
        s.shake = giant > 0 ? 18 : 9;
        landT = 0;
        boolean on = false;
        for (int c = (int) Math.floor(x - hw); c <= (int) Math.floor(x + hw); c++) { int r = (int) Math.floor(y - .1f); Tile t = s.tile(layer, c, r); if (t.breaks || t == Tile.SWITCH) { s.pound(this, c, r); on |= power == Power.DRILL && (t == Tile.CRACKED || t == Tile.BRICK) || giant > 0; } }
        s.quake(this);
        if (on) { pound = true; grounded = false; vy = -.3f; landT = 0; } else { pound = false; landT = 8; }
    }
    private void use(Sim s) {
        for (Ent e : s.ents()) if (e instanceof Foe f && f.canHold() && f.layer == layer && Math.abs(f.x - x) < hw + f.hw + .28f && f.y < y + h && f.y + f.h > y - .1f) { holds = f; f.held = this; f.quiet = 0; s.fx("grab", x, y + .5f, layer); return; }
        int d = left ? -1 : 1;
        switch (power) {
            case FIRE, ICE, SEAL -> { if (shot == 0 && s.shots(slot) < (badge == Badge.TWIN ? 4 : 2) + (who == 6 ? 1 : 0)) { Shot b = new Shot(power == Power.FIRE ? "ember" : "frost", this); b.at(x + d * .4f, y + h * .55f, layer); b.vx = d * (.2f + Math.abs(vx) * .3f); b.vy = -.05f; s.add(b); shot = badge == Badge.TWIN ? 7 : 14; throwT = 14; s.fx("throw", b.x, b.y, layer); } }
            case HAMMER -> { if (shot == 0 && s.shots(slot) < (badge == Badge.TWIN ? 4 : 2) + (who == 6 ? 1 : 0)) { Shot b = new Shot("hammer", this); b.at(x + d * .3f, y + h * .8f, layer); b.vx = d * .13f + vx * .7f; b.vy = in.has(Ctl.UP) ? .36f : .27f; s.add(b); shot = 16; throwT = 14; s.fx("throw", b.x, b.y, layer); } }
            case BOMB -> { if (shot == 0 && s.shots(slot) < (badge == Badge.TWIN ? 2 : 1) + (who == 6 ? 1 : 0)) { Shot b = new Shot("bomb", this); b.at(x + d * .4f, y + h * .6f, layer); b.vx = d * .12f + vx * .6f; b.vy = .2f; s.add(b); shot = 40; throwT = 14; s.fx("throw", b.x, b.y, layer); } }
            case MIMIC -> { if (shot == 0) { shot = 34; throwT = 24; s.fx("gulp", x + d, y + .6f, layer); for (Ent e : s.ents()) if (e instanceof Foe f && !f.boss() && f.layer == layer && (f.x - x) * d > -.2f && (f.x - x) * d < 3.6f && Math.abs(f.y + f.h / 2 - y - h / 2) < 1.5f) { f.gone = true; String g = f.gift(); s.fx("swallow", x, y + .6f, layer); s.score += 200; if (g != null) { reserve = "mimic"; power = Power.by(g); size(s); safe = 30; s.fx("grow", x, y + .8f, layer); } break; } } }
            default -> { }
        }
    }
    private void grid(Sim s) {
        boolean hurt = false;
        for (int c = (int) Math.floor(x - hw - .05f); c <= (int) Math.floor(x + hw + .05f); c++) for (int r = (int) Math.floor(y - .06f); r <= (int) Math.floor(y + h + .05f); r++) {
            Tile t = s.tile(layer, c, r);
            boolean in = c + 1 > x - hw && c < x + hw && r + 1 > y && r < y + h;
            if (giant > 0 && s.at(layer, c, r) != 0 && r >= Math.floor(y + .3f) && (t.solid && t != Tile.GROUND || t.hurts) && t != Tile.PIPE && t != Tile.HARD) { s.crush(layer, c, r); continue; }
            if (t == Tile.COIN && in) { s.set(layer, c, r, 0); s.coin(this, c + .5f, r + .5f); }
            else if (t == Tile.LAVA && in && y < r + .72f) { if (star == 0 && giant == 0 && mode == Mode.PLAY) { if (!small() && safe == 0) { hurt(s); vy = .38f; pound = false; } else if (safe == 0 || y < r - .3f) die(s); else vy = Math.max(vy, .3f); } }
            else if (t == Tile.SPIKES && c + .88f > x - hw && c + .12f < x + hw && r + .9f > y - .05f && r + .1f < y + h) hurt = true;
            else if (t == Tile.LOCK && s.keys > 0) { s.keys--; s.unlock(layer, c, r); }
        }
        if (badge == Badge.MAGNET) for (int c = (int) x - 2; c <= x + 2; c++) for (int r = (int) y - 1; r <= y + 3; r++) if (s.tile(layer, c, r) == Tile.COIN) { s.set(layer, c, r, 0); s.coin(this, c + .5f, r + .5f); }
        if (hurt && power != Power.DRILL || hurt && !pound) hurt(s);
    }
    private void climb(Sim s) {
        if (under(s, Tile.NET)) { net(s); return; }
        if (!under(s, Tile.VINE)) { boolean top = in.has(Ctl.UP); mode = Mode.PLAY; climbT = 10; vy = top ? .16f : 0; return; }
        x += (float) (Math.floor(x) + .5f - x) * .3f;
        float d = in.has(Ctl.UP) ? .075f : in.has(Ctl.DOWN) ? -.09f : 0;
        if (d > 0 && s.solid(layer, (int) Math.floor(x), (int) Math.floor(y + h + d))) d = 0;
        if (d < 0 && s.solid(layer, (int) Math.floor(x), (int) Math.floor(y + d))) { mode = Mode.PLAY; climbT = 10; return; }
        y += d; vx = vy = 0; grounded = false;
        if (d != 0) step += 6;
        if (in.x != 0) left = in.x < 0;
        if (in.hit(Ctl.JUMP)) { mode = Mode.PLAY; climbT = 16; vy = .26f; vx = in.x * .11f; s.fx("jump", x, y, layer); }
        grid(s);
    }
    /** a fence: every way is open */
    private void net(Sim s) {
        float v = in.has(Ctl.RUN) ? .1f : .062f, dx = Math.abs(in.x) > .3f ? Math.signum(in.x) * v : 0, dy = in.has(Ctl.UP) ? v : in.has(Ctl.DOWN) ? -v : 0; vx = vy = 0; grounded = false;
        if (dx != 0) { left = dx < 0; int c = (int) Math.floor(x + dx + Math.signum(dx) * hw); boolean ok = true; for (int r = (int) Math.floor(y + .05f); r <= (int) Math.floor(y + h - .05f); r++) ok &= !s.solid(layer, c, r); if (ok) x += dx; }
        if (dy < 0 && s.solid(layer, (int) Math.floor(x), (int) Math.floor(y + dy))) { mode = Mode.PLAY; climbT = 10; return; }
        if (dy > 0 && (s.solid(layer, (int) Math.floor(x), (int) Math.floor(y + h + dy)) || s.tile(layer, (int) Math.floor(x), (int) Math.floor(y + dy + h * .45f)) != Tile.NET && s.tile(layer, (int) Math.floor(x), (int) Math.floor(y + dy + h * .45f)) != Tile.VINE)) dy = 0; y += dy;
        if (dx != 0 || dy != 0) step += 6;
        if (in.hit(Ctl.JUMP)) { mode = Mode.PLAY; climbT = 16; vy = in.has(Ctl.DOWN) ? 0 : .27f; vx = in.x * .1f; s.fx("jump", x, y, layer); }
        grid(s);
    }
    private void rope(Sim s) {
        Gadget g = (Gadget) on; float l = g.from.num("len"); if (g.gone) { mode = Mode.PLAY; return; }
        if (in.has(Ctl.UP)) along = Math.max(.8f, along - .06f); if (in.has(Ctl.DOWN)) along = Math.min(l, along + .08f); x = g.x + (float) Math.sin(g.turn) * along; y = g.y - (float) Math.cos(g.turn) * along - h * .7f; vx = vy = 0; grounded = false; if (Math.abs(in.x) > .2f) left = in.x < 0;
        if (in.hit(Ctl.JUMP)) { mode = Mode.PLAY; climbT = 22; g.wait = 14; vy = .29f; vx = (x - px) * .9f + in.x * .1f; s.fx("jump", x, y, layer); }
        grid(s);
    }
    private void rail(Sim s) {
        float[] q = on.from.points();
        int seg = (int) along, n = q.length / 2 - 1;
        if (on.gone || seg < 0 || seg >= n) { mode = Mode.PLAY; return; }
        float ax = q[seg * 2], ay = q[seg * 2 + 1], bx = q[seg * 2 + 2], by = q[seg * 2 + 3], len = (float) Math.hypot(bx - ax, by - ay), lean = (by - ay) / len;
        speed -= lean * .0065f; speed = speed * .9995f; speed = Math.max(-.5f, Math.min(.5f, speed));
        if (Math.abs(speed) < .06f) speed = Math.signum(speed == 0 ? 1 : speed) * .06f;
        along += speed / len;
        vx = speed * (bx - ax) / len; vy = speed * lean;
        left = vx < 0; slope = Math.abs(bx - ax) < .01f ? 0 : (by - ay) / (bx - ax);
        if (modeT % 9 == 0) s.fx("grind", x, y, layer);
        boolean off = along < 0 || along >= n;
        float a = Math.max(0, Math.min(n - .0001f, along)); seg = (int) a; float f = a - seg;
        x = on.x + q[seg * 2] + (q[seg * 2 + 2] - q[seg * 2]) * f; y = on.y + q[seg * 2 + 1] + (q[seg * 2 + 3] - q[seg * 2 + 1]) * f;
        grid(s);
        if (mode != Mode.RAIL) return;
        if (in.hit(Ctl.JUMP)) { mode = Mode.PLAY; vy = Math.max(.27f, vy + .27f); wallT = 0; climbT = 12; kicked = 12; s.fx("jump", x, y, layer); }
        else if (off) { mode = Mode.PLAY; kicked = 12; vy = Math.max(vy, -.05f) + .04f; }
        dash = 90;
    }
    private void loop(Sim s) {
        float r = on.from.num("size");
        speed -= Math.sin(along) > 0 ? .0012f : 0;
        speed = Math.max(speed, .16f);
        along += speed / r;
        float dir = left ? -1 : 1;
        x = on.x + dir * r * (float) Math.sin(along); y = on.y + r - r * (float) Math.cos(along);
        turn = along;
        if (modeT % 5 == 0) s.fx("skid", x, y, layer);
        if (along >= Math.PI * 2) { mode = Mode.PLAY; vx = dir * (speed + .04f); vy = 0; y = on.y + .01f; x = on.x + dir * .35f; grounded = true; kicked = 40; turn = 0; dash = 90; }
    }
    /** which way up: everything is upright except inside a loop */
    public float tilt() { return mode == Mode.LOOP ? (left ? -1 : 1) * along : 0; }
    private int age, dropT;
}
