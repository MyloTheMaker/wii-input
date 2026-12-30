package dev.padventure.pad;

/** Buttons by where they are, whatever is printed on them. */
public final class Btn {
    public static final int SOUTH = 0, EAST = 1, WEST = 2, NORTH = 3, L1 = 4, R1 = 5, SELECT = 6, START = 7, HOME = 8, L3 = 9, R3 = 10, UP = 11, RIGHT = 12, DOWN = 13, LEFT = 14, L2 = 15, R2 = 16, SHAKE = 17,
        // the odd ones: strum bar, drum pads, bongos
        X1 = 20, X2 = 21, X3 = 22, X4 = 23, X5 = 24, X6 = 25,
        /** controllers nobody knows the layout of: 100 + number, 200 + axis * 2, + 1 for the other way */
        RAW = 100, AXIS = 200, KEY = 1000;
    private Btn() {}
}
