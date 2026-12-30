package dev.padventure.wii;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Goes through the files of a game and of the mods for it, and knows which is which. A mod's files go before the game's own. */
public final class Find implements AutoCloseable {
    public enum Kind { LEVEL, TILES, OBJECT, MUSIC, MAP, DATA }
    private final Map<Kind, Map<String, Path>> all = new HashMap<>();
    private final List<FileSystem> open = new ArrayList<>();
    /** where the game itself is, if it was in there */
    public Path game;
    /** what the mod calls itself */
    public String name = "";
    private final Map<Path, Kind> told = new HashMap<>();
    private static final long BIG = 1 << 27;

    public Find(List<Path> from) throws IOException {
        for (Kind k : Kind.values()) all.put(k, new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
        List<Path> roots = new ArrayList<>();
        for (Path p : from) {
            String n = String.valueOf(p.getFileName()).toLowerCase();
            if (Files.isRegularFile(p) && n.endsWith(".zip")) { FileSystem f = FileSystems.newFileSystem(p, (ClassLoader) null); open.add(f); for (Path r : f.getRootDirectories()) roots.add(r); }
            else if (n.matches(".*\\.(iso|wbfs|rvz|gcz|wia|ciso)")) throw new IOException("That's a whole disc. Dolphin can take the files out of it: right-click the game, Properties, Filesystem, and extract \"Stage\", \"Object\" and \"Sound\"");
            else if (n.matches(".*\\.(7z|rar)")) throw new IOException("Unpack that first, then drop the folder that comes out of it");
            else roots.add(p);
        }
        List<Path> files = new ArrayList<>();
        for (Path r : roots) {
            if (Files.isRegularFile(r)) { files.add(r); Path d = r.toAbsolutePath().getParent(); for (int i = 0; i < 3 && d != null; i++, d = d.getParent()) for (String s : new String[]{"Texture", "Tilesets", "Stage/Texture", "Object", "SpriteTex", "BGs", "Sound", "Music"}) if (Files.isDirectory(d.resolve(s))) walk(d.resolve(s), files); }
            else { walk(r, files); Path d = r.toAbsolutePath().getParent(); if (d != null && String.valueOf(r.getFileName()).matches("(?i)stages?")) for (String s : new String[]{"Tilesets", "Texture", "Object", "SpriteTex", "BGs", "Sound", "Music", "Maps", "NewerRes"}) if (Files.isDirectory(d.resolve(s))) walk(d.resolve(s), files); }
        }
        for (Path f : files) if (f.toString().toLowerCase().endsWith(".xml") && Files.size(f) < 1 << 20) patch(f, files);
        // the game's own folder has both of these in it
        Map<Path, Boolean> disc = new HashMap<>();
        List<Path> own = new ArrayList<>(), mods = new ArrayList<>();
        for (Path f : files) (inside(f, disc) ? own : mods).add(f);
        for (Path f : own) add(f, true); for (Path f : mods) add(f, false);
    }
    private boolean inside(Path f, Map<Path, Boolean> disc) { for (Path d = f.getParent(); d != null; d = d.getParent()) if (disc.computeIfAbsent(d, q -> Files.isDirectory(q.resolve("Stage").resolve("Texture")) && Files.isDirectory(q.resolve("Object")) && Files.exists(q.resolve("Stage/01-01.arc")))) { if (f.getFileSystem() == FileSystems.getDefault()) game = d; return true; } return false; }
    private static void walk(Path r, List<Path> files) throws IOException { try (Stream<Path> s = Files.walk(r, 12)) { for (Path q : (Iterable<Path>) s.limit(100000)::iterator) if (Files.isRegularFile(q) && !files.contains(q) || false) { files.add(q); if (files.size() > 60000) return; } } catch (java.io.UncheckedIOException e) { throw e.getCause(); } }
    private static final Pattern FOLDER = Pattern.compile("<folder\\s([^>]*)>"), GAME = Pattern.compile("<option\\s+name=\"([^\"]+)\""), ROOT = Pattern.compile("<wiidisc[^>]*root=\"([^\"]*)\""), SECTION = Pattern.compile("<section\\s+name=\"([^\"]+)\"");
    private static String attr(String s, String n) { Matcher m = Pattern.compile("\\b" + n + "=\"([^\"]*)\"").matcher(s); return m.find() ? m.group(1) : ""; }
    /** the file that says which of a mod's folders stands for which of the game's */
    private void patch(Path f, List<Path> files) throws IOException {
        String s = new String(Files.readAllBytes(f), StandardCharsets.UTF_8); if (!s.contains("<wiidisc")) return;
        Matcher m = SECTION.matcher(s); if (m.find() && name.isEmpty()) name = m.group(1);
        m = ROOT.matcher(s); String root = m.find() ? m.group(1).replaceAll("^/+|/+$", "") : ""; m = FOLDER.matcher(s);
        while (m.find()) { String ext = attr(m.group(1), "external").replaceAll("^/+|/+$", ""), disc = attr(m.group(1), "disc").toLowerCase(); Kind k = disc.startsWith("/stage/texture") ? Kind.TILES : disc.startsWith("/stage") ? Kind.LEVEL : disc.startsWith("/object") ? Kind.OBJECT : disc.startsWith("/sound") ? Kind.MUSIC : disc.startsWith("/maps") ? Kind.MAP : disc.startsWith("/newerres") ? Kind.DATA : null; if (k == null || ext.contains("{")) continue;
            for (Path d = f.getParent(); d != null; d = d.getParent()) for (String t : new String[]{ext, root + "/" + ext}) { Path q = d.resolve(t.replaceAll("^/+", "")); if (Files.isDirectory(q)) told.putIfAbsent(q, k); } }
    }
    private void add(Path f, boolean disc) throws IOException {
        String n = f.getFileName().toString(), l = n.toLowerCase(); if (Files.size(f) > BIG || l.startsWith("._")) return; Kind k = null; for (Path d = f.getParent(); d != null && k == null; d = d.getParent()) k = told.get(d);
        if (l.matches(".*\\.(brstm|er)")) { put(Kind.MUSIC, n.replaceAll("\\.[^.]*$", ""), f); return; } if (l.matches(".*\\.kpbin")) { put(Kind.MAP, n, f); return; }
        String b = n.replaceAll("(?i)\\.arc(\\.(lz|lh))?$", "");
        if (b.equals(n)) { if (l.endsWith(".bin") || l.endsWith(".bin.lz") || l.endsWith(".bin.lh") || l.endsWith(".brres")) { String p = f.toString().replace('\\', '/').toLowerCase(); if (k == Kind.MAP || p.contains("/maps/")) { String q = p.substring(Math.max(0, p.lastIndexOf("/maps/") + 6)); put(Kind.MAP, q, f); } else if (k == Kind.DATA || p.contains("res/")) put(Kind.DATA, n, f); } return; }
        if (k == null || k == Kind.LEVEL) { if (n.matches("Pa[0-3]_.*")) k = Kind.TILES; else if (l.matches("bg[ab]_[0-9a-f]{4}.*")) k = Kind.OBJECT; else if (k == null) for (Path d = f.getParent(); d != null && k == null; d = d.getParent()) { String q = d.getFileName() == null ? "" : d.getFileName().toString().toLowerCase(); k = q.matches("textures?|tilesets?") ? Kind.TILES : q.matches("objects?|spritetex|sprites|bgs?|models") ? Kind.OBJECT : q.matches("layouts?|font|message|replay|env|effect|us|eu|jp|ko") ? Kind.DATA : q.matches("stages?|levels?") ? Kind.LEVEL : null; } }
        put(k == null ? disc ? Kind.DATA : Kind.LEVEL : k, b, f);
    }
    private void put(Kind k, String n, Path f) { all.get(k).put(n, f); }
    public Map<String, Path> all(Kind k) { return all.get(k); }
    public boolean has(Kind k, String n) { return all.get(k).containsKey(n); }
    public byte[] get(Kind k, String n) { Path p = all.get(k).get(n); try { return p == null ? null : Files.readAllBytes(p); } catch (IOException e) { return null; } }
    @Override public void close() { for (FileSystem f : open) try { f.close(); } catch (IOException e) { /* it was only read */ } }

    /** Puts the files an adventure needs into one file next to it. */
    public static final class Packer { final Map<String, byte[]> in = new LinkedHashMap<>(); private final Find f; public Packer(Find f) { this.f = f; }
        public boolean want(Kind k, String n) { String e = path(k, n); if (in.containsKey(e)) return true; byte[] b = f.get(k, n); if (b == null) return false; in.put(e, b); return true; }
        public byte[] get(Kind k, String n) { return want(k, n) ? in.get(path(k, n)) : null; }
        public void add(Kind k, String n, byte[] b) { in.put(path(k, n), b); }
        public int count(Kind k) { String s = k.name().toLowerCase() + "/"; int n = 0; for (String e : in.keySet()) if (e.startsWith(s)) n++; return n; }
        public boolean empty() { return in.isEmpty(); }
        public void write(Path to) throws IOException { Files.createDirectories(to.getParent()); try (java.util.zip.ZipOutputStream z = new java.util.zip.ZipOutputStream(Files.newOutputStream(to))) { z.setLevel(1); for (var e : in.entrySet()) { z.putNextEntry(new java.util.zip.ZipEntry(e.getKey())); z.write(e.getValue()); z.closeEntry(); } } }
    }
    static String path(Kind k, String n) { return k.name().toLowerCase() + "/" + n.toLowerCase(); }
}
