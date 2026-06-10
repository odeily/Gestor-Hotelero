package app.hotel.gestion.dao;

import app.hotel.gestion.model.Habitacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HabitacionDAO extends BaseDAO<Habitacion> {

    @Override
    protected Habitacion mapRow(ResultSet rs) throws SQLException {
        int numPuerta = rs.getInt("num_puerta");
        int capacidad = rs.getInt("capacidad");
        String gama = rs.getString("gama");
        double precio = rs.getDouble("precio");
        int m2 = rs.getInt("metros_cuadrados");
        boolean balcon = rs.getBoolean("balcon");

        // Esta columna existe en obtenerListadoHabitaciones, pero en obtenerHabitacionesDisponibles
        // no la seleccionamos como tal (es null)
        String titular = null;
        try {
            titular = rs.getString("nombre_titular");
        } catch (SQLException e) {
            // Ignorar si la columna no existe en la consulta en ejecución
        }

        return new Habitacion(numPuerta, capacidad, gama, precio, m2, balcon, titular);
    }

    // Metodo con transaccion para cargar el catálogo de habitaciones y su estado en tiempo real
    public List<Habitacion> obtenerListadoHabitacionesTransaccion(Connection conn) throws SQLException {
        // Para la consulta usamos LEFT JOIN evaluando CURRENT_DATE para coger el nombre
        // del cliente solo si la habitación está ocupada el día de hoy
        String sql = "SELECT h.num_puerta, h.capacidad, h.gama, h.precio, h.metros_cuadrados, h.balcon, " +
                "       c.nombre || ' ' || c.apellido1 AS nombre_titular " +
                "FROM HABITACION h " +
                "LEFT JOIN RESERVA r ON h.num_puerta = r.habitacion " +
                "    AND CURRENT_DATE BETWEEN r.fecha_inicio AND r.fecha_fin " +
                "LEFT JOIN CLIENTE c ON r.cliente = c.dni";
        List<Habitacion> lista = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    // Metodo con transacción para obtener el listado de habitaciones disponibles
    public List<Habitacion> obtenerHabitacionesDisponiblesTransaccion(Connection conn, java.time.LocalDate inicio, java.time.LocalDate fin, int capacidadMinima) throws SQLException{
        // Buscamos aquellas habitaciones que no estén en la tabla reservas y que por tanto no están ocupadas con un NOT EXISTS
        String sql = "SELECT * FROM habitacion h WHERE h.capacidad >= ? AND NOT EXISTS (SELECT 1 FROM reserva r WHERE r.habitacion = h.num_puerta AND (r.fecha_inicio < ? AND r.fecha_fin > ?))";
        List<Habitacion> disponibles = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, capacidadMinima);
            pstmt.setDate(2, java.sql.Date.valueOf(fin));
            pstmt.setDate(3, java.sql.Date.valueOf(inicio));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    disponibles.add(mapRow(rs));
                }
            }
        }
        return disponibles;
    }
}