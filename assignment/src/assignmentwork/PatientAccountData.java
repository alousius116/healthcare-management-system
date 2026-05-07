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

public class PatientAccountData {
    private PatientAccountData() {}

    private static final Path FILE = Paths.get("assignment/data/patient_accounts.txt");
    private static final String HEADER = "patient_id,username";

    private static Map<String,String> usernameToId;

    public static synchronized String getIdByUsername(String username) {
        if (username == null) return null;
        ensureLoaded();
        return usernameToId.get(username.toLowerCase());
    }

    private static synchronized void ensureLoaded() {
        if (usernameToId != null) return;
        usernameToId = new HashMap<>();
        try {
            TxtTable.ensure(FILE, HEADER);
            for (String line : TxtTable.readBody(FILE)) {
                if (line == null || line.isBlank()) continue;
                String[] p = split(line, 2);
                if (p == null) continue;
                String id   = u(p[0]);
                String user = u(p[1]).toLowerCase();
                if (!id.isEmpty() && !user.isEmpty()) usernameToId.put(user, id);
            }
        } catch (IOException ignore) {}
    }

    // optional helper to upsert a mapping
    public static synchronized void putMapping(String patientId, String username) throws IOException {
        ensureLoaded();
        if (patientId == null || patientId.isBlank() || username == null || username.isBlank()) return;
        usernameToId.put(username.toLowerCase(), patientId);
        // write all mappings back atomically
        List<String> body = new ArrayList<>();
        for (Map.Entry<String,String> e : usernameToId.entrySet()) {
            body.add(esc(e.getValue()) + "," + esc(e.getKey()));
        }
        TxtTable.overwrite(FILE, HEADER, body);
    }

    // --- tiny TXT helpers ---
    private static String u(String s){ return s == null ? "" : s.trim(); }
    private static String esc(String s){
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"","\"\"") + "\"";
        return s;
    }
    private static String[] split(String line, int expected){
        List<String> out = new ArrayList<>(expected);
        StringBuilder cur = new StringBuilder();
        boolean inQ=false;
        for (int i=0;i<line.length();i++){
            char ch = line.charAt(i);
            if (inQ){
                if (ch=='"' && i+1<line.length() && line.charAt(i+1)=='"'){ cur.append('"'); i++; }
                else if (ch=='"'){ inQ=false; }
                else cur.append(ch);
            } else {
                if (ch==','){ out.add(cur.toString()); cur.setLength(0); }
                else if (ch=='"'){ inQ=true; }
                else cur.append(ch);
            }
        }
        out.add(cur.toString());
        if (out.size()!=expected) return null;
        return out.toArray(new String[0]);
    }
}
