package dev.padventure.tools;

import dev.padventure.game.*;
import dev.padventure.pad.*;
import dev.padventure.view.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;

/** Walks through the menus and takes pictures: java Look out/ */
public final class Look {
    static App app; static Pads pads; static Pad one, two; static int n; static String out;
    static final class Fake implements Host {
        final Path d; Fake() throws Exception { d = Files.createTempDirectory("pad"); }
        public void sound(String n, float v, float p) {} public void music(String n) {} public void volume(float a, float b) {} public Path dir() { return d; } public void quit() {} public void folder(Path p) {} String clip = ""; public String clipboard(String s) { if (s != null) clip = s; return clip; } public boolean key(int k) { return false; } public List<String> blocks(String f) { return List.of("minecraft:stone", "minecraft:oak_planks"); } public List<String> news() { return List.of(); } public void pair() {} public void log(String s) { System.out.println("LOG " + s); }
    }
    static void step(int k) { for (int i = 0; i < k; i++) { pads.look(List.of(one, two)); app.tick(); } }
    static void press(int b) { one.set(new TreeSet<>(List.of(b)), 0, 0, 0, 0); step(3); draw(null); one.set(new TreeSet<>(), 0, 0, 0, 0); step(2); draw(null); }
    static void draw(String name) { try { Paint p = new Paint(480, 270, 2); app.draw(p, 1); if (name != null) { p.save(out + "/" + name + ".png"); System.out.println(name + " " + app.top().getClass().getSimpleName()); } } catch (Exception e) { throw new RuntimeException(e); } }
    public static void main(String[] a) throws Exception {
        out = a[0]; Files.createDirectories(Path.of(out)); pads = new Pads(); app = new App(new Fake(), pads); one = new Pad("wii#0", Layout.WII, "Wii Remote"); two = new Pad("gc#0", Layout.GAMECUBE, "GameCube controller"); one.battery = 80;
        app.open(new TitleView()); step(120); draw("title"); for (int i = 0; i < 260; i++) { step(17); draw(null); }
        press(Btn.SOUTH); step(40); draw("slots"); press(Btn.SOUTH); step(60); draw(null);
        press(Btn.SOUTH); two.set(new TreeSet<>(List.of(Btn.SOUTH)), 0, 0, 0, 0); step(3); two.set(new TreeSet<>(), 0, 0, 0, 0); step(10); draw("roster");
        two.set(new TreeSet<>(List.of(Btn.SOUTH)), 0, 0, 0, 0); step(3); two.set(new TreeSet<>(), 0, 0, 0, 0);
        press(Btn.SOUTH); step(60); draw(null); step(90); draw("intro"); for (int i = 0; i < 40 && app.top() instanceof TalkView; i++) { press(Btn.SOUTH); step(8); } step(60); draw("map");
        press(Btn.RIGHT); step(80); draw("map2"); press(Btn.SOUTH); step(50); draw("card"); step(90); one.set(new TreeSet<>(List.of(Btn.RIGHT)), 0, 0, 0, 0); step(50); draw("play"); one.set(new TreeSet<>(), 0, 0, 0, 0); press(Btn.START); step(3); draw("pause");
        app.pop(); app.open(new PadsView()); step(20); draw("pads");
        app.pop(); app.open(new HutView(new Session(app, app.demo(), new Save(), -1))); step(60); draw("hut");
        app.pop(); Adventure v = Adventure.read("x", app.demo().write()); app.store(v); EditView e = new EditView(v, v.levels.get("copper")); app.open(e); step(20); draw("edit2d"); e.key(258, 0); step(40); draw("edit3d"); app.pop(); EditView f = new EditView(v, v.levels.get("scenes")); app.open(f); step(5); draw(null); f.click(300, 120, 0); f.release(300, 120, 0); f.key(53, 0); f.click(343, 192, 0); f.release(0, 0, 0); step(5); draw("edit4"); f.key(258, 0); step(40); draw("edit5");
        app.pop(); app.open(new BrowseView()); step(20); draw("browse"); app.pop(); app.open(new ProjectView(v)); step(20); draw("project"); app.pop(); WorldView w = new WorldView(v, v.worlds.get(1)); app.open(w); step(20); draw("world2d"); w.key(258, 0); step(30); draw("world3d");
        app.pop(); app.open(new OptionsView()); step(20); draw("options"); app.pop(); Session s = new Session(app, app.demo(), new Save(), -1); app.open(new CreditsView(s)); step(140); draw("credits");
        app.pop(); s.players = 1; s.save.power.add("FIRE"); app.open(new PlayView(app.demo().levels.get("outlet_boss"), "8-Boss", s, 1, new Sim.Back(0, 14, 4, 0), (x, y) -> {})); step(400); draw("talk"); for (int i = 0; i < 12; i++) press(Btn.SOUTH); step(120); draw("boss");
        while (app.top() != null && !(app.top() instanceof TitleView)) app.pop();
        for (Unlock u : Unlock.ALL) if (u.number % 3 != 2) app.won().add(u.id);
        app.open(new CollectionView()); step(20); draw("collection"); app.pop(); app.open(new ImportView()); step(20); draw("import"); app.pop();
        Session q = new Session(app, app.demo(), new Save(), -1); q.save.did.put("press", 29); q.save.coins = 60; q.save.hat.add(6); q.save.trail.add(6); app.open(new ShopView(q)); step(20); draw("shop"); app.pop();
        app.open(new PrizeView(List.of(Unlock.of("who:8")))); step(40); draw("prize"); app.pop(); app.open(new PrizeView(List.of(Unlock.of("hat:9")))); step(40); draw("prize2"); app.pop();
        for (World.Path p : app.demo().worlds.get(0).paths) q.save.open.add(Save.key(0, p));
        for (int k = 0; k < 9; k++) { int n = k; app.demo().worlds.get(k).paths.forEach(p -> q.save.open.add(Save.key(n, p))); q.save.seen.addAll(app.demo().scenes.keySet()); q.save.world = k; q.save.place = "n3"; MapView v2 = new MapView(q); app.open(v2); step(30); draw("w" + (k + 1)); app.pop(); }
        q.save.power.add("ROTOR"); PlayView pv = new PlayView(app.demo().levels.get("rush1"), "Rush", q, 0, new Sim.Back(0, 20, 4, 0), (x, y) -> {}); app.open(pv); one.set(new TreeSet<>(List.of(Btn.RIGHT, Btn.WEST, Btn.NORTH)), 0, 0, 0, 0); step(230); draw("rush"); one.set(new TreeSet<>(), 0, 0, 0, 0); app.pop();
    }
}
