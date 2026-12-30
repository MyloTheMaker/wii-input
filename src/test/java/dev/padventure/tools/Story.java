package dev.padventure.tools;

import dev.padventure.game.Adventure;
import dev.padventure.game.Tile;
import dev.padventure.game.World;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The story: eight worlds and an attic, who says what, and what's to be won where. */
final class Story {
    private static World world(Adventure a, String name, String theme, String mix, int seed, String shape, String places, String paths) {
        World w = new World(36, 20); w.name = name; w.theme = theme; Random r = new Random(seed); w.land = new char[w.w * w.h]; java.util.Arrays.fill(w.land, '~');
        // islands: "middle x, middle y, half width, half height"
        for (String q : shape.split(";")) { String[] c = q.split(","); double cx = Double.parseDouble(c[0]), cy = Double.parseDouble(c[1]), rx = Double.parseDouble(c[2]), ry = Double.parseDouble(c[3]);
            for (int y = 0; y < w.h; y++) for (int x = 0; x < w.w; x++) { double d = Math.pow((x - cx + .5) / rx, 2) + Math.pow((y - cy + .5) / ry, 2) + Math.sin(x * .9 + seed) * .07 + Math.cos(y * 1.1 + seed) * .07; if (d > 1.08) continue; w.land[y * w.w + x] = d > .9 ? shore(theme) : mix.charAt(r.nextInt(3) == 0 ? r.nextInt(mix.length()) : 0); } }
        for (String l : places.strip().split("\n")) {
            String[] q = l.strip().split("\\s*\\|\\s*"), c = q[0].split(" "); World.Node n = new World.Node(); n.id = c[0]; n.kind = c[1]; n.x = Integer.parseInt(c[2]); n.y = Integer.parseInt(c[3]);
            for (int i = 1; i < q.length; i++) { int k = q[i].indexOf('='); String v = q[i].substring(k + 1); switch (q[i].substring(0, k)) { case "level" -> n.level = v; case "to" -> n.to = v; case "before" -> n.before = v; case "after" -> n.after = v; case "prize" -> n.prize = v; case "medals" -> n.medals = Integer.parseInt(v); default -> n.name = v; } }
            w.nodes.add(n);
        }
        // a>b opens when a is beaten, a!b by its secret way out, a-b is always open
        for (String q : paths.strip().split("\\s+")) { char c = q.contains(">") ? '>' : q.contains("!") ? '!' : '-'; int k = q.indexOf(c); World.Path p = new World.Path(); p.a = q.substring(0, k); p.b = q.substring(k + 1); p.by = c == '>' ? "normal" : c == '!' ? "secret" : "free"; if (w.node(p.a) == null || w.node(p.b) == null) throw new IllegalStateException(name + ": " + q); w.paths.add(p); }
        for (World.Path q : w.paths) { List<int[]> k = w.points(q); for (int i = 0; i + 1 < k.size(); i++) { int[] c = k.get(i).clone(), d = k.get(i + 1); while (c[0] != d[0] || c[1] != d[1]) { flat(w, c); c[0] += Integer.signum(d[0] - c[0]); c[1] += Integer.signum(d[1] - c[1]); } flat(w, d); } }
        a.worlds.add(w); return w;
    }
    private static char shore(String t) { return switch (t) { case "snow" -> 'o'; case "meadow", "desert", "deep" -> ','; default -> '.'; }; }
    private static void flat(World w, int[] c) { int i = c[1] * w.w + c[0]; if (w.land[i] == '~') w.land[i] = w.theme.equals("snow") ? 'o' : w.theme.equals("desert") || w.theme.equals("deep") || w.theme.equals("meadow") ? ',' : '.'; else if (w.land[i] == '*' || w.land[i] == '#' || w.land[i] == '^') w.land[i] = w.theme.equals("desert") ? ',' : w.theme.equals("snow") ? 'o' : '.'; }

    /** a coin rush: as many as you can before the clock runs out */
    private static Pen rush(String id, String name, String theme, int seed, int need, String item) {
        Pen p = new Pen(id, name, 36); p.level.rush = need; p.area("Rush", theme, 110, 24, 1).box(0, 0, 110, 4, Tile.GROUND).box(0, 4, 2, 20, Tile.GROUND).box(108, 4, 2, 20, Tile.GROUND).thing("start", 4.5, 4); Random r = new Random(seed);
        p.row(7, 7, "p").in(7, 7, item);
        for (int x = 11; x < 104; x += 9) switch (r.nextInt(6)) {
            case 0 -> p.row(x, 7, "======").row(x, 8, "cccccc").row(x, 5, "cccccc");
            case 1 -> p.arc(x, 6, 7, 5).thing("spring", x + 3.5, 4);
            case 2 -> { p.row(x, 7, "bpbpb").in(x + 1, 7, "coins").row(x, 11, "=====").row(x, 12, "ccccc"); }
            case 3 -> p.box(x, 4, 5, 2, Tile.GROUND).row(x, 6, "ccccc").row(x, 9, "ccccc");
            case 4 -> p.row(x, 7, "ooooo").row(x, 8, "ccccc").row(x + 1, 11, "ooooo").row(x + 1, 12, "ccccc");
            default -> { p.row(x, 6, "bbbbbb").row(x, 7, "bbbbbb").put(x + 2, 4, Tile.FLIP); }
        }
        return p;
    }
    static List<Pen> rushes() { return List.of(rush("rush1", "Sand Rush", "desert", 3, 70, "heart"), rush("rush2", "Snow Rush", "snow", 11, 75, "seal"), rush("rush3", "Moon Rush", "night", 23, 80, "rotor"), rush("rush4", "Chip Rush", "neon", 31, 85, "shell")); }

    /** new toys in places where they're fun */
    static void toys(List<Pen> all) {
        for (Pen p : all) {
            String ring = switch (p.level.id) { case "hills" -> "wing"; case "dunes" -> "hammer"; case "docks" -> "seal"; case "lifts" -> "rotor"; case "crystal" -> "shell"; case "lanterns" -> "star"; case "updraft" -> "rotor"; case "melt" -> "ice"; case "circuit" -> "life"; default -> null; };
            float[] s = p.way.get(0); if (ring != null) { p.a = p.level.areas.get(0); p.l = 0; p.thing("ring", s[2] - 1, s[3], "gives", ring); }
            String[] swap = switch (p.level.id) { case "reef", "icicles" -> new String[]{"ice", "seal"}; case "updraft", "windfort", "treetop" -> new String[]{"wing", "rotor"}; case "tomb", "gauntlet", "outlet" -> new String[]{"fire", "hammer"}; case "carts", "memory" -> new String[]{"fire", "shell"}; default -> null; };
            if (swap != null) for (var a : p.level.areas) for (var in : a.inside) in.replaceAll((k, v) -> v.equals(swap[0]) ? swap[1] : v);
        }
    }

    static void build(Adventure a) {
        a.id = "unplugged"; a.name = "Unplugged"; a.author = "Padventure"; a.intro = "intro"; a.ending = "ending";
        world(a, "Button Meadow", "meadow", "..**", 5, "17,10,15,8.5", """
            start dot 5 6
            n1 level 9 6 | level=press
            n2 level 14 6 | level=copper | before=copper
            n3 level 14 11 | level=hills
            hut hut 9 11 | name=Prize hut
            badge badge 9 15 | level=trial_float | prize=badge:FLOAT
            n4 level 20 11 | level=treetop
            fort fort 24 12 | level=fuse
            boss boss 29 12 | level=fuse_boss | before=fuse | after=fused
            bonus level 20 5 | level=bonus
            warp pipe 26 4 | to=3:warp | name=To Static Peaks
            attic pipe 5 11 | to=8:start | name=The Attic | medals=80
            out pipe 29 8 | to=1:start | name=To Dustdrive Desert""", "start-n1 start-attic n1>n2 n2>n3 n2!bonus bonus>warp n3>hut hut-badge n3>n4 n4>fort fort>boss boss>out");
        world(a, "Dustdrive Desert", "desert", ",,,#", 9, "10,11,9,7;25,9,10,8", """
            start pipe 4 11 | to=0:out | name=To Button Meadow
            n1 level 8 11 | level=scenes | before=desert
            shop shop 8 7 | name=Medal shop
            n2 level 13 13 | level=quarry
            rush rush 13 8 | level=rush1 | prize=hat:4
            n3 level 19 13 | level=dunes
            badge badge 19 8 | level=trial_dash | prize=badge:DASH
            n4 level 25 13 | level=tomb
            fort fort 25 7 | level=dustfort
            boss boss 29 7 | level=dustfort_boss | before=dustfort | after=dug
            out pipe 33 7 | to=2:start | name=To Bubble Reef""", "start-n1 n1>shop n1>n2 n2>rush n2>n3 n3>badge n3>n4 n4>fort fort>boss boss>out");
        world(a, "Bubble Reef", "deep", "..,,*", 13, "6,5,5,3.5;16,6,5,4;8,14,6,4;22,14,6,4;30,8,4.5,5", """
            start pipe 4 5 | to=1:out | name=To Dustdrive Desert
            n1 level 8 5 | level=deep | before=reef
            n2 level 15 6 | level=reef
            hut hut 19 4 | name=Prize hut
            n3 level 9 14 | level=docks
            badge badge 5 14 | level=trial_guard | prize=badge:GUARD
            n4 level 22 14 | level=wreck
            fort fort 27 13 | level=drain
            boss boss 31 10 | level=drain_boss | before=drain | after=drained
            out pipe 31 5 | to=3:start | name=To Static Peaks""", "start-n1 n1>n2 n2>hut n2>n3 n3>badge n3>n4 n4>fort fort>boss boss>out");
        world(a, "Static Peaks", "snow", "oo*^", 9, "17,10,15,8.5", """
            start pipe 5 5 | to=2:out | name=To Bubble Reef
            n1 level 10 5 | level=frost | before=frost
            warp pipe 16 4 | to=0:warp | name=To Button Meadow
            n2 level 10 11 | level=avalanche
            badge badge 6 13 | level=trial_climb | prize=badge:CLIMB
            n3 level 17 13 | level=icicles
            rush rush 17 9 | level=rush2 | prize=trail:2
            n4 level 24 13 | level=lifts
            fort fort 27 9 | level=icefort
            boss boss 27 5 | level=icefort_boss | before=icefort | after=thawed
            out pipe 21 5 | to=4:start | name=To Copper Caverns""", "start-n1 n1-warp n1>n2 n2>badge n2>n3 n3>rush n3>n4 n4>fort fort>boss boss>out");
        world(a, "Copper Caverns", "cave", "..##", 21, "8,10,7,8;25,10,10,8", """
            start pipe 4 7 | to=3:out | name=To Static Peaks
            n1 level 8 7 | level=crystal | before=caves
            shop shop 8 3 | name=Medal shop
            n2 level 8 13 | level=carts
            badge badge 4 13 | level=trial_leap | prize=badge:LEAP
            n3 level 20 13 | level=boom
            n4 level 26 13 | level=dark | before=dark
            hut hut 30 13 | name=Prize hut
            fort fort 26 9 | level=gearfort
            boss boss 26 5 | level=gearfort_boss | before=gearfort | after=ungeared
            out pipe 19 5 | to=5:start | name=To Midnight Gardens""", "start-n1 n1>shop n1>n2 n2>badge n2>n3 n3>n4 n4>hut n4>fort fort>boss boss>out");
        world(a, "Midnight Gardens", "night", ".**^", 27, "17,10,15,8.5", """
            start pipe 30 15 | to=4:out | name=To Copper Caverns
            n1 level 25 15 | level=odd | before=odd
            n2 level 19 15 | level=lanterns
            badge badge 13 15 | level=trial_magnet | prize=badge:MAGNET
            n3 level 19 10 | level=clock
            rush rush 25 10 | level=rush3 | prize=hat:6
            n4 level 12 10 | level=mirror
            fort fort 12 5 | level=manor
            boss boss 17 5 | level=manor_boss | before=manor | after=lit
            out pipe 23 5 | to=6:start | name=To Cloud Nine""", "start-n1 n1>n2 n2>badge n2>n3 n3>rush n3>n4 n4>fort fort>boss boss>out");
        world(a, "Cloud Nine", "sky", "..o.", 33, "6,14,5,3.5;14,9,5,4;22,14,5,3.5;29,8,5.5,5;20,4,4,2.6", """
            start pipe 4 14 | to=5:out | name=To Midnight Gardens
            n1 level 8 14 | level=cloud | before=sky
            n2 level 13 9 | level=updraft
            badge badge 11 6 | level=trial_puff | prize=badge:PUFF
            n3 level 22 14 | level=storm
            shop shop 25 16 | name=Medal shop
            n4 level 29 10 | level=cannons
            fort fort 30 5 | level=windfort
            boss boss 24 4 | level=windfort_boss | before=windfort | after=calm
            out pipe 18 4 | to=7:start | name=To the Motherboard""", "start-n1 n1>n2 n2>badge n2>n3 n3>shop n3>n4 n4>fort fort>boss boss>out");
        world(a, "The Motherboard", "neon", "..#.", 41, "17,10,15.5,8.5", """
            start pipe 5 15 | to=6:out | name=To Cloud Nine
            n1 level 9 15 | level=melt | before=board
            n2 level 15 15 | level=circuit
            badge badge 15 11 | level=trial_twin | prize=badge:TWIN
            n3 level 22 15 | level=memory
            rush rush 27 15 | level=rush4 | prize=trail:5
            hut hut 28 11 | name=Prize hut
            n4 level 22 9 | level=gauntlet
            fort fort 17 5 | level=outlet
            boss boss 10 5 | level=outlet_boss | before=outlet | after=ending""", "start-n1 n1>n2 n2>badge n2>n3 n3>rush rush>hut n3>n4 n4>fort fort>boss");
        world(a, "The Attic", "castle", "..#.", 47, "17,10,13,7", """
            start pipe 7 10 | to=0:attic | name=To Button Meadow
            n1 level 13 10 | level=attic1 | before=attic
            n2 level 19 10 | level=attic2
            n3 level 25 10 | level=attic3 | after=atticend""", "start-n1 n1>n2 n2>n3");
        say(a, "intro", "@meadow", "dot: Psst! You, holding the controller! Finally somebody picked up.", "dot: I'm Dot. I used to be the light that says this machine is on.", "unplug: HA HA! Not any more!", "unplug: I am LORD UNPLUG! All day long I sit behind the shelf in the dust. Everybody plays, and nobody EVER asks the plug!", "unplug: So my friends and I are pulling every cord in all eight worlds. Good night!", "dot: ...He took the power with him. Half the islands are frozen on the pause screen already.", "dot: You've got buttons. I've got no hands. Shall we?");
        say(a, "copper", "@cave", "gizmo: Mind your head! And your feet. The floor comes and goes since the power went.", "gizmo: Name's Gizmo. I keep the pipes running. If you find a key down there, it's for my shortcut.");
        say(a, "fuse", "@castle", "dot: That's the fuse box. If we get it back, this whole island lights up again.", "surge: Bzzt. Nobody gets in. Orders from upstairs. Bzzt.", "dot: He always runs straight at people. I wonder what he does about walls.");
        say(a, "fused", "@meadow", "surge: Bzz... ow. Fine. Take the fuse.", "surge: Honestly, he never even says thank you.", "dot: The meadow's back on! And look who was locked up in there: Moss. You can play as anybody you find.", "dot: Next stop, the desert. Shake out your shoes.");
        say(a, "desert", "@desert", "gizmo: This whole desert is one big disc drive. All that sand? Scratches.", "gizmo: Somebody's been digging holes in it. Big ones. If you find any medals, there's a shop up the road that takes them.");
        say(a, "dustfort", "@desert", "driller: Whirrr. I'm looking for the end of this cord. It's got to be down here somewhere.", "dot: He pops up right where you're standing. So... don't be standing there.");
        say(a, "dug", "@desert", "driller: You mean it was plugged in at the OTHER end?", "dot: The desert's spinning again! Cinder says she'd like to come along.");
        say(a, "reef", "@deep", "volta: Oh good, a visitor who can swim. You can swim, right? I'm Volta.", "volta: The reef used to hum. Now it gurgles. Something's stuck in the drain.");
        say(a, "drain", "@deep", "clog: Arrr. This drain be mine. And I be not moving.", "dot: He swims very fast and doesn't look where he's going. Remind you of anybody?");
        say(a, "drained", "@deep", "clog: Blub. I only wanted somewhere cosy.", "volta: Try the hot springs, up on the Peaks! Oh. Those are frozen. Never mind.");
        say(a, "frost", "@snow", "volta: The cords up here are iced over. You'll slide. Everybody slides. Try to look like you meant to.");
        say(a, "icefort", "@snow", "frostbyte: SNOWBALL FIGHT! I'll be the snowball.", "volta: Let him roll himself dizzy. He always does.");
        say(a, "thawed", "@snow", "frostbyte: That was the best day of my life. Again tomorrow?", "volta: The heating's back! I'm coming with you. Somebody has to read the map.");
        say(a, "caves", "@cave", "gizmo: My old workshop! These caves are full of copper, and the copper is full of... what IS that ticking?");
        say(a, "dark", "@cave", "dot: Stay close, I'm the only light down here. It's nice to be needed.");
        say(a, "gearfort", "@castle", "gearhead: STAFF ONLY. YOU ARE NOT STAFF. YOU ARE PARTS.", "gizmo: I built that fellow. His head's solid copper, no use jumping on it. But he can't stand a bang.", "gizmo: And he will keep dropping his Fizzlers.");
        say(a, "ungeared", "@cave", "gearhead: ERROR. FEELINGS HURT.", "gizmo: I'll tighten that screw for you, old boy. Then I'm off with these people.");
        say(a, "odd", "@night", "dot: The clock in this garden stopped at an odd hour. Things grow here that shouldn't.", "dot: If you see a seed glowing in every colour... well, I can't tell you what to do. But touch it.");
        say(a, "manor", "@castle", "blackout: A guest! How dreadful. I've only just got it properly dark.", "dot: She comes and goes, but a lamp has to cool down sometime.");
        say(a, "lit", "@night", "blackout: Oh. So THAT's what my curtains look like.", "dot: The garden's awake again. And Tock from the clock tower has lots of time for us.");
        say(a, "sky", "@sky", "volta: Everything's backed up on the cloud. That's why it's so high.", "gust: ATTENTION! Unregistered jumping in my airspace!", "volta: Oh no. A fan.");
        say(a, "windfort", "@sky", "gust: I'll have you blown off this cloud, and the paperwork with you!", "dot: After a dive he has to catch his breath. That's our moment.");
        say(a, "calm", "@sky", "gust: Permission to land... granted.", "volta: You can see the Motherboard from here. It's very big. It's very dark.", "dot: That's where he is.");
        say(a, "board", "@neon", "dot: The Motherboard. I was born here, you know. Third light from the left.", "dot: He's pulled so many cords that the floor's too hot. Mind the orange bits.");
        say(a, "outlet", "@castle", "dot: There it is. The Big Outlet. Everything in eight worlds is plugged in there. Was.", "volta: When he slams down, his prongs get stuck. That's when you jump on him.", "gizmo: How do you know that?", "volta: How do you think the hole in my roof got there?");
        say(a, "ending", "@meadow", "unplug: Ow. OW. All right! I'm plugged in, I'm plugged in!", "unplug: ...Huh. It's warm in here.", "dot: You were the one keeping everything on. The whole time. Nobody told you?", "unplug: NOBODY TOLD ME!", "dot: Well. Thank you.", "unplug: ...You're welcome. Is there a second controller?", "@night", "dot: The islands are back on. All of them. Even the pause screen's moving again.", "dot: There's still a door in the meadow that wants 80 medals. And there's an editor in the main menu, if you'd like some islands of your own.");
        say(a, "attic", "@castle", "dot: So THIS is where all the old levels go. The ones that were too mean.", "dot: Eighty medals, though. I think you're ready.");
        say(a, "atticend", "@neon", "dot: You... actually did all of it.", "unplug: Even I haven't done all of it.", "dot: I'd clap, but, you know. No hands.");
    }
    private static void say(Adventure a, String id, String... l) { a.scenes.put(id, new ArrayList<>(List.of(l))); }
    private Story() {}
}
