/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class Medicine {
 private String id;
    private String name;
    private String category; // Medicine, Food, Sterile Supplies, etc.
    private int quantity;
    private String expiryDate; // "N/A" if not applicable

    public Medicine(String id, String name, String category, int quantity, String expiryDate) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        // Automatically set N/A if category is "Sterile Supplies"
        if (category.equalsIgnoreCase("Sterile Supplies")) {
            this.expiryDate = "N/A";
        } else {
            this.expiryDate = expiryDate;
        }
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public String getExpiryDate() { return expiryDate; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setExpiryDate(String expiryDate) {
        if (category.equalsIgnoreCase("Sterile Supplies")) {
            this.expiryDate = "N/A";
        } else {
            this.expiryDate = expiryDate;
        }
    }
}
