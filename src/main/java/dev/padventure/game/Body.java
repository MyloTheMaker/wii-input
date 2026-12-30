package dev.padventure.game;

import java.io.Serializable;

/** Anything with weight. x is its middle and y its feet, in blocks. */
public abstract class Body implements Serializable {
    public float x, y, vx, vy, hw = .4f, h = .9f, px, py, z, pz;
    public int layer;
    public boolean grounded, ceil, gone;
    /** 1: something solid on its right, -1: on its left */
    public int wall;
    /** how steep the ground under it is, and what it's made of */
    public float slope;
    public int floor;
    public Ent ride;
    protected boolean drop, player;
    /** the tilting thing under it */
    public Ent tilts;
    /** the turning hill under it */
    public Gadget rolls;

    public void keep() { px = x; py = y; pz = z; }
    public void at(float x, float y, int layer) { this.x = px = x; this.y = py = y; this.layer = layer; z = pz = layer; }
    public boolean hits(Body o) { return layer == o.layer && Math.abs(x - o.x) < hw + o.hw && y < o.y + o.h && o.y < y + h; }

    /** One moment of moving, in steps short enough not to jump over anything. */
    protected void step(Sim s) {
        if (ride != null) { if (ride.gone) ride = null; else { sideways(s, ride.x - ride.px, true); y += ride.y - ride.py; } }
        if (rolls != null && grounded && rolls.roll() != 0) { float r = rolls.round(), v = rolls.roll() * Math.max(0, (y - rolls.y) / r); sideways(s, v, true); float on = rolls.height(x); if (!Float.isNaN(on) && wall == 0 && Math.abs(on - y) < .6f) y = on; }
        boolean was = grounded; rolls = null;
        float lean = slope;
        int n = Math.max(1, (int) Math.ceil(Math.max(Math.abs(vx), Math.abs(vy)) / .2));
        float dx = vx / n, dy = vy / n;
        grounded = ceil = false; wall = 0; ride = null;
        for (int i = 0; i < n; i++) {
            if (wall == 0) sideways(s, dx, was || grounded);
            if (vy > 0) { if (!ceil) up(s, dy); } else down(s, dy, was || grounded, Math.abs(dx));
        }
        if (wall != 0 && wall == Math.signum(vx)) vx = 0;
        if (ceil) vy = Math.min(vy, 0);
        if (grounded) { if (vy < 0) vy = 0; }
        else { slope = 0; floor = 0; if (was && vy <= 0 && Math.abs(vx) > .13f && lean * vx > 0) { vy = Math.min(.42f, lean * vx * .9f); y += vy; } } // off the end of a ramp
    }

    private void sideways(Sim s, float d, boolean on) {
        if (d == 0) return;
        float nx = x + d, side = nx + Math.signum(d) * hw;
        int c = (int) Math.floor(side), mid = (int) Math.floor(x);
        boolean steep = on && slope != 0;
        float from = y + (steep ? hw * Math.abs(slope) + .1f : .06f);
        for (int r = (int) Math.floor(from); r <= (int) Math.floor(y + h - .03f); r++) {
            boolean stop = s.solid(layer, c, r);
            if (!stop && c != mid) { Tile t = s.tile(layer, c, r); if (t.slope && r + t.top(d > 0 ? 0 : 1) > y + .55f) stop = true; }
            // the last bit of a slope, where the ground beside it is just as high
            if (stop && on && r + 1 - y < .3f && !s.solid(layer, c, r + 1)) stop = false;
            if (stop) { x = d > 0 ? c - hw - .001f : c + 1 + hw + .001f; wall = d > 0 ? 1 : -1; return; }
        }
        for (Ent e : s.floors()) if (e.full() && e.layer == layer && !e.gone && e != this && e != carrier()) {
            float[] b = e.solids(); for (int i = 0; i < b.length; i += 4) { float l = e.x + b[i], u = e.x + b[i + 2]; if (y + .08f >= e.y + b[i + 3] || y + h - .03f <= e.y + b[i + 1]) continue; if (d > 0 && x + hw <= l + .12f && nx + hw > l) { x = l - hw - .001f; wall = 1; return; } if (d < 0 && x - hw >= u - .12f && nx - hw < u) { x = u + hw + .001f; wall = -1; return; } }
        }
        x = nx;
    }
    private void up(Sim s, float d) {
        int r = (int) Math.floor(y + h + d), was = (int) Math.floor(y + h - .001f), best = Integer.MIN_VALUE;
        if (r != was) for (int c = (int) Math.floor(x - hw + .05f); c <= (int) Math.floor(x + hw - .05f); c++) {
            Tile t = s.tile(layer, c, r);
            if (s.solid(layer, c, r) || t.slope || player && t == Tile.HIDDEN) if (best == Integer.MIN_VALUE || Math.abs(c + .5f - x) < Math.abs(best + .5f - x)) best = c;
        }
        for (Ent e : s.floors()) if (e.full() && e.layer == layer && !e.gone && e != this && e != carrier()) { float[] b = e.solids(); for (int i = 0; i < b.length; i += 4) { float low = e.y + b[i + 1]; if (x + hw - .06f <= e.x + b[i] || x - hw + .06f >= e.x + b[i + 2] || y + h > low + .12f || y + h + d < low) continue; y = low - h - .001f; ceil = true; if (this instanceof Player p && e instanceof Gadget g) Works.bump(s, g, p); return; } }
        if (best == Integer.MIN_VALUE) { y += d; return; }
        // only an edge of the head: slip past it
        if (player && s.tile(layer, best, r) != Tile.HIDDEN) {
            float over = best + .5f > x ? x + hw - best : best + 1 - (x - hw);
            if (over < .24f) { x += best + .5f > x ? -over - .01f : over + .01f; y += d; return; }
        }
        y = r - h - .001f;
        ceil = true;
        s.bump(this, best, r);
    }
    private void down(Sim s, float d, boolean was, float dx) {
        float ny = y + d, snap = was ? dx * 1.35f + .08f : 0, best = -1e9f, lean = 0;
        int kind = 0; Ent on = null;
        // slopes and hills count where the middle is
        int mid = (int) Math.floor(x);
        boolean curved = false; tilts = null; Gadget over = null;
        for (int r = (int) Math.floor(y + .7f); r >= (int) Math.floor(ny - snap - .01f); r--) {
            Tile t = s.tile(layer, mid, r);
            if (!t.slope) continue;
            float top = r + t.top(x - mid);
            if (y >= top - .75f && ny <= top + snap && top > best) { best = top; lean = t.lean(); kind = t.ordinal(); curved = true; }
        }
        for (Ent e : s.hills()) if (e.layer == layer) {
            float top = e.height(x);
            if (Float.isNaN(top)) continue;
            if (y >= top - .9f - Math.abs(dx) && ny <= top + snap && top > best) { best = top; lean = (e.height(x + .05f) - e.height(x - .05f)) / .1f; if (Float.isNaN(lean)) lean = 0; kind = Tile.GROUND.ordinal(); curved = true; tilts = e.type.equals("hill") ? null : e; over = e instanceof Gadget g && g.round() > 0 ? g : null; }
        }
        if (!curved) for (int c = (int) Math.floor(x - hw + .04f); c <= (int) Math.floor(x + hw - .04f); c++) for (int r = (int) Math.floor(y + .12f); r >= (int) Math.floor(ny - (was ? .1f : 0) - .001f) - 1; r--) {
            boolean one = s.tile(layer, c, r).oneway;
            if (!(s.solid(layer, c, r) || one && !drop)) continue;
            float top = r + 1;
            // on a slope the block next to it may stick out above the feet
            if (y >= top - (one ? .03f : was ? .32f : .1f) && ny <= top + (was ? .1f : 0) && top > best && !s.solid(layer, c, r + 1)) { best = top; lean = 0; kind = s.at(layer, c, r); }
            if (c == mid) break;
        }
        for (Ent e : s.floors()) if (e.layer == layer && !e.gone && e != this && e != carrier()) {
            float[] b = e.boxes(); if (b == null) { if (Math.abs(e.x - x) >= e.hw + hw * .7f) continue; b = new float[]{0, 0, 0, e.h}; }
            for (int i = 0; i < b.length; i += 4) { if (b.length > 4 || e.boxes() != null) if (x + hw * .7f <= e.x + b[i] || x - hw * .7f >= e.x + b[i + 2]) continue;
                float top = e.y + b[i + 3], before = e.py + b[i + 3];
                if (y >= Math.min(top, before) - .12f && ny <= top + (was ? .12f : 0) && top > best && (!drop || e.full())) { best = top; lean = 0; kind = Tile.HARD.ordinal(); on = e; } }
        }
        if (best > -1e8f && ny <= best + snap) { y = best; grounded = true; slope = lean; floor = kind; ride = on; rolls = curved ? over : null; } else y = ny;
    }
    protected Body carrier() { return null; }
}
