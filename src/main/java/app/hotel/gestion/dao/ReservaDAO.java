package app.hotel.gestion.dao;

import app.hotel.gestion.model.Habitacion;
import app.hotel.gestion.model.Reserva;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ReservaDAO extends BaseDAO<Habitacion> {

    @Override
    protected Habitacion mapRow(ResultSet rs) throws SQLException {
        int puerta = rs.getInt("num_puerta");
        int cap = rs.getInt("capacidad");
        String gama = rs.getString("gama");
        double precio = rs.getDouble("precio");
        int m2 = rs.getInt("metros_cuadrados");
        boolean balcon = rs.getBoolean("balcon");

        return new Habitacion(puerta, cap, gama, precio, m2, balcon, "");
    }

    // Metodo para validar que se cumple la integridad referencial
    public boolean existeHabitacion(Connection conn, int numPuerta) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM habitacion WHERE num_puerta = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, numPuerta);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt("total") > 0;
            }
        }
    }

    // Metodo para comprobar la disponibilidad aislando un reserva en concreto
    public boolean habitacionDisponible(Connection conn, int numPuerta, java.time.LocalDate fechaInicio, java.time.LocalDate fechaFin, int idReservaExcluir) throws SQLException {
        // El uso de COALESCE se debe para evitar errores si hay reservas con fechas de fin sin determinar o nulas
        String sql =
                "SELECT COUNT(*) AS total " +
                "FROM reserva " +
                "WHERE habitacion = ? " +
                "  AND id_reserva <> ? " +
                "  AND NOT (COALESCE(fecha_fin, DATE '9999-12-31') < ? OR fecha_inicio > ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, numPuerta);
            pstmt.setInt(2, idReservaExcluir);
            pstmt.setDate(3, java.sql.Date.valueOf(fechaInicio));
            pstmt.setDate(4, java.sql.Date.valueOf(fechaFin));
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt("total") == 0;
            }
        }
    }

    // Metodo para calcular la ocupacion
    public int contarHuespedesReserva(Connection conn, int idReserva) throws SQLException {
        // Usamos UNION para juntar titulares y acompañantes, y COUNT(DISTINCT) para asegurar
        // que no contamos dos veces a la misma persona
        String sql =
                "SELECT COUNT(DISTINCT dni) AS total " +
                "FROM (" +
                "  SELECT cliente AS dni FROM reserva WHERE id_reserva = ? " +
                "  UNION " +
                "  SELECT cliente AS dni FROM alojar WHERE reserva = ?" +
                ") t";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idReserva);
            pstmt.setInt(2, idReserva);
            try (ResultSet rs = pstmt.executeQuery()) {
                return (rs.next()) ? rs.getInt("total") : 0;
            }
        }
    }

    // Metodo para buscar la disponibilidad de habitaciones premium para reubicaciones
    public List<Habitacion> buscarHabitacionesPremiumDisponibles(Connection conn, java.time.LocalDate fechaInicio, java.time.LocalDate fechaFin, int idReservaExcluir, int capacidadMin, int habitacionExcluir) throws SQLException {
        // Filtramos por gama, aforo y que no se solapen las fechas
        String sql =
                "SELECT h.num_puerta, h.capacidad, h.gama, h.precio, h.metros_cuadrados, h.balcon " +
                "FROM habitacion h " +
                "WHERE UPPER(COALESCE(h.gama, '')) = 'PREMIUM' " +
                "  AND h.capacidad >= ? " +
                "  AND h.num_puerta <> ? " +
                "  AND NOT EXISTS (" +
                "      SELECT 1 FROM reserva r " +
                "      WHERE r.habitacion = h.num_puerta " +
                "        AND r.id_reserva <> ? " +
                "        AND NOT (COALESCE(r.fecha_fin, DATE '9999-12-31') < ? OR r.fecha_inicio > ?)" +
                "  ) " +
                "ORDER BY h.capacidad, h.precio, h.num_puerta";
        return executeQuery(conn, sql, capacidadMin, habitacionExcluir, idReservaExcluir,
                java.sql.Date.valueOf(fechaInicio), java.sql.Date.valueOf(fechaFin));
    }

    // Metodo con transacción para reasignar la habitacion de una reserva
    public boolean actualizarHabitacionReserva(Connection conn, int idReserva, int nuevaHabitacion, java.time.LocalDate fechaInicio, java.time.LocalDate fechaFin) throws SQLException {
        // A traves de la clausula WITH se evaluan el total de ocupantes, si la habitacion es premium y caben todos y si la habitacion esta libre en esas fechas
        // El update solo se realiza si se cumplen todas estas condiciones
        String sql =
                "WITH ocupantes AS (" +
                "  SELECT COUNT(DISTINCT dni) AS total " +
                "  FROM (" +
                "    SELECT cliente AS dni FROM reserva WHERE id_reserva = ? " +
                "    UNION " +
                "    SELECT cliente AS dni FROM alojar WHERE reserva = ?" +
                "  ) t" +
                "), habitacion_ok AS (" +
                "  SELECT 1 FROM habitacion h, ocupantes o " +
                "  WHERE h.num_puerta = ? " +
                "    AND UPPER(COALESCE(h.gama, '')) = 'PREMIUM' " +
                "    AND h.capacidad >= o.total" +
                "), disponible AS (" +
                "  SELECT 1 WHERE NOT EXISTS (" +
                "    SELECT 1 FROM reserva r " +
                "    WHERE r.habitacion = ? " +
                "      AND r.id_reserva <> ? " +
                "      AND NOT (COALESCE(r.fecha_fin, DATE '9999-12-31') < ? OR r.fecha_inicio > ?)" +
                "  )" +
                ") " +
                "UPDATE reserva " +
                "SET habitacion = ? " +
                "WHERE id_reserva = ? " +
                "  AND EXISTS (SELECT 1 FROM habitacion_ok) " +
                "  AND EXISTS (SELECT 1 FROM disponible)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idReserva);
            pstmt.setInt(2, idReserva);
            pstmt.setInt(3, nuevaHabitacion);
            pstmt.setInt(4, nuevaHabitacion);
            pstmt.setInt(5, idReserva);
            pstmt.setDate(6, java.sql.Date.valueOf(fechaInicio));
            pstmt.setDate(7, java.sql.Date.valueOf(fechaFin));
            pstmt.setInt(8, nuevaHabitacion);
            pstmt.setInt(9, idReserva);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Metodo para obtener la habitacion actual el cliente usando CURRENT_DATE
    public int obtenerHabitacionActualCliente(Connection conn, String dniCliente) throws SQLException {
        String sql =
                "SELECT r.habitacion " +
                "FROM reserva r " +
                "WHERE r.cliente = ? " +
                "  AND r.fecha_inicio <= CURRENT_DATE " +
                "  AND (r.fecha_fin IS NULL OR r.fecha_fin >= CURRENT_DATE) " +
                "LIMIT 1";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dniCliente);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("habitacion");
            }
        }
        return 0;
    }

    // Comprobamos la  disponibilidad de la habitación dentro de la propia transacción
    public boolean habitacionDisponibleTransaccion(Connection conn, int numPuerta, LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM reserva " +
                "WHERE habitacion = ? AND NOT (fecha_fin <= ? OR fecha_inicio >= ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, numPuerta);
            pstmt.setDate(2, java.sql.Date.valueOf(fechaInicio));
            pstmt.setDate(3, java.sql.Date.valueOf(fechaFin));

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt("total") == 0; // true si está libre (0 cruces)
            }
        }
    }

    // Metodo para insertar la reserva dentro de la transacción
    public boolean insertarReserva(Connection conn, Reserva reserva) throws SQLException {
        String sql = "INSERT INTO reserva (cliente, habitacion, fecha_inicio, fecha_fin, metodo_pago) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Pasamos los datos del objeto Reserva
            pstmt.setString(1, reserva.dniTitular());
            pstmt.setInt(2, reserva.idHabitacion());
            pstmt.setDate(3, java.sql.Date.valueOf(reserva.fechaInicio()));
            pstmt.setDate(4, java.sql.Date.valueOf(reserva.fechaFin()));
            pstmt.setString(5, reserva.metodoPago());

            return pstmt.executeUpdate() > 0;
        }
    }
}
