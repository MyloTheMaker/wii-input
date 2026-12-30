package dev.padventure.game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Everything the editor can place that isn't a tile: what it's called, how big it is and what can be set on it. */
public final class Thing {
    public final String id, title, tab, about;
    public final float w, h;
    public final TreeMap<String, String> defaults = new TreeMap<>();
    public static final Map<String, Thing> ALL = new LinkedHashMap<>();
    /** what a setting can be, when it isn't free text or a number */
    public static final Map<String, String[]> CHOICES = Map.ofEntries(Map.entry("dir", new String[]{"up", "down", "left", "right"}), Map.entry("face", new String[]{"left", "right"}), Map.entry("exit", new String[]{"normal", "secret"}), Map.entry("effect", new String[]{"moon", "flip", "waves", "shadow", "stampede", "giant", "rain"}), Map.entry("gives", new String[]{"heart", "fire", "ice", "wing", "drill", "mimic", "bomb", "rotor", "seal", "shell", "hammer", "star", "life"}), Map.entry("wings", new String[]{"0", "1"}), Map.entry("big", new String[]{"0", "1"}), Map.entry("lock", new String[]{"0", "1"}), Map.entry("move", new String[]{"path", "circle", "fall", "ride"}), Map.entry("kind", new String[]{"wind", "camera", "scroll", "dark", "moon", "talk", "spawn"}), Map.entry("who", new String[]{"dot", "gizmo", "volta", "unplug", "surge", "driller", "clog", "frostbyte", "gearhead", "blackout", "gust"}), Map.entry("color", new String[]{"copper", "blue", "red", "gold", "violet"}));
    public static final String[] ITEMS = {"coin", "coins", "heart", "fire", "ice", "wing", "drill", "mimic", "bomb", "mini", "giant", "star", "life", "seed", "vine", "key", "spring", "rotor", "seal", "shell", "hammer", "balloon", "clock"};

    private Thing(String id, String title, String tab, float w, float h, String about, String... d) { this.id = id; this.title = title; this.tab = tab; this.w = w; this.h = h; this.about = about; for (int i = 0; i + 1 < d.length; i += 2) defaults.put(d[i], d[i + 1]); }
    private static void add(String id, String title, String tab, double w, double h, String about, String... d) { ALL.put(id, new Thing(id, title, tab, (float) w, (float) h, about, d)); }
    public static Thing of(String id) { return ALL.get(id); }
    public static List<Thing> in(String tab) { List<Thing> l = new ArrayList<>(); for (Thing t : ALL.values()) if (t.tab.equals(tab)) l.add(t); return l; }

    static {
        add("start", "Start", "Warps", 1, 1.8, "Where everybody starts");
        add("pipe", "Warp pipe", "Warps", 2, 2, "Leads to another pipe or door, on any layer or area", "id", "a", "to", "", "dir", "up", "len", "2", "color", "copper");
        add("door", "Door", "Warps", 1, 2, "Press up to go in. Locked ones take a key", "id", "a", "to", "", "lock", "0");
        add("hop", "Layer launcher", "Warps", 2, .5, "Throws you over to another layer", "to", "1", "land", "");
        add("check", "Checkpoint", "Warps", 1, 2, "You come back here");
        add("goal", "Goal beacon", "Warps", 1, 9, "Touch the beam to finish. Higher is better", "exit", "normal");

        add("heart", "Battery", "Items", .8, .8, "Makes you big");
        add("fire", "Ember bulb", "Items", .8, .8, "Throw bouncing embers");
        add("ice", "Frost bulb", "Items", .8, .8, "Freeze them into blocks");
        add("wing", "Wing pack", "Items", .8, .8, "Flap and glide");
        add("drill", "Drill cap", "Items", .8, .8, "Pound through breakable blocks and spiky things");
        add("mimic", "Mimic mask", "Items", .8, .8, "Swallow somebody and take what they can do");
        add("bomb", "Bomb bag", "Items", .8, .8, "Throw bombs that break walls");
        add("rotor", "Rotor cap", "Items", .8, .8, "Spin to shoot up into the air, hold jump to drift down");
        add("seal", "Seal suit", "Items", .8, .8, "Swims like a fish, never slips, slides on its belly and throws frost");
        add("shell", "Shell suit", "Items", .8, .8, "Run fast enough and you become a rolling shell. Crouch and nothing gets through");
        add("hammer", "Hammer bag", "Items", .8, .8, "Hammers fly high and hurt what nothing else does");
        add("balloon", "Blimp gum", "Items", .8, .8, "Float wherever you like, for a while");
        add("clock", "Stopwatch", "Items", .8, .8, "100 more on the clock");
        add("mini", "Mini chip", "Items", .8, .8, "Tiny, light, and runs on water");
        add("giant", "Mega chip", "Items", 1, 1, "Huge for a while: walks through everything");
        add("star", "Prism", "Items", .8, .8, "Nothing hurts you for a while");
        add("life", "Extra life", "Items", .8, .8, "One more try");
        add("medal", "Star medal", "Items", 1.4, 1.4, "Three are hidden in every level", "n", "1");
        add("key", "Key", "Items", .8, .8, "Opens a locked door or lock block");
        add("seed", "Oddity seed", "Items", 1, 1, "Turns the whole place strange", "effect", "moon");

        add("stump", "Stumpling", "Enemies", .9, .9, "Walks. That's all", "face", "left", "wings", "0", "big", "0");
        add("roly", "Rollypoly", "Enemies", .9, .9, "Jump on it and it becomes a ball to kick or carry", "face", "left", "wings", "0");
        add("spiker", "Spikeling", "Enemies", .9, .9, "Don't jump on this one", "face", "left");
        add("eel", "Pipe eel", "Enemies", .8, 1.6, "Lives in pipes", "dir", "up");
        add("fizz", "Fizzler", "Enemies", .9, .9, "Jump on it, then run. Breaks cracked walls", "face", "left");
        add("peeker", "Peeker", "Enemies", 1, 1, "Only moves while you look away", "big", "0");
        add("nibbler", "Nibbler", "Enemies", .9, .7, "Swims", "face", "left", "range", "4");
        add("tosser", "Tosser", "Enemies", .9, 1.4, "Throws wrenches", "face", "left");
        add("bat", "Flitter", "Enemies", .8, .7, "Hangs around, then swoops");
        add("blaster", "Blaster", "Enemies", 1, 1, "Shoots bolts", "face", "left", "every", "150");
        add("pounder", "Pounder", "Enemies", 1.9, 2, "Drops when you're under it");
        add("wheel", "Ember wheel", "Enemies", 1, 1, "A turning bar of embers", "arms", "1", "size", "4", "speed", "2");
        add("saw", "Saw", "Enemies", 1.4, 1.4, "Follows its path", "points", "0,0;5,0", "speed", "0.06");
        add("surge", "Surge (boss)", "Enemies", 1.8, 2.2, "Runs into walls. Beating a boss finishes the level");
        add("driller", "Dusty Driller (boss)", "Enemies", 2, 2, "Digs, and comes up right under you");
        add("clog", "Captain Clog (boss)", "Enemies", 2.4, 2, "Needs water around him. Charges into walls");
        add("frostbyte", "Frostbyte (boss)", "Enemies", 2.2, 2.2, "Rolls about until he's dizzy, and shakes icicles loose");
        add("gearhead", "Gearhead (boss)", "Enemies", 2.2, 2.4, "Too hard to jump on, but he brings his own Fizzlers");
        add("blackout", "Madame Blackout (boss)", "Enemies", 1.8, 2.4, "Comes and goes, and turns off the light");
        add("gust", "Major Gust (boss)", "Enemies", 2.2, 1.8, "Blows you around, then swoops until he's out of breath");
        add("unplug", "Lord Unplug (boss)", "Enemies", 3, 3.6, "The big one. Finishes the level");

        add("platform", "Platform", "Gadgets", 3, .5, "Moves on its path, circles, falls, or goes when you stand on it", "w", "3", "points", "0,0;6,0", "speed", "0.05", "move", "path");
        add("spring", "Spring", "Gadgets", 1, .8, "Boing", "dir", "up", "power", "0.52");
        add("hill", "Rolling hill", "Gadgets", 1, 1, "Smooth ground through its points. Drag them", "points", "0,0;4,2;9,1;14,3;18,0");
        add("rail", "Grind rail", "Gadgets", 1, 1, "Land on it to grind", "points", "0,0;5,-1;10,-1;15,1");
        add("loop", "Loop", "Gadgets", 1, 1, "Run in fast enough and go all the way round", "size", "3");
        add("cannon", "Barrel cannon", "Gadgets", 1.6, 1.6, "Get in, then jump to fire", "aim", "45", "turn", "0", "power", "0.6");
        add("ring", "Red ring", "Gadgets", 1.8, 2, "Go through and grab all eight red coins before they're gone", "gives", "fire", "points", "3,1;5,2;7,3;9,3;11,3;13,3;15,2;17,1");
        add("sign", "Sign", "Gadgets", 1, 1, "Shows its text when you stand there", "text", "Hello!");
        add("npc", "Somebody to talk to", "Gadgets", .8, 1.8, "Press up to talk", "who", "dot", "text", "Hi there!");
        add("zone", "Zone", "Gadgets", 1, 1, "Wind, camera, auto-scroll, darkness, low gravity, talk", "kind", "wind", "w", "6", "h", "6", "push", "0.006", "text", "");

        for (String[] a : new String[][]{{"tree", "Tree", "3", "5"}, {"pine", "Pine", "3", "5"}, {"rock", "Rock", "2", "1.4"}, {"bigcrystal", "Big crystal", "2", "3"}, {"lamp", "Lamp post", "1", "3"}, {"gear", "Turning gear", "3", "3"}, {"tv", "Old TV", "2", "2"}, {"plug", "Loose plug", "2", "2"}, {"arrow", "Arrow", "1", "1"}})
            add(a[0], a[1], "Scenery", Double.parseDouble(a[2]), Double.parseDouble(a[3]), "Only to look at", a[0].equals("arrow") ? new String[]{"dir", "right"} : new String[]{"back", "1"});
    }
}
