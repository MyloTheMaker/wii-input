package dev.padventure.tools;

import dev.padventure.game.*;
import dev.padventure.pad.*;
import dev.padventure.view.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;

/** Brings a whole mod in through the game's own screens and looks at its maps: java WiiLook folder out/ */
public final class WiiLook {
    public static void main(String[] a) throws Exception {
        Look.out = a[1]; Files.createDirectories(Path.of(a[1])); Look.pads = new Pads(); Look.app = new App(new Look.Fake(), Look.pads); Look.one = new Pad("wii#0", Layout.WII, "Wii Remote"); Look.two = new Pad("gc#0", Layout.GAMECUBE, "GameCube controller");
        App app = Look.app; app.open(new TitleView()); Look.step(5); Look.draw(null); app.dropped(List.of(Path.of(a[0]))); for (int i = 0; i < 3000 && !(app.top() instanceof ImportView v && v.finished()); i++) { Look.step(1); Thread.sleep(20); if (i == 40) Look.draw("wii_import1"); } Look.step(5); Look.draw("wii_import2");
        List<String> l = app.mine(); System.out.println(l + " " + Files.size(app.pack(l.get(0))) / 1048576 + "M"); Adventure v = app.load(l.get(0)); Session s = Session.own(app, v); for (int k = 0; k < v.worlds.size(); k++) { World w = v.worlds.get(k); s.save.world = k; s.save.place = k == 0 ? "start" : w.nodes.stream().filter(n -> n.kind.equals("level")).findFirst().map(n -> n.id).orElse("n0"); if (k == 1) for (String q : v.levels.keySet()) s.save.did.put(q, 31); MapView m = new MapView(s); if (Art.now != null) Art.now.wait = true; app.open(m); Look.step(60); Look.draw("wii_map" + k); app.pop(); }
        Look.step(3); System.exit(0);
    }
}
