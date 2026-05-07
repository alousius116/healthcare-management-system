/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ASUS
 */
import assignmentwork.TxtTable;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PatientRecordsData {
    public static final List<PatientRecord> allRecords = new ArrayList<>();

    private static final Path FILE = Paths.get("assignment/data/patient_records.txt");
    private static final String HEADER = "appointmentId,fullName,gender,region,disease,notes";

    /** Load all patient records from TXT into memory. */
    public static synchronized void loadFromTxt() throws IOException {
        allRecords.clear();
        TxtTable.ensure(FILE, HEADER);
        for (String line : TxtTable.readBody(FILE)) {
            PatientRecord pr = PatientRecord.fromTxtRow(line);
            if (pr != null) allRecords.add(pr);
        }
    }

    /** Save all in-memory patient records to TXT (atomic). */
    public static synchronized void saveToTxt() throws IOException {
        List<String> body = new ArrayList<>(allRecords.size());
        for (PatientRecord pr : allRecords) body.add(pr.toTxtRow());
        TxtTable.overwrite(FILE, HEADER, body);
    }

    /** Find a record by appointmentId. */
    public static synchronized PatientRecord findByAppointmentId(String appointmentId) {
        if (appointmentId == null) return null;
        for (PatientRecord pr : allRecords) {
            if (appointmentId.equalsIgnoreCase(pr.getAppointmentId())) return pr;
        }
        return null;
    }

    /** Add or replace by appointmentId; returns true if new, false if updated. */
    public static synchronized boolean upsert(PatientRecord rec) throws IOException {
        if (rec == null || rec.getAppointmentId() == null || rec.getAppointmentId().isBlank()) return false;
        PatientRecord existing = findByAppointmentId(rec.getAppointmentId());
        if (existing == null) {
            allRecords.add(rec);
            saveToTxt();
            return true;
        } else {
            // update selected fields
            existing.setGender(rec.getGender());
            existing.setRegion(rec.getRegion());
            existing.setDisease(rec.getDisease());
            existing.setNotes(rec.getNotes());
            saveToTxt();
            return false;
        }
    }

    /** Delete by appointmentId. */
    public static synchronized boolean delete(String appointmentId) throws IOException {
        boolean removed = allRecords.removeIf(r -> r.getAppointmentId().equalsIgnoreCase(appointmentId));
        if (removed) saveToTxt();
        return removed;
    }

    /** Defensive copy of all records. */
    public static synchronized List<PatientRecord> getAll() {
        return new ArrayList<>(allRecords);
    }
}

