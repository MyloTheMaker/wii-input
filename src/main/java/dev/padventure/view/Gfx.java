package dev.padventure.view;

/** What the game needs from whatever shows it: Minecraft, or the little painter used for testing. Sizes are in the game's own points. */
public interface Gfx {
    int SHEET = 0, YOU = 1, PIP = 2, MOSS = 3, CINDER = 4, JUNO = 5, GIZMO = 6, VOLTA = 7, BLOCKS = 8;
    int w();
    int h();
    /** Shows a mesh from a camera, over everything drawn so far. */
    void mesh(Mesh m, float[] view);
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
