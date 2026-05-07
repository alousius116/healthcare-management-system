/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author ASUS
 */
public class DoctorShiftData {
  public static final List<DoctorShift> shiftList = new ArrayList<>();

    private static final String CSV_PATH = "data/shifts.txt";
    private static final String HEADER    = "doctorId,doctorName,shiftType,date";

    /** Load shifts.txt into shiftList (replaces in-memory list). */
    public static synchronized void loadFromCsv() throws IOException {
        CsvUtil.ensureFileWithHeader(CSV_PATH, HEADER);
        shiftList.clear();
        File f = new File(CSV_PATH);
        if (!f.exists()) {
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(f), StandardCharsets.UTF_8))) {
                pw.println(HEADER);
            }
            return;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; } // skip header
                if (line.trim().isEmpty()) continue;
                DoctorShift s = DoctorShift.fromCsvLine(line);
                if (s != null) shiftList.add(s);
            }
        }
    }

    /** Save shiftList to shifts.txt (overwrite). */
    public static synchronized void saveToCsv() throws IOException {
        CsvUtil.ensureFileWithHeader(CSV_PATH, HEADER);
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(CSV_PATH, false), StandardCharsets.UTF_8))) {
            pw.println(HEADER);
            for (DoctorShift s : shiftList) {
                pw.println(s.toCsvLine());
            }
        }
    }

    /** Add new shift (optionally prevent duplicates like same doctor/date/shift). */
    public static synchronized boolean addShift(DoctorShift s, boolean preventDuplicate) {
        if (s == null) return false;
        if (preventDuplicate) {
            for (DoctorShift x : shiftList) {
                if (x.getDoctorId().equalsIgnoreCase(s.getDoctorId())
                        && x.getDate().equalsIgnoreCase(s.getDate())
                        && x.getShiftType().equalsIgnoreCase(s.getShiftType())) {
                    return false; // duplicate
                }
            }
        }
        shiftList.add(s);
        return true;
    }

    /** Remove a shift by exact match (doctorId + date + shiftType). */
    public static synchronized boolean removeShift(String doctorId, String date, String shiftType) {
        return shiftList.removeIf(x ->
                eq(x.getDoctorId(), doctorId)
                        && eq(x.getDate(), date)
                        && eq(x.getShiftType(), shiftType));
    }

    /** Find all shifts for a doctor. */
    public static synchronized List<DoctorShift> getByDoctor(String doctorId) {
        List<DoctorShift> out = new ArrayList<>();
        if (doctorId == null) return out;
        for (DoctorShift s : shiftList) {
            if (eq(s.getDoctorId(), doctorId)) out.add(s);
        }
        return out;
    }

    /** Find all shifts for a date (YYYY-MM-DD). */
    public static synchronized List<DoctorShift> getByDate(String date) {
        List<DoctorShift> out = new ArrayList<>();
        if (date == null) return out;
        for (DoctorShift s : shiftList) {
            if (eq(s.getDate(), date)) out.add(s);
        }
        return out;
    }

    /** Count shifts of a given type (e.g., "Morning"). */
    public static synchronized int countByType(String type) {
        int c = 0;
        if (type == null) return 0;
        for (DoctorShift s : shiftList) {
            if (s.getShiftType() != null && s.getShiftType().equalsIgnoreCase(type)) c++;
        }
        return c;
    }

    private static boolean eq(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equalsIgnoreCase(b);
    }

      
      
}
