package dev.padventure.client;

import dev.padventure.Padventure;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.lwjgl.openal.AL10;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/** Plays through Minecraft's own sound device, but by itself: the game's sounds stand still while its world is paused, and ours shouldn't. */
final class Sounds {
    private record Pcm(short[] s, int channels, int rate, int loop) {}
    private final Map<String, Pcm> ready = new ConcurrentHashMap<>(); private final Map<String, Integer> buffers = new HashMap<>(); private final Map<String, Boolean> asked = new ConcurrentHashMap<>(); private final Map<String, Long> played = new HashMap<>();
    private final java.util.List<String> own = new java.util.ArrayList<>();
    private final int[] src = new int[16]; private int next, tune; private boolean made, dead; private String want = "", now = ""; private float level, music = .6f, fx = .8f;
    private final ExecutorService io = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "Padventure sounds"); t.setDaemon(true); return t; });

    void volume(float m, float s) { music = m; fx = s; }
    private boolean up() {
        if (dead) return false;
        try {
            // the device changes when somebody picks other speakers: everything has to be made again
            if (made && !AL10.alIsSource(tune)) { made = false; buffers.clear(); now = ""; }
            if (!made) { AL10.alGetError(); for (int i = 0; i < src.length; i++) src[i] = source(); tune = source(); made = true; if (AL10.alGetError() != 0) throw new IllegalStateException("no free sources"); io.execute(() -> { for (String n : names()) load("fx/" + n); }); }
            return true;
        } catch (Throwable e) { dead = true; Padventure.LOG.warn("No sound: {}", e.toString()); return false; }
    }
    private static int source() { int s = AL10.alGenSources(); AL10.alSourcei(s, AL10.AL_SOURCE_RELATIVE, AL10.AL_TRUE); AL10.alSource3f(s, AL10.AL_POSITION, 0, 0, 0); AL10.alSourcef(s, AL10.AL_ROLLOFF_FACTOR, 0); return s; }
    private static String[] names() { try (InputStream in = Sounds.class.getResourceAsStream("/assets/padventure/sound/list.txt")) { return new String(in.readAllBytes()).split("\n"); } catch (Exception e) { return new String[0]; } }
    private void load(String n) {
        if (asked.putIfAbsent(n, true) != null) return;
        if (n.startsWith("music/own:")) { String[] q = n.split(":", 3); dev.padventure.view.Art a = dev.padventure.view.Art.now; if (a == null || q.length < 3) return; try { dev.padventure.wii.Brstm b = a.song(q[2]); if (b != null) ready.put(n, new Pcm(b.pcm, b.channels, b.rate, b.loop)); } catch (RuntimeException | OutOfMemoryError e) { Padventure.LOG.warn("Can't read the music {}: {}", q[2], e.toString()); } return; }
        ByteBuffer raw = null; ShortBuffer pcm = null;
        try (InputStream in = Sounds.class.getResourceAsStream("/assets/padventure/sound/" + n + ".ogg"); MemoryStack st = MemoryStack.stackPush()) {
            if (in == null) return;
            byte[] b = in.readAllBytes(); raw = MemoryUtil.memAlloc(b.length); raw.put(b).flip(); IntBuffer ch = st.mallocInt(1);
            // into our own memory: who has to free what stb hands out isn't the same everywhere
            long v = STBVorbis.stb_vorbis_open_memory(raw, ch, null); if (v == 0) return;
            try (STBVorbisInfo f = STBVorbisInfo.malloc()) {
                STBVorbis.stb_vorbis_get_info(v, f); int c = f.channels(); pcm = MemoryUtil.memAllocShort(STBVorbis.stb_vorbis_stream_length_in_samples(v) * c);
                int got = STBVorbis.stb_vorbis_get_samples_short_interleaved(v, c, pcm), all = got;
                while (got > 0 && all * c < pcm.capacity()) { pcm.position(all * c); got = STBVorbis.stb_vorbis_get_samples_short_interleaved(v, c, pcm); all += got; }
                pcm.position(0).limit(all * c); short[] s = new short[all * c]; pcm.get(s); pcm.clear(); ready.put(n, new Pcm(s, c, f.sample_rate(), -1));
            } finally { STBVorbis.stb_vorbis_close(v); }
        } catch (Exception e) { Padventure.LOG.warn("Can't read the sound {}: {}", n, e.toString()); } finally { if (raw != null) MemoryUtil.memFree(raw); if (pcm != null) MemoryUtil.memFree(pcm); }
    }
    private int buffer(String n) {
        Integer b = buffers.get(n); if (b != null) return b;
        Pcm p = ready.get(n); if (p == null) { if (!asked.containsKey(n)) io.execute(() -> load(n)); return 0; }
        ShortBuffer s = MemoryUtil.memAllocShort(p.s.length); s.put(p.s).flip(); int i = AL10.alGenBuffers(); AL10.alBufferData(i, p.channels == 2 ? AL10.AL_FORMAT_STEREO16 : AL10.AL_FORMAT_MONO16, s, p.rate); MemoryUtil.memFree(s); buffers.put(n, i);
        if (n.startsWith("music/own:")) {
            // these are long: only the last few stay, and they start over from the middle
            ready.remove(n); asked.remove(n); int all = p.s.length / Math.max(1, p.channels); if (p.loop > 0 && p.loop < all - 1000 && AL10.alIsExtensionPresent("AL_SOFT_loop_points")) { org.lwjgl.openal.AL11.alBufferiv(i, 0x2015, new int[]{p.loop, all}); AL10.alGetError(); }
            own.add(n); while (own.size() > 3) { String o = own.remove(0); if (o.equals(n) || ("music/" + now).equals(o) || ("music/" + want).equals(o)) { own.add(o); if (own.size() <= 4) break; continue; } Integer b2 = buffers.remove(o); if (b2 != null) { AL10.alDeleteBuffers(b2); AL10.alGetError(); } }
        }
        return i;
    }
    void play(String n, float v, float pitch) {
        if (fx <= 0 || !up()) return;
        long t = System.nanoTime(); if (t - played.getOrDefault(n, 0L) < 28_000_000L) return; played.put(n, t);
        int b = buffer("fx/" + n); if (b == 0) return;
        int s = 0; for (int i = 0; i < src.length && s == 0; i++) { int q = src[(next + i) % src.length]; if (AL10.alGetSourcei(q, AL10.AL_SOURCE_STATE) != AL10.AL_PLAYING) s = q; } if (s == 0) s = src[next]; next = (next + 1) % src.length;
        AL10.alSourceStop(s); AL10.alSourcei(s, AL10.AL_BUFFER, b); AL10.alSourcef(s, AL10.AL_GAIN, v * fx); AL10.alSourcef(s, AL10.AL_PITCH, Math.max(.4f, Math.min(2.4f, pitch))); AL10.alSourcePlay(s);
    }
    void music(String n) { want = n; }
    /** every picture: fades from one tune to the next */
    void frame(float dt) {
        if (want.isEmpty() && now.isEmpty() || !up()) return;
        if (!want.equals(now)) { level -= dt * 3; if (level <= 0 || now.isEmpty()) { AL10.alSourceStop(tune); now = ""; level = 0; if (!want.isEmpty()) { int b = buffer("music/" + want); if (b != 0) { AL10.alSourcei(tune, AL10.AL_BUFFER, b); AL10.alSourcei(tune, AL10.AL_LOOPING, want.equals("win") ? AL10.AL_FALSE : AL10.AL_TRUE); AL10.alSourcef(tune, AL10.AL_GAIN, 0); AL10.alSourcePlay(tune); now = want; } } } }
        else level = Math.min(1, level + dt * 4);
        if (!now.isEmpty()) AL10.alSourcef(tune, AL10.AL_GAIN, level * music * .55f);
    }
    void stop() { want = ""; if (!made || dead) return; try { AL10.alSourceStop(tune); for (int s : src) AL10.alSourceStop(s); } catch (Throwable e) { /* the device is gone already */ } now = ""; level = 0; }
}
