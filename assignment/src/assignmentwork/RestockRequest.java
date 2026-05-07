/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
import java.util.ArrayList;
import java.util.List;

public class RestockRequest {
    private static int counter = 1;  // auto-increment for requests
    private String requestId;
    private String itemId;
    private String itemName;
    private int requestedQuantity;
    private String requestedBy; // Nurse name
    private String status; // Pending, Approved, Rejected

    // Normal constructor for new requests
    public RestockRequest(String itemId, String itemName, int requestedQuantity, String requestedBy) {
        this.requestId = String.format("REQ%03d", counter++); // e.g. REQ001, REQ002
        this.itemId = itemId;
        this.itemName = itemName;
        this.requestedQuantity = requestedQuantity;
        this.requestedBy = requestedBy;
        this.status = "Pending";
    }

    // Empty constructor for loader
    public RestockRequest() {}

    // Getters
    public String getRequestId() { return requestId; }
    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public int getRequestedQuantity() { return requestedQuantity; }
    public String getRequestedBy() { return requestedBy; }
    public String getStatus() { return status; }

    // Setters
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public void setItemId(String itemId) { this.itemId = itemId; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public void setRequestedQuantity(int requestedQuantity) { this.requestedQuantity = requestedQuantity; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
    public void setStatus(String status) { this.status = status; }

    // ---------- TXT row helpers ----------
    public String toTxtRow() {
        return String.join(",",
            esc(requestId),
            esc(itemId),
            esc(itemName),
            String.valueOf(requestedQuantity),
            esc(requestedBy),
            esc(status)
        );
    }

    public static RestockRequest fromTxtRow(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] p = split(line);
        if (p.length < 6) return null;

        RestockRequest r = new RestockRequest();
        r.setRequestId(safe(p,0));
        r.setItemId(safe(p,1));
        r.setItemName(safe(p,2));
        try { r.setRequestedQuantity(Integer.parseInt(safe(p,3).trim())); } catch (Exception e) { r.setRequestedQuantity(0); }
        r.setRequestedBy(safe(p,4));
        r.setStatus(safe(p,5));

        // keep counter monotonic so new IDs don't collide
        try {
            int num = Integer.parseInt(r.getRequestId().replaceAll("\\D+", ""));
            if (num >= counter) counter = num + 1;
        } catch (Exception ignore) {}

        return r;
    }

    // ----- local utilities (no csv wording) -----
    private static String safe(String[] a, int i){ return (i < a.length && a[i] != null) ? a[i] : ""; }
    private static String esc(String s){
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
    private static String[] split(String line){
        List<String> out = new ArrayList<>();
        boolean inQ = false; StringBuilder sb = new StringBuilder();
        for (int i=0;i<line.length();i++){
            char c = line.charAt(i);
            if (inQ){
                if (c=='"' && i+1<line.length() && line.charAt(i+1)=='"'){ sb.append('"'); i++; }
                else if (c=='"'){ inQ=false; }
                else sb.append(c);
            } else {
                if (c==','){ out.add(sb.toString()); sb.setLength(0); }
                else if (c=='"'){ inQ=true; }
                else sb.append(c);
            }
        }
        out.add(sb.toString());
        return out.toArray(new String[0]);
    }
}
