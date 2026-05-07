/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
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

    // Empty constructor for CSV loading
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

    // CSV helpers
    public String toCsvLine() {
        return String.join(",",
            requestId,
            itemId,
            itemName,
            String.valueOf(requestedQuantity),
            requestedBy,
            status
        );
    }

    public static RestockRequest fromCsvLine(String line) {
        try {
            String[] parts = line.split(",", -1);
            if (parts.length < 6) return null;
            RestockRequest r = new RestockRequest();
            r.setRequestId(parts[0]);
            r.setItemId(parts[1]);
            r.setItemName(parts[2]);
            r.setRequestedQuantity(Integer.parseInt(parts[3]));
            r.setRequestedBy(parts[4]);
            r.setStatus(parts[5]);

            // 🔧 also update counter so new requests don’t overwrite old IDs
            try {
                int num = Integer.parseInt(parts[0].replaceAll("\\D+", ""));
                if (num >= counter) counter = num + 1;
            } catch (NumberFormatException ignore) {}

            return r;
        } catch (Exception e) {
            return null;
        }
    }

}
