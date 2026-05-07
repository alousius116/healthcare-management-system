/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author ASUS
 */
public class RegistrationData {
      public static final List<Registration> registrations = new ArrayList<>();

    private static final String CSV_PATH = "data/registrations.txt";
    private static final String HEADER   = "name,programId,email,phone";

    /** Load registrations.txt into memory (replaces the in-memory list). */
    public static synchronized void loadFromCsv() throws IOException {
        CsvUtil.ensureFileWithHeader(CSV_PATH, HEADER);
        registrations.clear();
        File f = new File(CSV_PATH);
        if (!f.exists()) {
            // create file with header on first run
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
                pw.println(HEADER);
            }
            return;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; } // skip header
                if (line.trim().isEmpty()) continue;

                String[] parts = splitCsv(line, 4);
                if (parts == null) continue;

                String name      = parts[0];
                String programId = parts[1];
                String email     = parts[2];
                String phone     = parts[3];

                // Use your existing constructor (name, program, email, phone)
                Registration r = new Registration(name, programId, email, phone);

                // avoid duplicate (email+program)
                if (findByEmailProgram(email, programId) == null) {
                    registrations.add(r);
                }
            }
        }
    }

    /** Save in-memory registrations to the CSV file (overwrite). */
    public static synchronized void saveToCsv() throws IOException {
        CsvUtil.ensureFileWithHeader(CSV_PATH, HEADER);
        File f = new File(CSV_PATH);
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f, false), StandardCharsets.UTF_8))) {
            pw.println(HEADER);
            for (Registration r : registrations) {
                String line = String.join(",",
                    csv(r.getName()),
                    csv(getProgramValue(r)),
                    csv(r.getEmail()),
                    csv(r.getPhone())
                );
                pw.println(line);
            }
        }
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

    // ---------- Helpers ----------

    /** Support either getProgramId() or getProgram() without forcing you to rename your model. */
    private static String getProgramValue(Registration r) {
        try {
            // Prefer getProgramId() if present
            try {
                return (String) r.getClass().getMethod("getProgramId").invoke(r);
            } catch (NoSuchMethodException ignore) {
                // fallback to getProgram()
                return (String) r.getClass().getMethod("getProgram").invoke(r);
            }
        } catch (Exception reflectionProblem) {
            // Last resort: try to read a 'program' field via toString or return empty
            try {
                return (String) r.getClass().getDeclaredField("program").get(r);
            } catch (Exception ignoreToo) {
                return "";
            }
        }
    }

    /** Escape CSV value (wrap in quotes if needed, double any internal quotes). */
    private static String csv(String s) {
        if (s == null) return "";
        boolean needsQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        if (!needsQuotes) return s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    /** Split CSV line into exactly expected parts (simple, header-matching splitter). */
    private static String[] splitCsv(String line, int expectedParts) {
        if (line == null) return null;
        List<String> out = new ArrayList<>(expectedParts);
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    // double quote inside quoted field
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++;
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
                    out.add(cur.toString());
                    cur.setLength(0);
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
