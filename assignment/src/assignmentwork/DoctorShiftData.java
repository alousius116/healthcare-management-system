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
import java.util.List;

public class DoctorShiftData {
    public static final List<DoctorShift> shiftList = new ArrayList<>();

    private static final Path FILE = Paths.get("assignment/data/shifts.txt");
    private static final String HEADER = "doctorId,doctorName,date,shiftType,startTime,endTime";

    /** Load shifts.txt into shiftList (replaces in-memory list). */
    public static synchronized void loadFromTxt() throws IOException {
        shiftList.clear();
        TxtTable.ensure(FILE, HEADER);          // ensure dir + header
        for (String line : TxtTable.readBody(FILE)) {
            DoctorShift s = DoctorShift.fromTxtRow(line);
            if (s != null) shiftList.add(s);
        }
    }

    /** Save shiftList to shifts.txt (atomic overwrite). */
    public static synchronized void saveToTxt() throws IOException {
        TxtTable.ensure(FILE, HEADER);          // <-- make sure path/header exist
        List<String> body = new ArrayList<>();
        for (DoctorShift s : shiftList) body.add(s.toTxtRow());
        TxtTable.overwrite(FILE, HEADER, body);
    }

    /** Add new shift; if preventDuplicate is true, avoid same doctor/date/shiftType. Persists on success. */
    public static synchronized boolean addShift(DoctorShift s, boolean preventDuplicate) {
        if (s == null) return false;
        if (preventDuplicate) {
            for (DoctorShift x : shiftList) {
                if (eq(x.getDoctorId(), s.getDoctorId())
                        && eq(x.getDate(), s.getDate())
                        && eq(x.getShiftType(), s.getShiftType())) {
                    return false; // duplicate
                }
            }
        }
        shiftList.add(s);
        try { saveToTxt(); } catch (IOException ignore) {}
        return true;
    }

    /** Remove a shift by exact match (doctorId + date + shiftType). Persists if removed. */
    public static synchronized boolean removeShift(String doctorId, String date, String shiftType) {
        boolean removed = shiftList.removeIf(x ->
            eq(x.getDoctorId(), doctorId) &&
            eq(x.getDate(), date) &&
            eq(x.getShiftType(), shiftType)
        );
        if (removed) {
            try { saveToTxt(); } catch (IOException ignore) {}
        }
        return removed;
    }

    /** Find all shifts for a doctor. */
    public static synchronized List<DoctorShift> getByDoctor(String doctorId) {
        List<DoctorShift> out = new ArrayList<>();
        if (doctorId == null) return out;
        for (DoctorShift s : shiftList) if (eq(s.getDoctorId(), doctorId)) out.add(s);
        return out;
    }

    /** Find all shifts for a date (YYYY-MM-DD). */
    public static synchronized List<DoctorShift> getByDate(String date) {
        List<DoctorShift> out = new ArrayList<>();
        if (date == null) return out;
        for (DoctorShift s : shiftList) if (eq(s.getDate(), date)) out.add(s);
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
