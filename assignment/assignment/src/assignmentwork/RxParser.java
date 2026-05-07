/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignmentwork;

import java.util.*;
import java.util.regex.*;

/**
 *
 * @author ASUS
 */
public class RxParser {
     public static class Item { public String name; public int qty; }

    private static final Pattern P = Pattern.compile("^\\s*(.+?)\\s*(?:[,]|(?:\\s*[xX*\\-]\\s*)|(\\s+))?\\s*(\\d+)?\\s*$");

    public static List<Item> parse(String text) {
        List<Item> out = new ArrayList<>();
        if (text == null) return out;
        for (String line : text.split("\\r?\\n")) {
            String t = line.trim();
            if (t.isEmpty()) continue;
            Matcher m = P.matcher(t);
            if (!m.matches()) continue;
            String name = m.group(1).trim();
            String qStr = m.group(3);
            int qty = 1;
            try { if (qStr != null) qty = Integer.parseInt(qStr.trim()); } catch (Exception ignore) {}
            if (!name.isEmpty() && qty > 0) {
                Item it = new Item(); it.name = name; it.qty = qty; out.add(it);
            }
        }
        return out;
    }
}
