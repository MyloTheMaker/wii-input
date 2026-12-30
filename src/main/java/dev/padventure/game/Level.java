package dev.padventure.game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Level implements Serializable {
    public String id = "level", name = "New level";
    public int time = 400;
    /** a coin rush: when the time is up it's simply over, and this many coins win the prize */
    public int rush;
    public int medals() { int n = 0; for (Area a : areas) for (Spawn s : a.things) if (s.type.equals("medal")) n |= 1 << Math.max(0, Math.min(2, s.whole("n") - 1)); return Integer.bitCount(n); }
    /** names of the Minecraft blocks used in it */
    public List<String> blocks = new ArrayList<>();
    public List<Area> areas = new ArrayList<>();

    public static Level fresh(String id, String name) {
        Level l = new Level();
        l.id = id; l.name = name;
        Area a = new Area(80, 24, 2);
        for (int x = 0; x < a.w; x++) for (int y = 0; y < 4; y++) a.set(0, x, y, Tile.GROUND);
        a.things.add(new Spawn("start", 4.5f, 4, 0));
        a.things.add(new Spawn("goal", 72.5f, 4, 0));
        l.areas.add(a);
        return l;
    }
    public int block(String name) { int i = blocks.indexOf(name); if (i < 0) { i = blocks.size(); blocks.add(name); } return Tile.BLOCKS + i; }
    public String block(int t) { int i = t - Tile.BLOCKS; return i >= 0 && i < blocks.size() ? blocks.get(i) : "minecraft:stone"; }
    public Map<String, Object> json() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name); m.put("time", time); if (rush > 0) m.put("rush", rush); m.put("blocks", new ArrayList<Object>(blocks));
        List<Object> l = new ArrayList<>();
        for (Area a : areas) l.add(a.json(blocks));
        m.put("areas", l);
        return m;
    }
    public static Level from(String id, Object o) {
        Map<String, Object> m = J.map(o);
        Level l = new Level();
        l.id = id; l.name = J.str(m.get("name"), "Level"); l.time = J.whole(m.get("time"), 400); l.rush = J.whole(m.get("rush"), 0);
        for (Object b : J.list(m.get("blocks"))) l.blocks.add(J.str(b, "minecraft:stone"));
        for (Object a : J.list(m.get("areas"))) l.areas.add(Area.from(a, l.blocks));
        if (l.areas.isEmpty()) l.areas.addAll(fresh(id, "").areas);
        return l;
    }
    public Level copy() { return from(id, json()); }
    public Spawn find(String type) { for (Area a : areas) for (Spawn s : a.things) if (s.type.equals(type)) return s; return null; }
}
