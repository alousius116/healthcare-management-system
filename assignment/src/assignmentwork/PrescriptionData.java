/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.logging.Logger;

public final class PrescriptionData {
    private static final Logger logger = Logger.getLogger(PrescriptionData.class.getName());

    // Master file used by your screens
    private static final Path FILE = Paths.get("assignment/data/prescriptions.txt");

    // The standard 13-col header you pasted
    private static final String[] EXPECTED_HEADER = new String[]{
        "prescription_id","patient_id","patient_name","doctor_id","doctor_name",
        "date","status","med_id","medicine_name","qty","dosage","route","note"
    };

    // What we actually loaded (we always write this back)
    private static String[] HEADER_CURRENT = EXPECTED_HEADER.clone();

    // Column indices (resolved per the on-disk header)
    private static int iPrescId, iPid, iPname, iDid, iDname, iDate, iStatus, iMedId, iMedName, iQty, iDos, iRoute, iNote;

    private static final List<Row> ALL = new ArrayList<>();

    // ---------- Row model ----------
    public static final class Row {
        final String[] cols;
        Row(String[] cols) { this.cols = cols; }

        String getDisplayPatient() {
            String name = val(cols, iPname);
            String id   = val(cols, iPid);
            return (name.isEmpty() ? id : name);
        }
        String getMedicine() { return val(cols, iMedName); }
        String getDosage()   { return val(cols, iDos); }
        String getStatus()   { return val(cols, iStatus); }
        void   setStatus(String s) {
            if (iStatus >= 0 && iStatus < cols.length) cols[iStatus] = (s == null ? "" : s);
        }
    }

    // ---------- Public API ----------
    public static synchronized List<Row> getAll() {
        return new ArrayList<>(ALL);
    }

    public static synchronized void loadFromTxt() throws IOException {
        ALL.clear();

        if (!Files.exists(FILE)) {
            logger.warning("prescriptions.txt not found at " + FILE.toAbsolutePath());
            return;
        }

        // Read all lines once (simple, clear)
        final List<String> lines = Files.readAllLines(FILE, StandardCharsets.UTF_8);
        System.out.println("[RX] Reading file: " + FILE.toAbsolutePath());
        if (lines.isEmpty()) return;

        // First line and quick debug
        String firstLine = lines.get(0);
        System.out.println("[RX] First line (" + splitCsv(firstLine).length + " cols): " + firstLine);

        String[] first = splitCsv(firstLine);
        boolean isStd13Header =
                first.length >= 13
             && eq(first, 0, "prescription_id")
             && eq(first, 1, "patient_id")
             && eq(first, 2, "patient_name");

        // If first line looks like a 4-col header but following rows are 13+, treat it as accidental and skip it.
        boolean looks4Header = first.length <= 4 && looksLike4ColHeader(first);
        boolean laterHas13 = false;
        if (looks4Header) {
            for (int i = 1; i < lines.size(); i++) {
                String ln = lines.get(i);
                if (ln != null && !ln.trim().isEmpty()) {
                    if (splitCsv(ln).length >= 10) { laterHas13 = true; break; }
                }
            }
        }

        int startIdx;
        if (isStd13Header) {
            HEADER_CURRENT = first;
            mapHeaderIndices(HEADER_CURRENT);
            startIdx = 1; // skip header
        } else if (looks4Header && laterHas13) {
            // 4-col "view" header present, but real 13-col data after it
            HEADER_CURRENT = EXPECTED_HEADER;
            mapHeaderIndices(HEADER_CURRENT);
            startIdx = 1; // skip the 4-col header line
        } else if (first.length >= 13) {
            // First line is already 13+ cols, but not a named header → treat as data-only file, assume EXPECTED_HEADER
            HEADER_CURRENT = EXPECTED_HEADER;
            mapHeaderIndices(HEADER_CURRENT);
            startIdx = 0;
        } else {
            // True 4-col flat file (export). Use a small header so UI still works.
            HEADER_CURRENT = new String[]{"patient_name","medicine_name","dosage","status"};
            mapHeaderIndices(HEADER_CURRENT);
            startIdx = 1; // assume the first line is that 4-col header
            logger.info("Detected 4-column layout; using compact header for display.");
        }

        for (int i = startIdx; i < lines.size(); i++) {
            String ln = lines.get(i);
            if (ln == null || ln.trim().isEmpty()) continue;

            String[] a = splitCsv(ln);
            String[] cols = new String[HEADER_CURRENT.length];
            for (int c = 0; c < cols.length; c++) {
                cols[c] = (c < a.length) ? nz(a[c]) : "";
            }
            ALL.add(new Row(cols));
        }
    }

    /** Update status of row at index to "Dispensed" and save. */
    public static synchronized void dispensePrescription(int index) throws IOException {
        if (index < 0 || index >= ALL.size()) return;
        ALL.get(index).setStatus("Dispensed");
        saveToTxt();
    }

    /** Optional helper to replace ALL rows with a new list and save. */
    public static synchronized void overwriteAll(List<Row> rows) throws IOException {
        ALL.clear();
        if (rows != null) ALL.addAll(rows);
        saveToTxt();
    }

    public static synchronized void saveToTxt() throws IOException {
        String[] headerToWrite = (HEADER_CURRENT != null && HEADER_CURRENT.length > 0)
                ? HEADER_CURRENT
                : EXPECTED_HEADER;

        List<String> out = new ArrayList<>(ALL.size() + 1);
        out.add(String.join(",", headerToWrite));

        for (Row r : ALL) {
            String[] quoted = new String[r.cols.length];
            for (int i = 0; i < r.cols.length; i++) quoted[i] = csvEscape(r.cols[i]);
            out.add(String.join(",", quoted));
        }

        Files.createDirectories(FILE.getParent());
        Files.write(FILE, out, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    // ---------- Internals ----------
    private static void mapHeaderIndices(String[] header) {
        Map<String,Integer> pos = new HashMap<>();
        for (int i = 0; i < header.length; i++) pos.put(nz(header[i]).toLowerCase(), i);

        // Generic mapping / aliases
        iPrescId = idx(pos, "prescription_id");
        iPid     = idx(pos, "patient_id", "pid");
        iPname   = idx(pos, "patient_name", "patient", "name", "fullname", "patient name");
        iDid     = idx(pos, "doctor_id");
        iDname   = idx(pos, "doctor_name");
        iDate    = idx(pos, "date");
        iStatus  = idx(pos, "status","state");
        iMedId   = idx(pos, "med_id","medicine_id");
        iMedName = idx(pos, "medicine_name","medicine","drug","medicine name");
        iQty     = idx(pos, "qty","quantity");
        iDos     = idx(pos, "dosage","dose","instruction","dosage ");
        iRoute   = idx(pos, "route");
        iNote    = idx(pos, "note","remarks","comment");

        // If we detect the standard 13-col header, lock indices to those positions
        if (header.length >= 13
            && eq(header, 0, "prescription_id")
            && eq(header, 1, "patient_id")
            && eq(header, 2, "patient_name")) {

            iPrescId = 0;
            iPid     = 1;
            iPname   = 2;
            iDid     = 3;
            iDname   = 4;
            iDate    = 5;
            iStatus  = 6;
            iMedId   = 7;
            iMedName = 8;
            iQty     = 9;
            iDos     = 10;
            iRoute   = 11;
            iNote    = 12;
        }

        logger.info(String.format(
            "Mapped indices -> iPname=%d iMedName=%d iDos=%d iStatus=%d (cols=%d)",
            iPname, iMedName, iDos, iStatus, header.length
        ));
    }

    private static int idx(Map<String,Integer> pos, String... names) {
        for (String n : names) {
            Integer i = pos.get(n.toLowerCase());
            if (i != null) return i;
        }
        return -1;
    }

    /** Quote-aware CSV split: supports commas inside "..." and "" escaping. */
    private static String[] splitCsv(String line) {
        if (line == null) return new String[0];
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQ = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQ) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else inQ = false;
                } else cur.append(c);
            } else {
                if (c == '"') inQ = true;
                else if (c == ',') { out.add(cur.toString().trim()); cur.setLength(0); }
                else cur.append(c);
            }
        }
        out.add(cur.toString().trim());
        return out.toArray(new String[0]);
    }

    /** CSV escaping for writing: quote if needed and escape quotes. */
    private static String csvEscape(String s) {
        if (s == null) return "";
        boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        String v = s.replace("\"", "\"\"");
        return needQuotes ? "\"" + v + "\"" : v;
    }

    private static String nz(String s) { return (s == null) ? "" : s.trim(); }

    /** Safe value accessor (guards against -1 indices). */
    private static String val(String[] a, int idx) {
        return (idx >= 0 && idx < a.length && a[idx] != null) ? a[idx].trim() : "";
    }

    private static boolean eq(String[] arr, int i, String expect) {
        return (i >= 0 && i < arr.length && arr[i] != null && arr[i].trim().equalsIgnoreCase(expect));
    }

    private static boolean looksLike4ColHeader(String[] f) {
        if (f == null || f.length != 4) return false;
        String a = nz(f[0]).toLowerCase();
        String b = nz(f[1]).toLowerCase();
        String c = nz(f[2]).toLowerCase();
        String d = nz(f[3]).toLowerCase();
        return (a.contains("patient") && b.contains("medicine") && c.contains("dosage") && d.contains("status"));
    }

    // Load once on class init (optional)
    static {
        try {
            loadFromTxt();
        } catch (IOException ex) {
            logger.warning("Failed to load prescriptions.txt on startup: " + ex.getMessage());
        }
    }

    private PrescriptionData() {}
}