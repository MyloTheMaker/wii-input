package dev.padventure.wii;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** The files that belong to an adventure that was brought in: its own pictures, models and music, just as they were. */
public final class Pack implements AutoCloseable {
    public final Path at; private final ZipFile z;
    private final Map<String, Map<String, byte[]>> open = new HashMap<>();
    public Pack(Path p) throws IOException { at = p; z = new ZipFile(p.toFile()); }
    public boolean has(Find.Kind k, String n) { return z.getEntry(Find.path(k, n)) != null; }
    public synchronized byte[] get(Find.Kind k, String n) { try { ZipEntry e = z.getEntry(Find.path(k, n)); if (e == null) return null; try (var in = z.getInputStream(e)) { return in.readAllBytes(); } } catch (IOException | IllegalStateException e) { return null; } }
    public java.util.List<String> names(Find.Kind k) { String p = k.name().toLowerCase() + "/"; return z.stream().map(ZipEntry::getName).filter(n -> n.startsWith(p)).map(n -> n.substring(p.length())).toList(); }
    /** the files inside one of its archives */
    public Map<String, byte[]> arc(Find.Kind k, String n) { byte[] b = get(k, n); if (b == null) return Map.of(); try { return Arc.open(b); } catch (IOException | RuntimeException e) { return Map.of(); } }
    @Override public void close() { try { z.close(); } catch (IOException e) { /* nothing was written */ } }
}
