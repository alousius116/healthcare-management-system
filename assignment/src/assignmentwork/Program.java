/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class Program {
        private String id;
    private String name;
    private String date;      // YYYY-MM-DD
    private String location;
    private int slotsLeft;

    public Program() {}
    public Program(String id, String name, String date, String location, int slotsLeft) {
        this.id = id; this.name = name; this.date = date; this.location = location; this.slotsLeft = slotsLeft;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public int getSlotsLeft() { return slotsLeft; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDate(String date) { this.date = date; }
    public void setLocation(String location) { this.location = location; }
    public void setSlotsLeft(int slotsLeft) { this.slotsLeft = slotsLeft; }
}
