package app.hotel.gestion.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
// Clase que emite una conexion simple sobre una base de datos
// postgres con nobre gestion_hotel_db en el puerto 5432
public class ConexionDB {
    private static final String URL = "jdbc:postgresql://localhost:5432/gestion_hotel_db";
    private static final String USER = "admin_hotel";
    private static final String PASS = "password123";
    // Metodo estatico para devolver la conexion para trabajar con la base de datos
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}