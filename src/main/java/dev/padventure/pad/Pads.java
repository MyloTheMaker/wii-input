package dev.padventure.pad;

import dev.padventure.game.Ctl;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/** All controllers that are there, who holds which, and what their buttons do. */
public final class Pads {
    public static final int MOST = 4;
    /** own settings: family → what each action's buttons are */
    public final TreeMap<String, int[][]> own = new TreeMap<>();
    public List<Pad> all = List.of();
    /** which controller each player holds; null: nobody, or player 1 with whatever is touched */
    public final String[] seat = new String[MOST];
    public final Ctl[] ctl = {new Ctl(), new Ctl(), new Ctl(), new Ctl()};
    /** everybody's buttons together, for menus */
    public final Ctl menu = new Ctl();
    /** what was touched last: prompts show its buttons */
    public Pad last;
    /** this one is being set up: every key counts */
    public String wild;
    /** pressed just now on each controller, by id */
    public final Map<String, TreeSet<Integer>> down = new HashMap<>(), fresh = new HashMap<>();
    private final Map<String, Integer> acts = new HashMap<>();

    public int[][] map(Pad p) { int[][] m = own.get(p.key()); int[][] u = p.layout.usual(); return m != null && m.length == u.length ? m : u; }
    public void set(Pad p, int action, int code) {
        int[][] m = map(p).clone();
        // the same kind of thing can't be on two buttons at once: playing and menus are separate
        int a = action < 9 ? 0 : 9, b = action < 9 ? 9 : m.length;
        for (int i = a; i < b; i++) if (i != action) m[i] = Arrays.stream(m[i]).filter(c -> c != code).toArray();
        m[action] = new int[]{code};
        own.put(p.key(), m);
    }
    public void reset(Pad p) { own.remove(p.key()); }
    public Pad by(String id) { if (id != null) for (Pad p : all) if (p.id.equals(id)) return p; return null; }
    public int seat(Pad p) { for (int i = 0; i < MOST; i++) if (p.id.equals(seat[i])) return i; return -1; }
    /** the button for an action on what's being used, like "Cross" */
    public String prompt(int action) { return prompt(last, action); }
    public String prompt(Pad p, int action) {
        if (p == null) p = all.isEmpty() ? null : all.get(0);
        if (p == null) return Layout.ACTIONS[action];
        int[] m = map(p)[action];
        if (action >= 5 && action <= 8 && p.layout != Layout.KEYS && p.layout != Layout.KEYS2) return Layout.ACTIONS[action].toLowerCase();
        return m.length == 0 ? "-" : p.layout.name(m[0]);
    }

    /** Looks at everything once. list = what's there now. */
    public void look(List<Pad> list) {
        all = list;
        int players = 0; for (String s : seat) if (s != null && by(s) != null) players++;
        int[] held = new int[MOST]; float[][] st = new float[MOST][2]; int every = 0; float mx = 0, my = 0;
        for (Pad p : list) {
            TreeSet<Integer> now = p.take(), was = down.getOrDefault(p.id, new TreeSet<>()), f = new TreeSet<>(now);
            f.removeAll(was); down.put(p.id, now); fresh.put(p.id, f);
            float[] s = p.stick();
            int bits = 0; int[][] m = map(p);
            for (int i = 0; i < m.length; i++) for (int c : m[i]) if (now.contains(c)) { bits |= 1 << i; break; }
            acts.put(p.id, bits);
            if (!f.isEmpty() || Math.hypot(s[0], s[1]) > .5) last = p;
            int q = seat(p);
            if (q < 0 && (seat[0] == null || by(seat[0]) == null)) q = 0; // nobody asked who is who: everything is player 1
            if (q >= 0) { held[q] |= bits; if (Math.hypot(s[0], s[1]) > Math.hypot(st[q][0], st[q][1])) st[q] = s; }
            every |= bits; if (Math.hypot(s[0], s[1]) > Math.hypot(mx, my)) { mx = s[0]; my = s[1]; }
        }
        for (int i = 0; i < MOST; i++) ctl[i].next(held[i], st[i][0], st[i][1]);
        menu.next(every, mx, my);
        down.keySet().removeIf(k -> by(k) == null); fresh.keySet().removeIf(k -> by(k) == null);
        if (last != null && !list.contains(last)) last = null;
    }
    public Map<String, Object> json() { Map<String, Object> m = new LinkedHashMap<>(); for (var e : own.entrySet()) { List<Object> l = new ArrayList<>(); for (int[] c : e.getValue()) { List<Object> q = new ArrayList<>(); for (int x : c) q.add(x); l.add(q); } m.put(e.getKey(), l); } return m; }
    public void read(Map<String, Object> m) { own.clear(); for (var e : m.entrySet()) { List<Object> l = dev.padventure.game.J.list(e.getValue()); if (l.size() != Ctl.COUNT) continue; int[][] o = new int[Ctl.COUNT][]; for (int i = 0; i < o.length; i++) o[i] = dev.padventure.game.J.list(l.get(i)).stream().mapToInt(x -> dev.padventure.game.J.whole(x, 0)).toArray(); own.put(e.getKey(), o); } }
}
