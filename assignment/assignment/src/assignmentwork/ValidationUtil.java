/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;
/**
 *
 * @author ASUS
 */
public class ValidationUtil {
    private ValidationUtil() {}

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static void requireNotBlank(String s, String label) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
    }

    public static void requireEmail(String s) {
        if (s == null || !EMAIL.matcher(s).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }
    }

    public static void requireIsoDate(String s) {
        try { LocalDate.parse(s); }
        catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Date must be in YYYY-MM-DD format.");
        }
    }
}
