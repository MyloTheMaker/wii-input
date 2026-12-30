package dev.padventure.game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/** How far somebody got in an adventure. */
public final class Save {
    public String adventure = "", place = "start";
    public int world, lives = 5, coins, score;
    /** level → bits: 1 done, 2 secret way found, 4 8 16 the three medals */
    public TreeMap<String, Integer> did = new TreeMap<>();
    /** paths that are open, "world/a/b" */
    public TreeSet<String> open = new TreeSet<>(), seen = new TreeSet<>();
    public List<String> power = new ArrayList<>(), reserve = new ArrayList<>(), badge = new ArrayList<>();
    public List<Integer> who = new ArrayList<>();
    public boolean finished;
    /** what was bought with medals, what those cost, and the most coins from each coin rush */
    public TreeSet<String> bought = new TreeSet<>();
    public int spent;
    public TreeMap<String, Integer> best = new TreeMap<>();
    public List<Integer> hat = new ArrayList<>(), trail = new ArrayList<>();
    /** medals that can still be spent */
    public int purse() { return Math.max(0, medals() - spent); }
    /** how much of an adventure is done, 0 to 100 */
    public int percent(Adventure a) {
        int all = 0, got = 0;
        for (World w : a.worlds) for (World.Node n : w.nodes) if (!n.level.isEmpty() && a.levels.containsKey(n.level)) { int b = bits(n.level); all++; if ((b & 3) != 0) got++; if (n.kind.equals("level") || n.kind.equals("fort") || n.kind.equals("boss")) { all += a.levels.get(n.level).medals(); got += Integer.bitCount(b >> 2 & 7); } }
        return all == 0 ? 0 : Math.min(100, got * 100 / all);
    }

    public int medals() { int n = 0; for (int b : did.values()) n += Integer.bitCount(b >> 2 & 7); return n; }
    public int bits(String level) { return did.getOrDefault(level, 0); }
    public static String key(int w, World.Path p) { return w + "/" + p.a + "/" + p.b; }
    public boolean open(int w, World.Path p) { return p.by.equals("free") || p.by.startsWith("?") && new Need(p.by).ok() || open.contains(key(w, p)); }
    /** what a way on an imported map needs: levels done, medals, and both or either of those */
    private final class Need { final String s; int i = 1; Need(String s) { this.s = s; } boolean ok() { try { return one(); } catch (RuntimeException e) { return false; } }
        private boolean one() { char c = s.charAt(i); if (c == 'y') { i += 3; return true; } if (c == 'n') { i += 2; return false; } if (c == 'l') { int b = bits("wii-" + s.substring(i + 1, i + 6)); boolean secret = s.charAt(i + 6) == 's'; i += 7; return (b & (secret ? 2 : 1)) != 0; } if (c == 't' || c == 'u') { char q = s.charAt(i + 1); int e = i + 2; while (e < s.length() && Character.isDigit(s.charAt(e))) e++; int n = Integer.parseInt(s.substring(i + 2, e)), m = c == 'u' ? purse() : medals(); i = e; return q == '=' ? m == n : q == '!' ? m != n : q == '<' ? m < n : m > n; } i += 2; boolean and = c == '&', v = and; while (true) { boolean x = one(); v = and ? v & x : v | x; if (s.charAt(i++) == ')') return v; } } }
    /** A level is done: opens what comes after it. Gives back what's new. */
    public List<World.Path> won(Adventure a, int w, String node, String how) {
        List<World.Path> l = new ArrayList<>();
        for (World.Path p : a.worlds.get(w).paths) if ((p.a.equals(node) || p.b.equals(node)) && (p.by.equals(how) || p.by.equals("normal") && how.equals("any")) && open.add(key(w, p))) l.add(p);
        return l;
    }
    /** The story has more worlds now than when some games were saved: everything beaten stays beaten, and the ways are opened again from that. */
    public void renew(Adventure a) {
        int now = a.worlds.size() + (int) a.worlds.stream().flatMap(w -> w.nodes.stream()).filter(n -> n.kind.equals("boss")).count() * 100;
        if (version == now) return;
        // bosses used to wait at the end of their castle: who beat the castle has beaten them
        if (version / 100 == 0 && !did.isEmpty()) for (World w : a.worlds) for (World.Path p : w.paths) { World.Node f = w.node(p.a), b = w.node(p.b); if (f != null && b != null && f.kind.equals("fort") && b.kind.equals("boss") && (bits(f.level) & 3) != 0) did.merge(b.level, 1, (x, y) -> x | y); }
        if (version % 100 == a.worlds.size() && now > 100) { for (int w = 0; w < a.worlds.size(); w++) for (World.Node n : a.worlds.get(w).nodes) if (!n.level.isEmpty()) { if ((bits(n.level) & 1) != 0) won(a, w, n.id, "normal"); if ((bits(n.level) & 2) != 0) won(a, w, n.id, "secret"); } }
        else if (version != 0 || !did.isEmpty() || world > 0) { open.clear(); world = 0; place = "start"; for (int w = 0; w < a.worlds.size(); w++) for (World.Node n : a.worlds.get(w).nodes) { int b = bits(n.level); if (n.level.isEmpty()) continue; if ((b & 1) != 0) won(a, w, n.id, "normal"); if ((b & 2) != 0) won(a, w, n.id, "secret"); } finished = false; }
        version = now;
    }
    /** how many worlds there were, and a hundred for each boss with a place of its own */
    public int version;
    public Map<String, Object> json() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("adventure", adventure); m.put("worlds", version); m.put("world", world); m.put("place", place); m.put("lives", lives); m.put("coins", coins); m.put("score", score); m.put("finished", finished);
        m.put("did", new LinkedHashMap<>(did)); m.put("open", new ArrayList<>(open)); m.put("seen", new ArrayList<>(seen)); m.put("power", power); m.put("reserve", reserve); m.put("badge", badge); m.put("who", who); m.put("hat", hat); m.put("trail", trail); m.put("bought", new ArrayList<>(bought)); m.put("spent", spent); m.put("best", new LinkedHashMap<>(best));
        return m;
    }
    public static Save from(Object o) {
        Map<String, Object> m = J.map(o); Save s = new Save();
        s.adventure = J.str(m.get("adventure"), ""); s.world = J.whole(m.get("world"), 0); s.version = J.whole(m.get("worlds"), 0); s.place = J.str(m.get("place"), "start"); s.lives = Math.max(1, J.whole(m.get("lives"), 5)); s.coins = J.whole(m.get("coins"), 0); s.score = J.whole(m.get("score"), 0); s.finished = J.yes(m.get("finished"), false);
        for (var e : J.map(m.get("did")).entrySet()) s.did.put(e.getKey(), J.whole(e.getValue(), 0));
        for (Object q : J.list(m.get("open"))) s.open.add(J.str(q, "")); for (Object q : J.list(m.get("seen"))) s.seen.add(J.str(q, ""));
        for (Object q : J.list(m.get("power"))) s.power.add(J.str(q, "SMALL")); for (Object q : J.list(m.get("reserve"))) s.reserve.add(J.str(q, "")); for (Object q : J.list(m.get("badge"))) s.badge.add(J.str(q, "NONE")); for (Object q : J.list(m.get("who"))) s.who.add(J.whole(q, 0));
        for (Object q : J.list(m.get("hat"))) s.hat.add(J.whole(q, 0)); for (Object q : J.list(m.get("trail"))) s.trail.add(J.whole(q, 0)); for (Object q : J.list(m.get("bought"))) s.bought.add(J.str(q, "")); s.spent = J.whole(m.get("spent"), 0); for (var e : J.map(m.get("best")).entrySet()) s.best.put(e.getKey(), J.whole(e.getValue(), 0));
        return s;
    }
}
