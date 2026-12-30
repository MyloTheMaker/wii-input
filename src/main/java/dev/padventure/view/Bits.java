package dev.padventure.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Sparks, dust and numbers. Only to look at. */
public final class Bits {
    private static final class Bit { String pic; float x, y, z, vx, vy, g, size, grow, spin; int c, age, life; boolean box; }
    private final List<Bit> all = new ArrayList<>();
    private final Random r = new Random();
    private float n(float a) { return (r.nextFloat() - .5f) * 2 * a; }
    private Bit add(String pic, float x, float y, int layer, float vx, float vy, float g, float size, int c, int life) { Bit b = new Bit(); b.pic = pic; b.x = x; b.y = y; b.z = Stage.z(layer) + .9f; b.vx = vx; b.vy = vy; b.g = g; b.size = size; b.c = c; b.life = life; if (all.size() < 500) all.add(b); return b; }
    private void many(int n, String pic, float x, float y, int l, float speed, float g, float size, int c, int life) { for (int i = 0; i < n; i++) add(pic, x + n(.2f), y + n(.2f), l, n(speed), n(speed) + (g > 0 ? speed * .6f : 0), g, size * (.7f + r.nextFloat() * .6f), c, life + r.nextInt(life / 2 + 1)); }
    public void see(String what, float x, float y, int l) {
        switch (what) {
            case "coin" -> many(4, "shine", x, y, l, .05f, 0, .4f, 0xFFFFE066, 16);
            case "land", "skid" -> many(what.equals("land") ? 4 : 1, "puff", x, y + .12f, l, .04f, -.0004f, .3f, 0x90FFFFFF, 14);
            case "jump3", "walljump", "dash", "roll", "rev" -> many(6, "puff", x, y + .15f, l, .07f, -.0005f, .35f, 0xA0FFFFFF, 18);
            case "stomp", "knock", "kick", "bosshit" -> { Bit b = add("shine", x, y, l, 0, 0, 0, 1.3f, 0xFFFFF4B0, 10); b.grow = .08f; many(5, "shine", x, y, l, .09f, 0, .3f, 0xFFFFE066, 16); }
            case "slam", "bossdown", "blast" -> { boolean big = !what.equals("slam"); for (int i = 0; i < (big ? 22 : 10); i++) add("puff", x + n(.4f), y + .2f, l, n(big ? .16f : .14f), Math.abs(n(big ? .14f : .05f)), .002f, big ? .8f : .45f, big && i % 2 == 0 ? 0xE0FFA84A : 0xB0FFFFFF, 26); if (big) { Bit b = add("ring", x, y, l, 0, 0, 0, 1, 0xFFFFE8B0, 16); b.grow = .3f; } }
            case "shatter" -> { for (int i = 0; i < 6; i++) { Bit b = add("cracked", x + n(.3f), y + n(.3f), l, n(.1f), .1f + r.nextFloat() * .14f, .012f, .34f, 0xFFFFC8A0, 50); b.box = true; b.spin = n(.3f); } }
            case "grow", "swallow", "star", "keep", "check", "unlock", "key", "life" -> { many(14, "shine", x, y, l, .11f, 0, .45f, what.equals("life") ? 0xFF8FFF8F : 0xFFFFF07A, 26); Bit b = add("ring", x, y, l, 0, 0, 0, .8f, 0xC0FFFFFF, 14); b.grow = .16f; }
            case "medal", "goal", "bosswin", "odd", "oddend" -> { for (int i = 0; i < 34; i++) add(i % 3 == 0 ? "shine" : "chip", x + n(what.equals("medal") ? .5f : 11), y + n(what.equals("medal") ? .5f : 6), l, n(.08f), n(.08f) + .05f, .002f, .4f, Models.rainbow(r.nextFloat()), 60); }
            case "hurt", "die" -> many(10, "shine", x, y, l, .12f, 0, .5f, 0xFFFF7A7A, 22);
            case "splash" -> { for (int i = 0; i < 10; i++) add("puff", x + n(.4f), y, l, n(.05f), .08f + r.nextFloat() * .1f, .009f, .2f, 0xD0A8E4FF, 30); }
            case "skim" -> many(3, "puff", x, y, l, .05f, .008f, .2f, 0xC0C8F0FF, 16);
            case "swim" -> { for (int i = 0; i < 3; i++) add("ring", x + n(.3f), y + n(.4f), l, n(.01f), .03f, 0, .22f, 0xC0FFFFFF, 50); }
            case "grind", "rail", "spark" -> many(4, "chip", x, y, l, .11f, .008f, .12f, 0xFFFFE066, 18);
            case "spring", "boing", "hop", "note", "cannon", "flap", "puff", "pop" -> { Bit b = add("ring", x, y + .2f, l, 0, 0, 0, .7f, 0xE0FFFFFF, 12); b.grow = .12f; many(5, "puff", x, y, l, .07f, -.0005f, .3f, 0xA0FFFFFF, 16); }
            case "freeze", "chips" -> many(10, "crystal", x, y, l, .09f, .006f, .35f, 0xFFD0F6FF, 26);
            case "puffsmoke", "sprout" -> many(7, "puff", x, y, l, .06f, -.0008f, .45f, 0xB0FFFFFF, 22);
            case "spin" -> { Bit b = add("ring", x, y, l, 0, 0, 0, 1.1f, 0xB0E8FCFF, 10); b.grow = .12f; }
            case "zap", "charge", "throw" -> many(3, "shine", x, y, l, .06f, 0, .4f, 0xFFFFF07A, 14);
            default -> { }
        }
    }
    public void tick() { for (int i = all.size() - 1; i >= 0; i--) { Bit b = all.get(i); if (++b.age > b.life) { all.remove(i); continue; } b.x += b.vx; b.y += b.vy; b.vy -= b.g; b.size += b.grow; if (b.g <= 0) { b.vx *= .94f; b.vy *= .94f; } } }
    public void draw(Mesh m, float a) { m.tex(0); for (Bit b : all) { float k = 1 - (b.age + a) / (b.life + 1f); if (b.box) { m.push().move(b.x + b.vx * a, b.y + b.vy * a, b.z).rz(b.age * b.spin).ry(b.age * .1f); m.cube(0, 0, 0, b.size, b.size, b.size, b.pic, b.c); m.pop(); } else m.flat(b.pic, b.x + b.vx * a, b.y + b.vy * a - b.size / 2, b.z, b.size, b.size, Mesh.fade(b.c, Math.min(1, k * 2))); } }
    public void clear() { all.clear(); }
}
