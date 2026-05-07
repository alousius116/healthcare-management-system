/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public interface Authenticatable {
    String getUsername();
    String getPassword(); // or getPasswordHash if you already hash
    default boolean checkPassword(String raw) { return raw != null && raw.equals(getPassword()); }
}
