package dev.padventure.game;

/** Everything in a level that isn't a player. */
public abstract class Ent extends Body {
    public final Spawn from;
    public String type;
    public int age, id;
    public boolean left;
    protected Ent(String type, Spawn from) { this.type = type; this.from = from; }
    protected abstract void tick(Sim s);
    /** somebody walked into it */
    protected void touch(Sim s, Player p) {}
    /** can you stand on it? */
    public boolean stand() { return false; }
    /** keeps going when nobody is near */
    protected boolean always() { return false; }
    public float height(float x) { return Float.NaN; }
    /** what it hangs on or turns around, and where it was then */
    public Ent hub; public float offX, offY;
    /** solid from below and from the sides too */
    public boolean full() { return false; }
    /** the solid parts of it, when it isn't simply a box: left, bottom, right, top of each, measured from where it stands */
    public float[] boxes() { return null; }
    static final float[] NOBOX = {};
    float[] solids() { float[] b = boxes(); return b != null ? b : new float[]{-hw, 0, hw, h}; }
}
