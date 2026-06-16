/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package sistemagrupoaguila;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Component;
import javax.swing.JTable;

/**
 *
 * @author alber
 */
public class AdmiProducto extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdmiProducto.class.getName());

    /**
     * Creates new form AdmiProducto
     */
    public AdmiProducto() {
        initComponents();
         this.setLocationRelativeTo(null);
diseñarTabla();
    mostrarProductos();
    }
/**
 * Muestra todos los productos registrados
 * en la tabla productos.
 */
private void mostrarProductos() {

    DefaultTableModel modelo = new DefaultTableModel();

    modelo.addColumn("ID");
    modelo.addColumn("Nombre");
    modelo.addColumn("Descripción");
    modelo.addColumn("Categoría");
    modelo.addColumn("Precio");
    modelo.addColumn("Stock");
    modelo.addColumn("Unidad");

    tabla1.setModel(modelo);

    Conexion conObj = new Conexion();
    Connection con = conObj.establecerConexion();

    String sql = "SELECT * FROM productos";

    try {

        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Object[] fila = {
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getString("categoria"),
                rs.getDouble("precio"),
                rs.getInt("stock"),
                rs.getString("unidad_medida")
            };

            modelo.addRow(fila);
        }

    } catch (Exception e) {

        JOptionPane.showMessageDialog(this,
                "Error al cargar productos\n" + e);

    }
}
/**
 * Personaliza el diseño de la JTable.
 */
private void diseñarTabla() {

    // Altura de filas
    tabla1.setRowHeight(30);

    // Fuente de la tabla
    tabla1.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    // Color al seleccionar
    tabla1.setSelectionBackground(new Color(164, 33, 41));
    tabla1.setSelectionForeground(Color.WHITE);

    // Encabezado
    JTableHeader header = tabla1.getTableHeader();

    header.setFont(new Font("Segoe UI", Font.BOLD, 14));

    header.setBackground(new Color(164, 33, 41));

    header.setForeground(Color.WHITE);

    header.setOpaque(false);

    // Centrar contenido
    DefaultTableCellRenderer centro =
            new DefaultTableCellRenderer();

    centro.setHorizontalAlignment(
            DefaultTableCellRenderer.CENTER);

    for (int i = 0;
            i < tabla1.getColumnCount();
            i++) {

        tabla1.getColumnModel()
                .getColumn(i)
                .setCellRenderer(centro);
    }

    // Evitar edición manual
    tabla1.setDefaultEditor(
            Object.class,
            null);
}
private void agregarProducto() {

    String nombre =
            JOptionPane.showInputDialog(this,
                    "Nombre del producto");

    String descripcion =
            JOptionPane.showInputDialog(this,
                    "Descripción");

    JComboBox<String> comboCategoria = new JComboBox<>();

comboCategoria.setEditable(true);

comboCategoria.addItem("Aluminio");
comboCategoria.addItem("Perfiles de Aluminio");
comboCategoria.addItem("Vidrio");
comboCategoria.addItem("Herrajes");
comboCategoria.addItem("Tornillería");
comboCategoria.addItem("Herramientas");
comboCategoria.addItem("Pinturas");
comboCategoria.addItem("Electricidad");
comboCategoria.addItem("Plomería");
comboCategoria.addItem("Construcción");
comboCategoria.addItem("Soldadura");
comboCategoria.addItem("Abrasivos");
comboCategoria.addItem("Seguridad Industrial");
comboCategoria.addItem("Adhesivos y Selladores");
comboCategoria.addItem("Cerraduras");
comboCategoria.addItem("Bisagras");
comboCategoria.addItem("Mallas");
comboCategoria.addItem("Tubos y Perfiles");
comboCategoria.addItem("Accesorios para Ventanas");
comboCategoria.addItem("Accesorios para Puertas");

int opcion = JOptionPane.showConfirmDialog(
        this,
        comboCategoria,
        "Seleccione una categoría",
        JOptionPane.OK_CANCEL_OPTION);

if (opcion != JOptionPane.OK_OPTION) {
    return;
}

String categoria =
        comboCategoria.getSelectedItem().toString();

    double precio = Double.parseDouble(
            JOptionPane.showInputDialog(this,
                    "Precio"));

    int stock = Integer.parseInt(
            JOptionPane.showInputDialog(this,
                    "Stock"));

    String unidad =
            JOptionPane.showInputDialog(this,
                    "Unidad de medida");

    Conexion conObj = new Conexion();
    Connection con = conObj.establecerConexion();

    
    /*String sql =
            "INSERT INTO productos "
            + "(nombre,descripcion,categoria,"
            + "precio,stock,unidad_medida) "
            + "VALUES (?,?,?,?,?,?)";*/

    try {
 con.setAutoCommit(false); // 🔴 DESACTIVAMOS AUTOCOMMIT AL INICIO

    // 📌 PASO 1: INSERTAR EN TABLA PRODUCTOS
    String sql = "INSERT INTO productos "
            + "(nombre,descripcion,categoria,"
            + "precio,stock,unidad_medida) "
            + "VALUES (?,?,?,?,?,?)";
    
        PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);

        ps.setString(1, nombre);
        ps.setString(2, descripcion);
        ps.setString(3, categoria);
        ps.setDouble(4, precio);
        ps.setInt(5, stock);
        ps.setString(6, unidad);

        ps.executeUpdate();

        // OBTENEMOS EL ID DEL PRODUCTO RECIÉN CREADO
        ResultSet rsGen = ps.getGeneratedKeys();
        int idGenerado = 0;
        if (rsGen.next()) {
            idGenerado = rsGen.getInt(1);
        }
        // 📌 PASO 2: INSERTAR AUTOMÁTICAMENTE EN TABLA INVENTARIO (LO NUEVO)
        String sqlInv = "INSERT INTO inventario "
                + "(id_producto, codigo_barras, stock_actual, stock_minimo, stock_maximo, costo_unitario, precio_venta, fecha_ingreso, estado) "
                + "VALUES (?, NULL, ?, 5, 500, 0.00, ?, CURDATE(), 'Activo')";
        
        PreparedStatement psInv = con.prepareStatement(sqlInv);
        psInv.setInt(1, idGenerado);
        psInv.setInt(2, stock);
        psInv.setDouble(3, precio);
        psInv.executeUpdate();
        
        // 📌 PASO 3: GUARDAR MOVIMIENTO DE ALTA
        registrarMovimiento(con, idGenerado, "Entrada", stock, "Registro inicial de producto");

        con.commit(); // ✅ AHORA SÍ PODEMOS CONFIRMAR
    con.setAutoCommit(true); // 🔴 VOLVEMOS A ACTIVARLO AL FINAL

    JOptionPane.showMessageDialog(this,
            "✅ Producto agregado correctamente\n✅ Agregado también a Inventario");

        mostrarProductos();

    } catch (Exception e) {
        try { 
        con.rollback(); // Si hay error, deshacemos todo
        con.setAutoCommit(true); // Y restauramos el modo
    } catch (Exception ex) {}
    JOptionPane.showMessageDialog(this,
            "Error\n" + e.getMessage());
}
}

/**
 * Elimina el producto seleccionado.
 */
private void eliminarProducto() {

    int fila = tabla1.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Selecciona un producto");
        return;
    }

    int id = Integer.parseInt(tabla1.getValueAt(fila, 0).toString());

    int opcion = JOptionPane.showConfirmDialog(
            this,
            "¿Eliminar producto?\n¡ATENCIÓN! Se borrará también de ventas, inventario y movimientos",
            "Confirmar eliminación TOTAL",
            JOptionPane.YES_NO_OPTION);

    if (opcion != JOptionPane.YES_OPTION) {
        return;
    }

    Conexion conObj = new Conexion();
    Connection con = conObj.establecerConexion();

    try {
        con.setAutoCommit(false); // 🔒 TRANSACCIÓN SEGURA

        // 📌 PASO 1: PRIMERO BORRAR DETALLES DE VENTAS (¡ESTO TE FALTABA!)
        // SIN ESTO, NUNCA PODRÁS BORRAR EL PRODUCTO
        String sqlVenta = "DELETE FROM detalle_venta WHERE id_producto=?";
        PreparedStatement psVenta = con.prepareStatement(sqlVenta);
        psVenta.setInt(1, id);
        psVenta.executeUpdate();

        // 📌 PASO 2: BORRAR MOVIMIENTOS DE INVENTARIO
        String sqlMov = "DELETE FROM movimientos_inventario WHERE id_producto=?";
        PreparedStatement psMov = con.prepareStatement(sqlMov);
        psMov.setInt(1, id);
        psMov.executeUpdate();
        
        // 📌 PASO 3: BORRAR DEL INVENTARIO
        String sqlInv = "DELETE FROM inventario WHERE id_producto=?";
        PreparedStatement psInv = con.prepareStatement(sqlInv);
        psInv.setInt(1, id);
        psInv.executeUpdate();

        // 📌 PASO 4: AHORA SÍ, ELIMINAR EL PRODUCTO
        String sql = "DELETE FROM productos WHERE id_producto=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        ps.executeUpdate();

        con.commit(); // ✅ GUARDAMOS TODOS LOS CAMBIOS

        JOptionPane.showMessageDialog(this, "✅ Producto eliminado completamente (incluido de ventas)");
        mostrarProductos();

    } catch (Exception e) {
        try { con.rollback(); } catch (Exception ex) {}
        JOptionPane.showMessageDialog(this,
                "❌ Error al eliminar\n" + e.getMessage() + "\n\n⚠️ El producto está registrado en ventas y no se puede borrar o hubo otro problema");
    }
}
/**
 * Edita el producto seleccionado.
 */
private void editarProducto() {

     int fila = tabla1.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(this, "Selecciona un producto");
        return;
    }

    int id = Integer.parseInt(tabla1.getValueAt(fila, 0).toString());

    String nombre = JOptionPane.showInputDialog(this, "Nombre", tabla1.getValueAt(fila,1));
    if (nombre == null) return;

    String descripcion = JOptionPane.showInputDialog(this, "Descripción", tabla1.getValueAt(fila,2));
    if (descripcion == null) return;

    JComboBox<String> comboCategoria = new JComboBox<>();
    comboCategoria.setEditable(true);
    comboCategoria.addItem("Aluminio");
    comboCategoria.addItem("Perfiles de Aluminio");
    comboCategoria.addItem("Vidrio");
    comboCategoria.addItem("Herrajes");
    comboCategoria.addItem("Tornillería");
    comboCategoria.addItem("Herramientas");
    comboCategoria.addItem("Pinturas");
    comboCategoria.addItem("Electricidad");
    comboCategoria.addItem("Plomería");
    comboCategoria.addItem("Construcción");
    comboCategoria.addItem("Soldadura");
    comboCategoria.addItem("Abrasivos");
    comboCategoria.addItem("Seguridad Industrial");
    comboCategoria.addItem("Adhesivos y Selladores");
    comboCategoria.addItem("Cerraduras");
    comboCategoria.addItem("Bisagras");
    comboCategoria.addItem("Mallas");
    comboCategoria.addItem("Tubos y Perfiles");
    comboCategoria.addItem("Accesorios para Ventanas");
    comboCategoria.addItem("Accesorios para Puertas");

    comboCategoria.setSelectedItem(tabla1.getValueAt(fila, 3).toString());

    int opcion = JOptionPane.showConfirmDialog(
            this,
            comboCategoria,
            "Editar categoría",
            JOptionPane.OK_CANCEL_OPTION);

    if (opcion != JOptionPane.OK_OPTION) {
        return;
    }

    String categoria = comboCategoria.getSelectedItem().toString();

    double precio;
    try {
        precio = Double.parseDouble(JOptionPane.showInputDialog(this, "Precio", tabla1.getValueAt(fila,4)));
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Precio inválido");
        return;
    }

    int stock;
    try {
        stock = Integer.parseInt(JOptionPane.showInputDialog(this, "Stock", tabla1.getValueAt(fila,5)));
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Stock inválido");
        return;
    }

    String unidad = JOptionPane.showInputDialog(this, "Unidad", tabla1.getValueAt(fila,6));
    if (unidad == null) return;

    Conexion conObj = new Conexion();
    Connection con = conObj.establecerConexion();

    try {
        con.setAutoCommit(false);

        // 📌 PASO 1: ACTUALIZAR TABLA PRODUCTOS
        String sql = "UPDATE productos SET nombre=?, descripcion=?, categoria=?, precio=?, stock=?, unidad_medida=? WHERE id_producto=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, nombre);
        ps.setString(2, descripcion);
        ps.setString(3, categoria);
        ps.setDouble(4, precio);
        ps.setInt(5, stock);
        ps.setString(6, unidad);
        ps.setInt(7, id);
        ps.executeUpdate();

        // 📌 PASO 2: ACTUALIZAR TAMBIÉN EN INVENTARIO (¡ESTO TE FALTABA!)
        String sqlInv = "UPDATE inventario SET stock_actual=?, precio_venta=?, estado='Activo' WHERE id_producto=?";
        PreparedStatement psInv = con.prepareStatement(sqlInv);
        psInv.setInt(1, stock);
        psInv.setDouble(2, precio);
        psInv.setInt(3, id);
        psInv.executeUpdate();
        
        // 📌 PASO 3: GUARDAR MOVIMIENTO DE EDICIÓN
        registrarMovimiento(con, id, "Ajuste", 0, "Edición de datos: precio/stock/descripción");

        con.commit();

        JOptionPane.showMessageDialog(this, "✅ Producto actualizado\n✅ Inventario sincronizado");
        mostrarProductos();

    } catch (Exception e) {
        try { con.rollback(); } catch (Exception ex) {}
        JOptionPane.showMessageDialog(this, "Error\n" + e.getMessage());
    }
}
private void buscarProductos(String texto) {

    DefaultTableModel modelo = new DefaultTableModel();

    modelo.addColumn("ID");
    modelo.addColumn("Nombre");
    modelo.addColumn("Descripción");
    modelo.addColumn("Categoría");
    modelo.addColumn("Precio");
    modelo.addColumn("Stock");
    modelo.addColumn("Unidad");

    tabla1.setModel(modelo);

    Conexion conObj = new Conexion();
    Connection con = conObj.establecerConexion();

    String sql =
            "SELECT * FROM productos "
            + "WHERE nombre LIKE ? "
            + "OR categoria LIKE ?";

    try {

        PreparedStatement ps =
                con.prepareStatement(sql);

        ps.setString(1, "%" + texto + "%");
        ps.setString(2, "%" + texto + "%");

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            modelo.addRow(new Object[]{
                rs.getInt("id_producto"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getString("categoria"),
                rs.getDouble("precio"),
                rs.getInt("stock"),
                rs.getString("unidad_medida")
            });
        }

    } catch (Exception e) {

        JOptionPane.showMessageDialog(this,
                "Error\n" + e);
    }
}
private void regresarMenu() {

    MenuPrincipal menu = new MenuPrincipal();

    menu.setVisible(true);

    menu.setLocationRelativeTo(null);

    this.dispose();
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
        regresar = new javax.swing.JButton();
        eliminar = new javax.swing.JButton();
        editar = new javax.swing.JButton();
        buscar = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tabla1 = new javax.swing.JTable();
        agregarpro = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(94, 33, 41));

        regresar.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\back.png")); // NOI18N
        regresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                regresarActionPerformed(evt);
            }
        });

        eliminar.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\eliminar.png")); // NOI18N
        eliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eliminarActionPerformed(evt);
            }
        });

        editar.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\edit.png")); // NOI18N
        editar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                editarActionPerformed(evt);
            }
        });

        buscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buscarActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Buscar:");

        tabla1.setModel(new javax.swing.table.DefaultTableModel(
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
        tabla1.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                tabla1AncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });
        jScrollPane1.setViewportView(tabla1);

        agregarpro.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\agregar.png")); // NOI18N
        agregarpro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                agregarproActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(buscar, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(186, 186, 186))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 604, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)))
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(regresar)
                    .addComponent(agregarpro, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(editar)
                    .addComponent(eliminar))
                .addGap(21, 21, 21))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(buscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(agregarpro, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(editar)
                        .addGap(40, 40, 40)
                        .addComponent(eliminar)
                        .addGap(34, 34, 34)
                        .addComponent(regresar)
                        .addGap(43, 43, 43))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(12, Short.MAX_VALUE))))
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

    private void agregarproActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_agregarproActionPerformed
agregarProducto();        
    }//GEN-LAST:event_agregarproActionPerformed

    private void buscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buscarActionPerformed
        buscar.addKeyListener(new java.awt.event.KeyAdapter() {

    @Override
    public void keyReleased(java.awt.event.KeyEvent evt) {

        buscarProductos(buscar.getText());

    }
});
    }//GEN-LAST:event_buscarActionPerformed

    private void regresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_regresarActionPerformed
        regresarMenu();
    }//GEN-LAST:event_regresarActionPerformed

    private void editarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_editarActionPerformed
       editarProducto();
    }//GEN-LAST:event_editarActionPerformed

    private void eliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eliminarActionPerformed
        eliminarProducto();
    }//GEN-LAST:event_eliminarActionPerformed

    private void tabla1AncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_tabla1AncestorAdded
        tabla1.setDefaultRenderer(Object.class,
        new DefaultTableCellRenderer() {

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        Component c =
                super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column);

        if (!isSelected) {

            if (row % 2 == 0) {
                c.setBackground(Color.WHITE);
            } else {
                c.setBackground(
                        new Color(245,245,245));
            }
        }

        return c;
    }
});
    }//GEN-LAST:event_tabla1AncestorAdded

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
        java.awt.EventQueue.invokeLater(() -> new AdmiProducto().setVisible(true));
    }
// 📌 FUNCIÓN COMÚN PARA GUARDAR MOVIMIENTOS
private void registrarMovimiento(Connection con, int idProducto, String tipo, int cantidad, String motivo) {
    try {
        String sql = "INSERT INTO movimientos_inventario (id_producto, tipo_movimiento, cantidad, motivo, fecha_movimiento, id_usuario) "
                + "VALUES (?, ?, ?, ?, NOW(), ?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idProducto);
        ps.setString(2, tipo);
        ps.setInt(3, cantidad);
        ps.setString(4, motivo);
        ps.setInt(5, MenuPrincipal.idUsuarioActual); // ✅ TU VARIABLE GLOBAL
        ps.executeUpdate();
    } catch (Exception e) {
        System.out.println("Error guardando movimiento: " + e.getMessage());
    }
}
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton agregarpro;
    private javax.swing.JTextField buscar;
    private javax.swing.JButton editar;
    private javax.swing.JButton eliminar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton regresar;
    private javax.swing.JTable tabla1;
    // End of variables declaration//GEN-END:variables
}
