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
public class RestockRequestData {
  public static final List<RestockRequest> requests = new ArrayList<>();

    private static final String CSV_PATH = "data/restock_requests.txt";
    private static final String HEADER   = "requestId,itemId,itemName,quantity,requestedBy,status";

    /** Load all requests from CSV into memory */
    public static synchronized void loadFromCsv() throws IOException {
        CsvUtil.ensureFileWithHeader(CSV_PATH, HEADER);
        requests.clear();
        File f = new File(CSV_PATH);
        if (!f.exists()) {
            // Create file with header on first run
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
                RestockRequest r = RestockRequest.fromCsvLine(line);
                if (r != null) {
                    requests.add(r);
                }
            }
        }
    }

    /** Save all requests back to CSV */
    public static synchronized void saveToCsv() throws IOException {
        CsvUtil.ensureFileWithHeader(CSV_PATH, HEADER);
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(CSV_PATH, false), StandardCharsets.UTF_8))) {
            pw.println(HEADER);
            for (RestockRequest r : requests) {
                pw.println(r.toCsvLine());
            }
        }
    }

    /** Add new request to memory and save */
    public static synchronized void addRequest(RestockRequest r) throws IOException {
        if (r == null) return;
        requests.add(r);
        saveToCsv();
    }

    /** Lookup by requestId */
    public static synchronized RestockRequest findById(String id) {
        if (id == null) return null;
        for (RestockRequest r : requests) {
            if (id.equalsIgnoreCase(r.getRequestId())) return r;
        }
        return null;
    }

    /** Return a copy of all requests */
    public static synchronized List<RestockRequest> getAllRequests() {
        return new ArrayList<>(requests);
    }
}
