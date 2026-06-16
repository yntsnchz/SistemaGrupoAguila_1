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
public class Ver_movimientosinven extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Ver_movimientosinven.class.getName());

    /**
     * Creates new form Ver_movimientosinven
     */
     // ✅ Variable para recordar de dónde venimos
    private javax.swing.JFrame ventanaAnterior;

    /**
     * ✅ Constructor que RECIBE la ventana anterior (LO USAS DESDE INVENTARIO)
     * 🔴 AQUÍ ESTABA EL ERROR: Faltaba llamar a cargarMovimientos()
     */
    public Ver_movimientosinven(javax.swing.JFrame ventanaAnterior) {
        initComponents();
        this.setLocationRelativeTo(null);
        this.ventanaAnterior = ventanaAnterior; // Guardamos referencia
        diseñarTabla(); // Diseño visual
        cargarMovimientos(); // ✅ AHORA SÍ: Cargamos los datos obligatoriamente
    
         
    }

    public Ver_movimientosinven() {
        initComponents();
         this.setLocationRelativeTo(null); // Centrar ventana
        diseñarTabla(); // Diseño bonito
         
         cargarMovimientos(); // ✅ AHORA SÍ: Cargamos los datos también aquí
    }
    /**
     * Diseño de la tabla: colores, centrado, fuentes
     */
    private void diseñarTabla() {
        // Altura de filas
        jTable1.setRowHeight(28);
        // Fuente
        jTable1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        // Color al seleccionar
        jTable1.setSelectionBackground(new Color(94, 33, 41));
        jTable1.setSelectionForeground(Color.WHITE);
        // Encabezado
        JTableHeader header = jTable1.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(94, 33, 41));
        header.setForeground(Color.WHITE);
        header.setOpaque(false);
        // Centrar todo el contenido
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(DefaultTableCellRenderer.CENTER);
        for (int i = 0; i < jTable1.getColumnCount(); i++) {
            jTable1.getColumnModel().getColumn(i).setCellRenderer(centro);
        }
        // No editar celdas
        jTable1.setDefaultEditor(Object.class, null);
    }
     /**
     * ✅ Método que carga los movimientos desde la base de datos
     * Asegúrate que este método esté bien escrito, tal cual lo tienes que funciona
     */
    private void cargarMovimientos() {
       DefaultTableModel modelo = new DefaultTableModel();
    modelo.addColumn("ID Mov");
    modelo.addColumn("ID Prod");
    modelo.addColumn("Producto");
    modelo.addColumn("Tipo");
    modelo.addColumn("Cantidad");
    modelo.addColumn("Motivo");
    modelo.addColumn("Fecha");
    modelo.addColumn("Usuario");

    jTable1.setModel(modelo);

    Conexion conObj = new Conexion();
    Connection con = conObj.establecerConexion();

    // ✅ CONSULTA CORRECTA
    String sql = "SELECT m.id_movimiento, m.id_producto, p.nombre, m.tipo_movimiento, m.cantidad, m.motivo, m.fecha_movimiento, u.usuario "
            + "FROM movimientos_inventario m "
            + "INNER JOIN productos p ON m.id_producto = p.id_producto "
            + "INNER JOIN usuarios u ON m.id_usuario = u.id_usuario "
            + "ORDER BY m.fecha_movimiento DESC";
    try {
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Object[] fila = {
                rs.getInt("id_movimiento"),
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getString("tipo_movimiento"),
                rs.getInt("cantidad"),
                rs.getString("motivo"),
                rs.getTimestamp("fecha_movimiento"),
                rs.getString("usuario") // ✅ ¡AQUÍ ESTABA EL ERROR! Cambié "nombre_usuario" por "usuario"
            };
            modelo.addRow(fila);
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error al cargar movimientos:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
    }

    /**
     * Carga TODOS los movimientos de la base de datos
     * Une la información de productos y usuarios para mostrar nombres
     */
    private void mostrarMovimientos() {
        DefaultTableModel modelo = new DefaultTableModel();
        // Definimos las columnas que vamos a mostrar
        modelo.addColumn("ID Mov");
        modelo.addColumn("Producto");
        modelo.addColumn("Tipo");
        modelo.addColumn("Cantidad");
        modelo.addColumn("Motivo");
        modelo.addColumn("Fecha y Hora");
        modelo.addColumn("Usuario");

        jTable1.setModel(modelo);

        Conexion conObj = new Conexion();
        Connection con = conObj.establecerConexion();

        // 📌 CONSULTA COMPLETA: Une movimientos con Productos y Usuarios
        // Así mostramos nombres en lugar de solo números de ID
      // ✅ CONSULTA CORREGIDA: Ya no buscamos nombre, solo el ID que SÍ existe
   // 🔴 CORREGIDO: Cambié 'u.nombre_usuario' por 'u.usuario' (que es como se llama en tu tabla)
    String sql = "SELECT m.id_movimiento, m.id_producto, p.nombre, m.tipo_movimiento, m.cantidad, m.motivo, m.fecha_movimiento, u.usuario "
            + "FROM movimientos_inventario m "
            + "INNER JOIN productos p ON m.id_producto = p.id_producto "
            + "INNER JOIN usuarios u ON m.id_usuario = u.id_usuario "
            + "ORDER BY m.fecha_movimiento DESC";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
    Object[] fila = {
        rs.getInt("id_movimiento"),
        rs.getString("nombre"), 
        rs.getString("tipo_movimiento"),
        rs.getInt("cantidad"),
        rs.getString("motivo"),
        rs.getTimestamp("fecha_movimiento"),
        rs.getString("usuario") // ✅ YA VA CORREGIDO: AHORA DICE "usuario"
    };
    modelo.addRow(fila);
}

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar movimientos:\n" + e.getMessage());
        }
    }

    /**
     * Filtra los movimientos según lo que escribas en el buscador
     */
    private void filtrarMovimientos(String texto) {
      DefaultTableModel modeloOriginal = (DefaultTableModel) jTable1.getModel();
        DefaultTableModel modeloFiltrado = new DefaultTableModel(
                new String[]{"ID Mov", "ID Prod", "Producto", "Tipo", "Cantidad", "Motivo", "Fecha", "Usuario"}, 0
        );

        for (int i = 0; i < modeloOriginal.getRowCount(); i++) {
            String producto = modeloOriginal.getValueAt(i, 2).toString().toLowerCase();
            String tipo = modeloOriginal.getValueAt(i, 3).toString().toLowerCase();
            String usuario = modeloOriginal.getValueAt(i, 7).toString().toLowerCase();

            if (producto.contains(texto.toLowerCase())
                    || tipo.contains(texto.toLowerCase())
                    || usuario.contains(texto.toLowerCase())) {

                modeloFiltrado.addRow(new Object[]{
                    modeloOriginal.getValueAt(i, 0),
                    modeloOriginal.getValueAt(i, 1),
                    modeloOriginal.getValueAt(i, 2),
                    modeloOriginal.getValueAt(i, 3),
                    modeloOriginal.getValueAt(i, 4),
                    modeloOriginal.getValueAt(i, 5),
                    modeloOriginal.getValueAt(i, 6),
                    modeloOriginal.getValueAt(i, 7)
                });
            }
        }
        jTable1.setModel(modeloFiltrado);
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
        jLabel1 = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(94, 33, 41));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Buscar:");

        txtBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarActionPerformed(evt);
            }
        });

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
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 370, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 211, Short.MAX_VALUE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1)
                        .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(46, Short.MAX_VALUE))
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

    private void txtBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarActionPerformed
       filtrarMovimientos(txtBuscar.getText());
    }//GEN-LAST:event_txtBuscarActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
     // ✅ REGRESAR CORRECTAMENTE: Volvemos a Inventario
        if (ventanaAnterior != null) {
            ventanaAnterior.setVisible(true); // Mostramos la ventana de inventario que ya estaba
        }
        this.dispose(); // Cerramos esta ventana de movimientos
                           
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
        java.awt.EventQueue.invokeLater(() -> new Ver_movimientosinven().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
