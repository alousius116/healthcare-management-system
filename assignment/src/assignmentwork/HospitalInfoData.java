/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;


/**
 *
 * @author ASUS
 */
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

public final class HospitalInfoData {
    public static HospitalInfo info; // the single profile

    private static final Path FILE = Paths.get("assignment/data/hospital_info.txt");
    private static final String HEADER = "name,address,phone,email,website,description";

    private HospitalInfoData(){}

    public static synchronized void loadFromTxt() throws Exception {
        ensureFile();
        List<String> lines = java.nio.file.Files.readAllLines(FILE, StandardCharsets.UTF_8);
        info = new HospitalInfo(); // default empty
        int start = !lines.isEmpty() && lines.get(0).toLowerCase().startsWith("name,") ? 1 : 0;
        for (int i = start; i < lines.size(); i++) {
            HospitalInfo h = HospitalInfo.fromTxtRow(lines.get(i));
            if (h != null) { info = h; break; } // first row is our profile
        }
    }

    public static synchronized void saveToTxt() throws Exception {
        ensureFile();
        java.util.List<String> out = new java.util.ArrayList<>();
        out.add(HEADER);
        out.add(info == null ? new HospitalInfo().toTxtRow() : info.toTxtRow());
        Path tmp = FILE.resolveSibling(FILE.getFileName().toString()+".tmp");
        Files.write(tmp, out, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void ensureFile() throws Exception {
        if (!Files.exists(FILE)) {
            if (FILE.getParent()!=null && Files.notExists(FILE.getParent())) Files.createDirectories(FILE.getParent());
            Files.write(FILE, java.util.List.of(HEADER, new HospitalInfo().toTxtRow()), StandardCharsets.UTF_8);
        }
    }
}