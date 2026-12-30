package dev.padventure.view;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Where each picture is on the sheet. */
public final class Sheet {
    private static final Map<String, float[]> AT = new HashMap<>();
    private static final float E = .02f / 512;
    static {
        try (InputStream in = Sheet.class.getResourceAsStream("/assets/padventure/textures/sheet.txt")) {
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String l; (l = r.readLine()) != null; ) { String[] c = l.split(" "); if (c.length < 2) continue; int i = Integer.parseInt(c[1]), x = i % 32, y = i / 32; AT.put(c[0], new float[]{x / 32f + E, y / 32f + E, (x + 1) / 32f - E, (y + 1) / 32f - E}); }
        } catch (IOException | NullPointerException e) { throw new IllegalStateException("The sheet is missing", e); }
    }
    /** left, top, right, bottom */
    public static float[] at(String name) { float[] f = AT.get(name); return f == null ? AT.get("white") : f; }
    public static boolean has(String name) { return AT.containsKey(name); }
    private Sheet() {}
}
