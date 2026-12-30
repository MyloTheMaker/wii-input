package dev.padventure.pad;

/** What GLFW's keys are called. */
public final class Keys {
    public static String name(int k) {
        if (k > 32 && k < 97) return String.valueOf((char) k);
        if (k >= 290 && k <= 314) return "F" + (k - 289);
        if (k >= 320 && k <= 329) return "Num " + (k - 320);
        return switch (k) { case 32 -> "Space"; case 256 -> "Esc"; case 257 -> "Enter"; case 258 -> "Tab"; case 259 -> "Backspace"; case 260 -> "Insert"; case 261 -> "Delete"; case 262 -> "Right"; case 263 -> "Left"; case 264 -> "Down"; case 265 -> "Up"; case 266 -> "Page Up"; case 267 -> "Page Down"; case 268 -> "Home"; case 269 -> "End"; case 280 -> "Caps Lock"; case 330 -> "Num ."; case 331 -> "Num /"; case 332 -> "Num *"; case 333 -> "Num -"; case 334 -> "Num +"; case 335 -> "Num Enter"; case 340 -> "Left Shift"; case 341 -> "Left Ctrl"; case 342 -> "Left Alt"; case 344 -> "Right Shift"; case 345 -> "Right Ctrl"; case 346 -> "Right Alt"; default -> "Key " + k; };
    }
    private Keys() {}
}
