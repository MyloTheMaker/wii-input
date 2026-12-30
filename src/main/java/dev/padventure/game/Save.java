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

    public int medals() { int n = 0; for (int b : did.values()) n += Integer.bitCount(b >> 2 & 7); return n; }
    public int bits(String level) { return did.getOrDefault(level, 0); }
    public static String key(int w, World.Path p) { return w + "/" + p.a + "/" + p.b; }
    public boolean open(int w, World.Path p) { return p.by.equals("free") || open.contains(key(w, p)); }
    /** A level is done: opens what comes after it. Gives back what's new. */
    public List<World.Path> won(Adventure a, int w, String node, String how) {
        List<World.Path> l = new ArrayList<>();
        for (World.Path p : a.worlds.get(w).paths) if ((p.a.equals(node) || p.b.equals(node)) && (p.by.equals(how) || p.by.equals("normal") && how.equals("any")) && open.add(key(w, p))) l.add(p);
        return l;
    }
    /** The story has more worlds now than when some games were saved: everything beaten stays beaten, and the ways are opened again from that. */
    public void renew(Adventure a) {
        if (version == a.worlds.size()) return;
        if (version != 0 || !did.isEmpty() || world > 0) { open.clear(); world = 0; place = "start"; for (int w = 0; w < a.worlds.size(); w++) for (World.Node n : a.worlds.get(w).nodes) { int b = bits(n.level); if (n.level.isEmpty()) continue; if ((b & 1) != 0) won(a, w, n.id, "normal"); if ((b & 2) != 0) won(a, w, n.id, "secret"); } finished = false; }
        version = a.worlds.size();
    }
    /** how many worlds there were */
    public int version;
    public Map<String, Object> json() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("adventure", adventure); m.put("worlds", version); m.put("world", world); m.put("place", place); m.put("lives", lives); m.put("coins", coins); m.put("score", score); m.put("finished", finished);
        m.put("did", new LinkedHashMap<>(did)); m.put("open", new ArrayList<>(open)); m.put("seen", new ArrayList<>(seen)); m.put("power", power); m.put("reserve", reserve); m.put("badge", badge); m.put("who", who);
        return m;
    }
    public static Save from(Object o) {
        Map<String, Object> m = J.map(o); Save s = new Save();
        s.adventure = J.str(m.get("adventure"), ""); s.world = J.whole(m.get("world"), 0); s.version = J.whole(m.get("worlds"), 0); s.place = J.str(m.get("place"), "start"); s.lives = Math.max(1, J.whole(m.get("lives"), 5)); s.coins = J.whole(m.get("coins"), 0); s.score = J.whole(m.get("score"), 0); s.finished = J.yes(m.get("finished"), false);
        for (var e : J.map(m.get("did")).entrySet()) s.did.put(e.getKey(), J.whole(e.getValue(), 0));
        for (Object q : J.list(m.get("open"))) s.open.add(J.str(q, "")); for (Object q : J.list(m.get("seen"))) s.seen.add(J.str(q, ""));
        for (Object q : J.list(m.get("power"))) s.power.add(J.str(q, "SMALL")); for (Object q : J.list(m.get("reserve"))) s.reserve.add(J.str(q, "")); for (Object q : J.list(m.get("badge"))) s.badge.add(J.str(q, "NONE")); for (Object q : J.list(m.get("who"))) s.who.add(J.whole(q, 0));
        return s;
    }
}
