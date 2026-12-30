package dev.padventure.view;

/** Just the head of a skin, half a block wide. */
final class Heads {
    static void draw(Mesh m, int who, dev.padventure.game.Power p, int c) { K = who <= Gfx.YOU ? 1 : 1 / 32f; U = who <= Gfx.YOU ? 0 : (who - 2) / 32f; m.tex(who <= Gfx.YOU ? Gfx.YOU : Gfx.PEOPLE); m.push().scale(1.8f / 32); one(m, 0, 0, 0, c); one(m, 32, 0, .5f, c); if (!p.item.isEmpty() && p != dev.padventure.game.Power.BIG) { K = 1 / 32f; U = (16 + p.ordinal()) / 32f; m.tex(Gfx.PEOPLE); one(m, 0, 0, .8f, c); } m.pop(); }
    private static float K = 1, U;
    private static void one(Mesh m, int u, int v, float grow, int c) {
        float a = -4 - grow, b = 4 + grow, y0 = -grow, y1 = 8 + grow, s = 1 / 64f;
        m.quad(a, y0, b, b, y0, b, b, y1, b, a, y1, b, ((u + 8) * s) * K + U, (v + 8) * s, ((u + 16) * s) * K + U, (v + 16) * s, c);
        m.quad(b, y0, b, b, y0, a, b, y1, a, b, y1, b, ((u + 16) * s) * K + U, (v + 8) * s, ((u + 24) * s) * K + U, (v + 16) * s, Mesh.shade(c, .85f));
        m.quad(a, y0, a, a, y0, b, a, y1, b, a, y1, a, (u * s) * K + U, (v + 8) * s, ((u + 8) * s) * K + U, (v + 16) * s, Mesh.shade(c, .85f));
        m.quad(b, y0, a, a, y0, a, a, y1, a, b, y1, a, ((u + 24) * s) * K + U, (v + 8) * s, ((u + 32) * s) * K + U, (v + 16) * s, Mesh.shade(c, .75f));
        m.quad(a, y1, b, b, y1, b, b, y1, a, a, y1, a, ((u + 8) * s) * K + U, v * s, ((u + 16) * s) * K + U, (v + 8) * s, Mesh.shade(c, 1.05f));
    }
    private Heads() {}
}
