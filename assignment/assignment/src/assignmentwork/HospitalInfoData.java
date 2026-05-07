/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author ASUS
 */
public class HospitalInfoData {
        public static HospitalInfo info = new HospitalInfo(); // single hospital profile

    private static final String CSV_PATH = "data/hospital_info.txt";
    private static final String HEADER = "name,address,phone,email,website,description";

    /** Load hospital_info.txt into HospitalInfoData.info */
    public static synchronized void loadFromCsv() throws IOException {
        File f = new File(CSV_PATH);
        if (!f.exists()) {
            // Create empty file with header
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
                pw.println(HEADER);
            }
            info = new HospitalInfo();
            return;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; } // skip header
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",", -1);
                HospitalInfo hi = new HospitalInfo();
                hi.setName(parts.length > 0 ? parts[0] : "");
                hi.setAddress(parts.length > 1 ? parts[1] : "");
                hi.setPhone(parts.length > 2 ? parts[2] : "");
                hi.setEmail(parts.length > 3 ? parts[3] : "");
                hi.setWebsite(parts.length > 4 ? parts[4] : "");
                hi.setDescription(parts.length > 5 ? parts[5] : "");
                info = hi;
                break; // only one profile
            }
        }
    }

    /** Save HospitalInfoData.info to hospital_info.txt */
    public static synchronized void saveToCsv() throws IOException {
        File f = new File(CSV_PATH);
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f, false), StandardCharsets.UTF_8))) {
            pw.println(HEADER);
            if (info != null) {
                pw.printf("%s,%s,%s,%s,%s,%s%n",
                    safe(info.getName()),
                    safe(info.getAddress()),
                    safe(info.getPhone()),
                    safe(info.getEmail()),
                    safe(info.getWebsite()),
                    safe(info.getDescription())
                );
            }
        }
    }

    private static String safe(String s) {
        return (s == null) ? "" : s.replace(",", " "); // prevent breaking CSV
    }

}
