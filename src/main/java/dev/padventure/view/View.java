package dev.padventure.view;

/** One screen of the game. */
public abstract class View {
    public App app;
    protected float time;
    /** 60 times a second */
    public void tick() {}
    public abstract void draw(Gfx g, float a);
    /** somebody wants to go back */
    public void back() { app.back(); }
    public boolean click(float x, float y, int b) { return false; }
    public void release(float x, float y, int b) {}
    public void drag(float x, float y, int b, float dx, float dy) {}
    public boolean scroll(float x, float y, float d) { return false; }
    public boolean key(int k, int mods) { return false; }
    /** it's on top again */
    public void shown() {}
    public void gone() {}
    /** can controllers move around its buttons? */
    protected boolean menus() { return true; }
    protected String music() { return "title"; }
    /** draw the one underneath first */
    protected boolean over() { return false; }
}
