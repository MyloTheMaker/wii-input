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
    public static final Map<String, String[]> CHOICES = Map.ofEntries(Map.entry("dir", new String[]{"up", "down", "left", "right"}), Map.entry("face", new String[]{"left", "right"}), Map.entry("exit", new String[]{"normal", "secret"}), Map.entry("effect", new String[]{"moon", "flip", "waves", "shadow", "stampede", "giant", "rain"}), Map.entry("gives", new String[]{"heart", "fire", "ice", "wing", "drill", "mimic", "bomb", "rotor", "seal", "shell", "hammer", "star", "life"}), Map.entry("wings", new String[]{"0", "1"}), Map.entry("big", new String[]{"0", "1"}), Map.entry("lock", new String[]{"0", "1"}), Map.entry("move", new String[]{"path", "circle", "fall", "ride", "scale"}), Map.entry("flips", new String[]{"0", "1"}), Map.entry("stay", new String[]{"0", "1"}), Map.entry("blue", new String[]{"0", "1"}), Map.entry("mode", new String[]{"once", "always", "while"}), Map.entry("down", new String[]{"0", "1"}), Map.entry("kind", new String[]{"wind", "camera", "scroll", "dark", "moon", "talk", "spawn", "zoom"}), Map.entry("who", new String[]{"dot", "gizmo", "volta", "unplug", "surge", "driller", "clog", "frostbyte", "gearhead", "blackout", "gust"}), Map.entry("color", new String[]{"copper", "blue", "red", "gold", "violet"}));
    /** the same setting can mean something else on each thing */
    public static String[] choices(String type, String k) {
        if (k.equals("kind")) switch (type) { case "eel": return new String[]{"", "spits"}; case "tosser": return new String[]{"hammer", "boomerang", "fire", "ice"}; case "lobber": return new String[]{"ball", "fizz"}; case "snapper": return new String[]{"bites", "spits", "walks"}; case "icicle": return new String[]{"falls", "stays"}; case "roller": return new String[]{"", "still"}; case "masky": return new String[]{"walks", "paces", "jumps", "sleeps", "throws", "floats", "bobs", "circles"}; case "cargo": return new String[]{"crate", "barrel", "ice", "rotor", "glow", "pow", "spring"}; case "box": return new String[]{"metal", "wood", "brick", "prize", "wings", "roulette", "talk", "signal", "ice"}; case "switch": return new String[]{"one", "p"}; case "jet": return new String[]{"pulse", "steady", "turn", "geyser", "wire"}; case "hub": return new String[]{"spin", "sway", "line", "path"}; case "logic": return new String[]{"all", "any", "zone", "beaten", "coins", "chance", "loop", "row"}; case "blocks": return new String[]{"full", "checks", "odd"}; case "chunk": return new String[]{"", "ghost"}; default: }
        if (k.equals("bouncy")) return new String[]{"0", "1"}; if (k.equals("move") && type.equals("hub")) return new String[]{"always", "once", "while"}; if (k.equals("face") && type.equals("leaper")) return new String[]{"", "left", "right", "up"};
        if (k.equals("in") && (type.equals("box") || type.equals("cargo") || type.equals("bubble"))) { String[] o = new String[ITEMS.length + 1]; o[0] = ""; System.arraycopy(ITEMS, 0, o, 1, ITEMS.length); return o; }
        return CHOICES.get(k);
    }
    public static final String[] ITEMS = {"coin", "coins", "heart", "fire", "ice", "wing", "drill", "mimic", "bomb", "mini", "giant", "star", "life", "seed", "fruit", "vine", "key", "spring", "rotor", "seal", "shell", "hammer", "balloon", "clock"};

    private Thing(String id, String title, String tab, float w, float h, String about, String... d) { this.id = id; this.title = title; this.tab = tab; this.w = w; this.h = h; this.about = about; for (int i = 0; i + 1 < d.length; i += 2) defaults.put(d[i], d[i + 1]); }
    private static void add(String id, String title, String tab, double w, double h, String about, String... d) { ALL.put(id, new Thing(id, title, tab, (float) w, (float) h, about, d)); }
    public static Thing of(String id) { return ALL.get(id); }
    public static List<Thing> in(String tab) { List<Thing> l = new ArrayList<>(); for (Thing t : ALL.values()) if (t.tab.equals(tab)) l.add(t); return l; }

    static {
        add("start", "Start", "Warps", 1, 1.8, "Where everybody starts");
        add("pipe", "Warp pipe", "Warps", 2, 2, "Leads to another pipe or door, on any layer or area", "id", "a", "to", "", "dir", "up", "len", "2", "color", "copper");
        add("door", "Door", "Warps", 1, 2, "Press up to go in. Locked ones take a key", "id", "a", "to", "", "lock", "0", "ends", "0");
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
        add("coin", "Loose coin", "Items", .7, .8, "A coin that can hang on a hub", "blue", "0");
        add("spincoin", "Secret coin", "Items", .8, .8, "Only there for those who spin");
        add("fruit", "Berry", "Items", .8, .8, "Striders love them");
        add("medal", "Star medal", "Items", 1.4, 1.4, "Three are hidden in every level", "n", "1");
        add("key", "Key", "Items", .8, .8, "Opens a locked door or lock block");
        add("seed", "Oddity seed", "Items", 1, 1, "Turns the whole place strange", "effect", "moon");

        add("stump", "Stumpling", "Enemies", .9, .9, "Walks. That's all", "face", "left", "wings", "0", "big", "0");
        add("roly", "Rollypoly", "Enemies", .9, .9, "Jump on it and it becomes a ball to kick or carry", "face", "left", "wings", "0");
        add("spiker", "Spikeling", "Enemies", .9, .9, "Don't jump on this one", "face", "left");
        add("eel", "Pipe eel", "Enemies", .8, 1.6, "Lives in pipes. Some spit fire", "dir", "up", "kind", "");
        add("fizz", "Fizzler", "Enemies", .9, .9, "Jump on it, then run. Breaks cracked walls", "face", "left");
        add("peeker", "Peeker", "Enemies", 1, 1, "Only moves while you look away", "big", "0");
        add("nibbler", "Nibbler", "Enemies", .9, .7, "Swims", "face", "left", "range", "4");
        add("tosser", "Tosser", "Enemies", .9, 1.4, "Throws wrenches, boomerangs, or fire and ice", "face", "left", "kind", "hammer", "big", "0");
        add("bat", "Flitter", "Enemies", .8, .7, "Hangs around, then swoops");
        add("blaster", "Blaster", "Enemies", 1, 1, "Shoots bolts", "face", "left", "every", "150", "big", "0");
        add("lobber", "Ball cannon", "Enemies", 1, 1, "Fires iron balls, or Fizzlers. Jump on a ball to stop it", "aim", "135", "kind", "ball", "every", "170", "big", "0");
        add("pounder", "Pounder", "Enemies", 1.9, 2, "Drops when you're under it");
        add("wheel", "Ember wheel", "Enemies", 1, 1, "A turning bar of embers", "arms", "1", "size", "4", "speed", "2");
        add("saw", "Saw", "Enemies", 1.4, 1.4, "Follows its path", "points", "0,0;5,0", "speed", "0.06");
        add("chomp", "Chained gnasher", "Enemies", 1.4, 1.4, "Lunges as far as its chain goes");
        add("thrower", "Cloud courier", "Enemies", 1.1, 1.3, "Floats above you and drops Spikelings", "w", "0");
        add("crawler", "Longcrawl", "Enemies", 1.6, 1, "Harmless enough, until somebody jumps on it", "face", "left", "big", "0");
        add("stack", "Pile-up", "Enemies", .9, 3.6, "Take it apart from a distance", "n", "4");
        add("snapper", "Snapper", "Enemies", .9, 1.4, "Bites, spits or comes after you", "kind", "bites", "dir", "up", "range", "3", "big", "0");
        add("squid", "Inkblot", "Enemies", .9, 1, "Swims in jerks, always towards you");
        add("leaper", "Leapfish", "Enemies", .9, .8, "Jumps out of the water, or out of nowhere", "face", "", "power", "0.4");
        add("puffer", "Spikefin", "Enemies", 1.6, 1.3, "Stays on the surface and stays with you");
        add("bones", "Rattler", "Enemies", .9, 1.3, "Falls apart. Not for long", "face", "left", "big", "0");
        add("mole", "Burrower", "Enemies", .9, .9, "Bursts out of the wall and won't let go");
        add("ducker", "Hatch hurler", "Enemies", .9, 1.2, "Peeks out, throws, hides");
        add("zapper", "Zapper", "Enemies", 1, 1, "Keep away. Can follow a path", "speed", "0.05");
        add("urchin", "Prickleball", "Enemies", 1.4, 1.4, "Bobs up and down, as big as you like", "size", "1.5", "range", "2");
        add("blob", "Lava blob", "Enemies", .8, .8, "Jumps out of the lava", "range", "6", "every", "90");
        add("icicle", "Icicle", "Enemies", .8, .9, "Hangs there, or comes down when you're under it", "kind", "falls", "n", "1");
        add("roller", "Boulder", "Enemies", 2, 2, "Rolls downhill and through bricks", "face", "left", "size", "2", "speed", "0.06", "kind", "");
        add("wizard", "Tinker mage", "Enemies", .9, 1.4, "Here, there, gone");
        add("crab", "Pebble crab", "Enemies", 1.3, .9, "Throws rocks, sideways", "face", "left");
        add("windup", "Wind-up", "Enemies", .9, 1.1, "Jump on it and it stands still. Then throw it", "face", "left");
        add("topper", "Spintop", "Enemies", 1, 1.1, "Doesn't hurt, but pushes. Mind the edge");
        add("slider", "Belly slider", "Enemies", 1.1, .7, "Whoosh", "face", "left");
        add("rat", "Scurry", "Enemies", .7, .5, "Never comes alone", "face", "left");
        add("masky", "Masky", "Enemies", .8, 1, "Walks, paces, jumps, sleeps, throws or floats", "face", "left", "kind", "walks", "range", "3");
        add("peekring", "Peeker ring", "Enemies", 1, 1, "Go through where one is missing", "n", "8", "range", "3", "size", "5", "speed", "0.01");
        add("flame", "Hot hopper", "Enemies", .6, .9, "Burns wherever it lands");
        add("surge", "Surge (boss)", "Enemies", 1.8, 2.2, "Runs into walls. Beating a boss finishes the level");
        add("driller", "Dusty Driller (boss)", "Enemies", 2, 2, "Digs, and comes up right under you");
        add("clog", "Captain Clog (boss)", "Enemies", 2.4, 2, "Needs water around him. Charges into walls");
        add("frostbyte", "Frostbyte (boss)", "Enemies", 2.2, 2.2, "Rolls about until he's dizzy, and shakes icicles loose");
        add("gearhead", "Gearhead (boss)", "Enemies", 2.2, 2.4, "Too hard to jump on, but he brings his own Fizzlers");
        add("blackout", "Madame Blackout (boss)", "Enemies", 1.8, 2.4, "Comes and goes, and turns off the light");
        add("gust", "Major Gust (boss)", "Enemies", 2.2, 1.8, "Blows you around, then swoops until he's out of breath");
        add("unplug", "Lord Unplug (boss)", "Enemies", 3, 3.6, "The big one. Finishes the level");

        add("platform", "Platform", "Gadgets", 3, .5, "Moves on its path, circles, falls, or goes when you stand on it", "w", "3", "points", "0,0;6,0", "speed", "0.05", "move", "path", "bouncy", "0", "late", "0", "mate", "");
        add("mount", "Strider", "Gadgets", 1.1, 1.5, "Jump on and ride. Run: tongue. Hold jump: flutter. Spin: get off");
        add("cargo", "Something to carry", "Gadgets", .96, .98, "Pick it up with run and throw it. A rotor box lifts you", "kind", "crate", "in", "", "size", "1");
        add("box", "Box", "Gadgets", 1, 1, "A block that isn't stuck in the grid: it can move, turn with a hub, and hold things", "kind", "metal", "w", "1", "h", "1", "in", "", "speed", "0.04", "text", "");
        add("switch", "Floor switch", "Gadgets", 1, .9, "Turns a signal on. The P kind also swaps bricks and coins", "kind", "one", "sets", "1", "flips", "0", "down", "0");
        add("jet", "Flame jet", "Gadgets", .9, .9, "On and off, always on, turning, a geyser or a live wire", "kind", "pulse", "dir", "up", "len", "3", "every", "100", "speed", "0.01");
        add("stomper", "Stomper", "Gadgets", 4, 1, "Shoots out, waits, goes back", "dir", "down", "w", "4", "far", "7", "wait", "120", "rest", "50", "speed", "0.4", "late", "0");
        add("rope", "Swinging rope", "Gadgets", .4, 1, "Jump into it to hold on, jump to let go", "len", "5", "arc", "35");
        add("seesaw", "Seesaw", "Gadgets", 1, 1, "Leans to where you stand", "w", "7", "arc", "30");
        add("turner", "Turning beam", "Gadgets", 1, 1, "Turns, with you on it", "w", "6", "speed", "0.008");
        add("bubble", "Bubble", "Gadgets", 1.1, 1.1, "Something nice is inside", "in", "heart", "drifts", "0");
        add("blob_water", "Hanging water", "Gadgets", 1, 1, "A ball of water in the air. Swim in it", "w", "8", "h", "8", "far", "0");
        add("spring", "Spring", "Gadgets", 1, .8, "Boing", "dir", "up", "power", "0.52");
        add("hill", "Rolling hill", "Gadgets", 1, 1, "Smooth ground through its points. Drag them", "points", "0,0;4,2;9,1;14,3;18,0");
        add("rail", "Grind rail", "Gadgets", 1, 1, "Land on it to grind", "points", "0,0;5,-1;10,-1;15,1");
        add("loop", "Loop", "Gadgets", 1, 1, "Run in fast enough and go all the way round", "size", "3");
        add("cannon", "Barrel cannon", "Gadgets", 1.6, 1.6, "Get in, then jump to fire", "aim", "45", "turn", "0", "power", "0.6");
        add("ring", "Red ring", "Gadgets", 1.8, 2, "Go through and grab all eight red coins before they're gone", "gives", "fire", "points", "3,1;5,2;7,3;9,3;11,3;13,3;15,2;17,1");
        add("sign", "Sign", "Gadgets", 1, 1, "Shows its text when you stand there", "text", "Hello!");
        add("npc", "Somebody to talk to", "Gadgets", .8, 1.8, "Press up to talk", "who", "dot", "text", "Hi there!");
        add("zone", "Zone", "Gadgets", 1, 1, "Wind, camera, auto-scroll, darkness, low gravity, talk", "kind", "wind", "w", "6", "h", "6", "push", "0.006", "text", "");

        add("hub", "Hub", "Works", 1, 1, "Whatever is linked to its name turns, sways or moves with it", "id", "hub", "kind", "spin", "speed", "0.02", "arc", "45", "dir", "right", "far", "5", "wait", "60", "rest", "60", "move", "always");
        add("logic", "Logic", "Works", 1, 1, "Turns one signal into another: all of a to d, any of them, somebody in this place, everybody beaten...", "kind", "all", "a", "0", "b", "0", "c", "0", "d", "0", "sets", "2", "wait", "0", "mode", "while", "w", "4", "h", "4", "needs", "");
        add("blocks", "Signal blocks", "Works", 1, 1, "Blocks that are there while a signal is on", "on", "1", "tile", "stone", "w", "3", "h", "1", "kind", "full");
        add("chunk", "Moving piece", "Works", 1, 1, "A solid piece that moves on its path", "w", "4", "h", "2", "parts", "-2,0,2,2", "points", "0,0;6,0", "speed", "0.04", "stay", "0");
        add("scroller", "Camera path", "Works", 1, 1, "The camera goes along this, whether you do or not", "points", "0,0;30,0", "speed", "0.05");
        add("leave", "Way out", "Works", 1, 1, "Finishes the level when you get here, or when a signal comes on", "w", "2", "h", "4", "exit", "normal");

        for (String[] a : new String[][]{{"tree", "Tree", "3", "5"}, {"palm", "Palm", "3", "5"}, {"bush", "Big bush", "2", "1"}, {"prop", "Snapping weed", "1", "1"}, {"pine", "Pine", "3", "5"}, {"rock", "Rock", "2", "1.4"}, {"bigcrystal", "Big crystal", "2", "3"}, {"lamp", "Lamp post", "1", "3"}, {"gear", "Turning gear", "3", "3"}, {"tv", "Old TV", "2", "2"}, {"plug", "Loose plug", "2", "2"}, {"arrow", "Arrow", "1", "1"}})
            add(a[0], a[1], "Scenery", Double.parseDouble(a[2]), Double.parseDouble(a[3]), "Only to look at", a[0].equals("arrow") ? new String[]{"dir", "right"} : a[0].equals("prop") ? new String[]{"look", "muncher"} : a[0].matches("palm|bush") ? new String[]{"back", "1", "size", "1"} : new String[]{"back", "1"});
    }
}
