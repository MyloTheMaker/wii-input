package dev.padventure.view;

/** Big letters made of cubes. */
public final class Letters {
    private static final String ABC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!-. ";
    private static final String[] ROWS = {"0E11111F111111", "1E11111E11111E", "0E11101010110E", "1E11111111111E", "1F10101E10101F", "1F10101E101010", "0E11101713110E", "1111111F111111", "0E04040404040E", "0702020202120C", "11121418141211", "1010101010101F", "111B1515111111", "11191915131311", "0E11111111110E", "1E11111E101010", "0E11111115120D", "1E11111E141211", "0F10100E01011E", "1F040404040404", "1111111111110E", "11111111110A04", "11111115151B11", "11110A040A1111", "11110A04040404", "1F01020408101F",
        "0E11131519110E", "040C040404040E", "0E11010204081F", "1F02040201110E", "02060A121F0202", "1F101E0101110E", "0608101E11110E", "1F010204080808", "0E11110E11110E", "0E11110F01020C", "04040404040004", "0000000E000000", "00000000000C0C", "00000000000000"};
    public static float wide(String s) { return s.length() * 6 - 1; }
    /** Standing at 0, one cube is one block. */
    public static void draw(Mesh m, String s, float t, int[] colors, boolean bob) {
        for (int i = 0; i < s.length(); i++) {
            String r = ROWS[Math.max(0, ABC.indexOf(Character.toUpperCase(s.charAt(i))) < 0 ? ABC.length() - 1 : ABC.indexOf(Character.toUpperCase(s.charAt(i))))];
            int c = colors[i % colors.length];
            m.push().move(i * 6, bob ? (float) Math.sin(t * .05f - i * .5f) * .5f : 0, 0);
            if (bob) m.move(2.5f, 3.5f, 0).ry(Math.sin(t * .03f - i * .4f) * .16f).move(-2.5f, -3.5f, 0);
            for (int y = 0; y < 7; y++) { int bits = Integer.parseInt(r.substring(y * 2, y * 2 + 2), 16); for (int x = 0; x < 5; x++) if ((bits >> 4 - x & 1) != 0) { float yy = 6 - y; m.box(x - .32f, yy - .32f, -1.6f, x + 1.32f, yy + 1.32f, -.9f, "white", 0xFF141A33); m.box(x, yy, -.9f, x + 1, yy + 1, 1, "white", Mesh.shade(c, .82f + yy * .045f)); } }
            m.pop();
        }
    }
    private Letters() {}
}
