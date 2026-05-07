/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class PatientUser extends User {
    public PatientUser(String id, String name, String email, String phone) {
        super(id, name, email, phone, "Patient");
    }

    @Override
    public String toTxt() {
        // Example: return as CSV line
        return String.join(",",
                getId(),
                getName(),
                getEmail(),
                getPhone(),
                getRole()
        );
    }
}

