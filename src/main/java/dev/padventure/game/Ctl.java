package dev.padventure.game;

import java.io.Serializable;

/** What one player is holding, whatever they're holding it with. */
public final class Ctl implements Serializable {
    public static final int JUMP = 1, RUN = 2, SPIN = 4, ITEM = 8, PAUSE = 16, UP = 32, DOWN = 64, LEFT = 128, RIGHT = 256, OK = 512, BACK = 1024, ALT = 2048, MORE = 4096, PREV = 8192, NEXT = 16384;
    public static final int COUNT = 15;
    public float x, y;
    public int held, pressed;
    public boolean has(int b) { return (held & b) != 0; }
    public boolean hit(int b) { return (pressed & b) != 0; }
    /** The next moment: what's down now. x and y are -1 to 1, up is 1. */
    public void next(int now, float nx, float ny) {
        x = nx; y = ny;
        if (nx < -.4f) now |= LEFT; if (nx > .4f) now |= RIGHT; if (ny < -.5f) now |= DOWN; if (ny > .5f) now |= UP;
        if ((now & LEFT) != 0 && nx > -.3f) x = -1;
        if ((now & RIGHT) != 0 && nx < .3f) x = (now & LEFT) != 0 ? 0 : 1;
        pressed |= now & ~held; // kept until the game has seen it, however short it was
        held = now;
    }
    public void seen() { pressed = 0; }
}
