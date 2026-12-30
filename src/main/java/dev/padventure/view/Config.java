package dev.padventure.view;

import dev.padventure.game.J;
import dev.padventure.pad.CubeAdapter;
import dev.padventure.pad.Pads;
import dev.padventure.pad.SwitchPad;
import dev.padventure.pad.WiiPad;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/** Settings that stay. */
public final class Config {
    public float music = .6f, sounds = .8f;
    public boolean shake = true, buzz = true, timer = true, hints = true, direct = true, mario = true, /** Mario and the others in imported levels */ guests = true, /** the story with the blocks of something imported */ dress;
    /** who the story is played as: 0 for our own people, 1 Mario, 2 Luigi, 3 and 4 the Toads; and which import they come from */
    public int cast; /** who the first player is then, 1 to 4 */ public int first = 1; public String look = "";
    public String author = "";
    private final Path file;
    public Config(Path dir, Pads pads) {
        file = dir.resolve("settings.json");
        try {
            if (!Files.exists(file)) return;
            Map<String, Object> m = J.map(J.read(Files.readString(file)));
            music = (float) J.num(m.get("music"), .6); sounds = (float) J.num(m.get("sounds"), .8); shake = J.yes(m.get("shake"), true); buzz = J.yes(m.get("buzz"), true); timer = J.yes(m.get("timer"), true); hints = J.yes(m.get("hints"), true); mario = J.yes(m.get("mario"), true); dress = J.yes(m.get("dress"), false); cast = Math.max(0, Math.min(4, J.whole(m.get("cast"), 0))); look = J.str(m.get("look"), ""); first = Math.max(1, Math.min(4, J.whole(m.get("first"), Math.max(1, cast)))); guests = J.yes(m.get("guests"), true); direct = J.yes(m.get("direct"), true); author = J.str(m.get("author"), "");
            WiiPad.hold = J.str(m.get("wii"), "sideways"); SwitchPad.together = J.yes(m.get("joycons"), false); CubeAdapter.bongos = J.whole(m.get("bongos"), 0); pads.read(J.map(m.get("buttons")));
        } catch (IOException | RuntimeException e) { /* a broken file: start fresh */ }
    }
    public void save(Pads pads) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("music", music); m.put("sounds", sounds); m.put("shake", shake); m.put("buzz", buzz); m.put("timer", timer); m.put("hints", hints); m.put("mario", mario); m.put("dress", dress); m.put("cast", cast); m.put("look", look); m.put("first", first); m.put("guests", guests); m.put("direct", direct); m.put("author", author); m.put("wii", WiiPad.hold); m.put("joycons", SwitchPad.together); m.put("bongos", CubeAdapter.bongos); m.put("buttons", pads.json());
        try { write(file, J.write(m)); } catch (IOException e) { /* next time */ }
    }
    /** All or nothing: a crash halfway must not eat somebody's level. */
    public static void write(Path f, String s) throws IOException {
        Files.createDirectories(f.getParent());
        Path t = f.resolveSibling(f.getFileName() + ".new");
        Files.writeString(t, s);
        try { Files.move(t, f, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); } catch (IOException e) { Files.move(t, f, StandardCopyOption.REPLACE_EXISTING); }
    }
}
