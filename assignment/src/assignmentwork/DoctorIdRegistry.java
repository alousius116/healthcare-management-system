/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.util.*;

/**
 *
 * @author ASUS
 */
import assignmentwork.TxtTable;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DoctorIdRegistry {
    private static final Path FILE = Paths.get("assignment/data/doctor_ids.txt");
    private static final String HEADER = "username,doctorId";

    private static Map<String,String> cache = null;

    private static synchronized void load() throws IOException {
        if (cache != null) return;
        cache = new LinkedHashMap<>();
        TxtTable.ensure(FILE, HEADER);
        for (String line : TxtTable.readBody(FILE)) {
            String raw = line == null ? "" : line.trim();
            if (raw.isEmpty() || raw.startsWith("#")) continue;
            String[] p = split(raw, 2);
            if (p == null) continue;
            String user = u(p[0]);
            String id   = u(p[1]);
            if (!user.isEmpty() && !id.isEmpty()) cache.put(user, id);
        }
    }

    public static synchronized String getIdByUsername(String u) {
        try { load(); } catch (IOException e) { e.printStackTrace(); }
        return cache == null ? null : cache.get(u);
    }

    public static synchronized String getOrCreateIdByUsername(String u) {
        try { load(); } catch (IOException e) { e.printStackTrace(); }
        if (u == null || u.isBlank()) return null;

        String id = cache.get(u);
        if (id != null && !id.isBlank()) return id;

        int max = 0;
        for (String v : cache.values()) {
            if (v.matches("D\\d+")) {
                try { max = Math.max(max, Integer.parseInt(v.substring(1))); } catch (Exception ignore) {}
            }
        }
        String newId = String.format("D%03d", max + 1);

        try { TxtTable.append(FILE, HEADER, esc(u) + "," + esc(newId)); }
        catch (IOException e) { e.printStackTrace(); }

        cache.put(u, newId);
        return newId;
    }

    public static synchronized void clearCache() { cache = null; }

    // --- tiny helpers ---
    private static String u(String s){ return s == null ? "" : s.trim(); }
    private static String esc(String s){
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"","\"\"") + "\"";
        return s;
    }
    private static String[] split(String line, int expected){
        java.util.List<String> out = new java.util.ArrayList<>(expected);
        StringBuilder cur = new StringBuilder();
        boolean q=false;
        for (int i=0;i<line.length();i++){
            char ch=line.charAt(i);
            if (q){
                if (ch=='"' && i+1<line.length() && line.charAt(i+1)=='"'){ cur.append('"'); i++; }
                else if (ch=='"'){ q=false; }
                else cur.append(ch);
            } else {
                if (ch==','){ out.add(cur.toString()); cur.setLength(0); }
                else if (ch=='"'){ q=true; }
                else cur.append(ch);
            }
        }
        out.add(cur.toString());
        if (out.size()!=expected) return null;
        return out.toArray(new String[0]);
    }
}
