package dev.padventure.tools;

import dev.padventure.game.Adventure;
import java.nio.file.Files;
import java.nio.file.Path;

/** java Make write out.json   or   java Make solve [level] [width] */
public final class Make {
    public static void main(String[] a) throws Exception {
        Adventure v = Demo.all();
        if (a[0].equals("write")) {
            String s = v.write();
            if (!Adventure.read("unplugged", s).write().equals(s)) throw new IllegalStateException("Reading it back gives something else");
            Files.createDirectories(Path.of(a[1]).toAbsolutePath().getParent());
            Files.writeString(Path.of(a[1]), s);
            System.out.println(s.length() / 1024 + " KB");
            return;
        }
        if (a[0].equals("attract")) {
            StringBuilder b = new StringBuilder();
            for (Pen p : Demo.LEVELS) if (java.util.List.of("press", "hills", "frost", "cloud").contains(p.level.id)) { Solve.Node n = Solve.search(p, 40, 700, false); b.append(p.level.id); for (int m : Solve.moves(n)) b.append(' ').append(m); b.append('\n'); }
            Files.writeString(Path.of(a[1]), b.toString());
            return;
        }
        boolean bad = false;
        if (a[0].equals("medals")) {
            for (Pen p : Demo.LEVELS) if (a.length > 2 ? Demo.LEVELS.indexOf(p) % Integer.parseInt(a[2]) == Integer.parseInt(a[1]) : a.length < 2 || a[1].equals("all") || p.level.id.equals(a[1])) for (int k = 0; k < p.level.areas.size(); k++) for (var s : p.level.areas.get(k).things) {
                if (s.type.equals("medal")) bad |= !Solve.extra(p, k, s.layer, s.x, s.y, s.whole("n"), 30);
                if (s.type.equals("goal") && s.get("exit").equals("secret")) bad |= !Solve.extra(p, k, s.layer, s.x, s.y, 0, 30);
            }
            if (bad) System.exit(1);
            return;
        }
        boolean part = a[0].equals("part");
        for (Pen p : Demo.LEVELS) if (part ? Demo.LEVELS.indexOf(p) % Integer.parseInt(a[2]) == Integer.parseInt(a[1]) : a.length < 2 || a[1].equals("all") || p.level.id.equals(a[1])) {
            int w = part ? Integer.parseInt(a[3]) : a.length > 2 ? Integer.parseInt(a[2]) : 40;
            System.out.println(p.level.id);
            int t = Solve.run(p, w, p.level.id.startsWith("outlet") ? 2200 : 1100, true);
            System.out.println(p.level.id + (t < 0 ? ": NOT FINISHED" : ": finished in " + t / 60 + " s"));
            bad |= t < 0;
        }
        if (bad) System.exit(1);
    }
}
