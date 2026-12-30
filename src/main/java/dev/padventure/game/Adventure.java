package dev.padventure.game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** A whole game: worlds, their levels, and what everybody says. One file. */
public final class Adventure {
    public String id = "mine", name = "My adventure", author = "";
    public List<World> worlds = new ArrayList<>();
    public TreeMap<String, Level> levels = new TreeMap<>();
    /** what's said before and after places: lines like "dot: Hello!" */
    public TreeMap<String, List<String>> scenes = new TreeMap<>();
    public String intro = "", ending = "";

    public static Adventure fresh(String id, String name) {
        Adventure a = new Adventure();
        a.id = id; a.name = name;
        a.levels.put("level1", Level.fresh("level1", "Level 1"));
        World w = new World(28, 18); w.name = "World 1";
        for (int x = 0; x < w.w; x++) for (int y = 0; y < w.h; y++) if (x < 2 || y < 2 || x > w.w - 3 || y > w.h - 3) w.land[y * w.w + x] = '~';
        World.Node s = new World.Node(); s.id = "start"; s.kind = "dot"; s.x = 6; s.y = 9;
        World.Node l = new World.Node(); l.id = "n1"; l.level = "level1"; l.x = 11; l.y = 9;
        w.nodes.add(s); w.nodes.add(l);
        World.Path p = new World.Path(); p.a = "start"; p.b = "n1"; p.by = "free"; w.paths.add(p);
        a.worlds.add(w);
        return a;
    }
    public String freeLevel() { for (int i = 1; ; i++) if (!levels.containsKey("level" + i)) return "level" + i; }
    /** the level's number on the map, like 1-2 */
    public String number(int world, World.Node n) { int k = 0; for (World.Node q : worlds.get(world).nodes) { if (q.kind.equals("level")) k++; if (q == n) return (world + 1) + "-" + (n.kind.equals("fort") ? "F" : n.kind.equals("boss") ? "Boss" : n.kind.equals("level") ? String.valueOf(k) : "?"); } return "?"; }
    public String write() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("padventure", 1); m.put("name", name); m.put("author", author); m.put("intro", intro); m.put("ending", ending);
        List<Object> w = new ArrayList<>(); for (World q : worlds) w.add(q.json()); m.put("worlds", w);
        Map<String, Object> l = new LinkedHashMap<>(); for (var e : levels.entrySet()) l.put(e.getKey(), e.getValue().json()); m.put("levels", l);
        Map<String, Object> s = new LinkedHashMap<>(); for (var e : scenes.entrySet()) s.put(e.getKey(), new ArrayList<Object>(e.getValue())); m.put("scenes", s);
        return J.write(m);
    }
    public static Adventure read(String id, String text) {
        Map<String, Object> m = J.map(J.read(text));
        if (!m.containsKey("padventure")) throw new IllegalArgumentException("That isn't a Padventure file");
        Adventure a = new Adventure();
        a.id = id; a.name = J.str(m.get("name"), id); a.author = J.str(m.get("author"), ""); a.intro = J.str(m.get("intro"), ""); a.ending = J.str(m.get("ending"), "");
        for (Object w : J.list(m.get("worlds"))) a.worlds.add(World.from(w));
        for (var e : J.map(m.get("levels")).entrySet()) a.levels.put(e.getKey(), Level.from(e.getKey(), e.getValue()));
        for (var e : J.map(m.get("scenes")).entrySet()) { List<String> l = new ArrayList<>(); for (Object o : J.list(e.getValue())) l.add(J.str(o, "")); a.scenes.put(e.getKey(), l); }
        if (a.worlds.isEmpty()) a.worlds.addAll(fresh(id, "").worlds);
        return a;
    }
}
