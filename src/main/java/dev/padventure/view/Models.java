package dev.padventure.view;

import dev.padventure.game.Ctl;
import dev.padventure.game.Ent;
import dev.padventure.game.Foe;
import dev.padventure.game.Gadget;
import dev.padventure.game.Item;
import dev.padventure.game.Player;
import dev.padventure.game.Power;
import dev.padventure.game.Shot;
import dev.padventure.game.Spawn;

/** Everybody and everything, put together from boxes. */
public final class Models {
    private static final int W = -1;
    private static final float PI = (float) Math.PI;
    public static final int[] COPPER = {0xFFE08A52, 0xFF5C93F0, 0xFFF0605C, 0xFFF5C84A, 0xFFA874F0};
    public static int pipe(String c) { return switch (c) { case "blue" -> COPPER[1]; case "red" -> COPPER[2]; case "gold" -> COPPER[3]; case "violet" -> COPPER[4]; default -> COPPER[0]; }; }

    // ---------------------------------------------------------------- people
    public static final class Pose { public float lean, headX, headY, armL, armR, armLz, armRz, legL, legR, legLz, legRz, down; }
    /** where on the picture with everybody's skins this one is */
    private static float wideK = 1, wideU;
    /** one part of a skin: where its picture starts, its size in pixels, around the point it turns on */
    private static void part(Mesh m, int u, int v, float w, float h, float d, float x0, float y0, float z0, float grow, int c) {
        float x1 = x0 + w + grow, y1 = y0 + h + grow, z1 = z0 + d + grow; x0 -= grow; y0 -= grow; z0 -= grow;
        float s = 1 / 64f, a = u * s * wideK + wideU, b = v * s, W = w * s * wideK, H = h * s, D = d * s, E = D * wideK;
        m.quad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, a + E, b + D, a + E + W, b + D + H, Mesh.shade(c, .97f));
        m.quad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, a + E * 2 + W, b + D, a + E * 2 + W * 2, b + D + H, Mesh.shade(c, .78f));
        m.quad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, a + E + W, b + D, a + E * 2 + W, b + D + H, Mesh.shade(c, .88f));
        m.quad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, a, b + D, a + E, b + D + H, Mesh.shade(c, .88f));
        m.quad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, a + E, b, a + E + W, b + D, Mesh.shade(c, 1.06f));
        m.quad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, a + E + W, b, a + E + W * 2, b + D, Mesh.shade(c, .6f));
    }
    /** what a power-up looks like: a suit painted over whoever wears it, a little bigger than their skin */
    private static int suit, skin;
    private static void suit(Mesh m, int u, int v, float w, float h, float d, float x, float y, float z, float grow, int c) {
        if (suit < 0) return;
        float k = wideK, o = wideU; wideK = 1 / 32f; wideU = suit / 32f; m.tex(Gfx.PEOPLE); part(m, u, v, w, h, d, x, y, z, grow, c); wideK = k; wideU = o; m.tex(skin <= Gfx.YOU ? Gfx.YOU : Gfx.PEOPLE);
    }
    /** Somebody standing at 0, looking at you, 32 pixels high. */
    public static void person(Mesh m, int tex, boolean slim, Pose p, int c, Power power, float time) { person(m, tex, slim, p, c, power, time, 0); }
    public static void person(Mesh m, int tex, boolean slim, Pose p, int c, Power power, float time, int hat) {
        wideK = tex <= Gfx.YOU ? 1 : 1 / 32f; wideU = tex <= Gfx.YOU ? 0 : (tex - 2) / 32f;
        suit = power.item.isEmpty() || power == Power.BIG ? -1 : 16 + power.ordinal(); skin = tex;
        m.push().tex(tex <= Gfx.YOU ? Gfx.YOU : Gfx.PEOPLE);
        m.scale(1.8f / 32);
        m.move(0, 12 - p.down, 0);
        // the skin's right arm is on your left when it looks at you
        m.push().move(-1.95f, 0, 0).rz(-p.legRz).rx(p.legR); part(m, 0, 16, 4, 12, 4, -2, -12, -2, 0, c); part(m, 0, 32, 4, 12, 4, -2, -12, -2, .25f, c); suit(m, 0, 16, 4, 12, 4, -2, -12, -2, .45f, c); m.pop();
        m.push().move(1.95f, 0, 0).rz(p.legLz).rx(p.legL); part(m, 16, 48, 4, 12, 4, -2, -12, -2, 0, c); part(m, 0, 48, 4, 12, 4, -2, -12, -2, .25f, c); suit(m, 16, 48, 4, 12, 4, -2, -12, -2, .45f, c); m.pop();
        m.rx(p.lean);
        part(m, 16, 16, 8, 12, 4, -4, 0, -2, 0, c); part(m, 16, 32, 8, 12, 4, -4, 0, -2, .25f, c); suit(m, 16, 16, 8, 12, 4, -4, 0, -2, .45f, c);
        int aw = slim ? 3 : 4;
        m.push().move(-4 - aw / 2f, 10.5f, 0).rz(-p.armRz).rx(p.armR); part(m, 40, 16, aw, 12, 4, -aw / 2f, -10.5f, -2, 0, c); part(m, 40, 32, aw, 12, 4, -aw / 2f, -10.5f, -2, .25f, c); suit(m, 40, 16, aw, 12, 4, -aw / 2f, -10.5f, -2, .45f, c); m.pop();
        m.push().move(4 + aw / 2f, 10.5f, 0).rz(p.armLz).rx(p.armL); part(m, 32, 48, aw, 12, 4, -aw / 2f, -10.5f, -2, 0, c); part(m, 48, 48, aw, 12, 4, -aw / 2f, -10.5f, -2, .25f, c); suit(m, 32, 48, aw, 12, 4, -aw / 2f, -10.5f, -2, .45f, c); m.pop();
        m.push().move(0, 12, 0).ry(p.headY).rx(p.headX); part(m, 0, 0, 8, 8, 8, -4, 0, -4, 0, c); part(m, 32, 0, 8, 8, 8, -4, 0, -4, .5f, c); suit(m, 0, 0, 8, 8, 8, -4, 0, -4, .8f, c);
        if (hat > 0) { m.push().move(0, 7.4f, 0).scale(16); hat(m, hat, time, c); m.pop(); }
        m.pop();
        if (power == Power.WING) { m.tex(0); for (int k = -1; k <= 1; k += 2) { m.push().move(k * 2.5f, 8.5f, -2.6f).ry(k * (-.5f + Math.sin(time * .3f) * .35f)).rz(k * .25f); m.box(k < 0 ? -11 : 0, -4, -1, k < 0 ? 0 : 11, 3.5f, 0, "wing_a", c); m.box(k < 0 ? -8 : 0, -6, -1, k < 0 ? 0 : 8, -4, 0, "wing_a", Mesh.shade(c, .9f)); m.pop(); } }
        m.pop(); m.tex(0);
    }
    /** what each trail is made of */
    static final String[][] TRAIL = {{}, {"spark_y"}, {"bubble"}, {"love"}, {"tune"}, {"pixel_a", "pixel_b", "pixel_c"}, {"pixel_w"}};
    /** a hat for a head half a block wide; its brim at 0 */
    public static void hat(Mesh m, int n, float t, int c) {
        m.tex(0);
        switch (n) {
            case 1 -> { for (int i = 0; i < 5; i++) m.cube(0, .06f + i * .11f, 0, .42f - i * .08f, .12f, .42f - i * .08f, "hat_party", c); m.cube(0, .62f, 0, .13f, .13f, .13f, "hat_pom", c); }
            case 2 -> { m.box(-.3f, .02f, -.3f, .3f, .1f, .3f, "hat_bucket", Mesh.shade(c, .85f)); m.box(-.27f, .1f, -.27f, .27f, .5f, .27f, "hat_bucket", c); }
            case 3 -> { m.box(-.34f, 0, -.34f, .34f, .07f, .34f, "hat_cone_b", c); for (int i = 0; i < 4; i++) m.cube(0, .14f + i * .14f, 0, .4f - i * .09f, .14f, .4f - i * .09f, i == 1 ? "hat_cone_w" : "hat_cone", c); }
            case 4 -> { m.box(-.33f, .04f, -.06f, .33f, .12f, .06f, "hat_band", c); for (int k = -1; k <= 1; k += 2) { m.box(k * .33f - .05f, -.28f, -.06f, k * .33f + .05f, .1f, .06f, "hat_band", c); m.box(k * .34f - .07f, -.34f, -.14f, k * .34f + .07f, -.06f, .14f, "hat_ear", c); } }
            case 5 -> { m.box(-.27f, 0, -.27f, .27f, .2f, .27f, "hat_chef", Mesh.shade(c, .92f)); m.box(-.35f, .2f, -.35f, .35f, .5f, .35f, "hat_chef", c); }
            case 6 -> { m.box(-.42f, 0, -.42f, .42f, .06f, .42f, "hat_wizard", c); for (int i = 0; i < 6; i++) m.cube(i * i * .006f, .12f + i * .12f, 0, .44f - i * .07f, .13f, .44f - i * .07f, "hat_wizard", c); }
            case 7 -> { m.box(-.16f, 0, -.16f, .16f, .08f, .16f, "hat_ant", c); m.box(-.02f, .08f, -.02f, .02f, .5f, .02f, "hat_ant", c); m.cube(0, .56f, 0, .14f, .14f, .14f, "hat_light", (int) (t / 24) % 2 == 0 ? c : Mesh.shade(c, .5f)); }
            case 8 -> { for (int i = 0; i < 10; i++) { double q = i * Math.PI / 5; m.push().move((float) Math.cos(q) * .26f, .3f + (float) Math.sin(t * .06f) * .03f, (float) Math.sin(q) * .26f).ry(-q); m.box(-.03f, -.03f, -.1f, .03f, .03f, .1f, "hat_halo", -1); m.pop(); } }
            case 9 -> { m.box(-.29f, 0, -.29f, .29f, .16f, .29f, "hat_crown", c); for (int i = 0; i < 8; i++) { double q = i * Math.PI / 4; float r = i % 2 == 0 ? .25f : .3f; m.cube((float) Math.cos(q) * r, .22f, (float) Math.sin(q) * r, .1f, .16f, .1f, "hat_crown", c); } for (int i = 0; i < 4; i++) { double q = i * Math.PI / 2; m.cube((float) Math.cos(q) * .3f, .08f, (float) Math.sin(q) * .3f, .08f, .08f, .08f, "hat_gem", c); } }
            default -> { }
        }
    }
    public static Pose stand(float t) { Pose p = new Pose(); p.armRz = p.armLz = .06f + (float) Math.sin(t * .05f) * .03f; p.headX = (float) Math.sin(t * .031f) * .04f; return p; }

    /** How a player holds themselves right now. */
    public static Pose pose(Player p, float time) {
        Pose o = new Pose(); float s = (float) Math.sin(p.step * .021f), v = Math.abs(p.vx);
        switch (p.mode) {
            case CLIMB -> { o.armL = -2.6f + s * .5f; o.armR = -2.6f - s * .5f; o.legL = -.5f - s * .5f; o.legR = -.5f + s * .5f; return o; }
            case RAIL -> { o.armLz = o.armRz = 1.2f + (float) Math.sin(time * .2f) * .15f; o.legL = -.55f; o.legR = .35f; o.lean = .15f; o.down = 1.6f; return o; }
            case DEAD -> { o.armLz = o.armRz = 2.6f; o.legLz = o.legRz = .35f; return o; }
            case BUBBLE, HOP, CANNON -> { o.armLz = o.armRz = 1.5f; o.legL = -1.1f; o.legR = -1.1f; o.headX = -.2f; return o; }
            case WIN -> { if (p.modeT < 50 || v < .01f) { o.armR = -2.9f; o.armRz = .2f; o.armLz = .3f; o.headX = -.25f; return o; } }
            default -> { }
        }
        if (p.crouch) { o.down = p.small() ? 3 : 7; o.legL = -1.5f; o.legR = -1.3f; o.lean = .5f; o.armL = -.6f; o.armR = -.6f; o.headX = .1f; if (p.rev > 0) { o.headX = .5f; } }
        else if (p.pound) { o.legL = o.legR = -1.5f; o.armL = o.armR = -.4f; o.down = 4; }
        else if (p.swim) { float k = (float) Math.sin(time * .14f); o.lean = .7f; o.armL = -1.6f + k; o.armR = -1.6f - k; o.legL = k * .6f + .4f; o.legR = -k * .6f + .4f; o.headX = -.5f; }
        else if (p.slide) { o.armL = -2.4f; o.armR = -.3f; o.legL = -.7f; o.legR = .2f; o.headY = PI * .3f; }
        else if (!p.grounded) { boolean up = p.vy > 0; o.armR = up ? -2.7f : -1.2f; o.armL = up ? .5f : -1.2f; o.armLz = up ? 0 : .5f; o.armRz = up ? 0 : .5f; o.legL = up ? -.9f : -.35f; o.legR = up ? .35f : .3f; if (p.chain == 3 && up) { o.armLz = o.armRz = 2; } if (p.twirl && p.in.has(Ctl.JUMP) && !up) { o.armLz = o.armRz = 1.4f; o.armL = o.armR = 0; } }
        else if (p.skid > 0) { o.lean = -.35f; o.legL = -.8f; o.legR = -.3f; o.armL = -1; o.armR = .6f; }
        else if (v > .012f) { float k = Math.min(1.15f, .35f + v * 5.2f); if (v > .19f) { o.armL = o.armR = 1.25f; o.lean = .32f; } else { o.armL = -s * k; o.armR = s * k; o.lean = v * 1.1f; } o.legL = s * k; o.legR = -s * k; o.down = Math.abs(s) * v * 4; o.headX = -o.lean * .7f; }
        else return withHands(stand(time), p);
        return withHands(o, p);
    }
    private static Pose withHands(Pose o, Player p) { if (p.holds != null) { o.armL = o.armR = -1.35f; } if (p.throwT > 0) o.armR = -2.4f + (14 - Math.min(14, p.throwT)) * .12f; return o; }

    /** a player where they are; a = how far between two moments */
    public static void player(Mesh m, Player p, float a, float z, float time, boolean slim, int layerTint) {
        if (p.mode == Player.Mode.CANNON || p.safe > 0 && p.safe < 130 && p.mode == Player.Mode.PLAY && (p.safe / 3) % 2 == 0) return;
        float x = p.px + (p.x - p.px) * a, y = p.py + (p.y - p.py) * a, k = p.scale();
        m.push().move(x, y, z);
        int c = layerTint;
        if (p.star > 0) c = Mesh.mix(c, rainbow(time * .02f), p.star < 90 && p.star / 8 % 2 == 0 ? .1f : .55f);
        float yaw = p.left ? -1.18f : 1.18f;
        if (p.mode == Player.Mode.WIN && (p.modeT < 50 || Math.abs(p.vx) < .01f) || p.mode == Player.Mode.DEAD || p.mode == Player.Mode.BUBBLE || p.mode == Player.Mode.WARP) yaw = 0;
        if (p.mode == Player.Mode.CLIMB) yaw = PI;
        if (p.spin > 0) yaw += (22 - p.spin + a) / 22 * PI * 4 * (p.left ? -1 : 1);
        if (p.twirl && !p.grounded && p.in.has(Ctl.JUMP) && p.vy < 0 && p.power != Power.WING) yaw = time * .4f;
        if (p.tilt() != 0) m.rz(p.tilt());
        if (p.roll || p.mode == Player.Mode.HOP || p.pound && p.landT > 0) { float h = p.h / 2; m.move(0, h, 0).rz(p.mode == Player.Mode.HOP ? -p.modeT * .27f : p.pound ? -(13 - p.landT) / 13f * PI * 2 * (p.left ? -1 : 1) : -time * Math.min(.9f, .25f + Math.abs(p.vx) * 1.8f) * (p.left ? -1 : 1)).move(0, -h, 0); }
        else if (p.slope != 0 && p.grounded) m.rz(Math.atan(p.slope) * .45f);
        if (p.landT > 0 && p.grounded && !p.pound) { float q = p.landT / 40f; m.scale(1 + q, 1 - q, 1 + q); }
        m.scale(k).ry(yaw);
        if (p.shell) { m.pop(); m.push(); m.scale(0); }
        Pose o = p.roll ? ball() : pose(p, time);
        person(m, Gfx.YOU + p.who, p.who == 0 && slim, o, c, p.power, time, p.hat);
        m.pop();
        if (p.trail > 0 && Math.abs(p.vx) > .1f) for (int i = 1; i < 9; i++) { String[] q = TRAIL[p.trail]; float w = .34f - i * .025f; m.flat(q[(i + (int) (time / 5)) % q.length], x - p.vx * i * 3 + (float) Math.sin(i * 2.3f + time * .05f) * .12f, y + p.h * .4f + (float) Math.sin(i * 1.7f + time * .13f) * .28f, z - .15f, w, w, Mesh.fade(p.trail == 6 ? rainbow(i / 8f + time * .01f) : -1, 1 - i / 9f)); }
        if (p.shell) { m.push().move(x, y + .46f, z).rz(-time * .4f * (p.left ? -1 : 1)); m.cube(0, 0, 0, .95f, .95f, .9f, "shell_s", c); m.push().rz(PI / 4); m.cube(0, 0, 0, .9f, .9f, .8f, "shell_s", c); m.pop().pop(); }
        if (p.blimp > 0) { boolean end = p.blimp < 120 && p.blimp / 6 % 2 == 0; m.flat("blimp", x, y + p.h * .3f, z - .3f, p.h * 1.5f, p.h * 1.5f, end ? 0xFFFFB0B0 : 0xE8FFFFFF); }
        if (p.mode == Player.Mode.BUBBLE) bubble(m, x, y + .55f, z, 1.15f, time);
        if (p.dash > 60 && Math.abs(p.vx) > .19f) for (int i = 1; i < 4; i++) m.flat("halo", x - p.vx * i * 3.2f, y + p.h * .15f, z - .2f, 1.1f, p.h * .8f, Mesh.fade(0xFF7FE8FF, .32f - i * .08f));
        if (p.power == Power.MIMIC && p.throwT > 0) for (int i = 0; i < 5; i++) { float q = (time * .09f + i * .2f) % 1; m.flat("ring", x + (p.left ? -1 : 1) * (3.4f * (1 - q) + .4f), y + .3f, z + .1f, .5f + (1 - q) * 1.1f, .5f + (1 - q) * 1.1f, Mesh.fade(0xFFFFB0E0, q)); }
        if (p.swim && p.slot >= 0 && p.modeT % 50 < 25) m.flat("ring", x + (p.left ? -.4f : .4f), y + p.h + (p.modeT % 50) * .03f, z, .16f, .16f, 0xA0FFFFFF);
    }
    private static Pose ball() { Pose o = new Pose(); o.legL = o.legR = -2.2f; o.lean = 1.1f; o.headX = .9f; o.armL = o.armR = -1.5f; o.down = 4; return o; }
    public static void bubble(Mesh m, float x, float y, float z, float s, float t) { float k = (float) Math.sin(t * .08f) * .05f; m.flat("puff", x, y - s * (1 - k), z + .7f, s * 2 * (1 + k), s * 2 * (1 - k), 0x3890E8FF); m.flat("ring", x, y - s * (1 - k), z + .72f, s * 2 * (1 + k), s * 2 * (1 - k), 0xB0D8F8FF); m.flat("puff", x - s * .45f, y + s * .3f, z + .74f, s * .3f, s * .3f, 0xD0FFFFFF); }
    public static int rainbow(float t) { t = (t % 1 + 1) % 1 * 6; int i = (int) t; float f = t - i; int a = (int) (255 * f), b = 255 - a; return 0xFF000000 | switch (i) { case 0 -> 0xFF0000 | a << 8; case 1 -> 0x00FF00 | b << 16; case 2 -> 0x00FF00 | a; case 3 -> 0x0000FF | b << 8; case 4 -> 0x0000FF | a << 16; default -> 0xFF0000 | b; }; }

    // ---------------------------------------------------------------- everybody else
    /** fire along a line that goes to the right */
    static void flame(Mesh m, float len, float t) { for (float k = .4f; k < len; k += .36f) { float s = .5f + .22f * (float) Math.sin(t * .5f + k * 3) + k * .05f; m.push().move(k, 0, .2f).rz(t * .2f + k * 2); m.cube(0, 0, 0, s, s, s, "ember", -1); m.pop(); } }
    public static void ent(Mesh m, Ent e, float a, float z, float time, int c) {
        float x = e.px + (e.x - e.px) * a, y = e.py + (e.y - e.py) * a;
        m.tex(0).push().move(x, y, z);
        if (e instanceof Foe f) foe(m, f, time + a, c); else if (e instanceof Item i) item(m, i.type, time + a + e.id * 7, c, i.dropped); else if (e instanceof Shot s) shot(m, s, time + a, c); else if (e instanceof Gadget g) gadget(m, g.from, g, time + a, c, false);
        m.pop();
    }
    /** something as it stands in the editor */
    public static void spawn(Mesh m, Spawn s, float z, float time, int c) {
        m.tex(0).push().move(s.x, s.y, z);
        dev.padventure.game.Thing t = dev.padventure.game.Thing.of(s.type);
        if (t.tab.equals("Enemies") || s.type.equals("cargo")) { Foe f = new Foe(s.type, s); f.turn = s.type.equals("eel") ? 1 : 0; foe(m, f, time, c); } else if (t.tab.equals("Items")) item(m, s.type, time, c, false); else if (t.tab.equals("Scenery")) scenery(m, s, time, c); else gadget(m, s, null, time, c, true);
        m.pop();
    }
    public static void item(Mesh m, String type, float t, int c, boolean dropped) {
        float bob = dropped ? 0 : (float) Math.sin(t * .06f) * .05f;
        if (type.equals("coin")) { m.push().move(0, .4f, 0).ry(t * .12f); coin(m, c); m.pop(); return; }
        if (type.equals("red")) { m.push().move(0, .4f, 0).ry(t * .12f); m.thick("redcoin", 0, 0, 0, .74f, .12f, c); m.pop(); return; }
        if (type.equals("spark") || type.equals("rain")) { m.push().move(0, .4f, 0).ry(t * .22f); coin(m, c); m.pop(); return; }
        float s = type.equals("medal") ? 1.35f : type.equals("seed") || type.equals("giant") ? 1.1f : .92f;
        boolean turn = type.equals("medal") || type.equals("key");
        m.push().move(0, s / 2 + bob, 0).ry(turn ? t * .05f : Math.sin(t * .04f) * .35f);
        m.thick(type, 0, 0, 0, s, type.equals("medal") ? .22f : .2f, c);
        m.pop();
        if (type.equals("seed") || type.equals("star")) m.flat("halo", 0, -.5f, -.2f, 2, 2, Mesh.fade(rainbow(t * .012f), .5f));
        if (type.equals("medal")) m.flat("shine", (float) Math.sin(t * .03f) * .5f, .8f, .3f, .4f, .4f, Mesh.fade(W, .5f + .5f * (float) Math.sin(t * .2f)));
        if (dropped) { m.flat("ring", 0, -.25f, .2f, 1.4f, 1.4f, 0x90FFFFFF); }
    }
    public static void coin(Mesh m, int c) { float[] t = Sheet.at("coin"); for (int i = -2; i <= 2; i++) { float q = i * .03f; m.quad(-.36f, -.36f, q, .36f, -.36f, q, .36f, .36f, q, -.36f, .36f, q, t[0], t[1], t[2], t[3], Math.abs(i) == 2 ? c : Mesh.shade(c, .8f)); } }
    private static void shot(Mesh m, Shot s, float t, int c) {
        switch (s.type) {
            case "ember" -> { m.push().move(0, .2f, 0).rz(-t * .4f); m.cube(0, 0, 0, .38f, .38f, .38f, "ember", W); m.pop(); m.flat("halo", 0, -.35f, -.1f, 1.1f, 1.1f, 0x90FF8A2E); }
            case "frost" -> { m.push().move(0, .2f, 0).rz(-t * .4f); m.cube(0, 0, 0, .36f, .36f, .36f, "frostball", W); m.pop(); m.flat("halo", 0, -.35f, -.1f, 1.1f, 1.1f, 0x808FE8FF); }
            case "hammer" -> { m.push().move(0, .25f, 0).rz(-t * .35f * Math.signum(s.vx)); m.box(-.05f, -.4f, -.05f, .05f, .2f, .05f, "hammer_grip", c); m.box(-.24f, .14f, -.12f, .24f, .4f, .12f, "hammer_head", c); m.pop(); }
            case "bomb" -> { m.push().move(0, .25f, 0).rz(-s.x * 2); m.thick("bomb", 0, 0, 0, .75f, .4f, s.age > 50 && s.age / 4 % 2 == 0 ? 0xFFFF7A5A : c); m.pop(); }
            case "bolt" -> { int d = s.vx < 0 ? -1 : 1; m.push().scale(s.h / .7f).ry(d < 0 ? PI : 0); m.box(-.5f, 0, -.35f, .3f, .7f, .35f, "bolt_f", "bolt_s", "bolt_s", c); m.box(.3f, .1f, -.25f, .5f, .6f, .25f, "bolt_s", c); m.box(-.62f, .06f, -.28f, -.5f, .64f, .28f, "surge_s_bolt", c); m.pop(); m.flat("puff", -d * (.8f + s.age % 8 * .05f), .1f, 0, .5f, .5f, 0x60FFFFFF); }
            case "wrench" -> { m.push().move(0, .2f, 0).rz(t * .35f); m.cube(0, 0, 0, .7f, .16f, .16f, "wrench", c); m.cube(.36f, .12f, 0, .14f, .28f, .18f, "wrench", c); m.cube(.36f, -.12f, 0, .14f, .28f, .18f, "wrench", c); m.pop(); }
            case "flare" -> { m.push().move(0, .2f, 0).rz(t * .3f); m.cube(0, 0, 0, .4f, .4f, .4f, "flare", W); m.pop(); m.flat("halo", 0, -.4f, -.1f, 1.2f, 1.2f, 0x90FF9A3A); }
            case "spark" -> { m.push().move(0, .2f, 0).rz(-t * .4f); m.cube(0, 0, 0, .38f, .38f, .38f, "ember", W); m.pop(); m.flat("halo", 0, -.35f, -.1f, 1.1f, 1.1f, 0x90FF5A2E); }
            case "snow" -> { m.push().move(0, .2f, 0).rz(-t * .4f); m.cube(0, 0, 0, .36f, .36f, .36f, "frostball", W); m.pop(); m.flat("halo", 0, -.35f, -.1f, 1.1f, 1.1f, 0x808FE8FF); }
            case "boomer" -> { m.push().move(0, .2f, 0).rz(t * .6f); m.box(-.06f, -.06f, -.06f, .42f, .08f, .06f, "boomerang", c); m.push().rz(1.75f); m.box(-.06f, -.08f, -.06f, .42f, .06f, .06f, "boomerang", c); m.pop(); m.pop(); }
            case "ball" -> { m.push().move(0, s.h / 2, 0).scale(s.h / .72f).rz(-s.x * 2.2f / (s.h / .72f)); m.cube(0, 0, 0, .62f, .62f, .62f, "iron_ball", c); m.cube(0, 0, 0, .74f, .4f, .4f, "iron_ball", c); m.cube(0, 0, 0, .4f, .74f, .4f, "iron_ball", c); m.cube(0, 0, 0, .4f, .4f, .74f, "iron_ball", c); m.pop(); }
            case "pebble", "prickle" -> { m.push().move(0, .2f, 0).rz(-s.x * 2.5f); m.cube(0, 0, 0, .4f, .4f, .4f, s.type, c); m.cube(0, 0, 0, .54f, .22f, .22f, s.type, c); m.pop(); }
            case "wave" -> { for (int i = 0; i < 4; i++) m.flat("crystal", (i - 1.5f) * .22f, -.05f, (i % 2) * .2f, .55f, .55f + .35f * (float) Math.abs(Math.sin(t * .5f + i)), 0xFFFFE066); }
            case "icicle" -> { for (int i = 0; i < 4; i++) m.cube(s.age < 24 ? (float) Math.sin(t * 1.5f) * .04f : 0, .1f + i * .2f, 0, .12f + i * .09f, .22f, .12f + i * .09f, "ice_icicle", c); }
            case "zap" -> { m.push().move(0, .2f, 0).rz(t * .5f); m.thick("shine", 0, 0, 0, 1.1f, .2f, 0xFFFFF07A); m.pop(); m.flat("halo", 0, -.6f, -.1f, 1.6f, 1.6f, 0xA0FFD23F); }
            case "blast" -> m.flat("puff", 0, 0, .2f, s.age * .3f, s.age * .3f, 0x80FFE066);
            default -> { }
        }
    }

    private static void feet(Mesh m, float w, float t, String tex, boolean walk, int c) { for (int k = -1; k <= 1; k += 2) { float s = walk ? (float) Math.sin(t * .22f + (k > 0 ? PI : 0)) : 0; m.box(k * w - .14f, Math.max(0, s) * .1f, -.2f + s * .16f, k * w + .14f, .2f + Math.max(0, s) * .1f, .24f + s * .16f, tex, c); } }
    public static void foe(Mesh m, Foe f, float t, int c) {
        if (f.flash > 0 && f.flash / 3 % 2 == 0) c = 0xFFFF9A9A;
        if (f.frozen > 0) c = Mesh.mix(c, 0xFF7FD8FF, .6f);
        m.push();
        if (f.dying > 0) { m.move(0, f.h / 2, 0).rz(-f.spinBy * f.dying * .12f).rx(f.boss() ? f.dying * .05f : 0).move(0, -f.h / 2, 0); if (f.dying > 1 && !f.boss()) m.scale(1, -1, 1).move(0, -f.h, 0); }
        if (f.flat > 0) m.scale(1.25f, .22f, 1.1f);
        if (f.big) m.scale(2);
        float yaw = f.left ? -.95f : .95f;
        boolean walk = f.frozen == 0 && f.dying == 0;
        if (Extras.foe(m, f, t, c, yaw, walk)) { m.pop(); return; }
        switch (f.type) {
            case "stump" -> { m.ry(yaw); feet(m, .22f, t, "stump_foot", walk, c); m.box(-.42f, .18f, -.38f, .42f, .9f, .38f, "stump_f", "stump_s", "stump_t", c); m.box(-.14f, .88f, -.1f, -.02f, 1.08f, .02f, "stump_s", c); m.cube(-.04f, 1.12f, -.04f, .26f, .14f, .2f, "leaf_stump", c); if (f.wings) wings(m, t, c); }
            case "roly" -> {
                if (f.ball) { m.move(0, .42f, 0).rz(-f.turn * 2.3f); for (int i = 0; i < 2; i++) { m.push().rz(i * PI / 4); m.cube(0, 0, 0, .7f, .7f, .7f, "roly_s", c); m.pop(); } }
                else { m.ry(yaw); feet(m, .24f, t, "roly_foot", walk, c); m.box(-.4f, .16f, -.42f, .4f, .74f, .3f, "roly_s", c); m.box(-.32f, .28f, -.32f, .32f, .86f, .2f, "roly_s", c); m.box(-.27f, .22f, .28f, .27f, .68f, .56f, "roly_f", "roly_foot", "roly_foot", c); if (f.wings) wings(m, t, c); if (f.quiet > 0) m.rz(Math.sin(t) * .1f); }
            }
            case "spiker" -> { m.ry(yaw); feet(m, .24f, t, "roly_foot_spiker", walk, c); m.box(-.4f, .16f, -.38f, .4f, .74f, .38f, "spiker_f", "spiker_s", "spiker_s", c); for (int i = 0; i < 5; i++) { float q = i * PI * 2 / 4; float px = i == 4 ? 0 : (float) Math.cos(q + .8f) * .25f, pz = i == 4 ? 0 : (float) Math.sin(q + .8f) * .22f; for (int k = 0; k < 3; k++) m.cube(px, .76f + k * .1f, pz, .2f - k * .06f, .12f, .2f - k * .06f, "spike_spiker", c); } }
            case "fizz" -> { if (!f.lit) { m.ry(yaw); feet(m, .2f, t, "roly_foot_fizz", walk, c); } float s = f.lit ? 1 + .1f * (float) Math.sin(t * (f.wait < 70 ? 1.1f : .4f)) : 1; String face = f.lit && f.wait / 6 % 2 == 0 ? "fizz_hot" : "fizz_f", side = f.lit && f.wait / 6 % 2 == 0 ? "ember_fizz" : "fizz_s"; m.move(0, .5f, 0).scale(s); if (f.lit) m.ry(yaw * .4f); m.cube(0, 0, 0, .74f, .74f, .74f, face, side, side, c); m.cube(0, .42f, 0, .2f, .14f, .2f, "metal_fizz", c); m.cube(.06f, .54f, 0, .06f, .2f, .06f, "bark_fizz", c); m.flat("shine", .08f, .55f, 0, .35f, .35f, f.lit ? 0xFFFFE066 : 0xFFFF8A2E); }
            case "eel" -> { boolean dn = f.from != null && f.from.get("dir").equals("down"); if (dn) m.scale(1, -1, 1).move(0, -1.6f, 0); else if (f.from != null && f.from.get("dir").matches("left|right")) m.move(0, .4f, 0).rz(f.from.get("dir").equals("left") ? PI / 2 : -PI / 2).move(0, -.8f, 0); if (f.turn <= .02f) break; float b = (float) Math.sin(t * .15f) * .12f; m.box(-.26f, 0, -.26f, .26f, .85f, .26f, "eel_s", c); m.push().move(b * .4f, .85f, 0).ry(f.left ? -.5f : .5f); m.box(-.42f, 0, -.36f, .42f, .7f, .42f, "eel_f", "eel_s", "eel_s", c); m.box(-.06f, .65f, -.4f, .06f, .95f, .2f, "nibbler_fin_eel", c); m.pop(); }
            case "peeker" -> { m.ry(f.left ? -.6f : .6f).move(0, .06f * (float) Math.sin(t * .08f), 0); int g = Mesh.fade(c, f.awake ? .95f : .6f); m.box(-.42f, .12f, -.36f, .42f, .96f, .36f, f.awake ? "peeker_f" : "peeker_shy", "peeker_s", "peeker_s", g); for (int k = -1; k <= 1; k++) m.box(k * .28f - .13f, -.06f + .05f * (float) Math.sin(t * .1f + k), -.3f, k * .28f + .13f, .12f, .3f, "peeker_s", g); if (!f.awake) for (int k = -1; k <= 1; k += 2) m.cube(k * .22f, .55f, .44f, .26f, .26f, .12f, "peeker_s", c); }
            case "nibbler" -> { m.ry(f.left ? -1.25f : 1.25f); m.box(-.24f, .06f, -.36f, .24f, .62f, .4f, "nibbler_f", "nibbler_s", "nibbler_fin", c); m.push().move(0, .34f, -.36f).ry(Math.sin(t * .3f) * .5f); m.box(-.05f, -.28f, -.32f, .05f, .28f, 0, "nibbler_fin", c); m.pop(); m.box(-.05f, .6f, -.2f, .05f, .82f, .14f, "nibbler_fin", c); }
            case "tosser" -> { m.ry(yaw); if (f.from != null && c == -1) c = switch (f.from.get("kind")) { case "boomerang" -> 0xFFB8D8FF; case "fire" -> 0xFFFFB090; case "ice" -> 0xFFA8E8FF; default -> c; }; feet(m, .2f, t, "blaster_s_tosser", walk && f.grounded, c); m.box(-.3f, .2f, -.22f, .3f, .82f, .22f, "tosser_b", c); m.box(-.32f, .8f, -.3f, .32f, 1.36f, .3f, "tosser_f", "tosser_s", "tosser_s", c); m.box(-.38f, 1.3f, -.36f, .38f, 1.46f, .4f, "metal_tosser", c); m.push().move(.38f, .74f, 0).rx(f.wait > 0 ? -2.8f + f.wait * .2f : -1.9f); m.box(-.08f, -.5f, -.1f, .08f, .04f, .1f, "tosser_s", c); m.cube(0, -.58f, .12f, .1f, .12f, .5f, "wrench_tosser", c); m.pop(); m.push().move(-.38f, .74f, 0).rx(Math.sin(t * .1f) * .3f); m.box(-.08f, -.5f, -.1f, .08f, .04f, .1f, "tosser_s", c); m.pop(); }
            case "bat" -> { if (f.phase == 0) m.scale(1, -1, 1).move(0, -.7f, 0); m.ry(f.phase == 0 ? 0 : yaw); m.box(-.24f, .1f, -.2f, .24f, .6f, .22f, "bat_f", "bat_s", "bat_s", c); for (int k = -1; k <= 1; k += 2) { m.box(k * .17f - .07f, .58f, -.05f, k * .17f + .07f, .8f, .05f, "bat_s", c); m.push().move(k * .22f, .42f, 0).rz(k * (f.phase == 0 ? -1.1 : Math.sin(t * .5f) * .8f)); m.box(k < 0 ? -.62f : 0, -.22f, -.03f, k < 0 ? 0 : .62f, .2f, .03f, "bat_wing", c); m.pop(); } }
            case "lobber" -> { float q = (float) Math.toRadians(f.from == null ? 135 : f.from.num("aim")), k = f.wait * .012f; m.box(-.42f, 0, -.42f, .42f, .3f, .42f, "lobber_rim", c); m.box(-.3f, .2f, -.5f, .3f, .55f, -.32f, "lobber_rim", c); m.push().move(0, .5f, 0).rz(q); m.box(-.42f - k, -.34f, -.34f, .5f - k, .34f, .34f, "lobber_s", c); m.box(.44f - k, -.42f, -.42f, .66f - k, .42f, .42f, "lobber_rim", "lobber_rim", "lobber_rim", c); m.push().move(.67f - k, 0, 0).ry(PI / 2); m.box(-.28f, -.28f, -.01f, .28f, .28f, .01f, "white", Mesh.mul(c, 0xFF14131A)); m.pop(); m.pop(); }
            case "blaster" -> { if (f.from != null && f.from.is("ghost")) break; int d = f.left ? -1 : 1; m.box(-.51f, 0, -.51f, .51f, 1.01f, .51f, "blaster_s", c); float r = f.wait * .012f; m.push().move(d * (.5f - r), .5f, 0).ry(d * PI / 2); m.box(-.4f, -.4f, 0, .4f, .4f, .16f, "blaster_f", "blaster_s", "blaster_s", c); m.pop();  }
            case "pounder" -> { float s = f.phase == 0 && f.awake ? (float) Math.sin(t * 1.3f) * .04f : 0; m.move(s, 0, 0); m.box(-.95f, 0, -.8f, .95f, 2, .8f, "pounder_f", "pounder_s", "pounder_s", c); for (int k = -1; k <= 1; k += 2) for (int i = 0; i < 3; i++) m.cube(k * 1, .4f + i * .6f, 0, .16f, .24f, .4f, "spike_pounder", c); }
            case "wheel" -> { m.move(0, .5f, 0); m.cube(0, 0, .1f, .5f, .5f, 1.2f, "metal_wheel", c); int arms = f.from == null ? 1 : Math.max(1, f.from.whole("arms")), n = f.from == null ? 4 : Math.max(1, f.from.whole("size")); for (int q = 0; q < arms; q++) for (int i = 1; i <= n; i++) { double an = f.turn + Math.PI * 2 * q / arms; m.push().move((float) Math.cos(an) * i * .62f, (float) Math.sin(an) * i * .62f, 0).rz(t * .2f + i); m.cube(0, 0, 0, .4f, .4f, .4f, "ember", W); m.pop(); m.flat("halo", (float) Math.cos(an) * i * .62f, (float) Math.sin(an) * i * .62f - .5f, .22f, 1, 1, 0x50FF8A2E); } }
            case "saw" -> { m.move(0, .66f, 0).rz(-t * .3f); m.thick("saw", 0, 0, 0, 1.55f, .16f, c); }
            case "surge" -> { m.ry(f.stunned ? 0 : f.left ? -.9f : .9f); feet(m, .42f, t * (f.phase == 2 ? 3 : 1), "blaster_s_surge", walk && Math.abs(f.vx) > .01f, c); String face = f.stunned ? "surge_dizzy" : "surge_f"; m.push().move(0, .25f, 0).rx(f.phase == 2 ? .35f : f.phase == 1 ? -.25f : 0); m.box(-.8f, 0, -.62f, .8f, 1.3f, .62f, face, "surge_s", "surge_s", c); m.box(-.55f, 1.3f, -.45f, .55f, 1.6f, .45f, "metal_surge", c); for (int k = -1; k <= 1; k += 2) { m.cube(k * .3f, 1.78f, 0, .2f, .4f, .2f, "prong_surge", c); m.push().move(k * .85f, .9f, 0).rx(f.stunned ? Math.sin(t * .2f) * .2 : -.6 + Math.sin(t * .3f) * .4); m.box(-.15f, -.7f, -.15f, .15f, .1f, .15f, "surge_s", c); m.pop(); } m.pop(); if (f.awake) for (int i = 0; i < 4; i++) m.flat("shine", (float) Math.sin(t * .9f + i * 2) * 1.1f, .6f + (float) Math.cos(t * .7f + i * 1.7f) * .8f, .8f, .5f, .5f, 0xFFFFF07A); if (f.stunned) dizzy(m, t, 2.4f); }
            case "driller" -> { m.ry(f.stunned ? 0 : f.left ? -.7f : .7f); if (f.phase == 4) m.rz(0); feet(m, .5f, t, "blaster_s_driller", f.phase == 0, c); m.box(-.9f, .2f, -.7f, .9f, 1.5f, .7f, f.stunned ? "driller_dizzy" : "driller_f", "driller_s", "metal_driller", c); m.push().move(0, 1.5f, 0); for (int i = 0; i < 5; i++) { m.push().ry(t * (f.stunned ? .05f : .5f) + i * .5f); m.cube(0, .1f + i * .24f, 0, 1.3f - i * .27f, .25f, 1.3f - i * .27f, i % 2 == 0 ? "metal_driller" : "wrench_driller", c); m.pop(); } m.pop(); for (int k = -1; k <= 1; k += 2) m.box(k * 1.05f - .16f, .3f, -.4f, k * 1.05f + .16f, 1, .5f, "cord_driller", c); if (f.stunned) dizzy(m, t, 2.9f); }
            case "clog" -> { m.ry(f.stunned ? 0 : f.left ? -1.05f : 1.05f); if (f.phase == 1) m.move((float) Math.sin(t * 1.4f) * .06f, 0, 0); m.box(-1, .15f, -.9f, 1, 1.85f, .9f, f.stunned ? "clog_dizzy" : "clog_f", "clog_s", "clog_s", c); m.box(-.7f, 1.85f, -.6f, .7f, 2.05f, .5f, "copper_clog", c); m.box(-.3f, 2.05f, -.3f, .3f, 2.4f, .3f, "copper_clog", c); m.push().move(0, 1, -.9f).ry(Math.sin(t * .25f) * .5f); m.box(-.08f, -.8f, -.9f, .08f, .8f, 0, "clog_s", c); m.pop(); for (int k = -1; k <= 1; k += 2) { m.push().move(k, .8f, .1f).rz(k * (.5 + Math.sin(t * .2f) * .4)); m.box(k < 0 ? -.7f : 0, -.06f, -.35f, k < 0 ? 0 : .7f, .06f, .35f, "clog_s", c); m.pop(); } if (f.stunned) dizzy(m, t, 2.5f); }
            case "frostbyte" -> { if (f.ball) { m.move(0, 1.05f, 0).rz(-f.turn * .95f); for (int i = 0; i < 3; i++) { m.push().rz(i * PI / 6); m.cube(0, 0, 0, 1.75f, 1.75f, 1.6f, "frostbyte_s", c); m.pop(); } } else { m.ry(f.stunned ? 0 : f.left ? -.8f : .8f); feet(m, .5f, t, "ice_frostbyte", false, c); if (f.phase == 1) m.scale(1.08f, .86f, 1.08f); m.box(-.95f, .2f, -.75f, .95f, 1.5f, .75f, f.stunned ? "frostbyte_dizzy" : "frostbyte_f", "frostbyte_s", "frostbyte_s", c); m.box(-.65f, 1.5f, -.55f, .65f, 1.95f, .55f, "frostbyte_s", c); for (int k = -1; k <= 1; k += 2) { m.cube(k * .5f, 2.1f, 0, .22f, .5f, .22f, "ice_frostbyte", c); m.push().move(k * 1.05f, 1.3f, 0).rz(k * (.3 + Math.sin(t * .08f) * .15)); m.box(-.22f, -1, -.22f, .22f, .1f, .22f, "frostbyte_s", c); m.pop(); } if (f.stunned) dizzy(m, t, 2.4f); } }
            case "gearhead" -> { m.ry(f.left ? -.8f : .8f); feet(m, .55f, t, "blaster_s_gearhead", true, c); m.box(-.95f, .2f, -.7f, .95f, 1.75f, .7f, "gearhead_f", "gearhead_s", "metal_gearhead", c); m.box(-.3f, 1.75f, -.3f, .3f, 1.95f, .3f, "metal_gearhead", c); m.push().move(0, 2.1f, 0).rx(PI / 2).rz(f.turn); m.thick("saw_gearhead", 0, 0, 0, 2.2f, .14f, c); m.pop(); for (int k = -1; k <= 1; k += 2) { m.push().move(k * 1.1f, 1.4f, 0).rx(f.phase == 1 ? -2.4 : -.4 + Math.sin(t * .1f + k) * .3); m.box(-.18f, -.9f, -.18f, .18f, .1f, .18f, "metal_gearhead", c); m.cube(0, -1, 0, .46f, .4f, .46f, "copper_gearhead", c); m.pop(); } }
            case "blackout" -> { if (f.away) { if (f.phase == 1) m.flat("halo", 0, .2f, .3f, 2.4f, 2.4f, 0xA0FF7AC8); break; } boolean lamp = !f.stunned; m.ry(f.stunned ? 0 : f.left ? -.6f : .6f); float w = (float) Math.sin(t * .07f) * .08f; for (int i = 0; i < 4; i++) m.box(-.8f + i * .14f, i * .28f - (f.stunned ? 0 : .1f), -.6f + i * .1f, .8f - i * .14f, i * .28f + .3f, .6f - i * .1f, "blackout_s", Mesh.shade(c, .9f + i * .05f)); m.box(-.5f, 1.1f, -.42f, .5f, 1.95f, .42f, f.stunned ? "blackout_dizzy" : "blackout_f", "blackout_s", "blackout_s", c); m.cube(w, 2.3f, 0, .55f, .6f, .55f, lamp ? "bulb_on" : "bulb_off", lamp ? W : c); m.box(-.85f, 1.93f, -.7f, .85f, 2.03f, .7f, "blackout_s", c); if (lamp) m.flat("halo", 0, .8f, .5f, 3, 3, 0x90FFF2A0); else dizzy(m, t, 2.7f); }
            case "gust" -> { m.ry(f.stunned ? 0 : f.left ? -.8f : .8f); if (f.phase == 3) m.rx(.5); m.box(-.85f, .2f, -.7f, .85f, 1.6f, .7f, f.stunned ? "gust_dizzy" : "gust_f", "gust_s", "gust_s", c); m.box(-.6f, 1.6f, -.55f, .6f, 1.75f, .65f, "tosser_b_gust", c); m.box(-.4f, 1.75f, -.4f, .4f, 2, .4f, "tosser_b_gust", c); m.cube(0, 2.1f, 0, .12f, .3f, .12f, "metal_gust", c); for (int k = 0; k < 2; k++) { m.push().move(0, 2.28f, 0).ry(t * (f.stunned ? .04f : .7f) + k * PI / 2); m.box(-1.5f, -.03f, -.14f, 1.5f, .03f, .14f, "metal_gust", c); m.pop(); } for (int k = -1; k <= 1; k += 2) m.box(k * .4f - .12f, 0, -.12f, k * .4f + .12f, .2f, .3f, "prong_gust", c); if (f.stunned) dizzy(m, t, 2.6f); }
            case "unplug" -> { m.ry(f.stunned ? 0 : f.left ? -.75f : .75f); boolean stuck = f.stunned, slam = f.phase == 3 || stuck; m.push(); if (f.phase == 1) m.scale(1.1f, .82f, 1.1f); if (stuck) m.move(0, -.35f, 0);
                for (int k = -1; k <= 1; k += 2) m.box(k * .6f - .16f, 0, -.3f, k * .6f + .16f, .9f, .3f, "prong_unplug", c);
                m.box(-1.25f, .8f, -.9f, 1.25f, 2.5f, .9f, stuck ? "unplug_dizzy" : "unplug_f", "unplug_s", "unplug_s", c); m.box(-.95f, 2.5f, -.7f, .95f, 2.95f, .7f, "unplug_s", c); m.box(-.5f, 2.95f, -.4f, .5f, 3.35f, .4f, "unplug_s", Mesh.shade(c, .85f));
                for (int i = 0; i < 9; i++) { float q = i * .42f; m.cube((float) Math.sin(t * .06f + i * .6f) * .12f * i, 3.45f + q * .55f, -q * .55f, .26f, .34f, .26f, "cord_unplug", c); }
                for (int k = -1; k <= 1; k += 2) { m.push().move(k * 1.3f, 1.9f, 0).rz(k * (slam && !stuck ? 2.4 : .5 + Math.sin(t * .1f) * .15)); m.box(-.16f, -.9f, -.16f, .16f, .1f, .16f, "cord_unplug", c); m.cube(0, -1.05f, 0, .5f, .46f, .5f, "unplug_s", Mesh.mul(c, 0xFFFFB0B0)); m.pop(); }
                m.pop(); if (stuck) dizzy(m, t, 3.3f); }
            default -> m.box(-.4f, 0, -.4f, .4f, .8f, .4f, "white", c);
        }
        m.pop();
        if (f.frozen > 0) { float w = f.hw + .12f; boolean see = m.see; m.box(-w, 0, -w, w, f.h + .1f, w, "ice_block", 0x90FFFFFF); m.see = see; }
    }
    private static void dizzy(Mesh m, float t, float y) { for (int i = 0; i < 3; i++) { double q = t * .12 + i * 2.1; m.flat("shine", (float) Math.cos(q) * .9f, y + .1f, (float) Math.sin(q) * .5f, .5f, .5f, 0xFFFFE066); } }
    private static void wings(Mesh m, float t, int c) { for (int k = -1; k <= 1; k += 2) { m.push().move(k * .4f, .6f, -.1f).rz(k * (.35 + Math.sin(t * .4f) * .5)); m.box(k < 0 ? -.55f : 0, -.12f, -.05f, k < 0 ? 0 : .55f, .28f, .05f, "wing_b", c); m.pop(); } }

    // ---------------------------------------------------------------- gadgets and scenery
    /** g is null in the editor */
    public static void gadget(Mesh m, Spawn s, Gadget g, float t, int c, boolean edit) {
        if (Extras.gadget(m, s, g, t, c, edit)) return;
        switch (s.type) {
            case "start" -> { m.box(-.06f, 0, -.06f, .06f, 1.9f, .06f, "metal_start", c); m.box(.06f, 1.2f, -.03f, 1.1f, 1.85f, .03f, "leaf_start", c); }
            case "door" -> {
                float o = g == null ? 0 : Math.min(1, g.open); boolean lock = s.is("lock_door") && (g == null || !g.used);
                m.box(-.68f, 0, -.5f, .68f, 2.16f, -.2f, "bark_door", c); m.box(-.5f, 0, -.22f, .5f, 2, -.16f, "white", 0xFF14101E);
                m.push().move(-.5f, 0, -.12f).ry(-o * 1.9f); m.box(0, 0, -.04f, 1, 2, .08f, "wood_door", Mesh.mul(c, lock ? 0xFFFFC46A : 0xFFFF9A7A)); m.cube(.84f, .95f, .12f, .12f, .12f, .12f, "prong_door", c); if (lock) m.box(.2f, .7f, .08f, .8f, 1.3f, .2f, "lock_door", c); m.pop();
            }
            case "hop" -> { float k = g == null ? 0 : g.wait / 14f; m.box(-1, 0, -.8f, 1, .16f, .8f, "metal_hop", c); m.box(-.85f, .16f, -.66f, .85f, .34f + k * .5f, .66f, "hop_pad", c); int to = s.whole("to"); boolean back = to > s.layer; for (int i = 0; i < 2; i++) { float q = (t * .02f + i * .5f) % 1; m.push().move(0, .5f + q * 1.5f, back ? -q * 1.6f : q * 1.6f).rx(back ? -.6 : .6); m.flat("dash0", 0, 0, 0, .1f, .1f, 0); m.push().rz(PI / 2); m.flat("dash0", .3f, -.3f, 0, .6f, .6f, Mesh.fade(0xFFFFFFFF, .7f * (1 - q))); m.pop().pop(); } }
            case "check" -> { boolean on = g != null && g.used; m.box(-.36f, 0, -.36f, .36f, .24f, .36f, "metal_check", c); m.box(-.08f, .2f, -.08f, .08f, 1.7f, .08f, "bark_check", c); m.cube(0, 1.7f, 0, .56f, .62f, .56f, "glass_check", on ? 0xFF8FFFB0 : c); m.cube(0, 1.7f, 0, .3f, .36f, .3f, on ? "ember_check" : "metal_check", on ? 0xFF7FFFB0 : Mesh.shade(c, .6f)); m.cube(0, 2.06f, 0, .66f, .12f, .66f, "bark_check", c); if (on) m.flat("halo", 0, .5f, .4f, 2.4f, 2.4f, 0x907FFFB0); }
            case "goal" -> { boolean sec = s.get("exit").equals("secret"); int b = sec ? 0xFFFF6A7A : 0xFF7FF0FF; m.box(-.9f, 0, -.9f, .9f, .3f, .9f, "metal_goal", c); m.box(-.6f, .3f, -.6f, .6f, .75f, .6f, "glass_goal", c); m.cube(0, .55f, 0, .6f, .4f, .6f, "white", b); float p = .8f + .2f * (float) Math.sin(t * .1f); m.flat("beam", 0, .75f, 0, .9f * p, 60, Mesh.fade(b, .85f)); m.push().ry(PI / 2); m.flat("beam", 0, .75f, 0, .9f * p, 60, Mesh.fade(b, .6f)); m.pop(); m.flat("beam", 0, .75f, .1f, .3f, 60, 0xF0FFFFFF); for (int i = 0; i < 8; i++) { float q = (t * .012f + i / 8f) % 1; m.cube((float) Math.sin(t * .05f + i * 2) * .55f, .8f + q * 8, (float) Math.cos(t * .05f + i * 2) * .4f, .12f, .12f, .12f, "white", Mesh.fade(b, 1 - q)); } m.cube(0, 8.9f, 0, 1.1f, .2f, 1.1f, "prong_goal", c); }
            case "ring" -> { if (g != null && g.used) break; m.push().move(0, 1, 0).ry(t * .03f); for (int i = 0; i < 14; i++) { m.push().rz(i * PI / 7); m.box(-.24f, .74f, -.1f, .24f, .94f, .1f, "redring", c); m.pop(); } m.pop(); m.flat("halo", 0, 0, -.3f, 2, 2, 0x60FF5A5A); }
            case "platform" -> { float w = Math.max(1, s.num("w")); int n = Math.max(1, Math.round(w)); for (int i = 0; i < n; i++) { float x0 = -w / 2 + w * i / n; m.box(x0, 0, -.8f, x0 + w / n, .5f, .8f, "metal_platform", "metal_platform", "plank_platform", c); } boolean fall = s.get("move").equals("fall"); m.box(-w / 2 + .1f, -.14f, -.5f, w / 2 - .1f, 0, .5f, fall ? "red_platform" : "blue_platform", c); if (g != null && g.going && fall) m.flat("chip", (float) Math.sin(t) * w / 3, -.5f, .5f, .1f, .1f, c); }
            case "spring" -> { String d = s.get("dir"); float k = g == null ? 0 : (float) Math.sin(g.wait / 14f * PI) * .7f; m.push(); if (d.equals("left")) m.move(.5f, .4f, 0).rz(PI / 2); else if (d.equals("right")) m.move(-.5f, .4f, 0).rz(-PI / 2); else if (d.equals("down")) m.move(0, .8f, 0).rz(PI); m.box(-.46f, 0, -.46f, .46f, .16f, .46f, "metal_spring", c); for (int i = 0; i < 3; i++) m.box(-.28f, .2f + i * (.13f + k * .3f), -.28f, .28f, .27f + i * (.13f + k * .3f), .28f, "prong_spring", c); m.box(-.5f, .6f + k, -.5f, .5f, .8f + k, .5f, "red_spring", c); m.pop(); }
            case "rail" -> { float[] p = s.points(); for (int i = 0; i + 3 < p.length; i += 2) { float dx = p[i + 2] - p[i], dy = p[i + 3] - p[i + 1], l = (float) Math.hypot(dx, dy); m.push().move(p[i], p[i + 1], 0).rz(Math.atan2(dy, dx)); for (float q = 0; q < l; q += 1) { float e = Math.min(l, q + 1); m.box(q, -.14f, -.1f, e, 0, .1f, "metal_rail", Mesh.mul(c, 0xFFBFE8FF)); } m.pop(); m.box(p[i] - .08f, p[i + 1] - 1.2f, -.35f, p[i] + .08f, p[i + 1] - .1f, -.2f, "bark_rail", c); } int e = p.length - 2; m.box(p[e] - .08f, p[e + 1] - 1.2f, -.35f, p[e] + .08f, p[e + 1] - .1f, -.2f, "bark_rail", c); }
            case "loop" -> { float r = s.num("size") + .12f; int n = 28; for (int i = 0; i < n; i++) { double q = Math.PI * 2 * i / n; float cx = (float) Math.sin(q) * r, cy = r - .12f - (float) Math.cos(q) * r, w = (float) (Math.PI * 2 * r / n) * .56f; float zz = -.55f + (i < n / 2 ? .1f : -.3f) ; m.push().move(cx, cy, zz).rz(q); m.box(-w, -.34f, -.7f, w, -.02f, .7f, i % 2 == 0 ? "red_loop" : "white", c); m.box(-w, -.04f, -.7f, w, 0, .7f, "loop_road", c); m.pop(); } }
            case "cannon" -> { float a = g == null ? s.num("aim") : g.angle(); m.push().move(0, .8f, 0).rz(Math.toRadians(a) - PI / 2); m.box(-.7f, -.8f, -.7f, .7f, .8f, .7f, "wood_cannon", c); m.box(-.76f, .5f, -.76f, .76f, .68f, .76f, "metal_cannon", c); m.box(-.76f, -.68f, -.76f, .76f, -.5f, .76f, "metal_cannon", c); m.box(-.5f, .79f, -.5f, .5f, .82f, .5f, "white", 0xFF14101E); m.pop(); }
            case "sign" -> { m.box(-.07f, 0, -.07f, .07f, .5f, .07f, "bark_sign", c); m.box(-.55f, .45f, -.06f, .55f, 1.15f, .06f, "wood_sign", c); for (int i = 0; i < 3; i++) m.box(-.4f, .94f - i * .17f, .06f, i == 2 ? .1f : .4f, 1 - i * .17f, .08f, "bark_sign", c); }
            case "npc" -> { m.push(); who(m, s.get("who"), t, c); m.pop(); }
            case "pipe" -> pipe(m, s, c);
            default -> { }
        }
    }
    /** the people in the story */
    public static void who(Mesh m, String who, float t, int c) {
        switch (who) {
            case "gizmo" -> person(m, Gfx.GIZMO, false, stand(t), c, Power.SMALL, t);
            case "volta" -> person(m, Gfx.VOLTA, true, stand(t), c, Power.SMALL, t);
            case "you" -> person(m, Gfx.YOU, false, stand(t), c, Power.SMALL, t);
            case "surge", "driller", "clog", "frostbyte", "gearhead", "blackout", "gust", "unplug" -> { m.tex(0); Foe f = new Foe(who, null); f.left = false; m.push().ry(-.6f); if (who.equals("unplug")) m.scale(.72f); foe(m, f, t, c); m.pop(); }
            default -> { m.tex(0); m.move(0, .7f + .08f * (float) Math.sin(t * .07f), 0); m.cube(0, .3f, 0, .7f, .7f, .7f, "dot_f", "dot_s", "dot_s", c); m.flat("halo", 0, -.75f, -.4f, 2.1f, 2.1f, 0x803DF08A); for (int k = -1; k <= 1; k += 2) m.cube(k * .2f, -.14f, 0, .06f, .22f, .06f, "metal", c); }
        }
    }
    public static void pipe(Mesh m, Spawn s, int c) {
        int n = Math.max(1, s.whole("len")), k = Mesh.mul(c, pipe(s.get("color")));
        m.push();
        switch (s.get("dir")) { case "down" -> m.rz(PI); case "left" -> m.move(0, 1, 0).rz(PI / 2); case "right" -> m.move(0, 1, 0).rz(-PI / 2); default -> { } }
        for (int i = 0; i < n; i++) { float b = i == 0 ? .5f : 0; if (i == 0) m.box(-1.08f, -.5f, -1.08f, 1.08f, 0, 1.08f, "pipe", "pipe", "pipe_mouth", k); m.box(-.94f, -1 - i, -.94f, .94f, -i - b, .94f, "pipe", k); }
        m.pop();
    }
    public static void scenery(Mesh m, Spawn s, float t, int c) {
        m.push().move(0, 0, s.is("back") ? -1.7f : 0); float sway = (float) Math.sin(t * .02f + s.x) * .05f;
        switch (s.type) {
            case "palm" -> { float h = 3 + s.whole("size") * .5f; for (float y = 0; y < h; y += .5f) m.cube((float) Math.sin(y * .25f) * .5f, y + .25f, 0, .34f, .54f, .34f, "palm_trunk", c); m.push().move((float) Math.sin(h * .25f) * .5f + sway, h, 0); for (int i = 0; i < 6; i++) { m.push().ry(i * PI / 3).rz(-.35f); m.box(.1f, -.06f, -.22f, 1.1f, .06f, .22f, "palm_leaf", c); m.move(1.05f, 0, 0).rz(-.6f); m.box(0, -.05f, -.17f, .8f, .05f, .17f, "palm_leaf", c); m.pop(); } m.pop(); }
            case "bush" -> { float k = 1 + s.whole("size") * .5f; m.cube(0, .35f * k, 0, 1.5f * k, .7f * k, 1, "bush_big", c); m.cube(-.4f * k, .6f * k, .1f, .8f * k, .6f * k, .8f, "bush_big", Mesh.shade(c, 1.06f)); m.cube(.4f * k, .5f * k, .15f, .7f * k, .5f * k, .8f, "bush_big", Mesh.shade(c, .95f)); }
            case "prop" -> { if (s.get("look").equals("muncher")) { float b = (float) Math.abs(Math.sin(t * .12f)) * .08f; m.box(-.42f, 0, -.4f, .42f, .8f + b, .4f, "muncher", c); } else m.box(-.5f, 0, -.1f, .5f, 2, .1f, "wood_door", Mesh.shade(c, .7f)); }
            case "tree" -> { m.box(-.28f, 0, -.28f, .28f, 2.4f, .28f, "bark_tree", c); m.push().move(sway, 0, 0); m.cube(0, 3.2f, 0, 2.6f, 1.8f, 2.2f, "leaf_tree", c); m.cube(.2f, 4.2f, 0, 1.7f, 1, 1.5f, "leaf_tree", Mesh.shade(c, 1.1f)); m.cube(-.8f, 2.7f, .5f, 1.2f, .9f, 1.2f, "leaf_tree", Mesh.shade(c, .92f)); m.pop(); }
            case "pine" -> { m.box(-.22f, 0, -.22f, .22f, 1.4f, .22f, "bark_pine", c); for (int i = 0; i < 4; i++) { float w = 2.6f - i * .6f; m.cube(sway * i, 1.5f + i * .95f, 0, w, .8f, w, "leaf_night", c); m.cube(sway * i, 1.95f + i * .95f, 0, w * .86f, .18f, w * .86f, "leaf_snow", c); } }
            case "rock" -> { m.box(-.9f, 0, -.6f, .7f, .9f, .6f, "stone_rock", c); m.box(-.3f, .5f, -.4f, 1, 1.4f, .5f, "stone_rock", Mesh.shade(c, 1.1f)); }
            case "bigcrystal" -> { for (int i = 0; i < 4; i++) { m.push().move(-.7f + i * .45f, 0, (i % 2) * .4f).rz((1.4 - i) * .22); float h = new float[]{1.4f, 2.8f, 2.1f, 1.2f}[i]; m.box(-.24f, -.2f, -.24f, .24f, h, .24f, "crystalside_bigcrystal", Mesh.fade(c, .97f)); m.cube(0, h + .1f, 0, .28f, .24f, .28f, "crystalside_bigcrystal", Mesh.shade(c, 1.2f)); m.pop(); } }
            case "lamp" -> { m.box(-.08f, 0, -.08f, .08f, 2.4f, .08f, "cord_lamp", c); m.cube(0, 2.6f, 0, .5f, .5f, .5f, "glow", W); m.cube(0, 2.9f, 0, .7f, .12f, .7f, "cord_lamp", c); m.flat("halo", 0, 1.1f, .4f, 3, 3, 0x70FFE9A0); }
            case "gear" -> { m.push().move(0, 1.5f, -.6f).rz(t * .01f); for (int i = 0; i < 4; i++) { m.push().rz(i * PI / 4); m.cube(0, 0, 0, 3, .5f, .4f, "metal_gear", Mesh.shade(c, .8f)); m.pop(); } for (int i = 0; i < 2; i++) { m.push().rz(i * PI / 4); m.cube(0, 0, 0, 2, 2, .5f, "metal_gear", Mesh.shade(c, .72f)); m.pop(); } m.cube(0, 0, .1f, .6f, .6f, .6f, "copper_gear", c); m.pop(); }
            case "tv" -> { m.box(-.9f, .3f, -.5f, .9f, 1.7f, .4f, "screen_tv", "blaster_s_tv", "blaster_s_tv", c); m.box(-.6f, 0, -.3f, .6f, .3f, .2f, "blaster_s_tv", c); m.push().move(0, 1.7f, 0).rz(.5); m.box(-.03f, 0, -.03f, .03f, .8f, .03f, "metal_tv", c); m.pop().push().move(0, 1.7f, 0).rz(-.5); m.box(-.03f, 0, -.03f, .03f, .8f, .03f, "metal_tv", c); m.pop(); }
            case "plug" -> { m.push().move(0, .6f, 0).rz(.4); m.box(-.6f, -.4f, -.4f, .3f, .4f, .4f, "blaster_s_plug", c); m.box(.3f, .12f, -.1f, .8f, .26f, .1f, "prong_plug", c); m.box(.3f, -.26f, -.1f, .8f, -.12f, .1f, "prong_plug", c); m.pop(); for (int i = 0; i < 5; i++) m.cube(-.8f - i * .35f, .25f + (float) Math.sin(i) * .15f, 0, .4f, .16f, .16f, "cord_plug", c); }
            case "arrow" -> { m.pop().push().move(0, .5f, 0).rz(switch (s.get("dir")) { case "up" -> PI / 2; case "down" -> -PI / 2; case "left" -> PI; default -> 0; }); float b = (float) Math.sin(t * .12f) * .1f; m.cube(-.15f + b, 0, 0, .6f, .24f, .16f, "nibbler_fin_arrow", c); for (int i = 0; i < 3; i++) m.cube(.2f + i * .12f + b, 0, 0, .13f, .66f - i * .22f, .16f, "nibbler_fin_arrow", c); }
            default -> { }
        }
        m.pop();
    }
    private Models() {}
}
