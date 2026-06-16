/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package sistemagrupoaguila;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.text.SimpleDateFormat;
import java.util.Date;
/**
 *
 * @author alber
 */
public class Inventario extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Inventario.class.getName());
// 📌 DATOS DE CONEXIÓN (LOS MISMOS QUE YA TIENES)
    private final String URL = "jdbc:mysql://localhost:3306/GrupoAguila";
    private final String USUARIO = "root";
    private final String CONTRASEÑA = "jared113";
    /**
     * Creates new form Inventario
     */
    // ✅ VARIABLE NUEVA: Para guardar el Menú Principal que lo abrió
    private javax.swing.JFrame menuAnterior;

    /**
     * ✅ CONSTRUCTOR MODIFICADO: Recibe la ventana anterior
     */
    public Inventario(javax.swing.JFrame menuAnterior) {
        initComponents();
        this.setLocationRelativeTo(null);
        this.menuAnterior = menuAnterior; // Guardamos la referencia
        configurarVentana();
        cargarInventario(""); // Cargar todo al inicio
        configurarBuscador();
    }
    public Inventario() {
        initComponents();
         this.setLocationRelativeTo(null);
        configurarVentana();
        cargarInventario(""); // Cargar todo al inicio
        configurarBuscador();
    }
// 📌 CONFIGURACIÓN INICIAL
    private void configurarVentana() {
        // Textos de botones
        btnagregar.setText("Agregar Producto");
        btneditar.setText("Editar Datos");
        btnagregarmercancia.setText("Entrada Mercancía");
        btndesactivar.setText("Activar/Desactivar");
        btnvermovimientos.setText("Ver Movimientos");

        // Filtro de estado
        cbfiltroestado.removeAllItems();
        cbfiltroestado.addItem("Todos");
        cbfiltroestado.addItem("Activo");
        cbfiltroestado.addItem("Inactivo");
        cbfiltroestado.addItem("Agotado");

        // Nombres de columnas de la tabla
        String[] columnas = {"ID Inv", "ID Prod", "Código", "Nombre", "Stock Actual", "Mínimo", "Máximo", "Costo", "Precio Venta", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);
        jTable1.setModel(modelo);

        // Evento para filtrar al cambiar combobox
        cbfiltroestado.addActionListener(e -> {
            String filtro = cbfiltroestado.getSelectedItem().toString();
            if (filtro.equals("Todos")) cargarInventario("");
            else cargarInventario(filtro);
        });

        // Doble click para editar rápido
        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editarProducto();
            }
        });
    }

    // 📌 CARGAR DATOS EN LA TABLA
    private void cargarInventario(String filtroEstado) {
        DefaultTableModel modelo = (DefaultTableModel) jTable1.getModel();
        modelo.setRowCount(0); // Limpiar tabla

        Conexion conObj = new Conexion();
        Connection con = conObj.establecerConexion();

        // Consulta que une inventario con productos para traer el nombre
        String sql = "SELECT i.id_inventario, i.id_producto, i.codigo_barras, p.nombre, i.stock_actual, i.stock_minimo, i.stock_maximo, i.costo_unitario, i.precio_venta, i.estado "
                + "FROM inventario i "
                + "INNER JOIN productos p ON i.id_producto = p.id_producto ";

        // Agregar filtro si no es "Todos"
        if (!filtroEstado.isEmpty() && !filtroEstado.equals("Todos")) {
            sql += "WHERE i.estado = ? ";
        }

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            if (!filtroEstado.isEmpty() && !filtroEstado.equals("Todos")) {
                ps.setString(1, filtroEstado);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] fila = {
                    rs.getInt("id_inventario"),
                    rs.getInt("id_producto"),
                    rs.getString("codigo_barras"),
                    rs.getString("nombre"),
                    rs.getInt("stock_actual"),
                    rs.getInt("stock_minimo"),
                    rs.getInt("stock_maximo"),
                    rs.getDouble("costo_unitario"),
                    rs.getDouble("precio_venta"),
                    rs.getString("estado")
                };
                modelo.addRow(fila);
            }

            // 📢 ALERTA DE STOCK BAJO
            verificarStockBajo();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar inventario:\n" + e);
        }
    }
    
    // 📌 BUSCADOR EN TIEMPO REAL
    private void configurarBuscador() {
        jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { buscar(jTextField1.getText().trim()); }
            @Override public void removeUpdate(DocumentEvent e) { buscar(jTextField1.getText().trim()); }
            @Override public void changedUpdate(DocumentEvent e) { buscar(jTextField1.getText().trim()); }
        });
    }

    private void buscar(String texto) {
        DefaultTableModel modeloOriginal = (DefaultTableModel) jTable1.getModel();
        DefaultTableModel modeloFiltrado = new DefaultTableModel(new String[]{"ID Inv", "ID Prod", "Código", "Nombre", "Stock Actual", "Mínimo", "Máximo", "Costo", "Precio Venta", "Estado"}, 0);

        for (int i = 0; i < modeloOriginal.getRowCount(); i++) {
            String idInv = modeloOriginal.getValueAt(i, 0).toString();
            String idProd = modeloOriginal.getValueAt(i, 1).toString();
            String codigo = modeloOriginal.getValueAt(i, 2) != null ? modeloOriginal.getValueAt(i, 2).toString().toLowerCase() : "";
            String nombre = modeloOriginal.getValueAt(i, 3).toString().toLowerCase();

            if (nombre.contains(texto.toLowerCase()) || codigo.contains(texto.toLowerCase()) || idProd.contains(texto) || idInv.contains(texto)) {
                modeloFiltrado.addRow(new Object[]{
                    modeloOriginal.getValueAt(i, 0), modeloOriginal.getValueAt(i, 1), modeloOriginal.getValueAt(i, 2),
                    modeloOriginal.getValueAt(i, 3), modeloOriginal.getValueAt(i, 4), modeloOriginal.getValueAt(i, 5),
                    modeloOriginal.getValueAt(i, 6), modeloOriginal.getValueAt(i, 7), modeloOriginal.getValueAt(i, 8),
                    modeloOriginal.getValueAt(i, 9)
                });
            }
        }
        jTable1.setModel(modeloFiltrado);
    }

    // 📌 ALERTA STOCK BAJO
    private void verificarStockBajo() {
        Conexion conObj = new Conexion();
        Connection con = conObj.establecerConexion();
        int cantidadBajos = 0;
        try {
            PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) AS total FROM inventario WHERE stock_actual <= stock_minimo AND estado = 'Activo'");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) cantidadBajos = rs.getInt("total");

            if (cantidadBajos > 0) {
                JOptionPane.showMessageDialog(this, "⚠️ ATENCIÓN: Hay " + cantidadBajos + " productos con stock bajo o agotado", "ALERTA DE INVENTARIO", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {}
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
        jTextField1 = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btnagregar = new javax.swing.JButton();
        btneditar = new javax.swing.JButton();
        btnagregarmercancia = new javax.swing.JButton();
        btndesactivar = new javax.swing.JButton();
        cbfiltroestado = new javax.swing.JComboBox<>();
        btnvermovimientos = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(94, 33, 41));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Buscar:");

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

        btnagregar.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\agregar.png")); // NOI18N
        btnagregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnagregarActionPerformed(evt);
            }
        });

        btneditar.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\edit.png")); // NOI18N
        btneditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneditarActionPerformed(evt);
            }
        });

        btnagregarmercancia.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\agregarmercancia.png")); // NOI18N
        btnagregarmercancia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnagregarmercanciaActionPerformed(evt);
            }
        });

        btndesactivar.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\desactivar.png")); // NOI18N
        btndesactivar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btndesactivarActionPerformed(evt);
            }
        });

        cbfiltroestado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnvermovimientos.setText("Ver movimientos");
        btnvermovimientos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnvermovimientosActionPerformed(evt);
            }
        });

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
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 276, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(62, 62, 62)
                        .addComponent(cbfiltroestado, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(28, 28, 28))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 754, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnagregarmercancia, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(btnagregar, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btneditar, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btndesactivar, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(20, Short.MAX_VALUE))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnvermovimientos)
                .addGap(373, 373, 373))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbfiltroestado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 357, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(btnagregar, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addComponent(btneditar, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(27, 27, 27)
                        .addComponent(btnagregarmercancia, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(36, 36, 36)
                        .addComponent(btndesactivar, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(btnvermovimientos)
                .addContainerGap(21, Short.MAX_VALUE))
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

    private void btnagregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnagregarActionPerformed
         AdmiProducto ventanaAgregar = new AdmiProducto();
ventanaAgregar.setVisible(true);
ventanaAgregar.setLocationRelativeTo(null);
this.dispose(); // Cierra esta ventana y abre la de agregar
    }//GEN-LAST:event_btnagregarActionPerformed

    private void btneditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneditarActionPerformed
        editarProducto();
    }                                         

    private void editarProducto() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) { JOptionPane.showMessageDialog(this, "Selecciona un producto primero"); return; }

        int idInventario = Integer.parseInt(jTable1.getValueAt(fila, 0).toString());
        String codigo = JOptionPane.showInputDialog("Editar Código de Barras:", jTable1.getValueAt(fila, 2));
        String min = JOptionPane.showInputDialog("Stock Mínimo:", jTable1.getValueAt(fila, 5));
        String max = JOptionPane.showInputDialog("Stock Máximo:", jTable1.getValueAt(fila, 6));
        String costo = JOptionPane.showInputDialog("Costo Unitario:", jTable1.getValueAt(fila, 7));
        String precio = JOptionPane.showInputDialog("Precio Venta:", jTable1.getValueAt(fila, 8));

        if (codigo == null || min == null || max == null || costo == null || precio == null) return;

        Conexion conObj = new Conexion();
        Connection con = conObj.establecerConexion();
        try {
            String sql = "UPDATE inventario SET codigo_barras=?, stock_minimo=?, stock_maximo=?, costo_unitario=?, precio_venta=? WHERE id_inventario=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, codigo);
            ps.setInt(2, Integer.parseInt(min));
            ps.setInt(3, Integer.parseInt(max));
            ps.setDouble(4, Double.parseDouble(costo));
            ps.setDouble(5, Double.parseDouble(precio));
            ps.setInt(6, idInventario);
            ps.executeUpdate();

            // GUARDAR MOVIMIENTO
            registrarMovimiento(
                    Integer.parseInt(jTable1.getValueAt(fila, 1).toString()),
                    "Ajuste",
                    0,
                    "Edición de datos: Costo/Precio/Límites"
            );

            JOptionPane.showMessageDialog(this, "Datos actualizados correctamente");
            cargarInventario(cbfiltroestado.getSelectedItem().toString());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btneditarActionPerformed

    private void btnagregarmercanciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnagregarmercanciaActionPerformed
         int fila = jTable1.getSelectedRow();
        if (fila == -1) { JOptionPane.showMessageDialog(this, "Selecciona un producto primero"); return; }

        int idInventario = Integer.parseInt(jTable1.getValueAt(fila, 0).toString());
        int idProducto = Integer.parseInt(jTable1.getValueAt(fila, 1).toString());
        String nombre = jTable1.getValueAt(fila, 3).toString();
        int stockActual = Integer.parseInt(jTable1.getValueAt(fila, 4).toString());

        String cantidadStr = JOptionPane.showInputDialog("Producto: " + nombre + "\nStock actual: " + stockActual + "\nIngresar cantidad a agregar:");
        if (cantidadStr == null || cantidadStr.trim().isEmpty()) return;

        try {
            int cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0) { JOptionPane.showMessageDialog(this, "Cantidad inválida"); return; }

            Conexion conObj = new Conexion();
            Connection con = conObj.establecerConexion();

            // ACTUALIZAR STOCK
            String sqlUpdate = "UPDATE inventario SET stock_actual = stock_actual + ?, estado = 'Activo' WHERE id_inventario = ?";
            PreparedStatement psUpd = con.prepareStatement(sqlUpdate);
            psUpd.setInt(1, cantidad);
            psUpd.setInt(2, idInventario);
            psUpd.executeUpdate();

            // ACTUALIZAR TAMBIÉN EN TU TABLA PRODUCTOS (PARA QUE VENTA FUNCIONE IGUAL)
            String sqlProd = "UPDATE productos SET stock = stock + ? WHERE id_producto = ?";
            PreparedStatement psProd = con.prepareStatement(sqlProd);
            psProd.setInt(1, cantidad);
            psProd.setInt(2, idProducto);
            psProd.executeUpdate();

            // GUARDAR MOVIMIENTO
            registrarMovimiento(idProducto, "Entrada", cantidad, "Ingreso de mercancía por compra");

            JOptionPane.showMessageDialog(this, "Se agregaron " + cantidad + " unidades\nNuevo stock: " + (stockActual + cantidad));
            cargarInventario(cbfiltroestado.getSelectedItem().toString());

        } catch (NumberFormatException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btnagregarmercanciaActionPerformed

    private void btndesactivarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btndesactivarActionPerformed
       int fila = jTable1.getSelectedRow();
        if (fila == -1) { JOptionPane.showMessageDialog(this, "Selecciona un producto primero"); return; }

        int idInventario = Integer.parseInt(jTable1.getValueAt(fila, 0).toString());
        int idProducto = Integer.parseInt(jTable1.getValueAt(fila, 1).toString());
        String estadoActual = jTable1.getValueAt(fila, 9).toString();
        String nuevoEstado = estadoActual.equals("Activo") ? "Inactivo" : "Activo";

        Conexion conObj = new Conexion();
        Connection con = conObj.establecerConexion();
        try {
            String sql = "UPDATE inventario SET estado = ? WHERE id_inventario = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idInventario);
            ps.executeUpdate();

            registrarMovimiento(idProducto, "Ajuste", 0, "Cambio de estado a: " + nuevoEstado);

            JOptionPane.showMessageDialog(this, "Estado cambiado a: " + nuevoEstado);
            cargarInventario(cbfiltroestado.getSelectedItem().toString());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }   
    }//GEN-LAST:event_btndesactivarActionPerformed

    private void btnvermovimientosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnvermovimientosActionPerformed
         // ✅ CONFIGURADO CORRECTAMENTE: Enviamos la ventana actual para no perder el flujo
    Ver_movimientosinven ventanaMov = new Ver_movimientosinven(this); 
    ventanaMov.setVisible(true);
    this.setVisible(false); // Ocultamos inventario mientras vemos movimientos
    }//GEN-LAST:event_btnvermovimientosActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // ✅ CÓDIGO CORREGIDO PARA REGRESAR SIN DUPLICAR
        if (menuAnterior != null) {
            menuAnterior.setVisible(true); // Volvemos a mostrar el MENÚ PRINCIPAL ORIGINAL
        }
        this.dispose(); // Cerramos esta ventana
    }//GEN-LAST:event_jButton1ActionPerformed
 // 📌 FUNCIÓN COMÚN: GUARDAR MOVIMIENTO
    private void registrarMovimiento(int idProducto, String tipo, int cantidad, String motivo) {
        Conexion conObj = new Conexion();
        Connection con = conObj.establecerConexion();
        try {
            String sql = "INSERT INTO movimientos_inventario (id_producto, tipo_movimiento, cantidad, motivo, fecha_movimiento, id_usuario) "
                    + "VALUES (?, ?, ?, ?, NOW(), ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idProducto);
            ps.setString(2, tipo);
            ps.setInt(3, cantidad);
            ps.setString(4, motivo);
            ps.setInt(5, MenuPrincipal.idUsuarioActual); // ✅ USA TU VARIABLE QUE YA TIENES
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error guardando movimiento: " + e.getMessage());
        }
    }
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
        java.awt.EventQueue.invokeLater(() -> new Inventario().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnagregar;
    private javax.swing.JButton btnagregarmercancia;
    private javax.swing.JButton btndesactivar;
    private javax.swing.JButton btneditar;
    private javax.swing.JButton btnvermovimientos;
    private javax.swing.JComboBox<String> cbfiltroestado;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
