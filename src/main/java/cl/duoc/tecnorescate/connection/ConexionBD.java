package cl.duoc.tecnorescate.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    //cambiaaaaaaaaaaaaaar
    private static final String URL = "jdbc:mysql://localhost:3306/inventario_tecnologico";
    private static final String USUARIO = "alumno_java";
    private static final String CLAVE = "Alumno2026!";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
