package dev.padventure.tools;

import dev.padventure.game.Area;
import dev.padventure.game.Level;
import dev.padventure.game.Spawn;
import dev.padventure.game.Tile;
import java.util.ArrayList;
import java.util.List;

/** Draws the demo's levels. */
final class Pen {
    final Level level = new Level();
    /** the way through, for the automatic player: area, layer, x, y */
    final List<float[]> way = new ArrayList<>();
    /** how to get to a medal, when it isn't obvious */
    final java.util.Map<Integer, List<float[]>> hints = new java.util.HashMap<>();
    Pen hint(int medal, int area, int layer, double x, double y, int... kind) { hints.computeIfAbsent(medal, k -> new ArrayList<>()).add(kind.length > 0 ? new float[]{area, layer, (float) x, (float) y, kind[0]} : new float[]{area, layer, (float) x, (float) y}); return this; }
    Area a; int l;
    Pen(String id, String name, int time) { level.id = id; level.name = name; level.time = time; }
    Pen area(String name, String theme, int w, int h, int layers) { a = new Area(w, h, layers); a.name = name; a.theme = theme; level.areas.add(a); l = 0; return this; }
    dev.padventure.game.Badge badge = dev.padventure.game.Badge.NONE;
    /** a closed room: rock all around, the floor and the ceiling at these heights */
    Pen cave(String name, String theme, int w, int h, int floor, int roof, int layers) { area(name, theme, w, h, layers); return box(0, 0, w, floor, Tile.GROUND).box(0, roof, w, h - roof, Tile.GROUND).box(0, 0, 1, h, Tile.GROUND).box(w - 1, 0, 1, h, Tile.GROUND); }
    Pen hole(int x, int x2) { return box(x, 0, x2 - x, 6, Tile.AIR); }
    /** a hole with something hot in it, for floors at that height */
    Pen pit(int x, int x2, int floor, Tile t) { return box(x, 1, x2 - x, floor - 1, Tile.AIR).box(x, 1, x2 - x, Math.max(1, floor - 2), t); }
    Pen sign(double x, double y, String t) { return thing("sign", x, y, "text", t); }
    Pen move(double x, double y, int w, String pts, double v) { return thing("platform", x, y, "w", w, "points", pts, "speed", v); }
    Pen falls(double y, double... xs) { for (double x : xs) thing("platform", x, y, "w", 2, "move", "fall"); return this; }
    /** something in the back layer, only to look at */
    Pen back(int y, int step, String... what) { int was = l; layer(1).box(0, 0, a.w, y, Tile.GROUND); for (int x = 6, i = 0; x < a.w - 5; x += step, i++) thing(what[i % what.length], x, y); return layer(was); }
    /** a room with a boss in it, behind a door called b */
    Pen boss(String type, String theme, int area) { cave("Boss", theme, 32, 20, 4, 17, 1).box(1, 4, 1, 13, Tile.GROUND).box(30, 4, 1, 13, Tile.GROUND).thing("door", 4.5, 4, "id", "b").thing(type, 20, 4).row(7, 8, "===").row(22, 8, "===").put(4, 12, Tile.TORCH).put(27, 12, Tile.TORCH); return to(area, 0, 15, -1); }
    /** the boss gets a level of their own, and the door to them ends this one. Gives back that level, or null */
    Pen split() {
        int at = -1; Spawn who = null; for (int i = 0; i < level.areas.size(); i++) for (Spawn s : level.areas.get(i).things) if (dev.padventure.game.Foe.BOSSES.containsKey(s.type)) { at = i; who = s; }
        if (at < 1) return null; Pen b = new Pen(level.id + "_boss", dev.padventure.game.Thing.of(who.type).title.replace(" (boss)", ""), 300); Area r = level.areas.remove(at); b.level.areas.add(r); b.a = r; b.badge = badge;
        for (Spawn s : r.things) if (s.type.equals("door")) { r.things.set(r.things.indexOf(s), new Spawn("start", s.x, s.y, s.layer)); break; }
        // something to hold on to, for who comes in small
        if (r.get(0, 6, 5) == 0) { b.l = 0; b.put(2, 7, Tile.PRIZE).in(2, 7, "heart"); }
        String to = at + ":"; for (Area q : level.areas) for (Spawn s : q.things) { String g = s.get("to"); if (g.startsWith(to)) { s.p.remove("to"); s.with("ends", 1); } else if (g.matches("\\d+:.*") && g.charAt(0) - '0' > at) s.with("to", (g.charAt(0) - '1') + g.substring(1)); }
        for (float[] w : List.copyOf(way)) if ((int) w[0] == at) { way.remove(w); w[0] = 0; b.way.add(w); } else if (w[0] > at) w[0]--;
        for (var l : hints.values()) for (float[] w : l) if (w[0] > at) w[0]--;
        return b;
    }
    Pen layer(int i) { l = i; return this; }
    Pen box(int x, int y, int w, int h, Tile t) { for (int i = 0; i < w; i++) for (int k = 0; k < h; k++) a.put(l, x + i, y + k, t.ordinal()); return this; }
    /** ground from x to x2 (not included), its top at y */
    Pen ground(int x, int x2, int y) { return box(x, 0, x2 - x, y, Tile.GROUND); }
    Pen put(int x, int y, Tile t) { a.put(l, x, y, t.ordinal()); return this; }
    /** a row of tiles, one letter each */
    Pen row(int x, int y, String s) { for (int i = 0; i < s.length(); i++) { Tile t = switch (s.charAt(i)) { case 'b' -> Tile.BRICK; case 'p' -> Tile.PRIZE; case 'c' -> Tile.COIN; case 'h' -> Tile.HARD; case 'w' -> Tile.WOOD; case 'o' -> Tile.CLOUD; case '=' -> Tile.PLANK; case 'x' -> Tile.SPIKES; case 'k' -> Tile.CRACKED; case 'n' -> Tile.NOTE; case 'd' -> Tile.DONUT; case 'i' -> Tile.ICE; case 'r' -> Tile.RED; case 'u' -> Tile.BLUE; case 's' -> Tile.SWITCH; case '>' -> Tile.DASH_R; case 'j' -> Tile.SLIME; case 'g' -> Tile.GROUND; case 'l' -> Tile.LOCK; case 'v' -> Tile.VINE; case 'G' -> Tile.GLASS; case '?' -> Tile.HIDDEN; case 'R' -> Tile.BELT_R; case 'L' -> Tile.BELT_L; case 'A' -> Tile.BEAT_A; case 'B' -> Tile.BEAT_B; case '<' -> Tile.DASH_L; case 'q' -> Tile.SAND; case 't' -> Tile.TORCH; case '.' -> null; default -> null; }; if (t != null) put(x + i, y, t); } return this; }
    Pen in(int x, int y, String what) { if (!Tile.of(a.get(l, x, y)).prize && Tile.of(a.get(l, x, y)) != Tile.BRICK) put(x, y, Tile.PRIZE); a.inside.get(l).put(y * a.w + x, what); return this; }
    Pen arc(int x, int y, int n, int up) { for (int i = 0; i < n; i++) put(x + i, y + Math.round(up * (float) Math.sin(Math.PI * i / (n - 1))), Tile.COIN); return this; }
    /** up to the right, 45 degrees, from height y at x, n steps, solid below */
    Pen up(int x, int y, int n) { for (int i = 0; i < n; i++) { put(x + i, y + i, Tile.SLOPE_R); box(x + i, 0, 1, y + i, Tile.GROUND); } return this; }
    Pen down(int x, int y, int n) { for (int i = 0; i < n; i++) { put(x + i, y - 1 - i, Tile.SLOPE_L); box(x + i, 0, 1, y - 1 - i, Tile.GROUND); } return this; }
    Pen gup(int x, int y, int n) { for (int i = 0; i < n; i++) { put(x + i * 2, y + i, Tile.GENTLE_R1); put(x + i * 2 + 1, y + i, Tile.GENTLE_R2); box(x + i * 2, 0, 2, y + i, Tile.GROUND); } return this; }
    Pen gdown(int x, int y, int n) { for (int i = 0; i < n; i++) { put(x + i * 2, y - 1 - i, Tile.GENTLE_L1); put(x + i * 2 + 1, y - 1 - i, Tile.GENTLE_L2); box(x + i * 2, 0, 2, y - 1 - i, Tile.GROUND); } return this; }
    Pen thing(String type, double x, double y, Object... p) { Spawn s = new Spawn(type, (float) x, (float) y, l); for (int i = 0; i + 1 < p.length; i += 2) s.with(p[i].toString(), p[i + 1]); a.things.add(s); return this; }
    Pen foes(String type, double y, double... xs) { for (double x : xs) thing(type, x, y); return this; }
    Pen pipe(String id, String to, int x, int y, String dir, int len, String color) { return thing("pipe", x, y, "id", id, "to", to, "dir", dir, "len", len, "color", color); }
    Pen medal(int n, double x, double y) { return thing("medal", x, y, "n", n); }
    /** little things to look at along the ground */
    Pen deco(int from, int to, int seed, Tile... t) { java.util.Random r = new java.util.Random(seed); for (int x = from; x < to; x++) if (r.nextInt(3) == 0) for (int y = 1; y < a.h; y++) if (Tile.of(a.get(l, x, y - 1)) == Tile.GROUND && a.get(l, x, y) == 0) { put(x, y, t[r.nextInt(t.length)]); break; } return this; }
    Pen to(double x, double y) { way.add(new float[]{level.areas.size() - 1, l, (float) x, (float) y}); return this; }
    /** take the key that's there */
    Pen key(int area, int layer, double x, double y) { way.add(new float[]{area, layer, (float) x, (float) y, 3}); return this; }
    /** go in there */
    Pen enter(int area, double x, double y) { way.add(new float[]{area, 0, (float) x, (float) y, 1}); return this; }
    /** the switch has to be like this */
    Pen flip(int area, double x, double y, boolean on) { way.add(new float[]{area, 0, (float) x, (float) y, on ? 5 : 4}); return this; }
    /** a new Fizzler whenever there's none left, so nobody gets stuck in front of a cracked wall */
    Pen refill(int x, int w, int y) { return thing("zone", x, y, "kind", "spawn", "w", w, "h", 4, "text", "fizz"); }
    /** get rid of that block, with somebody who explodes */
    Pen boom(int area, int x, int y) { way.add(new float[]{area, 0, x, y, 2}); return this; }
    Pen to(int area, int layer, double x, double y) { way.add(new float[]{area, layer, (float) x, (float) y}); return this; }
}
