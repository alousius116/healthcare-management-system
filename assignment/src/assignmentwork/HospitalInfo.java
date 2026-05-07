/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

/**
 *
 * @author ASUS
 */
public class HospitalInfo {
    private String name="", address="", phone="", email="", website="", description="";

    public String getName()        { return name; }
    public String getAddress()     { return address; }
    public String getPhone()       { return phone; }
    public String getEmail()       { return email; }
    public String getWebsite()     { return website; }
    public String getDescription() { return description; }

    public void setName(String s)        { name = nz(s); }
    public void setAddress(String s)     { address = nz(s); }
    public void setPhone(String s)       { phone = nz(s); }
    public void setEmail(String s)       { email = nz(s); }
    public void setWebsite(String s)     { website = nz(s); }
    public void setDescription(String s) { description = nz(s); }

    public String toTxtRow() {
        return esc(name)+","+esc(address)+","+esc(phone)+","+esc(email)+","+esc(website)+","+esc(description);
    }
    public static HospitalInfo fromTxtRow(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] p = split(line, 6);
        if (p == null) return null;
        HospitalInfo h = new HospitalInfo();
        h.setName(p[0]); h.setAddress(p[1]); h.setPhone(p[2]);
        h.setEmail(p[3]); h.setWebsite(p[4]); h.setDescription(p[5]);
        return h;
    }

    private static String nz(String s){ return s==null ? "" : s.trim(); }
    private static String esc(String s){
        if (s==null) return "";
        boolean q = s.contains(",")||s.contains("\"")||s.contains("\n")||s.contains("\r");
        String t = s.replace("\"","\"\"");
        return q ? ("\""+t+"\"") : t;
    }
    private static String[] split(String line, int expected){
        java.util.List<String> out = new java.util.ArrayList<>(expected);
        StringBuilder cur = new StringBuilder(); boolean inQ=false;
        for (int i=0;i<line.length();i++){
            char ch=line.charAt(i);
            if (inQ){
                if (ch=='"' && i+1<line.length() && line.charAt(i+1)=='"'){ cur.append('"'); i++; }
                else if (ch=='"'){ inQ=false; } else cur.append(ch);
            } else {
                if (ch==','){ out.add(cur.toString()); cur.setLength(0); }
                else if (ch=='"'){ inQ=true; } else cur.append(ch);
            }
        }
        out.add(cur.toString());
        if (out.size()!=expected) return null;
        return out.toArray(new String[0]);
    }
}