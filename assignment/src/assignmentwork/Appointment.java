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
    private String gender;      // <-- added field
    private String department;
    private String doctorId;
    private String date;        // YYYY-MM-DD
    private String timeSlot;    // e.g. "08:00 AM - 08:30 AM"
    private String symptoms;
    private String status;      // Pending / Confirmed / Rejected
    private boolean guest;      // persisted as 1/0 (or true/false)
    private String patientId;   // optional

    /** Header used in appointments.txt (13 columns, incl. gender) */
    public static final String TXT_HEADER =
        "appointment_id,full_name,contact,email,gender,department,doctor_id,date,time_slot,symptoms,status,guest,patient_id";

    // ---- ctors ----
    public Appointment() {}

    /** 11-arg ctor (no gender) — used by existing code paths */
    public Appointment(String appointmentId, String fullName, String contact, String email,
                       String department, String doctorId, String date, String timeSlot,
                       String symptoms, String status, boolean guest) {
        this.appointmentId = nz(appointmentId);
        this.fullName      = nz(fullName);
        this.contact       = nz(contact);
        this.email         = nz(email);
        this.gender        = ""; // can be set later via setGender()
        this.department    = nz(department);
        this.doctorId      = nz(doctorId);
        this.date          = nz(date);
        this.timeSlot      = nz(timeSlot);
        this.symptoms      = nz(symptoms);
        this.status        = nz(status);
        this.guest         = guest;
        this.patientId     = "";
    }

    /** 12-arg ctor (with gender) — matches new schema */
    public Appointment(String appointmentId, String fullName, String contact, String email,
                       String gender, String department, String doctorId, String date,
                       String timeSlot, String symptoms, String status, boolean guest) {
        this(appointmentId, fullName, contact, email, department, doctorId, date, timeSlot, symptoms, status, guest);
        this.gender = nz(gender);
    }

    /** 13-arg convenience (with gender + patientId) */
    public Appointment(String appointmentId, String fullName, String contact, String email,
                       String gender, String department, String doctorId, String date,
                       String timeSlot, String symptoms, String status, boolean guest,
                       String patientId) {
        this(appointmentId, fullName, contact, email, gender, department, doctorId, date, timeSlot, symptoms, status, guest);
        this.patientId = nz(patientId);
    }

    // ---- getters/setters ----
    public String  getAppointmentId() { return appointmentId; }
    public void    setAppointmentId(String s){ appointmentId = nz(s); }

    public String  getFullName() { return fullName; }
    public void    setFullName(String s){ fullName = nz(s); }

    public String  getContact() { return contact; }
    public void    setContact(String s){ contact = nz(s); }

    public String  getEmail() { return email; }
    public void    setEmail(String s){ email = nz(s); }

    public String  getGender() { return gender; }
    public void    setGender(String s){ gender = nz(s); }

    public String  getDepartment() { return department; }
    public void    setDepartment(String s){ department = nz(s); }

    public String  getDoctorId() { return doctorId; }
    public void    setDoctorId(String s){ doctorId = nz(s); }

    public String  getDate() { return date; }
    public void    setDate(String s){ date = nz(s); }

    public String  getTimeSlot() { return timeSlot; }
    public void    setTimeSlot(String s){ timeSlot = nz(s); }

    public String  getSymptoms() { return symptoms; }
    public void    setSymptoms(String s){ symptoms = nz(s); }

    public String  getStatus() { return status; }
    public void    setStatus(String s){ status = nz(s); }

    public boolean isGuest() { return guest; }
    public void    setGuest(boolean g){ guest = g; }

    public String  getPatientId() { return patientId; }
    public void    setPatientId(String s){ patientId = nz(s); }

    // ---- TXT I/O ----
    /** Write a row matching TXT_HEADER order (13 columns). */
    public String toTxtRow() {
        return String.join(",",
            Csv.e(appointmentId),
            Csv.e(fullName),
            Csv.e(contact),
            Csv.e(email),
            Csv.e(gender),        // <-- include gender
            Csv.e(department),
            Csv.e(doctorId),
            Csv.e(date),
            Csv.e(timeSlot),
            Csv.e(symptoms),
            Csv.e(status),
            guest ? "1" : "0",
            Csv.e(nz(patientId))
        );
    }

    /** Read a row supporting both old (no gender) and new (with gender) schemas. */
    public static Appointment fromTxtRow(String line) {
        if (line == null) return null;
        String t = line.trim();
        if (t.isEmpty() || t.equalsIgnoreCase(TXT_HEADER)) return null;

        // pad to 13 so we can safely index up to patient_id
        String[] p = Csv.split(line, 13);

        // New schema (13 columns; gender at index 4)
        // Minimum usable length is 12 (up to guest)
        if (p.length >= 12 && !Csv.u(p[4]).isEmpty()) {
            boolean g = isTrue(Csv.u(p[11]));
            Appointment a = new Appointment(
                Csv.u(p[0]), Csv.u(p[1]), Csv.u(p[2]), Csv.u(p[3]),
                Csv.u(p[4]), Csv.u(p[5]), Csv.u(p[6]), Csv.u(p[7]),
                Csv.u(p[8]), Csv.u(p[9]), Csv.u(p[10]), g
            );
            if (p.length >= 13) a.setPatientId(Csv.u(p[12]));
            return a;
        }

        // Old schema fallback (no gender column):
        // 0:id,1:name,2:contact,3:email,4:dept,5:doctor_id,6:date,7:time_slot,8:symptoms,9:status,10:guest,11:patient_id
        if (p.length >= 11) {
            boolean g = isTrue(Csv.u(p[10]));
            Appointment a = new Appointment(
                Csv.u(p[0]), Csv.u(p[1]), Csv.u(p[2]), Csv.u(p[3]),
                Csv.u(p[4]), Csv.u(p[5]), Csv.u(p[6]), Csv.u(p[7]),
                Csv.u(p[8]), Csv.u(p[9]), g
            );
            if (p.length >= 12) a.setPatientId(Csv.u(p[11]));
            // gender absent in old rows
            return a;
        }

        return null;
    }

    private static boolean isTrue(String s) {
        String x = Csv.u(s).toLowerCase();
        return x.equals("1") || x.equals("true") || x.equals("yes");
    }

    // ---- helpers ----
    private static String nz(String s) { return (s == null) ? "" : s.trim(); }

    @Override public String toString() {
        return "Appointment{" +
            "appointmentId='" + appointmentId + '\'' +
            ", fullName='" + fullName + '\'' +
            ", contact='" + contact + '\'' +
            ", email='" + email + '\'' +
            ", gender='" + gender + '\'' +
            ", department='" + department + '\'' +
            ", doctorId='" + doctorId + '\'' +
            ", date='" + date + '\'' +
            ", timeSlot='" + timeSlot + '\'' +
            ", symptoms='" + symptoms + '\'' +
            ", status='" + status + '\'' +
            ", guest=" + guest +
            ", patientId='" + patientId + '\'' +
            '}';
    }
    @Override public boolean equals(Object o) {
        if (!(o instanceof Appointment)) return false;
        return java.util.Objects.equals(appointmentId, ((Appointment)o).appointmentId);
    }
    @Override public int hashCode() { return java.util.Objects.hash(appointmentId); }

    /** Minimal CSV helper (quote-safe, pads to N). */
    public static final class Csv {
        public static String e(String s) {
            if (s == null) return "";
            boolean need = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
            String t = s.replace("\"", "\"\"");
            return need ? "\"" + t + "\"" : t;
        }
        public static String u(String s) {
            if (s == null) return "";
            s = s.trim();
            if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
                s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
            }
            return s;
        }
        public static String[] split(String line, int expected) {
            java.util.List<String> out = new java.util.ArrayList<>();
            StringBuilder cur = new StringBuilder();
            boolean inQ = false;
            for (int i = 0; i < line.length(); i++) {
                char c = line.charAt(i);
                if (inQ) {
                    if (c == '"') {
                        if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                        else inQ = false;
                    } else cur.append(c);
                } else {
                    if (c == ',') { out.add(cur.toString()); cur.setLength(0); }
                    else if (c == '"') inQ = true;
                    else cur.append(c);
                }
            }
            out.add(cur.toString());
            while (out.size() < expected) out.add("");
            return out.toArray(new String[0]);
        }
    }
}


