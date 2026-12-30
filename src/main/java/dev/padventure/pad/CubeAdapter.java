package dev.padventure.pad;

import static dev.padventure.pad.Btn.*;

import java.io.IOException;
import java.util.TreeSet;

/** Nintendo's GameCube adapter: four controllers in one report. Says nothing until it's asked with a 0x13. Bongos look just like a controller to it. */
public final class CubeAdapter extends Reader {
    /** ports with bongos in them, one bit each */
    public static volatile int bongos;
    private final Pad[] port = new Pad[4];
    private final int[][] zero = new int[4][];
    private final long[][] hit = new long[4][5];
    private final long[] off = new long[4];
    public CubeAdapter(Hid link, String id) { super(link, id); }
    @Override protected void hello() throws IOException { link.write(new byte[]{0x13}); }
    @Override protected void later(long now) throws IOException { boolean on = false; for (int i = 0; i < 4; i++) if (off[i] != 0 && now > off[i]) { off[i] = 0; on = true; } if (on) motors(); }
    private void motors() throws IOException { byte[] b = {0x11, 0, 0, 0, 0}; for (int i = 0; i < 4; i++) if (off[i] != 0) b[i + 1] = 1; link.write(b); }
    @Override protected void take(byte[] r, long now) {
        if (u(r, 0) != 0x21 || r.length < 37) return;
        for (int i = 0; i < 4; i++) {
            int o = 1 + i * 9;
            if ((u(r, o) & 0x30) == 0) { if (port[i] != null) { pads.remove(port[i]); port[i] = null; } continue; }
            int[] v = new int[6]; for (int k = 0; k < 6; k++) v[k] = u(r, o + 3 + k);
            int n = i;
            if (port[i] == null) { zero[i] = v; pads.add(port[i] = new Pad(id + "/" + (i + 1) + "#" + i, Layout.GAMECUBE, "GameCube controller, port " + (i + 1)) { @Override public void buzz(int ms) { off[n] = System.nanoTime() + ms * 1_000_000L; try { motors(); } catch (IOException e) { /* gone */ } } @Override public String key() { return layout.name(); } }); }
            Pad p = port[i]; int a = u(r, o + 1), b = u(r, o + 2);
            TreeSet<Integer> s = new TreeSet<>();
            if ((bongos >> i & 1) != 0) {
                p.layout = Layout.BONGOS; p.name = "DK Bongos, port " + (i + 1);
                boolean left = (a & 10) != 0, right = (a & 5) != 0;
                if (left) hit[i][0] = now; if (right) hit[i][1] = now;
                // both at once, or nearly
                if (left && now - hit[i][1] < 60_000_000L || right && now - hit[i][0] < 60_000_000L) { if (now - hit[i][2] > 250_000_000L) hit[i][2] = now; }
                if (v[5] - zero[i][5] > 60 && now - hit[i][3] > 280_000_000L) hit[i][3] = now;
                if (now - hit[i][2] < 260_000_000L && hit[i][2] != 0) s.add(SOUTH);
                if (now - hit[i][0] < 280_000_000L && hit[i][0] != 0) s.add(X1); if (now - hit[i][1] < 280_000_000L && hit[i][1] != 0) s.add(X2);
                if (now - hit[i][3] < 100_000_000L && hit[i][3] != 0) s.add(SHAKE);
                bit(s, b, 1, START);
                p.set(s, 0, 0, 0, 0);
                continue;
            }
            p.layout = Layout.GAMECUBE; p.name = "GameCube controller, port " + (i + 1);
            bit(s, a, 1, SOUTH); bit(s, a, 2, WEST); bit(s, a, 4, EAST); bit(s, a, 8, NORTH); bit(s, a, 16, LEFT); bit(s, a, 32, RIGHT); bit(s, a, 64, DOWN); bit(s, a, 128, UP);
            bit(s, b, 1, START); bit(s, b, 2, R1); if ((b & 4) != 0 || v[5] - zero[i][5] > 110) s.add(R2); if ((b & 8) != 0 || v[4] - zero[i][4] > 110) s.add(L2);
            p.set(s, stick(v[0], zero[i][0]), stick(v[1], zero[i][1]), stick(v[2], zero[i][2]), stick(v[3], zero[i][3]));
        }
    }
    /** its sticks stop about 85 from the middle */
    private static float stick(int v, int z) { return Math.max(-1, Math.min(1, (v - (z > 90 && z < 166 ? z : 128)) / 85f)); }
    @Override public void close() { super.close(); java.util.Arrays.fill(port, null); }
}
