/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package sistemagrupoaguila;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
/**
 *
 * @author alber
 */
public class ReporteVentas extends javax.swing.JFrame {
    
     // 📌 DATOS DE CONEXIÓN (IGUAL QUE EN TUS OTRAS CLASES)
    private final String URL = "jdbc:mysql://localhost:3306/GrupoAguila";
    private final String USUARIO = "root";
    private final String CONTRASEÑA = "jared113";
    

    private javax.swing.JFrame menuAnterior;

    /**
     * Creates new form ReporteVentas
     */
    public ReporteVentas(javax.swing.JFrame menuAnterior) {
        initComponents();
        this.setLocationRelativeTo(null);
        this.menuAnterior = menuAnterior;
        this.setTitle("Reporte de Ventas y Ganancias");
        cargarResumen(); // Cargar datos al abrir
    }

    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ReporteVentas.class.getName());

    /**
     * Creates new form ReporteVentas
     */
    public ReporteVentas() {
        initComponents();
         this.setLocationRelativeTo(null);
        cargarResumen();
    }
  // 📌 FUNCIÓN PRINCIPAL: CALCULAR TOTALES Y GANANCIAS
    private void cargarResumen() {
        Connection con = null;
        try {
            Conexion conObj = new Conexion();
            con = conObj.establecerConexion();

            // ==============================================
            // 🔹 1. REPORTE DEL DÍA DE HOY
            // ==============================================
            String sqlDia = "SELECT " +
                    "COALESCE(SUM(dv.cantidad * dv.precio_unitario), 0) AS total_venta, " +
                    "COALESCE(SUM((dv.precio_unitario - p.costo) * dv.cantidad), 0) AS ganancia " +
                    "FROM detalle_venta dv " +
                    "JOIN productos p ON dv.id_producto = p.id_producto " +
                    "JOIN ventas v ON dv.id_venta = v.id_venta " +
                    "WHERE DATE(v.fecha) = CURDATE()";

            PreparedStatement psDia = con.prepareStatement(sqlDia);
            ResultSet rsDia = psDia.executeQuery();
            if (rsDia.next()) {
                lblTotalDia.setText("Total Día: $" + String.format("%.2f", rsDia.getDouble("total_venta")));
                lblGananciaDia.setText("Ganancia Día: $" + String.format("%.2f", rsDia.getDouble("ganancia")));
            }

            // ==============================================
            // 🔹 2. REPORTE DEL MES ACTUAL
            // ==============================================
            String sqlMes = "SELECT " +
                    "COALESCE(SUM(dv.cantidad * dv.precio_unitario), 0) AS total_venta, " +
                    "COALESCE(SUM((dv.precio_unitario - p.costo) * dv.cantidad), 0) AS ganancia " +
                    "FROM detalle_venta dv " +
                    "JOIN productos p ON dv.id_producto = p.id_producto " +
                    "JOIN ventas v ON dv.id_venta = v.id_venta " +
                    "WHERE MONTH(v.fecha) = MONTH(CURDATE()) AND YEAR(v.fecha) = YEAR(CURDATE())";

            PreparedStatement psMes = con.prepareStatement(sqlMes);
            ResultSet rsMes = psMes.executeQuery();
            if (rsMes.next()) {
                lblTotalMes.setText("Total Mes: $" + String.format("%.2f", rsMes.getDouble("total_venta")));
                lblGananciaMes.setText("Ganancia Mes: $" + String.format("%.2f", rsMes.getDouble("ganancia")));
            }

            // ==============================================
            // 🔹 3. REPORTE DEL AÑO ACTUAL
            // ==============================================
            String sqlAño = "SELECT " +
                    "COALESCE(SUM(dv.cantidad * dv.precio_unitario), 0) AS total_venta, " +
                    "COALESCE(SUM((dv.precio_unitario - p.costo) * dv.cantidad), 0) AS ganancia " +
                    "FROM detalle_venta dv " +
                    "JOIN productos p ON dv.id_producto = p.id_producto " +
                    "JOIN ventas v ON dv.id_venta = v.id_venta " +
                    "WHERE YEAR(v.fecha) = YEAR(CURDATE())";

            PreparedStatement psAño = con.prepareStatement(sqlAño);
            ResultSet rsAño = psAño.executeQuery();
            if (rsAño.next()) {
                lblTotalAño.setText("Total Año: $" + String.format("%.2f", rsAño.getDouble("total_venta")));
                lblGananciaAño.setText("Ganancia Año: $" + String.format("%.2f", rsAño.getDouble("ganancia")));
            }

            // ==============================================
            // 🔹 4. CARGAR HISTORIAL DETALLADO DE VENTAS EN LA TABLA
            // ==============================================
            cargarHistorialVentas(con);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al generar reporte: " + e.getMessage());
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) { }
        }
    }

    // 📌 CARGAR LISTA DE TODAS LAS VENTAS REALIZADAS EN jTable1
    private void cargarHistorialVentas(Connection con) throws SQLException {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID Venta");
        modelo.addColumn("Fecha");
        modelo.addColumn("Total Venta");
        modelo.addColumn("Ganancia");

        String sql = "SELECT v.id_venta, v.fecha, v.total, " +
                "COALESCE(SUM((dv.precio_unitario - p.costo) * dv.cantidad), 0) AS ganancia " +
                "FROM ventas v " +
                "LEFT JOIN detalle_venta dv ON v.id_venta = dv.id_venta " +
                "LEFT JOIN productos p ON dv.id_producto = p.id_producto " +
                "GROUP BY v.id_venta ORDER BY v.fecha DESC";

        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Object[] fila = {
                    rs.getInt("id_venta"),
                    new SimpleDateFormat("dd/MM/yyyy").format(rs.getDate("fecha")),
                    "$ " + String.format("%.2f", rs.getDouble("total")),
                    "$ " + String.format("%.2f", rs.getDouble("ganancia"))
            };
            modelo.addRow(fila);
        }

        jTable1.setModel(modelo);
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblTotalDia = new javax.swing.JLabel();
        lblGananciaDia = new javax.swing.JLabel();
        lblTotalMes = new javax.swing.JLabel();
        lblTotalAño = new javax.swing.JLabel();
        lblGananciaAño = new javax.swing.JLabel();
        lblGananciaMes = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(94, 33, 41));

        lblTotalDia.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        lblTotalDia.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalDia.setText("Total Dia:");

        lblGananciaDia.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        lblGananciaDia.setForeground(new java.awt.Color(255, 255, 255));
        lblGananciaDia.setText("Ganancia Dia:");

        lblTotalMes.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        lblTotalMes.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalMes.setText("Total Mes:");

        lblTotalAño.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        lblTotalAño.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalAño.setText("Total Año:");

        lblGananciaAño.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        lblGananciaAño.setForeground(new java.awt.Color(255, 255, 255));
        lblGananciaAño.setText("Ganancia Año: ");

        lblGananciaMes.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        lblGananciaMes.setForeground(new java.awt.Color(255, 255, 255));
        lblGananciaMes.setText("Ganancia Mes:");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(jTable1);

        jButton1.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Documentos\\NetBeansProjects\\SistemaGrupoAguila\\Imagenes\\back.png")); // NOI18N
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblGananciaDia, javax.swing.GroupLayout.PREFERRED_SIZE, 277, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblTotalMes, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblGananciaMes, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblTotalAño, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(lblGananciaAño, javax.swing.GroupLayout.DEFAULT_SIZE, 256, Short.MAX_VALUE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblTotalDia, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(15, 15, 15))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 676, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTotalDia))
                .addGap(7, 7, 7)
                .addComponent(lblGananciaDia)
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblTotalAño)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblTotalMes)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblGananciaAño)
                            .addComponent(lblGananciaMes))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
         if (menuAnterior != null) {
            menuAnterior.setVisible(true);
        }
        this.dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new ReporteVentas().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblGananciaAño;
    private javax.swing.JLabel lblGananciaDia;
    private javax.swing.JLabel lblGananciaMes;
    private javax.swing.JLabel lblTotalAño;
    private javax.swing.JLabel lblTotalDia;
    private javax.swing.JLabel lblTotalMes;
    // End of variables declaration//GEN-END:variables
}
