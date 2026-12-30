package dev.padventure.tools;

import dev.padventure.game.Ctl;
import dev.padventure.game.Foe;
import dev.padventure.game.Ent;
import dev.padventure.game.Player;
import dev.padventure.game.Power;
import dev.padventure.game.Sim;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Plays a level by trying everything a bit and keeping what gets furthest. Proof that it can be finished with the ordinary moves. */
final class Solve {
    static final int J = Ctl.JUMP, R = Ctl.RUN, L = Ctl.LEFT, D = Ctl.RIGHT, U = Ctl.UP, S = Ctl.DOWN;
    static final int[] MOVES = {D | R, D | R | J, D, D | J, 0, J, L, L | J, L | R | J, U, S, D | Ctl.SPIN, L | R, U | J, S | J};
    static final class Node { Sim s; int way; double score; Node from; int move; int age; }

    /** frames it took, or -1 */
    static int run(Pen p, int width, int most, boolean say) {
        Node n = search(p, width, most, say);
        // it doesn't think ahead: give it more tries before calling a level impossible
        for (int k = 2; n == null && k <= Integer.getInteger("tries", 4); k++) n = search(p, width * k, most, say);
        return n == null ? -1 : n.s.time;
    }
    /** medal n, or the secret way out when n is 0, from the nearest place on the way */
    static boolean extra(Pen p, int area, int layer, float x, float y, int n, int width) {
        List<float[]> old = new ArrayList<>(p.way);
        float[] from = null; double best = 1e9;
        Set<Integer> before = new HashSet<>();
        for (float[] w : old) if ((int) w[0] == area && (int) w[1] == layer && w[3] >= 0) { double d = Math.abs(w[2] - x) + Math.abs(w[3] - y) * .5 + (w[2] > x ? 3 : 0); if (d < best) { best = d; from = w; } }
        for (var s : p.level.areas.get(area).things) if (s.layer == layer && (s.type.equals("check") || s.type.equals("start") || s.type.equals("pipe") && !s.get("dir").equals("down") || s.type.equals("door"))) { double d = Math.abs(s.x - x) + Math.abs(s.y - y) * .5 + (s.x > x ? 3 : 0); if (d < best) { best = d; from = new float[]{area, layer, s.x, s.y}; } }
        p.way.clear();
        for (float[] h : p.hints.getOrDefault(n, List.of())) { if (h.length > 4 && h[4] == 9) from = h; else p.way.add(h); }
        if (from == null) return false;
        p.way.add(new float[]{area, layer, x, y});
        start = new Sim.Back((int) from[0], from[2], from[3] + .05f, (int) from[1]); want = n;
        Node r = search(p, width, 260, false);
        System.out.printf("   %s %s %d from %.0f,%.0f: %s%n", p.level.id, n == 0 ? "secret" : "medal", n, from[2], from[3], r == null ? "NO" : "yes, " + r.s.time / 60 + " s");
        start = null; want = -1; p.way.clear(); p.way.addAll(old);
        return r != null;
    }
    private static Sim.Back start; private static int want = -1;
    static Node search(Pen p, int width, int most, boolean say) {
        Node first = new Node();
        first.s = new Sim(p.level, start, 1);
        first.s.players.get(0).power = Power.BIG; first.s.players.get(0).badge = p.badge;
        List<Node> beam = List.of(first);
        int best = -1; long t0 = System.nanoTime();
        for (int step = 0; step < most; step++) {
            List<Node> next = beam.parallelStream().flatMap(n -> { List<Node> l = new ArrayList<>(); for (int m = 0; m < MOVES.length; m++) { Node q = go(p, n, m); if (q != null) l.add(q); } return l.stream(); }).toList();
            if (next.isEmpty()) { if (say) System.out.println("   everybody died near " + where(beam.get(0))); return null; }
            for (Node n : next) if (want > 0 ? (n.s.medals >> want - 1 & 1) != 0 : n.s.done != null) return n;
            List<Node> all = new ArrayList<>(next);
            all.sort(Comparator.comparingDouble(n -> -n.score));
            Set<Long> seen = new HashSet<>();
            List<Node> keep = new ArrayList<>();
            for (Node n : all) { Player q = n.s.players.get(0); long k = n.way * 1000003L ^ Math.round(q.x * 1.6f) * 7919L ^ Math.round(q.y * 1.6f) * 104729L ^ Math.round(q.vx * 14) * 1299709L ^ Math.round(q.vy * 7) * 15485863L ^ q.layer * 32452843L ^ q.mode.ordinal() * 49979687L ^ (n.s.boss == null ? 0 : n.s.boss.hp * 86028121L); for (Ent e : n.s.ents()) if (e instanceof Foe f && f.type.equals("fizz") && (f.lit || f.held != null)) k ^= (Math.round(f.x) * 31 + (f.held != null ? 7 : 0) + 1) * 122949823L; if (seen.add(k)) keep.add(n); }
            // mostly the best, and some of the others: sometimes the way forward is to wait
            if (keep.size() > width) { int top = width * 2 / 3; List<Node> some = new ArrayList<>(keep.subList(0, top)); for (int i = 0; i < width - top; i++) some.add(keep.get(top + (keep.size() - top) * i / (width - top))); keep = some; }
            beam = keep;
            if (beam.get(0).way > best) { best = beam.get(0).way; if (say) System.out.printf("   %d/%d at %s, %.1fs played, %.0fs%n", best, p.way.size(), where(beam.get(0)), beam.get(0).s.time / 60f, (System.nanoTime() - t0) / 1e9); }
        }
        if (say) for (Ent e : beam.get(0).s.ents()) if (e.type.equals("fizz")) System.out.println("   fizz " + e.x + "," + e.y + " " + ((Foe) e).lit);
        if (System.getProperty("trace") != null) for (Node n = beam.get(0); n != null; n = n.from) if (n.s.time % 32 == 0) System.out.printf("   %d me %.1f,%.1f %s safe %d boss %d at %.1f,%.1f phase %d wait %d stun %b%n", n.s.time, n.s.players.get(0).x, n.s.players.get(0).y, n.s.players.get(0).mode, n.s.players.get(0).safe, n.s.boss == null ? -1 : n.s.boss.hp, n.s.boss == null ? 0 : n.s.boss.x, n.s.boss == null ? 0 : n.s.boss.y, n.s.boss == null ? 0 : n.s.boss.phase, n.s.boss == null ? 0 : n.s.boss.wait, n.s.boss != null && n.s.boss.stunned);
        if (say) System.out.println("   gave up at " + where(beam.get(0)) + " wanting " + java.util.Arrays.toString(p.way.get(Math.min(p.way.size() - 1, beam.get(0).way))));
        return null;
    }
    private static String where(Node n) { Player q = n.s.players.get(0); return String.format("area %d layer %d x %.1f y %.1f %s %s keys %d%s", n.s.area, q.layer, q.x, q.y, q.mode, q.power, n.s.keys, n.s.boss == null ? "" : " boss " + n.s.boss.hp); }
    private static Node go(Pen p, Node n, int m) {
        Node q = new Node();
        synchronized (n.s) { q.s = n.s.copy(); }
        q.from = n; q.move = m; q.way = n.way;
        Player a = q.s.players.get(0);
        int b = MOVES[m];
        for (int i = 0; i < 8; i++) {
            a.in.next(i == 0 ? b & ~(J | S | Ctl.SPIN) : b, 0, 0); // let go first, so it counts as pressed again
            if (i == 0 && a.vy > .05f && (b & J) != 0) a.in.next(b, 0, 0);
            q.s.tick(); q.s.fx.clear(); q.s.talk.clear(); a.in.seen();
            if (a.mode == Player.Mode.DEAD) return null;
            if (want > 0 ? (q.s.medals >> want - 1 & 1) != 0 : q.s.done != null) return q;
            while (q.way < p.way.size() - 1 && near(q, p.way.get(q.way))) q.way++;
        }
        float[] w = p.way.get(q.way);
        double d;
        boolean here = (int) w[0] == q.s.area;
        if (here && w.length > 4 && w[4] == 2) {
            double far = 1e9;
            for (Ent e : q.s.ents()) if (e instanceof Foe f && f.type.equals("fizz") && f.dying == 0) far = Math.min(far, f.lit ? Math.abs(f.x - w[2] - .5) * 2 - (230 - f.wait) * .02 : 30 + Math.abs(a.x - f.x) + Math.abs(a.y - f.y) * .3 + Math.abs(f.x - w[2]) * .3);
            d = far > 1e8 ? 500 : far + (far < 25 ? Math.max(0, 4 - Math.abs(a.x - w[2])) : 0);
        } else if (here && w[3] < 0) { // a boss
            Foe f = null; for (Ent e : q.s.ents()) if (e instanceof Foe g && g.boss()) f = g;
            if (f == null) d = 0; else { double away = Math.hypot(a.x - f.x, a.y - f.y - 1); d = f.hp * 100 + (f.stunned ? Math.abs(a.x - f.x) * 1.5 + (a.vy < 0 && a.y > f.y + f.h * .5 ? 0 : 6) : Math.abs(away - 7) * 1.2) + (a.small() ? 60 : 0); if (f.type.equals("gearhead")) { double near = 20; for (Ent e : q.s.ents()) if (e instanceof Foe z && z.type.equals("fizz") && z.dying == 0) near = Math.min(near, z.lit ? Math.abs(z.x - f.x) - (230 - z.wait) * .02 : 8 + Math.abs(z.x - a.x)); d = f.hp * 100 + near * 2 + (a.small() ? 60 : 0) + (Math.abs(a.x - f.x) < 3 ? 6 : 0); } if (f.dying > 0) d = 0; }
        } else if (((int) w[0] != q.s.area || (int) w[1] != a.layer) && q.way > 0) { float[] v = p.way.get(q.way - 1); boolean go = a.mode == Player.Mode.WARP || a.mode == Player.Mode.HOP; d = go ? 700 - q.s.warpT : (int) v[0] == q.s.area && (int) v[1] == a.layer ? 800 + Math.abs(a.x - v[2]) * 2 + Math.abs(a.y - v[3]) * 2 : 950; } else d = Math.abs(a.x - w[2]) + Math.abs(a.y - w[3]) * .5 + (a.y < w[3] - 2.6 && Math.abs(a.x - w[2]) < 3 ? 6 : 0) + (a.layer != (int) w[1] ? 40 : 0);
        if (a.mode == Player.Mode.WARP) d = 700 - q.s.warpT;
        q.score = q.way * 1000 - d - (a.small() ? 4 : 0) - q.s.time * .0004;
        return q;
    }
    private static boolean near(Node q, float[] w) { Player a = q.s.players.get(0); if (w.length > 4 && (int) w[0] == q.s.area) return w[4] >= 4 ? q.s.on == (w[4] == 5) && Math.abs(a.x - w[2]) < 2 : w[4] == 3 ? q.s.keys > 0 && a.layer == (int) w[1] : w[4] == 1 ? q.s.warpT > 0 && Math.abs(a.x - w[2]) < 2 : q.s.at(0, (int) w[2], (int) w[3]) == 0; return (int) w[0] == q.s.area && a.layer == (int) w[1] && Math.abs(a.x - w[2]) < 1.1 && Math.abs(a.y - w[3]) < 1.3 && a.mode != Player.Mode.WARP; }
    /** what was pressed, 8 frames each */
    static List<Integer> moves(Node n) { List<Integer> l = new ArrayList<>(); for (; n.from != null; n = n.from) l.add(0, MOVES[n.move]); return l; }
    private Solve() {}
}
