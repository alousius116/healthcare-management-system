/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;


/**
 *
 * @author ASUS
 */
import assignmentwork.TxtTable;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RegistrationData {
    public static final List<Registration> registrations = new ArrayList<>();

    private static final Path FILE = Paths.get("assignment/data/registrations.txt");
    private static final String HEADER = "name,programId,email,phone";

    /** Load registrations.txt into memory (replaces the in-memory list). */
    public static synchronized void loadFromTxt() throws IOException {
        registrations.clear();
        TxtTable.ensure(FILE, HEADER);
        for (String line : TxtTable.readBody(FILE)) {
            if (line == null || line.trim().isEmpty()) continue;

            String[] parts = split(line, 4);
            if (parts == null) continue;

            String name      = parts[0];
            String programId = parts[1];
            String email     = parts[2];
            String phone     = parts[3];

            Registration r = new Registration(name, programId, email, phone);

            // avoid duplicate (email+program)
            if (findByEmailProgram(email, programId) == null) {
                registrations.add(r);
            }
        }
    }

    /** Save in-memory registrations to the TXT file (atomic overwrite). */
    public static synchronized void saveToTxt() throws IOException {
        List<String> body = new ArrayList<>();
        for (Registration r : registrations) {
            String line = String.join(",",
                esc(r.getName()),
                esc(getProgramValue(r)),
                esc(r.getEmail()),
                esc(r.getPhone())
            );
            body.add(line);
        }
        TxtTable.overwrite(FILE, HEADER, body);
    }

    /** Add a registration if not duplicate (email + program). Returns true if added. */
    public static synchronized boolean add(Registration r) {
        if (r == null) return false;
        String program = getProgramValue(r);
        if (findByEmailProgram(r.getEmail(), program) != null) return false;
        registrations.add(r);
        return true;
    }

    /** Read-only view of all registrations. */
    public static synchronized List<Registration> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(registrations));
    }

    /** Find a registration by (email + program). */
    public static synchronized Registration findByEmailProgram(String email, String programId) {
        if (email == null || programId == null) return null;
        for (Registration r : registrations) {
            if (r == null) continue;
            String p = getProgramValue(r);
            if (email.equalsIgnoreCase(r.getEmail()) && programId.equalsIgnoreCase(p)) {
                return r;
            }
        }
        return null;
    }

    // ---------- Helpers (TXT-safe split/escape) ----------

    /** Prefer getProgramId(); fallback to getProgram() if it exists. */
    private static String getProgramValue(Registration r) {
        try {
            try {
                return (String) r.getClass().getMethod("getProgramId").invoke(r);
            } catch (NoSuchMethodException ignore) {
                return (String) r.getClass().getMethod("getProgram").invoke(r);
            }
        } catch (Exception reflectionProblem) {
            try {
                return String.valueOf(r.getClass().getDeclaredField("program").get(r));
            } catch (Exception ignoreToo) {
                return "";
            }
        }
    }

    /** Escape value for comma-separated TXT rows. */
    private static String esc(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    /** Quote-aware split; returns null if part count != expected. */
    private static String[] split(String line, int expectedParts) {
        List<String> out = new ArrayList<>(expectedParts);
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"'); i++; // escaped quote
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    out.add(cur.toString()); cur.setLength(0);
                } else {
                    cur.append(ch);
                }
            }
        }
        out.add(cur.toString());

        if (out.size() != expectedParts) return null;
        return out.toArray(new String[0]);
    }
}
