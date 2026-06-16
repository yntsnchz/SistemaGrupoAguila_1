/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemagrupoaguila;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author alber
 */
public class Conexion {
  Connection con;

    public Connection establecerConexion() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

           con = DriverManager.getConnection(
    "jdbc:mysql://localhost:3306/GrupoAguila",
    "root",
    "jared113"
);

            System.out.println("Conexión exitosa");
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }

        return con;
    }   
}
