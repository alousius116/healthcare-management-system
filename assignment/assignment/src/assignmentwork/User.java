/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.util.Objects;

/**
 *
 * @author ASUS
 */
public abstract class User implements CsvSerializable {

    protected final String id;     // immutable id
    protected String name;
    protected String email;
    protected String phone;
    protected final String role;   // "Doctor", "Nurse", "Patient", "Admin"

    protected User(String id, String name, String email, String phone, String role) {
        this.id = nz(id);
        this.name = nz(name);
        this.email = nz(email);
        this.phone = nz(phone);
        this.role = nz(role);
    }

    // ----- Getters / Setters (only for mutable fields) -----
    public String getId()    { return id; }
    public String getName()  { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole()  { return role; }

    public void setName(String name)   { this.name = nz(name); }
    public void setEmail(String email) { this.email = nz(email); }
    public void setPhone(String phone) { this.phone = nz(phone); }

    // ----- CsvSerializable -----
    @Override
    public String toCsv() {
        // Adjust order to match your users.txt if you plan to persist with this base.
        return CsvSerializable.join(id, name, email, phone, role);
    }

    // ----- Utilities -----
    @Override public String toString() {
        return "User{" + "id='" + id + '\'' + ", name='" + name + '\'' +
                ", email='" + email + '\'' + ", phone='" + phone + '\'' +
                ", role='" + role + '\'' + '}';
    }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User other = (User) o;
        return Objects.equals(id, other.id) && Objects.equals(role, other.role);
    }
    @Override public int hashCode() { return Objects.hash(id, role); }

    protected static String nz(String s) { return s == null ? "" : s.trim(); }
}