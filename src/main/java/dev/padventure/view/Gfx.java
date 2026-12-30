package dev.padventure.view;

/** What the game needs from whatever shows it: Minecraft, or the little painter used for testing. Sizes are in the game's own points. */
public interface Gfx {
    /** pictures a mesh can use: the sheet, the skin of who's playing, everybody else's skins side by side, and Minecraft's blocks */
    int SHEET = 0, YOU = 1, PEOPLE = 2, BLOCKS = 3;
    /** people are YOU and up, in the order of Player.WHO */
    int VOLTA = YOU + 5, GIZMO = YOU + 6;
    int w();
    int h();
    /** Shows a mesh from a camera, over everything drawn so far. */
    void mesh(Mesh m, float[] view);
    /** Shows something that never changes. Kept wherever it's quickest. */
    void still(Still s, float[] view, int tint);
    /** a mesh that stays as it is */
    final class Still { public final Mesh mesh; public Object kept; public Still(Mesh m) { mesh = m; } }
    void fill(float x, float y, float w, float h, int argb);
    void grad(float x, float y, float w, float h, int top, int bottom);
    void icon(String name, float x, float y, float w, float h, int argb);
    void text(String s, float x, float y, int argb, float size, boolean shadow);
    float width(String s);
    void clip(float x, float y, float w, float h);
    void unclip();
    /** where a Minecraft block's picture is on the BLOCKS texture, or null */
    float[] block(String name);
    boolean slim();

    default void text(String s, float x, float y, int argb) { text(s, x, y, argb, 1, true); }
    default void mid(String s, float x, float y, int argb, float size) { mid(s, x, y, argb, size, true); }
    default void mid(String s, float x, float y, int argb, float size, boolean shadow) { text(s, x - width(s) * size / 2, y, argb, size, shadow); }
    default void mid(String s, float x, float y, int argb) { mid(s, x, y, argb, 1); }
}
