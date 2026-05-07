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

public class RestockRequestData {
    public static final List<RestockRequest> requests = new ArrayList<>();

    private static final Path FILE = Paths.get("assignment/data/restock_requests.txt");
    private static final String HEADER = "requestId,itemId,itemName,quantity,requestedBy,status";

    /** Load all requests from TXT into memory */
    public static synchronized void loadFromTxt() throws IOException {
        requests.clear();
        TxtTable.ensure(FILE, HEADER);
        for (String line : TxtTable.readBody(FILE)) {
            RestockRequest r = RestockRequest.fromTxtRow(line);
            if (r != null) requests.add(r);
        }
    }

    /** Save all requests back to TXT (atomic overwrite) */
    public static synchronized void saveToTxt() throws IOException {
        List<String> body = new ArrayList<>();
        for (RestockRequest r : requests) body.add(r.toTxtRow());
        TxtTable.overwrite(FILE, HEADER, body);
    }

    /** Add new request to memory and save */
    public static synchronized void addRequest(RestockRequest r) throws IOException {
        if (r == null) return;
        requests.add(r);
        saveToTxt();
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

