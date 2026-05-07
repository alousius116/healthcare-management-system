/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package assignmentwork;

import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;


/**
 *
 * @author ASUS
 */
public class hospitalserviceoverview extends javax.swing.JFrame {
    private TableRowSorter<DefaultTableModel> sorter;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(hospitalserviceoverview.class.getName());

    /**
     * Creates new form hospitalserviceoverview
     */
    public hospitalserviceoverview() {
        initComponents();
        setLocationRelativeTo(null); // 窗口居中
        // Column headers
// Column headers
String[] columnNames = {"Service Name", "Description"};

// Table data
String[][] data = {
    {"🩺 General Outpatient Services", "Consultations, checkups, and treatment for common illnesses."},
    {"👨‍⚕️ Specialist Clinics", "Consult with specialists such as cardiologists, dermatologists, etc."},
    {"🚨 Emergency Services", "24/7 emergency care for life-threatening conditions."},
    {"🏥 Inpatient Services", "Hospital stays for ongoing treatment and monitoring."},
    {"🔪 Surgical Services", "Minor and major surgical procedures."},
    {"🧪 Laboratory Tests", "Blood, urine, and other lab tests for diagnosis."},
    {"🩻 Medical Imaging", "X-rays, MRI, CT scans, ultrasound services."},
    {"🤰 Maternity Services", "Prenatal care, childbirth, and postnatal support."},
    {"💉 Vaccination Services", "Immunizations for diseases like flu, COVID-19, etc."},
    {"🧘 Rehabilitation Services", "Physical and occupational therapy for recovery."},
    {"🧠 Mental Health Counseling", "Support and therapy from psychologists or counselors."},
    {"🩺 Health Screening Packages", "Preventive checkups for early diagnosis."},
    {"👨‍👩‍👧 Family Medicine", "General healthcare for all age groups."},
    {"🦷 Dental Services", "Tooth care including cleaning, fillings, and extraction."},
    {"👵 Geriatric Services", "Special care for elderly patients."},
    {"🥗 Nutrition & Dietetic Services", "Personalized nutrition and diet advice."},

    // Additional services below:
    {"📱 Telemedicine Services", "Remote consultations via video or phone calls for patient convenience."},
    {"💊 Pharmacy Services", "On-site or partnered pharmacies to dispense prescribed medication."},
    {"🚑 Ambulance Services", "Emergency patient transport to and from the hospital."},
    {"🕊️ Palliative Care Services", "Specialized care for patients with serious illnesses to improve quality of life."},
    {"🔥 Pain Management Services", "Treatment programs to manage chronic or acute pain."},
    {"🧰 Occupational Therapy", "Helps patients regain skills needed for daily living after illness/injury."},
    {"🗣️ Speech and Language Therapy", "Therapy for patients with speech, language, or swallowing disorders."},
    {"🍽️ Dietary & Meal Services", "Nutrition planning and in-patient meal delivery tailored to dietary needs."},
    {"🤝 Patient Advocacy Services", "Support and guidance to help patients understand their rights and services."},
    {"🕯️ Spiritual Care Services", "Chaplaincy or religious support services for patients and families."},
    {"🧾 Medical Social Services", "Emotional, social, and financial support services for patients in need."},
    {"🧪 Clinical Trials & Research", "Opportunities for patients to participate in new medical research and trials."},
    {"📚 Health Education & Workshops", "Educational sessions about chronic illness, wellness, or post-discharge care."},
    {"🏡 Home Health Services", "Follow-up care or nursing assistance provided at the patient’s home."},
    {"🦠 Infection Control Services", "Programs to prevent and manage infections in the hospital environment."},
    {"📁 Medical Records Services", "Assistance with accessing or managing personal health records."}
};


// Set non-editable model
DefaultTableModel model = new DefaultTableModel(data, columnNames) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};
tblHospitalServices.setModel(model);
tblHospitalServices.setRowHeight(24);
sorter = new TableRowSorter<>((DefaultTableModel) tblHospitalServices.getModel());
tblHospitalServices.setRowSorter(sorter);


 
    }



    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblHospitalServices = new javax.swing.JTable();
        btnpatientlogout = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        txtsearch = new javax.swing.JTextField();
        txtFilter = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(153, 255, 255));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel1.setText(" Hospital Services Overview");

        tblHospitalServices.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblHospitalServices);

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
                        .addGap(421, 421, 421)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(228, 228, 228)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 646, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(301, 301, 301)
                        .addComponent(txtsearch, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(47, 47, 47)
                        .addComponent(jButton1)
                        .addGap(151, 151, 151)
                        .addComponent(txtFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(48, 48, 48)
                        .addComponent(jButton2)))
                .addContainerGap(318, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(btnpatientlogout)
                .addGap(29, 29, 29)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 396, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(52, 52, 52)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(txtsearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
// Search button
String keyword = (txtsearch.getText() == null) ? "" : txtsearch.getText().trim();
if (keyword.isEmpty()) {
    sorter.setRowFilter(null);
} else {
    java.util.List<RowFilter<Object,Object>> filters = new java.util.ArrayList<>();
    String quoted = java.util.regex.Pattern.quote(keyword);
    filters.add(RowFilter.regexFilter("(?i)" + quoted, 0));
    filters.add(RowFilter.regexFilter("(?i)" + quoted, 1));
    sorter.setRowFilter(RowFilter.orFilter(filters));
}

    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
// Filter button (Service Name only)
String filter = (txtFilter.getText() == null) ? "" : txtFilter.getText().trim();
if (filter.isEmpty()) {
    sorter.setRowFilter(null);
} else {
    String quoted = java.util.regex.Pattern.quote(filter);
    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + quoted, 0));
}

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
        java.awt.EventQueue.invokeLater(() -> new hospitalserviceoverview().setVisible(true));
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
    private javax.swing.JTable tblHospitalServices;
    private javax.swing.JTextField txtFilter;
    private javax.swing.JTextField txtsearch;
    // End of variables declaration//GEN-END:variables
}
