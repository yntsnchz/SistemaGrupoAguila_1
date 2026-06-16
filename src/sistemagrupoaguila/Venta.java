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
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.awt.Desktop;
import java.io.File;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.awt.Graphics;
import java.awt.Font;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 *
 * @author alber
 */
public class Venta extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Venta.class.getName());
// 📌 DATOS DE CONEXIÓN (LOS MISMOS QUE YA TIENES)
    private final String URL = "jdbc:mysql://localhost:3306/GrupoAguila";
    private final String USUARIO = "root";
    private final String CONTRASEÑA = "jared113";
    
    // 📌 VARIABLES PARA LA VENTA
    double totalVenta = 0.0; // Acumulador del total
    String detalleVenta = ""; // Acumulador del texto para el área
// ✅ VARIABLE PARA RECORDAR EL MENÚ PRINCIPAL
    private javax.swing.JFrame menuAnterior;
    /**
     * Creates new form Venta
     */
    /**
     * ✅ CONSTRUCTOR MODIFICADO: Recibe ventana anterior
     */
    public Venta(javax.swing.JFrame menuAnterior) {
          initComponents();
        this.setLocationRelativeTo(null);
        this.menuAnterior = menuAnterior;
        cargarProductosTabla();
        configurarBuscador();
        configurarClickTabla();
        jButton1.setText("Finalizar Venta");
        jButton2.setText("Regresar");
    }
    public Venta() {
        
        initComponents();
        this.setLocationRelativeTo(null);
        cargarProductosTabla();
        configurarBuscador();
        configurarClickTabla();
        jButton1.setText("Finalizar Venta");
        jButton2.setText("Regresar");
    }
    // 📌 1. CARGAR PRODUCTOS EN LA TABLA
    private void cargarProductosTabla() {
       DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Nombre");
        modelo.addColumn("Precio");
        modelo.addColumn("Stock");

        jTable1.setModel(modelo);

        Conexion conObj = new Conexion();
        Connection con = conObj.establecerConexion();

        String sql = "SELECT id_producto, nombre, precio, stock FROM productos";

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] fila = {
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getDouble("precio"),
                    rs.getInt("stock")
                };
                modelo.addRow(fila);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar productos\n" + e);
        }
    }
    // 📌 2. BUSCADOR EN TIEMPO REAL
    private void configurarBuscador() {
         jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrarProductos(jTextField1.getText().trim()); }
            @Override public void removeUpdate(DocumentEvent e) { filtrarProductos(jTextField1.getText().trim()); }
            @Override public void changedUpdate(DocumentEvent e) { filtrarProductos(jTextField1.getText().trim()); }
        });
    }

    private void filtrarProductos(String textoBusqueda) {
        DefaultTableModel modeloOriginal = (DefaultTableModel) jTable1.getModel();
        DefaultTableModel modeloFiltrado = new DefaultTableModel(new String[]{"ID", "Nombre", "Precio", "Stock"}, 0);

        for (int i = 0; i < modeloOriginal.getRowCount(); i++) {
            String id = modeloOriginal.getValueAt(i, 0).toString();
            String nombre = modeloOriginal.getValueAt(i, 1).toString().toLowerCase();

            if (nombre.contains(textoBusqueda.toLowerCase()) || id.contains(textoBusqueda)) {
                modeloFiltrado.addRow(new Object[]{
                    modeloOriginal.getValueAt(i, 0), modeloOriginal.getValueAt(i, 1),
                    modeloOriginal.getValueAt(i, 2), modeloOriginal.getValueAt(i, 3)
                });
            }
        }
        jTable1.setModel(modeloFiltrado);
    }
    
    // 📌 3. SELECCIONAR Y AGREGAR
    private void configurarClickTabla() {
        jTable1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaSeleccionada = jTable1.getSelectedRow();
                if (filaSeleccionada >= 0) {
                    int id = Integer.parseInt(jTable1.getValueAt(filaSeleccionada, 0).toString());
                    String nombre = jTable1.getValueAt(filaSeleccionada, 1).toString();
                    double precio = Double.parseDouble(jTable1.getValueAt(filaSeleccionada, 2).toString());
                    int stock = Integer.parseInt(jTable1.getValueAt(filaSeleccionada, 3).toString());

                    String cantidadStr = JOptionPane.showInputDialog(null, 
                            "Producto: " + nombre + "\nStock disponible: " + stock + "\nIngrese cantidad a vender:");

                    if (cantidadStr != null && !cantidadStr.isEmpty()) {
                        try {
                            int cantidad = Integer.parseInt(cantidadStr);
                            if (cantidad <= 0) { JOptionPane.showMessageDialog(null, "Cantidad inválida"); return; }
                            if (cantidad > stock) { JOptionPane.showMessageDialog(null, "Sin stock suficiente"); return; }

                            double subtotal = precio * cantidad;
                            detalleVenta += "ID: " + id + " | Prod: " + nombre + " | Cant: " + cantidad + " | P.U: $" + precio + " | Subtotal: $" + subtotal + "\n";
                            totalVenta += subtotal;

                            jTextArea1.setText(detalleVenta + "------------------------------------\nTOTAL A PAGAR: $" + totalVenta);

                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(null, "Ingrese un número válido");
                        }
                    }
                }
            }
        });
    }
    
    // 📌 4. FUNCIÓN CORREGIDA PARA FINALIZAR COMPRA, GUARDAR EN TUS TABLAS Y DESCONTAR STOCK
    private void finalizarCompra() {
         if (totalVenta == 0) { JOptionPane.showMessageDialog(this, "No hay productos en la venta"); return; }
        
        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Confirmar venta?\nTotal: $" + totalVenta, "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            Conexion conObj = new Conexion();
            Connection con = conObj.establecerConexion();
            String detalleParaTicket = detalleVenta;
            double totalParaTicket = totalVenta;
            String[] lineas = detalleVenta.split("\n");
            int idVentaGenerado = 0;

            try {
                con.setAutoCommit(false);

                // ✅ GUARDAR VENTA
                String sqlVenta = "INSERT INTO ventas (id_cliente, id_usuario, fecha, total) VALUES (NULL, ?, CURDATE(), ?)";
                PreparedStatement psVenta = con.prepareStatement(sqlVenta, PreparedStatement.RETURN_GENERATED_KEYS);
                psVenta.setInt(1, MenuPrincipal.idUsuarioActual); 
                psVenta.setDouble(2, totalVenta);
                psVenta.executeUpdate();
                
                ResultSet rsGen = psVenta.getGeneratedKeys();
                if (rsGen.next()) { idVentaGenerado = rsGen.getInt(1); }

                // ✅ GUARDAR DETALLES Y DESCONTAR STOCK
                for (String linea : lineas) {
                    if (linea.startsWith("ID:")) {
                        String parteId = linea.split("\\|")[0];
                        String parteCant = linea.split("\\|")[2];
                        String partePrecio = linea.split("\\|")[3];

                        int idProducto = Integer.parseInt(parteId.replaceAll("\\D+", ""));
                        int cantidadVendida = Integer.parseInt(parteCant.replaceAll("\\D+", ""));
                        String textoPrecio = partePrecio.replaceAll("[^0-9.]", "");
                        if (textoPrecio.indexOf('.') != textoPrecio.lastIndexOf('.')) {
                            textoPrecio = textoPrecio.substring(0, textoPrecio.lastIndexOf('.'));
                        }
                        double precioUnit = Double.parseDouble(textoPrecio);
                        double subtotal = precioUnit * cantidadVendida;

                        String sqlDetalle = "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
                        PreparedStatement psDet = con.prepareStatement(sqlDetalle);
                        psDet.setInt(1, idVentaGenerado);
                        psDet.setInt(2, idProducto);
                        psDet.setInt(3, cantidadVendida);
                        psDet.setDouble(4, precioUnit);
                        psDet.setDouble(5, subtotal);
                        psDet.executeUpdate();

                        String sqlUpdate = "UPDATE productos SET stock = stock - ? WHERE id_producto = ?";
                        PreparedStatement psUpd = con.prepareStatement(sqlUpdate);
                        psUpd.setInt(1, cantidadVendida);
                        psUpd.setInt(2, idProducto);
                        psUpd.executeUpdate();
                    }
                }

                con.commit();
                
                // ✅ GENERAR TICKET
                String rutaArchivo = generarTicket(detalleParaTicket, totalParaTicket); 
                
                // ✅ 🖨️ PREGUNTAR SI QUIERE IMPRIMIR
                int opcion = JOptionPane.showConfirmDialog(this, 
                    "¡Venta realizada con éxito!\nTotal: $" + totalVenta + "\n¿Desea imprimir el ticket?", 
                    "Venta Exitosa", JOptionPane.YES_NO_OPTION);
                
                if (opcion == JOptionPane.YES_OPTION) {
                    imprimirTicket(detalleParaTicket, totalParaTicket);
                }

                // ✅ LIMPIAR
                jTextArea1.setText(""); detalleVenta = ""; totalVenta = 0.0; cargarProductosTabla();

            } catch (Exception e) {
                try { con.rollback(); } catch (Exception ex) {} 
                JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage());
            }
        }
    }
    
    // 📌 5. FUNCIÓN PARA CREAR EL ARCHIVO DE TICKET
    private String generarTicket(String detalle, double total) {
         SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String fechaActual = sdf.format(new Date());
        String rutaArchivo = "Ticket_Venta_" + fechaActual + ".txt";
        
        try (FileWriter writer = new FileWriter(rutaArchivo)) {
            writer.write("=============================================\n");
            writer.write("           SISTEMA GRUPO AGUILA             \n");
            writer.write("             TICKET DE VENTA                \n");
            writer.write("=============================================\n");
            SimpleDateFormat fechaHora = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            writer.write("Fecha: " + fechaHora.format(new Date()) + "\n");
            writer.write("=============================================\n");
            writer.write("DETALLE DE PRODUCTOS:\n");
            writer.write(detalle + "\n");
            writer.write("---------------------------------------------\n");
            writer.write(String.format("TOTAL A PAGAR:          $%.2f%n", total));
            writer.write("=============================================\n");
            writer.write("¡Gracias por su compra!\n");
            writer.write("=============================================\n");

            File archivo = new File(rutaArchivo);
            if (archivo.exists()) {
                Desktop.getDesktop().open(archivo);
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al generar: " + e.getMessage());
        }
        return rutaArchivo; // ✅ AHORA SÍ PUEDE DEVOLVER EL VALOR
    }

    // 📌 🖨️ FUNCIÓN DE IMPRESIÓN
    private void imprimirTicket(String detalle, double total) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable((Graphics g, java.awt.print.PageFormat pf, int page) -> {
            if (page > 0) return Printable.NO_SUCH_PAGE;
            
            Graphics2D g2d = (Graphics2D) g;
            g2d.translate(pf.getImageableX(), pf.getImageableY());
            g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));
            g2d.setColor(Color.BLACK);

            int y = 20;
            g.drawString("=====================================", 20, y); y += 15;
            g.drawString("      SISTEMA GRUPO AGUILA          ", 20, y); y += 15;
            g.drawString("         TICKET DE VENTA            ", 20, y); y += 15;
            g.drawString("=====================================", 20, y); y += 15;
            
            SimpleDateFormat fechaHora = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            g.drawString("Fecha: " + fechaHora.format(new Date()), 20, y); y += 15;
            g.drawString("=====================================", 20, y); y += 15;
            g.drawString("DETALLE:", 20, y); y += 15;

            for (String linea : detalle.split("\n")) {
                g.drawString(linea, 20, y);
                y += 12;
            }

            g.drawString("-------------------------------------", 20, y); y += 15;
            g.drawString(String.format("TOTAL:          $%.2f", total), 20, y); y += 15;
            g.drawString("=====================================", 20, y); y += 15;
            g.drawString("¡Gracias por su compra!", 20, y); y += 15;

            return Printable.PAGE_EXISTS;
        });

        try {
            if (job.printDialog()) {
                job.print();
                JOptionPane.showMessageDialog(this, "Ticket enviado a imprimir");
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Error al imprimir: " + e.getMessage());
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

        jProgressBar1 = new javax.swing.JProgressBar();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(94, 33, 41));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));
        jPanel1.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N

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

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane2.setViewportView(jTextArea1);

        jLabel2.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Productos");

        jLabel3.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Seleccione un producto a la vez");

        jButton1.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Documentos\\NetBeansProjects\\SistemaGrupoAguila\\Imagenes\\finalsale.png")); // NOI18N
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setIcon(new javax.swing.ImageIcon("C:\\Users\\alber\\OneDrive\\Imágenes\\back.png")); // NOI18N
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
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
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 312, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 871, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3))
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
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
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
         finalizarCompra();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        new MenuPrincipal().setVisible(true); 
        this.dispose();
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
        java.awt.EventQueue.invokeLater(() -> new Venta().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JProgressBar jProgressBar1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
