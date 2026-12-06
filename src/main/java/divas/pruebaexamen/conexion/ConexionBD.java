package divas.pruebaexamen.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    public static final String URL = "jdbc:mysql://localhost:3306/embotelladora";
    public static final String USER = "root";
    public static final String PASS = "";
    public static final String URL_PROPERTY = "embotelladora.jdbc.url";
    public static final String USER_PROPERTY = "embotelladora.jdbc.user";
    public static final String PASS_PROPERTY = "embotelladora.jdbc.password";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                System.getProperty(URL_PROPERTY, URL),
                System.getProperty(USER_PROPERTY, USER),
                System.getProperty(PASS_PROPERTY, PASS)
        );
    }

}
