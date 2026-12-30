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
    Pen layer(int i) { l = i; return this; }
    Pen box(int x, int y, int w, int h, Tile t) { for (int i = 0; i < w; i++) for (int k = 0; k < h; k++) a.set(l, x + i, y + k, t); return this; }
    /** ground from x to x2 (not included), its top at y */
    Pen ground(int x, int x2, int y) { return box(x, 0, x2 - x, y, Tile.GROUND); }
    Pen put(int x, int y, Tile t) { a.set(l, x, y, t); return this; }
    /** a row of tiles, one letter each */
    Pen row(int x, int y, String s) { for (int i = 0; i < s.length(); i++) { Tile t = switch (s.charAt(i)) { case 'b' -> Tile.BRICK; case 'p' -> Tile.PRIZE; case 'c' -> Tile.COIN; case 'h' -> Tile.HARD; case 'w' -> Tile.WOOD; case 'o' -> Tile.CLOUD; case '=' -> Tile.PLANK; case 'x' -> Tile.SPIKES; case 'k' -> Tile.CRACKED; case 'n' -> Tile.NOTE; case 'd' -> Tile.DONUT; case 'i' -> Tile.ICE; case 'r' -> Tile.RED; case 'u' -> Tile.BLUE; case 's' -> Tile.SWITCH; case '>' -> Tile.DASH_R; case 'j' -> Tile.SLIME; case 'g' -> Tile.GROUND; case 'l' -> Tile.LOCK; case 'v' -> Tile.VINE; case 'G' -> Tile.GLASS; case '?' -> Tile.HIDDEN; case 'R' -> Tile.BELT_R; case 'L' -> Tile.BELT_L; default -> null; }; if (t != null) put(x + i, y, t); } return this; }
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
    /** get rid of that block, with somebody who explodes */
    Pen boom(int area, int x, int y) { way.add(new float[]{area, 0, x, y, 2}); return this; }
    Pen to(int area, int layer, double x, double y) { way.add(new float[]{area, layer, (float) x, (float) y}); return this; }
}
