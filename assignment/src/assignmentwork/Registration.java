/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class Registration {
    private String name;
    private String programId;
    private String email;
    private String phone;

    public Registration(String name, String programId, String email, String phone) {
        this.name = name;
        this.programId = programId;
        this.email = email;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getProgramId() { return programId; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
     public void setName(String name) { this.name = name; }
    public void setProgramId(String programId) { this.programId = programId; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
}

