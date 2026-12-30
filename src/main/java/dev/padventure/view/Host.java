package dev.padventure.view;

import java.nio.file.Path;

/** What the game asks of Minecraft around it. */
public interface Host {
    void sound(String name, float volume, float pitch);
    /** loops until the next one; "" is silence */
    void music(String name);
    void volume(float music, float sounds);
    Path dir();
    void quit();
    /** shows a folder in the computer's own window */
    void folder(Path p);
    String clipboard(String set);
    /** is this key down? GLFW's numbers */
    boolean key(int k);
    /** names of blocks that match what's typed */
    java.util.List<String> blocks(String find);
    /** what's going on with controllers, for people: a line each */
    java.util.List<String> news();
    void pair();
    void log(String s);
}
