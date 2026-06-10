package app.hotel.gestion.dao;

import app.hotel.gestion.model.Incidencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Accede y manipula incidencias en la base de datos
public class IncidenciaDAO extends BaseDAO<Incidencia> {

    // Convierte fila de BD en objeto Incidencia
    @Override
    protected Incidencia mapRow(ResultSet rs) throws SQLException {
        int numIncidencia = rs.getInt("num_incidencia");
        java.sql.Date sqlFechaInc = rs.getDate("fecha_incidencia");
        LocalDate fechaInc;
        if (sqlFechaInc != null) {
            fechaInc = sqlFechaInc.toLocalDate();
        } else {
            fechaInc = null;
        }

        String dni = rs.getString("dni");
        String nombre = rs.getString("nombre");
        String descripcion = rs.getString("descripcion");

        int idReserva = 0;
        int habitacion = 0;
        LocalDate inicio = null;
        LocalDate fin = null;

        try { idReserva = rs.getInt("id_reserva"); } catch (Exception e) {}
        try { habitacion = rs.getInt("habitacion"); } catch (Exception e) {}
        try {
            java.sql.Date sqlInicio = rs.getDate("fecha_inicio");
            if (sqlInicio != null) inicio = sqlInicio.toLocalDate();
        } catch (Exception e) {}
        try {
            java.sql.Date sqlFin = rs.getDate("fecha_fin");
            if (sqlFin != null) fin = sqlFin.toLocalDate();
        } catch (Exception e) {}

        return new Incidencia(numIncidencia, dni, nombre, fechaInc, descripcion, idReserva, habitacion, inicio, fin);
    }

    public boolean registrarIncidencia(Connection conn, Incidencia incidencia) throws SQLException {
        // Verifica que el cliente existe y registra la incidencia
        String sqlExisteCliente = "SELECT COUNT(*) AS total FROM cliente WHERE dni = ?";
        String sqlInsert = "INSERT INTO incidencia (numero, cliente, fecha, descripcion) " +
                "SELECT COALESCE(MAX(numero), 0) + 1, ?, ?, ? " +
                "FROM incidencia " +
                "RETURNING numero";

        try (PreparedStatement check = conn.prepareStatement(sqlExisteCliente)) {
            check.setString(1, incidencia.cliente());
            try (ResultSet rs = check.executeQuery()) {
                if (!rs.next() || rs.getInt("total") == 0) {
                    return false;
                }
            }
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
            pstmt.setString(1, incidencia.cliente());
            if (incidencia.fecha() != null) {
                pstmt.setDate(2, java.sql.Date.valueOf(incidencia.fecha()));
            } else {
                pstmt.setNull(2, java.sql.Types.DATE);
            }
            pstmt.setString(3, incidencia.descripcion());

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Obtiene el siguiente numero de incidencia
    public int obtenerSiguienteNumeroIncidencia(Connection conn, String dniCliente) throws SQLException {
        String sql = "SELECT COALESCE(MAX(numero), 0) + 1 AS siguiente FROM incidencia";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("siguiente");
                return 1;
            }
        }
    }

    // Verifica si un cliente existe en la BD
    public boolean existeCliente(Connection conn, String dniCliente) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM cliente WHERE dni = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dniCliente);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("total") > 0;
                return false;
            }
        }
    }

    // Obtiene incidencias de clientes con reserva activa que ocurrieron durante esa reserva
    public List<Incidencia> obtenerClientesConReservaActivaEIncidenciaDuranteReserva(Connection conn) throws SQLException {
        // Query para encontrar clientes con reservas activas e incidencias durante esas reservas
        // reserva_activa: Reservas que fecha_inicio <= hoy AND fecha_fin >= hoy
        // clientes_reserva: Principales titulares + acompañantes de reservas activas
        // Incidencias que ocurrieron dentro del rango de la reserva
        String sql =
                "WITH reserva_activa AS (" +
                        "  SELECT id_reserva, cliente, habitacion, fecha_inicio, fecha_fin" +
                        "  FROM reserva" +
                        "  WHERE fecha_inicio <= CURRENT_DATE" +
                        "    AND (fecha_fin IS NULL OR fecha_fin >= CURRENT_DATE)" +
                        "), clientes_reserva AS (" +
                        "  SELECT ra.id_reserva, ra.habitacion, ra.fecha_inicio, ra.fecha_fin, ra.cliente AS dni" +
                        "  FROM reserva_activa ra" +
                        "  UNION" +
                        "  SELECT ra.id_reserva, ra.habitacion, ra.fecha_inicio, ra.fecha_fin, a.cliente AS dni" +
                        "  FROM reserva_activa ra" +
                        "  JOIN alojar a ON a.reserva = ra.id_reserva" +
                        ")" +
                        "SELECT cr.id_reserva, cr.habitacion, cr.fecha_inicio, cr.fecha_fin, " +
                        "       i.numero AS num_incidencia, i.fecha AS fecha_incidencia, i.descripcion, " +
                        "       c.dni, c.nombre " +
                        "FROM clientes_reserva cr " +
                        "JOIN cliente c ON c.dni = cr.dni " +
                        "JOIN incidencia i ON i.cliente = c.dni " +
                        "WHERE i.fecha IS NOT NULL " +
                        "  AND i.fecha >= cr.fecha_inicio " +
                        "  AND i.fecha <= COALESCE(cr.fecha_fin, DATE '9999-12-31') " +
                        "ORDER BY i.fecha DESC, i.numero DESC";
        return executeQuery(conn, sql);
    }

    // Obtiene todas las incidencias con informacion de reserva activa
    public List<Incidencia> obtenerTodasIncidenciasConEstadoReserva(Connection conn) throws SQLException {
        // LEFT JOIN para traer incidencias con su reserva activa
        // LEFT JOIN permite incidencias sin reserva activa
        String sql =
                "SELECT i.numero AS num_incidencia, i.fecha AS fecha_incidencia, i.descripcion, " +
                        "       c.dni, c.nombre, " +
                        "       COALESCE(r.id_reserva, 0) AS id_reserva, " +
                        "       COALESCE(r.habitacion, 0) AS habitacion, " +
                        "       COALESCE(r.fecha_inicio, DATE '1900-01-01') AS fecha_inicio, " +
                        "       COALESCE(r.fecha_fin, NULL) AS fecha_fin " +
                        "FROM incidencia i " +
                        "JOIN cliente c ON c.dni = i.cliente " +
                        "LEFT JOIN reserva r ON r.cliente = c.dni " +
                        "       AND r.fecha_inicio <= CURRENT_DATE " +
                        "       AND (r.fecha_fin IS NULL OR r.fecha_fin >= CURRENT_DATE) " +
                        "ORDER BY i.fecha DESC, i.numero DESC";
        return executeQuery(conn, sql);
    }

    // Actualiza la descripcion de una incidencia
    public boolean actualizarDescripcion(Connection conn, int numero, String dniCliente, String nuevaDescripcion) throws SQLException {
        String sql = "UPDATE incidencia SET descripcion = ? WHERE numero = ? AND cliente = ?";
        return executeUpdate(conn, sql, nuevaDescripcion, numero, dniCliente);
    }

    // Elimina una incidencia de la BD
    public boolean eliminarIncidencia(Connection conn, int numero, String dniCliente) throws SQLException {
        String sql = "DELETE FROM incidencia WHERE numero = ? AND cliente = ?";
        return executeUpdate(conn, sql, numero, dniCliente);
    }
}
