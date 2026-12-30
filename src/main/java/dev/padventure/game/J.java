package dev.padventure.game;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** JSON, just enough: maps, lists, strings, numbers, booleans. */
public final class J {
    private final String s;
    private int i;
    private J(String s) { this.s = s; }

    public static Object read(String s) { J j = new J(s); Object o = j.value(0); j.skip(); if (j.i < s.length()) throw j.bad("something after the end"); return o; }
    @SuppressWarnings("unchecked") public static Map<String, Object> map(Object o) { return o instanceof Map ? (Map<String, Object>) o : new LinkedHashMap<>(); }
    @SuppressWarnings("unchecked") public static List<Object> list(Object o) { return o instanceof List ? (List<Object>) o : new ArrayList<>(); }
    public static String str(Object o, String d) { return o == null ? d : o instanceof Double n && n == Math.rint(n) ? String.valueOf(n.longValue()) : String.valueOf(o); }
    public static double num(Object o, double d) { if (o instanceof Number n) return n.doubleValue(); try { return o == null ? d : Double.parseDouble(o.toString()); } catch (NumberFormatException e) { return d; } }
    public static int whole(Object o, int d) { return (int) num(o, d); }
    public static boolean yes(Object o, boolean d) { return o instanceof Boolean b ? b : d; }

    private IllegalArgumentException bad(String w) { return new IllegalArgumentException("Bad JSON at " + i + ": " + w); }
    private void skip() { while (i < s.length() && s.charAt(i) <= ' ') i++; }
    private char next() { skip(); if (i >= s.length()) throw bad("it stops"); return s.charAt(i); }
    private Object value(int deep) {
        if (deep > 60) throw bad("too deep");
        char c = next();
        if (c == '{') {
            Map<String, Object> m = new LinkedHashMap<>();
            i++;
            if (next() == '}') { i++; return m; }
            while (true) {
                if (next() != '"') throw bad("a name goes here");
                String k = string();
                if (next() != ':') throw bad("no :");
                i++;
                m.put(k, value(deep + 1));
                char d = next(); i++;
                if (d == '}') return m;
                if (d != ',') throw bad("no ,");
            }
        }
        if (c == '[') {
            List<Object> l = new ArrayList<>();
            i++;
            if (next() == ']') { i++; return l; }
            while (true) { l.add(value(deep + 1)); char d = next(); i++; if (d == ']') return l; if (d != ',') throw bad("no ,"); }
        }
        if (c == '"') return string();
        int a = i;
        while (i < s.length() && ",]}: \n\r\t".indexOf(s.charAt(i)) < 0) i++;
        String w = s.substring(a, i);
        switch (w) { case "true": return true; case "false": return false; case "null": return null; default: }
        try { return Double.parseDouble(w); } catch (NumberFormatException e) { throw bad(w); }
    }
    private String string() {
        StringBuilder b = new StringBuilder();
        for (i++; ; i++) {
            if (i >= s.length()) throw bad("a string never ends");
            char c = s.charAt(i);
            if (c == '"') { i++; return b.toString(); }
            if (c != '\\') { b.append(c); continue; }
            if (++i >= s.length()) throw bad("a string never ends");
            c = s.charAt(i);
            switch (c) {
                case 'n' -> b.append('\n'); case 't' -> b.append('\t'); case 'r' -> b.append('\r'); case 'b' -> b.append('\b'); case 'f' -> b.append('\f');
                case 'u' -> { if (i + 4 >= s.length()) throw bad("a string never ends"); b.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16)); i += 4; }
                default -> b.append(c);
            }
        }
    }

    public static String write(Object o) { StringBuilder b = new StringBuilder(); write(o, b, 0); return b.append('\n').toString(); }
    private static boolean flat(Object o) { return !(o instanceof Map || o instanceof List); }
    private static void write(Object o, StringBuilder b, int in) {
        if (o == null) b.append("null");
        else if (o instanceof Map<?, ?> m) {
            boolean one = m.values().stream().allMatch(v -> flat(v) || v instanceof Map<?, ?> x && x.values().stream().allMatch(J::flat)) && m.size() < 9;
            b.append('{'); int n = 0;
            for (var e : m.entrySet()) { if (n++ > 0) b.append(','); line(b, one, in + 1); text(e.getKey().toString(), b); b.append(": "); write(e.getValue(), b, in + 1); }
            if (n > 0) line(b, one, in); b.append('}');
        } else if (o instanceof List<?> l) {
            boolean one = l.stream().allMatch(J::flat);
            b.append('['); int n = 0;
            for (Object v : l) { if (n++ > 0) b.append(','); line(b, one, in + 1); write(v, b, in + 1); }
            if (n > 0) line(b, one, in); b.append(']');
        } else if (o instanceof Number n) { double d = n.doubleValue(); if (d == Math.rint(d) && Math.abs(d) < 1e15) b.append((long) d); else b.append(Math.round(d * 1000) / 1000.0); }
        else if (o instanceof Boolean) b.append(o);
        else text(o.toString(), b);
    }
    private static void line(StringBuilder b, boolean one, int in) { if (one) b.append(' '); else b.append('\n').append(" ".repeat(in)); }
    private static void text(String t, StringBuilder b) {
        b.append('"');
        for (char c : t.toCharArray()) switch (c) { case '"' -> b.append("\\\""); case '\\' -> b.append("\\\\"); case '\n' -> b.append("\\n"); default -> { if (c < ' ') b.append(String.format("\\u%04x", (int) c)); else b.append(c); } }
        b.append('"');
    }
}
