/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
/**
 *
 * @author ASUS
 */
public class ProgramData {
    public static final List<Program> programs = new ArrayList<>();
    private static final Path FILE = Paths.get("assignment/data/programs.txt");
    private static final String HEADER = "id,name,date,location,slots_left";

    public static void loadFromTxt() throws Exception {
        ensureFileExists();
        programs.clear();
        List<String> lines = Files.readAllLines(FILE, StandardCharsets.UTF_8);
        if (lines.isEmpty()) return;
        boolean hasHeader = lines.get(0).toLowerCase().startsWith("id,");
        int i = hasHeader ? 1 : 0;
        for (; i < lines.size(); i++) {
            String raw = lines.get(i).trim();
            if (raw.isEmpty()) continue;
            String[] a = splitCsvLine(raw);
            if (a.length < 5) continue;
            int slots = 0; try { slots = Integer.parseInt(nz(a[4])); } catch (Exception ignore) {}
            programs.add(new Program(nz(a[0]), nz(a[1]), nz(a[2]), nz(a[3]), slots));
        }
    }

    public static void saveToTxt() throws Exception {
        ensureFileExists();
        List<String> out = new ArrayList<>();
        out.add(HEADER);
        for (Program p : programs) {
            String[] a = new String[]{
                nz(p.getId()), nz(p.getName()), nz(p.getDate()), nz(p.getLocation()), String.valueOf(p.getSlotsLeft())
            };
            out.add(joinCsv(a));
        }
        Path tmp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        Files.write(tmp, out, StandardCharsets.UTF_8);
        Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    public static Program findById(String id) {
        if (id == null) return null;
        for (Program p : programs) if (p != null && id.equalsIgnoreCase(p.getId())) return p;
        return null;
    }

    // --- helpers ---
    private static void ensureFileExists() throws Exception {
        if (Files.exists(FILE)) return;
        Files.createDirectories(FILE.getParent());
        Files.write(FILE, List.of(HEADER,
            // seed demo (optional; delete these lines if you already have data)
            "P001,Diabetes Checkup,2025-08-10,Clinic A,25",
            "P002,Heart Screening,2025-08-15,Wellness Hall,18",
            "P003,Cancer Awareness Talk,2025-08-20,Auditorium,100",
            "P004,Vaccination Drive,2025-08-25,Main Lobby,40"
        ), StandardCharsets.UTF_8);
    }

    private static String nz(String s){ return s==null? "": s.trim(); }

    private static String[] splitCsvLine(String line) {
        List<String> out = new ArrayList<>(); StringBuilder cur = new StringBuilder(); boolean inQ=false;
        for (int i=0;i<line.length();i++){
            char ch=line.charAt(i);
            if (ch=='"'){ if(inQ && i+1<line.length() && line.charAt(i+1)=='"'){cur.append('"'); i++;} else inQ=!inQ; }
            else if(ch==',' && !inQ){ out.add(cur.toString()); cur.setLength(0); }
            else cur.append(ch);
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }

    private static String joinCsv(String[] parts){
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<parts.length;i++){
            String s = parts[i]==null? "": parts[i];
            if (s.contains(",") || s.contains("\"")) s="\"" + s.replace("\"","\"\"") + "\"";
            if(i>0) sb.append(',');
            sb.append(s);
        }
        return sb.toString();
    }
    public static String generateNextId() {
    int max = 0;
    for (Program p : programs) {
        if (p == null) continue;
        String id = p.getId();
        if (id != null && id.matches("P\\d+")) {
            try {
                int num = Integer.parseInt(id.substring(1));
                if (num > max) max = num;
            } catch (NumberFormatException ignore) {}
        }
    }
    return String.format("P%03d", max + 1);  // e.g. P001, P002, ...
}

}
