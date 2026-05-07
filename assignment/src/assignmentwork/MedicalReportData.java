/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public final class MedicalReportData {
    private static final Path FILE = resolveFirstExistingOrFirst(
        "assignment/data/medical_reports.txt",
        "data/medical_reports.txt"
    );

    private static final List<MedicalReport> reports = new ArrayList<>();

    private MedicalReportData() {}

    public static synchronized List<MedicalReport> getAllReports() {
        return new ArrayList<>(reports);
    }

    public static synchronized MedicalReport findById(String reportId) {
        if (reportId == null) return null;
        for (MedicalReport r : reports) {
            if (r != null && reportId.equalsIgnoreCase(r.getReportId())) return r;
        }
        return null;
    }

    public static synchronized void addReport(MedicalReport r) throws IOException {
        if (r == null) return;
        loadFromTxtIfEmpty();      // ensure we’re in sync before appending
        reports.add(r);
        saveToTxt();
    }

    public static synchronized void loadFromTxt() {
        reports.clear();
        try {
            TxtTable.ensure(FILE, MedicalReport.TXT_HEADER);
            for (String line : TxtTable.readBody(FILE)) {
                MedicalReport m = MedicalReport.fromTxtRow(line);
                if (m != null) reports.add(m);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized void saveToTxt() throws IOException {
        TxtTable.ensure(FILE, MedicalReport.TXT_HEADER);
        List<String> body = new ArrayList<>(reports.size());
        for (MedicalReport r : reports) if (r != null) body.add(r.toTxtRow());
        TxtTable.overwrite(FILE, MedicalReport.TXT_HEADER, body);
    }

    /** IDs like R1, R2, ... (scans file to avoid duplication across runs). */
    public static synchronized String nextReportId() {
        loadFromTxtIfEmpty();
        int max = 0;
        for (MedicalReport r : reports) {
            if (r == null) continue;
            int n = numericSuffix(r.getReportId());
            if (n > max) max = n;
        }
        return "R" + (max + 1);
    }

    // ---------- helpers ----------
    private static void loadFromTxtIfEmpty() {
        if (reports.isEmpty()) loadFromTxt();
    }

    private static int numericSuffix(String id) {
        if (id == null) return 0;
        String s = id.trim();
        int i = 0;
        while (i < s.length() && !Character.isDigit(s.charAt(i))) i++;
        if (i >= s.length()) return 0;
        try { return Integer.parseInt(s.substring(i)); }
        catch (NumberFormatException e) { return 0; }
    }

    private static Path resolveFirstExistingOrFirst(String... candidates) {
        for (String c : candidates) {
            Path p = Paths.get(c);
            if (Files.exists(p)) return p;
        }
        return Paths.get(candidates[0]); // default
    }
}
