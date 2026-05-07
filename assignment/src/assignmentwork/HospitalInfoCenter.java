/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package assignmentwork;

import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

// If not already:
import assignmentwork.HospitalInfo;
import assignmentwork.HospitalInfoData;

/**
 *
 * @author ASUS
 */
public class HospitalInfoCenter extends javax.swing.JFrame {
    private TableRowSorter<DefaultTableModel> sorter;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(HospitalInfoCenter.class.getName());

    /**
     * Creates new form hospitalserviceoverview
     */
    public HospitalInfoCenter() {
         initComponents();
        setLocationRelativeTo(null);
        loadVisitorTable();
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVisitor = new javax.swing.JTable();
        btnpatientlogout = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        txtSearch = new javax.swing.JTextField();
        txtFilter = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 255, 255));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel1.setText("Hospital Info Center");

        tblVisitor.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblVisitor);

        btnpatientlogout.setText("BACK");
        btnpatientlogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnpatientlogoutActionPerformed(evt);
            }
        });

        jButton1.setText("Search");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Filter");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnpatientlogout)
                .addGap(168, 168, 168))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(124, 124, 124)
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(228, 228, 228)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 646, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(301, 301, 301)
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(47, 47, 47)
                        .addComponent(jButton1)
                        .addGap(151, 151, 151)
                        .addComponent(txtFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(48, 48, 48)
                        .addComponent(jButton2))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(441, 441, 441)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(318, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnpatientlogout)
                .addGap(29, 29, 29)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 396, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(52, 52, 52)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2))
                .addContainerGap(252, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(229, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(152, 152, 152))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(115, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnpatientlogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnpatientlogoutActionPerformed
        GuestScreen guest = new GuestScreen();
    guest.setVisible(true);
    this.dispose(); // better than hide(), it closes current frame
    }//GEN-LAST:event_btnpatientlogoutActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
    String keyword = (txtSearch.getText() == null) ? "" : txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }
        String quoted = java.util.regex.Pattern.quote(keyword);
        java.util.List<RowFilter<Object,Object>> filters = new java.util.ArrayList<>();
        int colCount = tblVisitor.getModel().getColumnCount();
        for (int c = 0; c < colCount; c++) {
            filters.add(RowFilter.regexFilter("(?i)" + quoted, c));
        }
        sorter.setRowFilter(RowFilter.orFilter(filters));

    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
   String filter = (txtFilter.getText() == null) ? "" : txtFilter.getText().trim();
        if (filter.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }
        String quoted = java.util.regex.Pattern.quote(filter);
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + quoted, 1));
    }//GEN-LAST:event_jButton2ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new HospitalInfoCenter().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnpatientlogout;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTable tblVisitor;
    private javax.swing.JTextField txtFilter;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
 private static String nz(String s) { return s == null ? "" : s; }

private void loadVisitorTable() {
    // Pull latest profile from TXT (ignore if file not there yet)
    try { HospitalInfoData.loadFromTxt(); } catch (Exception ignore) {}

    // Read current profile
    HospitalInfo hi = HospitalInfoData.info;

    // Build rows: first the profile (what Admin amends), then the static visitor info
    java.util.List<Object[]> rows = new java.util.ArrayList<>();

    rows.add(new Object[] {"🏥", "Hospital Name",    hi == null ? "" : nz(hi.getName())});
    rows.add(new Object[] {"📍", "Address",         hi == null ? "" : nz(hi.getAddress())});
    rows.add(new Object[] {"☎️", "Phone",           hi == null ? "" : nz(hi.getPhone())});
    rows.add(new Object[] {"✉️", "Email",           hi == null ? "" : nz(hi.getEmail())});
    rows.add(new Object[] {"🌐", "Website",         hi == null ? "" : nz(hi.getWebsite())});
    rows.add(new Object[] {"📝", "About",           hi == null ? "" : nz(hi.getDescription())});

    // Spacer row (optional)
    rows.add(new Object[] {"", "", ""});

    // Visitor info (static)
    rows.add(new Object[] {"🕒", "Visiting Hours", "10:00 AM – 8:00 PM daily"});
    rows.add(new Object[] {"📋", "Visitor Guidelines", "Max 2 visitors, no outside food, no children under 12"});
    rows.add(new Object[] {"🧼", "Safety Measures", "Masks required, hand sanitizers available"});
    rows.add(new Object[] {"🚫", "Prohibited Items", "No smoking, alcohol, or weapons"});
    rows.add(new Object[] {"🅿️", "Parking Info", "Lot A: Free / Lot B: RM2 per hour"});
    rows.add(new Object[] {"☕", "Cafeteria Info", "Ground floor, open 7 AM–9 PM"});
    rows.add(new Object[] {"🏨", "Nearby Hotels", "ABC Hotel (2 min walk), RM90/night"});
    rows.add(new Object[] {"📞", "Emergency Contact", "+603-1234-5678"});
    rows.add(new Object[] {"🧑‍⚕️", "Staff Assistance", "Ask help from front desk or ward nurses for visitor inquiries."});
    rows.add(new Object[] {"🏷️", "Visitor Pass Policy", "All visitors must wear a visitor ID badge during the visit."});
    rows.add(new Object[] {"🚪", "Entry/Exit Policy", "Use Main Entrance only; other doors are staff-restricted."});
    rows.add(new Object[] {"🚻", "Public Facilities", "Toilets available on every floor, near lifts."});
    rows.add(new Object[] {"👨‍👩‍👧", "Family Waiting Area", "Available in ICU, Surgery Wing – max 3 persons."});
    rows.add(new Object[] {"📶", "Wi-Fi Availability", "Free Wi-Fi: SSID HospitalGuest, Password healing123"});
    rows.add(new Object[] {"🧘", "Quiet Hours", "1–3 PM and 9 PM–7 AM — keep noise low."});
    rows.add(new Object[] {"🦽", "Accessibility", "Wheelchairs and elevators available."});
    rows.add(new Object[] {"🧑‍⚖️", "Privacy", "Patient privacy protected — no recording/photos."});

    String[] cols = {"Icon", "Topic", "Description"};
    javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    for (Object[] r : rows) model.addRow(r);

    tblVisitor.setModel(model);
    tblVisitor.setRowHeight(24);

    sorter = new javax.swing.table.TableRowSorter<>(model);
    tblVisitor.setRowSorter(sorter);
}

}
