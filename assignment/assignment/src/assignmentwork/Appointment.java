/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;



/**
 *
 * @author ASUS
 */
public class Appointment {
private String appointmentId;
    private String fullName;
    private String contact;
    private String email;
    private String department;
    private String doctorId;     // doctor id or name you choose to store
    private String date;         // YYYY-MM-DD
    private String timeSlot;     // e.g. "08:00 AM - 08:30 AM"
    private String symptoms;
    private String status;       // Pending, Confirmed, Rejected
    private boolean guest;       // 1/0 in CSV
    private String patientId;    // set after confirmation (optional before)

    // CSV header (use in AppointmentData when creating file)
    public static final String CSV_HEADER =
        "appointment_id,full_name,contact,email,department,doctor_id,date,time_slot,symptoms,status,guest,patient_id";

    public Appointment() { /* no-arg for tools/serialization */ }

    public Appointment(String appointmentId, String fullName, String contact, String email,
                       String department, String doctorId, String date, String timeSlot,
                       String symptoms, String status, boolean guest) {
        this.appointmentId = nz(appointmentId);
        this.fullName      = nz(fullName);
        this.contact       = nz(contact);
        this.email         = nz(email);
        this.department    = nz(department);
        this.doctorId      = nz(doctorId);
        this.date          = nz(date);
        this.timeSlot      = nz(timeSlot);
        this.symptoms      = nz(symptoms);
        this.status        = nz(status);
        this.guest         = guest;
        this.patientId     = "";  // set later
    }

    // Getters
    public String  getAppointmentId() { return appointmentId; }
    public String  getFullName()      { return fullName; }
    public String  getContact()       { return contact; }
    public String  getEmail()         { return email; }
    public String  getDepartment()    { return department; }
    public String  getDoctorId()      { return doctorId; }
    public String  getDate()          { return date; }
    public String  getTimeSlot()      { return timeSlot; }
    public String  getSymptoms()      { return symptoms; }
    public String  getStatus()        { return status; }
    public boolean isGuest()          { return guest; }
    public String  getPatientId()     { return patientId; }

    // Setters
    public void setStatus(String status)      { this.status = nz(status); }
    public void setDoctorId(String doctorId)  { this.doctorId = nz(doctorId); }
    public void setPatientId(String pid)      { this.patientId = nz(pid); }

    // ---------- CSV ----------
    // appointment_id,full_name,contact,email,department,doctor_id,date,time_slot,symptoms,status,guest,patient_id
    public String toCsvLine() {
        return String.join(",",
            e(appointmentId),
            e(fullName),
            e(contact),
            e(email),
            e(department),
            e(doctorId),
            e(date),
            e(timeSlot),
            e(symptoms),
            e(status),
            guest ? "1" : "0",
            e(nz(patientId))
        );
    }

    public static Appointment fromCsvLine(String line) {
        if (line == null) return null;
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.equalsIgnoreCase(CSV_HEADER)) return null;

        String[] p = Csv.split(line, 12);
        // require at least first 11 fields (patient_id can be empty)
        if (p.length < 11) return null;

        Appointment a = new Appointment(
            Csv.u(p[0]), Csv.u(p[1]), Csv.u(p[2]), Csv.u(p[3]),
            Csv.u(p[4]), Csv.u(p[5]), Csv.u(p[6]), Csv.u(p[7]),
            Csv.u(p[8]), Csv.u(p[9]), "1".equals(Csv.u(p[10]))
        );
        if (p.length > 11) a.setPatientId(Csv.u(p[11]));
        return a;
    }

    // ---------- Utility ----------
    private static String e(String s) { return Csv.escape(s); }
    private static String nz(String s){ return (s == null) ? "" : s; }

    @Override public String toString() {
        return "Appointment{" +
                "id='" + appointmentId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", doctorId='" + doctorId + '\'' +
                ", date='" + date + '\'' +
                ", timeSlot='" + timeSlot + '\'' +
                ", status='" + status + '\'' +
                ", guest=" + guest +
                ", patientId='" + patientId + '\'' +
                '}';
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Appointment)) return false;
        Appointment that = (Appointment) o;
        return java.util.Objects.equals(appointmentId, that.appointmentId);
    }

    @Override public int hashCode() {
        return java.util.Objects.hash(appointmentId);
    }

    // Small CSV helper (same as you had)
    public static final class Csv {
        public static String escape(String s) {
            if (s == null) return "";
            boolean needQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
            String t = s.replace("\"", "\"\"");
            return needQuotes ? ("\"" + t + "\"") : t;
        }
        public static String u(String s) { return (s == null) ? "" : s.trim(); }

        // split with basic quote support
        public static String[] split(String line, int expected) {
            java.util.List<String> out = new java.util.ArrayList<>();
            StringBuilder cur = new StringBuilder();
            boolean inQuotes = false;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (inQuotes) {
                    if (c == '"') {
                        if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                        else { inQuotes = false; }
                    } else {
                        cur.append(c);
                    }
                } else {
                    if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
                    else if (c == '"') { inQuotes = true; }
                    else { cur.append(c); }
                }
            }
            out.add(cur.toString());
            while (out.size() < expected) out.add("");
            return out.toArray(new String[0]);
        }
    }

}