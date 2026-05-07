/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class PatientRecord {
    private String appointmentId;
    private String fullName;
    private String gender;
    private String region;
    private String disease;
    private String notes;

    public PatientRecord(String appointmentId, String fullName, String gender, String region, String disease, String notes) {
        this.appointmentId = appointmentId;
        this.fullName = fullName;
        this.gender = gender;
        this.region = region;
        this.disease = disease;
        this.notes = notes;
    }

    // getters
    public String getAppointmentId() { return appointmentId; }
    public String getFullName() { return fullName; }
    public String getGender() { return gender; }
    public String getRegion() { return region; }
    public String getDisease() { return disease; }
    public String getNotes() { return notes; }

    // setters
    public void setGender(String gender) { this.gender = gender; }
    public void setRegion(String region) { this.region = region; }
    public void setDisease(String disease) { this.disease = disease; }
    public void setNotes(String notes) { this.notes = notes; }
}
