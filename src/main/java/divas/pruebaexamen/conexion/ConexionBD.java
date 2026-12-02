package divas.pruebaexamen.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    public static final String URL = "jdbc:mysql://localhost:3306/embotelladora";
    public static final String USER = "root";
    public static final String PASS = "";

    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(URL, USER, PASS);
        System.out.println("Conexión exitosa a la base de datos: " + URL);
        return con;
    }

}
