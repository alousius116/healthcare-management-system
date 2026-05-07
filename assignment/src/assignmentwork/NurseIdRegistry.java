/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;


/**
 *
 * @author ASUS
 */
// NurseIdRegistry.java
// NurseIdRegistry.java
import assignmentwork.TxtTable;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NurseIdRegistry {
    private static final Path FILE = Paths.get("assignment/data/nurse_ids.txt");
    private static final String HEADER = "username,nurseId";

    private static Map<String, String> cache = null;

    private static synchronized void load() throws IOException {
        if (cache != null) return;
        cache = new LinkedHashMap<>();
        TxtTable.ensure(FILE, HEADER);

        for (String line : TxtTable.readBody(FILE)) {
            String raw = line == null ? "" : line.trim();
            if (raw.isEmpty() || raw.startsWith("#")) continue;
            String[] p = split(raw, 2);
            if (p == null) continue;
            String user = key(p[0]);
            String id   = u(p[1]);
            if (!user.isEmpty() && !id.isEmpty()) cache.put(user, id);
        }
    }

    public static synchronized String getIdByUsername(String username) {
        try { load(); } catch (IOException e) { e.printStackTrace(); }
        return cache == null ? null : cache.get(key(username));
    }

    public static synchronized String getOrCreateIdByUsername(String username) {
        try { load(); } catch (IOException e) { e.printStackTrace(); }
        String k = key(username);
        if (k.isEmpty()) return null;

        String id = cache.get(k);
        if (id != null && !id.isBlank()) return id;

        int max = 0;
        for (String v : cache.values()) {
            if (v != null && v.matches("N\\d+")) {
                try { max = Math.max(max, Integer.parseInt(v.substring(1))); }
                catch (Exception ignore) {}
            }
        }
        String newId = String.format("N%03d", max + 1);

        try {
            TxtTable.append(FILE, HEADER, esc(k) + "," + esc(newId));
        } catch (IOException e) { e.printStackTrace(); }

        cache.put(k, newId);
        return newId;
    }

    public static synchronized void clearCache() { cache = null; }

    // ---- helpers ----
    private static String key(String s) { return s == null ? "" : s.trim(); }
    private static String u(String s){ return s == null ? "" : s.trim(); }

    private static String esc(String s){
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"","\"\"") + "\"";
        return s;
    }

    /** Minimal CSV splitter with quotes support; returns null if column count mismatches. */
    private static String[] split(String line, int expected){
        List<String> out = new ArrayList<>(expected);
        StringBuilder cur = new StringBuilder();
        boolean inQ = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQ) {
                if (ch == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                else if (ch == '"') { inQ = false; }
                else cur.append(ch);
            } else {
                if (ch == ',') { out.add(cur.toString()); cur.setLength(0); }
                else if (ch == '"') { inQ = true; }
                else cur.append(ch);
            }
        }
        out.add(cur.toString());
        if (out.size() != expected) return null;
        return out.toArray(new String[0]);
    }
}
