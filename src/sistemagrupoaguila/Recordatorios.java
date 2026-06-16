/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package sistemagrupoaguila;
import java.awt.Color;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
/**
 *
 * @author alber
 */
public class Recordatorios extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Recordatorios.class.getName());
 // ✅ Variable para guardar la ventana del Menú Principal
    private javax.swing.JFrame menuAnterior;
    /**
     * Creates new form Recordatorios
     */
     /**
     * ✅ Constructor MODIFICADO: Recibe el menú que lo abrió
     */
    public Recordatorios(javax.swing.JFrame menuAnterior) {
        initComponents();
        this.setLocationRelativeTo(null);
        this.menuAnterior = menuAnterior; // Guardamos la referencia
        diseñarTabla(); 
        cargarAlertas(); 
    }
    public Recordatorios() {
        initComponents();
        this.setLocationRelativeTo(null);
           diseñarTabla(); // Diseño igual al resto del sistema
        cargarAlertas(); // Cargamos todo al abrir
    }
/**
     * Diseño visual: colores, fuentes, centrado (igual a tus otras ventanas)
     */
    private void diseñarTabla() {
        jTable1.setRowHeight(28);
        jTable1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        jTable1.setSelectionBackground(new Color(94, 33, 41));
        jTable1.setSelectionForeground(Color.WHITE);
        jTable1.setGridColor(new Color(200, 200, 200));

        JTableHeader header = jTable1.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(94, 33, 41));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);

        // Centrar todo el texto de la tabla
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(DefaultTableCellRenderer.CENTER);
        for (int i = 0; i < jTable1.getColumnCount(); i++) {
            jTable1.getColumnModel().getColumn(i).setCellRenderer(centro);
        }
        jTable1.setDefaultEditor(Object.class, null); // No editar
    }

    /**
     * Consulta la base de datos y trae lo que necesitamos revisar
     */
    private void cargarAlertas() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Nombre del Producto");
        modelo.addColumn("Stock Actual");
        modelo.addColumn("Stock Mínimo");
        modelo.addColumn("Estado");

        jTable1.setModel(modelo);

        Conexion conObj = new Conexion();
        Connection con = conObj.establecerConexion();

        // 📌 CONSULTA: Trae productos donde la cantidad actual es MENOR O IGUAL al mínimo
        String sql = "SELECT p.id_producto, p.nombre, i.stock_actual, i.stock_minimo "
                + "FROM inventario i "
                + "INNER JOIN productos p ON i.id_producto = p.id_producto "
                + "WHERE i.stock_actual <= i.stock_minimo "
                + "AND i.estado = 'Activo' "
                + "ORDER BY i.stock_actual ASC"; // Los que tienen menos salen primero

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            boolean hayAlertas = false;
            int contadorAlertas = 0;

            while (rs.next()) {
                hayAlertas = true;
                contadorAlertas++;

                int actual = rs.getInt("stock_actual");
                int minimo = rs.getInt("stock_minimo");
                String estado;

                // 🎨 Clasificamos el estado para que se vea claro
                if (actual <= 0) {
                    estado = "❌ AGOTADO";
                } else if (actual < minimo) {
                    estado = "⚠️ STOCK BAJO";
                } else {
                    estado = "✅ OK (Mínimo)";
                }

                Object[] fila = {
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    actual,
                    minimo,
                    estado
                };
                modelo.addRow(fila);
            }

            // ✅ MENSAJE SI TODO ESTÁ BIEN
            if (!hayAlertas) {
                JOptionPane.showMessageDialog(this,
                        "✅ ¡TODO EN ORDEN!\nNo hay productos con stock bajo o agotados.\nInventario al día.",
                        "Sistema Grupo Águila",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Cambiamos el título para avisar cuántos hay
                this.setTitle("⚠️ RECORDATORIOS - Hay " + contadorAlertas + " productos por revisar");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar alertas:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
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
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(94, 33, 41));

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

        jButton1.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\back.png")); // NOI18N
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 641, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 438, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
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
      // ✅ CÓDIGO CORRECTO PARA REGRESAR:
        if (menuAnterior != null) {
            menuAnterior.setVisible(true); // Volvemos a mostrar el MENÚ PRINCIPAL original
        }
        this.dispose(); // Cerramos esta ventana de Recordatorios definitivamente
                      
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
        java.awt.EventQueue.invokeLater(() -> new Recordatorios().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
