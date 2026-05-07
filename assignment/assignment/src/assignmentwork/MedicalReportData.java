/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ASUS
 */
public class MedicalReportData {
   private static final String CSV_FILE = "data/medical_reports.txt";
    private static final Path CSV_PATH = Paths.get(CSV_FILE);

    // In-memory store
    private static final List<MedicalReport> reports = new ArrayList<>();

    /** Return a defensive copy of all reports. */
    public static synchronized List<MedicalReport> getAllReports() {
        return new ArrayList<>(reports);
    }

    /** Optional convenience. */
    public static synchronized MedicalReport findById(String reportId) {
        if (reportId == null) return null;
        for (MedicalReport r : reports) {
            if (r != null && reportId.equalsIgnoreCase(r.getReportId())) return r;
        }
        return null;
    }

    /** Add to memory and persist. */
    public static synchronized void addReport(MedicalReport r) {
        if (r == null) return;
        reports.add(r);
        try {
            saveToCsv();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Load CSV into memory (replaces current list). Creates file with header if missing. */
    public static synchronized void loadFromCsv() {
        reports.clear();
        try {
            ensureFileWithHeader();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(CSV_PATH, StandardCharsets.UTF_8)) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }  // header
                if (line.trim().isEmpty()) continue;

                MedicalReport m = MedicalReport.fromCsvLine(line);
                if (m != null) reports.add(m);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Save memory to CSV (overwrites). Creates directory/file if needed. */
    public static synchronized void saveToCsv() throws IOException {
        ensureParentDir();

        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(CSV_PATH, StandardCharsets.UTF_8))) {
            pw.println(MedicalReport.CSV_HEADER);
            for (MedicalReport r : reports) {
                if (r != null) pw.println(r.toCsvLine());
            }
        }
    }

    /**
     * Generate the next report ID (R1, R2, ...).
     * Ensures we scan the CSV so we don’t duplicate IDs across runs.
     */
    public static synchronized String nextReportId() {
        // Make sure memory reflects disk before generating an ID
        loadFromCsvIfEmpty();

        int max = 0;
        for (MedicalReport r : reports) {
            if (r == null) continue;
            String id = r.getReportId();
            int n = numericSuffix(id);
            if (n > max) max = n;
        }
        // produce the next number
        return "R" + (max + 1);
    }

    // ---------- helpers ----------

    private static void ensureParentDir() throws IOException {
        Path parent = CSV_PATH.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }

    private static void ensureFileWithHeader() throws IOException {
        ensureParentDir();
        if (!Files.exists(CSV_PATH)) {
            try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(CSV_PATH, StandardCharsets.UTF_8))) {
                pw.println(MedicalReport.CSV_HEADER);
            }
        }
    }

    /** If memory is empty but file exists (e.g., at app start), load it. */
    private static void loadFromCsvIfEmpty() {
        if (reports.isEmpty()) {
            loadFromCsv();
        }
    }

    /** Parse integer suffix from IDs like "R17". Returns 0 if unparsable. */
    private static int numericSuffix(String id) {
        if (id == null) return 0;
        String s = id.trim();
        int i = 0;
        while (i < s.length() && !Character.isDigit(s.charAt(i))) i++;
        if (i >= s.length()) return 0;
        try {
            return Integer.parseInt(s.substring(i));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
