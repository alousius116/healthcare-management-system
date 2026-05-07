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
import java.util.List;

/** Patient-specific file helper wrapping TxtTable. */
public final class PatientFileStore {
    private PatientFileStore() {}

    public static final Path FILE = Paths.get("assignment/data/patients.txt");
    public static final String HEADER =
        "patient_id,full_name,contact,email,gender,disease,assigned_doctor_id,medical_history,address";

    public static void ensure() throws IOException { TxtTable.ensure(FILE, HEADER); }
    public static List<String> readBody() throws IOException { return TxtTable.readBody(FILE); }
    public static void overwrite(List<String> body) throws IOException { TxtTable.overwrite(FILE, HEADER, body); }
}

